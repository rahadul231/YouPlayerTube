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
import androidx.compose.ui.semantics.*
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalView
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

private val colors = darkColorScheme(primary = Color(0xFFEF202B), background = Color(0xFF0B0B0E),
    surface = Color(0xFF17171C), onBackground = Color.White, onSurface = Color.White,
    secondaryContainer = Color(0xFF3A151B), onSecondaryContainer = Color(0xFFFF8C98))

@Composable
fun YouPlayerTubeApp(model: AppViewModel, session: LocalPlaybackViewModel, pictureInPicture: Boolean = false,
    pipMessage: String? = null, onPip: () -> Unit = {}) {
    val state by model.state.collectAsStateWithLifecycle()
    val playbackState by session.state.collectAsStateWithLifecycle()
    LaunchedEffect(playbackState.stopEpoch) { if (playbackState.stopEpoch > 0 && session.currentId == null) model.closePlayer() }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        model.importDocument(uri?.toString())
    }
    val importFile = { picker.launch(arrayOf("*/*")) }
    val view = LocalView.current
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
    LaunchedEffect(state.playing?.id) { if (state.playing == null && !session.backgroundEnabled) session.close() }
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
                        onClick = { if (!session.backgroundEnabled) session.close(); model.select(tab) }, icon = { Icon(tabIcon(tab), contentDescription = null) },
                        label = { Text(tab.label()) }, colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = colors.primary, selectedTextColor = colors.primary))
                }
            }
        }) { padding ->
            val item = state.playing
            if (item != null) {
                Box(Modifier.fillMaxSize().padding(if (fullscreen || pictureInPicture) PaddingValues(0.dp) else padding)
                    .then(if (fullscreen) Modifier.safeDrawingPadding() else Modifier)) {
                    LocalPlayer(item, state.playbackPosition, state.autoplay, session, fullscreen, model::toggleFullscreen,
                        model::consumeAutoplay, { model.rememberPosition(item.id, it) }, { session.close(); model.closePlayer() }, pictureInPicture, pipMessage, onPip)
                }
            } else tabStates.SaveableStateProvider(state.navigation.selected.name) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                Column(Modifier.widthIn(max = 720.dp).fillMaxSize()
                    .align(androidx.compose.ui.Alignment.TopCenter)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    Text("YouPlayerTube", style = MaterialTheme.typography.labelLarge, color = colors.primary)
                    Text(state.navigation.selected.label(), style = MaterialTheme.typography.headlineLarge)
                    when (state.navigation.selected) {
                        MainTab.HOME -> {
                            InfoCard("Your media, in one place", "Import an audio or video file you own or are allowed to play. Open Library to play it. YouTube search and embedded playback are planned.")
                            Button(onClick = { model.select(MainTab.LIBRARY) }) { Text("Open Library") }
                            InfoCard("Provider boundaries", "YouTube downloads and forced background playback are unavailable. YouTube ads and player controls will remain provider-controlled.")
                        }
                        MainTab.DOWNLOADS -> InfoCard("No downloads yet", "Authorized downloads are planned. No download queue or files have been created.")
                        MainTab.LIBRARY -> {
                            Button(onClick = importFile, enabled = !state.importing && state.library is LoadState.Ready) {
                                Text(if (state.importing) "Importing…" else "Import audio or video")
                            }
                            Text("Choose a file you own or have permission to play. Only a reference is stored; moving or deleting the original can make it unavailable.", style = MaterialTheme.typography.bodySmall)
                            state.importMessage?.let { Text(it, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
                            when (val library = state.library) {
                                LoadState.Loading -> Text("Loading library…")
                                is LoadState.Failed -> {
                                    InfoCard("Library unavailable", library.message)
                                    Button(onClick = model::retry) { Text("Retry library") }
                                }
                                is LoadState.Ready -> {
                                    val counts = library.value.summary
                                    if (library.value.items.isEmpty()) InfoCard("Your library is empty", "Tap Import audio or video to choose a file. Your sort preference is saved on this device.")
                                    Text("Videos · ${counts.videos}    Music · ${counts.music}", style = MaterialTheme.typography.titleMedium)
                                    library.value.items.forEach { item ->
                                        Surface(shape = MaterialTheme.shapes.large, modifier = Modifier.fillMaxWidth()) {
                                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(item.title, style = MaterialTheme.typography.titleMedium)
                                                Text(item.kind.name.lowercase().replaceFirstChar { it.uppercase() })
                                                if (localPlaybackSource(item) != null) Button(onClick = { model.play(item) }) { Text("Play ${item.title}") }
                                                else Text("Playback for this source is not available in this milestone.")
                                            }
                                        }
                                    }
                                    if (library.value.items.isNotEmpty()) Text("Showing up to 100 metadata entries. Remote and YouTube links are not offline media.")
                                    Text("Playlists · ${counts.playlists}   Favorites · ${counts.favorites}   Watch Later · ${counts.watchLater}   History · ${counts.history}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Text("Default library sort", style = MaterialTheme.typography.titleMedium)
                            LibrarySort.entries.forEach { sort ->
                                FilterChip(selected = state.sort == sort, onClick = { model.setSort(sort) },
                                    label = { Text("Sort by ${sort.name.lowercase()}") })
                            }
                            state.preferenceWriteError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        }
                        MainTab.SETTINGS -> {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Background playback", modifier = Modifier.weight(1f))
                                Switch(checked = state.backgroundPlayback, onCheckedChange = model::setBackgroundPlayback,
                                    modifier = Modifier.semantics { contentDescription = "Enable background playback" })
                            }
                            Text("Imported local media only. When enabled, playback continues with Home/screen lock and Android media controls. Device notification settings may affect visibility.")
                            state.preferenceWriteError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                            Button(onClick = { session.close(); model.closePlayer() }, enabled = session.currentId != null) { Text("Stop playback") }
                            session.record?.let { item ->
                                Button(onClick = { model.attachPlayback(item,session.player.currentPosition) }) { Text("Return to player") }
                            }
                            listOf("Playback", "Downloads", "Appearance", "Data & Storage", "Notifications", "Privacy & Security", "About").forEach { section ->
                                InfoCard(section, if (section == "About") "YouPlayerTube · Phase 03.7 local video PiP preview. Independent app; not affiliated with YouTube or Google."
                                    else "Settings controls are planned for a later milestone.")
                            }
                        }
                    }
                }
            }
            }
        }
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
