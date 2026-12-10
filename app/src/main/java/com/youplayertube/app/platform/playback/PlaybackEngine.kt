package com.youplayertube.app.platform.playback

import com.youplayertube.app.ui.PlaybackUiState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import android.content.Intent
import androidx.core.content.ContextCompat

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import com.youplayertube.app.domain.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Application-scoped local engine; owns no Activity or Surface. */
class PlaybackEngine(context: Context, preferences: PreferencesRepository) {
    private val context = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    var backgroundEnabled = false
        private set
    var pictureInPicture = false
        private set
    fun markPictureInPicture(visible: Boolean) { pictureInPicture = visible }
    var foreground = false
        private set
    var record: MediaRecord? = null
        private set
    private var stopEpoch = 0
    fun markForeground(visible: Boolean) { foreground = visible; if (!visible && !backgroundEnabled) pauseForBackground() }
    private fun ensureService() {
        if (backgroundEnabled && record != null && foreground && player.playWhenReady)
            runCatching { ContextCompat.startForegroundService(context, Intent(context, LocalMediaService::class.java)) }
                .onFailure { player.pause() }
    }
    val player: ExoPlayer = ExoPlayer.Builder(context.applicationContext)
        .setSeekBackIncrementMs(10_000).setSeekForwardIncrementMs(10_000).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
            setHandleAudioBecomingNoisy(true)
        }
    var currentId: String? = null
        private set
    private var expectedVideo = false
    private val mutableState = MutableStateFlow(PlaybackUiState())
    val state = mutableState.asStateFlow()
    private val handler = Handler(Looper.getMainLooper())
    private val progress = object : Runnable {
        override fun run() { publish(); if (currentId != null) handler.postDelayed(this, 250) }
    }
    private val listener = object : Player.Listener {
        override fun onEvents(player: Player, events: Player.Events) { publish() }
    }
    init {
        player.setWakeMode(C.WAKE_MODE_LOCAL)
        player.addListener(listener)
        scope.launch {
            try { preferences.preferences.collectLatest {
                backgroundEnabled = it.backgroundPlayback
                if (backgroundEnabled) ensureService() else {
                    if (!foreground) player.pause()
                    context.stopService(Intent(context, LocalMediaService::class.java))
                }
                publish()
            } } catch (failure: Exception) {
                if (failure is CancellationException) throw failure
                backgroundEnabled = false; player.pause()
                context.stopService(Intent(context, LocalMediaService::class.java)); publish()
            }
        }
    }
    private fun publish() {
        if (player.playbackState == Player.STATE_READY && expectedVideo && !player.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO) && player.playWhenReady) player.pause()
        mutableState.value = PlaybackUiState(player.currentPosition.coerceAtLeast(0),
            player.duration.takeIf { it > 0 } ?: 0, player.playWhenReady && player.playbackState != Player.STATE_ENDED,
            player.playbackState == Player.STATE_BUFFERING, player.isCurrentMediaItemSeekable,
            if (player.playbackState == Player.STATE_READY && expectedVideo && !player.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO)) "This video codec is not supported on this device. Your library entry has been kept." else if (player.playerError == null) null else "Cannot play this file. It may have moved, lost access, or use an unsupported format. Your library entry and file have been kept.", stopEpoch = stopEpoch)
    }
    fun open(record: MediaRecord, position: Long, autoplay: Boolean) {
        val source = localPlaybackSource(record) ?: return
        if (currentId == record.id) return // Rotation/fullscreen reuse this exact session.
        this.record = record
        expectedVideo = record.kind == MediaKind.VIDEO
        currentId = record.id
        player.setMediaItem(MediaItem.fromUri(source.uri), position.coerceAtLeast(0))
        player.prepare(); player.playWhenReady = autoplay
        ensureService()
        handler.removeCallbacks(progress); handler.post(progress); publish()
    }
    fun playFromControl() {
        if (record == null) return
        if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
        player.play(); ensureService(); publish()
    }
    fun togglePlay() {
        if (player.playWhenReady && player.playbackState != Player.STATE_ENDED) { player.pause(); publish() }
        else playFromControl()
    }
    fun seekTo(position: Long) { player.seekTo(position.coerceAtLeast(0)); publish() }
    fun seekBack() { player.seekBack(); publish() }
    fun seekForward() { player.seekForward(); publish() }
    fun retry() { player.prepare(); player.play(); ensureService(); publish() }
    fun pauseForBackground() { if (!backgroundEnabled && !pictureInPicture) { player.pause(); publish() } }
    fun close() {
        pictureInPicture = false
        if (record != null || currentId != null) stopEpoch++
        record = null
        currentId = null; handler.removeCallbacks(progress)
        player.pause(); player.stop(); player.clearMediaItems(); publish()
        context.stopService(Intent(context, LocalMediaService::class.java))
    }
    fun release() {
        scope.cancel(); handler.removeCallbacksAndMessages(null); player.removeListener(listener); player.release()
    }
}
