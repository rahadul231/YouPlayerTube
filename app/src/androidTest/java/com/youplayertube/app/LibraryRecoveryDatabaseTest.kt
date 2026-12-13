package com.youplayertube.app

import android.net.Uri
import android.os.Bundle
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.*
import com.youplayertube.app.domain.*
import com.youplayertube.app.platform.AndroidDocumentAccess
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*

class LibraryRecoveryDatabaseTest {
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db:YouPlayerTubeDatabase
    private lateinit var repo:RoomLibraryRepository
    private lateinit var access:AndroidDocumentAccess
    private val control=Uri.parse("content://com.youplayertube.app.test.recovery.control")
    private fun source(name:String)=LocalUri("content://com.youplayertube.app.test.recovery/$name")
    private fun command(method:String,name:String,extras:Bundle?=null)=context.contentResolver.call(control,method,name,extras)!!
    private fun create(name:String):LocalUri { command("create",name);command("grant",name);return source(name) }
    @Before fun setup() {
        context.deleteDatabase("recovery-test.db")
        db=YouPlayerTubeDatabase.open(context,"recovery-test.db")
        repo=RoomLibraryRepository{db};access=AndroidDocumentAccess(context)
    }
    @After fun cleanup() { db.close() }
    @Test fun actualRevokedPermissionIsReportedAndSameFileRelinkRestoresIt()=runBlocking {
        val file=create("permission.wav")
        val item=(LocalMediaImporter(access,repo).import(file.uri) as ImportResult.Imported).record
        command("revoke","permission.wav")
        assertEquals(FileAvailability.ACCESS_LOST,access.availability(file))
        assertNotNull(repo.find(item.id))
        command("grant","permission.wav")
        assertTrue(LocalLibraryManager(access,repo).relink(item.id,file.uri).changed)
        assertEquals(FileAvailability.AVAILABLE,access.availability(file))
        assertTrue(context.contentResolver.persistedUriPermissions.any{it.uri.toString()==file.uri&&it.isReadPermission})
        assertEquals(item.createdAt,repo.find(item.id)!!.createdAt)
    }
    @Test fun movedFileRelinksWithoutLosingCollectionsAndSurvivesDatabaseReopen()=runBlocking {
        val file=create("before.wav")
        val item=(LocalMediaImporter(access,repo).import(file.uri) as ImportResult.Imported).record
        repo.savePlaylist(Playlist("p","Kept",1));repo.addToPlaylist("p",item.id)
        repo.favorite(item.id,1);repo.watchLater(item.id,1);repo.recordHistory(HistoryEvent("h",item.id,1,500))
        command("move","before.wav",Bundle().apply{putString("to","after.wav")})
        assertEquals(FileAvailability.MISSING,access.availability(file))
        command("grant","after.wav")
        assertTrue(LocalLibraryManager(access,repo).relink(item.id,source("after.wav").uri).changed)
        db.close();db=YouPlayerTubeDatabase.open(context,"recovery-test.db")
        val kept=repo.find(item.id)!!;assertEquals(item.createdAt,kept.createdAt);assertEquals(source("after.wav"),kept.source)
        assertEquals(listOf(item.id),db.library().entries("p").map{it.mediaId})
        val counts=repo.observe(LibraryQuery()).first{it is LoadState.Ready} as LoadState.Ready
        assertEquals(1,counts.value.summary.favorites);assertEquals(1,counts.value.summary.watchLater);assertEquals(1,counts.value.summary.history)
        assertFalse(context.contentResolver.persistedUriPermissions.any{it.uri.toString()==file.uri})
        assertEquals(FileAvailability.AVAILABLE,access.availability(kept.source as LocalUri))
    }
    @Test fun duplicateRelinkAndStaleSourceCannotOverwriteAnotherEntry()=runBlocking {
        val importer=LocalMediaImporter(access,repo)
        val a=(importer.import(create("a.wav").uri) as ImportResult.Imported).record
        val b=(importer.import(create("b.wav").uri) as ImportResult.Imported).record
        assertFalse(LocalLibraryManager(access,repo).relink(a.id,(b.source as LocalUri).uri).changed)
        assertEquals(a,repo.find(a.id));assertEquals(b,repo.find(b.id))
        assertEquals(RelinkResult.Failed,repo.relinkLocal(source("stale.wav"),a.copy(source=source("new.wav"))))
        assertEquals(2,db.library().all().size)
    }
    @Test fun removeMetadataKeepsOriginalBytesAndOtherEntries()=runBlocking {
        val uri=create("remove.wav");val importer=LocalMediaImporter(access,repo)
        val item=(importer.import(uri.uri) as ImportResult.Imported).record
        val other=(importer.import(create("keep.wav").uri) as ImportResult.Imported).record
        val hash=command("hash","remove.wav").getString("hash")
        assertTrue(LocalLibraryManager(access,repo).remove(item.id).changed)
        assertNull(repo.find(item.id));assertEquals(other,repo.find(other.id))
        assertEquals(hash,command("hash","remove.wav").getString("hash"))
        command("grant","remove.wav");assertEquals(FileAvailability.AVAILABLE,access.availability(uri))
    }
    @Test fun duplicateReimportAfterRelinkKeepsIdAndOldSourceRemainsImportable()=runBlocking {
        val first=create("original.wav");val second=create("replacement.wav");val importer=LocalMediaImporter(access,repo)
        val a=(importer.import(first.uri) as ImportResult.Imported).record
        assertTrue(LocalLibraryManager(access,repo).relink(a.id,second.uri).changed)
        val same=importer.import(second.uri) as ImportResult.Imported
        assertTrue(same.alreadyInLibrary);assertEquals(a.id,same.record.id)
        command("grant","original.wav")
        val restored=importer.import(first.uri) as ImportResult.Imported
        assertNotEquals(a.id,restored.record.id);assertEquals(2,db.library().all().size)
    }
}
