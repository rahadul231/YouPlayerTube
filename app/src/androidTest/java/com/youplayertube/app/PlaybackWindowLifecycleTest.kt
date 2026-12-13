package com.youplayertube.app

import android.app.NotificationManager
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.platform.playback.LocalMediaService
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

/** Actual window/decoder lifecycle with the canonical native playlist, not a fake player. */
class PlaybackWindowLifecycleTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private val engine get()=container.playback
    private val items=listOf(
        MediaRecord("window-a",LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4"),"Window video",MediaKind.VIDEO,1),
        MediaRecord("window-b",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),"Window audio",MediaKind.AUDIO,2),
        MediaRecord("window-c",LocalUri("content://com.youplayertube.app.test.fixtures/clip-portrait.mp4"),"Window portrait",MediaKind.VIDEO,3))
    private fun <T> main(block:()->T):T {val result=AtomicReference<T>();instrument.runOnMainSync{result.set(block())};return result.get()}
    private fun waitFor(label:String,block:()->Boolean){try{compose.waitUntil(25_000,block)}catch(cause:Throwable){throw AssertionError(label,cause)}}
    private fun notification()=context.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull{it.id==LocalMediaService.ID}
    private fun shell(command:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).use{it.readBytes()}
    @Before fun setup(){
        shell("input keyevent 224");shell("wm dismiss-keyguard");main{engine.close()}
        runBlocking{container.preferences.setBackgroundPlayback(false);items.forEach{assertEquals(WriteResult.Saved,container.library.save(it))}}
    }
    @After fun cleanup(){main{engine.close()};runBlocking{items.forEach{container.library.removeMetadata(it.id)};container.preferences.setBackgroundPlayback(false)}}
    private fun start(){main{engine.startLibraryQueue(items.map{it.id})};waitFor("real video queue") {main{engine.currentId==items[0].id&&engine.player.isPlaying&&engine.player.videoSize.width>0}}}
    private fun assertQueue(){assertEquals(items.map{it.id},main{(0 until engine.player.mediaItemCount).map{engine.player.getMediaItemAt(it).mediaId}});for(item in items)assertNotNull(runBlocking{container.library.find(item.id)})}

    @Test fun hiddenPausedWindowReleasesDecodersAndRestoresSameQueuePositionTwice(){
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            waitFor("background disabled"){main{!engine.backgroundEnabled}};start();val original=main{engine.player}
            main{engine.pause();engine.seekTo(7000)};waitFor("paused seek"){main{original.playbackState==Player.STATE_READY&&abs(original.currentPosition-7000)<300}}
            repeat(2){
                scenario.moveToState(Lifecycle.State.CREATED)
                waitFor("invisible paused task retained prepared decoders"){main{original.playbackState==Player.STATE_IDLE&&!original.playWhenReady}}
                assertTrue(main{original===engine.player&&abs(original.currentPosition-7000)<300&&original.playerError==null})
                assertNull(notification());assertQueue()
                scenario.moveToState(Lifecycle.State.RESUMED)
                waitFor("same window did not restore actual paused video"){main{original.playbackState==Player.STATE_READY&&original.playerError==null&&original.videoSize.width>0&&original.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO)}}
                assertTrue(main{original===engine.player&&!original.playWhenReady&&abs(original.currentPosition-7000)<300&&engine.queue.value.failures.isEmpty()});assertQueue()
            }
            main{engine.playFromControl()};waitFor("same player cannot resume"){main{original.isPlaying&&original.currentPosition>7000}}
            scenario.recreate();assertTrue(main{original===engine.player});assertQueue()
        }
    }

    @Test fun finishingPipKeepsBackgroundAudioQueueAndReopensActualVideo(){
        runBlocking{container.preferences.setBackgroundPlayback(true)}
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            waitFor("background enabled"){main{engine.backgroundEnabled}};start();val original=main{engine.player}
            lateinit var activity:MainActivity;scenario.onActivity{activity=it}
            main{engine.seekTo(5000)};waitFor("seek"){main{original.currentPosition>=5000}}
            main{assertTrue(activity.enterLocalVideoPip())};waitFor("PiP"){main{activity.isInPictureInPictureMode&&engine.pictureInPicture}}
            main{activity.finish()};waitFor("destroy"){main{activity.isDestroyed}}
            waitFor("audio lost on window disposal"){main{original.isPlaying&&original.trackSelectionParameters.disabledTrackTypes.contains(C.TRACK_TYPE_VIDEO)}}
            val position=main{original.currentPosition};Thread.sleep(500)
            assertTrue(main{"Background close state: before=$position after=${original.currentPosition} state=${original.playbackState} pwr=${original.playWhenReady} playing=${original.isPlaying} error=${original.playerError?.stackTraceToString()} failures=${engine.queue.value.failures}"},main{original.currentPosition>position&&original.playerError==null&&engine.queue.value.failures.isEmpty()});assertNotNull(notification());assertQueue()
            ActivityScenario.launch(MainActivity::class.java).use{
                waitFor("new window did not restore real video"){main{original.isPlaying&&original.videoSize.width>0&&original.currentTracks.isTypeSelected(C.TRACK_TYPE_VIDEO)&&original.playerError==null}}
                assertTrue(main{original===engine.player&&original.currentPosition>=position&&engine.currentId==items[0].id});assertQueue()
                notification()!!.notification.actions.first{it.title.toString()=="Stop"}.actionIntent.send()
                waitFor("Stop did not remove playback session"){main{engine.record==null&&!original.playWhenReady}&&notification()==null}
                items.forEach{assertNotNull(runBlocking{container.library.find(it.id)})}
            }
        }
    }
}
