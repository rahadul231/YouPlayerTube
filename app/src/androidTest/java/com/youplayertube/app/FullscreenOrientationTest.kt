package com.youplayertube.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.AppViewModel
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

/** Only this test writes emulator rotation settings, restoring both values in finally. */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class FullscreenOrientationTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val container get()=(instrument.targetContext.applicationContext as YouPlayerTubeApplication).container
    private val engine get()=container.playback
    private fun item(name:String)=MediaRecord("orientation-$name",LocalUri("content://com.youplayertube.app.test.fixtures/$name"),name,MediaKind.VIDEO,1)
    private val wide=item("clip-wide.mp4")
    private val portrait=item("clip-portrait.mp4")
    private val square=item("orientation-square.mp4")
    private val rot90=item("orientation-rot90.mp4")
    private val rot270=item("orientation-rot270.mp4")
    private val items get()=listOf(wide,portrait,square,rot90,rot270)
    private fun <T> main(block:()->T):T {val out=AtomicReference<T>();instrument.runOnMainSync{out.set(block())};return out.get()}
    private fun shell(command:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).bufferedReader().use{it.readText().trim()}
    private fun waitFor(label:String,check:()->Boolean) {try{compose.waitUntil(20_000,check)}catch(cause:Throwable){throw AssertionError(label+main{" requested=${activity?.requestedOrientation} configuration=${activity?.resources?.configuration?.orientation} id=${engine.currentId} state=${engine.player.playbackState} pwr=${engine.player.playWhenReady} size=${engine.player.videoSize.width}x${engine.player.videoSize.height} format=${engine.player.videoFormat} position=${engine.player.currentPosition} error=${engine.player.playerError}"},cause)}}
    private var activity:MainActivity?=null
    private fun trace(s:String)=instrument.sendStatus(2,android.os.Bundle().apply{putString("stream","FULLSCREEN_ORIENTATION: $s\n")})
    @Before fun prepare(){main{engine.close()};runBlocking{container.preferences.setBackgroundPlayback(false);items.forEach{assertEquals(WriteResult.Saved,container.library.save(it))}}}
    @After fun cleanup(){main{engine.close()};runBlocking{items.forEach{container.library.removeMetadata(it.id)}};activity=null}
    private fun bothRotationSettings(block:(ActivityScenario<MainActivity>,Int)->Unit){
        val beforeAuto=shell("settings get system accelerometer_rotation")
        val beforeUser=shell("settings get system user_rotation")
        try {for(auto in listOf(0,1)){
            shell("settings put system accelerometer_rotation $auto");shell("settings put system user_rotation 0")
            assertEquals(auto.toString(),shell("settings get system accelerometer_rotation"))
            main{engine.close()} // Each setting starts with an independent fixture/player session.
            ActivityScenario.launch(MainActivity::class.java).use{scenario->scenario.onActivity{activity=it};block(scenario,auto)}
            trace("autoRotate=$auto completed; globalAutoStill="+shell("settings get system accelerometer_rotation"))
            assertEquals("App changed global rotation",auto.toString(),shell("settings get system accelerometer_rotation"))
        }}finally{
            for((key,value)in listOf("accelerometer_rotation" to beforeAuto,"user_rotation" to beforeUser)){
                shell(if(value=="null"||value.isBlank())"settings delete system $key" else "settings put system $key $value")
            }
        }
    }
    private fun ready(record:MediaRecord,ratio:Float){waitFor("Displayed dimensions/decoder not ready for ${record.title}"){main{engine.currentId==record.id&&engine.player.playbackState==Player.STATE_READY&&engine.player.videoSize.width>0&&abs(engine.player.videoSize.width*engine.player.videoSize.pixelWidthHeightRatio/engine.player.videoSize.height-ratio)<0.01f&&engine.player.playerError==null}}}
    private fun open(record:MediaRecord,ratio:Float){main{ViewModelProvider(activity!!)[AppViewModel::class.java].attachPlayback(record,6000);engine.open(record,6000,false)};ready(record,ratio);waitFor("UI not attached"){main{activity?.let{ViewModelProvider(it)[AppViewModel::class.java].state.value.playing?.id==record.id}==true}}}
    private fun axis(expected:Int){waitFor("Wrong physical fullscreen axis"){main{activity?.resources?.configuration?.orientation==expected}};compose.waitForIdle()}
    private fun policy(expected:Int){waitFor("Previous requested-orientation policy not restored"){main{activity?.requestedOrientation==expected}}}
    private fun prior(value:Int,axis:Int){main{activity!!.requestedOrientation=value};axis(axis)}
    private fun enter(axis:Int){compose.onNodeWithContentDescription("Enter fullscreen").performClick();axis(axis);compose.onNodeWithContentDescription("Exit fullscreen").assertDoesNotExist()}
    private fun show(){compose.onNodeWithTag("video-toggle").performClick();compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()}
    private fun exit(){show();compose.onNodeWithContentDescription("Exit fullscreen").performClick()}
    private fun frame(view:View):PlayerView? {if(view is PlayerView)return view;if(view is ViewGroup)for(i in 0 until view.childCount)frame(view.getChildAt(i))?.let{return it};return null}
    private fun fit(ratio:Float):Pair<Int,Int>{var dimensions=0 to 0;waitFor("FIT video frame does not match displayed aspect"){main{val v=frame(activity!!.window.decorView);val f=v?.findViewById<View>(androidx.media3.ui.R.id.exo_content_frame);dimensions=(f?.width?:0)to(f?.height?:0);v?.resizeMode==AspectRatioFrameLayout.RESIZE_MODE_FIT&&dimensions.second>0&&abs(dimensions.first.toFloat()/dimensions.second-ratio)<0.08f}};return dimensions}
    private fun retained(player:Player,position:Long,playing:Boolean){main{assertSame(player,engine.player);assertEquals(playing,engine.player.playWhenReady);assertNull(engine.player.playerError);assertTrue("Position reset/jumped",abs(engine.player.currentPosition-position)<(if(playing)10000 else 350))}}

    @Test fun explicitFullscreenUsesDisplayAxisAndSquareKeepsCurrentWithAutoRotateOffAndOn()=bothRotationSettings{_,auto->
        val player=main{engine.player}
        for((record,ratio,expected)in listOf(Triple(wide,256f/144,Configuration.ORIENTATION_LANDSCAPE),Triple(portrait,144f/256,Configuration.ORIENTATION_PORTRAIT))){
            open(record,ratio);prior(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,Configuration.ORIENTATION_PORTRAIT)
            val pos=main{player.currentPosition};enter(expected);val hiddenFrame=fit(ratio);show();assertEquals(hiddenFrame,fit(ratio))
            compose.onNodeWithContentDescription("Seek forward 10 seconds").performClick();waitFor("Overlay seeking failed"){main{player.currentPosition>pos+9000}}
            compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()
            main{engine.seekTo(pos)};compose.onNodeWithTag("video-toggle").performClick();compose.onNodeWithContentDescription("Exit fullscreen").assertDoesNotExist()
            retained(player,pos,false);exit();policy(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);axis(Configuration.ORIENTATION_PORTRAIT)
            trace("auto=$auto file=${record.title} displayAxis=$expected FIT=true controlsDoNotResize=true restore=PORTRAIT")
        }
        open(square,1f)
        for((request,expected)in listOf(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT to Configuration.ORIENTATION_PORTRAIT,ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE to Configuration.ORIENTATION_LANDSCAPE)){
            prior(request,expected);enter(expected);policy(ActivityInfo.SCREEN_ORIENTATION_LOCKED);fit(1f);exit();policy(request);axis(expected)
        }
    }
    @Test fun realRotationMetadataDeterminesDisplayedRatherThanEncodedAxis()=bothRotationSettings{_,auto->
        for((record,ratio,expected)in listOf(Triple(rot90,144f/256,Configuration.ORIENTATION_PORTRAIT),Triple(rot270,256f/144,Configuration.ORIENTATION_LANDSCAPE))){
            open(record,ratio);val player=main{engine.player};val pos=main{player.currentPosition}
            main{assertTrue("Fixture has no rotation metadata",engine.player.videoFormat!!.rotationDegrees in listOf(90,270))}
            prior(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,Configuration.ORIENTATION_PORTRAIT);enter(expected);fit(ratio);retained(player,pos,false);exit();policy(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
            trace("auto=$auto metadataFile=${record.title} encodedRotation="+main{engine.player.videoFormat!!.rotationDegrees}+" displayed="+main{engine.player.videoSize}+" requestedAxis=$expected")
        }
    }
    @Test fun buttonBackCloseAndRecreationRestoreExactPreviousPolicy()=bothRotationSettings{scenario,auto->
        for(path in listOf("button","back","close","recreate")){
            open(wide,256f/144);prior(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,Configuration.ORIENTATION_PORTRAIT)
            val player=main{engine.player};val pos=main{player.currentPosition};enter(Configuration.ORIENTATION_LANDSCAPE)
            if(path=="recreate"){scenario.recreate();scenario.onActivity{activity=it};ready(wide,256f/144);axis(Configuration.ORIENTATION_LANDSCAPE);retained(player,pos,false)}
            when(path){"button","recreate"->exit();"back"->main{activity!!.onBackPressedDispatcher.onBackPressed()};"close"->{show();compose.onNodeWithContentDescription("Close player").performClick()}}
            policy(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);axis(Configuration.ORIENTATION_PORTRAIT)
            if(path!="close")retained(player,pos,false)
            trace("auto=$auto exit=$path exactPolicyRestored=true")
        }
        // Preserve a non-fixed policy too, rather than hardcoding UNSPECIFIED on exit.
        open(portrait,144f/256);main{activity!!.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED};enter(Configuration.ORIENTATION_PORTRAIT);exit();policy(ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)
    }
    @Test fun pipRestoresPriorPolicyAndExpandsSamePlayingFullscreenPlayer()=bothRotationSettings{_,auto->
        open(wide,256f/144);prior(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,Configuration.ORIENTATION_PORTRAIT)
        val player=main{engine.player};main{engine.playFromControl()};waitFor("playing"){main{player.isPlaying}};val pos=main{player.currentPosition}
        enter(Configuration.ORIENTATION_LANDSCAPE)
        main{assertTrue(activity!!.enterLocalVideoPip())};waitFor("PiP did not enter"){main{activity!!.isInPictureInPictureMode&&engine.pictureInPicture}}
        policy(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);retained(player,pos,true)
        QueueNativePipTools.expand(instrument,activity!!){label,check->waitFor(label,check)}
        axis(Configuration.ORIENTATION_LANDSCAPE);retained(player,pos,true)
        main{activity!!.onBackPressedDispatcher.onBackPressed()};policy(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);axis(Configuration.ORIENTATION_PORTRAIT)
        trace("auto=$auto PiP restores policy; native expand retains player/position/playing and fullscreen axis")
        enter(Configuration.ORIENTATION_LANDSCAPE)
        try {
            shell("appops set com.youplayertube.app PICTURE_IN_PICTURE deny")
            main{assertFalse("Disabled PiP must fail gracefully",activity!!.enterLocalVideoPip())}
            policy(ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE);axis(Configuration.ORIENTATION_LANDSCAPE)
            main{assertSame(player,engine.player);assertTrue(player.playWhenReady)}
        } finally {shell("appops set com.youplayertube.app PICTURE_IN_PICTURE allow")}
        main{activity!!.onBackPressedDispatcher.onBackPressed()};policy(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)

    }
    @Test fun mixedFullscreenQueueReevaluatesAxisWithoutReplacingPlayer()=bothRotationSettings{_,auto->
        prior(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,Configuration.ORIENTATION_PORTRAIT)
        main{engine.startLibraryQueue(listOf(wide.id,portrait.id,square.id,rot270.id))};ready(wide,256f/144)
        main{engine.pause();engine.seekTo(6000)};enter(Configuration.ORIENTATION_LANDSCAPE);val player=main{engine.player}
        for((record,ratio,expected)in listOf(Triple(portrait,144f/256,Configuration.ORIENTATION_PORTRAIT),Triple(square,1f,Configuration.ORIENTATION_PORTRAIT),Triple(rot270,256f/144,Configuration.ORIENTATION_LANDSCAPE))){
            main{engine.next()};ready(record,ratio);axis(expected);fit(ratio)
            main{assertSame(player,engine.player);assertFalse(player.playWhenReady);assertEquals(listOf(wide.id,portrait.id,square.id,rot270.id),(0 until player.mediaItemCount).map{player.getMediaItemAt(it).mediaId})}
            trace("auto=$auto queue=${record.title} axis=$expected paused=true canonicalQueue=true")
        }
        main{activity!!.onBackPressedDispatcher.onBackPressed()};policy(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);axis(Configuration.ORIENTATION_PORTRAIT)
    }
}
