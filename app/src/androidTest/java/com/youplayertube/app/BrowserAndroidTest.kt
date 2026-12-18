package com.youplayertube.app

import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.SystemClock
import android.view.MotionEvent
import android.webkit.WebView
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.browser.*
import com.youplayertube.app.platform.browser.BrowserActivity
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import org.json.*
import java.util.concurrent.*
import java.util.concurrent.atomic.AtomicReference

class BrowserAndroidTest {
    @get:Rule val compose=createEmptyComposeRule()
    @get:Rule val name=org.junit.rules.TestName()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private fun <T> main(block:()->T):T{val ref=AtomicReference<T>();instrument.runOnMainSync{ref.set(block())};return ref.get()}
    private fun waitFor(label:String,block:()->Boolean){
        // DOM/IO progress uses real time, but Activity chrome/effects need Compose's
        // test clock. A Thread.sleep loop can observe loaded, unattached WebViews
        // and saved preferences whose reload effect has never received a frame.
        try{compose.waitUntil(25000,block)}catch(cause:Throwable){throw AssertionError(label,cause)}
    }
    private fun js(a:BrowserActivity,code:String):String{val latch=CountDownLatch(1);var value="";main{a.web.evaluateJavascript(code){value=it;latch.countDown()}};assertTrue("Javascript result",latch.await(10,TimeUnit.SECONDS));return value}
    private fun shell(command:String)=android.os.ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).use{it.readBytes()}
    private fun tapElement(a:BrowserActivity,id:String){
        require(id.matches(Regex("[a-z-]+")))
        js(a,"document.getElementById('$id').scrollIntoView({block:'center'});true")
        waitFor("real user target visible"){js(a,"(function(){var r=document.getElementById('$id').getBoundingClientRect();return r.top>=0 && r.bottom<=innerHeight && r.width>0})()")=="true"}
        val rect=JSONArray(JSONTokener(js(a,"JSON.stringify((function(){var r=document.getElementById('$id').getBoundingClientRect();return [r.left+r.width/2,r.top+r.height/2]})())")).nextValue().toString())
        val scale=main{a.resources.displayMetrics.density};val location=IntArray(2);main{a.web.getLocationOnScreen(location)}
        val x=location[0]+rect.getDouble(0).toFloat()*scale;val y=location[1]+rect.getDouble(1).toFloat()*scale
        val now=SystemClock.uptimeMillis()
        for((action,time) in listOf(MotionEvent.ACTION_DOWN to now,MotionEvent.ACTION_UP to now+80)){
            val event=MotionEvent.obtain(now,time,action,x,y,0);try{instrument.sendPointerSync(event)}finally{event.recycle()}
        }
    }
    private fun blocked(a:BrowserActivity):Int {
        val field=BrowserActivity::class.java.getDeclaredField("counter");field.isAccessible=true
        return (field.get(a) as java.util.concurrent.atomic.AtomicInteger).get()
    }
    private fun evidence(a:BrowserActivity,stage:String){
        // Only synthetic pilot/example pages are used. Never capture user forms,
        // authentication URLs, cookies, tokens or the contents of real websites.
        runCatching{
            val tag=InstrumentationRegistry.getArguments().getString("browserEvidenceTag")?:"current"
            val prefix="browser-$tag-${name.methodName}-$stage"
            val data=main{JSONObject().apply{
                put("composeClockMs",compose.mainClock.currentTime);put("api",android.os.Build.VERSION.SDK_INT);put("width",a.web.width);put("height",a.web.height)
                put("measuredWidth",a.web.measuredWidth);put("measuredHeight",a.web.measuredHeight)
                put("attached",a.web.isAttachedToWindow);put("shown",a.web.isShown)
                put("parentHeight",(a.web.parent as? android.view.View)?.height)
                put("windowHeight",a.window.decorView.height);put("fontScale",a.resources.configuration.fontScale)
                put("orientation",a.resources.configuration.orientation);put("blockedRequests",blocked(a))
                put("pilotFilteringDisabled","appassets.androidplatform.net" in a.model.state.value.settings.disabledHosts)
                put("canGoBack",a.web.canGoBack());put("canGoForward",a.web.canGoForward())
                val list=a.web.copyBackForwardList();put("historySize",list.size);put("historyIndex",list.currentIndex)
                put("controlledHistoryPaths",JSONArray((0 until list.size).map{android.net.Uri.parse(list.getItemAtIndex(it).url).path}))
            }}
            data.put("controlledDom",js(a,"JSON.stringify({ready:document.readyState,hasUserActivation:navigator.userActivation?navigator.userActivation.hasBeenActive:null,viewport:[innerWidth,innerHeight],ad:(function(){var i=document.getElementById('ad');return i?{complete:i.complete,width:i.naturalWidth,result:document.getElementById('ad-result').textContent}:null})(),video:(function(){var v=document.getElementById('video');return v?{width:v.videoWidth,height:v.videoHeight,time:v.currentTime,paused:v.paused}:null})()})"))
            java.io.File(context.filesDir,"$prefix.json").writeText(data.toString(2))
            instrument.uiAutomation.takeScreenshot()?.let{bitmap->java.io.File(context.filesDir,"$prefix.png").outputStream().use{bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)};bitmap.recycle()}
        }
    }
    private fun withBrowser(block:(ActivityScenario<BrowserActivity>,BrowserActivity)->Unit){ActivityScenario.launch(BrowserActivity::class.java).use{s->lateinit var a:BrowserActivity;s.onActivity{a=it};waitFor("browser preferences ready"){a.model.state.value.ready};try{block(s,a)}finally{evidence(a,"final")}}}
    private fun page(a:BrowserActivity,value:String=BrowserUrl.PILOT){main{a.navigate(value)};compose.waitForIdle();waitFor("controlled page ready and attached"){main{a.web.isAttachedToWindow&&a.web.isShown}&&js(a,"document.title").contains("Pilot")&&js(a,"document.readyState")=="\"complete\""}}
    @Before fun prepare()=runBlocking{container.browser.setFiltering("appassets.androidplatform.net",true)}
    @After fun cleanup()=runBlocking{container.browser.setFiltering("appassets.androidplatform.net",true);container.browser.settings.first().shortcuts.filter{it.id.startsWith("browser-ui-")}.forEach{container.browser.remove(it.id)}}
    @Test fun filterActuallyBlocksSyntheticAdAndExceptionRestoresItWithoutBreakingContent(){withBrowser{_,a->
        page(a)
        waitFor("synthetic request intercepted"){blocked(a)>0&&js(a,"document.getElementById('ad-result').textContent").contains("blocked")}
        evidence(a,"filter-on")
        assertEquals("true",js(a,"document.getElementById('ordinary').complete && document.getElementById('ordinary').naturalWidth>0"))
        compose.onNodeWithContentDescription("Filter this site").performScrollTo().performClick()
        waitFor("filter preference off"){"appassets.androidplatform.net" in a.model.state.value.settings.disabledHosts}
        try{waitFor("synthetic ad restored"){js(a,"(document.getElementById('ad-result')||{}).textContent").contains("loaded")}}finally{evidence(a,"filter-off")}
        assertEquals("No request blocked with this site exception",0,blocked(a))
        compose.onNodeWithContentDescription("Filter this site").performScrollTo().performClick()
        waitFor("synthetic request intercepted again"){blocked(a)>0&&js(a,"(document.getElementById('ad-result')||{}).textContent").contains("blocked")}
        assertEquals("true",js(a,"document.getElementById('ordinary').naturalWidth>0"))
    }}
    @Test fun actualPageNavigationBackForwardAndProviderAuthorizationHandoffAreHonest(){withBrowser{_,a->
        compose.onNodeWithContentDescription("Website URL").performScrollTo().performTextReplacement(BrowserUrl.PILOT)
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        compose.onNodeWithText("Open website").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
        waitFor("typed URL page visible"){main{a.web.isAttachedToWindow&&a.web.isShown}&&js(a,"document.readyState")=="\"complete\""&&js(a,"document.title").contains("Pilot index")}
        evidence(a,"before-real-link")
        // A script .click() is not a trusted gesture. Modern Chromium can skip
        // history entries without user activation; exercise the user's real link.
        tapElement(a,"article")
        waitFor("article page"){js(a,"document.title").contains("Pilot article")}
        waitFor("back history committed"){main{a.web.canGoBack()}}
        compose.waitUntil(5000){compose.onAllNodes(hasText("Back page") and isEnabled()).fetchSemanticsNodes().size==1}
        compose.onNodeWithText("Back page").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
        waitFor("back to index"){js(a,"document.title").contains("Pilot index")}
        waitFor("forward history committed"){main{a.web.canGoForward()}}
        compose.waitUntil(5000){compose.onAllNodes(hasText("Forward page") and isEnabled()).fetchSemanticsNodes().size==1}
        compose.onNodeWithText("Forward page").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
        waitFor("forward to article"){js(a,"document.title").contains("Pilot article")}
        shell("input keyevent 4");waitFor("Android Back navigated to index"){js(a,"document.title").contains("Pilot index")}
        main{a.navigate("https://accounts.google.com/o/oauth2/v2/auth?synthetic-test=true")}
        compose.onNodeWithText("Open outside our filter?").assertIsDisplayed()
        assertFalse(js(a,"location.href").contains("accounts.google.com"))
        compose.onNodeWithText("Stay here").performClick()
        main{a.navigate("javascript:alert(1)")};compose.onNodeWithText("Only HTTPS websites without embedded usernames or passwords are allowed.").performScrollTo().assertIsDisplayed()
        assertFalse(js(a,"location.href").contains("javascript:"))
    }}
    @Test fun inlineMp4ActuallyAdvancesAndPausesOnLeavingWithFilterEnabled(){withBrowser{_,a->
        page(a,"https://appassets.androidplatform.net/assets/pilot/video.html")
        waitFor("video metadata"){js(a,"document.getElementById('video').readyState>=1")=="true"}
        try{waitFor("video view measured"){main{a.web.width>100&&a.web.height>50}}}finally{evidence(a,"video-viewport")}
        tapElement(a,"start-video")
        waitFor("real inline video did not advance"){js(a,"document.getElementById('video').currentTime>0.3 && !document.getElementById('video').paused")=="true"}
        assertTrue(js(a,"document.getElementById('video').videoWidth").toInt()>0)
        val p=js(a,"document.getElementById('video').currentTime").toDouble()
        waitFor("video stalled under filtering"){js(a,"document.getElementById('video').currentTime").toDouble()>p+0.2}
        instrument.uiAutomation.executeShellCommand("input keyevent 3").close()
        waitFor("website media did not pause after Home"){js(a,"document.getElementById('video').paused")=="true"}
    }}
    @Test fun shortcutCrudRetentionAndTwoHundredPercentControlsBothOrientations(){
        val old=context.resources.configuration.fontScale
        shell("settings put system font_scale 2.0")
        try{withBrowser{s,a->
            waitFor("large font applied"){main{a.resources.configuration.fontScale>=1.9f}}
            runBlocking{container.browser.save(WebsiteShortcut("browser-ui-kept","Pilot saved",BrowserUrl.PILOT))}
            compose.onNodeWithText("Edit Pilot saved").performScrollTo().performClick()
            compose.onNodeWithContentDescription("Website name").performTextReplacement("Pilot renamed")
            compose.onNodeWithText("Save website").assertIsDisplayed().assertIsEnabled().performClick()
            waitFor("renamed persisted"){a.model.state.value.settings.shortcuts.any{it.title=="Pilot renamed"}}
            compose.onNodeWithText("Open Pilot renamed").performScrollTo().performClick()
            waitFor("page after shortcut"){js(a,"document.title").contains("Pilot")}
            for(axis in listOf(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)){
                main{a.requestedOrientation=axis}
                waitFor("orientation applied"){main{a.resources.configuration.orientation==if(axis==ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)2 else 1}}
                compose.onNodeWithContentDescription("Filter this site").performScrollTo().assertIsDisplayed().assertIsEnabled()
                compose.onNodeWithText("Website shortcuts").performScrollTo().assertIsDisplayed()
            }
            s.recreate();lateinit var recreated:BrowserActivity;s.onActivity{recreated=it};waitFor("recreated settings ready"){recreated.model.state.value.ready}
            assertTrue(recreated.model.state.value.settings.shortcuts.any{it.title=="Pilot renamed"})
        }}finally{shell("settings put system font_scale $old")}
    }
    @Test fun publicHttpsUrlLoadsOnModernEngineOrShowsLegacyExternalGate(){withBrowser{_,a->
        main{a.navigate("https://example.com/")}
        if(android.os.Build.VERSION.SDK_INT<29){compose.onNodeWithText("Open outside our filter?").assertIsDisplayed();assertNull(main{a.web.url})}
        else{waitFor("public HTTPS example page visible"){main{a.web.isAttachedToWindow&&a.web.isShown&&a.web.width>100&&a.web.height>50}&&js(a,"document.title").contains("Example Domain")};assertTrue(js(a,"location.href").contains("https://example.com/"))}
        val info=WebView.getCurrentWebViewPackage()
        java.io.File(context.filesDir,"browser-engine.txt").writeText("API=${android.os.Build.VERSION.SDK_INT}; provider=${info?.packageName}; version=${info?.versionName}; remoteLoaded=${android.os.Build.VERSION.SDK_INT>=29}\n")
    }}
    @Test fun clearingWebsiteCookiesCacheAndStorageKeepsShortcutsExceptionsAndMedia(){
        val m=com.youplayertube.app.domain.MediaRecord("browser-ui-clear-media",com.youplayertube.app.domain.LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4?browser=clear"),"Browser clear retention",com.youplayertube.app.domain.MediaKind.VIDEO,1)
        runBlocking{container.library.save(m);container.browser.save(WebsiteShortcut("browser-ui-clear","Kept shortcut",BrowserUrl.PILOT));container.browser.setFiltering("example.org",false)}
        try{withBrowser{_,a->
            page(a);js(a,"localStorage.setItem('pilot-clear','synthetic');true")
            main{android.webkit.CookieManager.getInstance().setCookie("https://appassets.androidplatform.net/","pilot_session=synthetic; Secure")}
            waitFor("synthetic cookie set"){main{android.webkit.CookieManager.getInstance().getCookie("https://appassets.androidplatform.net/")?.contains("pilot_session=synthetic")==true}}
            compose.onNodeWithText("Website shortcuts").performScrollTo().performClick()
            compose.onNodeWithText("Clear website cookies/cache").performScrollTo().performClick()
            compose.onNodeWithText("Confirm clear website cookies/cache").assertIsDisplayed().assertIsEnabled().performClick()
            waitFor("cookie removed"){main{android.webkit.CookieManager.getInstance().getCookie("https://appassets.androidplatform.net/")==null}}
            assertNotNull(runBlocking{container.library.find(m.id)})
            assertTrue(runBlocking{container.browser.settings.first()}.shortcuts.any{it.id=="browser-ui-clear"})
            assertTrue("example.org" in runBlocking{container.browser.settings.first()}.disabledHosts)
            page(a);waitFor("WebStorage item removed"){js(a,"localStorage.getItem('pilot-clear')")=="null"}
        }}finally{runBlocking{container.library.removeMetadata(m.id);container.browser.setFiltering("example.org",true)}}
    }
    @Test fun browserEntryKeepsNativePlayerQueuePositionAndLibraryMetadata(){
        val engine=container.playback;val m=com.youplayertube.app.domain.MediaRecord("browser-ui-native",com.youplayertube.app.domain.LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav?browser=a"),"Browser retention audio",com.youplayertube.app.domain.MediaKind.AUDIO,1)
        val oldBackground=runBlocking{container.preferences.preferences.first().backgroundPlayback}
        runBlocking{container.library.save(m);container.preferences.setBackgroundPlayback(true)}
        waitFor("background preference applied"){main{engine.backgroundEnabled}}
        try{ActivityScenario.launch(MainActivity::class.java).use{mainScenario->
            var task=0;mainScenario.onActivity{task=it.taskId;engine.startLibraryQueue(listOf(m.id))}
            waitFor("native audio started"){main{engine.player.isPlaying}}
            main{engine.seekTo(5000)};val original=main{engine.player}
            compose.waitForIdle()
            compose.onNode(hasText("Home") and hasClickAction()).performClick()
            compose.onNodeWithText("Browser & websites").performScrollTo().assertIsDisplayed().assertIsEnabled().performClick()
            var browser:BrowserActivity?=null
            waitFor("actual browser Activity resumed"){main{browser=androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED).filterIsInstance<BrowserActivity>().firstOrNull();browser!=null}}
            val a=requireNotNull(browser);waitFor("browser settings ready"){a.model.state.value.ready}
            assertEquals(task,main{a.taskId});assertSame(original,main{engine.player});assertEquals(m.id,main{engine.currentId});assertFalse(main{original.playWhenReady});assertTrue(main{original.currentPosition}>=4500)
            page(a);assertEquals(listOf(m.id),main{engine.queue.value.items.map{it.id}});assertNotNull(runBlocking{container.library.find(m.id)})
            main{a.finish()};waitFor("return to same native owner"){main{engine.foreground}}
            mainScenario.onActivity{assertEquals(task,it.taskId)};assertSame(original,main{engine.player});assertEquals(m.id,main{engine.currentId})
            // Deterministic pending-play intent: no audible frame is required to
            // prove that Browser entry must pause an idle/preparing native owner.
            mainScenario.onActivity{
                original.stop();original.playWhenReady=true
                assertFalse(original.isPlaying);assertTrue(original.playWhenReady);assertTrue(engine.backgroundEnabled)
                it.startActivity(Intent(it,BrowserActivity::class.java))
            }
            browser=null
            waitFor("browser resumed for pending native intent"){main{browser=androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(androidx.test.runner.lifecycle.Stage.RESUMED).filterIsInstance<BrowserActivity>().firstOrNull();browser!=null}}
            assertFalse("Browser must pause pending native play intent with background enabled",main{original.playWhenReady})
            assertSame(original,main{engine.player});assertEquals(listOf(m.id),main{engine.queue.value.items.map{it.id}});assertNotNull(runBlocking{container.library.find(m.id)})
            main{requireNotNull(browser).finish()};waitFor("return after pending intent"){main{engine.foreground}}
        }}finally{main{engine.close()};runBlocking{container.library.removeMetadata(m.id);container.preferences.setBackgroundPlayback(oldBackground)}}
    }
}
