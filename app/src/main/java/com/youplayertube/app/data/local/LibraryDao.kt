package com.youplayertube.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
abstract class LibraryDao {
    @Query("SELECT * FROM media_items WHERE instr(lower(title), lower(:text)) > 0 ORDER BY CASE WHEN :sort = 'NAME' THEN lower(title) END ASC, CASE WHEN :sort = 'TYPE' THEN kind END ASC, CASE WHEN :sort = 'DATE' THEN createdAt END DESC, id ASC LIMIT :limit")
    abstract fun observeItems(text: String, sort: String, limit: Int): Flow<List<MediaEntity>>
    // Page reads and their count are consumed in one repository transaction. The
    // stable ID tie-breaker prevents equal names/dates/types changing order per page.
    @Query("SELECT * FROM media_items WHERE instr(lower(title), lower(:text)) > 0 ORDER BY CASE WHEN :sort = 'NAME' THEN lower(title) END ASC, CASE WHEN :sort = 'TYPE' THEN kind END ASC, CASE WHEN :sort = 'DATE' THEN createdAt END DESC, id ASC LIMIT :limit OFFSET :offset")
    abstract suspend fun pageItems(text: String, sort: String, limit: Int, offset: Int): List<MediaEntity>
    @Query("SELECT count(*) FROM media_items WHERE instr(lower(title), lower(:text)) > 0")
    abstract suspend fun countMatching(text: String): Int
    @Query("SELECT (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='VIDEO') AS videos, (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='AUDIO') AS music, (SELECT count(*) FROM playlists) AS playlists, (SELECT count(*) FROM favorites) AS favorites, (SELECT count(*) FROM watch_later) AS watchLater, (SELECT count(DISTINCT mediaId) FROM history_entries) AS history")
    abstract suspend fun summaryNow(): SummaryRow
    @Query("SELECT * FROM media_items WHERE id = :id") abstract suspend fun find(id: String): MediaEntity?
    @Query("SELECT * FROM media_items WHERE sourceKey = :key") abstract suspend fun findBySource(key: String): MediaEntity?
    @Query("SELECT * FROM media_items") abstract suspend fun all(): List<MediaEntity>
    @Upsert abstract suspend fun save(entity: MediaEntity)
    @Query("UPDATE media_items SET sourceKey=:key, localUri=:uri, title=:title, kind=:kind, updatedAt=:updatedAt, mime=:mime, durationMs=:duration, sizeBytes=:size WHERE id=:id AND sourceType='LOCAL' AND sourceKey=:expected")
    abstract suspend fun relink(id: String, expected: String, key: String, uri: String, title: String,
        kind: String, updatedAt: Long, mime: String?, duration: Long?, size: Long?): Int
    @Query("DELETE FROM media_items WHERE id = :id") abstract suspend fun remove(id: String)
    @Query("SELECT (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='VIDEO') AS videos, (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='AUDIO') AS music, (SELECT count(*) FROM playlists) AS playlists, (SELECT count(*) FROM favorites) AS favorites, (SELECT count(*) FROM watch_later) AS watchLater, (SELECT count(DISTINCT mediaId) FROM history_entries) AS history")
    abstract fun observeSummary(): Flow<SummaryRow>
    @Query("SELECT p.id,p.name,p.createdAt,count(e.mediaId) AS itemCount FROM playlists p LEFT JOIN playlist_entries e ON e.playlistId=p.id LEFT JOIN media_items m ON m.id=e.mediaId GROUP BY p.id ORDER BY lower(p.name),p.id")
    abstract fun observePlaylists(): Flow<List<PlaylistSummaryRow>>
    @Query("SELECT * FROM playlists WHERE id=:id") abstract suspend fun playlist(id: String): PlaylistEntity?
    @Query("UPDATE playlists SET name=:name WHERE id=:id") abstract suspend fun renamePlaylist(id: String, name: String): Int
    @Upsert abstract suspend fun savePlaylist(entity: PlaylistEntity)
    @Query("DELETE FROM playlists WHERE id=:id") abstract suspend fun removePlaylist(id: String)
    @Insert abstract suspend fun addEntries(entries: List<PlaylistEntryEntity>)
    @Query("SELECT * FROM playlist_entries WHERE playlistId=:id ORDER BY position") abstract suspend fun entries(id: String): List<PlaylistEntryEntity>
    @Query("DELETE FROM playlist_entries WHERE playlistId=:id") abstract suspend fun clearEntries(id: String)
    @Upsert abstract suspend fun favorite(entity: FavoriteEntity)
    @Upsert abstract suspend fun watchLater(entity: WatchLaterEntity)
    // IGNORE retains the first addedAt on repeated adds; a toggle must not rewrite
    // the Library row or reorder an existing membership as a side effect.
    @Insert(onConflict = OnConflictStrategy.IGNORE) abstract suspend fun addFavorite(entity: FavoriteEntity): Long
    @Insert(onConflict = OnConflictStrategy.IGNORE) abstract suspend fun addWatchLater(entity: WatchLaterEntity): Long
    @Query("DELETE FROM favorites WHERE mediaId=:id") abstract suspend fun removeFavorite(id: String)
    @Query("DELETE FROM watch_later WHERE mediaId=:id") abstract suspend fun removeWatchLater(id: String)
    @Query("SELECT m.id AS mediaId, EXISTS(SELECT 1 FROM favorites f WHERE f.mediaId=m.id) AS favorite, EXISTS(SELECT 1 FROM watch_later w WHERE w.mediaId=m.id) AS watchLater FROM media_items m WHERE m.id IN (:ids)")
    abstract suspend fun membershipRows(ids: List<String>): List<CollectionMembershipRow>
    @Query("SELECT m.* FROM media_items m WHERE m.id IN (SELECT mediaId FROM favorites WHERE :collection='FAVORITES' UNION ALL SELECT mediaId FROM watch_later WHERE :collection='WATCH_LATER') AND instr(lower(m.title),lower(:text))>0 ORDER BY CASE WHEN :sort='NAME' THEN lower(m.title) END ASC, CASE WHEN :sort='TYPE' THEN m.kind END ASC, CASE WHEN :sort='DATE' THEN m.createdAt END DESC, m.id ASC LIMIT :limit OFFSET :offset")
    abstract suspend fun collectionPage(collection: String, text: String, sort: String, limit: Int, offset: Int): List<MediaEntity>
    @Query("SELECT count(*) FROM media_items m WHERE m.id IN (SELECT mediaId FROM favorites WHERE :collection='FAVORITES' UNION ALL SELECT mediaId FROM watch_later WHERE :collection='WATCH_LATER') AND instr(lower(m.title),lower(:text))>0")
    abstract suspend fun collectionCount(collection: String, text: String): Int
    @Query("SELECT m.* FROM media_items m WHERE m.id IN (:ids) AND m.id IN (SELECT mediaId FROM favorites WHERE :collection='FAVORITES' UNION ALL SELECT mediaId FROM watch_later WHERE :collection='WATCH_LATER')")
    abstract suspend fun collectionMembers(collection: String, ids: List<String>): List<MediaEntity>
    @Query("SELECT * FROM history_entries WHERE mediaId=:id ORDER BY watchedAt DESC,id DESC LIMIT 1")
    abstract suspend fun latestHistory(id: String): HistoryEntity?
    @Upsert abstract suspend fun saveLatestHistory(entity: HistoryEntity)
    @Query("DELETE FROM history_entries WHERE mediaId=:id AND id!=:keep")
    abstract suspend fun removeOlderHistory(id: String, keep: String)
    @Query("DELETE FROM history_entries WHERE mediaId=:id") abstract suspend fun removeHistory(id: String)
    @Query("SELECT m.*, h.watchedAt AS lastPlayedAt,h.positionMs AS positionMs FROM media_items m JOIN history_entries h ON h.mediaId=m.id WHERE h.id=(SELECT e.id FROM history_entries e WHERE e.mediaId=m.id ORDER BY e.watchedAt DESC,e.id DESC LIMIT 1) AND instr(lower(m.title),lower(:text))>0 ORDER BY h.watchedAt DESC,m.id ASC LIMIT :limit OFFSET :offset")
    abstract suspend fun historyPage(text:String,limit:Int,offset:Int): List<PlayedRow>
    @Query("SELECT count(DISTINCT h.mediaId) FROM history_entries h JOIN media_items m ON m.id=h.mediaId WHERE instr(lower(m.title),lower(:text))>0")
    abstract suspend fun historyMatching(text:String):Int
    @Insert abstract suspend fun history(entity: HistoryEntity)
    @Query("DELETE FROM history_entries") abstract suspend fun clearHistory()
    @Query("SELECT count(*) FROM history_entries") abstract suspend fun historyCount(): Int
    @Transaction open suspend fun reorder(id: String, orderedIds: List<String>) {
        require(orderedIds.distinct().size == orderedIds.size)
        require(entries(id).map { it.mediaId }.toSet() == orderedIds.toSet())
        // Position is unique per playlist: swapping rows in place can collide.
        // Complete-membership validation plus one transaction prevents lost entries
        // while rebuilding their positions; rollback restores the original ordering.
        clearEntries(id)
        addEntries(orderedIds.mapIndexed { index, mediaId -> PlaylistEntryEntity(id, mediaId, index) })
    }
}
data class SummaryRow(val videos: Int, val music: Int, val playlists: Int, val favorites: Int, val watchLater: Int, val history: Int)

data class PlaylistSummaryRow(val id: String, val name: String, val createdAt: Long, val itemCount: Int)
data class CollectionMembershipRow(val mediaId: String, val favorite: Boolean, val watchLater: Boolean)

data class PlayedRow(@Embedded val media: MediaEntity, val lastPlayedAt: Long, val positionMs: Long?)
