package com.youplayertube.app

import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.browser.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.first
import org.junit.Test
import org.junit.Assert.*

/** Only isolated CI targets run these sequenced prepare/replacement/restart checkpoints. */
class BrowserUpgradeTest {
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    private val repo get()=(context.applicationContext as YouPlayerTubeApplication).container.browser
    @Test fun newBrowserDefaultsAfterV19Upgrade()=runBlocking{
        assertEquals(20,context.packageManager.getPackageInfo(context.packageName,0).versionCode)
        assertTrue(repo.settings.first().shortcuts.isEmpty());assertTrue(repo.settings.first().disabledHosts.isEmpty())
    }
    @Test fun prepare()=runBlocking{
        repo.save(WebsiteShortcut("browser-upgrade-a","Retained A","https://example.com/"))
        repo.save(WebsiteShortcut("browser-upgrade-b","Retained B",BrowserUrl.PILOT))
        repo.setFiltering("example.com",false)
        verify()
    }
    @Test fun verify()=runBlocking{
        val s=repo.settings.first()
        assertEquals(WebsiteShortcut("browser-upgrade-a","Retained A","https://example.com/"),s.shortcuts.first{it.id=="browser-upgrade-a"})
        assertEquals(WebsiteShortcut("browser-upgrade-b","Retained B",BrowserUrl.PILOT),s.shortcuts.first{it.id=="browser-upgrade-b"})
        assertTrue(s.shortcuts.indexOfFirst{it.id=="browser-upgrade-a"}<s.shortcuts.indexOfFirst{it.id=="browser-upgrade-b"})
        assertTrue("example.com" in s.disabledHosts)
    }
}
