package com.youplayertube.app

import android.app.NotificationManager
import android.app.ActivityManager
import android.accessibilityservice.AccessibilityServiceInfo
import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import androidx.media3.ui.PlayerView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.platform.playback.LocalMediaService
import com.youplayertube.app.ui.AppViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import kotlin.math.abs

/** Actual OS PiP entry/window lifecycle; fixtures exist only in the test APK. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class LocalVideoPipTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext
    private val engine get() = (context.applicationContext as YouPlayerTubeApplication).container.playback
    private val prefs get() = (context.applicationContext as YouPlayerTubeApplication).container.preferences
    private fun onMain(check: () -> Boolean): Boolean { var result=false; instrument.runOnMainSync { result=check() }; return result }
    private fun waitFor(label: String, check: () -> Boolean) {
        // UI selection/LaunchedEffect and PiP rendering use Compose's managed frame clock.
        // Advance it while waiting, while ExoPlayer/OS state still comes from real Android.
        try { compose.waitUntil(20_000,check) }
        catch (failure: ComposeTimeoutException) { throw AssertionError(label,failure) }
    }
    private fun shell(s: String): String = ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(s)).bufferedReader().use { it.readText().trim() }
    private fun notification() = context.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull { it.id==LocalMediaService.ID }
    private fun screenshot(name:String) {
        val image=requireNotNull(instrument.uiAutomation.takeScreenshot())
        try { File(context.filesDir,"pip-$name.png").outputStream().use { image.compress(Bitmap.CompressFormat.PNG,100,it) } }
        finally { image.recycle() }
    }
    private fun launchVideo(background:Boolean=false, portrait:Boolean=false, block:(ActivityScenario<MainActivity>,MainActivity,MediaRecord)->Unit) {
        val analytics = object : AnalyticsListener {
            override fun onVideoDecoderInitialized(time: AnalyticsListener.EventTime, name:String, stamp:Long, duration:Long) = trace("decoder-initialized:$name")
            override fun onVideoDecoderReleased(time: AnalyticsListener.EventTime, name:String) = trace("decoder-released:$name")
            override fun onPlayerError(time: AnalyticsListener.EventTime, error:PlaybackException) {
                val causes=generateSequence<Throwable>(error){it.cause}.take(8).joinToString(" | ") { cause ->
                    if(cause is android.media.MediaCodec.CodecException)
                        "${cause.javaClass.simpleName}:${cause.diagnosticInfo}:code=${cause.errorCode}:recoverable=${cause.isRecoverable}:transient=${cause.isTransient}"
                    else "${cause.javaClass.simpleName}:${cause.message}"
                }
                trace("error:$causes")
            }
        }
        shell("input keyevent 224");shell("wm dismiss-keyguard")
        instrument.runOnMainSync { engine.player.addAnalyticsListener(analytics) }
        runBlocking { prefs.setBackgroundPlayback(background) }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                lateinit var activity:MainActivity
                scenario.onActivity { activity=it }
                waitFor("background policy not loaded") { onMain { engine.backgroundEnabled==background } }
                val name=if(portrait) "clip-portrait.mp4" else "clip-wide.mp4"
                val item=MediaRecord("pip-$name",LocalUri("content://com.youplayertube.app.test.fixtures/$name"),"PiP fixture",MediaKind.VIDEO,1)
                scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(item) }
                waitFor("real video not ready") { onMain { engine.player.isPlaying && engine.player.videoSize.width>0 } }
                block(scenario,activity,item)
            }
        } finally {
            instrument.runOnMainSync { engine.player.removeAnalyticsListener(analytics) }
            instrument.runOnMainSync { engine.close() }
            runBlocking { prefs.setBackgroundPlayback(false) }
            waitFor("cleanup setting") { onMain { !engine.backgroundEnabled } }
        }
    }
    private fun trace(event:String) {
        instrument.sendStatus(2,android.os.Bundle().apply {
            putString("stream","PIP_LIFECYCLE elapsed=${android.os.SystemClock.elapsedRealtime()} event=$event foreground=${engine.foreground} pip=${engine.pictureInPicture} state=${engine.player.playbackState} position=${engine.player.currentPosition} intent=${engine.player.playWhenReady}\n")
        })
    }
    private var enteredTaskId = -1
    private fun enter(activity:MainActivity) {
        instrument.runOnMainSync { enteredTaskId = activity.taskId }
        instrument.runOnMainSync { assertTrue("PiP entry rejected",activity.enterLocalVideoPip()) }
        waitFor("OS did not enter PiP") { onMain { activity.isInPictureInPictureMode && engine.pictureInPicture } }
        Thread.sleep(800) // Wait for native window animation, not a replacement for the state assertion.
    }
    private fun assertFittedVideo(activity:MainActivity, ratio:Float) {
        fun find(view:View):PlayerView? {
            if(view is PlayerView) return view
            if(view is ViewGroup) for(i in 0 until view.childCount) find(view.getChildAt(i))?.let { return it }
            return null
        }
        waitFor("PiP video lost its fitted aspect or drawable area") { onMain {
            val view=find(activity.window.decorView)
            val frame=view?.findViewById<View>(androidx.media3.ui.R.id.exo_content_frame)
            view!=null && view.resizeMode==AspectRatioFrameLayout.RESIZE_MODE_FIT && frame!=null &&
                frame.width>0 && frame.height>0 && abs(frame.width.toFloat()/frame.height-ratio)<0.08f
        } }
    }
    private fun returnToApp(activity:MainActivity) {
        // Audit the actual system expand control, without a launcher intent or extra task.
        val automation=instrument.uiAutomation
        val info=automation.serviceInfo
        val previousFlags=info.flags
        info.flags=info.flags or AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS
        automation.serviceInfo=info
        fun expandButton(): AccessibilityNodeInfo? {
            for (window in automation.windows) {
                val root=window.root ?: continue
                for (pkg in listOf("com.android.systemui","com.android.wm.shell")) {
                    root.findAccessibilityNodeInfosByViewId("$pkg:id/expand_button")
                        .firstOrNull { it.isVisibleToUser && it.isEnabled }?.let { return it }
                }
            }
            return null
        }
        try {
            var lastTap=0L
            waitFor("system PiP expand control unavailable") {
                if (expandButton()!=null) true
                else {
                    val now=android.os.SystemClock.elapsedRealtime()
                    // PiP bounds can still animate after mode entry, especially portrait video.
                    // Re-read current window bounds and retry opening the menu, never launch a task.
                    if (now-lastTap>1_500) {
                        automation.windows.firstOrNull { it.root?.packageName?.toString()==context.packageName }?.let { window ->
                            val rect=Rect();window.getBoundsInScreen(rect)
                            if (!rect.isEmpty) shell("input tap ${rect.centerX()} ${rect.centerY()}")
                        }
                        lastTap=now
                    }
                    false
                }
            }
            val expand=expandButton()!!
            // Modern SystemUI exposes a click action, robust to menu surface transforms.
            // Android9 uses an ImageView with parent touch handling instead.
            if (!expand.isClickable || !expand.performAction(AccessibilityNodeInfo.ACTION_CLICK)) {
                val expandBounds=Rect();expand.getBoundsInScreen(expandBounds)
                assertFalse("system expand bounds empty",expandBounds.isEmpty)
                shell("input tap ${expandBounds.centerX()} ${expandBounds.centerY()}")
            }
            waitFor("system expand did not return the original Activity") { onMain { !activity.isInPictureInPictureMode && activity.hasWindowFocus() } }
            instrument.runOnMainSync {
                assertEquals("system expand changed the single-Activity task",enteredTaskId,activity.taskId)
                val ownTasks=context.getSystemService(ActivityManager::class.java).appTasks.mapNotNull { it.taskInfo }
                    .filter { it.baseActivity?.packageName==context.packageName }
                assertEquals("PiP/expand must not create duplicate app tasks",1,ownTasks.size)
                instrument.sendStatus(2,android.os.Bundle().apply {
                    putString("stream","SYSTEM_PIP_EXPAND: sameActivity=true taskBefore=$enteredTaskId taskAfter=${activity.taskId} ownTasks=${ownTasks.size} position=${engine.player.currentPosition} playWhenReady=${engine.player.playWhenReady}\n")
                })
            }
        } finally {
            info.flags=previousFlags;automation.serviceInfo=info
        }
    }
    @Test fun playingPipNativeActionsAndReturnPreserveOnePlayerAndFullscreen() = launchVideo { scenario,activity,item ->
        val original=engine.player
        scenario.onActivity { it.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE; ViewModelProvider(it)[AppViewModel::class.java].toggleFullscreen() }
        waitFor("landscape not applied") { onMain { activity.resources.configuration.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE } }
        var before=0L; instrument.runOnMainSync { original.seekTo(5_000); before=original.currentPosition }
        enter(activity)
        assertTrue(onMain { original===engine.player && original.isPlaying && original.currentPosition>=before && engine.record?.id==item.id })
        compose.onAllNodesWithContentDescription("Close player").assertCountEquals(0)
        compose.onAllNodesWithText("Home").assertCountEquals(0)
        assertFittedVideo(activity,256f/144)
        screenshot("playing")
        instrument.runOnMainSync {
            assertEquals(256f/144,activity.pictureInPictureAspectRatio,0.01f)
            activity.pictureInPictureActions.first { it.title.toString()=="Pause" }.actionIntent.send()
        }
        waitFor("native PiP Pause failed") { onMain { !original.playWhenReady } }
        if (activity.maxNumPictureInPictureActions >= 3) {
            instrument.runOnMainSync { engine.seekTo(5_000) }
            instrument.runOnMainSync { activity.pictureInPictureActions.first { it.title.toString()=="Forward 10 seconds" }.actionIntent.send() }
            waitFor("PiP forward seek failed") { onMain { abs(original.currentPosition-15_000)<500 } }
            instrument.runOnMainSync { activity.pictureInPictureActions.first { it.title.toString()=="Back 10 seconds" }.actionIntent.send() }
            waitFor("PiP backward seek failed") { onMain { abs(original.currentPosition-5_000)<500 } }
        }
        instrument.runOnMainSync { activity.pictureInPictureActions.first { it.title.toString()=="Play" }.actionIntent.send() }
        waitFor("native PiP Play failed") { onMain { original.isPlaying } }
        returnToApp(activity)
        assertTrue(onMain { original===engine.player && original.isPlaying && original.currentPosition>=before && ViewModelProvider(activity)[AppViewModel::class.java].state.value.fullscreen })
        scenario.onActivity { it.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
    }
    @Test fun portraitPausedPipAndReturnKeepPositionAndAspectRatio() = launchVideo(portrait=true) { _,activity,_ ->
        instrument.runOnMainSync { engine.player.pause();engine.seekTo(8_000) }
        waitFor("seek not settled") { onMain { abs(engine.player.currentPosition-8_000)<300 && engine.player.playbackState==Player.STATE_READY } }
        enter(activity)
        assertTrue(onMain { !engine.player.playWhenReady && abs(engine.player.currentPosition-8_000)<300 })
        // The OS PiP bit can precede the managed Compose frame. Synchronize on
        // actual hidden chrome before capturing a paused video, which emits no
        // advancing video frames to mask a stale pre-PiP snapshot.
        compose.onAllNodesWithContentDescription("Close player").assertCountEquals(0)
        compose.onAllNodesWithText("Home").assertCountEquals(0)
        instrument.runOnMainSync { assertEquals(144f/256,activity.pictureInPictureAspectRatio,0.01f) }
        assertFittedVideo(activity,144f/256)
        screenshot("portrait-paused")
        returnToApp(activity)
        assertTrue(onMain { !engine.player.playWhenReady && abs(engine.player.currentPosition-8_000)<300 })
    }
    @Test fun androidDisabledPipReportsReasonAndKeepsVideo() = launchVideo { _,activity,item ->
        val op=context.getSystemService(android.app.AppOpsManager::class.java)
            .checkOpNoThrow(android.app.AppOpsManager.OPSTR_PICTURE_IN_PICTURE,android.os.Process.myUid(),context.packageName)
        val mode=when(op) {
            android.app.AppOpsManager.MODE_ALLOWED -> "allow"
            android.app.AppOpsManager.MODE_IGNORED -> "ignore"
            android.app.AppOpsManager.MODE_ERRORED -> "deny"
            else -> "default"
        }
        try {
            shell("appops set ${context.packageName} PICTURE_IN_PICTURE deny")
            instrument.runOnMainSync { assertFalse(activity.enterLocalVideoPip()) }
            compose.onNodeWithText("Picture-in-Picture is disabled.",substring=true).assertExists()
            assertTrue(onMain { !activity.isInPictureInPictureMode && engine.player.isPlaying && engine.record?.id==item.id })
        } finally { shell("appops set ${context.packageName} PICTURE_IN_PICTURE $mode") }
    }
    @Test fun audioHasNoVideoPipButtonAndEntryIsRejected() {
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(MediaRecord("pip-audio",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),"Audio fixture",MediaKind.AUDIO,1)) }
                waitFor("audio not playing") { onMain { engine.player.isPlaying } }
                compose.onAllNodesWithContentDescription("Enter Picture-in-Picture").assertCountEquals(0)
                scenario.onActivity { assertFalse(it.enterLocalVideoPip());assertFalse(it.isInPictureInPictureMode) }
                assertTrue(onMain { engine.player.isPlaying })
            }
        } finally { instrument.runOnMainSync { engine.close() } }
    }
    private fun closePolicy(background:Boolean) = launchVideo(background) { _,activity,item ->
        val original=engine.player
        enter(activity)
        instrument.runOnMainSync { trace("before-finish");activity.finish() }
        waitFor("PiP Activity not destroyed") { onMain { activity.isDestroyed } }
        instrument.runOnMainSync { trace("after-destroy") }
        var diagnostic=""
        try {
            waitFor("PiP close did not retain player/item/background intent: background=$background") {
                onMain {
                    diagnostic="id=${engine.currentId}, record=${engine.record?.id}, pwr=${original.playWhenReady}, playing=${original.isPlaying}, bg=${engine.backgroundEnabled}, foreground=${engine.foreground}, pip=${engine.pictureInPicture}, state=${original.playbackState}, tracks=${original.currentTracks}, error=${original.playerError}, failures=${engine.queue.value.failures}"
                    original===engine.player && engine.record?.id==item.id && original.playWhenReady==background && (!background || original.isPlaying)
                }
            }
        } catch(cause:Throwable) { throw AssertionError("PiP close: $diagnostic",cause) }
        assertTrue(onMain { original.trackSelectionParameters.disabledTrackTypes.contains(androidx.media3.common.C.TRACK_TYPE_VIDEO) })
        if(background) waitFor("background notification missing") { notification()!=null }
        else assertNull(notification())
        var closedPosition=0L
        instrument.runOnMainSync { closedPosition=original.currentPosition;trace("before-reopen") }
        ActivityScenario.launch(MainActivity::class.java).use { reopened ->
            var reopenedDiagnostic=""
            try {
                waitFor("reopened PiP item must still be readable without a decoder error") {
                    onMain {
                        reopenedDiagnostic="foreground=${engine.foreground}, pip=${engine.pictureInPicture}, id=${engine.currentId}, state=${original.playbackState}, pwr=${original.playWhenReady}, playing=${original.isPlaying}, size=${original.videoSize}, disabled=${original.trackSelectionParameters.disabledTrackTypes}, selected=${original.currentTracks.isTypeSelected(androidx.media3.common.C.TRACK_TYPE_VIDEO)}, supported=${original.currentTracks.isTypeSupported(androidx.media3.common.C.TRACK_TYPE_VIDEO)}, uiError=${engine.state.value.error}, failures=${engine.queue.value.failures}, error=${original.playerError}"
                        original.playbackState==Player.STATE_READY && original.playerError==null &&
                            engine.state.value.error==null && original.videoSize.width>0 &&
                            original.playWhenReady==background && (!background || original.isPlaying)
                    }
                }
            } catch(cause:Throwable) { throw AssertionError("PiP reopen: $reopenedDiagnostic",cause) }
            reopened.onActivity {
                assertSame(original,engine.player)
                assertEquals(item.id,ViewModelProvider(it)[AppViewModel::class.java].state.value.playing?.id)
                assertEquals(background,original.playWhenReady)
                if (!background) assertTrue("paused position changed after PiP close/reopen",abs(closedPosition-original.currentPosition)<=300)
                else assertTrue("playing position rewound after PiP close/reopen",original.currentPosition>=closedPosition-300)
                trace("reopened-ready")
            }
        }
    }
    @Test fun closingPipWithBackgroundOffPausesAndReturnsSameItem() = closePolicy(false)
    @Test fun closingPipWithBackgroundOnContinuesWithNotification() = closePolicy(true)
}
