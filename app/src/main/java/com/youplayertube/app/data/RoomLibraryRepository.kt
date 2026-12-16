package com.youplayertube.app.data

import com.youplayertube.app.data.local.*
import androidx.room.withTransaction
import com.youplayertube.app.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*

class RoomLibraryRepository(private val database: () -> YouPlayerTubeDatabase) : LibraryRepository, CollectionRepository {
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
                    counts.favorites, counts.watchLater, counts.history), items, matches)) as LoadState<LibraryData>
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
    override suspend fun savePlaylist(playlist: Playlist) = write {
        database().library().savePlaylist(PlaylistEntity(playlist.id, playlist.name, playlist.createdAt))
    }
    override suspend fun addToPlaylist(playlistId: String, mediaId: String) = write {
        val dao = database().library()
        database().withTransaction {
            val current = dao.entries(playlistId)
            if (current.none { it.mediaId == mediaId }) dao.addEntries(listOf(PlaylistEntryEntity(playlistId, mediaId, current.size)))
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
    private suspend fun write(block: suspend () -> Unit): WriteResult = try {
        block(); WriteResult.Saved
    } catch (cause: Exception) {
        if (cause is CancellationException) throw cause
        WriteResult.Failed("The change could not be saved. Stored media files were not deleted.")
    }
}
