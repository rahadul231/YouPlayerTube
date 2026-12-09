package com.youplayertube.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.lifecycle.ViewModelProvider
import com.youplayertube.app.ui.*
import com.youplayertube.app.domain.*
import org.junit.Test
import org.junit.Rule
import org.junit.Assert.*

class FullscreenOverlayTest {
 @get:Rule val compose=createEmptyComposeRule()
 @Test fun tapsToggleOverlayWithoutResizingOrRestartingAndControlsConsumeTouches() {
  ActivityScenario.launch(MainActivity::class.java).use { scenario ->
   scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(MediaRecord("overlay",LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4"),"Overlay fixture",MediaKind.VIDEO,1)) }
   compose.waitUntil(15_000) { compose.onAllNodesWithContentDescription("Enter fullscreen").fetchSemanticsNodes().isNotEmpty() }
   compose.onNodeWithContentDescription("Enter fullscreen").performClick()
   compose.onNodeWithContentDescription("Exit fullscreen").assertDoesNotExist()
   compose.onNodeWithTag("player-controls").assertDoesNotExist()
   val before=compose.onNodeWithTag("video-surface").getUnclippedBoundsInRoot()
   compose.onNodeWithTag("video-toggle").performClick()
   compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()
   assertEquals(before,compose.onNodeWithTag("video-surface").getUnclippedBoundsInRoot())
   compose.onNodeWithText("Pause",substring=false).performClick()
   compose.onNodeWithText("Play",substring=false).assertIsDisplayed()
   compose.onNodeWithContentDescription("Playback position").performTouchInput { click(center) }
   compose.onNodeWithContentDescription("Exit fullscreen").assertIsDisplayed()
   compose.onNodeWithTag("video-toggle").performClick()
   compose.onNodeWithTag("player-controls").assertDoesNotExist()
   assertEquals(before,compose.onNodeWithTag("video-surface").getUnclippedBoundsInRoot())
   scenario.onActivity { assertFalse(ViewModelProvider(it)[LocalPlaybackViewModel::class.java].player.playWhenReady); it.onBackPressedDispatcher.onBackPressed() }
   compose.onNodeWithContentDescription("Enter fullscreen").assertIsDisplayed()
  }
 }
}
