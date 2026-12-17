package com.youplayertube.app
import androidx.lifecycle.SavedStateHandle
import com.youplayertube.app.ui.AppViewModel
import com.youplayertube.app.ui.navigation.MainTab
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.*

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun cleanup() { Dispatchers.resetMain() }
    @Test fun selectionWritesSavedStateAndNewModelRestoresIt() {
        val handle = SavedStateHandle(); val model = AppViewModel(handle, TestLibrary(), TestPreferences())
        model.select(MainTab.SETTINGS)
        assertEquals("SETTINGS", handle.get<String>("selectedTab"))
        assertEquals(MainTab.SETTINGS, AppViewModel(handle, TestLibrary(), TestPreferences()).state.value.navigation.selected)
    }
    @Test fun backUpdatesBothVisibleAndSavedState() {
        val handle = SavedStateHandle(mapOf("selectedTab" to "DOWNLOADS"))
        val model = AppViewModel(handle, TestLibrary(), TestPreferences()); model.back()
        assertEquals(MainTab.HOME, model.state.value.navigation.selected); assertEquals("HOME", handle.get<String>("selectedTab"))
    }
    @Test fun freshLaunchIgnoresDurableSortForNavigation() {
        val prefs = TestPreferences(); prefs.state.value = AppPreferences(LibrarySort.NAME)
        val model = AppViewModel(SavedStateHandle(), TestLibrary(), prefs)
        assertEquals(MainTab.HOME, model.state.value.navigation.selected); assertEquals(LibrarySort.NAME, model.state.value.sort)
    }
    @Test fun corruptSavedSelectionRecoversWithoutDemoData() {
        val model = AppViewModel(SavedStateHandle(mapOf("selectedTab" to "obsolete")), TestLibrary(), TestPreferences())
        assertEquals(MainTab.HOME, model.state.value.navigation.selected)
        assertEquals(0, (model.state.value.library as LoadState.Ready).value.summary.videos)
    }
    @Test fun sortChangeDrivesRepositoryQuery() {
        val library = TestLibrary(); val model = AppViewModel(SavedStateHandle(), library, TestPreferences())
        model.setSort(LibrarySort.NAME)
        assertEquals(LibrarySort.NAME, library.lastQuery?.sort)
    }
    @Test fun preferenceWriteFailureIsVisibleAndDoesNotChangeSort() {
        val prefs = TestPreferences(); prefs.failWrite = true
        val model = AppViewModel(SavedStateHandle(), TestLibrary(), prefs); model.setSort(LibrarySort.NAME)
        assertEquals(LibrarySort.DATE, model.state.value.sort); assertNotNull(model.state.value.preferenceWriteError)
    }
    @Test fun databaseErrorIsNotAnEmptyLibraryAndRetryRecovers() {
        val library = TestLibrary(); library.data.value = LoadState.Failed("failed")
        val model = AppViewModel(SavedStateHandle(), library, TestPreferences())
        assertTrue(model.state.value.library is LoadState.Failed)
        library.data.value = LoadState.Ready(LibraryData(LibrarySnapshot(videos=1), emptyList()))
        model.retry(); assertEquals(1, (model.state.value.library as LoadState.Ready).value.summary.videos)
    }
    @Test fun preferenceReadFailureDoesNotBecomeDefaults() {
        val prefs = object: PreferencesRepository {
            override suspend fun setBackgroundPlayback(enabled: Boolean) {}
            override suspend fun setHistoryRecording(enabled: Boolean) {}
            override val preferences = flow<AppPreferences> { throw java.io.IOException("read failure") }
            override suspend fun setLibrarySort(sort: LibrarySort) { }
        }
        val model = AppViewModel(SavedStateHandle(), TestLibrary(), prefs)
        assertTrue(model.state.value.library is LoadState.Failed)
    }
    @Test fun playerRestoresPositionPausedAndBackClosesBeforeChangingTab() {
        val item = MediaRecord("local", LocalUri("content://documents/audio/1"), "Song", MediaKind.AUDIO, 0)
        val library = TestLibrary()
        library.data.value = LoadState.Ready(LibraryData(LibrarySnapshot(music=1), listOf(item)))
        val saved = SavedStateHandle(mapOf("selectedTab" to "LIBRARY"))
        val model = AppViewModel(saved, library, TestPreferences())
        model.play(item); model.rememberPosition(item.id, 4321)
        val restored = AppViewModel(saved,library,TestPreferences())
        assertEquals(item,restored.state.value.playing); assertEquals(4321L,restored.state.value.playbackPosition)
        assertFalse(restored.state.value.autoplay)
        restored.back(); assertNull(restored.state.value.playing); assertEquals(MainTab.LIBRARY,restored.state.value.navigation.selected)
        restored.back(); assertEquals(MainTab.HOME,restored.state.value.navigation.selected)
    }
    @Test fun latePositionCallbackCannotCorruptNewPlayerOrReopenClosedPlayer() {
        val model = AppViewModel(SavedStateHandle(), TestLibrary(), TestPreferences())
        val one = MediaRecord("one",LocalUri("content://documents/audio/1"),"One",MediaKind.AUDIO,0)
        val two = one.copy(id="two",source=LocalUri("content://documents/audio/2"))
        model.play(one); model.play(two); model.rememberPosition(one.id,9000)
        assertEquals(0L,model.state.value.playbackPosition)
        model.closePlayer(); model.rememberPosition(two.id,10000)
        assertNull(model.state.value.playing); assertEquals(0L,model.state.value.playbackPosition)
    }
    @Test fun pickerCancellationMakesNoImportOrNavigationChanges() {
        val model = AppViewModel(SavedStateHandle(),TestLibrary(),TestPreferences())
        val before = model.state.value; model.importDocument(null); assertEquals(before,model.state.value)
    }
    @Test fun fullscreenBackExitsBeforeClosingAndTabNavigationReturnsAfterward() {
        val item = MediaRecord("local",LocalUri("content://documents/video/1"),"Video",MediaKind.VIDEO,0)
        val model = AppViewModel(SavedStateHandle(mapOf("selectedTab" to "LIBRARY")),TestLibrary(),TestPreferences())
        model.play(item); model.rememberPosition(item.id, 3210); model.toggleFullscreen()
        assertTrue(model.state.value.fullscreen)
        model.back(); assertFalse(model.state.value.fullscreen)
        assertEquals(item,model.state.value.playing); assertEquals(3210L,model.state.value.playbackPosition)
        model.back(); assertNull(model.state.value.playing); assertEquals(MainTab.LIBRARY,model.state.value.navigation.selected)
        model.back(); assertEquals(MainTab.HOME,model.state.value.navigation.selected)
    }
    @Test fun fullscreenTaskRestoresPausedAndClosingOrNewSelectionClearsIt() {
        val item = MediaRecord("local",LocalUri("content://documents/video/1"),"Video",MediaKind.VIDEO,0)
        val library = TestLibrary(); library.data.value = LoadState.Ready(LibraryData(LibrarySnapshot(videos=1),listOf(item)))
        val saved = SavedStateHandle()
        val model = AppViewModel(saved,library,TestPreferences()); model.play(item); model.toggleFullscreen()
        model.rememberPosition(item.id, 4321)
        val restored = AppViewModel(saved,library,TestPreferences())
        assertTrue(restored.state.value.fullscreen); assertFalse(restored.state.value.autoplay)
        assertEquals(4321L,restored.state.value.playbackPosition)
        restored.closePlayer(); assertFalse(restored.state.value.fullscreen)
        restored.play(item); assertFalse(restored.state.value.fullscreen)
        restored.toggleFullscreen(); restored.select(MainTab.SETTINGS)
        assertFalse(restored.state.value.fullscreen); assertNull(restored.state.value.playing)
    }
    @Test fun fullscreenCannotOpenWithoutMedia() {
        val model = AppViewModel(SavedStateHandle(),TestLibrary(),TestPreferences())
        model.toggleFullscreen(); assertFalse(model.state.value.fullscreen)
    }
    @Test fun queueSelectionRetainsTapOrderAcrossRecreationAndCanBeCleared() {
        val handle=SavedStateHandle();val model=AppViewModel(handle,TestLibrary(),TestPreferences())
        fun item(id:String)=MediaRecord(id,LocalUri("content://files/$id"),id,MediaKind.AUDIO,1)
        model.toggleQueueSelection(item("b"));model.toggleQueueSelection(item("a"))
        val restored=AppViewModel(handle,TestLibrary(),TestPreferences())
        assertEquals(listOf("b","a"),restored.state.value.queueSelection)
        restored.toggleQueueSelection(item("b"));restored.toggleQueueSelection(item("b"))
        assertEquals(listOf("a","b"),restored.state.value.queueSelection)
        restored.clearQueueSelection();assertTrue(restored.state.value.queueSelection.isEmpty())
    }
    @Test fun queueLaunchAcknowledgementDoesNotRepeatOrResetFullscreen() {
        val model=AppViewModel(SavedStateHandle(),TestLibrary(),TestPreferences())
        val a=MediaRecord("a",LocalUri("content://files/a"),"a",MediaKind.AUDIO,1)
        val b=a.copy(id="b",source=LocalUri("content://files/b"))
        model.play(a);model.toggleFullscreen();model.toggleQueueSelection(a)
        assertTrue(model.acceptQueueLaunch("token",b,8000))
        assertEquals(b,model.state.value.playing);assertTrue(model.state.value.fullscreen)
        assertEquals(8000L,model.state.value.playbackPosition);assertTrue(model.state.value.queueSelection.isEmpty())
        assertFalse(model.acceptQueueLaunch("token",a,0));assertEquals(b,model.state.value.playing)
    }

}
