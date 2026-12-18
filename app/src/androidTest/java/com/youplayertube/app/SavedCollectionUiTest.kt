package com.youplayertube.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.*
import com.youplayertube.app.ui.navigation.MainTab
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.flow.*
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class SavedCollectionUiTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private val engine get()=container.playback
    private val repo get()=container.collections
    private val library get()=container.library
    private val names=listOf("Collection UI A video","Collection UI B audio","Collection UI C portrait")
    private val ids=listOf("collection-ui-a","collection-ui-b","collection-ui-c")
    private val cleanupIds=mutableSetOf<String>()
    private lateinit var previousPrefs:AppPreferences
    private var automationFlags=0
    private fun <T> main(block:()->T):T {val v=AtomicReference<T>();instrument.runOnMainSync{v.set(block())};return v.get()}
    private fun shell(command:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).bufferedReader().use{it.readText().trim()}
    private fun waitFor(label:String,block:()->Boolean){try{compose.waitUntil(25000,block)}catch(cause:Throwable){throw AssertionError(label,cause)}}
    private fun activeList()=listOf("collection-list","library-list").first {compose.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty()}
    private fun scrollTo(matcher:SemanticsMatcher):SemanticsNodeInteraction {
        waitFor("collection loading did not complete") {
            listOf("Loading library…","Loading Favorites…","Loading Watch Later…").all {compose.onAllNodesWithText(it).fetchSemanticsNodes().isEmpty()}
        }
        val tag=activeList()
        compose.onNodeWithTag(tag).performScrollToNode(matcher)
        return compose.onNode(matcher and hasAnyAncestor(hasTestTag(tag))).performScrollTo().assertIsDisplayed()
    }
    private fun description(text:String)=scrollTo(hasContentDescription(text)).performClick()
    private fun click(text:String)=scrollTo(hasText(text) and hasClickAction()).performClick()
    private fun page(kind:SavedCollectionKind,text:String="Collection UI")=runBlocking {repo.observeCollection(kind,LibraryQuery(LibrarySort.NAME,text)).filterIsInstance<LoadState.Ready<SavedCollectionPage>>().first().value}
    private fun startLibrary(scenario:ActivityScenario<MainActivity>,query:String="Collection UI") {
        scenario.onActivity {val model=ViewModelProvider(it)[AppViewModel::class.java];model.select(MainTab.LIBRARY);model.setLibrarySearch(query)}
        waitFor("Library query not applied") {
            var ready=false;scenario.onActivity {val s=ViewModelProvider(it)[AppViewModel::class.java].state.value;ready=s.librarySearch==query&&s.library is LoadState.Ready};ready
        }
    }
    private fun open(scenario:ActivityScenario<MainActivity>,kind:SavedCollectionKind,query:String="Collection UI") {
        description("Open ${kind.label}")
        val search=scrollTo(hasTestTag("collection-search-input"))
        // Compose can expose the new dialog before Android transfers native input
        // focus from the dismissed window, especially after large-font recreation.
        val nativeStart=android.os.SystemClock.elapsedRealtime()
        val nativeInitially=nativeSearchWindowFocused(kind)
        waitFor("native ${kind.label} window did not receive focus") {nativeSearchWindowFocused(kind)}
        println("COLLECTION_WINDOW ${kind.label} initiallyFocused=$nativeInitially elapsedMs=${android.os.SystemClock.elapsedRealtime()-nativeStart}")
        enterSearchText(search,kind,query)
        var observed:SavedCollectionUiState?=null
        try {
            waitFor("collection filter not applied") {
                scenario.onActivity {observed=ViewModelProvider(it)[SavedCollectionViewModel::class.java].state.value}
                observed?.let {it.kind==kind&&it.search==query&&it.data is LoadState.Ready}==true
            }
        } catch(cause:AssertionError) {
            println("COLLECTION_FILTER expectedKind=$kind expectedQuery=$query observed=$observed")
            println("COLLECTION_FIELD ${search.fetchSemanticsNode().config}")
            throw cause
        }
        println("COLLECTION_FILTER expectedKind=$kind expectedQuery=$query observed=$observed")
        imeSearch(search,kind.label)
    }
    private fun enterSearchText(search:SemanticsNodeInteraction,kind:SavedCollectionKind,query:String) {
        // SetText can race native editor/input-connection handoff after a prior
        // dialog. A real tap and observed native editor focus precede replacement.
        search.performClick().assertIsFocused()
        waitFor("native ${kind.label} editor did not receive input focus") {nativeSearchWindowFocused(kind,true)}
        search.performTextReplacement(query)
        search.assertTextContains(query)
    }
    private fun nativeSearchWindowFocused(kind:SavedCollectionKind,requireEditor:Boolean=false):Boolean {
        fun containsSearch(node:android.view.accessibility.AccessibilityNodeInfo):Boolean {
            if(node.text?.contains("Search ${kind.label}")==true || node.contentDescription?.contains("Search ${kind.label}")==true)return true
            for(i in 0 until node.childCount) {
                val child=node.getChild(i) ?: continue
                try {if(containsSearch(child))return true} finally {child.recycle()}
            }
            return false
        }
        val root=instrument.uiAutomation.rootInActiveWindow ?: return false
        try {val window=root.window ?: return false;try {
            if(!window.isFocused||!containsSearch(root))return false
            if(!requireEditor)return true
            val editor=root.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT) ?: return false
            try{return editor.isEditable&&editor.isFocused}finally{editor.recycle()}
        }finally{window.recycle()}}
        finally{root.recycle()}
    }
    private fun imeSearch(search:SemanticsNodeInteraction,label:String) {
        val start=android.os.SystemClock.elapsedRealtime()
        search.performImeAction()
        fun focused():Boolean?=runCatching{search.fetchSemanticsNode().config[SemanticsProperties.Focused]}.getOrNull()
        println("COLLECTION_IME $label initialFocused=${focused()}")
        waitFor("Search did not clear dialog field focus") {focused()==false}
        println("COLLECTION_IME $label settledFocused=${focused()} elapsedMs=${android.os.SystemClock.elapsedRealtime()-start}")
        search.assertIsNotFocused()
    }
    private fun hash(uri:String)=context.contentResolver.openInputStream(android.net.Uri.parse(uri))!!.use {
        java.security.MessageDigest.getInstance("SHA-256").digest(it.readBytes()).toList()
    }
    @Before fun prepare(){
        val info=instrument.uiAutomation.serviceInfo;automationFlags=info.flags
        info.flags=info.flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        instrument.uiAutomation.serviceInfo=info
        shell("input keyevent 224");shell("wm dismiss-keyguard");main{engine.close()}
        runBlocking {
            previousPrefs=container.preferences.preferences.first();container.preferences.setLibrarySort(LibrarySort.NAME);container.preferences.setBackgroundPlayback(false)
            listOf("clip-wide.mp4","tone-long.wav","clip-portrait.mp4").forEachIndexed {i,file->
                assertEquals(WriteResult.Saved,library.save(MediaRecord(ids[i],LocalUri("content://com.youplayertube.app.test.fixtures/$file?collection-ui=$i"),names[i],if(i==1)MediaKind.AUDIO else MediaKind.VIDEO,100+i.toLong())))
            }
        }
        cleanupIds+=ids
        assertEquals(20,context.packageManager.getPackageInfo(context.packageName,0).versionCode)
    }
    @After fun cleanup(){try{main{engine.close()};runBlocking{cleanupIds.forEach{library.removeMetadata(it)};container.preferences.setLibrarySort(previousPrefs.librarySort);container.preferences.setBackgroundPlayback(previousPrefs.backgroundPlayback)}}finally{val info=instrument.uiAutomation.serviceInfo;info.flags=automationFlags;instrument.uiAutomation.serviceInfo=info}}
    @Test fun libraryActionsAndBothCollectionsPlayThroughSameOrderedQueueWithoutAutoRemoval(){
        ActivityScenario.launch(MainActivity::class.java).use {scenario->
            startLibrary(scenario)
            for(i in listOf(0,1)) {
                description("Add ${names[i]} to Favorites")
                waitFor("favorite not saved"){page(SavedCollectionKind.FAVORITES).items.any{it.id==ids[i]}}
            }
            description("Add ${names[0]} to Watch Later")
            waitFor("Watch Later not saved"){page(SavedCollectionKind.WATCH_LATER).items.any{it.id==ids[0]}}
            open(scenario,SavedCollectionKind.FAVORITES)
            for(i in listOf(0,1))description("Select ${names[i]} in Favorites for queue")
            val player=main{engine.player};click("Play selected collection queue (2)")
            waitFor("collection video not playing"){main{engine.currentId==ids[0]&&engine.player.isPlaying&&engine.player.videoSize.width>0}}
            assertSame(player,main{engine.player});assertEquals(listOf(ids[0],ids[1]),main{engine.queue.value.items.map{it.id}})
            compose.onNodeWithContentDescription("Next").assertIsDisplayed().assertIsEnabled().performClick();waitFor("collection Next"){main{engine.currentId==ids[1]&&engine.player.isPlaying}}
            compose.onNodeWithContentDescription("Previous").assertIsDisplayed().assertIsEnabled().performClick();waitFor("collection Previous"){main{engine.currentId==ids[0]&&engine.player.isPlaying&&engine.player.duration>1000}}
            main{engine.seekTo(engine.player.duration-200)};waitFor("collection automatic advance"){main{engine.currentId==ids[1]&&engine.player.isPlaying}}
            runBlocking {assertEquals(WriteResult.Saved,repo.setLocalMembership(SavedCollectionKind.FAVORITES,ids[0],false,0))}
            assertEquals(listOf(ids[0],ids[1]),main{engine.queue.value.items.map{it.id}});assertSame(player,main{engine.player})
            main{engine.pause();engine.previous()};waitFor("paused collection video"){main{engine.currentId==ids[0]&&engine.player.playbackState==Player.STATE_READY&&engine.player.videoSize.width>0}}
            main{engine.seekTo(5000)};compose.onNodeWithContentDescription("Enter fullscreen").performClick();scenario.recreate()
            waitFor("collection player/queue lost on recreation"){main{engine.currentId==ids[0]&&!engine.player.playWhenReady&&engine.player.playbackState==Player.STATE_READY}}
            assertSame(player,main{engine.player});assertTrue(main{kotlin.math.abs(player.currentPosition-5000)<300});assertEquals(2,main{engine.queue.value.items.size})
            scenario.onActivity{ViewModelProvider(it)[AppViewModel::class.java].toggleFullscreen()}
            compose.onNodeWithContentDescription("Close player").assertIsDisplayed().performClick();startLibrary(scenario)
            open(scenario,SavedCollectionKind.WATCH_LATER);click("Play ${names[0]}")
            waitFor("Watch Later video not playing"){main{engine.currentId==ids[0]&&engine.player.isPlaying&&engine.player.videoSize.width>0}}
            assertEquals(listOf(ids[0]),page(SavedCollectionKind.WATCH_LATER).items.map{it.id});assertSame(player,main{engine.player})
        }
    }
    @Test fun missingAccessAndFailedRelinkStayVisibleQueueSkipsAndLibraryCascadeRefreshes(){
        val missing=MediaRecord("collection-ui-missing",LocalUri("content://com.youplayertube.app.test.fixtures/no-collection-file.mp4"),"Collection UI Missing",MediaKind.VIDEO,1);cleanupIds+=missing.id
        runBlocking{library.save(missing);for(id in listOf(missing.id,ids[0]))repo.setLocalMembership(SavedCollectionKind.WATCH_LATER,id,true,1)}
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            startLibrary(scenario);open(scenario,SavedCollectionKind.WATCH_LATER)
            scrollTo(hasContentDescription("Locate file for Watch Later item ${missing.title}"))
            waitFor("missing file not identified"){
                var access:FileAvailability?=null;scenario.onActivity{access=ViewModelProvider(it)[AppViewModel::class.java].state.value.availability[missing.id]?.second};access==FileAvailability.MISSING
            }
            scrollTo(hasText(FileAvailability.MISSING.message))
            scenario.onActivity{val model=ViewModelProvider(it)[AppViewModel::class.java];model.beginRelink(missing);model.selectedDocument("content://com.youplayertube.app.test.fixtures/no-readable-collection.mp4")}
            var message:String?=null;waitFor("failed relink feedback missing") {scenario.onActivity{message=ViewModelProvider(it)[AppViewModel::class.java].state.value.importMessage};message?.startsWith("Could not relink.")==true}
            scrollTo(hasText(requireNotNull(message)));assertEquals(missing.source,runBlocking{library.find(missing.id)}!!.source)
            for(record in listOf(missing,runBlocking{library.find(ids[0])}!!))description("Select ${record.title} in Watch Later for queue")
            click("Play selected collection queue (2)");waitFor("missing collection file not skipped"){main{engine.currentId==ids[0]&&engine.player.isPlaying&&engine.player.videoSize.width>0}}
            assertTrue(main{engine.queue.value.failures.containsKey(missing.id)});assertEquals(2,page(SavedCollectionKind.WATCH_LATER).items.size)
            compose.onNodeWithContentDescription("Close player").assertIsDisplayed().performClick();startLibrary(scenario);open(scenario,SavedCollectionKind.WATCH_LATER)
            runBlocking{library.removeMetadata(missing.id)}
            waitFor("removed Library membership stayed visible"){page(SavedCollectionKind.WATCH_LATER).items.map{it.id}==listOf(ids[0])}
            waitFor("UI retained a removed collection member"){compose.onAllNodesWithText(missing.title).fetchSemanticsNodes().isEmpty()}
            assertNotNull(runBlocking{library.find(ids[0])})
        }
    }
    @Test fun browseAndSearchPastHundredActuallyPlaysHiddenSelectionAndKeepsLibraryWindow(){
        val browse=(0 until 125).map{i->MediaRecord("collection-browse-$i",LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4?collection-browse=$i"),"Collection browse ${i.toString().padStart(3,'0')}",MediaKind.VIDEO,i.toLong())};cleanupIds+=browse.map{it.id}
        runBlocking{browse.forEach{library.save(it);repo.setLocalMembership(SavedCollectionKind.FAVORITES,it.id,true,1)}}
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            startLibrary(scenario,"Collection browse");open(scenario,SavedCollectionKind.FAVORITES,"Collection browse")
            description("Select ${browse[0].title} in Favorites for queue")
            for(expected in 1..2){description("Next collection page top");waitFor("collection page did not load"){var ready=false;scenario.onActivity{val s=ViewModelProvider(it)[SavedCollectionViewModel::class.java].state.value;ready=s.page==expected&&s.data is LoadState.Ready};ready}}
            description("Select ${browse[120].title} in Favorites for queue")
            val search=scrollTo(hasTestTag("collection-search-input"))
            enterSearchText(search,SavedCollectionKind.FAVORITES,"Collection browse 120")
            imeSearch(search,"Favorites browse")
            scrollTo(hasText(browse[120].title));scrollTo(hasText("Sort by type") and hasClickAction()).performClick()
            waitFor("search/sort lost selection"){
                var ok=false;scenario.onActivity{val s=ViewModelProvider(it)[SavedCollectionViewModel::class.java].state.value;ok=s.selection==listOf(browse[0].id,browse[120].id)&&s.data is LoadState.Ready};ok
            }
            compose.onNodeWithContentDescription("Close Favorites").performClick()
            scenario.onActivity{val s=ViewModelProvider(it)[AppViewModel::class.java].state.value;assertEquals("Collection browse",s.librarySearch);assertEquals(0,s.libraryPage);assertEquals(LibrarySort.TYPE,s.sort)}
            open(scenario,SavedCollectionKind.FAVORITES,"Collection browse 120");click("Play selected collection queue (2)")
            waitFor("first selected collection video"){main{engine.currentId==browse[0].id&&engine.player.isPlaying}}
            compose.onNodeWithContentDescription("Next").assertIsDisplayed().assertIsEnabled().performClick();waitFor("item beyond first100 did not play"){main{engine.currentId==browse[120].id&&engine.player.isPlaying&&engine.player.videoSize.width>0}}
            assertEquals(listOf(browse[0].id,browse[120].id),main{engine.queue.value.items.map{it.id}})
        }
    }
    @Test fun accessibleRemovalAtTwoHundredPercentBothOrientationsPreservesOtherCollectionAndFile(){
        val record=runBlocking{library.find(ids[0])}!!;val uri=(record.source as LocalUri).uri;val original=hash(uri)
        runBlocking{for(kind in SavedCollectionKind.entries)repo.setLocalMembership(kind,record.id,true,1)}
        val oldFont=shell("settings get system font_scale")
        try {
            shell("settings put system font_scale 2.0")
            ActivityScenario.launch(MainActivity::class.java).use{scenario->
                startLibrary(scenario);open(scenario,SavedCollectionKind.FAVORITES)
                for(orientation in listOf(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)){
                    scenario.onActivity{it.requestedOrientation=orientation}
                    waitFor("collection orientation unavailable"){var ok=false;scenario.onActivity{ok=it.resources.configuration.orientation==if(orientation==ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE};ok}
                    scenario.onActivity{assertEquals(2f,it.resources.configuration.fontScale,0.01f)}
                    for(label in listOf("Select ${record.title} in Favorites for queue","Remove ${record.title} from Favorites","Locate file for Favorites item ${record.title}")){
                        val node=scrollTo(hasContentDescription(label));val bounds=node.getUnclippedBoundsInRoot();assertTrue(bounds.right-bounds.left>=48.dp);assertTrue(bounds.bottom-bounds.top>=48.dp)
                    }
                    compose.waitForIdle()
                    val screenshot=requireNotNull(instrument.uiAutomation.takeScreenshot())
                    java.io.File(context.filesDir,"collection-a11y-$orientation.png").outputStream().use{screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)}
                    screenshot.recycle()
                }
                scenario.recreate();scrollTo(hasText(record.title));description("Remove ${record.title} from Favorites")
                waitFor("Favorite removal not persisted"){page(SavedCollectionKind.FAVORITES).items.isEmpty()}
                assertEquals(record,runBlocking{library.find(record.id)});assertEquals(original,hash(uri));assertEquals(listOf(record.id),page(SavedCollectionKind.WATCH_LATER).items.map{it.id})
                compose.onNodeWithContentDescription("Close Favorites").performClick();open(scenario,SavedCollectionKind.WATCH_LATER)
                description("Remove ${record.title} from Watch Later");waitFor("Watch Later removal not saved"){page(SavedCollectionKind.WATCH_LATER).items.isEmpty()}
                assertNotNull(runBlocking{library.find(record.id)});assertEquals(original,hash(uri))
            }
        } finally{if(oldFont=="null")shell("settings delete system font_scale") else shell("settings put system font_scale $oldFont")}
    }
}
