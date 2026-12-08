package com.youplayertube.app.ui

import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.youplayertube.app.domain.*

/** Foreground-only local playback. No remote/provider references or service in this milestone. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun LocalPlayer(record: MediaRecord, initialPosition: Long, autoplay: Boolean,
    onStarted: () -> Unit, onPosition: (Long) -> Unit, onClose: () -> Unit) {
    val source = localPlaybackSource(record) ?: return
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val positionCallback by rememberUpdatedState(onPosition)
    val player = remember(record.id) {
        ExoPlayer.Builder(context.applicationContext).setSeekBackIncrementMs(10_000)
            .setSeekForwardIncrementMs(10_000).build().apply {
                setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
                setHandleAudioBecomingNoisy(true)
                setMediaItem(MediaItem.fromUri(source.uri))
                seekTo(initialPosition.coerceAtLeast(0))
                prepare()
                playWhenReady = autoplay
            }
    }
    var playing by remember(record.id) { mutableStateOf(false) }
    var buffering by remember(record.id) { mutableStateOf(true) }
    var failure by remember(record.id) { mutableStateOf<String?>(null) }
    var duration by remember(record.id) { mutableLongStateOf(0) }
    var position by remember(record.id) { mutableLongStateOf(initialPosition) }
    LaunchedEffect(player) { onStarted() }
    DisposableEffect(player, lifecycle) {
        // Media time is external wall-clock state, not a Compose test-clock animation.
        val handler = Handler(Looper.getMainLooper())
        val progress = object : Runnable {
            override fun run() {
                position = player.currentPosition.coerceAtLeast(0)
                duration = player.duration.takeIf { it > 0 } ?: 0
                positionCallback(position)
                handler.postDelayed(this, 500)
            }
        }
        handler.post(progress)
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
            override fun onPlaybackStateChanged(state: Int) { buffering = state == Player.STATE_BUFFERING }
            override fun onPlayerError(error: PlaybackException) {
                failure = "Cannot play this file. It may have moved, lost access, or use an unsupported format. Your library entry and file have been kept."
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                player.pause(); positionCallback(player.currentPosition)
            }
        }
        player.addListener(listener)
        lifecycle.addObserver(observer)
        onDispose {
            handler.removeCallbacks(progress)
            positionCallback(player.currentPosition)
            lifecycle.removeObserver(observer)
            player.removeListener(listener)
            player.release()
        }
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(record.title, style = MaterialTheme.typography.titleLarge)
        if (record.kind == MediaKind.VIDEO) AndroidView(
            factory = { ctx -> PlayerView(ctx).apply {
                useController = false
                this.player = player
                layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            } },
            update = { it.player = player },
            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        else Text("Audio", style = MaterialTheme.typography.titleMedium)
        failure?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (buffering && failure == null) Text("Loading media…")
        Text("${mediaTime(position)} / ${mediaTime(duration)}")
        Slider(value = position.coerceIn(0, duration.coerceAtLeast(1)).toFloat(),
            onValueChange = { player.seekTo(it.toLong()); position = it.toLong(); positionCallback(position) },
            valueRange = 0f..duration.coerceAtLeast(1).toFloat(),
            enabled = duration > 0 && player.isCurrentMediaItemSeekable && failure == null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                .then(Modifier.semantics { contentDescription = "Playback position" }))
        // Mandatory order; no invented queue: previous/next are disabled until a queue exists.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            TextButton(onClick = {}, enabled = false, contentPadding = PaddingValues(2.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Previous") }
            TextButton(onClick = { player.seekBack() }, enabled = duration > 0 && player.isCurrentMediaItemSeekable && failure == null,
                contentPadding = PaddingValues(2.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("−10 s") }
            Button(onClick = {
                if (player.isPlaying) player.pause() else {
                    if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
                    player.play()
                }
            }, enabled = failure == null, contentPadding = PaddingValues(2.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text(if (playing) "Pause" else "Play") }
            TextButton(onClick = { player.seekForward() }, enabled = duration > 0 && player.isCurrentMediaItemSeekable && failure == null,
                contentPadding = PaddingValues(2.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+10 s") }
            TextButton(onClick = {}, enabled = false, contentPadding = PaddingValues(2.dp), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Next") }
        }
        if (failure != null) Button(onClick = { failure = null; buffering = true; player.prepare(); player.play() }) { Text("Retry playback") }
        Text("Playback pauses when you leave the app. Previous/next need a queue, planned for a later milestone.", style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = onClose) { Text("Close player") }
    }
}
private fun mediaTime(ms: Long): String {
    val seconds = ms.coerceAtLeast(0) / 1000
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
