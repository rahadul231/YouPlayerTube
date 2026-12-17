package com.youplayertube.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class PlaylistUiState(
    val catalog: LoadState<List<PlaylistSummary>> = LoadState.Loading,
    val detail: LoadState<SavedPlaylist?> = LoadState.Loading,
    val selectedId: String? = null, val pendingIds: List<String> = emptyList(),
    val busy: Boolean = false, val message: String? = null,
)
class PlaylistViewModel(private val saved: SavedStateHandle, private val repository: SavedPlaylistRepository) : ViewModel() {
    private val mutable = MutableStateFlow(PlaylistUiState(selectedId=saved["playlistId"],
        pendingIds=saved.get<ArrayList<String>>("playlistAddIds")?.toList().orEmpty()))
    val state = mutable.asStateFlow()
    private var targetVersion = 0
    private var catalogJob: Job? = null
    private var detailJob: Job? = null
    init { retry() }
    fun retry() {
        catalogJob?.cancel()
        catalogJob=viewModelScope.launch {
            repository.observePlaylists().catch { cause ->
                if (cause is CancellationException) throw cause
                emit(LoadState.Failed("Playlists could not be read. Your data has not been reset."))
            }.collect { result -> mutable.update { it.copy(catalog=result) } }
        }
        observeDetail()
    }
    fun select(id: String?) {
        saved["playlistId"]=id
        mutable.update { it.copy(selectedId=id,detail=LoadState.Loading,message=null) }
        observeDetail()
    }
    private fun observeDetail() {
        detailJob?.cancel()
        val id=mutable.value.selectedId ?: return
        detailJob=viewModelScope.launch {
            repository.observePlaylist(id).catch { cause ->
                if (cause is CancellationException) throw cause
                emit(LoadState.Failed("Playlist could not be read. Its data has not been reset."))
            }.collect { result -> if(mutable.value.selectedId==id) mutable.update { it.copy(detail=result) } }
        }
    }
    fun chooseTarget(ids: List<String>) {
        targetVersion++
        val selected=ids.distinct()
        saved["playlistAddIds"]=ArrayList(selected)
        mutable.update { it.copy(pendingIds=selected,message=null) }
    }
    fun cancelTarget() { targetVersion++;saved["playlistAddIds"]=arrayListOf<String>();mutable.update { it.copy(pendingIds=emptyList()) } }
    fun create(raw: String) = mutate("Playlist created.") {
        repository.savePlaylist(Playlist(java.util.UUID.randomUUID().toString(),SavedPlaylistRules.name(raw),System.currentTimeMillis()))
    }
    fun rename(id: String, raw: String) = mutate("Playlist renamed.") { repository.renamePlaylist(id,SavedPlaylistRules.name(raw)) }
    fun delete(id: String) = mutate("Playlist deleted. Library, files and the current queue are kept.", onSaved={ if(mutable.value.selectedId==id)select(null) }) { repository.removePlaylist(id) }
    fun add(id: String) {
        val ids=mutable.value.pendingIds.toList()
        val version=targetVersion
        // A completed write must not dismiss a newer selection opened while it ran.
        mutate("Selection saved to playlist. Existing members were not duplicated.", onSaved={ if(targetVersion==version)cancelTarget() }) { repository.addLocalPlaylistItems(id,ids) }
    }
    fun move(id: String, mediaId: String, delta: Int) = mutate("Playlist order saved.") { repository.movePlaylistItem(id,mediaId,delta) }
    fun remove(id: String, mediaId: String) = mutate("Removed from playlist. Library and original file are kept.") { repository.removePlaylistItem(id,mediaId) }
    private fun mutate(success: String, onSaved: () -> Unit = {}, block: suspend () -> WriteResult) {
        if(mutable.value.busy)return
        mutable.update { it.copy(busy=true,message=null) }
        viewModelScope.launch {
            try {
                when(val result=block()) {
                    WriteResult.Saved -> { onSaved();mutable.update { it.copy(message=success) } }
                    is WriteResult.Failed -> mutable.update { it.copy(message=result.message) }
                }
            } catch(cause: Exception) {
                if(cause is CancellationException)throw cause
                mutable.update { it.copy(message=if(cause is PlaylistProblem) cause.message else "The playlist change could not be saved. Your Library and files are kept.") }
            } finally { mutable.update { it.copy(busy=false) } }
        }
    }
}
