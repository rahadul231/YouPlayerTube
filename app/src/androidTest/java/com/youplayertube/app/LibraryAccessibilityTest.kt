package com.youplayertube.app

import android.os.ParcelFileDescriptor
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.semantics.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.YouPlayerTubeDatabase
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.*
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*

/** Semantics/layout assertions are not a substitute for real TalkBack spoken-output checks. */
class LibraryAccessibilityTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrumentation get()=InstrumentationRegistry.getInstrumentation()
    private fun shell(command:String)=ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(command)).bufferedReader().use{it.readText().trim()}
    @Test fun twoHundredPercentLibraryActionsAndRemovalConfirmationRemainUsableInBothOrientations() {
        val oldFont=shell("settings get system font_scale")
        val db=YouPlayerTubeDatabase.open(instrumentation.targetContext)
        val repo=RoomLibraryRepository{db}
        val item=MediaRecord("accessible-fixture",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),"Accessible test audio",MediaKind.AUDIO,1)
        runBlocking { repo.save(item) }
        try {
            shell("settings put system font_scale 2.0")
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.onNode(hasText("Library") and hasClickAction()).performClick()
                for (orientation in listOf(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)) {
                    scenario.onActivity { it.requestedOrientation=orientation }
                    compose.waitUntil(10_000) {
                        var ready=false
                        scenario.onActivity { ready=it.resources.configuration.orientation == if(orientation==ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE }
                        ready
                    }
                    scenario.onActivity { assertEquals(2.0f,it.resources.configuration.fontScale,0.01f) }
                    compose.waitForIdle()
                    compose.onNodeWithTag("library-list").performScrollToNode(hasContentDescription("Remove Accessible test audio from Library"))
                    val remove=compose.onNodeWithContentDescription("Remove Accessible test audio from Library")
                    remove.performScrollTo().assertIsDisplayed()
                    val bounds=remove.getUnclippedBoundsInRoot()
                    assertTrue((bounds.right-bounds.left)>=48.dp);assertTrue((bounds.bottom-bounds.top)>=48.dp)
                    remove.performClick()
                    compose.onNodeWithText("Remove entry").assertIsDisplayed()
                    compose.onNodeWithText("Cancel").assertIsDisplayed()
                    val screenshot=instrumentation.uiAutomation.takeScreenshot()!!
                    java.io.File(instrumentation.targetContext.filesDir,"library-a11y-$orientation.png").outputStream().use {
                        assertTrue(screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it))
                    }
                    screenshot.recycle()
                    compose.onNodeWithText("Cancel").performClick()
                    compose.onNodeWithContentDescription("Locate file for Accessible test audio").performScrollTo().assertIsDisplayed()
                    compose.onNodeWithContentDescription("Check file access for Accessible test audio").performScrollTo().assertIsDisplayed()
                }
                compose.onNodeWithContentDescription("Remove Accessible test audio from Library").performScrollTo().performClick()
                compose.onNodeWithText("Remove entry").performClick()
                compose.waitUntil(10_000) { runBlocking { repo.find(item.id)==null } }
                // The provider still opens the original after removing the entry.
                instrumentation.targetContext.contentResolver.openInputStream(android.net.Uri.parse((item.source as LocalUri).uri))!!.use { assertTrue(it.read()>=0) }
            }
        } finally {
            if(oldFont=="null") shell("settings delete system font_scale") else shell("settings put system font_scale $oldFont")
            runBlocking { repo.removeMetadata(item.id) };db.close()
        }
    }
    @Test fun playerHasLabeled48DpControlsWithoutBlankOverlayAccessibilityActions() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(MediaRecord("a11y-player",LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4"),"Accessible video",MediaKind.VIDEO,1)) }
            compose.waitUntil(15_000){compose.onAllNodesWithContentDescription("Enter fullscreen").fetchSemanticsNodes().isNotEmpty()}
            compose.onNodeWithContentDescription("Enter fullscreen").performClick()
            compose.onNodeWithContentDescription("Show playback controls").assertHasClickAction().performClick()
            for(label in listOf("Close player","Exit fullscreen","Enter Picture-in-Picture","Playback position","Seek back 10 seconds","Seek forward 10 seconds")) {
                val node=compose.onNodeWithContentDescription(label)
                node.assertIsDisplayed()
                // Actual hit bounds, not the smaller painted thumb/track bounds.
                val bounds=node.fetchSemanticsNode().touchBoundsInRoot
                val minimum=with(compose.density) { 48.dp.toPx() }
                assertTrue("$label touch width: $bounds",bounds.width+0.5f>=minimum)
                assertTrue("$label touch height: $bounds",bounds.height+0.5f>=minimum)
            }
            compose.waitUntil(15_000) {
                var ready=false
                scenario.onActivity { ready=ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player.isCurrentMediaItemSeekable }
                ready
            }
            // Exercise the added edge hit strip and the actual adjustable accessibility action.
            compose.onNodeWithContentDescription("Playback position").performTouchInput { click(Offset(center.x,1f)) }
            compose.waitUntil(10_000) {
                var sought=false
                scenario.onActivity { val p=ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player;sought=p.currentPosition>=p.duration*0.4 && p.currentPosition<=p.duration*0.65 }
                sought
            }
            compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()
            compose.onNodeWithContentDescription("Playback position").performTouchInput {
                swipe(Offset(width*0.25f,center.y),Offset(width*0.75f,center.y),durationMillis=300)
            }
            compose.waitUntil(10_000) {
                var sought=false
                scenario.onActivity { val p=ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player;sought=p.currentPosition>=p.duration*0.65 }
                sought
            }
            compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()
            compose.onNodeWithContentDescription("Playback position").performSemanticsAction(SemanticsActions.SetProgress) { assertTrue(it(5_000f)) }
            compose.waitUntil(10_000) {
                var sought=false
                scenario.onActivity { sought=ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player.currentPosition in 4_900..6_500 }
                sought
            }
            compose.onNodeWithContentDescription("Playback position").performSemanticsAction(SemanticsActions.RequestFocus) { it() }
            compose.onNodeWithContentDescription("Playback position").performKeyInput { pressKey(Key.DirectionLeft) }
            compose.waitUntil(10_000) {
                var sought=false
                scenario.onActivity { sought=ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player.currentPosition<1_000 }
                sought
            }
            val close=compose.onNodeWithContentDescription("Close player").getUnclippedBoundsInRoot()
            val full=compose.onNodeWithContentDescription("Exit fullscreen").getUnclippedBoundsInRoot()
            val seek=compose.onNodeWithContentDescription("Playback position").getUnclippedBoundsInRoot()
            assertTrue(close.left<full.left);assertTrue(close.top<seek.top)
            // Enter Android keyboard mode using a real platform event, not a semantics-only
            // focus request while the framework is still in touchscreen mode.
            instrumentation.sendKeyDownUpSync(android.view.KeyEvent.KEYCODE_TAB)
            compose.waitForIdle()
            compose.onNodeWithContentDescription("Close player").performSemanticsAction(SemanticsActions.RequestFocus) { assertTrue("Close must accept keyboard focus",it()) }
            compose.onNodeWithContentDescription("Close player").assertIsFocused()
            compose.onNodeWithContentDescription("Close player").performKeyInput { pressKey(Key.Tab) }
            compose.onNodeWithContentDescription("Enter Picture-in-Picture").assertIsFocused()
            compose.onNodeWithContentDescription("Enter Picture-in-Picture").performKeyInput { pressKey(Key.Tab) }
            compose.onNodeWithContentDescription("Exit fullscreen").assertIsFocused()
            val clickable=compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
            clickable.forEach { node ->
                val labeled=node.config.getOrNull(SemanticsProperties.ContentDescription)?.isNotEmpty()==true || node.config.getOrNull(SemanticsProperties.Text)?.isNotEmpty()==true
                assertTrue("Clickable accessibility node must have a label: ${node.config}",labeled)
            }
        }
    }
}
