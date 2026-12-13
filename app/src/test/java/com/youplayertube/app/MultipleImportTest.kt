package com.youplayertube.app

import androidx.lifecycle.SavedStateHandle
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.AppViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class MultipleImportTest {
    private val one="content://documents/a.wav"
    private val two="content://documents/b.mp4"
    private val three="content://documents/c.flac"
    private class Access : LocalDocumentAccess {
        val held=mutableSetOf<LocalUri>();val released=mutableListOf<LocalUri>();val inspected=mutableListOf<String>()
        var gate:CompletableDeferred<Unit>?=null
        override suspend fun inspect(source:LocalUri):LocalDocument {
            inspected+=source.uri
            if(source.uri.contains("hold"))gate?.await()
            if(source.uri.contains("cancel"))throw CancellationException("stop remaining imports")
            if(source.uri.contains("bad"))throw java.io.IOException("damaged")
            return LocalDocument(source.uri.substringAfterLast('/'),if(source.uri.endsWith("mp4"))MediaKind.VIDEO else MediaKind.AUDIO,null,1200,100)
        }
        override suspend fun displayName(source:LocalUri)=source.uri.substringAfterLast('/')
        override fun retainRead(source:LocalUri)=held.add(source)
        override fun releaseRead(source:LocalUri){held.remove(source);released+=source}
    }
    private class Store : LibraryRepository by TestLibrary() {
        val records=linkedMapOf<String,MediaRecord>();var failUri:String?=null
        override suspend fun find(id:String)=records[id]
        override suspend fun findLocal(source:LocalUri)=records.values.find{it.source==source}
        override suspend fun save(record:MediaRecord):WriteResult {
            if((record.source as LocalUri).uri==failUri)return WriteResult.Failed("disk")
            records[record.id]=record;return WriteResult.Saved
        }
    }
    @Before fun before(){Dispatchers.setMain(UnconfinedTestDispatcher())}
    @After fun after(){Dispatchers.resetMain()}
    @Test fun threeFilesCompleteIndependentlyWithPerFileGrantsAndProgress()=runBlocking {
        val access=Access();val store=Store();val progress=mutableListOf<ImportProgress>()
        val batch=LocalMediaImporter(access,store).importMany(listOf(one,two,three)){progress+=it}
        assertEquals(3,batch.imported);assertEquals(0,batch.failed);assertEquals(3,store.records.size)
        assertEquals(setOf(LocalUri(one),LocalUri(two),LocalUri(three)),access.held)
        assertEquals(listOf(0,1,2,3),progress.map{it.completed});assertTrue(progress.all{it.total==3})
        assertEquals(listOf("a.wav","b.mp4","c.flac"),batch.outcomes.map{it.displayName})
        assertEquals(MediaKind.VIDEO,(batch.outcomes[1].result as ImportResult.Imported).record.kind)
    }
    @Test fun badMiddleFileIsNamedAndDoesNotDiscardOrPreventSuccesses()=runBlocking {
        val access=Access();val store=Store();val bad="content://documents/bad.mp4"
        val batch=LocalMediaImporter(access,store).importMany(listOf(one,bad,three))
        assertEquals(2,batch.imported);assertEquals(1,batch.failed);assertEquals("bad.mp4",batch.outcomes[1].displayName)
        assertTrue(batch.outcomes[1].result is ImportResult.Failed)
        assertEquals(setOf(LocalUri(one),LocalUri(three)),access.held);assertEquals(2,store.records.size)
    }
    @Test fun existingAndRepeatedSelectionsKeepOneRowAndCreationTime()=runBlocking {
        val access=Access();val store=Store();val service=LocalMediaImporter(access,store){10}
        val before=(service.import(one) as ImportResult.Imported).record
        val batch=service.importMany(listOf(one,two,one))
        assertEquals(1,batch.imported);assertEquals(1,batch.existing);assertEquals(1,batch.repeatedSelections)
        assertEquals(2,batch.outcomes.size);assertEquals(2,store.records.size);assertEquals(before.id,store.findLocal(LocalUri(one))!!.id)
        assertEquals(before.createdAt,store.findLocal(LocalUri(one))!!.createdAt)
    }
    @Test fun failedWriteReleasesOnlyThatNewGrantAndContinues()=runBlocking {
        val access=Access();val store=Store();store.failUri=two
        val batch=LocalMediaImporter(access,store).importMany(listOf(one,two,three))
        assertEquals(2,batch.imported);assertEquals(1,batch.failed)
        assertEquals(listOf(LocalUri(two)),access.released);assertEquals(setOf(LocalUri(one),LocalUri(three)),access.held)
    }
    @Test fun failedExistingRefreshKeepsItsRecordAndPermission()=runBlocking {
        val access=Access();val store=Store();val service=LocalMediaImporter(access,store)
        val before=(service.import(one) as ImportResult.Imported).record;store.failUri=one
        val batch=service.importMany(listOf(one,two))
        assertEquals(1,batch.failed);assertEquals(1,batch.imported);assertEquals(before,store.records[before.id])
        assertTrue(access.held.contains(LocalUri(one)));assertTrue(access.released.isEmpty())
    }
    @Test fun cancellationKeepsCompletedRecordsAndDoesNotAttemptRemainder()=runBlocking {
        val access=Access();val store=Store()
        try {LocalMediaImporter(access,store).importMany(listOf(one,"content://documents/cancel",three));fail("Cancellation swallowed")}
        catch(_:CancellationException){}
        assertEquals(1,store.records.size);assertEquals(setOf(LocalUri(one)),access.held);assertFalse(access.inspected.contains(three))
    }
    @Test fun viewModelReportsFailuresWithoutChangingSelectionPlayerOrPreferences() {
        val access=Access();val store=Store();val prefs=TestPreferences();prefs.state.value=AppPreferences(LibrarySort.TYPE,true)
        val model=AppViewModel(SavedStateHandle(),store,prefs,LocalMediaImporter(access,store))
        val item=MediaRecord("existing",LocalUri(one),"Existing",MediaKind.AUDIO,1)
        model.play(item);model.rememberPosition(item.id,4000);model.toggleQueueSelection(item)
        model.importDocuments(listOf(one,"content://documents/bad.mp4",three))
        assertFalse(model.state.value.importing);assertEquals(3,model.state.value.importResults.size)
        assertEquals("2 imported · 0 already in Library · 1 failed",model.state.value.importMessage)
        assertEquals(item,model.state.value.playing);assertEquals(4000L,model.state.value.playbackPosition)
        assertEquals(listOf(item.id),model.state.value.queueSelection);assertEquals(LibrarySort.TYPE,model.state.value.sort);assertTrue(model.state.value.backgroundPlayback)
    }
    @Test fun emptySelectionCancelsAndBusyBatchCannotBeReplaced() {
        val access=Access();access.gate=CompletableDeferred();val store=Store();val model=AppViewModel(SavedStateHandle(),store,TestPreferences(),LocalMediaImporter(access,store))
        val before=model.state.value;model.importDocuments(emptyList());assertEquals(before,model.state.value)
        model.importDocuments(listOf("content://documents/hold.wav",two));assertTrue(model.state.value.importing)
        model.importDocuments(listOf(three));assertFalse(access.inspected.contains(three))
        access.gate!!.complete(Unit);assertFalse(model.state.value.importing);assertEquals(2,model.state.value.importResults.size)
    }
}
