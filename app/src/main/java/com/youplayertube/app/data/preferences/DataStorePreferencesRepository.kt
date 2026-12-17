package com.youplayertube.app.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.youplayertube.app.domain.*
import kotlinx.coroutines.flow.map

/** No corruption reset handler: failures are surfaced, never silently overwritten. */
class DataStorePreferencesRepository(private val store: DataStore<Preferences>) : PreferencesRepository {
    override val preferences = store.data.map { values ->
        // Unknown enum names get a value default; IO/corruption must still propagate.
        // Catching those errors and emitting defaults would conceal failed storage.
        AppPreferences(LibrarySort.entries.firstOrNull { it.name == values[SORT] } ?: LibrarySort.DATE, values[BACKGROUND] ?: false, values[HISTORY] ?: true)
    }
    override suspend fun setBackgroundPlayback(enabled: Boolean) { store.edit { it[BACKGROUND] = enabled } }
    override suspend fun setHistoryRecording(enabled: Boolean) { store.edit { it[HISTORY] = enabled } }
    override suspend fun setLibrarySort(sort: LibrarySort) { store.edit { it[SORT] = sort.name } }
    companion object { val HISTORY = booleanPreferencesKey("history_recording"); val BACKGROUND = booleanPreferencesKey("background_playback"); val SORT = stringPreferencesKey("library_sort") }
}
