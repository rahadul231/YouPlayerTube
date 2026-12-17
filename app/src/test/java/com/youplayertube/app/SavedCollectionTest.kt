package com.youplayertube.app

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.SavedCollectionViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class SavedCollectionTest {
    private val stores=mutableListOf<ViewModelStore>()
    @Before fun setup(){Dispatchers.setMain(UnconfinedTestDispatcher())}
    @After fun cleanup(){stores.forEach {it.clear()};Dispatchers.resetMain()}
    private fun item(i:Int)=MediaRecord("c$i",LocalUri("content://documents/collection/$i"),"Item ${i.toString().padStart(3,'0')}.wav",MediaKind.AUDIO,i.toLong())
    private fun model(repo:Port,handle:SavedStateHandle=SavedStateHandle(),prefs:TestPreferences=TestPreferences())=
        SavedCollectionViewModel(handle,repo,prefs).also {stores+=ViewModelStore().apply {put("collections",it)}}
    private fun page(model:SavedCollectionViewModel)=(model.state.value.data as LoadState.Ready).value
    private class Port(count:Int):SavedCollectionRepository {
        val rows=MutableStateFlow((0 until count).map {i->MediaRecord("c$i",LocalUri("content://documents/collection/$i"),"Item ${i.toString().padStart(3,'0')}.wav",MediaKind.AUDIO,i.toLong())})
        val members=MutableStateFlow(mapOf(SavedCollectionKind.FAVORITES to rows.value.map{it.id}.toSet(),SavedCollectionKind.WATCH_LATER to emptySet()))
        val queries=mutableListOf<LibraryQuery>();val cancelled=mutableListOf<String>()
        var readFailure=false;var resolveFailure=false;var writeResult:WriteResult=WriteResult.Saved
        var gate:CompletableDeferred<Unit>?=null;var writes=0
        override fun observeCollection(kind:SavedCollectionKind,query:LibraryQuery):Flow<LoadState<SavedCollectionPage>> = flow {
            queries+=query
            try {
                if(query.text=="slow")delay(1000)
                if(readFailure)throw java.io.IOException("fixture read failure")
                emitAll(combine(rows,members){all,groups->
                    val allMembers=all.filter{it.id in groups.getValue(kind)}
                    val filtered=allMembers.filter{it.title.contains(query.text,true)}
                    val sorted=if(query.sort==LibrarySort.DATE)filtered.sortedByDescending{it.createdAt} else filtered.sortedBy{it.title}
                    LoadState.Ready(SavedCollectionPage(sorted.drop(query.offset).take(query.limit),filtered.size,allMembers.size)) as LoadState<SavedCollectionPage>
                })
            } finally {cancelled+=query.text}
        }
        override suspend fun resolveMembers(kind:SavedCollectionKind,mediaIds:List<String>):List<MediaRecord> {
            if(resolveFailure)throw java.io.IOException("fixture resolve failure")
            return mediaIds.mapNotNull {id->rows.value.find{it.id==id&&id in members.value.getValue(kind)}}
        }
        override suspend fun setLocalMembership(kind:SavedCollectionKind,mediaId:String,present:Boolean,addedAt:Long):WriteResult {
            writes++;gate?.await()
            if(writeResult==WriteResult.Saved)members.value=members.value+(kind to members.value.getValue(kind).let {if(present)it+mediaId else it-mediaId})
            return writeResult
        }
    }
    @Test fun boundedBrowsingSearchAndSavedTaskKeepSelectionsBeyondFirstHundred()=runTest {
        val repo=Port(151);val prefs=TestPreferences();prefs.state.value=AppPreferences(LibrarySort.NAME)
        val handle=SavedStateHandle();val m=model(repo,handle,prefs);m.open(SavedCollectionKind.FAVORITES);runCurrent()
        m.toggleSelection(item(0));repeat(2){m.nextPage();runCurrent()}
        assertEquals(100,repo.queries.last().offset);assertEquals(50,page(m).items.size)
        m.toggleSelection(item(120));m.search("Item 120");advanceTimeBy(251);runCurrent()
        assertEquals(listOf("c0","c120"),m.state.value.selection);assertEquals("c120",page(m).items.single().id)
        val restored=model(repo,handle,prefs);runCurrent()
        assertEquals(SavedCollectionKind.FAVORITES,restored.state.value.kind);assertEquals("Item 120",restored.state.value.search)
        assertEquals(listOf("c0","c120"),restored.state.value.selection)
        restored.search("");advanceTimeBy(251);runCurrent();assertEquals(151,page(restored).totalMatches)
    }
    @Test fun categoryWindowsAreIndependentAndSortChangesResetPagesWithoutLosingSelection()=runTest {
        val repo=Port(151);val prefs=TestPreferences();val m=model(repo,prefs=prefs)
        m.open(SavedCollectionKind.FAVORITES);m.nextPage();runCurrent();m.toggleSelection(item(140))
        m.open(SavedCollectionKind.WATCH_LATER);runCurrent();assertTrue(page(m).items.isEmpty());assertTrue(m.state.value.selection.isEmpty())
        m.open(SavedCollectionKind.FAVORITES);runCurrent();assertEquals(1,m.state.value.page);assertEquals(listOf("c140"),m.state.value.selection)
        prefs.state.value=AppPreferences(LibrarySort.NAME);runCurrent();assertEquals(0,m.state.value.page);assertEquals(listOf("c140"),m.state.value.selection)
    }
    @Test fun rapidSearchCancelsObsoleteReadAndDoesNotShowOldResults()=runTest {
        val repo=Port(125);val m=model(repo);m.open(SavedCollectionKind.FAVORITES)
        m.search("s");advanceTimeBy(100);m.search("slow");advanceTimeBy(251);runCurrent()
        m.search("Item 124");advanceTimeBy(251);runCurrent()
        assertTrue("slow" in repo.cancelled);assertFalse(repo.queries.any{it.text=="s"})
        advanceTimeBy(1500);runCurrent();assertEquals("c124",page(m).items.single().id)
        m.search("absent");advanceTimeBy(251);runCurrent();assertEquals(0,page(m).totalMatches);assertEquals(125,page(m).totalItems)
    }
    @Test fun failedAndConcurrentWritesKeepMembershipAndDoNotReportSuccess()=runTest {
        val repo=Port(2);repo.gate=CompletableDeferred();repo.writeResult=WriteResult.Failed("Storage unavailable")
        val m=model(repo);m.open(SavedCollectionKind.FAVORITES);m.toggleSelection(item(0))
        m.setMembership(SavedCollectionKind.FAVORITES,item(0),false);m.setMembership(SavedCollectionKind.FAVORITES,item(0),false)
        assertTrue(m.state.value.busy);assertEquals(1,repo.writes)
        repo.gate!!.complete(Unit);runCurrent();assertEquals("Storage unavailable",m.state.value.message)
        assertTrue("c0" in repo.members.value.getValue(SavedCollectionKind.FAVORITES));assertEquals(listOf("c0"),m.state.value.selection)
    }
    @Test fun lateWriteCannotClearNewCategorySelectionOrCloseItsBrowser()=runTest {
        val repo=Port(2);repo.members.value=repo.members.value+(SavedCollectionKind.WATCH_LATER to setOf("c1"))
        val m=model(repo);m.open(SavedCollectionKind.FAVORITES);m.toggleSelection(item(0));repo.gate=CompletableDeferred()
        m.setMembership(SavedCollectionKind.FAVORITES,item(0),false)
        m.open(SavedCollectionKind.WATCH_LATER);m.toggleSelection(item(1));repo.gate!!.complete(Unit);runCurrent()
        assertEquals(SavedCollectionKind.WATCH_LATER,m.state.value.kind);assertEquals(listOf("c1"),m.state.value.selection)
        assertEquals(2,repo.rows.value.size);assertTrue(m.state.value.message!!.contains("Library, original file and current queue are kept"))
    }
    @Test fun removedMembershipAndLibraryRowsArePrunedBeforeQueueLaunch()=runTest {
        val repo=Port(3);val m=model(repo);m.open(SavedCollectionKind.FAVORITES)
        listOf(2,0,1).forEach{m.toggleSelection(item(it))};repo.rows.value=repo.rows.value.filterNot{it.id=="c0"};runCurrent()
        repo.members.value=repo.members.value+(SavedCollectionKind.FAVORITES to setOf("c1"));runCurrent()
        var queue:List<String>?=null;m.playSelection{queue=it};runCurrent();assertEquals(listOf("c1"),queue)
        assertEquals(listOf("c1"),m.state.value.selection)
        // Playing Watch Later is not a membership mutation or a history write.
        m.setMembership(SavedCollectionKind.WATCH_LATER,item(1),true);m.open(SavedCollectionKind.WATCH_LATER);runCurrent()
        val writes=repo.writes;m.play(listOf("c1")){queue=it};runCurrent();assertEquals(writes,repo.writes);assertEquals(setOf("c1"),repo.members.value.getValue(SavedCollectionKind.WATCH_LATER))
    }
    @Test fun storageFailuresNeverBecomeEmptySuccessOrLaunchPlaybackAndRetryRecovers()=runTest {
        val repo=Port(2);repo.readFailure=true;val m=model(repo);m.open(SavedCollectionKind.FAVORITES);runCurrent()
        assertTrue(m.state.value.data is LoadState.Failed);repo.readFailure=false;m.retry();runCurrent();assertEquals(2,page(m).totalItems)
        repo.resolveFailure=true;var launched=false;m.play(listOf("c0")){launched=true};runCurrent()
        assertFalse(launched);assertNotNull(m.state.value.message);assertEquals(2,repo.rows.value.size)
    }
    @Test fun selectionLimitDoesNotLimitStoredCollectionAndExternalSourcesCannotBeQueued()=runTest {
        val repo=Port(125);val m=model(repo);m.open(SavedCollectionKind.FAVORITES)
        repeat(101){m.toggleSelection(item(it))};assertEquals(100,m.state.value.selection.size)
        assertEquals(125,page(m).totalItems);assertNotNull(m.state.value.message)
        val external=MediaRecord("yt",YouTubeReference(YouTubeVideoId("abcdefghijk")),"External",MediaKind.VIDEO,1)
        m.clearSelection();m.toggleSelection(external);assertTrue(m.state.value.selection.isEmpty())
        repo.rows.value=repo.rows.value+external;repo.members.value=repo.members.value+(SavedCollectionKind.FAVORITES to setOf("yt"));runCurrent()
        var launched=false;m.play(listOf("yt")){launched=true};assertFalse(launched);assertTrue(m.state.value.message!!.contains("cannot play locally"))
    }
    @Test fun reopeningTheAlreadyReadyCollectionDoesNotRemainLoading()=runTest {
        val repo=Port(2);val m=model(repo);m.open(SavedCollectionKind.FAVORITES);runCurrent()
        assertEquals(2,page(m).totalItems)
        m.open(SavedCollectionKind.FAVORITES);runCurrent()
        assertTrue("Idempotent open must retain or refresh ready data",m.state.value.data is LoadState.Ready)
        m.close();m.open(SavedCollectionKind.FAVORITES);runCurrent()
        assertTrue("Conflated close/reopen must complete loading",m.state.value.data is LoadState.Ready)
    }
    @Test fun conflatedCloseReopenAndSearchRoundTripCannotLeaveLoadingWithoutANewRead()=runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val repo=Port(2);val m=model(repo);m.open(SavedCollectionKind.FAVORITES);runCurrent()
        assertEquals(2,page(m).totalItems)
        // No scheduler turn between these actions: the null window is conflated.
        m.close();m.open(SavedCollectionKind.FAVORITES);runCurrent()
        assertEquals(2,page(m).totalItems)
        m.search("Item 001");advanceTimeBy(251);runCurrent()
        assertEquals("c1",page(m).items.single().id)
        // Returning to the last delivered query must not suppress the new read.
        m.search("absent");m.search("Item 001");advanceTimeBy(251);runCurrent()
        assertEquals("c1",page(m).items.single().id)
        assertEquals("Item 001",m.state.value.search)
    }
    @Test fun reopeningAfterFailedObservationRestartsReadsForTheNewCategory()=runTest {
        val repo=Port(3);repo.readFailure=true;val m=model(repo);m.open(SavedCollectionKind.FAVORITES);runCurrent()
        assertTrue(m.state.value.data is LoadState.Failed)
        repo.readFailure=false;m.close();m.open(SavedCollectionKind.WATCH_LATER);runCurrent()
        assertTrue(m.state.value.data is LoadState.Ready);assertEquals(0,page(m).totalItems)
        m.open(SavedCollectionKind.FAVORITES);runCurrent();assertEquals(3,page(m).totalItems)
    }
}
