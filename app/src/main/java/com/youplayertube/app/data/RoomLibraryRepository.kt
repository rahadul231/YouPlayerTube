package com.youplayertube.app.data

import com.youplayertube.app.data.local.*
import androidx.room.withTransaction
import com.youplayertube.app.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*

class RoomLibraryRepository(private val database: () -> YouPlayerTubeDatabase) : LibraryRepository, CollectionRepository, SavedPlaylistRepository, SavedCollectionRepository, PlaybackHistoryRepository {
    override suspend fun find(id: String): MediaRecord? = database().library().find(id)?.toDomain()
    override suspend fun findLocal(source: LocalUri): MediaRecord? = database().library().findBySource("LOCAL:${source.uri}")?.toDomain()
    override suspend fun relinkLocal(expected: LocalUri, replacement: MediaRecord): RelinkResult = try {
        val db = database()
        db.withTransaction {
            val old = requireNotNull(db.library().find(replacement.id)).toDomain()
            // A picker can outlive another mutation; reject a stale recovery result
            // instead of overwriting the newer source or its stable collection identity.
            require(old.source == expected && old.createdAt == replacement.createdAt)
            val source = replacement.source as? LocalUri ?: error("Only local recovery is allowed")
            require(old.kind == MediaKind.UNKNOWN || old.kind == replacement.kind)
            val owner = db.library().findBySource("LOCAL:${source.uri}")
            if (owner != null && owner.id != replacement.id) RelinkResult.Conflict
            else {
                val e = replacement.toEntity()
                check(db.library().relink(e.id, "LOCAL:${expected.uri}", e.sourceKey, source.uri,
                    e.title, e.kind, e.updatedAt, e.mime, e.durationMs, e.sizeBytes) == 1)
                RelinkResult.Saved
            }
        }
    } catch (cause: Exception) {
        if (cause is CancellationException) throw cause
        RelinkResult.Failed
    }
    override fun observe(query: LibraryQuery): Flow<LoadState<LibraryData>> = flow {
        val dao = database().library()
        // Observe all Library/collection tables, then read one consistent snapshot.
        // Room runs the bounded SQL on its executor; never materialize the full Library.
        val db = database()
        emitAll(dao.observeSummary().map {
            db.withTransaction {
                val counts = dao.summaryNow()
                val rows = dao.pageItems(query.text, query.sort.name, query.limit, query.offset)
                val matches = dao.countMatching(query.text)
                val items = rows.map { it.toDomain() }
                LoadState.Ready(LibraryData(LibrarySnapshot(counts.videos, counts.music, counts.playlists,
                    counts.favorites, counts.watchLater, counts.history), items, matches,
                    dao.membershipRows(items.map { it.id }).associate { it.mediaId to CollectionMembership(it.favorite,it.watchLater) })) as LoadState<LibraryData>
            }
        })
    }.onStart { emit(LoadState.Loading) }.catch { cause ->
        if (cause is CancellationException) throw cause
        emit(LoadState.Failed("Library could not be loaded. Your stored data has not been reset."))
    }
    override suspend fun save(record: MediaRecord) = write {
        val db = database()
        db.withTransaction {
            val entity = record.toEntity()
            // Upsert alone cannot enforce immutable source ownership across two IDs.
            // Read/check/write stay in one transaction so concurrent saves cannot steal it.
            val existing = db.library().find(record.id)
            require(existing == null || existing.sourceKey == entity.sourceKey) { "A source identity cannot be reclassified" }
            val sourceOwner = db.library().findBySource(entity.sourceKey)
            require(sourceOwner == null || sourceOwner.id == record.id) { "This source already belongs to another media record" }
            db.library().save(entity)
        }
    }
    override suspend fun removeMetadata(id: String) = write { database().library().remove(id) }
    override fun observePlaylists(): Flow<LoadState<List<PlaylistSummary>>> = flow {
        emitAll(database().library().observePlaylists().map { rows ->
            LoadState.Ready(rows.map { PlaylistSummary(Playlist(it.id,it.name,it.createdAt),it.itemCount) }) as LoadState<List<PlaylistSummary>>
        })
    }.onStart { emit(LoadState.Loading) }.catch { cause ->
        if (cause is CancellationException) throw cause
        emit(LoadState.Failed("Playlists could not be loaded. Stored data has not been reset. Retry."))
    }
    override fun observePlaylist(id: String): Flow<LoadState<SavedPlaylist?>> = flow {
        val db = database(); val dao = db.library()
        // The catalog query watches playlist/membership/media tables. Read detail in
        // one transaction so a Library cascade/relink cannot produce a mixed snapshot.
        emitAll(dao.observePlaylists().map {
            val value = db.withTransaction {
                dao.playlist(id)?.let { p -> SavedPlaylist(Playlist(p.id,p.name,p.createdAt),
                    dao.entries(id).map { entry -> requireNotNull(dao.find(entry.mediaId)).toDomain() }) }
            }
            LoadState.Ready(value) as LoadState<SavedPlaylist?>
        })
    }.onStart { emit(LoadState.Loading) }.catch { cause ->
        if (cause is CancellationException) throw cause
        emit(LoadState.Failed("This playlist could not be loaded. Its stored data has not been reset. Retry."))
    }
    override suspend fun renamePlaylist(id: String, name: String) = write {
        if (database().library().renamePlaylist(id,SavedPlaylistRules.name(name)) != 1)
            throw PlaylistProblem("This playlist was removed. Return to Saved playlists.")
    }
    override suspend fun addLocalPlaylistItems(id: String, mediaIds: List<String>) = write {
        val db = database(); val dao = db.library()
        db.withTransaction {
            if (dao.playlist(id) == null) throw PlaylistProblem("This playlist was removed. Choose another playlist.")
            if (mediaIds.isEmpty()) throw PlaylistProblem("Select imported Library items first.")
            mediaIds.distinct().forEach { mediaId ->
                val item = dao.find(mediaId)?.toDomain()
                if (item == null || localPlaybackSource(item) == null || item.kind == MediaKind.UNKNOWN)
                    throw PlaylistProblem("A selected item is no longer an imported Library file. Refresh and select again.")
            }
            val next = SavedPlaylistRules.appended(dao.entries(id).map { it.mediaId },mediaIds)
            // Library cascades can leave position gaps in v1. Rebuild atomically;
            // appending at row count could otherwise collide with a surviving position.
            dao.clearEntries(id)
            dao.addEntries(next.mapIndexed { index, mediaId -> PlaylistEntryEntity(id,mediaId,index) })
        }
    }
    override suspend fun movePlaylistItem(id: String, mediaId: String, delta: Int) = write {
        val db = database(); db.withTransaction {
            val dao = db.library()
            val next = SavedPlaylistRules.moved(dao.entries(id).map { it.mediaId },mediaId,delta)
            dao.reorder(id,next)
        }
    }
    override suspend fun removePlaylistItem(id: String, mediaId: String) = write {
        val db = database(); db.withTransaction {
            val dao = db.library()
            if (dao.playlist(id) == null) throw PlaylistProblem("This playlist was removed. Return to Saved playlists.")
            val remaining = dao.entries(id).filterNot { it.mediaId == mediaId }
            dao.clearEntries(id)
            dao.addEntries(remaining.mapIndexed { index, entry -> entry.copy(position=index) })
        }
    }
    override suspend fun savePlaylist(playlist: Playlist) = write {
        database().library().savePlaylist(PlaylistEntity(playlist.id, playlist.name, playlist.createdAt))
    }
    override suspend fun addToPlaylist(playlistId: String, mediaId: String) = write {
        val dao = database().library()
        database().withTransaction {
            val current = dao.entries(playlistId)
            if (current.none { it.mediaId == mediaId }) dao.addEntries(listOf(PlaylistEntryEntity(playlistId, mediaId, (current.maxOfOrNull { it.position } ?: -1) + 1)))
        }
    }
    override suspend fun reorderPlaylist(playlistId: String, mediaIds: List<String>) = write { database().library().reorder(playlistId, mediaIds) }
    override suspend fun removePlaylist(playlistId: String) = write { database().library().removePlaylist(playlistId) }
    override suspend fun favorite(mediaId: String, addedAt: Long) = write {
        require(addedAt >= 0); database().library().favorite(FavoriteEntity(mediaId, addedAt))
    }
    override suspend fun watchLater(mediaId: String, addedAt: Long) = write {
        require(addedAt >= 0); database().library().watchLater(WatchLaterEntity(mediaId, addedAt))
    }
    override suspend fun recordHistory(event: HistoryEvent) = write {
        val source = requireNotNull(database().library().find(event.mediaId)).toDomain().source
        require(source !is YouTubeReference || event.positionMs == null)
        database().library().history(HistoryEntity(event.id, event.mediaId, event.watchedAt, event.positionMs))
    }
    override suspend fun clearHistory() = write { database().library().clearHistory() }
    override fun observeCollection(kind: SavedCollectionKind, query: LibraryQuery): Flow<LoadState<SavedCollectionPage>> = flow {
        val db = database(); val dao = db.library()
        // Room invalidates this observer on membership/media changes even when
        // counts are unchanged. Read each bounded page and counts atomically.
        emitAll(dao.observeSummary().map {
            db.withTransaction {
                LoadState.Ready(SavedCollectionPage(
                    dao.collectionPage(kind.name,query.text,query.sort.name,query.limit,query.offset).map { it.toDomain() },
                    dao.collectionCount(kind.name,query.text),dao.collectionCount(kind.name,""))) as LoadState<SavedCollectionPage>
            }
        })
    }.onStart { emit(LoadState.Loading) }.catch { cause ->
        if (cause is CancellationException) throw cause
        emit(LoadState.Failed("${kind.label} could not be loaded. Stored data has not been reset. Retry."))
    }
    override suspend fun setLocalMembership(kind: SavedCollectionKind, mediaId: String, present: Boolean, addedAt: Long) = write {
        val db = database(); val dao = db.library()
        db.withTransaction {
            if (present) {
                val item = dao.find(mediaId)?.toDomain()
                if (item == null) throw CollectionProblem("This Library entry was removed. Refresh Library and choose another item.")
                if (!SavedCollectionRules.playable(item)) throw CollectionProblem("Only imported audio/video can be added here. Existing external references are kept.")
                require(addedAt >= 0)
                when (kind) {
                    SavedCollectionKind.FAVORITES -> dao.addFavorite(FavoriteEntity(mediaId,addedAt))
                    SavedCollectionKind.WATCH_LATER -> dao.addWatchLater(WatchLaterEntity(mediaId,addedAt))
                }
            } else when (kind) {
                SavedCollectionKind.FAVORITES -> dao.removeFavorite(mediaId)
                SavedCollectionKind.WATCH_LATER -> dao.removeWatchLater(mediaId)
            }
        }
    }
    override suspend fun resolveMembers(kind: SavedCollectionKind, mediaIds: List<String>): List<MediaRecord> {
        require(mediaIds.size <= LocalPlaybackQueue.MAX_ITEMS)
        if (mediaIds.isEmpty()) return emptyList()
        val db = database()
        return db.withTransaction {
            val rows = db.library().collectionMembers(kind.name,mediaIds).associateBy { it.id }
            mediaIds.distinct().mapNotNull { rows[it]?.toDomain() }
        }
    }
    private suspend fun write(block: suspend () -> Unit): WriteResult = try {
        block(); WriteResult.Saved
    } catch (cause: Exception) {
        if (cause is CancellationException) throw cause
        WriteResult.Failed(if (cause is PlaylistProblem || cause is CollectionProblem) requireNotNull(cause.message) else "The change could not be saved. Stored media files were not deleted.")
    }
    override fun observeHistory(query: HistoryQuery): Flow<LoadState<HistoryPage>> = flow {
        val db=database();val dao=db.library()
        // Equal summary counts still invalidate when a latest-played time changes.
        emitAll(dao.observeSummary().map {
            db.withTransaction {LoadState.Ready(HistoryPage(
                dao.historyPage(query.text,query.limit,query.offset).map {PlayedItem(it.media.toDomain(),it.lastPlayedAt,it.positionMs)},
                dao.historyMatching(query.text),dao.historyMatching(""))) as LoadState<HistoryPage>}
        })
    }.onStart {emit(LoadState.Loading)}.catch {cause->
        if(cause is CancellationException)throw cause
        emit(LoadState.Failed("Playback history could not be loaded. Stored data has not been reset. Retry."))
    }
    override suspend fun historyItem(mediaId:String):PlayedItem? {
        val db=database();return db.withTransaction {
            val media=db.library().find(mediaId)?.toDomain() ?: return@withTransaction null
            db.library().latestHistory(mediaId)?.let {PlayedItem(media,it.watchedAt,it.positionMs)}
        }
    }
    override suspend fun recordPlayed(mediaId:String,playedAt:Long,positionMs:Long)=write {
        require(playedAt>=0&&positionMs>=0)
        val db=database();db.withTransaction {
            val dao=db.library();val item=dao.find(mediaId)?.toDomain() ?: return@withTransaction
            if(item.source !is LocalUri||item.kind==MediaKind.UNKNOWN)return@withTransaction
            val old=dao.latestHistory(mediaId)
            // Reuse a legacy event identity, consolidate only this item's metadata,
            // and never let an older delayed event replace a newer timestamp.
            val latest=HistoryEntity(old?.id ?: java.util.UUID.randomUUID().toString(),mediaId,
                maxOf(playedAt,old?.watchedAt ?: 0),if(old!=null&&old.watchedAt>playedAt)old.positionMs else positionMs)
            dao.saveLatestHistory(latest);dao.removeOlderHistory(mediaId,latest.id)
        }
    }
    override suspend fun removeHistory(mediaId:String)=write {database().library().removeHistory(mediaId)}

}
