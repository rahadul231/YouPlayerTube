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
    @Query("SELECT (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='VIDEO') AS videos, (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='AUDIO') AS music, (SELECT count(*) FROM playlists) AS playlists, (SELECT count(*) FROM favorites) AS favorites, (SELECT count(*) FROM watch_later) AS watchLater, (SELECT count(*) FROM history_entries) AS history")
    abstract suspend fun summaryNow(): SummaryRow
    @Query("SELECT * FROM media_items WHERE id = :id") abstract suspend fun find(id: String): MediaEntity?
    @Query("SELECT * FROM media_items WHERE sourceKey = :key") abstract suspend fun findBySource(key: String): MediaEntity?
    @Query("SELECT * FROM media_items") abstract suspend fun all(): List<MediaEntity>
    @Upsert abstract suspend fun save(entity: MediaEntity)
    @Query("UPDATE media_items SET sourceKey=:key, localUri=:uri, title=:title, kind=:kind, updatedAt=:updatedAt, mime=:mime, durationMs=:duration, sizeBytes=:size WHERE id=:id AND sourceType='LOCAL' AND sourceKey=:expected")
    abstract suspend fun relink(id: String, expected: String, key: String, uri: String, title: String,
        kind: String, updatedAt: Long, mime: String?, duration: Long?, size: Long?): Int
    @Query("DELETE FROM media_items WHERE id = :id") abstract suspend fun remove(id: String)
    @Query("SELECT (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='VIDEO') AS videos, (SELECT count(*) FROM media_items WHERE sourceType='LOCAL' AND kind='AUDIO') AS music, (SELECT count(*) FROM playlists) AS playlists, (SELECT count(*) FROM favorites) AS favorites, (SELECT count(*) FROM watch_later) AS watchLater, (SELECT count(*) FROM history_entries) AS history")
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
