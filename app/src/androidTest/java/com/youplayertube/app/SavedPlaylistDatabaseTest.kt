package com.youplayertube.app

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.*
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.*
import org.junit.Assert.*

class SavedPlaylistDatabaseTest {
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db:YouPlayerTubeDatabase
    private lateinit var repo:RoomLibraryRepository
    private fun item(id:String)=MediaRecord(id,LocalUri("content://com.youplayertube.app.test.fixtures/$id"),id,MediaKind.AUDIO,1)
    @Before fun open(){db=Room.inMemoryDatabaseBuilder(context,YouPlayerTubeDatabase::class.java).openHelperFactory(PreservingOpenHelperFactory()).build();repo=RoomLibraryRepository{db}}
    @After fun close(){db.close()}
    private suspend fun detail()=withTimeout(10000) {repo.observePlaylist("p").filterIsInstance<LoadState.Ready<SavedPlaylist?>>().first().value!!}
    @Test fun editingAndDeletingOnlyPlaylistMetadataPreservesLibraryAndOriginalBytes()=runBlocking {
        val file=java.io.File(context.cacheDir,"playlist-original.txt");file.writeText("original media bytes")
        try {
            listOf("a","b","c").forEach {repo.save(item(it))}
            repo.savePlaylist(Playlist("p","Original",4));repo.addLocalPlaylistItems("p",listOf("c","a","b","a"))
            assertEquals(listOf("c","a","b"),detail().items.map{it.id})
            repo.renamePlaylist("p","  Renamed  ");assertEquals(Playlist("p","Renamed",4),detail().playlist)
            repo.movePlaylistItem("p","b",-1);assertEquals(listOf("c","b","a"),detail().items.map{it.id})
            repo.removePlaylistItem("p","b");assertEquals(listOf("c","a"),detail().items.map{it.id})
            assertNotNull(repo.find("b"));repo.removePlaylist("p")
            assertNull(repo.observePlaylist("p").filterIsInstance<LoadState.Ready<SavedPlaylist?>>().first().value)
            assertEquals(3,db.library().all().size);assertEquals("original media bytes",file.readText())
        } finally {file.delete()}
    }
    @Test fun libraryCascadeGapsAndLegacyAppendNeverCollideOrLoseSurvivors()=runBlocking {
        listOf("a","b","c","d").forEach{repo.save(item(it))};repo.savePlaylist(Playlist("p","Gap",1))
        repo.addLocalPlaylistItems("p",listOf("a","b","c"));repo.removeMetadata("b")
        assertEquals(listOf(0,2),db.library().entries("p").map{it.position})
        assertEquals(WriteResult.Saved,repo.addToPlaylist("p","d"))
        assertEquals(listOf("a","c","d"),detail().items.map{it.id})
        repo.addLocalPlaylistItems("p",listOf("a"));assertEquals(listOf(0,1,2),db.library().entries("p").map{it.position})
        assertNull(repo.find("b"));assertNotNull(repo.find("c"))
    }
    @Test fun staleMissingAndProviderAdditionsAreAtomicAndCannotResurrectDeletedPlaylists()=runBlocking {
        repo.save(item("a"));repo.save(item("b"));repo.savePlaylist(Playlist("p","Safe",1));repo.addLocalPlaylistItems("p",listOf("a"))
        repo.save(MediaRecord("yt",YouTubeReference(YouTubeVideoId("abcdefghijk")),"External",MediaKind.VIDEO,1))
        for(ids in listOf(listOf("b","missing"),listOf("b","yt")))assertTrue(repo.addLocalPlaylistItems("p",ids) is WriteResult.Failed)
        assertEquals(listOf("a"),detail().items.map{it.id})
        assertTrue(repo.movePlaylistItem("p","missing",-1) is WriteResult.Failed)
        repo.removePlaylist("p");assertTrue(repo.renamePlaylist("p","Resurrected") is WriteResult.Failed)
        assertTrue(repo.addLocalPlaylistItems("p",listOf("a")) is WriteResult.Failed);assertNull(db.library().playlist("p"))
    }
    @Test fun reactiveDetailFollowsLibraryMetadataAndMembershipRemoval()=runBlocking {
        repo.save(item("a"));repo.savePlaylist(Playlist("p","Reactive",1));repo.addLocalPlaylistItems("p",listOf("a"))
        val update=async(start=CoroutineStart.UNDISPATCHED) {withTimeout(10000){repo.observePlaylist("p").filterIsInstance<LoadState.Ready<SavedPlaylist?>>().first{it.value?.items?.firstOrNull()?.title=="Updated"}}}
        repo.save(item("a").copy(title="Updated"));assertEquals("a",update.await().value!!.items.single().id)
        val removed=async(start=CoroutineStart.UNDISPATCHED){withTimeout(10000){repo.observePlaylist("p").filterIsInstance<LoadState.Ready<SavedPlaylist?>>().first{it.value?.items?.isEmpty()==true}}}
        repo.removeMetadata("a");assertTrue(removed.await().value!!.items.isEmpty())
    }
    @Test fun onDiskV1DefinitionSurvivesReopenAndRetainsNamesOrderAndIdentity()=runBlocking {
        val name="saved-playlist-reopen.db";context.deleteDatabase(name)
        try {
            YouPlayerTubeDatabase.open(context,name).let {disk->try {
                val r=RoomLibraryRepository{disk};r.save(item("a"));r.save(item("b"));r.savePlaylist(Playlist("p","Disk",7));r.addLocalPlaylistItems("p",listOf("a","b"));r.movePlaylistItem("p","b",-1);r.renamePlaylist("p","Restored")
            } finally{disk.close()}}
            YouPlayerTubeDatabase.open(context,name).let {disk->try {
                val r=RoomLibraryRepository{disk};val value=r.observePlaylist("p").filterIsInstance<LoadState.Ready<SavedPlaylist?>>().first().value!!
                assertEquals(Playlist("p","Restored",7),value.playlist);assertEquals(listOf("b","a"),value.items.map{it.id});assertEquals(1,disk.openHelper.readableDatabase.version)
            } finally{disk.close()}}
        } finally {context.deleteDatabase(name)}
    }
    @Test fun oversizedAdditionFailsWithoutPartialMembershipOrDataLoss()=runBlocking {
        val ids=(0..100).map{it.toString()};ids.forEach{repo.save(item(it))};repo.savePlaylist(Playlist("p","Bounded",1))
        assertEquals(WriteResult.Saved,repo.addLocalPlaylistItems("p",ids.take(100)))
        assertTrue(repo.addLocalPlaylistItems("p",listOf(ids.last())) is WriteResult.Failed)
        assertEquals(ids.take(100),detail().items.map{it.id});assertEquals(101,db.library().all().size)
    }
    @Test fun corruptDatabaseIsAnExplicitPlaylistFailureAndIsNotReset()=runBlocking {
        val name="playlist-corrupt.db";context.deleteDatabase(name);val file=context.getDatabasePath(name);file.parentFile!!.mkdirs();val bytes=ByteArray(1024){42};file.writeBytes(bytes)
        val disk=YouPlayerTubeDatabase.open(context,name)
        try {val r=RoomLibraryRepository{disk};assertTrue(withTimeout(10000){r.observePlaylists().first{it !is LoadState.Loading}} is LoadState.Failed);assertArrayEquals(bytes,file.readBytes())}
        finally {disk.close();context.deleteDatabase(name)}
    }
}
