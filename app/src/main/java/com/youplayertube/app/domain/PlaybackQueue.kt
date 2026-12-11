package com.youplayertube.app.domain

/** Immutable ordered local-media plan. It owns no files, grants or Library rows. */
class LocalPlaybackQueue private constructor(val items: List<MediaRecord>) {
    fun moved(id: String, to: Int): LocalPlaybackQueue {
        val from = items.indexOfFirst { it.id == id }
        require(from >= 0 && to in items.indices)
        val changed = items.toMutableList()
        changed.add(to, changed.removeAt(from))
        return of(changed)
    }
    fun without(id: String) = of(items.filterNot { it.id == id })
    companion object {
        const val MAX_ITEMS = 100
        fun of(items: List<MediaRecord>): LocalPlaybackQueue {
            require(items.size <= MAX_ITEMS) { "Select at most $MAX_ITEMS items" }
            require(items.all { it.source is LocalUri && it.kind in listOf(MediaKind.AUDIO, MediaKind.VIDEO) }) { "Queue accepts imported local audio/video only" }
            return LocalPlaybackQueue(items.distinctBy { it.id }.toList())
        }
    }
}

data class PlaybackQueueState(
    val items: List<MediaRecord> = emptyList(), val currentId: String? = null,
    val failures: Map<String, String> = emptyMap(), val message: String? = null,
    val loading: Boolean = false, val launchToken: String? = null,
) {
    val currentIndex get() = items.indexOfFirst { it.id == currentId }
    val hasPrevious get() = currentIndex > 0
    val hasNext get() = currentIndex >= 0 && currentIndex < items.lastIndex
}
