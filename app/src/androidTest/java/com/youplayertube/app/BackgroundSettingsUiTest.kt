package com.youplayertube.app
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
class BackgroundSettingsUiTest {
 @get:Rule val compose=createEmptyComposeRule()
 @Test fun settingsSwitchPersistsAndDoesNotReplaceExistingSort() {
  val app=InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as YouPlayerTubeApplication
  val prefs=app.container.preferences
  val oldSort=runBlocking { prefs.preferences.first().librarySort }
  runBlocking { prefs.setBackgroundPlayback(false) }
  try {
   ActivityScenario.launch(MainActivity::class.java).use { scenario ->
    compose.onNode(hasText("Settings") and hasClickAction()).performClick()
    compose.onNodeWithContentDescription("Enable background playback").assertIsOff().performClick()
    compose.waitUntil(15_000) { var enabled=false; scenario.onActivity { enabled=app.container.playback.backgroundEnabled }; enabled }
    compose.onNodeWithContentDescription("Enable background playback").assertIsOn()
    scenario.recreate()
    compose.onNodeWithContentDescription("Enable background playback").assertIsOn()
    assertEquals(oldSort,runBlocking { prefs.preferences.first().librarySort })
    compose.onNodeWithContentDescription("Enable background playback").performClick()
    compose.waitUntil(15_000) { var off=false; scenario.onActivity { off=!app.container.playback.backgroundEnabled }; off }
    compose.onNodeWithContentDescription("Enable background playback").assertIsOff()
   }
  } finally { runBlocking { prefs.setBackgroundPlayback(false) } }
 }
}
