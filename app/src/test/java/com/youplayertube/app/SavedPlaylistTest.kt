package com.youplayertube.app

import androidx.lifecycle.SavedStateHandle
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.PlaylistViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class SavedPlaylistTest {
    @Before fun setup() { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    @After fun cleanup() { Dispatchers.resetMain() }
    @Test fun namesTrimWithoutChangingIdentityAndRejectEmptyOrOversizedInput() {
        assertEquals("Morning mix",SavedPlaylistRules.name("  Morning mix \n"))
        for(raw in listOf(" \n", "x".repeat(201))) assertThrows(PlaylistProblem::class.java) {SavedPlaylistRules.name(raw)}
    }
    @Test fun duplicateAppendIsIdempotentAndPreservesIntentionalOrder() {
        val current=listOf("c","a");val incoming=listOf("b","a","d","b")
        assertEquals(listOf("c","a","b","d"),SavedPlaylistRules.appended(current,incoming))
        assertEquals(current,listOf("c","a"));assertEquals(incoming,listOf("b","a","d","b"))
    }
    @Test fun capacityFailureNeverTruncatesAndLegacyReadOrderRemainsUntouched() {
        val full=(0 until 100).map(Int::toString)
        assertThrows(PlaylistProblem::class.java) {SavedPlaylistRules.appended(full,listOf("new"))}
        assertEquals(full,SavedPlaylistRules.appended(full,listOf("0","99")))
        val legacy=full+"legacy";assertEquals(legacy,SavedPlaylistRules.appended(legacy,listOf("0")))
    }
    @Test fun adjacentMovesPreserveMembershipAndRejectStaleOrEdgeRequests() {
        assertEquals(listOf("a","c","b"),SavedPlaylistRules.moved(listOf("a","b","c"),"c",-1))
        for((id,delta) in listOf("gone" to 1,"a" to -1,"c" to 1,"b" to 0))
            assertThrows(PlaylistProblem::class.java) {SavedPlaylistRules.moved(listOf("a","b","c"),id,delta)}
    }
    @Test fun pendingTargetAndDetailIdentityRestoreWithoutInventingPlaylistData() {
        val repo=Port();val saved=SavedStateHandle();val model=PlaylistViewModel(saved,repo)
        model.select("missing");model.chooseTarget(listOf("b","a","b"))
        val restored=PlaylistViewModel(saved,repo)
        assertEquals("missing",restored.state.value.selectedId);assertEquals(listOf("b","a"),restored.state.value.pendingIds)
        assertNull((restored.state.value.detail as LoadState.Ready).value)
        assertTrue(repo.saved.isEmpty())
    }
    @Test fun failedWritesKeepPendingSelectionAndSuppressConcurrentDuplicateRequests() {
        val repo=Port();repo.gate=CompletableDeferred();val model=PlaylistViewModel(SavedStateHandle(),repo)
        model.chooseTarget(listOf("a"));model.add("p");model.add("p")
        assertTrue(model.state.value.busy);assertEquals(1,repo.addCalls)
        repo.gate!!.complete(Unit)
        assertFalse(model.state.value.busy);assertEquals(listOf("a"),model.state.value.pendingIds)
        assertEquals("Disk unavailable",model.state.value.message)
    }
    @Test fun lateSuccessfulAddDoesNotDismissANewerTargetSelection() {
        val repo=Port();repo.gate=CompletableDeferred();repo.addResult=WriteResult.Saved
        val model=PlaylistViewModel(SavedStateHandle(),repo)
        model.chooseTarget(listOf("a"));model.add("first")
        model.cancelTarget();model.chooseTarget(listOf("b"))
        repo.gate!!.complete(Unit)
        assertEquals(listOf("b"),model.state.value.pendingIds);assertFalse(model.state.value.busy)
    }
    @Test fun createValidationNeverWritesBadNameAndSuccessfulCreateTrims() {
        val repo=Port();val model=PlaylistViewModel(SavedStateHandle(),repo)
        model.create(" ");assertTrue(repo.saved.isEmpty());assertNotNull(model.state.value.message)
        model.create("  Saved mix  ");assertEquals("Saved mix",repo.saved.single().name)
    }
    @Test fun databaseReadErrorsStayFailuresRatherThanEmptySuccesses() {
        val repo=Port();repo.readFailure=true
        val model=PlaylistViewModel(SavedStateHandle(),repo)
        assertTrue(model.state.value.catalog is LoadState.Failed)
    }
    private class Port : SavedPlaylistRepository {
        val saved=mutableListOf<Playlist>();var gate:CompletableDeferred<Unit>?=null;var addCalls=0;var readFailure=false;var addResult:WriteResult=WriteResult.Failed("Disk unavailable")
        override fun observePlaylists():Flow<LoadState<List<PlaylistSummary>>> = flow {
            if(readFailure)throw java.io.IOException("test read error")
            emit(LoadState.Ready(emptyList()))
        }
        override fun observePlaylist(id:String):Flow<LoadState<SavedPlaylist?>> = flowOf(LoadState.Ready(null))
        override suspend fun savePlaylist(playlist:Playlist):WriteResult {saved+=playlist;return WriteResult.Saved}
        override suspend fun addLocalPlaylistItems(id:String,mediaIds:List<String>):WriteResult {addCalls++;gate?.await();return addResult}
        override suspend fun renamePlaylist(id:String,name:String)=WriteResult.Saved
        override suspend fun movePlaylistItem(id:String,mediaId:String,delta:Int)=WriteResult.Saved
        override suspend fun removePlaylistItem(id:String,mediaId:String)=WriteResult.Saved
        override suspend fun removePlaylist(playlistId:String)=WriteResult.Saved
    }
}
