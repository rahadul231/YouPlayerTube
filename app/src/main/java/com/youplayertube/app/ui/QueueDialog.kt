package com.youplayertube.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.youplayertube.app.domain.PlaybackQueueState

@Composable
fun QueueDialog(queue: PlaybackQueueState, session: LocalPlaybackViewModel, onClose: () -> Unit, onPlay: (String) -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = AccessiblePalette.background) {
            Column(Modifier.fillMaxSize().padding(8.dp).testTag("queue-dialog")) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Playback queue (${queue.items.size})", style = MaterialTheme.typography.titleMedium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).semantics { heading() })
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) { Text("×", modifier = Modifier.semantics { contentDescription = "Close queue" }) }
                }
                LazyColumn(Modifier.fillMaxWidth().weight(1f).testTag("queue-list"), verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(8.dp)) {
                    item { Text("Queue only · original files and Library entries are kept. Session ends with Stop or process termination.", style = MaterialTheme.typography.bodySmall) }
                    queue.message?.let { message -> item { Text(message, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) } }
                    if (queue.items.isEmpty()) item { Text("Your queue is empty. Select files in Library, then Play selected queue.") }
                    itemsIndexed(queue.items, key = { _,item -> item.id }) { index,item ->
                        Surface(shape = MaterialTheme.shapes.medium, color = AccessiblePalette.surface, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp).semantics { isTraversalGroup = true }, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("${index+1}. ${item.title}", maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
                                if (queue.currentId == item.id) Text("Current item", style = MaterialTheme.typography.labelLarge)
                                queue.failures[item.id]?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    FilledIconButton(onClick = { onPlay(item.id) }, enabled = !queue.loading, modifier = Modifier.size(48.dp)) {
                                        Text("▶", modifier = Modifier.semantics { contentDescription = "Play queue item ${item.title}" })
                                    }
                                    IconButton(onClick = { session.moveQueueItem(item.id,index-1) }, enabled = index > 0 && !queue.loading, modifier = Modifier.size(48.dp)) {
                                        Text("↑", modifier = Modifier.semantics { contentDescription = "Move ${item.title} up in queue" })
                                    }
                                    IconButton(onClick = { session.moveQueueItem(item.id,index+1) }, enabled = index < queue.items.lastIndex && !queue.loading, modifier = Modifier.size(48.dp)) {
                                        Text("↓", modifier = Modifier.semantics { contentDescription = "Move ${item.title} down in queue" })
                                    }
                                    IconButton(onClick = { session.removeQueueItem(item.id) }, enabled = !queue.loading, modifier = Modifier.size(48.dp)) {
                                        Text("×", modifier = Modifier.semantics { contentDescription = "Remove ${item.title} from queue" })
                                    }
                                }
                            }
                        }
                    }
                    if (queue.items.isNotEmpty()) item { Button(onClick = session::close) { Text("Clear queue and stop") } }
                }
            }
        }
    }
}
