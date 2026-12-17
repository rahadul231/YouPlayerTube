package com.youplayertube.app.domain

import kotlinx.coroutines.flow.Flow

enum class SavedCollectionKind(val label: String) {
    FAVORITES("Favorites"), WATCH_LATER("Watch Later")
}
data class CollectionMembership(val favorite: Boolean = false, val watchLater: Boolean = false) {
    fun contains(kind: SavedCollectionKind) = when (kind) {
        SavedCollectionKind.FAVORITES -> favorite
        SavedCollectionKind.WATCH_LATER -> watchLater
    }
}
data class SavedCollectionPage(val items: List<MediaRecord>, val totalMatches: Int, val totalItems: Int)

/** Membership is durable metadata. Queue launch takes a separate, bounded snapshot. */
interface SavedCollectionRepository {
    fun observeCollection(kind: SavedCollectionKind, query: LibraryQuery): Flow<LoadState<SavedCollectionPage>>
    suspend fun setLocalMembership(kind: SavedCollectionKind, mediaId: String, present: Boolean, addedAt: Long): WriteResult
    suspend fun resolveMembers(kind: SavedCollectionKind, mediaIds: List<String>): List<MediaRecord>
}
class CollectionProblem(message: String) : IllegalArgumentException(message)
object SavedCollectionRules {
    fun playable(item: MediaRecord) = localPlaybackSource(item) != null && item.kind != MediaKind.UNKNOWN
    fun selected(current: List<String>, item: MediaRecord): List<String> {
        if (!playable(item)) return current
        if (item.id in current) return current - item.id
        if (current.size >= LocalPlaybackQueue.MAX_ITEMS)
            throw CollectionProblem("Select at most ${LocalPlaybackQueue.MAX_ITEMS} items. Other collection entries are kept.")
        return current + item.id
    }
}
