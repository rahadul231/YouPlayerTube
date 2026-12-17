package com.youplayertube.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class SavedCollectionUiState(
    val kind: SavedCollectionKind? = null,
    val data: LoadState<SavedCollectionPage> = LoadState.Loading,
    val search: String = "", val page: Int = 0, val sort: LibrarySort = LibrarySort.DATE,
    val selection: List<String> = emptyList(), val busy: Boolean = false, val message: String? = null,
)
private data class CollectionWindow(val kind: SavedCollectionKind?, val search: String = "", val page: Int = 0, val debounce: Boolean = false, val revision: Long = 0)

class SavedCollectionViewModel(private val saved: SavedStateHandle, private val repository: SavedCollectionRepository,
    private val preferences: PreferencesRepository) : ViewModel() {
    private val initialKind = SavedCollectionKind.entries.firstOrNull { it.name == saved.get<Any>("collectionKind") }
    private var windowRevision = 0L
    private val window = MutableStateFlow(restoredWindow(initialKind))
    private val mutable = MutableStateFlow(SavedCollectionUiState(initialKind,
        search=window.value.search,page=window.value.page,selection=restoredSelection(initialKind)))
    val state = mutable.asStateFlow()
    private var observation: Job? = null
    init { retry() }
    private fun restoredWindow(kind: SavedCollectionKind?) = CollectionWindow(kind,
        (saved.get<Any>("collection.$kind.search") as? String).orEmpty().take(200),
        ((saved.get<Any>("collection.$kind.page") as? Int) ?: 0).coerceIn(0,Int.MAX_VALUE/LibraryQuery.PAGE_SIZE))
    private fun restoredSelection(kind: SavedCollectionKind?): List<String> {
        val ids = saved.get<ArrayList<String>>("collection.$kind.selection")?.distinct().orEmpty()
        return ids.takeIf { it.size <= LocalPlaybackQueue.MAX_ITEMS } ?: emptyList()
    }
    private fun saveSelection(kind: SavedCollectionKind, ids: List<String>) {
        saved["collection.$kind.selection"] = ArrayList(ids)
        if (mutable.value.kind == kind) mutable.update { it.copy(selection=ids) }
    }
    fun open(kind: SavedCollectionKind) {
        saved["collectionKind"] = kind.name
        // StateFlow conflates equal values: reopening a ready window (or a rapid
        // close/reopen before collection) must still trigger its new loading read.
        val next = restoredWindow(kind).copy(revision=++windowRevision)
        mutable.update { it.copy(kind=kind,search=next.search,page=next.page,selection=restoredSelection(kind),data=LoadState.Loading,message=null) }
        window.value = next
        // A read failure completes the observation. Reopening another collection
        // must restart it, rather than leaving that screen at Loading forever.
        if (observation?.isActive != true) retry()
    }
    fun close() {
        saved["collectionKind"] = null
        window.value = CollectionWindow(null,revision=++windowRevision)
        mutable.update { it.copy(kind=null) }
    }
    private fun changeWindow(search: String = window.value.search, page: Int = window.value.page, debounce: Boolean = false) {
        val kind = window.value.kind ?: return
        val next = CollectionWindow(kind,search.take(200),page.coerceIn(0,Int.MAX_VALUE/LibraryQuery.PAGE_SIZE),debounce,++windowRevision)
        saved["collection.$kind.search"] = next.search
        saved["collection.$kind.page"] = next.page
        mutable.update { it.copy(search=next.search,page=next.page,data=LoadState.Loading) }
        window.value = next
    }
    fun search(text: String) { if (text.take(200)!=window.value.search) changeWindow(text,0,true) }
    fun nextPage() {
        val data = (mutable.value.data as? LoadState.Ready)?.value ?: return
        if ((window.value.page.toLong()+1)*LibraryQuery.PAGE_SIZE < data.totalMatches) changeWindow(page=window.value.page+1)
    }
    fun previousPage() { if (mutable.value.data is LoadState.Ready && window.value.page>0) changeWindow(page=window.value.page-1) }
    fun toggleSelection(item: MediaRecord) {
        val kind = mutable.value.kind ?: return
        try { saveSelection(kind,SavedCollectionRules.selected(mutable.value.selection,item)) }
        catch (cause: CollectionProblem) { mutable.update { it.copy(message=cause.message) } }
    }
    fun clearSelection() { mutable.value.kind?.let { saveSelection(it,emptyList()) } }
    fun setMembership(kind: SavedCollectionKind, item: MediaRecord, present: Boolean) = mutate {
        when (val result = repository.setLocalMembership(kind,item.id,present,System.currentTimeMillis())) {
            WriteResult.Saved -> {
                if (!present) saveSelection(kind,restoredSelection(kind)-item.id)
                mutable.update { it.copy(message=if(present) "Added to ${kind.label}. Repeated additions stay once."
                    else "Removed from ${kind.label}. Library, original file and current queue are kept.") }
            }
            is WriteResult.Failed -> mutable.update { it.copy(message=result.message) }
        }
    }
    fun playSelection(onPlay: (List<String>) -> Unit) = play(mutable.value.selection,onPlay)
    fun play(ids: List<String>, onPlay: (List<String>) -> Unit) {
        val kind = mutable.value.kind ?: return
        if (ids.isEmpty()) return
        val requested = ids.toList()
        mutate {
            val resolved = repository.resolveMembers(kind,requested).filter(SavedCollectionRules::playable).map { it.id }
            // Revalidate the bounded selection, not the entire collection. Removed
            // membership/Library rows must not launch stale or external sources.
            if (mutable.value.kind == kind) {
                if (resolved.isEmpty()) mutable.update { it.copy(message="These entries were removed or cannot play locally. Choose imported items. Stored files are kept.") }
                else onPlay(resolved)
            }
        }
    }
    private fun mutate(block: suspend () -> Unit) {
        if (mutable.value.busy) return
        mutable.update { it.copy(busy=true,message=null) }
        viewModelScope.launch {
            try { block() }
            catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutable.update { it.copy(message="The collection change or queue request could not be completed. Library and files are kept. Retry.") }
            } finally { mutable.update { it.copy(busy=false) } }
        }
    }
    fun retry() {
        observation?.cancel()
        mutable.update { it.copy(data=LoadState.Loading) }
        observation = viewModelScope.launch {
            var lastSort = LibrarySort.entries.firstOrNull { it.name == saved.get<Any>("collectionsSort") }
            var appliedSearch = window.value.search
            try {
                preferences.preferences.distinctUntilChanged().collectLatest { prefs ->
                    if (lastSort != null && lastSort != prefs.librarySort) {
                        SavedCollectionKind.entries.forEach { saved["collection.$it.page"] = 0 }
                        changeWindow(page=0)
                    }
                    lastSort = prefs.librarySort; saved["collectionsSort"] = prefs.librarySort.name
                    mutable.update { it.copy(sort=prefs.librarySort) }
                    window.collectLatest request@ { requested ->
                        val kind = requested.kind ?: return@request
                        mutable.update { it.copy(data=LoadState.Loading) }
                        if (requested.debounce && requested.search!=appliedSearch) delay(250)
                        appliedSearch = requested.search
                        repository.observeCollection(kind,LibraryQuery(prefs.librarySort,requested.search.trim(),LibraryQuery.PAGE_SIZE,requested.page*LibraryQuery.PAGE_SIZE))
                            .collect { result ->
                                currentCoroutineContext().ensureActive()
                                if (requested!=window.value || prefs.librarySort!=mutable.value.sort) return@collect
                                if (result is LoadState.Ready) {
                                    val lastPage=(result.value.totalMatches-1).coerceAtLeast(0)/LibraryQuery.PAGE_SIZE
                                    if (requested.page>lastPage) { changeWindow(page=lastPage);return@collect }
                                    val selected=mutable.value.selection
                                    if (selected.isNotEmpty()) {
                                        val retained=repository.resolveMembers(kind,selected).filter(SavedCollectionRules::playable).map {it.id}
                                        currentCoroutineContext().ensureActive()
                                        if (requested!=window.value) return@collect
                                        // A newer user selection must survive a suspended stale read.
                                        if (mutable.value.selection==selected && retained!=selected) saveSelection(kind,retained)
                                    }
                                }
                                mutable.update { it.copy(data=result) }
                            }
                    }
                }
            } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                mutable.update { it.copy(data=LoadState.Failed("Collection or preferences could not be loaded. Your stored data has not been reset. Retry.")) }
            }
        }
    }
}
