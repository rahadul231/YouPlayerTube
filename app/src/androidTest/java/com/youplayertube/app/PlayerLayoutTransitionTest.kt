package com.youplayertube.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.ParcelFileDescriptor
import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.YouPlayerTubeDatabase
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.LocalPlaybackViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.atomic.AtomicReference
import java.io.File
import kotlin.math.abs

/** Real decoder/UI checks. Synthetic media and provider are present only in the instrumentation APK. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class PlayerLayoutTransitionTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun shell(command: String): String =
        ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command))
            .bufferedReader().use { it.readText().trim() }

    private fun withMedia(name: String, title: String, block: (ActivityScenario<MainActivity>, MediaRecord) -> Unit) {
        val context = instrumentation.targetContext
        val db = YouPlayerTubeDatabase.open(context)
        val repository = RoomLibraryRepository { db }
        val record = MediaRecord("layout-$name", LocalUri("content://com.youplayertube.app.test.fixtures/$name"), title, MediaKind.VIDEO, 1)
        runBlocking { assertEquals(WriteResult.Saved, repository.save(record)) }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.onNode(hasText("Library") and hasClickAction()).performClick()
                compose.onNodeWithTag("library-list").performScrollToNode(hasText("Play $title"))
                val actualPlayer = player(scenario)
                val analytics = object : AnalyticsListener {
                    override fun onVideoDecoderInitialized(eventTime: AnalyticsListener.EventTime, decoderName: String,
                        initializedTimestampMs: Long, initializationDurationMs: Long) {
                        instrumentation.sendStatus(2, android.os.Bundle().apply {
                            putString("stream", "Video decoder initialized: fixture=$name decoder=$decoderName initializationMs=$initializationDurationMs\n")
                        })
                    }
                    override fun onRenderedFirstFrame(eventTime: AnalyticsListener.EventTime, output: Any, renderTimeMs: Long) {
                        instrumentation.sendStatus(2, android.os.Bundle().apply {
                            putString("stream", "First video frame rendered: fixture=$name\n")
                        })
                    }
                }
                instrumentation.runOnMainSync { actualPlayer.addAnalyticsListener(analytics) }
                try {
                    compose.onNodeWithText("Play $title").performClick()
                    waitPlayer(scenario) { it.isPlaying && it.videoSize.width > 0 }
                    block(scenario, record)
                } finally {
                    instrumentation.runOnMainSync { actualPlayer.removeAnalyticsListener(analytics) }
                }
            }
        } finally {
            runBlocking { repository.removeMetadata(record.id) }
            db.close()
        }
    }

    private fun player(scenario: ActivityScenario<MainActivity>): ExoPlayer {
        val result = AtomicReference<ExoPlayer>()
        scenario.onActivity { result.set(ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player) }
        return result.get()
    }
    private fun readPosition(player: ExoPlayer): Long {
        val result = AtomicReference<Long>()
        instrumentation.runOnMainSync { result.set(player.currentPosition) }
        return result.get()
    }
    private fun waitPlayer(scenario: ActivityScenario<MainActivity>, condition: (ExoPlayer) -> Boolean) {
        var diagnostics = "Player state not yet observed"
        try {
            compose.waitUntil(15_000) {
                var ready = false
                var playerFailure: Throwable? = null
                scenario.onActivity { activity ->
                    val player = ViewModelProvider(activity)[LocalPlaybackViewModel::class.java].player
                    diagnostics = playerDiagnostics(activity, player)
                    playerFailure = player.playerError
                    ready = condition(player)
                }
                // Fail on the instrumentation thread, not Android's main thread.
                playerFailure?.let { throw AssertionError("Player reported a real playback error:\n$diagnostics", it) }
                ready
            }
        } catch (failure: Throwable) {
            // Include one final sample without allowing diagnostics to replace the original failure.
            runCatching {
                scenario.onActivity { activity ->
                    diagnostics = playerDiagnostics(activity, ViewModelProvider(activity)[LocalPlaybackViewModel::class.java].player)
                }
            }
            throw AssertionError("Player did not satisfy the required transition condition:\n$diagnostics", failure)
        }
    }
    private fun playerDiagnostics(activity: MainActivity, player: ExoPlayer): String = buildString {
        append("playbackState=${player.playbackState}, playWhenReady=${player.playWhenReady}, isPlaying=${player.isPlaying}, ")
        append("playbackSuppressionReason=${player.playbackSuppressionReason}, position=${player.currentPosition}, duration=${player.duration}\n")
        append("videoSize=${player.videoSize.width}x${player.videoSize.height}, pixelRatio=${player.videoSize.pixelWidthHeightRatio}, ")
        append("videoFormat=${player.videoFormat}, audioFormat=${player.audioFormat}\n")
        append("activityLifecycle=${activity.lifecycle.currentState}, windowFocus=${activity.hasWindowFocus()}, ")
        append("windowAttached=${activity.window.decorView.isAttachedToWindow}, changingConfiguration=${activity.isChangingConfigurations}\n")
        append("configuration=${activity.resources.configuration.screenWidthDp}x${activity.resources.configuration.screenHeightDp}dp, ")
        append("orientation=${activity.resources.configuration.orientation}\n")
        append("playerErrorCode=${player.playerError?.errorCodeName}, playerError=\n${player.playerError?.stackTraceToString() ?: "none"}")
    }
    private fun orient(scenario: ActivityScenario<MainActivity>, orientation: Int, expected: Int) {
        scenario.onActivity { it.requestedOrientation = orientation }
        compose.waitUntil(15_000) {
            var matches = false
            scenario.onActivity { matches = it.resources.configuration.orientation == expected }
            matches
        }
        compose.waitForIdle()
    }
    private fun assertPlayerState(scenario: ActivityScenario<MainActivity>, expected: ExoPlayer, playing: Boolean, id: String) {
        assertSame("Transitions must retain the player instead of replacing it", expected, player(scenario))
        scenario.onActivity {
            val session = ViewModelProvider(it)[LocalPlaybackViewModel::class.java]
            assertEquals(id, session.currentId)
            assertEquals(playing, session.player.playWhenReady)
        }
        waitPlayer(scenario) { it.playbackState == Player.STATE_READY && it.isPlaying == playing }
    }

    @Test fun rotationFullscreenAndBackPreservePlayerPositionAndPlayingOrPausedState() {
        withMedia("clip-wide.mp4", "Transition video") { scenario, record ->
            val original = player(scenario)
            orient(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT)
            scenario.onActivity { original.seekTo(5_000) }
            waitPlayer(scenario) { it.currentPosition >= 5_000 && it.isPlaying }
            val beforeRotation = readPosition(original)
            orient(scenario, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, Configuration.ORIENTATION_LANDSCAPE)
            assertPlayerState(scenario, original, true, record.id)
            assertTrue("Rotation reset position", readPosition(original) >= beforeRotation - 300)
            assertTrue("Rotation jumped far forward", readPosition(original) <= beforeRotation + 10_000)

            compose.onNodeWithContentDescription("Enter fullscreen").performClick()
            compose.waitUntil(15_000) { var matches=false;scenario.onActivity { matches=it.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE };matches }
            compose.waitForIdle()
            compose.onNodeWithTag("video-toggle").performClick()
            compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()
            assertPlayerState(scenario, original, true, record.id)
            compose.onNodeWithContentDescription("Exit fullscreen").performClick()
            compose.onNodeWithContentDescription("Enter fullscreen").assertIsDisplayed()
            assertPlayerState(scenario, original, true, record.id)

            compose.onNodeWithContentDescription("Pause").performClick()
            waitPlayer(scenario) { !it.playWhenReady && !it.isPlaying }
            scenario.onActivity { original.seekTo(8_000) }
            waitPlayer(scenario) { abs(it.currentPosition - 8_000) < 250 }
            val pausedPosition = readPosition(original)
            orient(scenario, ActivityInfo.SCREEN_ORIENTATION_PORTRAIT, Configuration.ORIENTATION_PORTRAIT)
            assertPlayerState(scenario, original, false, record.id)
            assertTrue("Paused position changed on rotation", abs(readPosition(original) - pausedPosition) < 300)
            compose.onNodeWithContentDescription("Enter fullscreen").performClick()
            compose.waitUntil(15_000) { var matches=false;scenario.onActivity { matches=it.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE };matches }
            compose.waitForIdle()
            compose.onNodeWithTag("video-toggle").performClick()
            assertPlayerState(scenario, original, false, record.id)
            assertTrue("Fullscreen reset paused position", abs(readPosition(original) - pausedPosition) < 300)

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.onNodeWithContentDescription("Enter fullscreen").assertIsDisplayed()
            compose.onNodeWithTag("player-screen").assertExists()
            assertPlayerState(scenario, original, false, record.id)
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.onNodeWithText("Play Transition video").assertExists()
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            compose.onNode(hasText("Home") and hasClickAction()).assertIsSelected()
        }
    }

    @Test fun smallLandscapePortraitVideoAndControlsFitWithoutScrolling() =
        smallLandscape("clip-portrait.mp4", "Portrait fixture", 144f / 256f)

    @Test fun smallLandscapeWideVideoAndControlsFitWithoutScrolling() =
        smallLandscape("clip-wide.mp4", "Wide fixture", 256f / 144f)

    private fun smallLandscape(name: String, title: String, expectedRatio: Float) {
        // Natural portrait 240x480 dp -> forced landscape 480x240 dp, with 200% text.
        // Preserve previous overrides: this suite must not change other tests' global display setup.
        val oldSize = Regex("""Override size: (\d+x\d+)""").find(shell("wm size"))?.groupValues?.get(1)
        val oldDensity = Regex("""Override density: (\d+)""").find(shell("wm density"))?.groupValues?.get(1)
        val oldFont = shell("settings get system font_scale")
        try {
            shell("wm size 480x960")
            shell("wm density 320")
            shell("settings put system font_scale 2.0")
            withMedia(name, title) { scenario, record ->
                val original = player(scenario)
                orient(scenario, ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE, Configuration.ORIENTATION_LANDSCAPE)
                scenario.onActivity {
                    assertTrue("Landscape viewport is not small", it.resources.configuration.screenWidthDp <= 500)
                    assertTrue("Landscape viewport is too tall", it.resources.configuration.screenHeightDp <= 260)
                    original.pause()
                }
                waitPlayer(scenario) { !it.playWhenReady && it.playbackState == Player.STATE_READY }
                checkLayoutAndAspect(scenario, expectedRatio, "Enter fullscreen")
                compose.onNodeWithContentDescription("Enter fullscreen").performClick()
                compose.waitUntil(15_000) { var matches=false; scenario.onActivity { matches=it.resources.configuration.orientation==(if(expectedRatio<1f) Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE) }; matches }
                compose.waitForIdle()
                compose.onNodeWithTag("video-toggle").performClick()
                assertPlayerState(scenario, original, false, record.id)
                checkLayoutAndAspect(scenario, expectedRatio, "Exit fullscreen")
                compose.onNodeWithContentDescription("Exit fullscreen").performClick()
                compose.waitUntil(15_000) { var restored=false; scenario.onActivity { restored=it.requestedOrientation==ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE && it.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE }; restored }
                checkLayoutAndAspect(scenario, expectedRatio, "Enter fullscreen")
            }
        } finally {
            shell("wm size ${oldSize ?: "reset"}")
            shell("wm density ${oldDensity ?: "reset"}")
            if (oldFont == "null" || oldFont.isBlank()) shell("settings delete system font_scale")
            else shell("settings put system font_scale $oldFont")
        }
    }

    private fun checkLayoutAndAspect(scenario: ActivityScenario<MainActivity>, expectedRatio: Float, fullscreenDescription: String) {
        compose.waitUntil(10_000) {
            var fitted = false
            scenario.onActivity { activity ->
                val frame = findPlayerView(activity.window.decorView)?.findViewById<View>(androidx.media3.ui.R.id.exo_content_frame)
                fitted = frame != null && frame.width > 0 && frame.height > 0 &&
                    abs(frame.width.toFloat() / frame.height - expectedRatio) < 0.08f
            }
            fitted
        }
        compose.waitForIdle()
        compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)).assertCountEquals(0)
        val visible = compose.onNodeWithTag("player-screen", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val viewport = compose.onRoot(useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertContained(viewport, visible)
        val essentials = listOf(
            compose.onNodeWithTag("video-surface", useUnmergedTree = true),
            compose.onNodeWithTag("player-controls", useUnmergedTree = true),
            compose.onNodeWithContentDescription("Playback position"),
            compose.onNodeWithContentDescription("Play"),
            compose.onNodeWithContentDescription("Seek back 10 seconds"),
            compose.onNodeWithContentDescription("Seek forward 10 seconds"),
            compose.onNodeWithContentDescription(fullscreenDescription),
            compose.onNodeWithContentDescription("Close player"),
            compose.onNodeWithContentDescription("Previous"),
            compose.onNodeWithContentDescription("Next"),
        )
        essentials.forEach { node ->
            node.assertIsDisplayed()
            assertContained(visible, node.getUnclippedBoundsInRoot())
        }
        scenario.onActivity { activity ->
            val video = requireNotNull(findPlayerView(activity.window.decorView)) { "No real video surface" }
            assertEquals(AspectRatioFrameLayout.RESIZE_MODE_FIT, video.resizeMode)
            val frame = requireNotNull(video.findViewById<View>(androidx.media3.ui.R.id.exo_content_frame))
            assertTrue("Video content has no drawable area", frame.width > 0 && frame.height > 0)
            assertEquals("Video content stretched/cropped", expectedRatio, frame.width.toFloat() / frame.height, 0.08f)
        }
        // Only synthetic fixtures are on screen; retain the actual rendered layout for CI review.
        val shape = if (expectedRatio < 1f) "portrait" else "wide"
        val mode = if (fullscreenDescription.startsWith("Exit")) "exit" else "enter"
        val screenshot = requireNotNull(instrumentation.uiAutomation.takeScreenshot()) { "Screenshot capture failed" }
        try {
            File(instrumentation.targetContext.filesDir, "layout-$shape-$mode.png").outputStream().use { output ->
                assertTrue("Screenshot PNG encoding failed", screenshot.compress(Bitmap.CompressFormat.PNG, 100, output))
            }
        } finally { screenshot.recycle() }
    }
    private fun assertContained(outer: DpRect, inner: DpRect) {
        assertTrue("Control/video extends beyond visible player: $inner vs $outer", inner.right > inner.left && inner.bottom > inner.top &&
            inner.left >= outer.left - 0.5.dp && inner.top >= outer.top - 0.5.dp &&
            inner.right <= outer.right + 0.5.dp && inner.bottom <= outer.bottom + 0.5.dp)
    }
    private fun findPlayerView(view: View): PlayerView? {
        if (view is PlayerView) return view
        if (view is ViewGroup) for (i in 0 until view.childCount) findPlayerView(view.getChildAt(i))?.let { return it }
        return null
    }

    @Test fun leavingFullscreenAppStillPausesInsteadOfAddingBackgroundPlayback() {
        withMedia("clip-wide.mp4", "Background pause fixture") { scenario, record ->
            val original = player(scenario)
            compose.onNodeWithContentDescription("Enter fullscreen").performClick()
            compose.waitUntil(15_000) { var matches=false;scenario.onActivity { matches=it.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE };matches }
            compose.waitForIdle()
            compose.onNodeWithTag("video-toggle").performClick()
            assertPlayerState(scenario, original, true, record.id)
            scenario.moveToState(Lifecycle.State.CREATED)
            instrumentation.runOnMainSync { assertFalse("Backgrounding must pause", original.playWhenReady) }
            scenario.moveToState(Lifecycle.State.RESUMED)
            assertPlayerState(scenario, original, false, record.id)
            compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()
        }
    }
}
