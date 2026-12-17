package com.youplayertube.app

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.PlaybackHistoryViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class PlaybackHistoryTest {
    private val stores=mutableListOf<ViewModelStore>()
    @Before fun setup(){Dispatchers.setMain(UnconfinedTestDispatcher())}
    @After fun cleanup(){stores.forEach{it.clear()};Dispatchers.resetMain()}
    private fun media(i:Int)=MediaRecord("h$i",LocalUri("content://documents/history/$i"),"Title ${i.toString().padStart(3,'0')}",MediaKind.AUDIO,i.toLong())
    private class Port : PlaybackHistoryRepository {
        val rows=MutableStateFlow<Map<String,PlayedItem>>(emptyMap())
        var readFailure=false;var writeFailure=false;var gate:CompletableDeferred<Unit>?=null
        var records=0;var clears=0;val cancelled=mutableListOf<String>()
        override fun observeHistory(query:HistoryQuery):Flow<LoadState<HistoryPage>> = flow {
            try {
                if(readFailure)throw java.io.IOException("read fixture")
                if(query.text=="slow")delay(1000)
                emitAll(rows.map {all->
                    val filtered=all.values.filter{it.media.title.contains(query.text,true)}.sortedWith(compareByDescending<PlayedItem>{it.lastPlayedAt}.thenBy{it.media.id})
                    LoadState.Ready(HistoryPage(filtered.drop(query.offset).take(query.limit),filtered.size,all.size))
                })
            }finally{cancelled+=query.text}
        }
        override suspend fun historyItem(mediaId:String)=rows.value[mediaId]
        override suspend fun recordPlayed(mediaId:String,playedAt:Long,positionMs:Long):WriteResult {
            records++;gate?.await();if(writeFailure)return WriteResult.Failed("Storage unavailable")
            val record=MediaRecord(mediaId,LocalUri("content://documents/$mediaId"),mediaId,MediaKind.AUDIO,0)
            rows.value=rows.value+(mediaId to PlayedItem(record,playedAt,positionMs));return WriteResult.Saved
        }
        override suspend fun removeHistory(mediaId:String):WriteResult {
            if(writeFailure)return WriteResult.Failed("Storage unavailable")
            rows.value=rows.value-mediaId;return WriteResult.Saved
        }
        override suspend fun clearHistory():WriteResult {
            clears++;if(writeFailure)return WriteResult.Failed("Storage unavailable")
            rows.value=emptyMap();return WriteResult.Saved
        }
    }
    private fun model(port:Port,recorder:PlaybackHistoryRecorder,saved:SavedStateHandle=SavedStateHandle())=
        PlaybackHistoryViewModel(saved,port,recorder).also{stores+=ViewModelStore().apply{put("history",it)}}
    private fun page(m:PlaybackHistoryViewModel)=(m.state.value.data as LoadState.Ready).value
    @Test fun recordsActualPlayEdgesNotOpeningProgressOrUnsupportedReferences()=runTest {
        val p=Port();var clock=100L;val r=PlaybackHistoryRecorder(p,TestPreferences(),backgroundScope){clock++}
        r.onPlayback(media(0),false,1,0);runCurrent();assertEquals(0,p.records)
        val external=MediaRecord("yt",YouTubeReference(YouTubeVideoId("abcdefghijk")),"External",MediaKind.VIDEO,0)
        r.onPlayback(external,true,1,0);r.onPlayback(media(0).copy(kind=MediaKind.UNKNOWN),true,1,0);runCurrent();assertEquals(0,p.records)
        r.onPlayback(media(0),true,1,300);runCurrent();assertEquals(1,p.records)
        repeat(20){r.onPlayback(media(0),true,1,400+it.toLong())};runCurrent();assertEquals(1,p.records)
        r.onPlayback(media(0),false,1,800);r.onPlayback(media(0),true,1,800);runCurrent()
        assertEquals(2,p.records);assertEquals(1,p.rows.value.size);assertEquals(800L,p.rows.value["h0"]!!.positionMs)
        r.onPlayback(media(1),true,2,0);r.onPlayback(media(0),true,3,0);runCurrent()
        assertEquals(4,p.records);assertEquals(2,p.rows.value.size);assertTrue(p.rows.value["h0"]!!.lastPlayedAt>p.rows.value["h1"]!!.lastPlayedAt)
    }
    @Test fun disabledRecordingKeepsHistoryAndEnablingAppliesToNextActualResume()=runTest {
        val p=Port();val prefs=TestPreferences();val r=PlaybackHistoryRecorder(p,prefs,backgroundScope)
        r.onPlayback(media(0),true,1,0);runCurrent();assertEquals(1,p.records)
        val disable=async{r.setRecording(false)};runCurrent();assertEquals(WriteResult.Saved,disable.await())
        r.onPlayback(media(1),true,2,0);runCurrent();assertEquals(1,p.records);assertEquals(setOf("h0"),p.rows.value.keys)
        val enable=async{r.setRecording(true)};runCurrent();enable.await()
        r.onPlayback(media(1),true,2,500);runCurrent();assertEquals(1,p.records)
        r.onPlayback(media(1),false,2,500);r.onPlayback(media(1),true,2,500);runCurrent();assertEquals(2,p.records)
    }
    @Test fun queuedWriteFinishesBeforeClearAndSteadyPlaybackDoesNotRecreateClearedEntry()=runTest {
        val p=Port();p.gate=CompletableDeferred();val r=PlaybackHistoryRecorder(p,TestPreferences(),backgroundScope)
        r.onPlayback(media(0),true,1,0);runCurrent()
        val clear=async{r.clear()};runCurrent();assertFalse(clear.isCompleted);assertEquals(0,p.clears)
        p.gate!!.complete(Unit);runCurrent();assertEquals(WriteResult.Saved,clear.await());assertTrue(p.rows.value.isEmpty())
        repeat(10){r.onPlayback(media(0),true,1,it.toLong())};runCurrent();assertTrue(p.rows.value.isEmpty())
        r.onPlayback(media(0),false,1,10);r.onPlayback(media(0),true,1,10);runCurrent();assertEquals(setOf("h0"),p.rows.value.keys)
    }
    @Test fun individualRemovalIsOrderedAfterEarlierWritesWithoutDiscardingOtherItems()=runTest {
        val p=Port();p.gate=CompletableDeferred();val r=PlaybackHistoryRecorder(p,TestPreferences(),backgroundScope)
        r.onPlayback(media(0),true,1,0);r.onPlayback(media(1),true,2,0);val remove=async{r.remove("h0")};runCurrent()
        p.gate!!.complete(Unit);runCurrent();assertEquals(WriteResult.Saved,remove.await());assertEquals(setOf("h1"),p.rows.value.keys)
    }
    @Test fun preferenceReadFailureFailsClosedAndStorageErrorsDoNotKillFutureRecording()=runTest {
        val p=Port();val failed=object:PreferencesRepository {
            override val preferences=flow<AppPreferences>{throw java.io.IOException("read fixture")}
            override suspend fun setBackgroundPlayback(enabled:Boolean){}
            override suspend fun setHistoryRecording(enabled:Boolean){}
            override suspend fun setLibrarySort(sort:LibrarySort){}
        }
        val closed=PlaybackHistoryRecorder(p,failed,backgroundScope);closed.onPlayback(media(0),true,1,0);runCurrent()
        assertEquals(0,p.records);assertNotNull(closed.warning.value)
        val prefs=TestPreferences();val r=PlaybackHistoryRecorder(p,prefs,backgroundScope);p.writeFailure=true
        r.onPlayback(media(0),true,1,0);runCurrent();assertTrue(p.rows.value.isEmpty());assertEquals("Storage unavailable",r.warning.value)
        p.writeFailure=false;r.onPlayback(media(1),true,2,0);runCurrent();assertEquals(setOf("h1"),p.rows.value.keys);assertNull(r.warning.value)
        prefs.failWrite=true;val set=async{r.setRecording(false)};runCurrent();assertTrue(set.await() is WriteResult.Failed);assertTrue(prefs.state.value.historyRecording)
    }
    @Test fun browsePastHundredSearchRestoreAndReopenKeepLatestOrdering()=runTest {
        val p=Port();p.rows.value=(0 until 205).associate{i->media(i).let{it.id to PlayedItem(it,1000+i.toLong(),0)}}
        val r=PlaybackHistoryRecorder(p,TestPreferences(),backgroundScope);val saved=SavedStateHandle();val m=model(p,r,saved)
        m.open();runCurrent();assertEquals("h204",page(m).items.first().media.id)
        repeat(2){m.nextPage();runCurrent()};assertEquals(2,m.state.value.page);assertEquals("h104",page(m).items.first().media.id)
        m.search("Title 003");advanceTimeBy(251);runCurrent();assertEquals("h3",page(m).items.single().media.id)
        val restored=model(p,r,saved);runCurrent();assertTrue(restored.state.value.open);assertEquals("Title 003",restored.state.value.search)
        assertEquals("h3",page(restored).items.single().media.id)
        restored.close();restored.open();runCurrent();assertTrue(restored.state.value.data is LoadState.Ready)
    }
    @Test fun staleSearchIsCancelledAndReadErrorsNeverBecomeEmptySuccess()=runTest {
        val p=Port();p.rows.value=mapOf("h1" to PlayedItem(media(1),1,0));val r=PlaybackHistoryRecorder(p,TestPreferences(),backgroundScope);val m=model(p,r)
        m.open();runCurrent();m.search("slow");advanceTimeBy(251);runCurrent();m.search("Title 001");advanceTimeBy(251);runCurrent()
        assertTrue("slow" in p.cancelled);assertEquals("h1",page(m).items.single().media.id)
        p.readFailure=true;m.retry();runCurrent();assertTrue(m.state.value.data is LoadState.Failed)
        p.readFailure=false;m.retry();runCurrent();assertEquals(1,page(m).totalItems)
        p.rows.value=emptyMap();var launched=false;m.play("h1"){launched=true};runCurrent();assertFalse(launched);assertNotNull(m.state.value.message)
    }
    @Test fun historyEditsHaveConfirmationAndSurfaceFailuresWithoutFalseSuccess()=runTest {
        val p=Port();p.rows.value=mapOf("h1" to PlayedItem(media(1),1,0));val r=PlaybackHistoryRecorder(p,TestPreferences(),backgroundScope);val m=model(p,r)
        m.open();runCurrent();m.requestClear();assertTrue(m.state.value.confirmClear);m.dismissClear();assertFalse(m.state.value.confirmClear)
        p.writeFailure=true;m.clear();runCurrent();assertEquals(1,p.rows.value.size);assertEquals("Storage unavailable",m.state.value.message)
        p.writeFailure=false;m.remove("h1");runCurrent();assertTrue(p.rows.value.isEmpty());assertTrue(m.state.value.message!!.startsWith("Removed from history"))
    }
}
