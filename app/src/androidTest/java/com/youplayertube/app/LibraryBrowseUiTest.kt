package com.youplayertube.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference

/** Synthetic Library metadata only; all references open a real test-APK WAV asset.
 * Query aliases avoid copying 125 media files. Nothing is inserted into production builds.
 */
class LibraryBrowseUiTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrument.targetContext
    private val container get() = (context.applicationContext as YouPlayerTubeApplication).container
    private val engine get() = container.playback
    private lateinit var oldPreferences: AppPreferences
    private fun record(n: Int): MediaRecord {
        val label = n.toString().padStart(3, '0')
        return MediaRecord("browse-ui-$label",
            LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav?browse-window=$n"),
            "Browse $label.wav", MediaKind.AUDIO, n.toLong() + 10)
    }
    private fun <T> main(block: () -> T): T {
        val value = AtomicReference<T>(); instrument.runOnMainSync { value.set(block()) }; return value.get()
    }
    private fun waitFor(label: String, check: () -> Boolean) {
        try { compose.waitUntil(20_000, check) } catch (cause: Throwable) { throw AssertionError(label, cause) }
    }
    private fun shell(s: String) = ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(s))
        .bufferedReader().use { it.readText().trim() }
    private fun scrollToTag(tag: String) {
        compose.onNodeWithTag("library-list").performScrollToNode(hasTestTag(tag))
        compose.onNodeWithTag(tag).performScrollTo().assertIsDisplayed()
    }
    private fun search(text: String) {
        scrollToTag("library-search-input")
        compose.onNodeWithTag("library-search-input").performTextReplacement(text)
        compose.onNodeWithTag("library-search-input").performImeAction()
    }
    private fun ready(model: AppViewModel, page: Int, matches: Int) {
        waitFor("Library page$page / count$matches not ready") {
            val state = model.state.value
            state.libraryPage == page && (state.library as? LoadState.Ready<LibraryData>)?.value?.totalMatches == matches
        }
    }
    @Before fun seed() {
        shell("input keyevent 224"); shell("wm dismiss-keyguard")
        main { engine.close() }
        runBlocking {
            oldPreferences = container.preferences.preferences.first()
            container.preferences.setLibrarySort(LibrarySort.NAME)
            container.preferences.setBackgroundPlayback(false)
            for (n in 0 until 125) assertEquals(WriteResult.Saved, container.library.save(record(n)))
        }
    }
    @After fun cleanup() {
        main { engine.close() }
        runBlocking {
            for (n in 0 until 125) container.library.removeMetadata(record(n).id)
            if (::oldPreferences.isInitialized) {
                container.preferences.setLibrarySort(oldPreferences.librarySort)
                container.preferences.setBackgroundPlayback(oldPreferences.backgroundPlayback)
            }
        }
    }
    @Test fun findAndReallyPlayBeyondOneHundredWithCrossPageSelectionSearchAndSort() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            lateinit var model: AppViewModel
            scenario.onActivity { model = ViewModelProvider(it)[AppViewModel::class.java] }
            compose.onNode(hasText("Library") and hasClickAction()).performClick()
            search("Browse "); ready(model, 0, 125)
            compose.onNodeWithTag("library-list").performScrollToNode(hasContentDescription("Select Browse 001.wav for queue"))
            compose.onNodeWithContentDescription("Select Browse 001.wav for queue").performScrollTo().performClick()
            repeat(2) { page ->
                scrollToTag("library-next-page-top"); compose.onNodeWithTag("library-next-page-top").performClick()
                ready(model, page + 1, 125)
            }
            assertEquals((100 until 125).map { record(it).id },
                (model.state.value.library as LoadState.Ready<LibraryData>).value.items.map { it.id })
            compose.onNodeWithTag("library-list").performScrollToNode(hasContentDescription("Select Browse 112.wav for queue"))
            compose.onNodeWithContentDescription("Select Browse 112.wav for queue").performScrollTo().performClick()
            assertEquals(listOf(record(1).id, record(112).id), model.state.value.queueSelection)
            compose.onNodeWithTag("library-list").performScrollToNode(hasText("Sort by date"))
            compose.onNodeWithText("Sort by date").performScrollTo().performClick()
            ready(model, 0, 125)
            assertEquals(record(124).id, (model.state.value.library as LoadState.Ready<LibraryData>).value.items.first().id)
            assertEquals(listOf(record(1).id, record(112).id), model.state.value.queueSelection)
            search("Browse 112"); ready(model, 0, 1)
            assertEquals(record(112).id, (model.state.value.library as LoadState.Ready<LibraryData>).value.items.single().id)
            assertEquals(2, model.state.value.queueSelection.size)
            compose.onNodeWithTag("library-list").performScrollToNode(hasText("Play selected queue (2)"))
            compose.onNodeWithText("Play selected queue (2)").performScrollTo().performClick()
            waitFor("first selected actual WAV not playing") {
                main { engine.currentId == record(1).id && engine.player.isPlaying && engine.player.playbackState == Player.STATE_READY }
            }
            val player = main { engine.player }
            compose.onNodeWithContentDescription("Next").performClick()
            waitFor("item112, beyond original100, did not really play") {
                main { engine.currentId == record(112).id && engine.player.isPlaying && engine.player.playbackState == Player.STATE_READY }
            }
            assertSame(player, main { engine.player })
            assertEquals(listOf(record(1).id, record(112).id),
                main { (0 until player.mediaItemCount).map { player.getMediaItemAt(it).mediaId } })
            compose.onNodeWithContentDescription("Pause").performClick()
            compose.onNodeWithContentDescription("Close player").performClick()
            ready(model, 0, 1)
            assertEquals("Browse 112", model.state.value.librarySearch)
            assertEquals(LibrarySort.DATE, model.state.value.sort)
            assertNotNull(runBlocking { container.library.find(record(1).id) })
            assertNotNull(runBlocking { container.library.find(record(112).id) })
        }
    }
    @Test fun largeFontLandscapeEmptySearchRestoreAndRemovalRemainAccessibleAndNonDestructive() {
        val oldFont = shell("settings get system font_scale")
        val oldSize = Regex("""Override size: (\d+x\d+)""").find(shell("wm size"))?.groupValues?.get(1)
        val oldDensity = Regex("""Override density: (\d+)""").find(shell("wm density"))?.groupValues?.get(1)
        try {
            shell("wm size 480x960"); shell("wm density 320"); shell("settings put system font_scale 2.0")
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                lateinit var model: AppViewModel
                scenario.onActivity {
                    it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                    model = ViewModelProvider(it)[AppViewModel::class.java]
                }
                waitFor("actual large-font landscape configuration") {
                    var configured = false
                    scenario.onActivity { configured = it.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE &&
                        it.resources.configuration.fontScale >= 1.99f }
                    configured
                }
                compose.onNode(hasText("Library") and hasClickAction()).performClick()
                search("Browse "); ready(model, 0, 125)
                for (tag in listOf("library-search-input", "clear-library-search", "library-next-page-top")) {
                    scrollToTag(tag)
                    val bounds = compose.onNodeWithTag(tag).fetchSemanticsNode().touchBoundsInRoot
                    val minimum = with(compose.density) { 48.dp.toPx() }
                    assertTrue("$tag width: $bounds", bounds.width + .5f >= minimum)
                    assertTrue("$tag height: $bounds", bounds.height + .5f >= minimum)
                }
                repeat(2) { page ->
                    scrollToTag("library-next-page-top"); compose.onNodeWithTag("library-next-page-top").performClick()
                    ready(model, page + 1, 125)
                }
                scenario.recreate()
                scenario.onActivity { model = ViewModelProvider(it)[AppViewModel::class.java] }
                ready(model, 2, 125); assertEquals("Browse ", model.state.value.librarySearch)
                search("No such Library filename"); ready(model, 0, 0)
                compose.onNodeWithTag("library-list").performScrollToNode(hasText("No matching media. Try another filename or title, or clear search."))
                compose.onNodeWithText("No matching media. Try another filename or title, or clear search.").performScrollTo().assertIsDisplayed()
                scrollToTag("clear-library-search"); compose.onNodeWithTag("clear-library-search").performClick()
                waitFor("clear search lost Library") {
                    model.state.value.librarySearch.isEmpty() &&
                        (model.state.value.library as? LoadState.Ready<LibraryData>)?.value?.totalMatches?.let { it >= 125 } == true
                }
                search("Browse 112"); ready(model, 0, 1)
                compose.onNodeWithTag("library-list").performScrollToNode(hasContentDescription("Select Browse 112.wav for queue"))
                compose.onNodeWithContentDescription("Select Browse 112.wav for queue").performScrollTo().performClick()
                compose.onNodeWithTag("library-list").performScrollToNode(hasContentDescription("Remove Browse 112.wav from Library"))
                compose.onNodeWithContentDescription("Remove Browse 112.wav from Library").performScrollTo().performClick()
                compose.onNodeWithText("Remove entry").performClick()
                ready(model, 0, 0)
                waitFor("removed entry still selected") { model.state.value.queueSelection.isEmpty() }
                assertNull(runBlocking { container.library.find(record(112).id) })
                context.contentResolver.openInputStream(Uri.parse((record(112).source as LocalUri).uri))!!.use { assertTrue(it.read() >= 0) }
                assertNotNull(runBlocking { container.library.find(record(111).id) })
            }
        } finally {
            shell("wm size ${oldSize ?: "reset"}"); shell("wm density ${oldDensity ?: "reset"}")
            if (oldFont == "null") shell("settings delete system font_scale") else shell("settings put system font_scale $oldFont")
        }
    }
}
