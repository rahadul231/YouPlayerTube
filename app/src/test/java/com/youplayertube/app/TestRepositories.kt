package com.youplayertube.app
import com.youplayertube.app.domain.*
import kotlinx.coroutines.flow.*
class TestLibrary : LibraryRepository {
    override suspend fun find(id: String): MediaRecord? = (data.value as? LoadState.Ready)?.value?.items?.find { it.id == id }
    override suspend fun findLocal(source: LocalUri) = (data.value as? LoadState.Ready)?.value?.items?.find { it.source == source }
    override suspend fun relinkLocal(expected: LocalUri, replacement: MediaRecord) = RelinkResult.Failed
    val data = MutableStateFlow<LoadState<LibraryData>>(LoadState.Ready(LibraryData(LibrarySnapshot(), emptyList())))
    var lastQuery: LibraryQuery? = null
    override fun observe(query: LibraryQuery): Flow<LoadState<LibraryData>> { lastQuery = query; return data }
    override suspend fun save(record: MediaRecord) = WriteResult.Saved
    override suspend fun removeMetadata(id: String) = WriteResult.Saved
}
class TestPreferences : PreferencesRepository {
    val state = MutableStateFlow(AppPreferences())
    var failWrite = false
    override val preferences: Flow<AppPreferences> get() = state
    override suspend fun setBackgroundPlayback(enabled: Boolean) { if (failWrite) throw java.io.IOException("disk full"); state.value = state.value.copy(backgroundPlayback = enabled) }
    override suspend fun setHistoryRecording(enabled: Boolean) { if(failWrite)throw java.io.IOException("disk full");state.value=state.value.copy(historyRecording=enabled) }
    override suspend fun setLibrarySort(sort: LibrarySort) {
        if (failWrite) throw java.io.IOException("disk full")
        state.value = state.value.copy(librarySort = sort)
    }
}
