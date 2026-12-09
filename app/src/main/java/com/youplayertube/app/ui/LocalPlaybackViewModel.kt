package com.youplayertube.app.ui

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import com.youplayertube.app.domain.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** One foreground session per Activity ViewModelStore. No Activity/Surface is retained. */
data class PlaybackUiState(val position: Long = 0, val duration: Long = 0,
    val playWhenReady: Boolean = false, val buffering: Boolean = false,
    val seekable: Boolean = false, val error: String? = null)
class LocalPlaybackViewModel(context: Context) : ViewModel() {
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
    init { player.addListener(listener) }
    private fun publish() {
        if (player.playbackState == Player.STATE_READY && expectedVideo && !player.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO) && player.playWhenReady) player.pause()
        mutableState.value = PlaybackUiState(player.currentPosition.coerceAtLeast(0),
            player.duration.takeIf { it > 0 } ?: 0, player.playWhenReady && player.playbackState != Player.STATE_ENDED,
            player.playbackState == Player.STATE_BUFFERING, player.isCurrentMediaItemSeekable,
            if (player.playbackState == Player.STATE_READY && expectedVideo && !player.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO)) "This video codec is not supported on this device. Your library entry has been kept." else if (player.playerError == null) null else "Cannot play this file. It may have moved, lost access, or use an unsupported format. Your library entry and file have been kept.")
    }
    fun open(record: MediaRecord, position: Long, autoplay: Boolean) {
        val source = localPlaybackSource(record) ?: return
        if (currentId == record.id) return // Rotation/fullscreen reuse this exact session.
        expectedVideo = record.kind == MediaKind.VIDEO
        currentId = record.id
        player.setMediaItem(MediaItem.fromUri(source.uri), position.coerceAtLeast(0))
        player.prepare(); player.playWhenReady = autoplay
        handler.removeCallbacks(progress); handler.post(progress); publish()
    }
    fun togglePlay() {
        if (player.playWhenReady) player.pause() else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
        publish()
    }
    fun seekTo(position: Long) { player.seekTo(position.coerceAtLeast(0)); publish() }
    fun seekBack() { player.seekBack(); publish() }
    fun seekForward() { player.seekForward(); publish() }
    fun retry() { player.prepare(); player.play(); publish() }
    fun pauseForBackground() { player.pause(); publish() }
    fun close() {
        currentId = null; handler.removeCallbacks(progress)
        player.stop(); player.clearMediaItems(); publish()
    }
    override fun onCleared() {
        handler.removeCallbacksAndMessages(null); player.removeListener(listener); player.release()
    }
}
