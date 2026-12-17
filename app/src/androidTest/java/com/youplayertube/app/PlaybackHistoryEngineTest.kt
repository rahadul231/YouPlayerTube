package com.youplayertube.app

import android.app.Notification
import android.app.NotificationManager
import android.media.session.MediaController
import android.media.session.MediaSession
import android.os.ParcelFileDescriptor
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.platform.playback.LocalMediaService
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class PlaybackHistoryEngineTest {
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private val engine get()=container.playback
    private lateinit var oldPrefs:AppPreferences
    private val audio=MediaRecord("history-engine-audio",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav?history-engine=a"),"History background audio",MediaKind.AUDIO,1)
    private val video=MediaRecord("history-engine-video",LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4?history-engine=v"),"History PiP video",MediaKind.VIDEO,2)
    private fun <T> main(block:()->T):T{val r=AtomicReference<T>();instrument.runOnMainSync{r.set(block())};return r.get()}
    private fun waitFor(label:String,block:()->Boolean){val end=android.os.SystemClock.elapsedRealtime()+20000;while(android.os.SystemClock.elapsedRealtime()<end){if(block())return;Thread.sleep(50)};fail(label)}
    private fun shell(s:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(s)).use{it.readBytes()}
    private fun latest(id:String)=runBlocking{container.history.historyItem(id)}
    private fun notification()=context.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull{it.id==LocalMediaService.ID}
    @Before fun prepare(){
        shell("input keyevent 224");shell("wm dismiss-keyguard");main{engine.close()}
        runBlocking{oldPrefs=container.preferences.preferences.first();container.historyRecorder.setRecording(true);container.historyRecorder.clear();container.preferences.setBackgroundPlayback(true);for(m in listOf(audio,video))container.library.save(m)}
    }
    @After fun cleanup(){shell("input keyevent 224");shell("wm dismiss-keyguard");main{engine.close()};runBlocking{for(m in listOf(audio,video))container.library.removeMetadata(m.id);container.preferences.setBackgroundPlayback(oldPrefs.backgroundPlayback);container.historyRecorder.setRecording(oldPrefs.historyRecording)}}
    @Test fun backgroundNotificationAndPipControlsUseActualPlaybackAndClearCannotStopOrResurrectIt(){
        ActivityScenario.launch(MainActivity::class.java).use{s->
            lateinit var activity:MainActivity;s.onActivity{activity=it};val task=main{activity.taskId}
            waitFor("background enabled"){main{engine.backgroundEnabled}}
            main{engine.startLibraryQueue(listOf(audio.id,video.id))}
            waitFor("foreground audio history"){main{engine.currentId==audio.id&&engine.player.isPlaying}&&latest(audio.id)!=null}
            val original=main{engine.player};val first=latest(audio.id)!!.lastPlayedAt
            waitFor("media notification"){notification()!=null}
            val token=notification()!!.notification.extras.getParcelable<MediaSession.Token>(Notification.EXTRA_MEDIA_SESSION)!!
            val controls=MediaController(context,token).transportControls
            shell("input keyevent 3")
            waitFor("real Home background audio"){main{!engine.foreground&&original.isPlaying}}
            shell("input keyevent 223");val p=main{original.currentPosition};waitFor("locked audio did not advance"){main{original.isPlaying&&original.currentPosition>p+200}}
            controls.pause();waitFor("notification pause"){main{!original.isPlaying}}
            controls.play();waitFor("notification resume history"){main{original.isPlaying}&&(latest(audio.id)?.lastPlayedAt ?: 0)>first}
            controls.skipToNext();waitFor("background queue Next history"){main{engine.currentId==video.id&&original.isPlaying}&&latest(video.id)!=null}
            shell("input keyevent 224");shell("wm dismiss-keyguard")
            // Home put the actual task behind the launcher. Exercise the app's
            // real notification return path rather than forcing Scenario state.
            requireNotNull(notification()!!.notification.contentIntent).send()
            waitFor("notification did not restore the same Activity"){main{engine.foreground&&activity.lifecycle.currentState==Lifecycle.State.RESUMED}}
            s.onActivity{assertSame(activity,it);assertEquals(task,it.taskId)}
            waitFor("video renderer ready"){main{original.isPlaying&&original.videoSize.width>0}}
            main{assertTrue(activity.enterLocalVideoPip())};waitFor("native PiP"){main{activity.isInPictureInPictureMode&&engine.pictureInPicture&&original.isPlaying}}
            assertSame(original,main{engine.player});val beforePause=latest(video.id)!!.lastPlayedAt
            waitFor("PiP Pause action"){main{activity.pictureInPictureActions.any{it.title.toString()=="Pause"}}}
            main{activity.pictureInPictureActions.first{it.title.toString()=="Pause"}.actionIntent.send()}
            waitFor("PiP paused"){main{!original.isPlaying&&activity.pictureInPictureActions.any{it.title.toString()=="Play"}}}
            main{activity.pictureInPictureActions.first{it.title.toString()=="Play"}.actionIntent.send()}
            waitFor("PiP resume history"){main{original.isPlaying}&&(latest(video.id)?.lastPlayedAt ?: 0)>beforePause}
            runBlocking{assertEquals(WriteResult.Saved,container.historyRecorder.clear())}
            val clearedPosition=main{original.currentPosition}
            waitFor("clear interrupted playback"){main{original.isPlaying&&original.currentPosition>clearedPosition+250}}
            assertNull(latest(audio.id));assertNull(latest(video.id));assertNotNull(runBlocking{container.library.find(video.id)})
            assertEquals(listOf(audio.id,video.id),main{engine.queue.value.items.map{it.id}})
            runBlocking{assertEquals(WriteResult.Saved,container.historyRecorder.setRecording(false))}
            main{engine.pause()};waitFor("pause with history off"){main{!original.isPlaying}}
            main{engine.playFromControl()};waitFor("actual PiP play with recording off"){main{original.isPlaying}}
            assertNull(latest(video.id));assertSame(original,main{engine.player})
        }
    }
}
