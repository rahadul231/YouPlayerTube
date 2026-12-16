package com.youplayertube.app

import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.AppViewModel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

/** Real view/surface ownership checks: same ExoPlayer alone cannot prove safe hand-off. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class PipSurfaceHandoffTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext
    private val container get() = (context.applicationContext as YouPlayerTubeApplication).container
    private val engine get() = container.playback
    private lateinit var oldPreferences: AppPreferences
    private val callbacks = mutableListOf<Pair<SurfaceView, SurfaceHolder.Callback>>()
    private fun <T> main(action: () -> T): T {
        val value = AtomicReference<T>()
        instrument.runOnMainSync { value.set(action()) }
        return value.get()
    }
    private fun waitFor(label: String, condition: () -> Boolean) {
        try { compose.waitUntil(25_000, condition) }
        catch (cause: Throwable) { throw AssertionError(label, cause) }
    }
    private fun shell(command: String) = ParcelFileDescriptor.AutoCloseInputStream(
        instrument.uiAutomation.executeShellCommand(command)).use { it.readBytes() }
    @Before fun setup() {
        shell("input keyevent 224"); shell("wm dismiss-keyguard")
        main { engine.close() }
        runBlocking {
            oldPreferences = container.preferences.preferences.first()
            container.preferences.setBackgroundPlayback(false)
        }
    }
    @After fun cleanup() {
        main {
            callbacks.forEach { (surface, callback) -> surface.holder.removeCallback(callback) }
            callbacks.clear()
            engine.close()
        }
        if (::oldPreferences.isInitialized) runBlocking {
            container.preferences.setBackgroundPlayback(oldPreferences.backgroundPlayback)
        }
    }
    private fun playerView(activity: MainActivity): PlayerView {
        fun descendants(view: View): List<PlayerView> = when (view) {
            is PlayerView -> listOf(view)
            is ViewGroup -> (0 until view.childCount).flatMap { descendants(view.getChildAt(it)) }
            else -> emptyList()
        }
        return descendants(activity.window.decorView).single { it.isAttachedToWindow && it.player === engine.player }
    }
    private fun trace(label: String, view: PlayerView, surface: SurfaceView) {
        instrument.sendStatus(2, Bundle().apply {
            putString("stream", "PIP_SURFACE elapsed=${android.os.SystemClock.elapsedRealtime()} event=$label " +
                "view=${System.identityHashCode(view)} surfaceView=${System.identityHashCode(surface)} " +
                "attached=${view.isAttachedToWindow} valid=${surface.holder.surface.isValid} " +
                "foreground=${engine.foreground} pip=${engine.pictureInPicture} " +
                "state=${engine.player.playbackState} position=${engine.player.currentPosition} " +
                "intent=${engine.player.playWhenReady} error=${engine.player.playerError}\n")
        })
    }
    private fun observe(view: PlayerView): SurfaceView {
        val surface = view.videoSurfaceView as SurfaceView
        val callback = object : SurfaceHolder.Callback {
            override fun surfaceCreated(holder: SurfaceHolder) = trace("created", view, surface)
            override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) =
                trace("changed:${width}x$height", view, surface)
            override fun surfaceDestroyed(holder: SurfaceHolder) = trace("destroyed", view, surface)
        }
        surface.holder.addCallback(callback)
        callbacks += surface to callback
        trace("observing", view, surface)
        return surface
    }
    private fun launch(block: (MainActivity, AppViewModel) -> Unit) {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var activity: MainActivity
            lateinit var model: AppViewModel
            scenario.onActivity {
                activity = it
                model = ViewModelProvider(it)[AppViewModel::class.java]
                model.play(MediaRecord("handoff-video", LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4"),
                    "Surface hand-off fixture", MediaKind.VIDEO, 1))
            }
            waitFor("actual local video not ready") { main {
                engine.player.isPlaying && engine.player.videoSize.width > 0 && !engine.backgroundEnabled
            } }
            main { engine.pause(); engine.seekTo(5000) }
            waitFor("paused seek not ready") { main {
                engine.player.playbackState == Player.STATE_READY && !engine.player.playWhenReady &&
                    abs(engine.player.currentPosition - 5000) < 300
            } }
            block(activity, model)
        }
    }
    @Test fun pipEntryAndNativeExpansionKeepTheAttachedVideoView() = launch { activity, _ ->
        val original = main { engine.player }
        val before = main { playerView(activity) }
        val surface = main { observe(before) }
        val position = main { original.currentPosition }
        main { assertTrue(activity.enterLocalVideoPip()) }
        waitFor("native PiP entry") { main { activity.isInPictureInPictureMode && engine.pictureInPicture } }
        compose.waitForIdle()
        main {
            val after = playerView(activity)
            trace("pip-attached", after, after.videoSurfaceView as SurfaceView)
            // A live mode change must not dispose the old PlayerView and abandon its queue.
            assertSame("PiP entry replaced PlayerView inside the same Activity", before, after)
            assertSame(surface, after.videoSurfaceView)
            assertSame(original, engine.player)
            assertNull(original.playerError)
        }
        QueueNativePipTools.expand(instrument, activity, ::waitFor)
        waitFor("real paused video after expansion") { main {
            original.playbackState == Player.STATE_READY && original.playerError == null &&
                original.videoSize.width > 0 && !original.playWhenReady
        } }
        main {
            assertSame(before, playerView(activity))
            assertEquals("handoff-video", engine.currentId)
            assertEquals(1, original.mediaItemCount)
            assertTrue(abs(original.currentPosition - position) <= 300)
            trace("expanded-attached", before, surface)
        }
    }
    @Test fun fullscreenAndControlsKeepTheAttachedViewAndPlaybackIntent() = launch { activity, model ->
        val original = main { engine.player }
        val before = main { playerView(activity) }
        val surface = main { observe(before) }
        for (playing in listOf(false, true)) {
            main { if (playing) engine.playFromControl() else engine.pause() }
            waitFor("play intent not applied") { main { original.playWhenReady == playing && (!playing || original.isPlaying) } }
            val position = main { original.currentPosition }
            repeat(2) {
                main { model.toggleFullscreen() }
                compose.waitForIdle()
                main {
                    val after = playerView(activity)
                    trace("fullscreen:${model.state.value.fullscreen}", after, after.videoSurfaceView as SurfaceView)
                    assertSame("Fullscreen changed the live PlayerView owner", before, after)
                    assertSame(surface, after.videoSurfaceView)
                    assertSame(original, engine.player)
                    assertNull(original.playerError)
                    assertEquals(playing, original.playWhenReady)
                    assertEquals("handoff-video", engine.currentId)
                    if (playing) assertTrue(original.currentPosition >= position - 300)
                    else assertTrue(abs(original.currentPosition - position) <= 300)
                }
            }
        }
    }
}
