package com.youplayertube.app.ui

import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.youplayertube.app.domain.*

/** Bounded player layout. Video is FIT/letterboxed, never forced into a 16:9 crop. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun LocalPlayer(record: MediaRecord, initialPosition: Long, autoplay: Boolean,
    session: LocalPlaybackViewModel, fullscreen: Boolean, onFullscreen: () -> Unit,
    onStarted: () -> Unit, onPosition: (Long) -> Unit, onClose: () -> Unit,
    pictureInPicture: Boolean = false, pipMessage: String? = null, onPip: () -> Unit = {}) {
    val state by session.state.collectAsStateWithLifecycle()
    LaunchedEffect(record.id) { session.open(record, initialPosition, autoplay); onStarted() }
    LaunchedEffect(record.id, state.position) {
        if (session.currentId == record.id) onPosition(session.player.currentPosition.coerceAtLeast(0))
    }
    var controlsVisible by rememberSaveable(record.id, fullscreen) { mutableStateOf(!fullscreen) }
    val header: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(record.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).testTag("player-title"))
            TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) { Text("Close player", maxLines = 1, style = MaterialTheme.typography.labelSmall) }
            TextButton(onClick = onClose, modifier = Modifier.height(48.dp)) { Text("Stop", style = MaterialTheme.typography.labelSmall) }
            if (supportsLocalVideoPip(record)) TextButton(onClick = onPip, contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(48.dp).semantics { contentDescription = "Enter Picture-in-Picture" }) { Text("PiP") }
            IconButton(onClick = onFullscreen, modifier = Modifier.size(48.dp)) {
                Icon(fullscreenIcon(fullscreen), contentDescription = if (fullscreen) "Exit fullscreen" else "Enter fullscreen")
            }
        }
    }
    val footer: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().testTag("player-controls")) {
            Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${mediaTime(state.position)} / ${mediaTime(state.duration)}", maxLines = 1,
                    style = MaterialTheme.typography.labelSmall, modifier = Modifier.widthIn(max = 140.dp))
                Slider(value = state.position.coerceIn(0, state.duration.coerceAtLeast(1)).toFloat(),
                    onValueChange = { session.seekTo(it.toLong()) }, valueRange = 0f..state.duration.coerceAtLeast(1).toFloat(),
                    enabled = state.duration > 0 && state.seekable && state.error == null,
                    modifier = Modifier.weight(1f).height(48.dp).padding(horizontal = 16.dp)
                        .semantics { contentDescription = "Playback position" })
            }
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = {}, enabled = false, contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("Previous", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(onClick = session::seekBack, enabled = state.seekable && state.error == null,
                    contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("−10 s", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                Button(onClick = { if (state.error != null) session.retry() else session.togglePlay() },
                    contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(if (state.error != null) "Retry playback" else if (state.playWhenReady) "Pause" else "Play",
                        style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                TextButton(onClick = session::seekForward, enabled = state.seekable && state.error == null,
                    contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("+10 s", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                TextButton(onClick = {}, enabled = false, contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("Next", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }    }
    val video: @Composable (Modifier) -> Unit = { videoModifier ->
        Box(videoModifier.testTag("video-surface"), contentAlignment = Alignment.Center) {
            if (record.kind == MediaKind.VIDEO) AndroidView(
                factory = { ctx -> PlayerView(ctx).apply {
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                    player = session.player
                    layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                } }, update = { it.player = session.player },
                onRelease = { it.player = null }, modifier = Modifier.fillMaxSize())
            else Text("Audio", style = MaterialTheme.typography.titleMedium)
            if (pipMessage != null && !pictureInPicture) Text(pipMessage, maxLines = 3,
                modifier = Modifier.align(Alignment.BottomCenter).background(Color.Black).padding(8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite })
            if (state.buffering && state.error == null) Text("Loading media…", modifier = Modifier.background(Color.Black))
            state.error?.let { message ->
                Text(message, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.background(Color.Black).padding(horizontal = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
    }
    if (fullscreen || pictureInPicture) {
        Box(Modifier.fillMaxSize().background(Color.Black).testTag("player-screen")) {
            video(Modifier.fillMaxSize())
            if (!pictureInPicture) Box(Modifier.fillMaxSize().testTag("video-toggle")
                .clickable(role = androidx.compose.ui.semantics.Role.Button,
                    onClickLabel = if (controlsVisible) "Hide playback controls" else "Show playback controls") { controlsVisible = !controlsVisible })
            if (controlsVisible && !pictureInPicture) {
                Box(Modifier.align(Alignment.TopCenter).background(Color.Black.copy(alpha = 0.72f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) { header() }
                Box(Modifier.align(Alignment.BottomCenter).background(Color.Black.copy(alpha = 0.72f))
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}) { footer() }
            }
        }
    } else {
        Column(Modifier.fillMaxSize().background(Color.Black).testTag("player-screen")) {
            header()
            video(Modifier.fillMaxWidth().weight(1f))
            footer()
        }
    }
}

private fun mediaTime(ms: Long): String {
    val seconds = ms.coerceAtLeast(0) / 1000
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
private fun fullscreenIcon(exit: Boolean) = ImageVector.Builder("Fullscreen",24.dp,24.dp,24f,24f).apply {
    path(stroke=SolidColor(Color.White),strokeLineWidth=2f,fill=null) {
        if (exit) {
            moveTo(3f,8f);lineTo(8f,8f);lineTo(8f,3f);moveTo(16f,3f);lineTo(16f,8f);lineTo(21f,8f)
            moveTo(3f,16f);lineTo(8f,16f);lineTo(8f,21f);moveTo(16f,21f);lineTo(16f,16f);lineTo(21f,16f)
        } else {
            moveTo(8f,3f);lineTo(3f,3f);lineTo(3f,8f);moveTo(16f,3f);lineTo(21f,3f);lineTo(21f,8f)
            moveTo(3f,16f);lineTo(3f,21f);lineTo(8f,21f);moveTo(16f,21f);lineTo(21f,21f);lineTo(21f,16f)
        }
    }
}.build()
