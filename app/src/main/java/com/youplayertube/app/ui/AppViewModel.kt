package com.youplayertube.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.navigation.MainTab
import com.youplayertube.app.ui.navigation.NavigationState
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class AppUiState(
    val navigation: NavigationState,
    val library: LoadState<LibraryData> = LoadState.Loading,
    val sort: LibrarySort = LibrarySort.DATE,
    val librarySearch: String = "",
    val libraryPage: Int = 0,
    val backgroundPlayback: Boolean = false,
    val historyRecording: Boolean = true,
    val historyPreferencesReady: Boolean = false,
    val importing: Boolean = false,
    val importProgress: ImportProgress? = null,
    val importResults: List<DocumentImportOutcome> = emptyList(),
    val availability: Map<String, Pair<MediaSource, FileAvailability>> = emptyMap(),
    val checkingEpoch: Int = 0,
    val pendingRelinkId: String? = null,
    val queueSelection: List<String> = emptyList(),
    val importMessage: String? = null,
    val playing: MediaRecord? = null,
    val fullscreen: Boolean = false,
    val autoplay: Boolean = false,
    val playbackPosition: Long = 0,
    val preferenceWriteError: String? = null,
)
private data class LibraryWindow(val search: String, val page: Int, val debounce: Boolean = false)

class AppViewModel(private val savedState: SavedStateHandle, private val repository: LibraryRepository,
    private val preferences: PreferencesRepository, private val importer: LocalMediaImporter? = null, private val manager: LocalLibraryManager? = null) : ViewModel() {
    private val window = MutableStateFlow(LibraryWindow(
        (savedState.get<Any>("librarySearch") as? String).orEmpty().take(200),
        ((savedState.get<Any>("libraryPage") as? Int) ?: 0).coerceIn(0, Int.MAX_VALUE / LibraryQuery.PAGE_SIZE)))
    private val mutableState = MutableStateFlow(AppUiState(NavigationState.restore(savedState["selectedTab"]),
        librarySearch = window.value.search, libraryPage = window.value.page))
    val state = mutableState.asStateFlow()
    private var observation: Job? = null
    init {
        mutableState.update { it.copy(pendingRelinkId = savedState["pendingRelinkId"], queueSelection = savedState.get<ArrayList<String>>("queueSelection")?.toList() ?: emptyList()) }
        retry()
        val restoredId: String? = savedState["playingId"]
        if (restoredId != null) viewModelScope.launch {
            try {
                repository.find(restoredId)?.takeIf { localPlaybackSource(it) != null }?.let { item ->
                    if (savedState.get<String>("playingId") == restoredId) mutableState.update {
                        it.copy(playing = item, playbackPosition = savedState.get<Long>("playingPosition") ?: 0, fullscreen = savedState.get<Boolean>("fullscreen") ?: false)
                    }
                }
            } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutableState.update { it.copy(importMessage = "Player could not be restored. Your files have not been changed.") }
            }
        }
    }
    fun toggleQueueSelection(item: MediaRecord) {
        if (localPlaybackSource(item) == null || item.kind == MediaKind.UNKNOWN) return
        val selected = mutableState.value.queueSelection
        val changed = if (item.id in selected) selected - item.id else {
            if (selected.size >= LocalPlaybackQueue.MAX_ITEMS) {
                mutableState.update { it.copy(importMessage = "Select at most ${LocalPlaybackQueue.MAX_ITEMS} items.") }; return
            }
            selected + item.id
        }
        savedState["queueSelection"] = ArrayList(changed)
        mutableState.update { it.copy(queueSelection = changed) }
    }
    fun clearQueueSelection() {
        savedState["queueSelection"] = arrayListOf<String>()
        mutableState.update { it.copy(queueSelection = emptyList()) }
    }
    fun acceptQueueLaunch(token: String, item: MediaRecord, position: Long): Boolean {
        if (savedState.get<String>("handledQueueLaunch") == token) return false
        savedState["handledQueueLaunch"] = token
        clearQueueSelection(); attachPlayback(item,position)
        return true
    }
    fun importDocument(uri: String?) {
        if (uri != null) importDocuments(listOf(uri))
    }
    fun importDocuments(uris: List<String>) {
        if (uris.isEmpty() || mutableState.value.importing) return
        val service = importer ?: return
        mutableState.update { it.copy(importing = true, importMessage = null, importResults = emptyList(),
            importProgress = ImportProgress(0,uris.distinct().size)) }
        viewModelScope.launch {
            try {
                val batch = service.importMany(uris) { progress -> mutableState.update { it.copy(importProgress = progress) } }
                val single = batch.outcomes.singleOrNull()?.result
                val message = if (single != null) when (single) {
                    is ImportResult.Imported -> if (single.alreadyInLibrary) "Already in Library: ${single.record.title}. Metadata refreshed." else "Imported: ${single.record.title}"
                    is ImportResult.Failed -> single.message
                } else "${batch.imported} imported · ${batch.existing} already in Library · ${batch.failed} failed"
                mutableState.update { it.copy(importResults = batch.outcomes, importMessage = message +
                    if (batch.repeatedSelections > 0) " · ${batch.repeatedSelections} repeated selections skipped" else "") }
            } finally { mutableState.update { it.copy(importing = false, importProgress = null) } }
        }
    }
    fun beginRelink(item: MediaRecord) {
        if (mutableState.value.importing) return
        savedState["pendingRelinkId"] = item.id
        mutableState.update { it.copy(pendingRelinkId = item.id) }
    }
    fun selectedDocument(uri: String?) {
        val id = mutableState.value.pendingRelinkId
        savedState["pendingRelinkId"] = null
        mutableState.update { it.copy(pendingRelinkId = null) }
        if (id == null) importDocument(uri)
        else if (uri != null) change(id) { requireNotNull(manager).relink(id, uri) }
    }
    fun remove(item: MediaRecord) { change(item.id, removeSelection = true) { requireNotNull(manager).remove(item.id) } }
    private fun change(id: String, removeSelection: Boolean = false, action: suspend () -> LibraryChange) {
        if (mutableState.value.importing || manager == null) return
        mutableState.update { it.copy(importing = true, importMessage = null) }
        viewModelScope.launch {
            try {
                val result = action()
                if (result.changed && mutableState.value.playing?.id == id) closePlayer()
                if (result.changed && removeSelection) {
                    val remaining = mutableState.value.queueSelection - id
                    savedState["queueSelection"] = ArrayList(remaining)
                    mutableState.update { it.copy(queueSelection = remaining) }
                }
                mutableState.update { it.copy(importMessage = result.message,
                    availability = it.availability - id, checkingEpoch = it.checkingEpoch + 1) }
            } finally { mutableState.update { it.copy(importing = false) } }
        }
    }
    fun refreshAccess() { mutableState.update { it.copy(checkingEpoch = it.checkingEpoch + 1, availability = emptyMap()) } }
    fun checkAccess(item: MediaRecord) {
        val service = manager ?: return
        val epoch = mutableState.value.checkingEpoch
        viewModelScope.launch {
            val result = service.availability(item)
            val current = runCatching { repository.find(item.id) }.getOrNull()
            if (current?.source == item.source && mutableState.value.checkingEpoch == epoch) mutableState.update {
                it.copy(availability = it.availability + (item.id to (item.source to result)))
            }
        }
    }
    fun play(item: MediaRecord) {
        if (manager == null) { openPlayer(item); return }
        viewModelScope.launch {
            val current = try { repository.find(item.id) ?: item } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutableState.update { it.copy(importMessage = "Library could not be read. Your files are unchanged. Retry.") }
                return@launch
            }
            val access = manager.availability(current)
            mutableState.update { it.copy(availability = it.availability + (current.id to (current.source to access))) }
            if (access == FileAvailability.AVAILABLE) openPlayer(current)
            else mutableState.update { it.copy(importMessage = access.message) }
        }
    }
    private fun openPlayer(item: MediaRecord) {
        if (localPlaybackSource(item) == null) return
        savedState["fullscreen"] = false
        savedState["playingId"] = item.id
        savedState["playingPosition"] = 0L
        mutableState.update { it.copy(playing = item, playbackPosition = 0, autoplay = true, fullscreen = false) }
    }
    fun attachPlayback(item: MediaRecord, position: Long) {
        savedState["playingId"] = item.id
        savedState["playingPosition"] = position
        mutableState.update { it.copy(playing = item, playbackPosition = position, autoplay = false) }
    }
    fun setBackgroundPlayback(enabled: Boolean) {
        viewModelScope.launch {
            try { preferences.setBackgroundPlayback(enabled); mutableState.update { it.copy(preferenceWriteError = null) } }
            catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutableState.update { it.copy(preferenceWriteError = "Background setting could not be saved. Please retry.") }
            }
        }
    }
    fun consumeAutoplay() { mutableState.update { it.copy(autoplay = false) } }
    fun rememberPosition(id: String, position: Long) {
        if (mutableState.value.playing?.id != id) return
        savedState["playingPosition"] = position.coerceAtLeast(0)
        mutableState.update { it.copy(playbackPosition = position.coerceAtLeast(0)) }
    }
    fun toggleFullscreen() {
        if (mutableState.value.playing == null) return
        val enabled = !mutableState.value.fullscreen
        savedState["fullscreen"] = enabled
        mutableState.update { it.copy(fullscreen = enabled) }
    }
    fun closePlayer() {
        savedState["fullscreen"] = false
        savedState["playingId"] = null
        savedState["playingPosition"] = 0L
        mutableState.update { it.copy(playing = null, playbackPosition = 0, autoplay = false, fullscreen = false) }
    }
    fun select(tab: MainTab) { closePlayer(); updateNavigation(mutableState.value.navigation.select(tab)) }
    fun back() { if (mutableState.value.fullscreen) toggleFullscreen() else if (mutableState.value.playing != null) closePlayer() else mutableState.value.navigation.back()?.let(::updateNavigation) }
    private fun updateNavigation(navigation: NavigationState) {
        savedState["selectedTab"] = navigation.save()
        mutableState.update { it.copy(navigation = navigation) }
    }
    private fun changeWindow(search: String = window.value.search, page: Int = window.value.page, debounce: Boolean = false) {
        val next = LibraryWindow(search.take(200), page.coerceIn(0, Int.MAX_VALUE / LibraryQuery.PAGE_SIZE), debounce)
        savedState["librarySearch"] = next.search
        savedState["libraryPage"] = next.page
        mutableState.update { it.copy(librarySearch = next.search, libraryPage = next.page, library = LoadState.Loading) }
        window.value = next
    }
    fun setLibrarySearch(text: String) {
        if (text.take(200) != window.value.search) changeWindow(text, 0, debounce = true)
    }
    fun nextLibraryPage() {
        val data = (mutableState.value.library as? LoadState.Ready<LibraryData>)?.value ?: return
        if ((window.value.page.toLong() + 1) * LibraryQuery.PAGE_SIZE < data.totalMatches) changeWindow(page = window.value.page + 1)
    }
    fun previousLibraryPage() {
        if (mutableState.value.library is LoadState.Ready && window.value.page > 0) changeWindow(page = window.value.page - 1)
    }
    fun retry() {
        observation?.cancel()
        mutableState.update { it.copy(library = LoadState.Loading) }
        observation = viewModelScope.launch {
            var lastSort: LibrarySort? = null
            var appliedSearch = window.value.search
            try {
                preferences.preferences.distinctUntilChanged().collectLatest { prefs ->
                    if (lastSort != null && lastSort != prefs.librarySort) changeWindow(page = 0)
                    lastSort = prefs.librarySort
                    mutableState.update { it.copy(sort = prefs.librarySort, backgroundPlayback = prefs.backgroundPlayback, historyRecording = prefs.historyRecording, historyPreferencesReady = true) }
                    window.collectLatest { requested ->
                        mutableState.update { it.copy(library = LoadState.Loading) }
                        if (requested.debounce && requested.search != appliedSearch) delay(250)
                        appliedSearch = requested.search
                        val query = LibraryQuery(prefs.librarySort, requested.search.trim(),
                            LibraryQuery.PAGE_SIZE, requested.page * LibraryQuery.PAGE_SIZE)
                        try {
                            repository.observe(query).collect { library ->
                                currentCoroutineContext().ensureActive()
                                // Cancelled/obsolete requests must not replace newer search results.
                                if (requested != window.value || prefs.librarySort != mutableState.value.sort) return@collect
                                if (library is LoadState.Ready) {
                                    val lastPage = ((library.value.totalMatches - 1).coerceAtLeast(0)) / LibraryQuery.PAGE_SIZE
                                    // A removal or relink can shrink the result while the user is on
                                    // its last page. Refresh a valid page without discarding selection.
                                    if (requested.page > lastPage) {
                                        changeWindow(page = lastPage)
                                        return@collect
                                    }
                                }
                                mutableState.update { it.copy(library = library) }
                            }
                        } catch (cause: Exception) {
                            if (cause is CancellationException) throw cause
                            mutableState.update { it.copy(library = LoadState.Failed("Library could not be loaded. Stored data has not been reset. Retry.")) }
                        }
                    }
                }
            } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutableState.update { it.copy(historyPreferencesReady=false,library = LoadState.Failed("Preferences could not be loaded. Stored data has not been reset.")) }
            }
        }
    }
    fun setSort(sort: LibrarySort) {
        viewModelScope.launch {
            try {
                preferences.setLibrarySort(sort)
                mutableState.update { it.copy(preferenceWriteError = null) }
            } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutableState.update { it.copy(preferenceWriteError = "Sort preference could not be saved. Please retry.") }
            }
        }
    }
}
