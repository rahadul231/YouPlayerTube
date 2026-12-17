package com.youplayertube.app

import android.app.NotificationManager
import android.app.Notification
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.session.MediaController
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.platform.AndroidDocumentAccess
import com.youplayertube.app.platform.playback.LocalMediaService
import com.youplayertube.app.ui.*
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

/** Real decoder/native playlist + actual Android controls. Fixtures are test-only. */
class QueuePlaybackTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private val engine get()=container.playback
    private val extraIds=mutableListOf<String>()
    private fun item(id:String,name:String,kind:MediaKind)=MediaRecord(id,LocalUri("content://com.youplayertube.app.test.fixtures/$name"),id,kind,1)
    private val a=item("Q-A","clip-wide.mp4",MediaKind.VIDEO)
    private val b=item("Q-B","tone-long.wav",MediaKind.AUDIO)
    private val c=item("Q-C","clip-portrait.mp4",MediaKind.VIDEO)
    private fun <T> main(block:()->T):T { val result=AtomicReference<T>();instrument.runOnMainSync{result.set(block())};return result.get() }
    private fun waitFor(label:String,condition:()->Boolean) { try {compose.waitUntil(20_000,condition)}catch(cause:Throwable){throw AssertionError(label,cause)} }
    private fun shell(s:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(s)).bufferedReader().use{it.readText().trim()}
    private fun notification()=context.getSystemService(NotificationManager::class.java).activeNotifications.firstOrNull{it.id==LocalMediaService.ID}
    private fun ready(id:String,playing:Boolean=true) = waitFor("$id not ready; expected playing=$playing") {main {engine.currentId==id&&engine.player.playbackState==Player.STATE_READY&&engine.player.playWhenReady==playing&&(if(playing)engine.player.isPlaying else true)}}
    private fun start(ids:List<String>) {main {engine.startLibraryQueue(ids)};ready(ids.first())}
    private fun nativeOrder()=main{(0 until engine.player.mediaItemCount).map{engine.player.getMediaItemAt(it).mediaId}}
    private fun hash(item:MediaRecord)=context.contentResolver.openInputStream(Uri.parse((item.source as LocalUri).uri))!!.use{java.security.MessageDigest.getInstance("SHA-256").digest(it.readBytes()).toList()}
    @Before fun setup() {
        shell("input keyevent 224");shell("wm dismiss-keyguard")
        main{engine.close()};runBlocking{container.preferences.setBackgroundPlayback(false)}
        for (item in listOf(a,b,c))runBlocking{assertEquals(WriteResult.Saved,container.library.save(item))}
    }
    @After fun cleanup() {
        shell("input keyevent 224");shell("wm dismiss-keyguard")
        main{engine.close()}
        runBlocking{container.preferences.setBackgroundPlayback(false);(listOf(a.id,b.id,c.id)+extraIds).forEach{container.library.removeMetadata(it)}}
    }
    @Test fun librarySelectionTransportAndNativeCompletionFollowOrderedQueue() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            compose.onNode(hasText("Library") and hasClickAction()).performClick()
            for(item in listOf(b,a,c)) {
                compose.onNodeWithTag("library-list").performScrollToNode(hasContentDescription("Select ${item.title} for queue"))
                compose.onNodeWithContentDescription("Select ${item.title} for queue").performScrollTo().performClick()
            }
            compose.onNodeWithTag("library-list").performScrollToNode(hasText("Play selected queue (3)"))
            compose.onNodeWithText("Play selected queue (3)").performScrollTo().performClick()
            ready(b.id);val player=main{engine.player};assertEquals(listOf(b.id,a.id,c.id),nativeOrder())
            compose.onNodeWithContentDescription("Previous").assertIsNotEnabled()
            compose.onNodeWithContentDescription("Next").performClick();ready(a.id)
            compose.onNodeWithContentDescription("Previous").performClick();ready(b.id)
            compose.onNodeWithContentDescription("Pause").performClick()
            compose.onNodeWithContentDescription("Next").performClick();ready(a.id,false)
            compose.onNodeWithContentDescription("Play").performClick();ready(a.id)
            main{engine.seekTo(engine.player.duration-150)}
            ready(c.id)
            compose.onNodeWithTag("player-title").assertTextEquals(c.title)
            assertEquals(listOf(b.id,a.id,c.id),nativeOrder());assertSame(player,main{engine.player})
            compose.onNodeWithContentDescription("Next").assertIsNotEnabled()
            scenario.onActivity{assertEquals(c.id,ViewModelProvider(it)[AppViewModel::class.java].state.value.playing?.id)}
        }
    }
    @Test fun queueDialogReorderAndRemovalPreserveLibraryOriginalBytesAndCurrentPosition() {
        val hashes=listOf(a,b,c).associate{it.id to hash(it)}
        ActivityScenario.launch(MainActivity::class.java).use {
            start(listOf(a.id,b.id,c.id));main{engine.pause();engine.seekTo(6000)}
            waitFor("seek not complete"){main{abs(engine.player.currentPosition-6000)<250}}
            compose.onNodeWithContentDescription("View playback queue").performClick()
            repeat(2) {
                compose.onNodeWithTag("queue-list").performScrollToNode(hasContentDescription("Move Q-C up in queue"))
                compose.onNodeWithContentDescription("Move Q-C up in queue").performScrollTo().performClick()
            }
            assertEquals(listOf(c.id,a.id,b.id),nativeOrder())
            assertTrue(main{engine.currentId==a.id&&!engine.player.playWhenReady&&abs(engine.player.currentPosition-6000)<250})
            compose.onNodeWithContentDescription("Remove Q-C from queue").performScrollTo().performClick()
            assertEquals(listOf(a.id,b.id),nativeOrder())
            compose.onNodeWithContentDescription("Remove Q-A from queue").performScrollTo().performClick();ready(b.id,false)
            compose.onNodeWithTag("queue-list").performScrollToNode(hasContentDescription("Remove Q-B from queue"))
            compose.onNodeWithContentDescription("Remove Q-B from queue").performScrollTo().performClick()
            compose.onNodeWithText("Your queue is empty. Select files in Library, then Play selected queue.").assertIsDisplayed()
            assertTrue(main{engine.record==null&&engine.player.mediaItemCount==0})
            for(item in listOf(a,b,c)) {assertNotNull(runBlocking{container.library.find(item.id)});assertEquals(hashes[item.id],hash(item))}
        }
    }
    @Test fun missingAndDamagedEntriesSkipWithoutLoopingOrDeletingLibraryRows() {
        val missing=item("Q-missing","not-there.wav",MediaKind.AUDIO)
        val damaged=item("Q-damaged","sample.wmv",MediaKind.VIDEO)
        for(item in listOf(missing,damaged)){extraIds+=item.id;runBlocking{assertEquals(WriteResult.Saved,container.library.save(item))}}
        ActivityScenario.launch(MainActivity::class.java).use {
            main{engine.startLibraryQueue(listOf(missing.id,damaged.id,b.id))};ready(b.id)
            assertEquals(setOf(missing.id,damaged.id),engine.queue.value.failures.keys)
            var transitions=0
            val listener=object:Player.Listener{override fun onMediaItemTransition(item:androidx.media3.common.MediaItem?,reason:Int){transitions++}}
            main{engine.player.addListener(listener);engine.startLibraryQueue(listOf(missing.id,damaged.id))}
            waitFor("all unavailable queue did not pause"){main{engine.currentId==damaged.id&&!engine.player.playWhenReady&&engine.queue.value.failures.size==2}}
            Thread.sleep(500)
            assertTrue(main{transitions<=3&&engine.player.mediaItemCount==2&&engine.state.value.error!=null})
            main{engine.player.removeListener(listener)}
            for(item in listOf(missing,damaged,b))assertNotNull(runBlocking{container.library.find(item.id)})
        }
    }
    @Test fun actualLostReadGrantForUpcomingItemIsSkippedAndItsLibraryEntryKept() {
        val control=Uri.parse("content://com.youplayertube.app.test.recovery.control")
        context.contentResolver.call(control,"create","queue-grant.wav",null)
        context.contentResolver.call(control,"grant","queue-grant.wav",null)
        val record=runBlocking{container.importer.import("content://com.youplayertube.app.test.recovery/queue-grant.wav")} as ImportResult.Imported
        extraIds+=record.record.id
        context.contentResolver.call(control,"revoke","queue-grant.wav",null)
        ActivityScenario.launch(MainActivity::class.java).use {
            start(listOf(a.id,record.record.id,c.id))
            main{engine.next()};ready(c.id)
            assertTrue(engine.queue.value.failures.containsKey(record.record.id))
            assertNotNull(runBlocking{container.library.find(record.record.id)})
            assertEquals(FileAvailability.ACCESS_LOST,runBlocking{AndroidDocumentAccess(context).availability(record.record.source as LocalUri)})
        }
    }
    @Test fun mediaSessionAndNotificationTransportStayConsistentBehindHomeAndScreenLock() {
        runBlocking{container.preferences.setBackgroundPlayback(true)}
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            waitFor("background preference"){main{engine.backgroundEnabled}}
            start(listOf(a.id,b.id,c.id));val player=main{engine.player}
            waitFor("notification"){notification()!=null}
            val token=notification()!!.notification.extras.getParcelable<MediaSession.Token>(Notification.EXTRA_MEDIA_SESSION)!!
            val controller=MediaController(context,token)
            waitFor("session queue metadata"){controller.queue?.map{it.description.mediaId}==listOf(a.id,b.id,c.id)}
            assertFalse(controller.playbackState!!.actions and PlaybackState.ACTION_SKIP_TO_PREVIOUS != 0L)
            notification()!!.notification.actions.first{it.title.toString()=="Next"}.actionIntent.send();ready(b.id)
            try {
                waitFor("notification current title"){notification()?.notification?.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()==b.title}
            } catch(cause:Throwable) { throw AssertionError("title=${notification()?.notification?.extras?.getCharSequence(Notification.EXTRA_TITLE)}, session=${controller.metadata?.description?.title}, current=${main{engine.currentId}}, error=${main{engine.player.playerError}}",cause) }
            waitFor("native skip capabilities"){controller.playbackState!!.actions and PlaybackState.ACTION_SKIP_TO_PREVIOUS != 0L}
            controller.transportControls.pause();ready(b.id,false)
            controller.transportControls.skipToNext();ready(c.id,false)
            val selected=controller.queue!!.first{it.description.mediaId==b.id}.queueId
            controller.transportControls.skipToQueueItem(selected);ready(b.id,false)
            waitFor("final notification title after rapid paused queue changes") {
                notification()?.notification?.extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()==b.title &&
                    controller.metadata?.description?.title?.toString()==b.title
            }
            scenario.moveToState(Lifecycle.State.CREATED)
            shell("input keyevent 223")
            controller.transportControls.play();ready(b.id)
            val before=main{player.currentPosition};Thread.sleep(500)
            assertTrue(main{player===engine.player&&player.currentPosition>before&&player.mediaItemCount==3})
            controller.transportControls.skipToPrevious();ready(a.id)
            notification()!!.notification.actions.first{it.title.toString()=="Stop"}.actionIntent.send()
            waitFor("Stop left notification/queue"){notification()==null&&main{engine.record==null&&engine.player.mediaItemCount==0}}
            shell("input keyevent 224");shell("wm dismiss-keyguard");scenario.moveToState(Lifecycle.State.RESUMED)
            assertEquals(3,runBlocking{listOf(a,b,c).count{container.library.find(it.id)!=null}})
        }
    }
    @Test fun fullscreenRotationRecreationAndMixedMediaPipKeepSameQueueAndPlayer() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            start(listOf(a.id,b.id,c.id));val player=main{engine.player}
            waitFor("initial video frame not ready before pause/recreation") {main{player.videoSize.width>0}}
            main{engine.pause();engine.seekTo(6000)};ready(a.id,false)
            compose.onNodeWithContentDescription("Enter fullscreen").performClick()
            scenario.onActivity{it.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE}
            waitFor("landscape"){main{context.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE}}
            scenario.recreate();ready(a.id,false)
            lateinit var activity:MainActivity;scenario.onActivity{activity=it}
            assertSame(player,main{engine.player});assertEquals(listOf(a.id,b.id,c.id),nativeOrder())
            assertTrue(main{abs(player.currentPosition-6000)<300})
            waitFor("recreated paused video window is not ready for PiP") {
                main{player.videoSize.width>0&&activity.hasWindowFocus()&&activity.lifecycle.currentState==Lifecycle.State.RESUMED}
            }
            main{assertTrue("PiP entry rejected: size=${player.videoSize}, error=${player.playerError}, focus=${activity.hasWindowFocus()}, AppOps="+activity.getSystemService(android.app.AppOpsManager::class.java).checkOpNoThrow(android.app.AppOpsManager.OPSTR_PICTURE_IN_PICTURE,android.os.Process.myUid(),activity.packageName),activity.enterLocalVideoPip())}
            waitFor("PiP"){main{activity.isInPictureInPictureMode&&engine.pictureInPicture}}
            Thread.sleep(600)
            main{engine.next()};ready(b.id,false)
            waitFor("audio successor PiP action"){main{activity.pictureInPictureActions.any{it.title.toString()=="Play"}}}
            main{activity.pictureInPictureActions.first{it.title.toString()=="Play"}.actionIntent.send()};ready(b.id)
            main{engine.next()};ready(c.id)
            waitFor("portrait video successor"){main{player.videoSize.width>0&&activity.pictureInPictureAspectRatio<1}}
            main{engine.pause();engine.seekTo(7000)};ready(c.id,false)
            QueueNativePipTools.expand(instrument,activity){label,check->waitFor(label,check)}
            assertSame(player,main{engine.player});assertEquals(listOf(a.id,b.id,c.id),nativeOrder())
            assertTrue(main{abs(player.currentPosition-7000)<300&&!player.playWhenReady})
            scenario.onActivity{assertTrue(ViewModelProvider(it)[AppViewModel::class.java].state.value.fullscreen)}
            compose.waitForIdle()
            scenario.onActivity{assertEquals(Lifecycle.State.RESUMED,it.lifecycle.currentState);it.onBackPressedDispatcher.onBackPressed()}
            compose.onNodeWithContentDescription("Enter fullscreen").assertIsDisplayed()
            assertEquals(3,main{player.mediaItemCount})
        }
    }
    @Test fun twoHundredPercentSmallLandscapeQueueControlsRemainReachable() {
        val oldSize=Regex("""Override size: (\d+x\d+)""").find(shell("wm size"))?.groupValues?.get(1)
        val oldDensity=Regex("""Override density: (\d+)""").find(shell("wm density"))?.groupValues?.get(1)
        val oldFont=shell("settings get system font_scale")
        try {
            shell("wm size 480x960");shell("wm density 320");shell("settings put system font_scale 2.0")
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                start(listOf(a.id,b.id,c.id))
                scenario.onActivity{it.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE}
                waitFor("small landscape"){main{context.resources.configuration.orientation==Configuration.ORIENTATION_LANDSCAPE}}
                scenario.onActivity{assertEquals(2f,it.resources.configuration.fontScale,.01f)}
                compose.onNodeWithContentDescription("View playback queue").performClick()
                for(label in listOf("Play queue item Q-C","Move Q-C up in queue","Remove Q-C from queue")) {
                    compose.onNodeWithTag("queue-list").performScrollToNode(hasContentDescription(label))
                    val node=compose.onNodeWithContentDescription(label);node.performScrollTo().assertIsDisplayed()
                    val bounds=node.fetchSemanticsNode().touchBoundsInRoot
                    val min=with(compose.density){androidx.compose.ui.unit.Dp(48f).toPx()}
                    assertTrue(bounds.width+.5f>=min&&bounds.height+.5f>=min)
                }
                compose.onNodeWithContentDescription("Close queue").performClick()
                assertTrue(main{engine.player.mediaItemCount==3&&engine.player.isPlaying})
            }
        } finally {
            shell("wm size ${oldSize?:"reset"}");shell("wm density ${oldDensity?:"reset"}")
            if(oldFont=="null")shell("settings delete system font_scale") else shell("settings put system font_scale $oldFont")
        }
    }
    @Test fun queueLookupCompletingAfterHomeDoesNotStartPlaybackWithBackgroundDisabled() {
        val gate=kotlinx.coroutines.CompletableDeferred<Unit>()
        val started=kotlinx.coroutines.CompletableDeferred<Unit>()
        val slow=object:LibraryRepository by container.library {
            override suspend fun find(id:String):MediaRecord? { started.complete(Unit);gate.await();return container.library.find(id) }
        }
        val isolated=main{com.youplayertube.app.platform.playback.PlaybackEngine(context,container.preferences,slow,container.historyRecorder)}
        try {
            main{isolated.markForeground(true);isolated.startLibraryQueue(listOf(b.id,a.id))}
            waitFor("lookup was not pending"){started.isCompleted}
            main{isolated.markForeground(false)}
            gate.complete(Unit)
            waitFor("pending queue did not finish"){main{!isolated.queue.value.loading&&isolated.player.mediaItemCount==2}}
            Thread.sleep(500)
            assertTrue(main{!isolated.player.playWhenReady&&isolated.queue.value.message!=null&&isolated.player.playbackState==Player.STATE_IDLE})
        } finally {main{isolated.release()}}
    }

}
