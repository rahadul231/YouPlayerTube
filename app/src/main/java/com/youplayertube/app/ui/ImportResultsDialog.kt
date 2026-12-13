package com.youplayertube.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.youplayertube.app.domain.*

@Composable
fun ImportResultsDialog(results: List<DocumentImportOutcome>, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize().safeDrawingPadding(), color = AccessiblePalette.background) {
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Import results", style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f).semantics { heading() })
                    IconButton(onClick = onClose, modifier = Modifier.size(48.dp)) {
                        Text("×", modifier = Modifier.semantics { contentDescription = "Close import results" })
                    }
                }
                LazyColumn(Modifier.fillMaxWidth().weight(1f).testTag("import-results"),
                    contentPadding = PaddingValues(8.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    item { Text("Successful files stay in Library even if another file fails. Original files are unchanged.") }
                    itemsIndexed(results) { index,outcome ->
                        Column(Modifier.fillMaxWidth().semantics { isTraversalGroup = true }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("${index+1}. ${outcome.displayName}", modifier = Modifier.semantics { heading() })
                            when (val result = outcome.result) {
                                is ImportResult.Imported -> Text(if (result.alreadyInLibrary) "Already in Library · one entry kept" else "Imported")
                                is ImportResult.Failed -> Text("Import failed: ${result.message}", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
