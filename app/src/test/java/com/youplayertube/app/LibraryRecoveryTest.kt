package com.youplayertube.app

import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Assert.*
import org.junit.Test

class LibraryRecoveryTest {
    private val first = LocalUri("content://docs/audio/one")
    private val second = LocalUri("content://docs/audio/two")
    private class Access : LocalDocumentAccess {
        val grants = mutableSetOf<LocalUri>()
        var kind = MediaKind.AUDIO
        var readable = FileAvailability.AVAILABLE
        var inspectionFailure = false
        override suspend fun inspect(source: LocalUri): LocalDocument {
            if (inspectionFailure) throw java.io.IOException()
            return LocalDocument("Same name.wav", kind,"audio/wav",2000,5000)
        }
        override suspend fun availability(source: LocalUri) = readable
        override fun retainRead(source: LocalUri) = grants.add(source)
        override fun releaseRead(source: LocalUri) { grants.remove(source) }
    }
    private class Store : LibraryRepository {
        val rows = linkedMapOf<String, MediaRecord>()
        var fail = false; var cancel = false
        override suspend fun find(id: String) = rows[id]
        override suspend fun findLocal(source: LocalUri) = rows.values.find { it.source == source }
        override fun observe(query: LibraryQuery) = flowOf<LoadState<LibraryData>>(LoadState.Ready(LibraryData(LibrarySnapshot(), rows.values.toList())))
        override suspend fun save(record: MediaRecord): WriteResult { rows[record.id]=record; return WriteResult.Saved }
        override suspend fun removeMetadata(id: String): WriteResult {
            if (fail) return WriteResult.Failed("disk")
            rows.remove(id);return WriteResult.Saved
        }
        override suspend fun relinkLocal(expected: LocalUri, replacement: MediaRecord): RelinkResult {
            if (cancel) throw CancellationException()
            if (fail || rows[replacement.id]?.source != expected) return RelinkResult.Failed
            if (rows.values.any { it.source == replacement.source && it.id != replacement.id }) return RelinkResult.Conflict
            rows[replacement.id]=replacement;return RelinkResult.Saved
        }
    }
    private fun row(id: String="one", source: LocalUri=first)=MediaRecord(id,source,"Old",MediaKind.AUDIO,10)
    @Test fun relinkPreservesIdentityCreationAndStopsOldPlaybackBeforeReleasingAccess() = runBlocking {
        val access=Access();access.grants.add(first)
        val store=Store();store.rows["one"]=row()
        val stopped=mutableListOf<String>()
        val manager=LocalLibraryManager(access,store,invalidatePlayback={ assertTrue(first in access.grants);stopped+=it }) { 30 }
        assertTrue(manager.relink("one",second.uri).changed)
        val updated=store.rows["one"]!!
        assertEquals(10L,updated.createdAt);assertEquals(30L,updated.updatedAt);assertEquals(second,updated.source)
        assertEquals(listOf("one"),stopped);assertEquals(setOf(second),access.grants)
    }
    @Test fun duplicateConflictKeepsBothEntriesAndExistingGrants() = runBlocking {
        val access=Access();access.grants.addAll(listOf(first,second))
        val store=Store();store.rows["one"]=row();store.rows["two"]=row("two",second)
        val before=store.rows.toMap()
        assertFalse(LocalLibraryManager(access,store).relink("one",second.uri).changed)
        assertEquals(before,store.rows);assertEquals(setOf(first,second),access.grants)
    }
    @Test fun failedRelinkRollsBackOnlyNewGrantAndDoesNotStopPlayback() = runBlocking {
        val access=Access();access.grants+=first;val store=Store();store.rows["one"]=row();store.fail=true
        assertFalse(LocalLibraryManager(access,store,invalidatePlayback={ fail("must not stop") }).relink("one",second.uri).changed)
        assertEquals(first,store.rows["one"]!!.source);assertEquals(setOf(first),access.grants)
    }
    @Test fun canceledRelinkPreservesEntryAndReleasesNewGrant() = runBlocking {
        val access=Access();val store=Store();store.rows["one"]=row();store.cancel=true
        try { LocalLibraryManager(access,store).relink("one",second.uri);fail("cancel") } catch (_: CancellationException) { }
        assertEquals(first,store.rows["one"]!!.source);assertFalse(second in access.grants)
    }
    @Test fun typeMismatchAndDamagedFileKeepEntryBeforeAcquiringGrant() = runBlocking {
        val access=Access();val store=Store();store.rows["one"]=row();access.kind=MediaKind.VIDEO
        assertFalse(LocalLibraryManager(access,store).relink("one",second.uri).changed);assertTrue(access.grants.isEmpty())
        access.inspectionFailure=true
        assertFalse(LocalLibraryManager(access,store).relink("one",second.uri).changed);assertEquals(row(),store.rows["one"])
    }
    @Test fun metadataRemovalStopsOnlyAfterSuccessfulWrite() = runBlocking {
        val access=Access();access.grants+=first;val store=Store();store.rows["one"]=row();var stops=0
        val manager=LocalLibraryManager(access,store,invalidatePlayback={ stops++ })
        store.fail=true;assertFalse(manager.remove("one").changed);assertEquals(0,stops);assertTrue(first in access.grants)
        store.fail=false;assertTrue(manager.remove("one").changed);assertEquals(1,stops);assertTrue(store.rows.isEmpty());assertTrue(access.grants.isEmpty())
    }
    @Test fun reimportAfterRelinkUsesRetainedIdAndOldUriCanBeImportedAgain() = runBlocking {
        val access=Access();val store=Store();val importer=LocalMediaImporter(access,store)
        val original=(importer.import(first.uri) as ImportResult.Imported).record
        assertTrue(LocalLibraryManager(access,store).relink(original.id,second.uri).changed)
        val same=importer.import(second.uri) as ImportResult.Imported
        assertTrue(same.alreadyInLibrary);assertEquals(original.id,same.record.id);assertEquals(1,store.rows.size)
        val old=importer.import(first.uri) as ImportResult.Imported
        assertNotEquals(original.id,old.record.id);assertEquals(2,store.rows.size)
    }
    @Test fun sameFilenameDifferentUrisRemainSeparate() = runBlocking {
        val store=Store();val importer=LocalMediaImporter(Access(),store)
        importer.import(first.uri);importer.import(second.uri);assertEquals(2,store.rows.size)
    }
    @Test fun accessStatesNeverRemoveRecords() = runBlocking {
        val access=Access();val store=Store();store.rows["one"]=row();val manager=LocalLibraryManager(access,store)
        for (state in FileAvailability.entries) { access.readable=state;assertEquals(state,manager.availability(row()));assertEquals(row(),store.rows["one"]) }
    }
}
