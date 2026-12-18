package com.youplayertube.app

import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.browser.DataStoreBrowserRepository
import com.youplayertube.app.domain.browser.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*
import java.util.UUID

class BrowserRepositoryAndroidTest {
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var file:java.io.File
    @Before fun setup(){file=context.preferencesDataStoreFile("browser-test-${UUID.randomUUID()}")}
    @After fun cleanup(){file.delete()}
    private suspend fun use(block:suspend(DataStoreBrowserRepository,androidx.datastore.core.DataStore<Preferences>)->Unit){
        val job=SupervisorJob();val store=PreferenceDataStoreFactory.create(scope=CoroutineScope(Dispatchers.IO+job),produceFile={file})
        try{block(DataStoreBrowserRepository(store),store)}finally{job.cancelAndJoin()}
    }
    @Test fun shortcutsEditsAndExceptionsSurviveActualCloseReopen()=runBlocking{
        val a=WebsiteShortcut("a","A","https://example.org/");val b=WebsiteShortcut("b","B","https://second.example/")
        use{repo,_->repo.save(a);repo.save(b);repo.save(a.copy(title="Renamed"));repo.setFiltering("example.org",false)}
        use{repo,_->val s=repo.settings.first();assertEquals(listOf(a.copy(title="Renamed"),b),s.shortcuts);assertEquals(setOf("example.org"),s.disabledHosts);repo.remove("a");repo.setFiltering("example.org",true)}
        use{repo,_->assertEquals(listOf(b),repo.settings.first().shortcuts);assertTrue(repo.settings.first().disabledHosts.isEmpty())}
    }
    @Test fun duplicateImportFailsAndKeepsOriginalEntry()=runBlocking{
        use{repo,_->val a=WebsiteShortcut("a","Original","https://example.org/");repo.save(a);assertTrue(runCatching{repo.save(a.copy(id="duplicate"))}.isFailure);assertEquals(listOf(a),repo.settings.first().shortcuts)}
    }
    @Test fun unknownOrDamagedSettingsCannotBeSilentlyReplaced()=runBlocking{
        use{repo,store->store.edit{it[stringPreferencesKey("shortcuts_v1")]="damaged-settings"};assertTrue(runCatching{repo.settings.first()}.isFailure);assertTrue(runCatching{repo.save(WebsiteShortcut("a","A","https://example.org/"))}.isFailure);assertEquals("damaged-settings",store.data.first()[stringPreferencesKey("shortcuts_v1")])}
    }
}
