package com.youplayertube.app.platform.playback

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.PlaybackUiState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

/** One application-scoped decoder and native Media3 playlist, independent of Activity/surfaces. */
class PlaybackEngine(context: Context, preferences: PreferencesRepository, private val library: LibraryRepository, private val history: PlaybackHistoryRecorder) {
    private val context = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val handler = Handler(Looper.getMainLooper())
    private var plan = LocalPlaybackQueue.of(emptyList())
    private val failures = linkedMapOf<String,String>()
    private var message: String? = null
    private var loading = false
    private var launchToken: String? = null
    private var loadJob: Job? = null
    private var loadSequence = 0L
    private var generation = 0L
    private var historyTransition = 0L
    private var pendingFailure: Pair<String,Long>? = null
    private var direction = 1
    private var stopEpoch = 0
    // Retain the native playlist/position, not paused codecs in an invisible task.
    private var preparationSuspended = false
    var backgroundEnabled = false
        private set
    var pictureInPicture = false
        private set
    var foreground = false
        private set
    val player: ExoPlayer = (if (Build.VERSION.SDK_INT >= 37)
        api37PlayerBuilder(this.context)
        else ExoPlayer.Builder(this.context))
        .setSeekBackIncrementMs(10_000).setSeekForwardIncrementMs(10_000).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(),true)
            setHandleAudioBecomingNoisy(true)
        }
    val currentId get() = player.currentMediaItem?.mediaId
    val record get() = plan.items.firstOrNull { it.id == currentId }
    val playingIntent get() = player.playWhenReady && player.playbackState != Player.STATE_ENDED
    val hasPrevious get() = plan.items.indexOfFirst { it.id == currentId } > 0
    val hasNext get() = plan.items.indexOfFirst { it.id == currentId }.let { it >= 0 && it < plan.items.lastIndex }
    private val mutableState = MutableStateFlow(PlaybackUiState())
    val state = mutableState.asStateFlow()
    private val mutableQueue = MutableStateFlow(PlaybackQueueState())
    val queue = mutableQueue.asStateFlow()
    private val progress = object : Runnable {
        override fun run() { publish(); if (currentId != null) handler.postDelayed(this,250) }
    }
    private val listener = object : Player.Listener {
        override fun onMediaItemTransition(item: MediaItem?, reason: Int) {
            historyTransition++
            if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) direction = 1
            item?.mediaId?.takeIf { failures.containsKey(it) }?.let { scheduleSkip(it) }
        }
        override fun onPlayerError(error: PlaybackException) {
            currentId?.let { id ->
                failures[id] = "Unavailable or unsupported file. Library entry and original file are kept."
                message = "Skipped ${record?.title ?: "an unavailable item"}. Check or locate it in Library."
                scheduleSkip(id)
            }
        }
        override fun onEvents(player: Player, events: Player.Events) {
            // Native actual-playing state covers all entry points and the service;
            // view binding, opening paused items and progress ticks do not record.
            val actual=player.isPlaying&&(player.currentTracks.isTypeSelected(C.TRACK_TYPE_AUDIO)||player.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO))
            history.onPlayback(record,actual,historyTransition,player.currentPosition)
            publish()
        }
    }
    init {
        updateVideoVisibility()
        player.setWakeMode(C.WAKE_MODE_LOCAL)
        player.addListener(listener)
        scope.launch {
            try { preferences.preferences.collectLatest { prefs ->
                backgroundEnabled = prefs.backgroundPlayback
                if (backgroundEnabled) ensureService() else {
                    if (!foreground && !pictureInPicture) suspendPreparation()
                    context.stopService(Intent(this@PlaybackEngine.context,LocalMediaService::class.java))
                }
                publish()
            } } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                backgroundEnabled = false; player.pause()
                context.stopService(Intent(this@PlaybackEngine.context,LocalMediaService::class.java)); publish()
            }
        }
    }
    // A stopped/finished Activity can lose its Surface before the next decoder frame.
    // Keep audio/playlist/position in this player, but release offscreen video decoding.
    // Re-enabling the track when visible preserves the existing playWhenReady intent.
    private fun updateVideoVisibility() {
        val disabled = !foreground && !pictureInPicture
        if (player.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_VIDEO) != disabled)
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                .setTrackTypeDisabled(C.TRACK_TYPE_VIDEO,disabled).build()
    }
    fun markPictureInPicture(visible: Boolean) { pictureInPicture = visible; updateVideoVisibility() }
    fun markForeground(visible: Boolean) {
        foreground = visible
        if (!visible) pauseForBackground()
        updateVideoVisibility()
        if (visible && preparationSuspended) {
            preparationSuspended = false
            player.prepare() // stop() retained the playlist/index/position and paused intent.
        } else if (!visible && !pictureInPicture && !backgroundEnabled) suspendPreparation()
    }
    private fun suspendPreparation() {
        player.pause()
        if (currentId != null && player.playerError == null &&
            player.playbackState != Player.STATE_IDLE && player.playbackState != Player.STATE_ENDED) {
            preparationSuspended = true
            player.stop() // Release decoder resources without clearing items or seeking.
        }
    }
    /** A finishing window will never reuse its PlayerView. Drain its surface detach now. */
    fun detachFinishingWindow() { player.clearVideoSurface() }
    private fun ensureService() {
        if (backgroundEnabled && record != null && foreground && player.playWhenReady)
            runCatching { ContextCompat.startForegroundService(context,Intent(context,LocalMediaService::class.java)) }
                .onFailure { player.pause(); message = "Background playback could not start. Return to the player and retry." }
    }
    private fun publish() {
        val id = currentId
        // Track snapshots can briefly describe the disabled video renderer while
        // a visible Activity is attaching. Capability inference is advisory only;
        // actual PlayerErrors drive bounded queue failure/skip behavior.
        val unsupportedVideo = (foreground || pictureInPicture) &&
            player.playbackState == Player.STATE_READY && record?.kind == MediaKind.VIDEO &&
            !player.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_VIDEO) &&
            player.currentTracks.containsType(C.TRACK_TYPE_VIDEO) &&
            !player.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO) &&
            !player.currentTracks.isTypeSupported(C.TRACK_TYPE_VIDEO)
        mutableState.value = PlaybackUiState(player.currentPosition.coerceAtLeast(0),
            player.duration.takeIf { it > 0 } ?: 0, playingIntent,
            player.playbackState == Player.STATE_BUFFERING, player.isCurrentMediaItemSeekable,
            failures[id]?.takeIf { player.playerError != null },stopEpoch,record,
            if (unsupportedVideo) "Video codec is unavailable on this device. Audio may still play; Library entry is kept." else null)
        mutableQueue.value = PlaybackQueueState(plan.items,id,failures.toMap(),message,loading,launchToken)
    }
    private fun scheduleSkip(id: String) {
        val key = id to generation
        if (pendingFailure == key) return
        pendingFailure = key
        handler.post {
            if (pendingFailure == key) pendingFailure = null
            // Codec failures are posted asynchronously; an old callback must not
            // advance a newly loaded queue or a different item selected meanwhile.
            if (generation != key.second || currentId != id) return@post
            val start = plan.items.indexOfFirst { it.id == id }
            var next = start + direction
            while (next in plan.items.indices && failures.containsKey(plan.items[next].id)) next += direction
            if (next in plan.items.indices) {
                val intent = player.playWhenReady && (foreground || pictureInPicture || backgroundEnabled)
                player.seekToDefaultPosition(next); player.prepare(); player.playWhenReady = intent
            } else {
                player.pause()
                message = "No further readable item in this direction. Retry an item or edit the queue; all Library entries are kept."
            }
            publish()
        }
    }
    private fun cancelLoad() { loadJob?.cancel(); loadJob = null; loadSequence++; loading = false }
    /** Library IDs are resolved afresh; a database error leaves the previous queue untouched. */
    fun startLibraryQueue(ids: List<String>) {
        cancelLoad()
        if (ids.isEmpty() || ids.size > LocalPlaybackQueue.MAX_ITEMS) {
            message = "Select 1–${LocalPlaybackQueue.MAX_ITEMS} local items for the queue."; publish(); return
        }
        val request = loadSequence
        loading = true; message = null; publish()
        loadJob = scope.launch {
            try {
                val records = ids.distinct().mapNotNull { library.find(it) }
                if (request != loadSequence) return@launch
                if (records.isEmpty()) { message = "Selected entries are no longer in Library. Your existing queue is kept."; return@launch }
                val changed = LocalPlaybackQueue.of(records)
                replace(changed,0,true)
                if (records.size != ids.distinct().size) message = "Some selected entries left Library and were skipped."
                launchToken = java.util.UUID.randomUUID().toString()
            } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                message = "Queue could not be loaded. Choose imported local audio/video; the existing queue and Library are kept."
            } finally {
                if (request == loadSequence) { loading = false; publish() }
            }
        }
    }
    private fun replace(changed: LocalPlaybackQueue, position: Long, autoplay: Boolean) {
        preparationSuspended = false
        generation++; direction = 1; pendingFailure = null
        plan = changed; failures.clear(); message = null
        player.setMediaItems(changed.items.map { item ->
            MediaItem.Builder().setMediaId(item.id).setUri((item.source as LocalUri).uri)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(item.title).build()).build()
        },0,position.coerceAtLeast(0))
        preparationSuspended = !foreground && !pictureInPicture && !backgroundEnabled
        if (!preparationSuspended) player.prepare()
        // A delayed Library read may finish after Home/lock. Starting a new decoder
        // then must not bypass pause-on-leave or start a new background service illegally.
        player.playWhenReady = autoplay && (foreground || pictureInPicture)
        if (autoplay && !foreground && !pictureInPicture) message = "Queue ready. Return to the player and tap Play."
        ensureService(); handler.removeCallbacks(progress); handler.post(progress); publish()
    }
    /** Binding recreation to the already current item never replaces its native playlist. */
    fun open(record: MediaRecord, position: Long, autoplay: Boolean) {
        if (localPlaybackSource(record) == null) return
        if (currentId == record.id) { if (autoplay) playFromControl(); return }
        if (record.kind == MediaKind.UNKNOWN) { message = "Media type is unknown. Locate a readable audio/video file in Library."; publish(); return }
        cancelLoad(); launchToken = null
        replace(LocalPlaybackQueue.of(listOf(record)),position,autoplay)
    }
    fun next() { if (hasNext) jumpTo(plan.items[plan.items.indexOfFirst { it.id == currentId }+1].id,playingIntent,1) }
    fun previous() { if (hasPrevious) jumpTo(plan.items[plan.items.indexOfFirst { it.id == currentId }-1].id,playingIntent,-1) }
    fun jumpTo(id: String, autoplay: Boolean = true, step: Int = 1): Boolean {
        val index = plan.items.indexOfFirst { it.id == id }
        if (index < 0) { message = "That item is no longer in the queue."; publish(); return false }
        cancelLoad(); generation++; direction = step; pendingFailure = null
        failures.remove(id); message = null
        if (id != currentId) player.seekToDefaultPosition(index)
        if (player.playerError != null || player.playbackState == Player.STATE_IDLE) player.prepare()
        if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
        player.playWhenReady = autoplay
        ensureService(); publish(); return true
    }
    fun moveQueueItem(id: String, to: Int) {
        val from = plan.items.indexOfFirst { it.id == id }
        if (from < 0 || to !in plan.items.indices || from == to) return
        cancelLoad(); plan = plan.moved(id,to)
        player.moveMediaItem(from,to); publish()
    }
    fun removeQueueItem(id: String) {
        val index = plan.items.indexOfFirst { it.id == id }
        if (index < 0) return
        cancelLoad()
        val wasCurrent = currentId == id
        val intent = playingIntent
        plan = plan.without(id); failures.remove(id)
        if (plan.items.isEmpty()) { close(); return }
        if (wasCurrent) { generation++; direction = 1; pendingFailure = null }
        player.removeMediaItem(index)
        if (wasCurrent) {
            player.seekToDefaultPosition(index.coerceAtMost(plan.items.lastIndex))
            player.prepare(); player.playWhenReady = intent
        }
        publish()
    }
    /** Library owns grants. Its explicit removal/relink invalidates every queued old reference. */
    fun invalidateLibraryItem(id: String) {
        val wasLoading = loading
        cancelLoad()
        if (currentId == id) close() else removeQueueItem(id)
        if (wasLoading) message = "Library changed while loading. Select the queue again."
        publish()
    }
    fun playFromControl() {
        if (record == null) return
        if (player.playerError != null || failures.containsKey(currentId)) { retry(); return }
        if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
        player.play(); ensureService(); publish()
    }
    fun pause() { player.pause(); publish() }
    fun togglePlay() { if (playingIntent) pause() else playFromControl() }
    fun seekTo(position: Long) { player.seekTo(position.coerceAtLeast(0)); publish() }
    fun seekBack() { player.seekBack(); publish() }
    fun seekForward() { player.seekForward(); publish() }
    fun retry() {
        if (record == null) return
        generation++; pendingFailure = null; failures.remove(currentId); message = null
        player.prepare(); player.play(); ensureService(); publish()
    }
    fun pauseForBackground() { if (!backgroundEnabled && !pictureInPicture) pause() }
    fun close() {
        preparationSuspended = false
        cancelLoad(); generation++; pendingFailure = null
        pictureInPicture = false
        if (record != null || currentId != null) stopEpoch++
        plan = LocalPlaybackQueue.of(emptyList()); failures.clear(); message = null; launchToken = null
        handler.removeCallbacks(progress)
        player.pause(); player.stop(); player.clearMediaItems(); publish()
        context.stopService(Intent(context,LocalMediaService::class.java))
    }
    fun release() { scope.cancel(); handler.removeCallbacksAndMessages(null); player.removeListener(listener); player.release() }
}
