package com.youplayertube.app.ui

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.youplayertube.app.domain.*
import java.text.DateFormat
import java.util.Date

@Composable
private fun HistoryAction(text:String,enabled:Boolean=true,label:String=text,action:()->Unit) {
    OutlinedButton(onClick=action,enabled=enabled,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)
        .semantics {contentDescription=label},colors=ButtonDefaults.outlinedButtonColors(contentColor=AccessiblePalette.actionText)){Text(text)}
}
@Composable
fun HistoryRecordingSetting(app:AppUiState,state:PlaybackHistoryUiState,model:PlaybackHistoryViewModel) {
    Row(Modifier.fillMaxWidth().heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
        Text("Record playback history",Modifier.weight(1f))
        Switch(checked=app.historyRecording,onCheckedChange=model::setRecording,enabled=app.historyPreferencesReady&&!state.busy,
            modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).semantics {contentDescription="Record local playback history"})
    }
    Text("Saved on this device only. Records actual local play starts/resumes. Enabling applies on the next play or resume. Turning off keeps existing history.")
    state.recordingWarning?.let {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}
}
@Composable
fun PlaybackHistoryBrowser(state:PlaybackHistoryUiState,model:PlaybackHistoryViewModel,app:AppUiState,
    library:AppViewModel,locate:(MediaRecord)->Unit,queue:PlaybackQueueState,onPlay:(List<String>)->Unit) {
    if(!state.open)return
    val list=rememberLazyListState()
    val searchDone=remember{FocusRequester()}
    var shownPage by rememberSaveable {mutableIntStateOf(state.page)}
    var shownSearch by rememberSaveable {mutableStateOf(state.search)}
    LaunchedEffect(state.page,state.search,state.data is LoadState.Ready) {
        // Typing must keep its editor mounted/focused, even when page resets.
        if(shownSearch!=state.search){shownSearch=state.search;shownPage=state.page}
        else if(state.data is LoadState.Ready&&shownPage!=state.page){list.scrollToItem(0);shownPage=state.page}
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME){library.refreshAccess()}
    Dialog(onDismissRequest=model::close,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        MaterialTheme(colorScheme=AccessiblePalette.colors) {
            Surface(Modifier.fillMaxSize().safeDrawingPadding(),color=AccessiblePalette.background) {
                Column(Modifier.fillMaxSize().padding(8.dp)) {
                    Row(Modifier.fillMaxWidth().heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text("Playback history",style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f)
                            .focusRequester(searchDone).focusable().semantics {heading()})
                        IconButton(onClick=model::close,modifier=Modifier.size(48.dp).semantics {contentDescription="Close playback history"}){Text("×")}
                    }
                    LazyColumn(Modifier.fillMaxSize().testTag("history-list"),state=list,contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        item {Text("Recently played Library items · newest first · one latest entry per item. Opening a paused item does not record playback.")}
                        item {HistoryRecordingSetting(app,state,model)}
                        item {OutlinedTextField(value=state.search,onValueChange=model::search,label={Text("Search playback history")},singleLine=true,
                            modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).testTag("history-search-input").semantics {contentDescription="Search playback history filenames and titles"},
                            keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),keyboardActions=KeyboardActions(onSearch={searchDone.requestFocus()}))}
                        item {HistoryAction("Clear playback history",!state.busy,action=model::requestClear)}
                        state.message?.let {item {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}}
                        app.importMessage?.let {item {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}}
                        queue.message?.let {item {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}}
                        when(val data=state.data) {
                            LoadState.Loading->item {Text("Loading playback history…")}
                            is LoadState.Failed->item {Text(data.message);HistoryAction("Retry history",!state.busy,action=model::retry)}
                            is LoadState.Ready->{
                                item {HistoryPageButtons(state,data.value,model,"top")}
                                if(data.value.items.isEmpty())item {Text(if(data.value.totalItems==0) "No playback history yet. Play an imported Library item with recording enabled." else "No matching history. Change or clear search.")}
                                items(data.value.items,key={it.media.id}){played->
                                    val item=played.media
                                    LaunchedEffect(item.id,item.source,app.checkingEpoch){library.checkAccess(item)}
                                    val access=app.availability[item.id]?.takeIf {it.first==item.source}?.second ?: FileAvailability.UNCHECKED
                                    val playable=item.source is LocalUri&&item.kind!=MediaKind.UNKNOWN
                                    Surface(shape=MaterialTheme.shapes.medium,color=AccessiblePalette.surface){
                                        Column(Modifier.fillMaxWidth().padding(12.dp).semantics {isTraversalGroup=true},verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                            Text(item.title,style=MaterialTheme.typography.titleMedium,modifier=Modifier.semantics {heading()})
                                            Text("Last played · ${DateFormat.getDateTimeInstance(DateFormat.SHORT,DateFormat.SHORT).format(Date(played.lastPlayedAt))}")
                                            Text(if(playable) access.message else "External or unsupported reference · local replay unavailable")
                                            HistoryAction("Play from start",playable&&!state.busy&&!queue.loading&&!app.importing&&access!=FileAvailability.MISSING&&access!=FileAvailability.ACCESS_LOST,"Replay ${item.title} from history"){model.play(item.id,onPlay)}
                                            HistoryAction("Remove from history",!state.busy,"Remove ${item.title} from history"){model.remove(item.id)}
                                            if(localPlaybackSource(item)!=null)HistoryAction("Locate file",!state.busy&&!app.importing,"Locate history file ${item.title}"){locate(item)}
                                        }
                                    }
                                }
                                item {HistoryPageButtons(state,data.value,model,"bottom")}
                            }
                        }
                        item {Text("Removing history keeps Library entries and original files. Explicit Library removal also removes its history. Clear does not stop the current queue; a later actual play or resume can record again.")}
                    }
                }
            }
            if(state.confirmClear)AlertDialog(onDismissRequest=model::dismissClear,title={Text("Clear playback history?")},text={Text("Only history is cleared. Library, playlists, Favorites, Watch Later, original files and current playback are kept.",Modifier.heightIn(max=180.dp).verticalScroll(rememberScrollState()))},
                confirmButton={TextButton(onClick=model::clear,colors=ButtonDefaults.textButtonColors(contentColor=AccessiblePalette.actionText),enabled=!state.busy,modifier=Modifier.heightIn(min=48.dp)){Text("Confirm clear history")}},
                dismissButton={TextButton(onClick=model::dismissClear,colors=ButtonDefaults.textButtonColors(contentColor=AccessiblePalette.actionText),modifier=Modifier.heightIn(min=48.dp)){Text("Keep history")}})
        }
    }
}
@Composable
private fun HistoryPageButtons(state:PlaybackHistoryUiState,data:HistoryPage,model:PlaybackHistoryViewModel,position:String) {
    val first=if(data.totalMatches==0)0 else state.page*LibraryQuery.PAGE_SIZE+1
    val last=(state.page.toLong()*LibraryQuery.PAGE_SIZE+data.items.size).coerceAtMost(data.totalMatches.toLong())
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Showing $first–$last of ${data.totalMatches} matches · ${data.totalItems} history items · Page ${state.page+1}",Modifier.testTag("history-page-info-$position").semantics {liveRegion=LiveRegionMode.Polite})
        HistoryAction("Previous history page",state.page>0&&!state.busy,"Previous history page $position",model::previousPage)
        HistoryAction("Next history page",(state.page.toLong()+1)*LibraryQuery.PAGE_SIZE<data.totalMatches&&!state.busy,"Next history page $position",model::nextPage)
    }
}
