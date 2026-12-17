package com.youplayertube.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.youplayertube.app.domain.*
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect

@Composable
fun LibraryScreen(state: AppUiState, model: AppViewModel, importFile: () -> Unit, locate: (MediaRecord) -> Unit,
    queue: PlaybackQueueState, onPlaySelection: () -> Unit, onViewQueue: () -> Unit, onReturnPlayer: () -> Unit, onPlaylists: () -> Unit, onAddPlaylist: (List<String>) -> Unit,
    collections: SavedCollectionUiState, onCollection: (SavedCollectionKind) -> Unit, onMembership: (SavedCollectionKind, MediaRecord, Boolean) -> Unit, onHistory: () -> Unit, historyWarning: String?) {
    val listState = rememberLazyListState()
    val focus = LocalFocusManager.current
    var shownPage by rememberSaveable { mutableIntStateOf(state.libraryPage) }
    var shownSort by rememberSaveable { mutableStateOf(state.sort) }
    var shownSearch by rememberSaveable { mutableStateOf(state.librarySearch) }
    LaunchedEffect(state.libraryPage, state.sort, state.librarySearch, state.library is LoadState.Ready) {
        if (shownSearch != state.librarySearch) {
            // Typing must keep the text field mounted/focused, even when resetting page.
            shownSearch = state.librarySearch
            shownPage = state.libraryPage
            shownSort = state.sort
        } else if (state.library is LoadState.Ready && (shownPage != state.libraryPage || shownSort != state.sort)) {
            // Header, search, actions and summary precede the page controls.
            listState.scrollToItem(4)
            shownPage = state.libraryPage
            shownSort = state.sort
        }
    }
    var removing by remember { mutableStateOf<MediaRecord?>(null) }
    var showImportResults by rememberSaveable { mutableStateOf(false) }
    if (showImportResults && state.importResults.isNotEmpty()) ImportResultsDialog(state.importResults) { showImportResults = false }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { model.refreshAccess() }
    LazyColumn(Modifier.fillMaxSize().widthIn(max = 720.dp).testTag("library-list"), state = listState, contentPadding = PaddingValues(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("YouPlayerTube", color = AccessiblePalette.actionText, style = MaterialTheme.typography.labelLarge)
                Text("Library", style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
            }
        }
        item(key = "library-search") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = state.librarySearch, onValueChange = model::setLibrarySearch,
                    label = { Text("Search Library") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("library-search-input")
                        .semantics { contentDescription = "Search Library filenames and titles" },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }))
                OutlinedButton(onClick = { model.setLibrarySearch(""); focus.clearFocus() },
                    enabled = state.librarySearch.isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp).testTag("clear-library-search"),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Clear search") }
            }
        }
        item(key = "library-actions") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = importFile, enabled = !state.importing && state.library is LoadState.Ready) {
                    Text(state.importProgress?.let { "Importing ${it.completed} of ${it.total}…" }
                        ?: if (state.importing) "Working…" else "Import audio or video")
                }
                Text("Select one or more audio/video files, then confirm once.", style = MaterialTheme.typography.bodySmall)
                Text("Only a file reference is stored. Removing an entry never deletes its original file. Locate file restores access after moving a file or losing permission.", style = MaterialTheme.typography.bodySmall)
                state.importMessage?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                if (state.importResults.isNotEmpty()) OutlinedButton(onClick = { showImportResults = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) {
                    Text("View import results (${state.importResults.size})")
                }
                Button(onClick = onPlaySelection, enabled = state.queueSelection.isNotEmpty() && !state.importing && !queue.loading) {
                    Text(if (queue.loading) "Loading queue…" else "Play selected queue (${state.queueSelection.size})")
                }
                Text("Select files in the order you want to play them. Queue order is separate from Library sorting. Queues last for this app session.", style = MaterialTheme.typography.bodySmall)
                if (state.queueSelection.isNotEmpty()) OutlinedButton(onClick = model::clearQueueSelection,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Clear selection") }
                OutlinedButton(onClick = onViewQueue, colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("View queue (${queue.items.size})") }
                if (queue.currentId != null) Button(onClick = onReturnPlayer) { Text("Return to player") }
                queue.message?.let { Text(it, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                Button(onClick = onPlaylists, modifier = Modifier.heightIn(min = 48.dp)) { Text("Saved playlists") }
                SavedCollectionKind.entries.forEach { kind ->
                    Button(onClick={onCollection(kind)},modifier=Modifier.heightIn(min=48.dp).semantics {contentDescription="Open ${kind.label}"}) {Text(kind.label)}
                }
                Button(onClick=onHistory,modifier=Modifier.heightIn(min=48.dp).semantics {contentDescription="Open playback history"}) {Text("History")}
                historyWarning?.let {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}
                collections.message?.let {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}
                OutlinedButton(onClick = { onAddPlaylist(state.queueSelection) }, enabled = state.queueSelection.isNotEmpty(),
                    modifier = Modifier.heightIn(min = 48.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Add selected to playlist") }
                Text("Default library sort", style = MaterialTheme.typography.titleMedium)
                LibrarySort.entries.forEach { sort ->
                    FilterChip(selected = state.sort == sort, onClick = { model.setSort(sort) }, label = { Text("Sort by ${sort.name.lowercase()}") })
                }
                state.preferenceWriteError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        }
        when (val library = state.library) {
            LoadState.Loading -> item { Text("Loading library…") }
            is LoadState.Failed -> item { Column { Text(library.message); Button(onClick = model::retry) { Text("Retry library") } } }
            is LoadState.Ready -> {
                val data = library.value
                item { Text("Videos · ${data.summary.videos}    Music · ${data.summary.music}") }
                item(key = "page-top") { LibraryPageControls(state, data, model, "top") }
                if (data.items.isEmpty()) item {
                    Text(if (state.librarySearch.isBlank()) "Your library is empty. Tap Import audio or video to choose a file."
                        else "No matching media. Try another filename or title, or clear search.",
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
                items(data.items, key = { it.id }) { item ->
                    LaunchedEffect(item.id, item.source, state.checkingEpoch) { model.checkAccess(item) }
                    val access = state.availability[item.id]?.takeIf { it.first == item.source }?.second ?: FileAvailability.UNCHECKED
                    Surface(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp).semantics { isTraversalGroup = true }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(item.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                            Text(item.kind.name.lowercase().replaceFirstChar { it.uppercase() })
                            if (localPlaybackSource(item) != null) {
                                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                    Checkbox(checked = item.id in state.queueSelection, onCheckedChange = { model.toggleQueueSelection(item) },
                                        enabled = !state.importing && !queue.loading && item.kind != MediaKind.UNKNOWN,
                                        modifier = Modifier.sizeIn(minWidth = 48.dp,minHeight = 48.dp).semantics { contentDescription = "Select ${item.title} for queue" })
                                    Text(state.queueSelection.indexOf(item.id).takeIf { it >= 0 }?.let { "Selected · ${it+1}" } ?: "Select for queue")
                                }
                                OutlinedButton(onClick = { onAddPlaylist(listOf(item.id)) }, enabled = !state.importing,
                                    modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = "Add ${item.title} to playlist" },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Add to playlist") }
                                CollectionMembershipActions(item,data.memberships[item.id] ?: CollectionMembership(),collections.busy||state.importing,onMembership)
                                Text(access.message, style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                                Button(onClick = { model.play(item) }, enabled = !state.importing && access != FileAvailability.ACCESS_LOST && access != FileAvailability.MISSING) {
                                    Text("Play ${item.title}")
                                }
                                OutlinedButton(onClick = { model.checkAccess(item) }, enabled = !state.importing,
                                    modifier = Modifier.semantics { contentDescription = "Check file access for ${item.title}" },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Check file access") }
                                OutlinedButton(onClick = { locate(item) }, enabled = !state.importing,
                                    modifier = Modifier.semantics { contentDescription = "Locate file for ${item.title}" },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Locate file") }
                            } else Text("Playback for this source is unavailable.")
                            OutlinedButton(onClick = { removing = item }, enabled = !state.importing,
                                modifier = Modifier.semantics { contentDescription = "Remove ${item.title} from Library" },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Remove from Library") }
                        }
                    }
                }
                item(key = "page-bottom") { LibraryPageControls(state, data, model, "bottom") }
                item { Text("Playlists · ${data.summary.playlists}   Favorites · ${data.summary.favorites}   Watch Later · ${data.summary.watchLater}   History · ${data.summary.history}", style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
    removing?.let { item ->
        AlertDialog(onDismissRequest = { removing = null }, title = { Text("Remove from Library?") },
            text = { Text("${item.title}\n\nOnly this Library entry and its collection/history associations will be removed. The original file stays on your device.", Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState())) },
            confirmButton = { Button(onClick = { model.remove(item); removing = null }) { Text("Remove entry") } },
            dismissButton = { OutlinedButton(onClick = { removing = null }, colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Cancel") } })
    }
}

@Composable
private fun LibraryPageControls(state: AppUiState, data: LibraryData, model: AppViewModel, position: String) {
    val first = if (data.totalMatches == 0) 0 else state.libraryPage * LibraryQuery.PAGE_SIZE + 1
    val last = (state.libraryPage.toLong() * LibraryQuery.PAGE_SIZE + data.items.size).coerceAtMost(data.totalMatches.toLong())
    val pages = ((data.totalMatches - 1).coerceAtLeast(0)) / LibraryQuery.PAGE_SIZE + 1
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Showing $first–$last of ${data.totalMatches} · Page ${state.libraryPage + 1} of $pages",
            Modifier.testTag("library-page-info-$position").semantics { liveRegion = LiveRegionMode.Polite })
        OutlinedButton(onClick = model::previousLibraryPage, enabled = state.libraryPage > 0 && !state.importing,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("library-previous-page-$position"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Previous page") }
        OutlinedButton(onClick = model::nextLibraryPage,
            enabled = (state.libraryPage.toLong() + 1) * LibraryQuery.PAGE_SIZE < data.totalMatches && !state.importing,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("library-next-page-$position"),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = AccessiblePalette.actionText)) { Text("Next page") }
    }
}
