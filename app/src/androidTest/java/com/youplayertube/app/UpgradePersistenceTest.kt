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
        try { db.library().save(MediaRecord("upgrade-fixture",LocalUri("content://com.youplayertube.app.test.recovery/upgrade.wav"),"Upgrade fixture",MediaKind.AUDIO,1).toEntity()) } finally { db.close() }
        val uri=android.net.Uri.parse("content://com.youplayertube.app.test.recovery/upgrade.wav")
        val control=android.net.Uri.parse("content://com.youplayertube.app.test.recovery.control")
        context.contentResolver.call(control,"create","upgrade.wav",null)
        context.contentResolver.call(control,"grant","upgrade.wav",null)
        context.contentResolver.takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        preferences { it.setLibrarySort(LibrarySort.NAME);it.setBackgroundPlayback(true) }
    }
    @Test fun verify() = runBlocking {
        val db=YouPlayerTubeDatabase.open(context)
        try { assertEquals("Upgrade fixture",db.library().find("upgrade-fixture")!!.title) } finally { db.close() }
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
