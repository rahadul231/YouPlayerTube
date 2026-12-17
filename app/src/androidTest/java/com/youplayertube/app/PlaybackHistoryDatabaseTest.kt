package com.youplayertube.app

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import androidx.datastore.preferences.core.*
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.*
import com.youplayertube.app.data.preferences.DataStorePreferencesRepository
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.*
import org.junit.Assert.*

class PlaybackHistoryDatabaseTest {
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db:YouPlayerTubeDatabase
    private lateinit var repo:RoomLibraryRepository
    private fun media(id:String)=MediaRecord(id,LocalUri("content://com.youplayertube.app.test.fixtures/$id"),id,MediaKind.AUDIO,1)
    private suspend fun page(query:HistoryQuery=HistoryQuery())=withTimeout(10000){repo.observeHistory(query).filterIsInstance<LoadState.Ready<HistoryPage>>().first().value}
    @Before fun open(){db=Room.inMemoryDatabaseBuilder(context,YouPlayerTubeDatabase::class.java).openHelperFactory(PreservingOpenHelperFactory()).build();repo=RoomLibraryRepository{db}}
    @After fun close(){db.close()}
    @Test fun legacyDuplicatesBrowseOnceAndActualReplayUpdatesOneLatestRowNewestFirst()=runBlocking {
        for(id in listOf("a","b"))repo.save(media(id))
        db.library().history(HistoryEntity("old-a","a",10,1));db.library().history(HistoryEntity("new-a","a",20,2));db.library().history(HistoryEntity("b","b",30,3))
        assertEquals(listOf("b","a"),page().items.map{it.media.id});assertEquals(2,page().totalItems)
        assertEquals(20L,repo.historyItem("a")!!.lastPlayedAt);assertEquals(3,db.library().historyCount())
        assertEquals(WriteResult.Saved,repo.recordPlayed("a",40,500));assertEquals(2,db.library().historyCount());assertEquals(listOf("a","b"),page().items.map{it.media.id})
        repeat(2){assertEquals(WriteResult.Saved,repo.recordPlayed("a",35,200))};assertEquals(40L,repo.historyItem("a")!!.lastPlayedAt);assertEquals(500L,repo.historyItem("a")!!.positionMs)
        assertEquals(2,db.library().summaryNow().history);assertEquals(media("a"),repo.find("a"))
    }
    @Test fun removeAndClearPreserveOriginalBytesGrantsLibraryPlaylistsAndBothCollections()=runBlocking {
        val name="history-preserve.wav";val control=android.net.Uri.parse("content://com.youplayertube.app.test.recovery.control");val uri=android.net.Uri.parse("content://com.youplayertube.app.test.recovery/$name")
        context.contentResolver.call(control,"create",name,null);context.contentResolver.call(control,"grant",name,null)
        context.contentResolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val before=context.contentResolver.call(control,"hash",name,null)!!.getString("hash")
        val a=media("a").copy(source=LocalUri(uri.toString()));repo.save(a);repo.save(media("b"))
        repo.savePlaylist(Playlist("history-db-list","Keep list",1));repo.addLocalPlaylistItems("history-db-list",listOf("a","b"))
        repo.favorite("a",5);repo.watchLater("a",6);repo.recordPlayed("a",10,0);repo.recordPlayed("b",20,0)
        assertEquals(WriteResult.Saved,repo.removeHistory("a"));assertEquals(listOf("b"),page().items.map{it.media.id})
        assertEquals(WriteResult.Saved,repo.clearHistory());assertEquals(0,page().totalItems);assertEquals(a,repo.find("a"));assertEquals(media("b"),repo.find("b"))
        assertEquals(listOf("a","b"),db.library().entries("history-db-list").map{it.mediaId});assertEquals(1,db.library().summaryNow().favorites);assertEquals(1,db.library().summaryNow().watchLater)
        assertEquals(before,context.contentResolver.call(control,"hash",name,null)!!.getString("hash"));assertTrue(context.contentResolver.persistedUriPermissions.any{it.uri==uri&&it.isReadPermission})
        context.contentResolver.openInputStream(uri)!!.use{assertTrue(it.read()>=0)}
    }
    @Test fun newestFirstSearchAndPagingCoverEveryEntryBeyondHundred()=runBlocking {
        db.withTransaction {repeat(205){i->val id="h${i.toString().padStart(3,'0')}";repo.save(media(id));repo.recordPlayed(id,100+i.toLong(),0)}}
        assertEquals(205,page().totalItems)
        val all=(0..4).flatMap{page(HistoryQuery(offset=it*50)).items};assertEquals((204 downTo 0).map{"h${it.toString().padStart(3,'0')}"},all.map{it.media.id})
        assertEquals("h003",page(HistoryQuery("H003")).items.single().media.id)
        repo.save(media("literal").copy(title="100%_song.wav"));repo.recordPlayed("literal",1000,0)
        assertEquals("literal",page(HistoryQuery("%_")).items.single().media.id)
        val empty=page(HistoryQuery("absent"));assertEquals(0,empty.totalMatches);assertEquals(206,empty.totalItems)
    }
    @Test fun relinkKeepsHistoryIdentityAndLibraryDeletionCascadesOnlyItsEntries()=runBlocking {
        val old=media("a");repo.save(old);repo.save(media("b"));repo.recordPlayed("a",10,300);repo.recordPlayed("b",20,0)
        val change=async(start=CoroutineStart.UNDISPATCHED){withTimeout(10000){repo.observeHistory(HistoryQuery("Relinked")).filterIsInstance<LoadState.Ready<HistoryPage>>().first{it.value.items.isNotEmpty()}}}
        val replacement=old.copy(source=LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav"),title="Relinked title",updatedAt=2)
        assertEquals(RelinkResult.Saved,repo.relinkLocal(old.source as LocalUri,replacement));assertEquals(replacement,change.await().value.items.single().media)
        assertEquals(10L,repo.historyItem("a")!!.lastPlayedAt);repo.removeMetadata("a");assertNull(repo.historyItem("a"));assertEquals(listOf("b"),page().items.map{it.media.id})
        assertEquals(WriteResult.Saved,repo.recordPlayed("a",30,0));assertNull(repo.find("a"));assertNull(repo.historyItem("a"))
    }
    @Test fun schemaV1HistorySurvivesActualDiskCloseAndReopen()=runBlocking {
        val name="history-reopen.db";context.deleteDatabase(name)
        try {
            YouPlayerTubeDatabase.open(context,name).let{disk->try{val r=RoomLibraryRepository{disk};r.save(media("a"));r.recordPlayed("a",42,1234)}finally{disk.close()}}
            YouPlayerTubeDatabase.open(context,name).let{disk->try{val r=RoomLibraryRepository{disk};assertEquals(42L,r.historyItem("a")!!.lastPlayedAt);assertEquals(1234L,r.historyItem("a")!!.positionMs);assertEquals(1,disk.openHelper.readableDatabase.version)}finally{disk.close()}}
        }finally{context.deleteDatabase(name)}
    }
    @Test fun providerReferencesStayMetadataOnlyAndCorruptHistoryDatabaseIsNeverReset()=runBlocking {
        val yt=MediaRecord("yt",YouTubeReference(YouTubeVideoId("abcdefghijk")),"Legacy external",MediaKind.VIDEO,1);repo.save(yt)
        db.library().history(HistoryEntity("legacy-yt","yt",10,null));assertEquals(WriteResult.Saved,repo.recordPlayed("yt",20,500));assertEquals(10L,repo.historyItem("yt")!!.lastPlayedAt);assertNull(repo.historyItem("yt")!!.positionMs)
        assertTrue(repo.recordPlayed("yt",-1,0) is WriteResult.Failed);assertEquals(yt,repo.find("yt"))
        val name="history-corrupt.db";context.deleteDatabase(name);val file=context.getDatabasePath(name);file.parentFile!!.mkdirs();val bytes=ByteArray(1024){42};file.writeBytes(bytes)
        val disk=YouPlayerTubeDatabase.open(context,name)
        try {val r=RoomLibraryRepository{disk};assertTrue(withTimeout(10000){r.observeHistory(HistoryQuery()).first{it !is LoadState.Loading}} is LoadState.Failed);assertTrue(r.clearHistory() is WriteResult.Failed);assertTrue(r.recordPlayed("a",1,0) is WriteResult.Failed);assertArrayEquals(bytes,file.readBytes())}
        finally{disk.close();context.deleteDatabase(name)}
    }
    @Test fun historyPreferenceDefaultsOnAndOptOutSurvivesReopenWithOldSettings()=runBlocking {
        val file=java.io.File(context.filesDir,"history-preference-test.preferences_pb");file.delete()
        suspend fun use(block:suspend (DataStorePreferencesRepository)->Unit){val job=SupervisorJob();val store=PreferenceDataStoreFactory.create(scope=CoroutineScope(Dispatchers.IO+job),produceFile={file});try{block(DataStorePreferencesRepository(store))}finally{job.cancelAndJoin()}}
        try {
            use {p->assertTrue(p.preferences.first().historyRecording);p.setLibrarySort(LibrarySort.TYPE);p.setBackgroundPlayback(true);p.setHistoryRecording(false)}
            use {p->val values=p.preferences.first();assertFalse(values.historyRecording);assertEquals(LibrarySort.TYPE,values.librarySort);assertTrue(values.backgroundPlayback)}
        }finally{file.delete()}
    }
}
