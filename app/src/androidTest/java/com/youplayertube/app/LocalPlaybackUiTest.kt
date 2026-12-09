package com.youplayertube.app

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.YouPlayerTubeDatabase
import com.youplayertube.app.domain.*
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*

class LocalPlaybackUiTest {
    @get:Rule val compose = createEmptyComposeRule()
    @Test fun realLibraryRowPlaysAndRecreationKeepsPlayingOrPausedThenBackCloses() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        // Seed a clearly isolated test fixture; production has no fixture UI or sample insertion.
        val db = YouPlayerTubeDatabase.open(context)
        val repository = RoomLibraryRepository { db }
        val record = MediaRecord("ui-audio-fixture",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),"UI test tone",MediaKind.AUDIO,1)
        runBlocking { assertEquals(WriteResult.Saved,repository.save(record)) }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                compose.onNode(hasText("Library") and hasClickAction()).performClick()
                compose.waitUntil(15_000) { compose.onAllNodesWithText("Play UI test tone").fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithText("Play UI test tone").performScrollTo().performClick()
                compose.waitUntil(15_000) { compose.onAllNodesWithText("Pause").fetchSemanticsNodes().isNotEmpty() }
                scenario.recreate()
                compose.waitUntil(15_000) { compose.onAllNodesWithText("Pause",substring=false).fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithText("Pause").performClick()
                scenario.recreate()
                compose.waitUntil(15_000) { compose.onAllNodesWithText("Play",substring=false).fetchSemanticsNodes().isNotEmpty() }
                compose.onNodeWithText("UI test tone").assertExists()
                scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
                compose.onNodeWithText("Play UI test tone").assertExists()
            }
        } finally { runBlocking { repository.removeMetadata(record.id) }; db.close() }
    }
}
