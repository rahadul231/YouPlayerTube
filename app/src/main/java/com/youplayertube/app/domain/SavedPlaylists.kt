package com.youplayertube.app.domain

import kotlinx.coroutines.flow.Flow

data class PlaylistSummary(val playlist: Playlist, val itemCount: Int)
data class SavedPlaylist(val playlist: Playlist, val items: List<MediaRecord>)

/** Durable definitions only; playing creates an independent existing-engine queue. */
interface SavedPlaylistRepository {
    fun observePlaylists(): Flow<LoadState<List<PlaylistSummary>>>
    fun observePlaylist(id: String): Flow<LoadState<SavedPlaylist?>>
    suspend fun savePlaylist(playlist: Playlist): WriteResult
    suspend fun renamePlaylist(id: String, name: String): WriteResult
    suspend fun addLocalPlaylistItems(id: String, mediaIds: List<String>): WriteResult
    suspend fun movePlaylistItem(id: String, mediaId: String, delta: Int): WriteResult
    suspend fun removePlaylistItem(id: String, mediaId: String): WriteResult
    suspend fun removePlaylist(playlistId: String): WriteResult
}

class PlaylistProblem(message: String) : IllegalArgumentException(message)
object SavedPlaylistRules {
    const val MAX_ITEMS = LocalPlaybackQueue.MAX_ITEMS
    fun name(raw: String): String = raw.trim().also {
        if (it.isEmpty() || it.length > 200) throw PlaylistProblem("Enter a playlist name of 1–200 characters.")
    }
    fun appended(current: List<String>, incoming: List<String>): List<String> {
        val next = (current + incoming).distinct()
        // Legacy definitions are never truncated. An unchanged duplicate add is safe.
        if (next.size > current.size && next.size > MAX_ITEMS)
            throw PlaylistProblem("A saved playlist supports up to $MAX_ITEMS items. Existing entries are kept.")
        return next
    }
    fun moved(current: List<String>, id: String, delta: Int): List<String> {
        val from = current.indexOf(id)
        if (delta !in listOf(-1,1) || from < 0 || from + delta !in current.indices)
            throw PlaylistProblem("The playlist changed. Refresh it and try again.")
        return current.toMutableList().apply { add(from + delta, removeAt(from)) }
    }
}
