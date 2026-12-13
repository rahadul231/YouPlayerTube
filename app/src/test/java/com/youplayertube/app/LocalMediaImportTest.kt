package com.youplayertube.app

import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Test
import org.junit.Assert.*

class LocalMediaImportTest {
    private val uri = "content://documents/audio/one"
    private class Access : LocalDocumentAccess {
        var metadata = LocalDocument("Song", MediaKind.AUDIO, "audio/wav", 1200, 2400)
        var held = false; var deny = false; var unreadable = false; var releases = 0
        override suspend fun inspect(source: LocalUri): LocalDocument {
            if (unreadable) throw java.io.IOException("missing")
            return metadata
        }
        override fun retainRead(source: LocalUri): Boolean {
            if (deny) throw SecurityException("no persisted grant")
            val fresh = !held; held = true; return fresh
        }
        override fun releaseRead(source: LocalUri) { held = false; releases++ }
    }
    private class Store : LibraryRepository {
        val items = linkedMapOf<String, MediaRecord>(); var fail = false; var cancel = false
        override suspend fun find(id: String) = items[id]
        override suspend fun findLocal(source: LocalUri) = items.values.find { it.source == source }
        override suspend fun relinkLocal(expected: LocalUri, replacement: MediaRecord): RelinkResult {
            if (items.values.any { it.source == replacement.source && it.id != replacement.id }) return RelinkResult.Conflict
            if (items[replacement.id]?.source != expected) return RelinkResult.Failed
            items[replacement.id] = replacement
            return RelinkResult.Saved
        }
        override fun observe(query: LibraryQuery) = flowOf<LoadState<LibraryData>>(LoadState.Ready(LibraryData(LibrarySnapshot(), items.values.toList())))
        override suspend fun save(record: MediaRecord): WriteResult {
            if (cancel) throw CancellationException("cancelled")
            if (fail) return WriteResult.Failed("disk")
            items[record.id] = record; return WriteResult.Saved
        }
        override suspend fun removeMetadata(id: String): WriteResult { items.remove(id); return WriteResult.Saved }
    }
    @Test fun audioImportStoresMetadataOnlyAndDurableAccess() = runBlocking {
        val access = Access(); val store = Store()
        val result = LocalMediaImporter(access, store) { 10 }.import(uri) as ImportResult.Imported
        assertEquals(MediaKind.AUDIO, result.record.kind); assertEquals(LocalUri(uri), result.record.source)
        assertEquals(1200L, result.record.durationMs); assertTrue(access.held); assertEquals(1,store.items.size)
    }
    @Test fun videoImportPreservesType() = runBlocking {
        val access = Access(); access.metadata = access.metadata.copy(kind=MediaKind.VIDEO,mime="video/mp4")
        val result = LocalMediaImporter(access, Store()).import(uri) as ImportResult.Imported
        assertEquals(MediaKind.VIDEO,result.record.kind)
    }
    @Test fun sameDocumentReimportUpdatesOneEntryAndPreservesCreation() = runBlocking {
        val access = Access(); val store = Store(); var now = 10L
        val importer = LocalMediaImporter(access,store) { now }
        importer.import(uri); now = 20; access.metadata = access.metadata.copy(title="New title")
        importer.import(uri)
        assertEquals(1,store.items.size); val item = store.items.values.single()
        assertEquals(10L,item.createdAt); assertEquals(20L,item.updatedAt); assertEquals("New title",item.title)
    }
    @Test fun webAndYouTubeUrlsCannotBeImported() = runBlocking {
        val store = Store(); val importer = LocalMediaImporter(Access(), store)
        assertTrue(importer.import("https://youtube.com/watch?v=abcdefghijk") is ImportResult.Failed)
        assertTrue(importer.import("file:///sdcard/song.wav") is ImportResult.Failed)
        assertTrue(store.items.isEmpty())
    }
    @Test fun nonMediaIsRejectedBeforeGrantAcquisition() = runBlocking {
        val access = Access(); access.metadata = access.metadata.copy(kind=MediaKind.UNKNOWN)
        assertTrue(LocalMediaImporter(access,Store()).import(uri) is ImportResult.Failed); assertFalse(access.held)
    }
    @Test fun inaccessibleFileDoesNotCreateRecord() = runBlocking {
        val access = Access(); access.unreadable = true; val store = Store()
        assertTrue(LocalMediaImporter(access,store).import(uri) is ImportResult.Failed); assertTrue(store.items.isEmpty())
    }
    @Test fun nonPersistablePermissionDoesNotCreateRecord() = runBlocking {
        val access = Access(); access.deny = true; val store = Store()
        assertTrue(LocalMediaImporter(access,store).import(uri) is ImportResult.Failed); assertTrue(store.items.isEmpty())
    }
    @Test fun failedWriteReleasesOnlyNewGrant() = runBlocking {
        val access = Access(); val store = Store(); store.fail = true
        assertTrue(LocalMediaImporter(access,store).import(uri) is ImportResult.Failed)
        assertFalse(access.held); assertEquals(1,access.releases)
    }
    @Test fun failedReimportKeepsExistingRecordAndGrant() = runBlocking {
        val access = Access(); val store = Store(); val importer = LocalMediaImporter(access,store)
        importer.import(uri); val before = store.items.values.single(); store.fail = true
        importer.import(uri); assertEquals(before,store.items.values.single()); assertTrue(access.held); assertEquals(0,access.releases)
    }
    @Test fun cancellationPropagatesAndRollsBackNewGrant() = runBlocking {
        val access = Access(); val store = Store(); store.cancel = true
        try { LocalMediaImporter(access,store).import(uri); fail("Cancellation swallowed") } catch (_: CancellationException) { }
        assertFalse(access.held); assertTrue(store.items.isEmpty())
    }
    @Test fun sourceIdentityKeepsOpaqueUrisDistinct() {
        assertNotEquals(localMediaId(LocalUri(uri)),localMediaId(LocalUri(uri.uppercase().replace("CONTENT:","content:"))))
        assertEquals(localMediaId(LocalUri(uri)),localMediaId(LocalUri(uri)))
    }
    @Test fun nativeLocalPlayerCannotAcceptProviderOrRemoteRecords() {
        assertNull(localPlaybackSource(MediaRecord("yt",YouTubeReference(YouTubeVideoId("abcdefghijk")),"Reference",MediaKind.VIDEO,0)))
        assertNull(localPlaybackSource(MediaRecord("remote",AuthorizedRemote("https://example.com/video.mp4",DownloadRights.PLAYBACK_ONLY),"Remote",MediaKind.VIDEO,0,remotePersistenceConfirmed=true,rightsNote="Authorized")))
    }
}
