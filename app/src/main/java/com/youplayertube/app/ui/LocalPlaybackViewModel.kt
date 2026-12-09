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

/** Activity facade; application engine and media service share one local player. */
data class PlaybackUiState(val position: Long = 0, val duration: Long = 0,
    val playWhenReady: Boolean = false, val buffering: Boolean = false,
    val seekable: Boolean = false, val error: String? = null, val stopEpoch: Int = 0)
class LocalPlaybackViewModel(context: Context) : ViewModel() {
    private val engine = (context.applicationContext as com.youplayertube.app.YouPlayerTubeApplication).container.playback
    val player get() = engine.player
    val currentId get() = engine.currentId
    val record get() = engine.record
    val backgroundEnabled get() = engine.backgroundEnabled
    val state get() = engine.state
    fun open(record: MediaRecord, position: Long, autoplay: Boolean) = engine.open(record,position,autoplay)
    fun togglePlay() = engine.togglePlay()
    fun seekTo(position: Long) = engine.seekTo(position)
    fun seekBack() = engine.seekBack()
    fun seekForward() = engine.seekForward()
    fun retry() = engine.retry()
    fun pauseForBackground() = engine.markForeground(false)
    fun close() = engine.close()
}
