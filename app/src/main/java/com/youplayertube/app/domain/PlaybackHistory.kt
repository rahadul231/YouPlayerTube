package com.youplayertube.app.domain

import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*

data class HistoryQuery(val text: String = "", val offset: Int = 0, val limit: Int = LibraryQuery.PAGE_SIZE) {
    init { require(text.length<=200); require(offset>=0); require(limit in 1..LibraryQuery.PAGE_SIZE) }
}
data class PlayedItem(val media: MediaRecord, val lastPlayedAt: Long, val positionMs: Long?)
data class HistoryPage(val items: List<PlayedItem>, val totalMatches: Int, val totalItems: Int)
interface PlaybackHistoryRepository {
    fun observeHistory(query: HistoryQuery): Flow<LoadState<HistoryPage>>
    suspend fun historyItem(mediaId: String): PlayedItem?
    /** Missing/nonlocal/unknown Library IDs are no-ops, never recreated or reclassified. */
    suspend fun recordPlayed(mediaId: String, playedAt: Long, positionMs: Long): WriteResult
    suspend fun removeHistory(mediaId: String): WriteResult
    suspend fun clearHistory(): WriteResult
}

/** App lifetime, shared by the engine and history UI; never Activity-owned. */
class PlaybackHistoryRecorder(private val repository: PlaybackHistoryRepository,
    private val preferences: PreferencesRepository, scope: CoroutineScope,
    private val now: () -> Long = System::currentTimeMillis) {
    private data class Visit(val id: String, val transition: Long)
    private data class Operation(val action: suspend () -> WriteResult, val reply: CompletableDeferred<WriteResult>? = null)
    // Only actual play edges and explicit edits enter this FIFO, not progress ticks.
    // Clear/remove therefore follow all earlier writes without late resurrection.
    private val operations = Channel<Operation>(Channel.UNLIMITED)
    private var playingVisit: Visit? = null
    private val mutableWarning=MutableStateFlow<String?>(null)
    val warning=mutableWarning.asStateFlow()
    init {
        scope.launch {
            for(op in operations) {
                val result=try {op.action()} catch(cause:Exception) {
                    if(cause is CancellationException)throw cause
                    WriteResult.Failed("History or its setting could not be saved. Playback, Library and original files are kept. Retry.")
                }
                mutableWarning.value=(result as? WriteResult.Failed)?.message
                op.reply?.complete(result)
            }
        }
    }
    fun onPlayback(item: MediaRecord?, isPlaying: Boolean, transition: Long, positionMs: Long) {
        val visit=item?.takeIf {it.source is LocalUri&&it.kind!=MediaKind.UNKNOWN&&isPlaying}?.let {Visit(it.id,transition)}
        if(playingVisit==visit)return
        playingVisit=visit
        if(visit==null)return
        val at=now().coerceAtLeast(0)
        operations.trySend(Operation({
            // Read the durable flag at execution, not a stale UI snapshot. A read
            // failure fails closed; neither fabricated defaults nor database reset.
            if(preferences.preferences.first().historyRecording) repository.recordPlayed(visit.id,at,positionMs.coerceAtLeast(0))
            else WriteResult.Saved
        }))
    }
    private suspend fun change(action: suspend () -> WriteResult): WriteResult {
        val reply=CompletableDeferred<WriteResult>()
        operations.send(Operation(action,reply));return reply.await()
    }
    suspend fun remove(id:String)=change {repository.removeHistory(id)}
    suspend fun clear()=change {repository.clearHistory()}
    suspend fun setRecording(enabled:Boolean)=change {preferences.setHistoryRecording(enabled);WriteResult.Saved}
}
