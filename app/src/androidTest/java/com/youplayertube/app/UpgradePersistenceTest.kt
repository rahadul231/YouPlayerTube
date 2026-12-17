package com.youplayertube.app

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.local.*
import com.youplayertube.app.data.preferences.DataStorePreferencesRepository
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Test
import org.junit.Assert.*

/** Explicitly run prepare before package replacement, verify afterwards; excluded from normal suite. */
class UpgradePersistenceTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    @Test fun prepare() = runBlocking {
        java.io.File(context.filesDir,"upgrade-marker").writeText("retained")
        val db=YouPlayerTubeDatabase.open(context)
        try {
            db.library().save(MediaRecord("upgrade-fixture",LocalUri("content://com.youplayertube.app.test.recovery/upgrade.wav"),"Upgrade fixture",MediaKind.AUDIO,1).toEntity())
            val access=com.youplayertube.app.platform.AndroidDocumentAccess(context)
            val importer=LocalMediaImporter(access,com.youplayertube.app.data.RoomLibraryRepository { db })
            for ((name,asset) in listOf("upgrade-a.wav" to "tone-long.wav","upgrade-b.mp4" to "clip-wide.mp4","upgrade-c.flac" to "formats/sample.flac")) {
                val control=android.net.Uri.parse("content://com.youplayertube.app.test.recovery.control")
                context.contentResolver.call(control,"create",name,android.os.Bundle().apply { putString("asset",asset) })
                context.contentResolver.call(control,"grant",name,null)
                assertTrue(importer.import("content://com.youplayertube.app.test.recovery/$name") is ImportResult.Imported)
            }
            // These APIs exist in delivered v17. Seed collections in the old app
            // before install-r; only using new APIs after upgrade would miss data loss.
            db.library().savePlaylist(PlaylistEntity("upgrade-playlist","Retained playlist",42))
            db.library().clearEntries("upgrade-playlist")
            db.library().addEntries(listOf(PlaylistEntryEntity("upgrade-playlist",localMediaId(LocalUri("content://com.youplayertube.app.test.recovery/upgrade-b.mp4")),0),
                PlaylistEntryEntity("upgrade-playlist","upgrade-fixture",2)))
            db.library().favorite(FavoriteEntity("upgrade-fixture",43))
            db.library().favorite(FavoriteEntity(localMediaId(LocalUri("content://com.youplayertube.app.test.recovery/upgrade-a.wav")),44))
            db.library().watchLater(WatchLaterEntity("upgrade-fixture",45))
            db.library().watchLater(WatchLaterEntity(localMediaId(LocalUri("content://com.youplayertube.app.test.recovery/upgrade-b.mp4")),46))
        } finally { db.close() }
        val uri=android.net.Uri.parse("content://com.youplayertube.app.test.recovery/upgrade.wav")
        val control=android.net.Uri.parse("content://com.youplayertube.app.test.recovery.control")
        context.contentResolver.call(control,"create","upgrade.wav",null)
        context.contentResolver.call(control,"grant","upgrade.wav",null)
        context.contentResolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        preferences { it.setLibrarySort(LibrarySort.NAME);it.setBackgroundPlayback(true) }
    }
    @Test fun verify() = runBlocking {
        val db=YouPlayerTubeDatabase.open(context)
        try {
            assertEquals("Upgrade fixture",db.library().find("upgrade-fixture")!!.title)
            db.openHelper.readableDatabase.query("SELECT name,createdAt FROM playlists WHERE id='upgrade-playlist'").use { cursor ->
                assertTrue(cursor.moveToFirst());assertEquals("Retained playlist",cursor.getString(0));assertEquals(42L,cursor.getLong(1))
            }
            assertEquals(listOf(localMediaId(LocalUri("content://com.youplayertube.app.test.recovery/upgrade-b.mp4")),"upgrade-fixture"),db.library().entries("upgrade-playlist").map{it.mediaId})
            assertEquals(listOf(0,2),db.library().entries("upgrade-playlist").map{it.position})
            for((table,expected) in listOf("favorites" to mapOf("upgrade-fixture" to 43L,localMediaId(LocalUri("content://com.youplayertube.app.test.recovery/upgrade-a.wav")) to 44L),
                "watch_later" to mapOf("upgrade-fixture" to 45L,localMediaId(LocalUri("content://com.youplayertube.app.test.recovery/upgrade-b.mp4")) to 46L))) {
                db.openHelper.readableDatabase.query("SELECT mediaId,addedAt FROM $table").use {cursor->
                    val actual=mutableMapOf<String,Long>();while(cursor.moveToNext())actual[cursor.getString(0)]=cursor.getLong(1)
                    expected.forEach {(id,time)->assertEquals(time,actual[id])}
                }
            }
            for (name in listOf("upgrade-a.wav","upgrade-b.mp4","upgrade-c.flac")) {
                val uri=android.net.Uri.parse("content://com.youplayertube.app.test.recovery/$name")
                assertEquals(name,db.library().find(localMediaId(LocalUri(uri.toString())))!!.title)
                assertTrue(context.contentResolver.persistedUriPermissions.any{it.uri==uri&&it.isReadPermission})
                context.contentResolver.openInputStream(uri)!!.use{assertTrue(it.read()>=0)}
            }
        } finally { db.close() }
        preferences { val prefs=it.preferences.first();assertEquals(LibrarySort.NAME,prefs.librarySort);assertTrue(prefs.backgroundPlayback) }
        val uri=android.net.Uri.parse("content://com.youplayertube.app.test.recovery/upgrade.wav")
        assertTrue(context.contentResolver.persistedUriPermissions.any{it.uri==uri&&it.isReadPermission})
        context.contentResolver.openInputStream(uri)!!.use{assertTrue(it.read()>=0)}
        assertEquals("retained",java.io.File(context.filesDir,"upgrade-marker").readText().trim())
    }
    private suspend fun preferences(block: suspend (DataStorePreferencesRepository)->Unit) {
        val job=SupervisorJob()
        val file=java.io.File(context.filesDir,"datastore/app_preferences.preferences_pb")
        val store=PreferenceDataStoreFactory.create(scope=CoroutineScope(Dispatchers.IO+job),produceFile={file})
        try { block(DataStorePreferencesRepository(store)) } finally { job.cancelAndJoin() }
    }
}
