package com.youplayertube.app

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.AppViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryBrowseViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val stores = mutableListOf<ViewModelStore>()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun cleanup() { stores.forEach { it.clear() }; Dispatchers.resetMain() }
    private fun createModel(handle: SavedStateHandle, repo: PagingRepository, prefs: TestPreferences = TestPreferences()): AppViewModel {
        val model = AppViewModel(handle, repo, prefs)
        stores += ViewModelStore().apply { put("browse", model) }
        return model
    }
    private fun item(index: Int): MediaRecord {
        val id = index.toString().padStart(3, '0')
        return MediaRecord("id$id", LocalUri("content://documents/audio/$id"), "Item $id.wav", MediaKind.AUDIO, index.toLong())
    }
    private fun data(model: AppViewModel) = (model.state.value.library as LoadState.Ready<LibraryData>).value
    private inner class PagingRepository(count: Int) : LibraryRepository by TestLibrary() {
        val rows = MutableStateFlow((0 until count).map(::item))
        val queries = mutableListOf<LibraryQuery>()
        val cancelled = mutableListOf<String>()
        var fail = false
        override fun observe(query: LibraryQuery): Flow<LoadState<LibraryData>> = flow {
            queries += query
            try {
                if (query.text == "slow") delay(1_000)
                if (fail) throw java.io.IOException("fixture failure")
                rows.collect { rows ->
                    val filtered = rows.filter { it.title.contains(query.text, ignoreCase = true) }
                    val sorted = when (query.sort) {
                        LibrarySort.DATE -> filtered.sortedWith(compareByDescending<MediaRecord> { it.createdAt }.thenBy { it.id })
                        else -> filtered.sortedWith(compareBy<MediaRecord> { it.title.lowercase() }.thenBy { it.id })
                    }
                    emit(LoadState.Ready(LibraryData(LibrarySnapshot(music = rows.size),
                        sorted.drop(query.offset).take(query.limit), filtered.size)))
                }
            } finally { cancelled += query.text }
        }
    }
    @Test fun navigationBeyondFiveHundredKeepsBoundedPagesAndHiddenSelection() = runTest {
        val repo = PagingRepository(651); val prefs = TestPreferences()
        prefs.state.value = AppPreferences(LibrarySort.NAME)
        val handle = SavedStateHandle(); val model = createModel(handle, repo, prefs)
        runCurrent()
        model.toggleQueueSelection(item(0))
        repeat(12) { model.nextLibraryPage(); runCurrent() }
        assertEquals(12, model.state.value.libraryPage)
        assertEquals(600, repo.queries.last().offset)
        assertEquals(50, data(model).items.size)
        model.toggleQueueSelection(item(600))
        model.setLibrarySearch("Item 600"); advanceTimeBy(251); runCurrent()
        assertEquals(listOf("id000", "id600"), model.state.value.queueSelection)
        assertEquals(1, data(model).totalMatches)
        assertEquals("id600", data(model).items.single().id)
        model.setSort(LibrarySort.TYPE); runCurrent()
        val restored = createModel(handle, repo, prefs); runCurrent()
        assertEquals("Item 600", restored.state.value.librarySearch)
        assertEquals(LibrarySort.TYPE, restored.state.value.sort)
        assertEquals(listOf("id000", "id600"), restored.state.value.queueSelection)
        model.setLibrarySearch(""); advanceTimeBy(251); runCurrent()
        assertEquals(651, data(model).totalMatches)
        model.previousLibraryPage(); runCurrent()
        assertEquals(0, model.state.value.libraryPage)
    }
    @Test fun rapidTypingDebouncesAndCancelsTheObsoleteRepositoryRequest() = runTest {
        val repo = PagingRepository(120); val model = createModel(SavedStateHandle(), repo)
        runCurrent()
        model.setLibrarySearch("s"); advanceTimeBy(100)
        model.setLibrarySearch("slow"); advanceTimeBy(251); runCurrent()
        assertTrue(repo.queries.any { it.text == "slow" })
        model.setLibrarySearch("Item 119"); advanceTimeBy(251); runCurrent()
        assertEquals("id119", data(model).items.single().id)
        advanceTimeBy(2_000); runCurrent()
        assertEquals("Item 119", model.state.value.librarySearch)
        assertEquals("id119", data(model).items.single().id)
        assertFalse(repo.queries.any { it.text == "s" })
        assertTrue("old query must be cancelled", "slow" in repo.cancelled)
    }
    @Test fun deletingTheLastResultPageRefreshesAValidWindowWithoutLosingOtherSelection() = runTest {
        val repo = PagingRepository(101); val model = createModel(SavedStateHandle(), repo)
        runCurrent(); model.toggleQueueSelection(item(0))
        repeat(2) { model.nextLibraryPage(); runCurrent() }
        assertEquals(1, data(model).items.size)
        repo.rows.value = repo.rows.value.take(100); runCurrent()
        assertEquals(1, model.state.value.libraryPage)
        assertEquals(50, data(model).items.size)
        assertEquals(100, data(model).totalMatches)
        assertEquals(listOf("id000"), model.state.value.queueSelection)
    }
    @Test fun failedSearchAndRetryPreserveInputSelectionAndExistingPlayer() = runTest {
        val repo = PagingRepository(120); val model = createModel(SavedStateHandle(), repo)
        runCurrent(); model.toggleQueueSelection(item(0)); model.play(item(0)); model.rememberPosition("id000", 3210)
        repo.fail = true
        model.setLibrarySearch("Item 119"); advanceTimeBy(251); runCurrent()
        assertTrue(model.state.value.library is LoadState.Failed)
        assertEquals("Item 119", model.state.value.librarySearch)
        assertEquals(listOf("id000"), model.state.value.queueSelection)
        assertEquals("id000", model.state.value.playing?.id)
        assertEquals(3210L, model.state.value.playbackPosition)
        repo.fail = false; model.retry(); runCurrent()
        assertEquals("id119", data(model).items.single().id)
        assertEquals(3210L, model.state.value.playbackPosition)
    }
    @Test fun savedQueryAndPageRestoreAndEmptyWhitespaceSearchReturnsTheLibrary() = runTest {
        val repo = PagingRepository(180); val prefs = TestPreferences()
        prefs.state.value = AppPreferences(LibrarySort.NAME)
        val handle = SavedStateHandle(mapOf("librarySearch" to "Item", "libraryPage" to 2))
        val model = createModel(handle, repo, prefs); runCurrent()
        assertEquals(100, repo.queries.last().offset)
        assertEquals(2, model.state.value.libraryPage)
        model.setLibrarySearch("   "); advanceTimeBy(251); runCurrent()
        assertEquals("", repo.queries.last().text)
        assertEquals(0, model.state.value.libraryPage)
        assertEquals(180, data(model).totalMatches)
        model.setLibrarySearch("missing"); advanceTimeBy(251); runCurrent()
        assertEquals(0, data(model).totalMatches)
        assertTrue(data(model).items.isEmpty())
    }
    @Test fun invalidSavedPageAndOversizedInputCannotOverflowOrEraseLibrary() = runTest {
        val repo = PagingRepository(123)
        val handle = SavedStateHandle(mapOf("libraryPage" to Int.MAX_VALUE))
        val model = createModel(handle, repo); runCurrent()
        assertEquals(2, model.state.value.libraryPage)
        assertTrue(repo.queries.all { it.offset >= 0 && it.limit == 50 })
        model.setLibrarySearch("x".repeat(300)); advanceTimeBy(251); runCurrent()
        assertEquals(200, model.state.value.librarySearch.length)
        assertEquals(123, repo.rows.value.size)
    }
}
