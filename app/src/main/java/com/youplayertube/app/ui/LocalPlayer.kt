package com.youplayertube.app.ui

import android.view.ViewGroup
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.*
import androidx.compose.ui.input.pointer.pointerInput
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
    pictureInPicture: Boolean = false, pipMessage: String? = null, onPip: () -> Unit = {}, onLocate: () -> Unit = {}, onQueue: () -> Unit = {}) {
    val state by session.state.collectAsStateWithLifecycle()
    val queue by session.queue.collectAsStateWithLifecycle()
    LaunchedEffect(record.id) {
        // An engine-driven queue transition can reach the UI before its saved metadata.
        // Binding that frame must never replace the canonical native playlist.
        if (autoplay || session.currentId == null) session.open(record,initialPosition,autoplay)
        onStarted()
    }
    LaunchedEffect(record.id, state.position) {
        if (session.currentId == record.id) onPosition(session.player.currentPosition.coerceAtLeast(0))
    }
    var controlsVisible by rememberSaveable(record.id, fullscreen) { mutableStateOf(!fullscreen) }
    val header: @Composable () -> Unit = {
        Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp).semantics { isTraversalGroup = true }, verticalAlignment = Alignment.CenterVertically) {
            Text(record.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).testTag("player-title"))
            IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                Icon(controlIcon("close"), contentDescription = "Close player")
            }
            if (state.error != null) IconButton(onClick = onLocate, modifier = Modifier.size(48.dp)) {
                Icon(controlIcon("locate"), contentDescription = "Locate file")
            }
            if (supportsLocalVideoPip(record)) TextButton(onClick = onPip, contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = AccessiblePalette.actionText),
                modifier = Modifier.size(48.dp).semantics { contentDescription = "Enter Picture-in-Picture" }) { Text("PiP") }
            IconButton(onClick = onFullscreen, modifier = Modifier.size(48.dp)) {
                Icon(fullscreenIcon(fullscreen), contentDescription = if (fullscreen) "Exit fullscreen" else "Enter fullscreen")
            }
        }
    }
    val footer: @Composable () -> Unit = {
        Column(Modifier.fillMaxWidth().testTag("player-controls").semantics { isTraversalGroup = true }) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
            val compactTime = maxWidth < 320.dp
            Row(Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(if (compactTime) mediaTime(state.position) else "${mediaTime(state.position)} / ${mediaTime(state.duration)}", maxLines = 1,
                    overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelSmall, modifier = Modifier.widthIn(max = if (compactTime) 64.dp else 160.dp)
                        .semantics { contentDescription = "${mediaTime(state.position)} of ${mediaTime(state.duration)}" })
                val seekEnabled = state.duration > 0 && state.seekable && state.error == null
                val maximum = state.duration.coerceAtLeast(1).toFloat()
                val position = state.position.coerceIn(0, state.duration.coerceAtLeast(1)).toFloat()
                // Material's painted slider is 44dp. Own a real 48dp adjustable/hit surface,
                // including the edge strips, without intercepting its child drag gestures.
                Box(Modifier.weight(1f).height(48.dp).padding(horizontal = 8.dp)
                    .onKeyEvent { event ->
                        if (seekEnabled && event.type == KeyEventType.KeyDown) when (event.key) {
                            Key.DirectionLeft -> { session.seekBack(); true }
                            Key.DirectionRight -> { session.seekForward(); true }
                            else -> false
                        } else false
                    }.focusable(enabled = seekEnabled)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "Playback position"
                        stateDescription = "${mediaTime(state.position)} of ${mediaTime(state.duration)}"
                        progressBarRangeInfo = ProgressBarRangeInfo(position, 0f..maximum)
                        if (!seekEnabled) disabled()
                        setProgress { target ->
                            if (seekEnabled) session.seekTo(target.coerceIn(0f,maximum).toLong())
                            seekEnabled
                        }
                    }.pointerInput(seekEnabled, state.duration) {
                        val edge = 2.dp.toPx()
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            // Leave the child's entire painted region, including drags, alone.
                            if (seekEnabled && !down.isConsumed &&
                                (down.position.y < edge || down.position.y > size.height - edge)) {
                                down.consume()
                                val up = waitForUpOrCancellation()
                                if (up != null && size.width > 0) {
                                    up.consume()
                                    session.seekTo((up.position.x / size.width * state.duration)
                                        .toLong().coerceIn(0,state.duration))
                                }
                            }
                        }
                    }) {
                    Slider(value = position, onValueChange = { session.seekTo(it.toLong()) },
                        valueRange = 0f..maximum, enabled = seekEnabled,
                        modifier = Modifier.fillMaxSize().focusProperties { canFocus = false }.clearAndSetSemantics { })
                }
                IconButton(onClick = onQueue, modifier = Modifier.size(48.dp)) {
                    Icon(controlIcon("queue"), contentDescription = "View playback queue")
                }
            }
            }
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = session::previous, enabled = queue.hasPrevious, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(controlIcon("previous"), contentDescription = "Previous")
                }
                TextButton(onClick = session::seekBack, enabled = state.seekable && state.error == null,
                    colors = ButtonDefaults.textButtonColors(contentColor = AccessiblePalette.actionText),
                    contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).height(48.dp)
                        .semantics { contentDescription = "Seek back 10 seconds" }) {
                    Text("−10", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                FilledIconButton(onClick = { if (state.error != null) session.retry() else session.togglePlay() },
                    modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(controlIcon(if (state.error != null) "retry" else if (state.playWhenReady) "pause" else "play"),
                        contentDescription = if (state.error != null) "Retry playback" else if (state.playWhenReady) "Pause" else "Play")
                }
                TextButton(onClick = session::seekForward, enabled = state.seekable && state.error == null,
                    colors = ButtonDefaults.textButtonColors(contentColor = AccessiblePalette.actionText),
                    contentPadding = PaddingValues(0.dp), modifier = Modifier.weight(1f).height(48.dp)
                        .semantics { contentDescription = "Seek forward 10 seconds" }) {
                    Text("+10", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
                IconButton(onClick = session::next, enabled = queue.hasNext, modifier = Modifier.weight(1f).height(48.dp)) {
                    Icon(controlIcon("next"), contentDescription = "Next")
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
            (state.error ?: state.warning)?.let { message ->
                Text(message, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.background(Color.Black).padding(horizontal = 8.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite })
            }
        }
    }
    // Keep AndroidView at one composition location. Moving it between layout
    // branches releases PlayerView/SurfaceView while MediaCodec can still render.
    // Also avoid a zero-height video when PiP shrinks the window before its mode
    // callback reaches Compose: use overlays once normal chrome cannot fit.
    BoxWithConstraints(Modifier.fillMaxSize().background(Color.Black).testTag("player-screen")) {
        val overlay = fullscreen || pictureInPicture || maxHeight < 192.dp
        Column(Modifier.fillMaxSize()) {
            if (!overlay) header()
            video(Modifier.fillMaxWidth().weight(1f))
            if (!overlay) footer()
        }
        if (overlay && !pictureInPicture) {
            Box(Modifier.fillMaxSize().testTag("video-toggle")
                .semantics { contentDescription = if (controlsVisible) "Hide playback controls" else "Show playback controls" }
                .clickable(role = androidx.compose.ui.semantics.Role.Button,
                    onClickLabel = if (controlsVisible) "Hide playback controls" else "Show playback controls") { controlsVisible = !controlsVisible })
            if (controlsVisible) {
                Box(Modifier.align(Alignment.TopCenter).background(Color.Black.copy(alpha = 0.72f))
                    .pointerInput(Unit) { detectTapGestures { } }) { header() }
                Box(Modifier.align(Alignment.BottomCenter).background(Color.Black.copy(alpha = 0.72f))
                    .pointerInput(Unit) { detectTapGestures { } }) { footer() }
            }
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

private fun controlIcon(type: String) = ImageVector.Builder(type,24.dp,24.dp,24f,24f).apply {
    path(stroke = SolidColor(Color.White), strokeLineWidth = 2f, fill = null) {
        when (type) {
            "close" -> { moveTo(6f,6f);lineTo(18f,18f);moveTo(18f,6f);lineTo(6f,18f) }
            "play" -> { moveTo(8f,4f);lineTo(20f,12f);lineTo(8f,20f);close() }
            "pause" -> { moveTo(8f,4f);lineTo(8f,20f);moveTo(16f,4f);lineTo(16f,20f) }
            "previous" -> { moveTo(6f,4f);lineTo(6f,20f);moveTo(19f,4f);lineTo(9f,12f);lineTo(19f,20f);close() }
            "next" -> { moveTo(18f,4f);lineTo(18f,20f);moveTo(5f,4f);lineTo(15f,12f);lineTo(5f,20f);close() }
            "queue" -> { moveTo(3f,5f);lineTo(16f,5f);moveTo(3f,11f);lineTo(16f,11f);moveTo(3f,17f);lineTo(11f,17f);moveTo(17f,15f);lineTo(22f,19f);lineTo(17f,23f);close() }
            "locate" -> { moveTo(3f,5f);lineTo(10f,5f);lineTo(12f,8f);lineTo(21f,8f);lineTo(21f,20f);lineTo(3f,20f);close();moveTo(12f,10f);lineTo(12f,18f);moveTo(8f,14f);lineTo(16f,14f) }
            else -> { moveTo(19f,7f);lineTo(19f,3f);moveTo(19f,7f);lineTo(15f,7f);moveTo(19f,7f);lineTo(12f,4f);lineTo(5f,8f);lineTo(5f,17f);lineTo(12f,21f);lineTo(19f,17f) }
        }
    }
}.build()
