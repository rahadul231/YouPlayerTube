package com.youplayertube.app

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.*
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.*
import org.junit.Assert.*

class SavedCollectionDatabaseTest {
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db:YouPlayerTubeDatabase
    private lateinit var repo:RoomLibraryRepository
    private val favorites=SavedCollectionKind.FAVORITES
    private val later=SavedCollectionKind.WATCH_LATER
    private fun item(id:String,time:Long=1)=MediaRecord(id,LocalUri("content://com.youplayertube.app.test.fixtures/$id"),id,MediaKind.AUDIO,time)
    @Before fun open(){db=Room.inMemoryDatabaseBuilder(context,YouPlayerTubeDatabase::class.java).openHelperFactory(PreservingOpenHelperFactory()).build();repo=RoomLibraryRepository{db}}
    @After fun close(){db.close()}
    private suspend fun page(kind:SavedCollectionKind,query:LibraryQuery=LibraryQuery())=withTimeout(10000){repo.observeCollection(kind,query).filterIsInstance<LoadState.Ready<SavedCollectionPage>>().first().value}
    private suspend fun mark(kind:SavedCollectionKind,id:String,time:Long=10){assertEquals(WriteResult.Saved,repo.setLocalMembership(kind,id,true,time))}
    @Test fun duplicateAddsAndMembershipRemovalPreserveActualOriginalBytesLibraryAndGrant()=runBlocking {
        val name="collections-original.wav";val control=android.net.Uri.parse("content://com.youplayertube.app.test.recovery.control")
        val uri=android.net.Uri.parse("content://com.youplayertube.app.test.recovery/$name")
        context.contentResolver.call(control,"create",name,null);context.contentResolver.call(control,"grant",name,null)
        context.contentResolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val before=context.contentResolver.call(control,"hash",name,null)!!.getString("hash")
        val record=MediaRecord("original",LocalUri(uri.toString()),name,MediaKind.AUDIO,1)
        repo.save(record);mark(favorites,record.id,20);mark(favorites,record.id,30);mark(later,record.id,40)
        assertEquals(listOf(record),page(favorites).items)
        db.openHelper.readableDatabase.query("SELECT addedAt FROM favorites WHERE mediaId='original'").use {assertTrue(it.moveToFirst());assertEquals(20L,it.getLong(0))}
        repeat(2){assertEquals(WriteResult.Saved,repo.setLocalMembership(favorites,record.id,false,0))}
        assertTrue(page(favorites).items.isEmpty());assertEquals(listOf(record),page(later).items);assertEquals(record,repo.find(record.id))
        assertEquals(before,context.contentResolver.call(control,"hash",name,null)!!.getString("hash"))
        assertTrue(context.contentResolver.persistedUriPermissions.any{it.uri==uri&&it.isReadPermission})
        context.contentResolver.openInputStream(uri)!!.use {assertTrue(it.read()>=0)}
    }
    @Test fun libraryDeletionCascadesBothMembershipsWithoutChangingOtherMediaOrHistory()=runBlocking {
        listOf("a","b").forEach{repo.save(item(it));mark(favorites,it)};mark(later,"a")
        repo.removeMetadata("a");assertEquals(listOf("b"),page(favorites).items.map{it.id});assertTrue(page(later).items.isEmpty())
        assertEquals(item("b"),repo.find("b"));assertEquals(0,db.library().historyCount())
        val data=repo.observe(LibraryQuery()).filterIsInstance<LoadState.Ready<LibraryData>>().first().value
        assertEquals(CollectionMembership(true,false),data.memberships["b"]);assertEquals(1,data.summary.favorites);assertEquals(0,data.summary.watchLater)
    }
    @Test fun everyMembershipIsPagedSearchableAndSortedBeyondFirstHundred()=runBlocking {
        val all=(0 until 205).map {i->item("id${i.toString().padStart(3,'0')}",i.toLong()).copy(title="Collection item ${i.toString().padStart(3,'0')}",kind=if(i%2==0)MediaKind.AUDIO else MediaKind.VIDEO)}
        db.withTransaction { all.forEach{repo.save(it);mark(favorites,it.id)} }
        for(sort in LibrarySort.entries){
            val expected=when(sort){LibrarySort.NAME->all.sortedWith(compareBy<MediaRecord>{it.title.lowercase()}.thenBy{it.id});LibrarySort.DATE->all.sortedWith(compareByDescending<MediaRecord>{it.createdAt}.thenBy{it.id});LibrarySort.TYPE->all.sortedWith(compareBy<MediaRecord>{it.kind.name}.thenBy{it.id})}
            val collected=(0..4).flatMap{page(favorites,LibraryQuery(sort,limit=50,offset=it*50)).items}
            assertEquals(expected,collected);assertEquals(205,page(favorites).totalItems)
        }
        assertEquals("id120",page(favorites,LibraryQuery(text="ITEM 120")).items.single().id)
        repo.save(item("literal").copy(title="100%_song.wav"));mark(favorites,"literal")
        assertEquals(listOf("literal"),page(favorites,LibraryQuery(text="%_")).items.map{it.id})
        val missing=page(favorites,LibraryQuery(text="not here"));assertEquals(0,missing.totalMatches);assertEquals(206,missing.totalItems)
    }
    @Test fun relinkAndMetadataChangesRefreshCollectionsWithoutLosingStableMembership()=runBlocking {
        val old=item("a");repo.save(old);mark(favorites,"a");mark(later,"a")
        val changed=async(start=CoroutineStart.UNDISPATCHED){withTimeout(10000){repo.observeCollection(favorites,LibraryQuery(text="Changed")).filterIsInstance<LoadState.Ready<SavedCollectionPage>>().first{it.value.items.isNotEmpty()}}}
        val replacement=old.copy(source=LocalUri("content://com.youplayertube.app.test.fixtures/relinked.wav"),title="Changed title",updatedAt=2)
        assertEquals(RelinkResult.Saved,repo.relinkLocal(old.source as LocalUri,replacement));assertEquals(replacement,changed.await().value.items.single())
        assertEquals(listOf(replacement),page(later).items);assertEquals(listOf("a"),repo.resolveMembers(favorites,listOf("a","gone")).map{it.id})
    }
    @Test fun onDiskV1MembershipsAndFirstAddedDatesSurviveReopen()=runBlocking {
        val name="collections-reopen.db";context.deleteDatabase(name)
        try {
            YouPlayerTubeDatabase.open(context,name).let {disk->try{val r=RoomLibraryRepository{disk};r.save(item("a"));r.setLocalMembership(favorites,"a",true,7);r.setLocalMembership(favorites,"a",true,8);r.setLocalMembership(later,"a",true,9)}finally{disk.close()}}
            YouPlayerTubeDatabase.open(context,name).let {disk->try{
                val r=RoomLibraryRepository{disk};for(kind in SavedCollectionKind.entries)assertEquals(listOf("a"),r.observeCollection(kind,LibraryQuery()).filterIsInstance<LoadState.Ready<SavedCollectionPage>>().first().value.items.map{it.id})
                disk.openHelper.readableDatabase.query("SELECT addedAt FROM favorites").use{assertTrue(it.moveToFirst());assertEquals(7L,it.getLong(0))};assertEquals(1,disk.openHelper.readableDatabase.version)
            }finally{disk.close()}}
        } finally{context.deleteDatabase(name)}
    }
    @Test fun staleInvalidAndProviderAddsFailWithoutLosingExistingRowsOrLegacyReferences()=runBlocking {
        repo.save(item("a"));mark(favorites,"a")
        val yt=MediaRecord("yt",YouTubeReference(YouTubeVideoId("abcdefghijk")),"External reference",MediaKind.VIDEO,1);repo.save(yt)
        for(id in listOf("gone","yt"))assertTrue(repo.setLocalMembership(favorites,id,true,1) is WriteResult.Failed)
        assertTrue(repo.setLocalMembership(favorites,"a",true,-1) is WriteResult.Failed)
        assertEquals(listOf("a"),page(favorites).items.map{it.id})
        repo.favorite("yt",12);assertTrue(page(favorites).items.any{it.source is YouTubeReference});assertNull(localPlaybackSource(repo.resolveMembers(favorites,listOf("yt")).single()))
        assertEquals(WriteResult.Saved,repo.setLocalMembership(favorites,"yt",false,0));assertEquals(yt,repo.find("yt"));assertEquals(0,db.library().historyCount())
    }
    @Test fun corruptDatabaseIsAnExplicitFailureAndOriginalBytesAreNeverReset()=runBlocking {
        val name="collections-corrupt.db";context.deleteDatabase(name);val file=context.getDatabasePath(name);file.parentFile!!.mkdirs();val bytes=ByteArray(1024){42};file.writeBytes(bytes)
        val disk=YouPlayerTubeDatabase.open(context,name)
        try {val r=RoomLibraryRepository{disk};assertTrue(withTimeout(10000){r.observeCollection(favorites,LibraryQuery()).first{it !is LoadState.Loading}} is LoadState.Failed);assertTrue(r.setLocalMembership(favorites,"a",true,1) is WriteResult.Failed);assertArrayEquals(bytes,file.readBytes())}
        finally{disk.close();context.deleteDatabase(name)}
    }
}
