package com.youplayertube.app.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.semantics.*
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.youplayertube.app.ui.navigation.MainTab
import com.youplayertube.app.domain.*

private val colors = AccessiblePalette.colors

@Composable
fun YouPlayerTubeApp(model: AppViewModel, session: LocalPlaybackViewModel, pictureInPicture: Boolean = false,
    pipMessage: String? = null, onPip: () -> Unit = {}, playlists: PlaylistViewModel, collections: SavedCollectionViewModel, history: PlaybackHistoryViewModel) {
    val state by model.state.collectAsStateWithLifecycle()
    val playbackState by session.state.collectAsStateWithLifecycle()
    val queue by session.queue.collectAsStateWithLifecycle()
    var queueVisible by rememberSaveable { mutableStateOf(false) }
    var playlistsVisible by rememberSaveable { mutableStateOf(false) }
    val playlistState by playlists.state.collectAsStateWithLifecycle()
    val collectionState by collections.state.collectAsStateWithLifecycle()
    val historyState by history.state.collectAsStateWithLifecycle()
    LaunchedEffect(queue.launchToken) {
        val token = queue.launchToken
        val current = session.record
        if (token != null && current != null && model.acceptQueueLaunch(token,current,session.player.currentPosition)) { queueVisible = false; playlistsVisible=false; collections.close(); history.close() }
    }
    LaunchedEffect(playbackState.currentRecord?.id, state.autoplay) {
        // A queued transition updates metadata/saved task state, never opens another player.
        if (state.playing != null && !state.autoplay) session.record?.let { model.attachPlayback(it,session.player.currentPosition) }
    }
    LaunchedEffect(playbackState.stopEpoch) { if (playbackState.stopEpoch > 0 && session.currentId == null) model.closePlayer() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        model.selectedDocument(uri?.toString())
    }
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        model.importDocuments(uris.map { it.toString() })
    }
    val locate: (MediaRecord) -> Unit = { item -> model.beginRelink(item); picker.launch(arrayOf("*/*")) }
    val importFile = { importPicker.launch(arrayOf("*/*")) }
    if (playlistsVisible && !pictureInPicture) PlaylistBrowser(playlistState,playlists,state,model,locate,
        onClose = { playlistsVisible=false }, onPlay = { ids -> session.startQueue(ids) }, queueMessage=queue.message)
    if (playlistState.pendingIds.isNotEmpty() && !pictureInPicture) PlaylistTargetPicker(playlistState,playlists)
    if (collectionState.kind!=null && !pictureInPicture) key(collectionState.kind) {
        SavedCollectionBrowser(collectionState,collections,state,model,locate,queue) {ids -> session.startQueue(ids)}
    }

    if(historyState.open&&!pictureInPicture) PlaybackHistoryBrowser(historyState,history,state,model,locate,queue) {ids->session.startQueue(ids)}

    val view = LocalView.current
    val appVersion = remember(view.context) {
        runCatching { view.context.packageManager.getPackageInfo(view.context.packageName,0).versionName.orEmpty() }.getOrDefault("Version unavailable")
    }
    val fullscreen = !pictureInPicture && state.playing != null && state.fullscreen
    DisposableEffect(view, fullscreen) {
        var context = view.context
        while (context is ContextWrapper && context !is Activity) context = context.baseContext
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it,view) }
        val oldBehavior = controller?.systemBarsBehavior
        if (fullscreen) {
            controller?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller?.hide(WindowInsetsCompat.Type.systemBars())
        } else controller?.show(WindowInsetsCompat.Type.systemBars())
        onDispose {
            if (fullscreen) controller?.show(WindowInsetsCompat.Type.systemBars())
            if (oldBehavior != null) controller?.systemBarsBehavior = oldBehavior
        }
    }
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    BackHandler(enabled = !pictureInPicture && (state.playing != null || state.navigation.selected != MainTab.HOME)) {
        val close = state.playing != null && !state.fullscreen
        model.back()
        if (close) session.close()
    }
    val tabStates = rememberSaveableStateHolder()
    MaterialTheme(colorScheme = colors) {
        Scaffold(containerColor = colors.background, contentWindowInsets = if (pictureInPicture) WindowInsets(0,0,0,0) else WindowInsets.safeDrawing, bottomBar = {
            if (!pictureInPicture && !fullscreen && !(state.playing != null && landscape)) NavigationBar(containerColor = colors.surface) {
                MainTab.entries.forEach { tab ->
                    NavigationBarItem(selected = state.navigation.selected == tab,
                        onClick = { if (!session.backgroundEnabled) session.pause(); model.select(tab) }, icon = { Icon(tabIcon(tab), contentDescription = null) },
                        label = { Text(tab.label()) }, colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary, selectedTextColor = AccessiblePalette.actionText))
                }
            }
        }) { padding ->
            val stopped = playbackState.stopEpoch > 0 && playbackState.currentRecord == null && !state.autoplay
            val item = if (stopped) null else if (state.playing != null && !state.autoplay) playbackState.currentRecord ?: state.playing else state.playing
            if (item != null) {
                Box(Modifier.fillMaxSize().padding(if (fullscreen || pictureInPicture) PaddingValues(0.dp) else padding)
                    .then(if (fullscreen) Modifier.safeDrawingPadding() else Modifier)) {
                    LocalPlayer(item, state.playbackPosition, state.autoplay, session, fullscreen, model::toggleFullscreen,
                        model::consumeAutoplay, { model.rememberPosition(item.id, it) }, { session.close(); model.closePlayer() }, pictureInPicture, pipMessage, onPip, { locate(item) }, { queueVisible = true })
                }
            } else tabStates.SaveableStateProvider(state.navigation.selected.name) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (state.navigation.selected == MainTab.LIBRARY) LibraryScreen(state, model, importFile, locate, queue, { session.startQueue(state.queueSelection) }, { queueVisible = true }, {
                    session.record?.let { model.attachPlayback(it,session.player.currentPosition) }
                }, { playlistsVisible=true }, playlists::chooseTarget,collectionState,collections::open,collections::setMembership,history::open,historyState.recordingWarning)
                else Column(Modifier.widthIn(max = 720.dp).fillMaxSize()
                    .align(androidx.compose.ui.Alignment.TopCenter)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("YouPlayerTube", style = MaterialTheme.typography.labelLarge, color = AccessiblePalette.actionText)
                    Text(state.navigation.selected.label(), style = MaterialTheme.typography.headlineLarge)
                    when (state.navigation.selected) {
                        MainTab.HOME -> {
                            InfoCard("Your media, in one place", "Import an audio or video file you own or are allowed to play. Open Library to play it. YouTube search and embedded playback are planned.")
                            Button(onClick = { model.select(MainTab.LIBRARY) }) { Text("Open Library") }
                            val browserContext=LocalContext.current
                            Button(onClick={browserContext.startActivity(android.content.Intent(browserContext,com.youplayertube.app.platform.browser.BrowserActivity::class.java))}){Text("Browser & websites")}
                            Text("Browser pilot: URL entry, manual shortcuts and limited filtering. External tabs are unfiltered; provider features are not promised.")
                            com.youplayertube.app.domain.browser.BrowserPolicy.providers.forEach{(name,url)->
                                OutlinedButton(onClick={browserContext.startActivity(android.content.Intent(browserContext,com.youplayertube.app.platform.browser.BrowserActivity::class.java).putExtra("provider_url",url))},modifier=Modifier.heightIn(min=48.dp),colors=ButtonDefaults.outlinedButtonColors(contentColor=AccessiblePalette.actionText)){Text("$name — external, unfiltered")}
                            }
                            InfoCard("Provider boundaries", "YouTube downloads and forced background playback are unavailable. YouTube ads and player controls will remain provider-controlled.")
                        }
                        MainTab.DOWNLOADS -> InfoCard("No downloads yet", "Authorized downloads are planned. No download queue or files have been created.")
                        MainTab.LIBRARY -> Unit // Dedicated lazy list below.
                        MainTab.SETTINGS -> {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Background playback", modifier = Modifier.weight(1f))
                                Switch(checked = state.backgroundPlayback, onCheckedChange = model::setBackgroundPlayback,
                                    modifier = Modifier.semantics { contentDescription = "Enable background playback" })
                            }
                            Text("Imported local media only. When enabled, playback continues with Home/screen lock and Android media controls. Device notification settings may affect visibility.")
                            HistoryRecordingSetting(state,historyState,history)
                            if(!state.historyPreferencesReady) {
                                Text("History setting is unavailable until preferences load.")
                                OutlinedButton(onClick=model::retry,modifier=Modifier.heightIn(min=48.dp)){Text("Retry settings")}
                            }
                            OutlinedButton(onClick=history::open,modifier=Modifier.heightIn(min=48.dp)){Text("View or clear playback history")}
                            historyState.message?.let {Text(it,Modifier.semantics {liveRegion=LiveRegionMode.Polite})}
                            state.preferenceWriteError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            Button(onClick = { session.close(); model.closePlayer() }, enabled = session.currentId != null) { Text("Stop playback") }
                            session.record?.let { item ->
                                Button(onClick = { model.attachPlayback(item,session.player.currentPosition) }) { Text("Return to player") }
                            }
                            listOf("Playback", "Downloads", "Appearance", "Data & Storage", "Notifications", "Privacy & Security", "About").forEach { section ->
                                    InfoCard(section, if (section == "About") "YouPlayerTube · $appVersion. Personal test build. Independent app; not affiliated with YouTube or Google."
                                    else if(section=="Privacy & Security") "Playback history stays on this device. Use Record playback history to opt out and View or clear playback history to remove it. No YouTube provider history or synchronization is enabled."
                                    else "Additional settings controls are planned for a later milestone.")
                            }
                        }
                    }
                }
            }
            }
        }
        if (queueVisible && !pictureInPicture) QueueDialog(queue, session, onClose = { queueVisible = false }, onPlay = { id ->
            if (session.playQueueItem(id)) {
                session.record?.let { model.attachPlayback(it,session.player.currentPosition) }
                queueVisible = false
            }
        })
    }
}

@Composable
private fun InfoCard(title: String, body: String) {
    Surface(shape = MaterialTheme.shapes.large, color = colors.surface, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(body, style = MaterialTheme.typography.bodyLarge, color = Color(0xFFBDBDC7))
        }
    }
}
private fun MainTab.label() = name.lowercase().replaceFirstChar { it.uppercase() }
/** Small original line icons; no icon-library dependency or replacement brand artwork. */
private fun tabIcon(tab: MainTab): ImageVector = ImageVector.Builder(tab.name, 24.dp, 24.dp, 24f, 24f).apply {
    path(stroke = androidx.compose.ui.graphics.SolidColor(Color.White), strokeLineWidth = 1.8f,
        fill = null) {
        when (tab) {
            MainTab.HOME -> { moveTo(3f,11f); lineTo(12f,3f); lineTo(21f,11f); moveTo(5f,10f); lineTo(5f,21f); lineTo(10f,21f); lineTo(10f,15f); lineTo(14f,15f); lineTo(14f,21f); lineTo(19f,21f); lineTo(19f,10f) }
            MainTab.DOWNLOADS -> { moveTo(12f,3f); lineTo(12f,16f); moveTo(7f,11f); lineTo(12f,16f); lineTo(17f,11f); moveTo(4f,17f); lineTo(4f,21f); lineTo(20f,21f); lineTo(20f,17f) }
            MainTab.LIBRARY -> { moveTo(4f,4f); lineTo(4f,20f); lineTo(9f,20f); lineTo(9f,4f); close(); moveTo(13f,4f); lineTo(13f,20f); moveTo(17f,4f); lineTo(21f,20f) }
            MainTab.SETTINGS -> { moveTo(4f,6f); lineTo(20f,6f); moveTo(4f,12f); lineTo(20f,12f); moveTo(4f,18f); lineTo(20f,18f); moveTo(8f,3f); lineTo(8f,9f); moveTo(16f,9f); lineTo(16f,15f); moveTo(10f,15f); lineTo(10f,21f) }
        }
    }
}.build()
