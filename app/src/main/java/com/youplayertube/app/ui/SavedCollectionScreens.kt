package com.youplayertube.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.focusable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@Composable
private fun CollectionAction(label: String, enabled: Boolean = true, description: String = label, action: () -> Unit) {
    OutlinedButton(onClick=action,enabled=enabled,modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)
        .semantics { contentDescription=description },colors=ButtonDefaults.outlinedButtonColors(contentColor=AccessiblePalette.actionText)) { Text(label) }
}

@Composable
fun CollectionMembershipActions(item: MediaRecord, membership: CollectionMembership, busy: Boolean,
    onChange: (SavedCollectionKind, MediaRecord, Boolean) -> Unit) {
    SavedCollectionKind.entries.forEach { kind ->
        val present=membership.contains(kind)
        val action=if(present) "Remove" else "Add"
        val preposition=if(present) "from" else "to"
        OutlinedButton(onClick={onChange(kind,item,!present)},enabled=!busy&&(present||SavedCollectionRules.playable(item)),
            modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).semantics {
                contentDescription="$action ${item.title} $preposition ${kind.label}"
                stateDescription=if(present) "In ${kind.label}" else "Not in ${kind.label}"
            },colors=ButtonDefaults.outlinedButtonColors(contentColor=AccessiblePalette.actionText)) { Text("$action $preposition ${kind.label}") }
    }
}

@Composable
fun SavedCollectionBrowser(state: SavedCollectionUiState, model: SavedCollectionViewModel,
    libraryState: AppUiState, library: AppViewModel, locate: (MediaRecord) -> Unit,
    queue: PlaybackQueueState, onPlay: (List<String>) -> Unit) {
    val kind=state.kind ?: return
    val list=rememberLazyListState()
    var shownPage by rememberSaveable { mutableIntStateOf(state.page) }
    var shownSearch by rememberSaveable { mutableStateOf(state.search) }
    var shownSort by rememberSaveable { mutableStateOf(state.sort) }
    LaunchedEffect(state.page,state.search,state.sort,state.data is LoadState.Ready) {
        if(shownSearch!=state.search) {shownSearch=state.search;shownPage=state.page;shownSort=state.sort}
        else if(state.data is LoadState.Ready && (shownPage!=state.page || shownSort!=state.sort)) {
            list.scrollToItem(0);shownPage=state.page;shownSort=state.sort
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {library.refreshAccess()}
    Dialog(onDismissRequest=model::close,properties=DialogProperties(usePlatformDefaultWidth=false)) {
        // Keep a non-editor focus target in this Dialog. Clearing window focus
        // alone can leave/re-focus its editor after modern large-font recreation.
        val searchDone=remember { FocusRequester() }
        MaterialTheme(colorScheme=AccessiblePalette.colors) {
            Surface(Modifier.fillMaxSize().safeDrawingPadding(),color=AccessiblePalette.background) {
                Column(Modifier.fillMaxSize().padding(8.dp)) {
                    Row(Modifier.fillMaxWidth().heightIn(min=48.dp),verticalAlignment=Alignment.CenterVertically) {
                        Text(kind.label,style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f)
                            .focusRequester(searchDone).focusable().semantics {heading()})
                        IconButton(onClick=model::close,modifier=Modifier.size(48.dp).semantics {contentDescription="Close ${kind.label}"}) {Text("×")}
                    }
                    LazyColumn(Modifier.fillMaxSize().testTag("collection-list"),state=list,contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        item {
                            Text("App-local · saved on this device. Removing membership keeps Library entries, original files and the current queue. Playing Watch Later never removes it automatically.")
                        }
                        item(key="collection-search") {
                            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value=state.search,onValueChange=model::search,label={Text("Search ${kind.label}")},singleLine=true,
                                    modifier=Modifier.fillMaxWidth().heightIn(min=48.dp).testTag("collection-search-input")
                                        .semantics {contentDescription="Search ${kind.label} filenames and titles"},
                                    keyboardOptions=KeyboardOptions(imeAction=ImeAction.Search),keyboardActions=KeyboardActions(onSearch={searchDone.requestFocus()}),
                                    colors=OutlinedTextFieldDefaults.colors(focusedLabelColor=AccessiblePalette.actionText,focusedBorderColor=AccessiblePalette.actionText,cursorColor=AccessiblePalette.actionText))
                                if(state.search.isNotEmpty()) CollectionAction("Clear collection search") {model.search("")}
                            }
                        }
                        item {
                            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                CollectionAction("Play selected collection queue (${state.selection.size})",state.selection.isNotEmpty()&&!state.busy&&!queue.loading&&!libraryState.importing) {model.playSelection(onPlay)}
                                if(state.selection.isNotEmpty())CollectionAction("Clear collection selection",!state.busy,action=model::clearSelection)
                                Text("Select in playback order across pages/searches. At most ${LocalPlaybackQueue.MAX_ITEMS} selected items; all other collection entries stay saved. Starting a queue replaces the playing queue only when you press Play.")
                                LibrarySort.entries.forEach { sort ->
                                    FilterChip(selected=state.sort==sort,onClick={library.setSort(sort)},modifier=Modifier.heightIn(min=48.dp),label={Text("Sort by ${sort.name.lowercase()}")})
                                }
                                libraryState.preferenceWriteError?.let {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}
                            }
                        }
                        state.message?.let {item {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}}
                        libraryState.importMessage?.let {item {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}}
                        queue.message?.let {item {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}}
                        when(val data=state.data) {
                            LoadState.Loading -> item {Text("Loading ${kind.label}…")}
                            is LoadState.Failed -> item {Text(data.message);CollectionAction("Retry collection",!state.busy,action=model::retry)}
                            is LoadState.Ready -> {
                                item(key="collection-page-top") {CollectionPageControls(state,data.value,model,"top")}
                                if(data.value.items.isEmpty())item {
                                    Text(if(data.value.totalItems==0) "No ${kind.label} entries yet. Add imported media from Library."
                                        else "No matching media. Change or clear collection search.",Modifier.semantics {liveRegion=LiveRegionMode.Polite})
                                }
                                items(data.value.items,key={it.id}) {item ->
                                    LaunchedEffect(item.id,item.source,libraryState.checkingEpoch) {library.checkAccess(item)}
                                    val access=libraryState.availability[item.id]?.takeIf {it.first==item.source}?.second ?: FileAvailability.UNCHECKED
                                    val playable=SavedCollectionRules.playable(item)
                                    Surface(shape=MaterialTheme.shapes.medium,color=AccessiblePalette.surface) {
                                        Column(Modifier.fillMaxWidth().padding(12.dp).semantics {isTraversalGroup=true},verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                            Text(item.title,style=MaterialTheme.typography.titleMedium,modifier=Modifier.semantics {heading()})
                                            Text(if(playable) access.message else "External or unsupported reference · local playback unavailable")
                                            Row(verticalAlignment=Alignment.CenterVertically) {
                                                Checkbox(checked=item.id in state.selection,onCheckedChange={model.toggleSelection(item)},enabled=playable&&!state.busy&&!queue.loading,
                                                    modifier=Modifier.sizeIn(minWidth=48.dp,minHeight=48.dp).semantics {contentDescription="Select ${item.title} in ${kind.label} for queue"})
                                                Text(state.selection.indexOf(item.id).takeIf {it>=0}?.let {"Selected · ${it+1}"} ?: "Select for queue")
                                            }
                                            CollectionAction("Play ${item.title}",playable&&!state.busy&&!queue.loading&&!libraryState.importing&&access!=FileAvailability.MISSING&&access!=FileAvailability.ACCESS_LOST) {model.play(listOf(item.id),onPlay)}
                                            CollectionAction("Remove from ${kind.label}",!state.busy,"Remove ${item.title} from ${kind.label}") {model.setMembership(kind,item,false)}
                                            if(localPlaybackSource(item)!=null)CollectionAction("Locate file",!state.busy&&!libraryState.importing,"Locate file for ${kind.label} item ${item.title}") {locate(item)}
                                        }
                                    }
                                }
                                item(key="collection-page-bottom") {CollectionPageControls(state,data.value,model,"bottom")}
                            }
                        }
                        item {Text("Removing a Library entry also removes its collection memberships. Missing files stay listed so you can locate them.")}
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionPageControls(state: SavedCollectionUiState, data: SavedCollectionPage, model: SavedCollectionViewModel, position: String) {
    val first=if(data.totalMatches==0) 0 else state.page*LibraryQuery.PAGE_SIZE+1
    val last=(state.page.toLong()*LibraryQuery.PAGE_SIZE+data.items.size).coerceAtMost(data.totalMatches.toLong())
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        Text("Showing $first–$last of ${data.totalMatches} matches · ${data.totalItems} saved entries · Page ${state.page+1}",
            Modifier.testTag("collection-page-info-$position").semantics {liveRegion=LiveRegionMode.Polite})
        CollectionAction("Previous collection page",state.page>0&&!state.busy,description="Previous collection page $position",action=model::previousPage)
        CollectionAction("Next collection page",(state.page.toLong()+1)*LibraryQuery.PAGE_SIZE<data.totalMatches&&!state.busy,description="Next collection page $position",action=model::nextPage)
    }
}
