package com.youplayertube.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.youplayertube.app.domain.*

@Composable
private fun PlaylistAction(label: String, enabled: Boolean = true, description: String = label, action: () -> Unit) {
    OutlinedButton(onClick=action, enabled=enabled, modifier=Modifier.fillMaxWidth().heightIn(min=48.dp)
        .semantics { contentDescription=description }, colors=ButtonDefaults.outlinedButtonColors(contentColor=AccessiblePalette.actionText)) { Text(label) }
}

@Composable
private fun PlaylistFrame(title: String, close: () -> Unit, back: () -> Unit = close, content: @Composable () -> Unit) {
    Dialog(onDismissRequest=back, properties=DialogProperties(usePlatformDefaultWidth=false)) {
        MaterialTheme(colorScheme=AccessiblePalette.colors) {
            Surface(Modifier.fillMaxSize().safeDrawingPadding(),color=AccessiblePalette.background) {
                Column(Modifier.fillMaxSize().padding(8.dp)) {
                    Row(Modifier.fillMaxWidth().heightIn(min=48.dp), verticalAlignment=Alignment.CenterVertically) {
                        Text(title,style=MaterialTheme.typography.titleLarge,modifier=Modifier.weight(1f).semantics { heading() })
                        IconButton(onClick=close,modifier=Modifier.size(48.dp).semantics { contentDescription="Close saved playlists" }) { Text("×") }
                    }
                    content()
                }
            }
        }
    }
}

@Composable
private fun PlaylistNameDialog(initial: String, title: String, busy: Boolean, close: () -> Unit, save: (String) -> Unit) {
    var name by rememberSaveable(initial) { mutableStateOf(initial) }
    val valid=name.trim().isNotEmpty() && name.trim().length<=200
    MaterialTheme(colorScheme=AccessiblePalette.colors) {
        AlertDialog(onDismissRequest=close,title={ Text(title) },text={
            Column(Modifier.heightIn(max=240.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(value=name,onValueChange={name=it.take(200)},label={Text("Playlist name")},
                    modifier=Modifier.fillMaxWidth().testTag("playlist-name"),singleLine=false,
                    colors=OutlinedTextFieldDefaults.colors(focusedLabelColor=AccessiblePalette.actionText,focusedBorderColor=AccessiblePalette.actionText,cursorColor=AccessiblePalette.actionText))
                Text("1–200 characters. Playlist names and order are saved on this device.")
            }
        }, confirmButton={ Button(onClick={save(name);close()},enabled=valid&&!busy,modifier=Modifier.heightIn(min=48.dp)) { Text("Save playlist") } },
            dismissButton={ TextButton(onClick=close,colors=ButtonDefaults.textButtonColors(contentColor=AccessiblePalette.actionText),modifier=Modifier.heightIn(min=48.dp)) { Text("Cancel") } })
    }
}

@Composable
fun PlaylistTargetPicker(state: PlaylistUiState, model: PlaylistViewModel) {
    var creating by rememberSaveable { mutableStateOf(false) }
    PlaylistFrame("Add ${state.pendingIds.size} selected items",model::cancelTarget) {
        LazyColumn(Modifier.fillMaxSize().testTag("playlist-target-list"),contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item { Text("Existing playlist members stay once. Additions preserve selection order. Up to ${SavedPlaylistRules.MAX_ITEMS} imported items per playlist.") }
            item { PlaylistAction("Create playlist",!state.busy) {creating=true} }
            state.message?.let { item { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite }) } }
            when(val catalog=state.catalog) {
                LoadState.Loading -> item { Text("Loading playlists…") }
                is LoadState.Failed -> item { Text(catalog.message);PlaylistAction("Retry playlists",!state.busy,action=model::retry) }
                is LoadState.Ready -> {
                    if(catalog.value.isEmpty())item { Text("No saved playlists. Create one, then choose it here.") }
                    items(catalog.value,key={it.playlist.id}) { row ->
                        PlaylistAction("Add to ${row.playlist.name} (${row.itemCount})",!state.busy,"Add selected items to ${row.playlist.name}") {model.add(row.playlist.id)}
                    }
                }
            }
        }
    }
    if(creating)PlaylistNameDialog("","Create playlist",state.busy,{creating=false},model::create)
}

@Composable
fun PlaylistBrowser(state: PlaylistUiState, model: PlaylistViewModel, libraryState: AppUiState, library: AppViewModel,
    locate: (MediaRecord) -> Unit, onClose: () -> Unit, onPlay: (List<String>) -> Unit, queueMessage: String?) {
    var naming by rememberSaveable(state.selectedId) { mutableStateOf(false) }
    var deleting by rememberSaveable(state.selectedId) { mutableStateOf(false) }
    val detail=(state.detail as? LoadState.Ready)?.value
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { library.refreshAccess() }
    PlaylistFrame(if(state.selectedId==null) "Saved playlists" else "Playlist",onClose,back={ if(state.selectedId==null)onClose() else model.select(null) }) {
        LazyColumn(Modifier.fillMaxSize().testTag("saved-playlist-list"),contentPadding=PaddingValues(12.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
            item { Text("Saved on this device. Editing/deleting playlists never deletes Library files or changes the playing queue. Press Play playlist to load its saved order into the queue. Up to ${SavedPlaylistRules.MAX_ITEMS} imported items per playlist.") }
            state.message?.let { item { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite }) } }
            libraryState.importMessage?.let { item { Text(it,Modifier.semantics { liveRegion=LiveRegionMode.Polite }) } }
            if(libraryState.importing) item { Text("Updating Library access…",Modifier.semantics {liveRegion=LiveRegionMode.Polite}) }
            if(state.selectedId==null) {
                item { PlaylistAction("Create playlist",!state.busy) {naming=true} }
                when(val catalog=state.catalog) {
                    LoadState.Loading -> item { Text("Loading playlists…") }
                    is LoadState.Failed -> item { Text(catalog.message);PlaylistAction("Retry playlists",!state.busy,action=model::retry) }
                    is LoadState.Ready -> {
                        if(catalog.value.isEmpty()) item { Text("No saved playlists yet. Create a playlist, then add files from Library.") }
                        items(catalog.value,key={it.playlist.id}) { row -> PlaylistAction("${row.playlist.name} · ${row.itemCount} items",!state.busy,"Open playlist ${row.playlist.name}") {model.select(row.playlist.id)} }
                    }
                }
            } else {
                item { PlaylistAction("Back to saved playlists",!state.busy) {model.select(null)} }
                when(val result=state.detail) {
                    LoadState.Loading -> item { Text("Loading playlist…") }
                    is LoadState.Failed -> item { Text(result.message);PlaylistAction("Retry playlist",!state.busy,action=model::retry) }
                    is LoadState.Ready -> if(detail==null) item { Text("This playlist was removed. Library entries and files are kept.") }
                    else {
                        item { Text(detail.playlist.name,style=MaterialTheme.typography.headlineSmall,modifier=Modifier.semantics { heading() }) }
                        item {
                            Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                PlaylistAction("Rename playlist",!state.busy) {naming=true}
                                PlaylistAction("Delete playlist",!state.busy) {deleting=true}
                                PlaylistAction("Add Library items",!state.busy) {onClose()}
                                Text("In Library, use Add to playlist for a file, or select files and choose Add selected to playlist.")
                                val playable=detail.items.isNotEmpty() && detail.items.size<=SavedPlaylistRules.MAX_ITEMS && detail.items.all { localPlaybackSource(it)!=null && it.kind!=MediaKind.UNKNOWN }
                                PlaylistAction("Play playlist",playable&&!state.busy&&!libraryState.importing) {onPlay(detail.items.map {it.id})}
                                if(!playable && detail.items.isNotEmpty())Text("Playback accepts up to ${SavedPlaylistRules.MAX_ITEMS} imported audio/video items. Existing external references or larger legacy definitions are kept, but cannot be played as a local queue.")
                                queueMessage?.let {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}
                                Text("Missing files stay listed with Locate file. Removing an entry from Library also removes its playlist memberships; remaining items keep their order.")
                            }
                        }
                        if(detail.items.isEmpty())item { Text("This playlist is empty. Add Library items to save its playback order.") }
                        itemsIndexed(detail.items,key={_,it->it.id}) { index,item ->
                            LaunchedEffect(item.id,item.source,libraryState.checkingEpoch) {library.checkAccess(item)}
                            val access=libraryState.availability[item.id]?.takeIf{it.first==item.source}?.second ?: FileAvailability.UNCHECKED
                            Surface(shape=MaterialTheme.shapes.medium,color=AccessiblePalette.surface) {
                                Column(Modifier.fillMaxWidth().padding(12.dp).semantics {isTraversalGroup=true},verticalArrangement=Arrangement.spacedBy(8.dp)) {
                                    Text("${index+1}. ${item.title}",modifier=Modifier.semantics {heading()})
                                    Text(if(localPlaybackSource(item)==null) "External reference · local playback unavailable" else access.message)
                                    // Vertical actions keep 48dp targets and full labels at 200% font in narrow windows.
                                    PlaylistAction("Move up",index>0&&!state.busy,"Move ${item.title} up in playlist") {model.move(detail.playlist.id,item.id,-1)}
                                    PlaylistAction("Move down",index<detail.items.lastIndex&&!state.busy,"Move ${item.title} down in playlist") {model.move(detail.playlist.id,item.id,1)}
                                    PlaylistAction("Remove from playlist",!state.busy,"Remove ${item.title} from playlist") {model.remove(detail.playlist.id,item.id)}
                                    if(localPlaybackSource(item)!=null) PlaylistAction("Locate file",!state.busy&&!libraryState.importing,"Locate file for playlist item ${item.title}") {locate(item)}
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    if(naming)PlaylistNameDialog(if(state.selectedId==null) "" else detail?.playlist?.name.orEmpty(),if(state.selectedId==null) "Create playlist" else "Rename playlist",state.busy,{naming=false}) { name ->
        val id=state.selectedId
        if(id==null)model.create(name) else model.rename(id,name)
    }
    if(deleting && detail!=null) MaterialTheme(colorScheme=AccessiblePalette.colors) {
        AlertDialog(onDismissRequest={deleting=false},title={Text("Delete playlist?")},text={Text("Delete ${detail.playlist.name}? Only the saved playlist is deleted. Library entries, original files and the current queue are kept.",Modifier.heightIn(max=220.dp).verticalScroll(rememberScrollState()))},
            confirmButton={Button(onClick={model.delete(detail.playlist.id);deleting=false},enabled=!state.busy,modifier=Modifier.heightIn(min=48.dp)) {Text("Delete saved playlist")}},
            dismissButton={TextButton(onClick={deleting=false},colors=ButtonDefaults.textButtonColors(contentColor=AccessiblePalette.actionText),modifier=Modifier.heightIn(min=48.dp)) {Text("Cancel")}})
    }
}
