package com.youplayertube.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class PlaybackHistoryUiState(val open:Boolean=false,val search:String="",val page:Int=0,
    val data:LoadState<HistoryPage> = LoadState.Loading,val busy:Boolean=false,
    val confirmClear:Boolean=false,val message:String?=null,val recordingWarning:String?=null)
private data class HistoryWindow(val open:Boolean,val search:String,val page:Int,val revision:Long=0,val debounce:Boolean=false)
class PlaybackHistoryViewModel(private val saved:SavedStateHandle,private val repository:PlaybackHistoryRepository,
    private val recorder:PlaybackHistoryRecorder):ViewModel() {
    private var revision=0L
    private val initial=HistoryWindow(saved["history.open"] ?: false,(saved.get<Any>("history.search") as? String).orEmpty().take(200),
        ((saved.get<Any>("history.page") as? Int) ?: 0).coerceIn(0,Int.MAX_VALUE/LibraryQuery.PAGE_SIZE))
    private val window=MutableStateFlow(initial)
    private val mutable=MutableStateFlow(PlaybackHistoryUiState(initial.open,initial.search,initial.page))
    val state=mutable.asStateFlow()
    private var observation:Job?=null
    init {
        retry()
        viewModelScope.launch {recorder.warning.collect {warning->mutable.update {it.copy(recordingWarning=warning)}}}
    }
    private fun change(open:Boolean=window.value.open,search:String=window.value.search,page:Int=window.value.page,debounce:Boolean=false) {
        val next=HistoryWindow(open,search.take(200),page.coerceIn(0,Int.MAX_VALUE/LibraryQuery.PAGE_SIZE),++revision,debounce)
        saved["history.open"]=open;saved["history.search"]=next.search;saved["history.page"]=next.page
        mutable.update {it.copy(open=open,search=next.search,page=next.page,data=LoadState.Loading,confirmClear=false)}
        window.value=next
    }
    fun open(){change(open=true);if(observation?.isActive!=true)retry()}
    fun close(){change(open=false)}
    fun search(text:String){if(text.take(200)!=window.value.search)change(search=text,page=0,debounce=true)}
    fun nextPage(){val data=(mutable.value.data as? LoadState.Ready)?.value ?: return
        if((window.value.page.toLong()+1)*LibraryQuery.PAGE_SIZE<data.totalMatches)change(page=window.value.page+1)}
    fun previousPage(){if(mutable.value.data is LoadState.Ready&&window.value.page>0)change(page=window.value.page-1)}
    fun requestClear(){mutable.update {it.copy(confirmClear=true)}}
    fun dismissClear(){mutable.update {it.copy(confirmClear=false)}}
    private fun write(action:suspend ()->WriteResult,message:String) {
        if(mutable.value.busy)return
        mutable.update {it.copy(busy=true,message=null,confirmClear=false)}
        viewModelScope.launch {
            try {when(val result=action()) {
                WriteResult.Saved->mutable.update {it.copy(message=message)}
                is WriteResult.Failed->mutable.update {it.copy(message=result.message)}
            }}catch(cause:Exception){if(cause is CancellationException)throw cause
                mutable.update {it.copy(message="History change could not be completed. Library and original files are kept. Retry.")}
            }finally{mutable.update {it.copy(busy=false)}}
        }
    }
    fun remove(id:String)=write({recorder.remove(id)},"Removed from history. Library, original file and current queue are kept.")
    fun clear()=write({recorder.clear()},"History cleared. Library, playlists, collections, original files and current queue are kept.")
    fun setRecording(enabled:Boolean)=write({recorder.setRecording(enabled)},if(enabled) "History recording enabled for the next actual play or resume." else "History recording disabled. Existing history is kept.")
    fun play(id:String,onPlay:(List<String>)->Unit) {
        if(mutable.value.busy)return
        mutable.update {it.copy(busy=true,message=null)}
        viewModelScope.launch {
            try {
                val item=repository.historyItem(id)?.media
                if(item!=null&&item.source is LocalUri&&item.kind!=MediaKind.UNKNOWN)onPlay(listOf(id))
                else mutable.update {it.copy(message="This history entry was removed or cannot play locally. Library and files are kept.")}
            }catch(cause:Exception){if(cause is CancellationException)throw cause
                mutable.update {it.copy(message="History could not be read. Your existing queue and files are kept. Retry.")}
            }finally{mutable.update {it.copy(busy=false)}}
        }
    }
    fun retry() {
        observation?.cancel()
        // Retry is an explicit action, not another keystroke. Do not inherit the
        // last search's debounce or leave recovery at Loading for that delay.
        window.value=window.value.copy(debounce=false,revision=++revision)
        mutable.update {it.copy(data=LoadState.Loading)}
        observation=viewModelScope.launch {
            try {window.collectLatest {request->
                if(!request.open)return@collectLatest
                if(request.debounce)delay(250)
                repository.observeHistory(HistoryQuery(request.search.trim(),request.page*LibraryQuery.PAGE_SIZE)).collect {result->
                    currentCoroutineContext().ensureActive()
                    if(request!=window.value)return@collect
                    if(result is LoadState.Ready) {
                        val last=(result.value.totalMatches-1).coerceAtLeast(0)/LibraryQuery.PAGE_SIZE
                        if(request.page>last){change(page=last);return@collect}
                    }
                    mutable.update {it.copy(data=result)}
                }
            }}catch(cause:Exception){if(cause is CancellationException)throw cause
                mutable.update {it.copy(data=LoadState.Failed("History could not be loaded. Stored data has not been reset. Retry."))}
            }
        }
    }
}
