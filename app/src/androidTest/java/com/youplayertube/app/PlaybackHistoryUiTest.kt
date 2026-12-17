package com.youplayertube.app

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.unit.dp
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
class PlaybackHistoryUiTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private val engine get()=container.playback
    private val repo get()=container.history
    private val ids=mutableListOf<String>()
    private lateinit var oldPrefs:AppPreferences
    private var oldFlags=0
    private val a=MediaRecord("history-ui-a",LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4?history-ui=a"),"History UI A video",MediaKind.VIDEO,1)
    private val b=MediaRecord("history-ui-b",LocalUri("content://com.youplayertube.app.test.fixtures/tone-long.wav?history-ui=b"),"History UI B audio",MediaKind.AUDIO,2)
    private fun <T> main(block:()->T):T {val r=AtomicReference<T>();instrument.runOnMainSync{r.set(block())};return r.get()}
    private fun waitFor(label:String,block:()->Boolean){try{compose.waitUntil(25000,block)}catch(t:Throwable){throw AssertionError(label,t)}}
    private fun shell(cmd:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(cmd)).bufferedReader().use{it.readText().trim()}
    private fun history(id:String)=runBlocking{repo.historyItem(id)}
    private fun page()=runBlocking{repo.observeHistory(HistoryQuery()).filterIsInstance<LoadState.Ready<HistoryPage>>().first().value}
    private fun scroll(matcher:SemanticsMatcher):SemanticsNodeInteraction {
        waitFor("history/Library loading") {listOf("Loading library…","Loading playback history…","Loading playlists…","Loading playlist…").all{compose.onAllNodesWithText(it).fetchSemanticsNodes().isEmpty()}}
        val tag=listOf("history-list","playlist-target-list","saved-playlist-list","collection-list","library-list").first{compose.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty()}
        compose.onNodeWithTag(tag).performScrollToNode(matcher)
        return compose.onNode(matcher and hasAnyAncestor(hasTestTag(tag))).performScrollTo().assertIsDisplayed()
    }
    private fun click(text:String)=scroll(hasText(text) and hasClickAction()).performClick()
    private fun describe(text:String)=scroll(hasContentDescription(text)).performClick()
    private fun library(s:ActivityScenario<MainActivity>,query:String="History UI") {
        s.onActivity{ViewModelProvider(it)[AppViewModel::class.java].apply{select(MainTab.LIBRARY);setLibrarySearch(query)}}
        waitFor("Library query"){var ok=false;s.onActivity{val v=ViewModelProvider(it)[AppViewModel::class.java].state.value;ok=v.librarySearch==query&&v.library is LoadState.Ready};ok}
    }
    private fun open(s:ActivityScenario<MainActivity>){describe("Open playback history");waitFor("history ready"){var ok=false;s.onActivity{ok=ViewModelProvider(it)[PlaybackHistoryViewModel::class.java].state.value.data is LoadState.Ready};ok}}
    private fun search(s:ActivityScenario<MainActivity>,text:String){
        val field=scroll(hasTestTag("history-search-input"));field.performClick().assertIsFocused()
        val native=instrument.uiAutomation.rootInActiveWindow
        if(native!=null)try {
            val focused=native.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT)
            if(focused!=null)try{println("HISTORY_EDITOR class=${focused.className} editable=${focused.isEditable} focused=${focused.isFocused} description=${focused.contentDescription} hint=${focused.hintText}")}finally{focused.recycle()}
        }finally{native.recycle()}
        waitFor("native history editor focus"){
            val root=instrument.uiAutomation.rootInActiveWindow ?: return@waitFor false
            try{val input=root.findFocus(android.view.accessibility.AccessibilityNodeInfo.FOCUS_INPUT) ?: return@waitFor false
                try {
                    // A focused virtual editor may expose its label on a merged
                    // ancestor. Associate its window with this dialog, not an
                    // optional description on exactly that native child node.
                    fun contains(node:android.view.accessibility.AccessibilityNodeInfo):Boolean {
                        if(listOf(node.text,node.contentDescription,node.hintText).any{it?.contains("Search playback history")==true})return true
                        for(i in 0 until node.childCount){val child=node.getChild(i) ?: continue;try{if(contains(child))return true}finally{child.recycle()}}
                        return false
                    }
                    val window=root.window ?: return@waitFor false
                    try{window.isFocused&&contains(root)&&input.isFocused&&input.isEditable}finally{window.recycle()}
                }finally{input.recycle()}}finally{root.recycle()}
        }
        field.performTextReplacement(text);field.assertTextContains(text);field.performImeAction()
        waitFor("history query/focus completion"){var ok=false;s.onActivity{val v=ViewModelProvider(it)[PlaybackHistoryViewModel::class.java].state.value;ok=v.search==text&&v.data is LoadState.Ready};ok&&runCatching{field.assertIsNotFocused();true}.getOrDefault(false)}
    }
    private fun closePlayer(){compose.onNodeWithContentDescription("Close player").assertIsDisplayed().performClick()}
    @Before fun prepare(){
        val info=instrument.uiAutomation.serviceInfo;oldFlags=info.flags;info.flags=info.flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS;instrument.uiAutomation.serviceInfo=info
        shell("input keyevent 224");shell("wm dismiss-keyguard");main{engine.close()}
        runBlocking{oldPrefs=container.preferences.preferences.first();container.preferences.setBackgroundPlayback(false);container.preferences.setLibrarySort(LibrarySort.NAME);container.historyRecorder.setRecording(true);container.historyRecorder.clear();for(m in listOf(a,b)){container.library.save(m);ids+=m.id}}
        assertEquals(19,context.packageManager.getPackageInfo(context.packageName,0).versionCode)
    }
    @After fun cleanup(){try{main{engine.close()};runBlocking{container.playlists.removePlaylist("history-ui-list");ids.forEach{container.library.removeMetadata(it)};container.preferences.setLibrarySort(oldPrefs.librarySort);container.preferences.setBackgroundPlayback(oldPrefs.backgroundPlayback);container.historyRecorder.setRecording(oldPrefs.historyRecording)}}finally{val info=instrument.uiAutomation.serviceInfo;info.flags=oldFlags;instrument.uiAutomation.serviceInfo=info}}
    @Test fun pausedOpenDoesNotRecordAndLibraryReplayRemoveClearAndOptOutWorkThroughUi(){
        runBlocking{container.playlists.savePlaylist(Playlist("history-ui-list","History preserved list",1));container.playlists.addLocalPlaylistItems("history-ui-list",listOf(a.id,b.id));for(kind in SavedCollectionKind.entries)container.collections.setLocalMembership(kind,a.id,true,2)}
        ActivityScenario.launch(MainActivity::class.java).use{s->
            s.onActivity{engine.open(a,0,false);ViewModelProvider(it)[AppViewModel::class.java].attachPlayback(a,0)}
            waitFor("paused file ready"){main{engine.player.playbackState==Player.STATE_READY&&!engine.player.isPlaying}}
            assertNull(history(a.id));compose.onNodeWithContentDescription("Play").assertIsDisplayed().assertIsEnabled().performClick()
            waitFor("actual Library playback recorded"){main{engine.player.isPlaying}&&history(a.id)!=null};val first=history(a.id)!!.lastPlayedAt;val player=main{engine.player}
            closePlayer();library(s);open(s);describe("Replay ${a.title} from history")
            waitFor("history replay"){main{engine.currentId==a.id&&engine.player.isPlaying}&&(history(a.id)?.lastPlayedAt ?: 0)>first}
            assertSame(player,main{engine.player});assertEquals(1,page().totalItems)
            closePlayer();library(s);open(s);describe("Remove ${a.title} from history");waitFor("individual history removal"){history(a.id)==null};assertNotNull(runBlocking{container.library.find(a.id)})
            compose.onNodeWithContentDescription("Close playback history").performClick();library(s);click("Play ${b.title}")
            waitFor("audio recorded"){main{engine.currentId==b.id&&engine.player.isPlaying}&&history(b.id)!=null};closePlayer();library(s);open(s)
            click("Clear playback history");compose.onNodeWithText("Keep history").performClick();assertNotNull(history(b.id))
            click("Clear playback history");compose.onNodeWithText("Confirm clear history").performClick();waitFor("clear history"){page().totalItems==0}
            for(m in listOf(a,b))assertNotNull(runBlocking{container.library.find(m.id)})
            assertEquals(2,runBlocking{container.playlists.observePlaylist("history-ui-list").filterIsInstance<LoadState.Ready<SavedPlaylist?>>().first().value!!.items.size})
            for(kind in SavedCollectionKind.entries)assertEquals(listOf(a.id),runBlocking{container.collections.resolveMembers(kind,listOf(a.id))}.map{it.id})
            compose.onNodeWithContentDescription("Close playback history").performClick()
            s.onActivity{ViewModelProvider(it)[AppViewModel::class.java].select(MainTab.SETTINGS)}
            compose.onNodeWithContentDescription("Record local playback history").performScrollTo().assertIsEnabled().performClick()
            waitFor("history off preference"){!runBlocking{container.preferences.preferences.first()}.historyRecording}
            library(s);click("Play ${b.title}");waitFor("actual audio with recording off"){main{engine.player.isPlaying&&engine.currentId==b.id}}
            assertEquals(0,page().totalItems)
        }
    }
    @Test fun savedPlaylistBothCollectionsAndQueueAdvanceRecordThroughTheSamePlayer(){
        runBlocking {
            container.playlists.savePlaylist(Playlist("history-ui-list","History route mix",1))
            container.playlists.addLocalPlaylistItems("history-ui-list",listOf(a.id,b.id))
            container.collections.setLocalMembership(SavedCollectionKind.FAVORITES,b.id,true,1)
            container.collections.setLocalMembership(SavedCollectionKind.WATCH_LATER,a.id,true,1)
        }
        ActivityScenario.launch(MainActivity::class.java).use{s->
            library(s);val original=main{engine.player};click("Saved playlists");describe("Open playlist History route mix");click("Play playlist")
            waitFor("playlist video history"){main{engine.currentId==a.id&&engine.player.isPlaying}&&history(a.id)!=null}
            compose.onNodeWithContentDescription("Next").assertIsEnabled().performClick()
            waitFor("Next audio history"){main{engine.currentId==b.id&&engine.player.isPlaying}&&history(b.id)!=null};val beforeB=history(b.id)!!.lastPlayedAt
            compose.onNodeWithContentDescription("Previous").assertIsEnabled().performClick()
            waitFor("Previous actual video"){main{engine.currentId==a.id&&engine.player.isPlaying&&engine.player.duration>1000}}
            main{engine.seekTo(engine.player.duration-200)}
            waitFor("automatic advance history"){main{engine.currentId==b.id&&engine.player.isPlaying}&&(history(b.id)?.lastPlayedAt ?: 0)>beforeB}
            closePlayer();library(s);val bAt=history(b.id)!!.lastPlayedAt;describe("Open Favorites");click("Play ${b.title}")
            waitFor("Favorite playback history"){main{engine.currentId==b.id&&engine.player.isPlaying}&&(history(b.id)?.lastPlayedAt ?: 0)>bAt}
            closePlayer();library(s);val aAt=history(a.id)!!.lastPlayedAt;describe("Open Watch Later");click("Play ${a.title}")
            waitFor("Watch Later playback history"){main{engine.currentId==a.id&&engine.player.isPlaying&&engine.player.videoSize.width>0}&&(history(a.id)?.lastPlayedAt ?: 0)>aAt}
            assertSame(original,main{engine.player});assertEquals(2,page().totalItems)
        }
    }
    @Test fun historyPagingSearchBeyondHundredReplaysActualVideoAndUpdatesItsLatestTime(){
        val all=(0 until 125).map{i->a.copy(id="history-browse-$i",title="History browse ${i.toString().padStart(3,'0')}",source=LocalUri("content://com.youplayertube.app.test.fixtures/clip-wide.mp4?history-browse=$i"))};ids+=all.map{it.id}
        runBlocking{all.forEachIndexed{i,m->container.library.save(m);repo.recordPlayed(m.id,100+i.toLong(),0)}}
        ActivityScenario.launch(MainActivity::class.java).use{s->
            library(s,"History browse");open(s)
            repeat(2){expected->describe("Next history page top");waitFor("history page"){var ok=false;s.onActivity{val v=ViewModelProvider(it)[PlaybackHistoryViewModel::class.java].state.value;ok=v.page==expected+1&&v.data is LoadState.Ready};ok}}
            scroll(hasText(all[3].title));search(s,"History browse 003");s.recreate()
            scroll(hasText(all[3].title));describe("Replay ${all[3].title} from history")
            waitFor("actual video beyond initial batch"){main{engine.currentId==all[3].id&&engine.player.isPlaying&&engine.player.videoSize.width>0}&&(history(all[3].id)?.lastPlayedAt ?: 0)>1000}
            assertEquals(125,page().totalItems);assertEquals(all[3].id,page().items.first().media.id)
        }
    }
    @Test fun missingRelinkAndClearControlsStayAccessibleAtTwoHundredPercentBothOrientations(){
        val missing=a.copy(id="history-ui-missing",title="History UI Missing",source=LocalUri("content://com.youplayertube.app.test.fixtures/no-history-file.mp4"));ids+=missing.id
        runBlocking{container.library.save(missing);repo.recordPlayed(missing.id,42,0)}
        val font=shell("settings get system font_scale")
        try{shell("settings put system font_scale 2.0")
            ActivityScenario.launch(MainActivity::class.java).use{s->
                library(s);open(s)
                for(orientation in listOf(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)){
                    s.onActivity{it.requestedOrientation=orientation};waitFor("history orientation"){var ok=false;s.onActivity{ok=it.resources.configuration.orientation==if(orientation==ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE};ok}
                    s.onActivity{assertEquals(2f,it.resources.configuration.fontScale,0.01f)}
                    search(s,"History UI Missing")
                    scroll(hasText(FileAvailability.MISSING.message));scroll(hasContentDescription("Replay ${missing.title} from history")).assertIsNotEnabled()
                    for(label in listOf("Remove ${missing.title} from history","Locate history file ${missing.title}")){
                        val n=scroll(hasContentDescription(label));val bounds=n.getUnclippedBoundsInRoot();assertTrue(bounds.right-bounds.left>=48.dp);assertTrue(bounds.bottom-bounds.top>=48.dp)
                    }
                    val screenshot=requireNotNull(instrument.uiAutomation.takeScreenshot());java.io.File(context.filesDir,"history-a11y-$orientation.png").outputStream().use{screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG,100,it)};screenshot.recycle()
                    click("Clear playback history");compose.onNodeWithText("Confirm clear history").assertIsDisplayed().assertIsEnabled();compose.onNodeWithText("Keep history").performClick()
                }
                s.recreate();scroll(hasText(missing.title))
                val control=android.net.Uri.parse("content://com.youplayertube.app.test.recovery.control")
                val name="history-relinked.mp4";val uri="content://com.youplayertube.app.test.recovery/$name"
                context.contentResolver.call(control,"create",name,android.os.Bundle().apply{putString("asset","clip-wide.mp4")})
                context.contentResolver.call(control,"grant",name,null)
                s.onActivity{val m=ViewModelProvider(it)[AppViewModel::class.java];m.beginRelink(missing);m.selectedDocument(uri)}
                waitFor("history relink did not retain identity"){(history(missing.id)?.media?.source as? LocalUri)?.uri==uri}
                assertTrue(context.contentResolver.persistedUriPermissions.any{it.uri.toString()==uri&&it.isReadPermission})
                assertEquals(42L,history(missing.id)!!.lastPlayedAt)
                runBlocking{container.library.removeMetadata(missing.id)};waitFor("Library removal did not cascade history"){history(missing.id)==null}
            }
        }finally{if(font=="null")shell("settings delete system font_scale")else shell("settings put system font_scale $font")}
    }
}
