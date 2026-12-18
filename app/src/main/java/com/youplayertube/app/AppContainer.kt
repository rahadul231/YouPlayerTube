package com.youplayertube.app

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.YouPlayerTubeDatabase
import com.youplayertube.app.data.preferences.DataStorePreferencesRepository
import com.youplayertube.app.domain.*

private val Context.preferences by preferencesDataStore(name = "app_preferences")
private val Context.browserPreferences by preferencesDataStore(name = "browser_preferences")
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val browser: com.youplayertube.app.domain.browser.BrowserRepository by lazy {com.youplayertube.app.data.browser.DataStoreBrowserRepository(appContext.browserPreferences)}
    private val database by lazy { YouPlayerTubeDatabase.open(appContext) }
    private val roomRepository = RoomLibraryRepository { database }
    val library: LibraryRepository = roomRepository
    val playlists: SavedPlaylistRepository = roomRepository
    val collections: SavedCollectionRepository = roomRepository
    val history: PlaybackHistoryRepository = roomRepository
    private val historyScope=kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob()+kotlinx.coroutines.Dispatchers.Main.immediate)
    val historyRecorder by lazy {PlaybackHistoryRecorder(history,preferences,historyScope)}
    private val documentAccess = com.youplayertube.app.platform.AndroidDocumentAccess(appContext)
    // Import and recovery must share this lock: rollback must not revoke a grant
    // concurrently adopted by a relink/remove/import through another use case.
    private val libraryMutation = kotlinx.coroutines.sync.Mutex()
    val importer = LocalMediaImporter(documentAccess, library, libraryMutation)
    val libraryManager = LocalLibraryManager(documentAccess, library, libraryMutation, invalidatePlayback = { id ->
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
            playback.invalidateLibraryItem(id)
        }
    })
    val playback by lazy { com.youplayertube.app.platform.playback.PlaybackEngine(appContext, preferences, library, historyRecorder) }
    val preferences: PreferencesRepository = DataStorePreferencesRepository(appContext.preferences)
}
