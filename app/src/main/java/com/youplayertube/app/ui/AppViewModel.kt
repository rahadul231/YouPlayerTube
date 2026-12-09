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
    val backgroundPlayback: Boolean = false,
    val importing: Boolean = false,
    val importMessage: String? = null,
    val playing: MediaRecord? = null,
    val fullscreen: Boolean = false,
    val autoplay: Boolean = false,
    val playbackPosition: Long = 0,
    val preferenceWriteError: String? = null,
)
class AppViewModel(private val savedState: SavedStateHandle, private val repository: LibraryRepository,
    private val preferences: PreferencesRepository, private val importer: LocalMediaImporter? = null) : ViewModel() {
    private val mutableState = MutableStateFlow(AppUiState(NavigationState.restore(savedState["selectedTab"])))
    val state = mutableState.asStateFlow()
    private var observation: Job? = null
    init {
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
    fun importDocument(uri: String?) {
        if (uri == null || mutableState.value.importing) return
        val service = importer ?: return
        mutableState.update { it.copy(importing = true, importMessage = null) }
        viewModelScope.launch {
            try {
                val result = service.import(uri)
                mutableState.update { it.copy(importMessage = when (result) {
                    is ImportResult.Imported -> "Imported: ${result.record.title}"
                    is ImportResult.Failed -> result.message
                }) }
            } finally { mutableState.update { it.copy(importing = false) } }
        }
    }
    fun play(item: MediaRecord) {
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
    fun retry() {
        observation?.cancel()
        mutableState.update { it.copy(library = LoadState.Loading) }
        observation = viewModelScope.launch {
            try {
                preferences.preferences.distinctUntilChanged().collectLatest { prefs ->
                    mutableState.update { it.copy(sort = prefs.librarySort, backgroundPlayback = prefs.backgroundPlayback) }
                    repository.observe(LibraryQuery(sort = prefs.librarySort)).collect { library ->
                        mutableState.update { it.copy(library = library) }
                    }
                }
            } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutableState.update { it.copy(library = LoadState.Failed("Preferences could not be loaded. Stored data has not been reset.")) }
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
