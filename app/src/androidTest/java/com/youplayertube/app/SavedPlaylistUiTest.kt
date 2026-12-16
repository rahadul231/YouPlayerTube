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
class SavedPlaylistUiTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private val engine get()=container.playback
    private val repo get()=container.playlists
    private val library get()=container.library
    private val names=listOf("Playlist A video","Playlist B audio","Playlist C portrait")
    private val ids=listOf("playlist-ui-a","playlist-ui-b","playlist-ui-c")
    private val created=mutableSetOf<String>()
    private fun <T> main(block:()->T):T {val v=AtomicReference<T>();instrument.runOnMainSync{v.set(block())};return v.get()}
    private fun shell(command:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).bufferedReader().use{it.readText().trim()}
    private fun waitFor(label:String,block:()->Boolean){try{compose.waitUntil(25000,block)}catch(cause:Throwable){throw AssertionError(label,cause)}}
    private fun scrollTo(matcher:SemanticsMatcher) {
        // A lazy row may have no semantics node until the list scrolls to it.
        // Search the foremost modal list, never the Library behind the dialog.
        waitFor("playlist loading did not finish") {
            compose.onAllNodesWithText("Loading playlists…").fetchSemanticsNodes().isEmpty() &&
                compose.onAllNodesWithText("Loading playlist…").fetchSemanticsNodes().isEmpty()
        }
        val tag=listOf("playlist-target-list","saved-playlist-list","library-list").first {
            compose.onAllNodesWithTag(it).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithTag(tag).performScrollToNode(matcher)
        compose.onNode(matcher).performScrollTo().assertIsDisplayed()
    }
    private fun click(text:String){val matcher=hasText(text) and hasClickAction();scrollTo(matcher);compose.onNode(matcher).performClick()}
    private fun direct(text:String){compose.onNodeWithText(text).assertIsDisplayed().performClick()}
    private fun description(text:String){val matcher=hasContentDescription(text);scrollTo(matcher);compose.onNode(matcher).performClick()}
    private fun detail(id:String)=runBlocking {repo.observePlaylist(id).filterIsInstance<LoadState.Ready<SavedPlaylist?>>().first().value!!}
    private fun catalog()=runBlocking {repo.observePlaylists().filterIsInstance<LoadState.Ready<List<PlaylistSummary>>>().first().value}
    @Before fun prepare(){
        shell("input keyevent 224");shell("wm dismiss-keyguard");main{engine.close()}
        runBlocking {
            listOf("clip-wide.mp4","tone-long.wav","clip-portrait.mp4").forEachIndexed { i,file ->
                assertEquals(WriteResult.Saved,library.save(MediaRecord(ids[i],LocalUri("content://com.youplayertube.app.test.fixtures/$file?playlist-ui=$i"),names[i],if(i==1)MediaKind.AUDIO else MediaKind.VIDEO,100+i.toLong())))
            }
        }
    }
    @After fun cleanup(){main{engine.close()};runBlocking{created.forEach{repo.removePlaylist(it)};(ids+"playlist-ui-missing").forEach{library.removeMetadata(it)}}}
    @Test fun createAddDuplicateRenameReorderRemoveAndPlaySavedOrderThroughSharedQueue(){
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity{ViewModelProvider(it)[AppViewModel::class.java].select(MainTab.LIBRARY)}
            click("Saved playlists");click("Create playlist")
            compose.onNodeWithTag("playlist-name").performTextInput("UI mix")
            direct("Save playlist")
            waitFor("created playlist not observed"){catalog().any{it.playlist.name=="UI mix"}}
            val id=catalog().single{it.playlist.name=="UI mix"}.playlist.id;created+=id
            compose.onNodeWithContentDescription("Close saved playlists").assertIsDisplayed().performClick()
            // Add real Library items through the UI, in an order unrelated to sort.
            for(i in listOf(2,0,1,2)) {
                compose.onNodeWithTag("library-list").performScrollToNode(hasContentDescription("Add ${names[i]} to playlist"))
                description("Add ${names[i]} to playlist")
                waitFor("playlist target unavailable"){compose.onAllNodesWithContentDescription("Add selected items to UI mix").fetchSemanticsNodes().size==1}
                description("Add selected items to UI mix")
                waitFor("target did not close"){compose.onAllNodesWithTag("playlist-target-list").fetchSemanticsNodes().isEmpty()}
            }
            assertEquals(listOf(ids[2],ids[0],ids[1]),detail(id).items.map{it.id})
            click("Saved playlists");description("Open playlist UI mix");click("Rename playlist")
            compose.onNodeWithTag("playlist-name").performTextReplacement("Renamed UI mix");direct("Save playlist")
            waitFor("rename not saved"){detail(id).playlist.name=="Renamed UI mix"}
            compose.onNodeWithTag("saved-playlist-list").performScrollToNode(hasContentDescription("Move ${names[0]} up in playlist"))
            description("Move ${names[0]} up in playlist")
            waitFor("move not saved"){detail(id).items.first().id==ids[0]}
            compose.onNodeWithTag("saved-playlist-list").performScrollToNode(hasContentDescription("Remove ${names[1]} from playlist"))
            description("Remove ${names[1]} from playlist")
            waitFor("membership removal not saved"){detail(id).items.size==2}
            assertNotNull(runBlocking{library.find(ids[1])})
            val player=main{engine.player}
            click("Play playlist")
            waitFor("saved order not playing"){main{engine.player.isPlaying && engine.currentId==ids[0] && engine.player.videoSize.width>0}}
            assertSame(player,main{engine.player});assertEquals(listOf(ids[0],ids[2]),main{engine.queue.value.items.map{it.id}})
            main{engine.next()};waitFor("next from saved queue"){main{engine.currentId==ids[2]&&engine.player.isPlaying}}
            main{engine.previous()};waitFor("previous from saved queue"){main{engine.currentId==ids[0]&&engine.player.isPlaying}}
            waitFor("duration unavailable"){main{engine.player.duration>1000}}
            main{engine.seekTo(engine.player.duration-200)}
            waitFor("natural completion did not advance saved queue"){main{engine.currentId==ids[2]&&engine.player.isPlaying}}
            main{engine.pause();engine.seekTo(5000)}
            compose.onNodeWithContentDescription("Enter fullscreen").performClick()
            scenario.recreate()
            waitFor("recreation lost saved queue/player"){main{engine.currentId==ids[2]&&!engine.player.playWhenReady&&engine.player.playbackState==Player.STATE_READY}}
            assertSame(player,main{engine.player});assertEquals(listOf(ids[0],ids[2]),detail(id).items.map{it.id})
            lateinit var activity:MainActivity
            scenario.onActivity {activity=it;assertTrue(ViewModelProvider(it)[AppViewModel::class.java].state.value.fullscreen);assertTrue(it.enterLocalVideoPip())}
            waitFor("saved queue PiP entry"){main{activity.isInPictureInPictureMode&&engine.pictureInPicture}}
            compose.waitForIdle()
            QueueNativePipTools.expand(instrument,activity,::waitFor)
            waitFor("saved queue paused video after PiP expansion"){main{!activity.isInPictureInPictureMode && engine.player.playbackState==Player.STATE_READY && !engine.player.playWhenReady && engine.player.videoSize.width>0}}
            assertSame(player,main{engine.player});assertTrue(main{kotlin.math.abs(player.currentPosition-5000)<300});assertNull(main{player.playerError})
            assertEquals(listOf(ids[0],ids[2]),main{engine.queue.value.items.map{it.id}})
            // Queue edits/deleting the definition do not mutate the other ownership domain.
            main{engine.moveQueueItem(ids[0],1)}
            assertEquals(listOf(ids[0],ids[2]),detail(id).items.map{it.id})
            runBlocking{repo.removePlaylist(id)}
            assertEquals(2,main{engine.player.mediaItemCount});ids.forEach{assertNotNull(runBlocking{library.find(it)})}
        }
    }
    @Test fun missingMemberIsExplainedAndSkippedWithoutDeletingItsSavedReference(){
        val id="playlist-ui-missing-definition";created+=id
        val missing=MediaRecord("playlist-ui-missing",LocalUri("content://com.youplayertube.app.test.fixtures/not-there.mp4?playlist-ui=missing"),"Missing saved file",MediaKind.VIDEO,1)
        runBlocking{library.save(missing);repo.savePlaylist(Playlist(id,"Missing saved mix",1));repo.addLocalPlaylistItems(id,listOf(missing.id,ids[0]))}
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            scenario.onActivity{ViewModelProvider(it)[AppViewModel::class.java].select(MainTab.LIBRARY)}
            click("Saved playlists");description("Open playlist Missing saved mix")
            compose.onNodeWithTag("saved-playlist-list").performScrollToNode(hasContentDescription("Locate file for playlist item Missing saved file"))
            waitFor("missing access state not reported"){
                var access:FileAvailability?=null
                scenario.onActivity{access=ViewModelProvider(it)[AppViewModel::class.java].state.value.availability[missing.id]?.second}
                access==FileAvailability.MISSING
            }
            compose.onNodeWithText(FileAvailability.MISSING.message).performScrollTo().assertIsDisplayed()
            scenario.onActivity {
                val model=ViewModelProvider(it)[AppViewModel::class.java]
                model.beginRelink(missing)
                model.selectedDocument("content://com.youplayertube.app.test.fixtures/not-readable.mp4")
            }
            var recoveryMessage:String?=null
            waitFor("failed relink result was not published"){
                scenario.onActivity{recoveryMessage=ViewModelProvider(it)[AppViewModel::class.java].state.value.importMessage}
                recoveryMessage?.startsWith("Could not relink.")==true
            }
            val message=requireNotNull(recoveryMessage)
            compose.onNodeWithTag("saved-playlist-list").performScrollToNode(hasText(message))
            compose.onNode(hasText(message) and hasAnyAncestor(hasTestTag("saved-playlist-list"))).performScrollTo().assertIsDisplayed()
            assertEquals(missing.source,runBlocking{library.find(missing.id)}!!.source)
            click("Play playlist")
            waitFor("missing member did not advance to readable video"){main{engine.currentId==ids[0]&&engine.player.isPlaying&&engine.player.videoSize.width>0}}
            assertTrue(main{engine.queue.value.failures.containsKey(missing.id)})
            assertEquals(listOf(missing.id,ids[0]),detail(id).items.map{it.id});assertNotNull(runBlocking{library.find(missing.id)})
        }
    }
    @Test fun recoveryLabelsAndEditingTargetsWorkAtTwoHundredPercentInBothOrientations(){
        val oldFont=shell("settings get system font_scale")
        val id="playlist-ui-accessible";created+=id
        runBlocking{repo.savePlaylist(Playlist(id,"Accessible saved mix",1));repo.addLocalPlaylistItems(id,listOf(ids[0],ids[1]))}
        try {
            shell("settings put system font_scale 2.0")
            ActivityScenario.launch(MainActivity::class.java).use{scenario->
                scenario.onActivity{ViewModelProvider(it)[AppViewModel::class.java].select(MainTab.LIBRARY)}
                click("Saved playlists");description("Open playlist Accessible saved mix")
                for(orientation in listOf(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)){
                    scenario.onActivity{it.requestedOrientation=orientation}
                    waitFor("requested layout unavailable"){
                        var ok=false;scenario.onActivity{ok=it.resources.configuration.orientation==if(orientation==ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)Configuration.ORIENTATION_PORTRAIT else Configuration.ORIENTATION_LANDSCAPE};ok
                    }
                    scenario.onActivity{assertEquals(2f,it.resources.configuration.fontScale,0.01f)}
                    for(label in listOf("Move ${names[1]} up in playlist","Remove ${names[0]} from playlist","Locate file for playlist item ${names[0]}")){
                        compose.onNodeWithTag("saved-playlist-list").performScrollToNode(hasContentDescription(label))
                        val node=compose.onNodeWithContentDescription(label);node.performScrollTo().assertIsDisplayed()
                        val bounds=node.getUnclippedBoundsInRoot();assertTrue(bounds.right-bounds.left>=48.dp);assertTrue(bounds.bottom-bounds.top>=48.dp)
                    }
                }
                // Removing a Library row cascades only its membership and refreshes live detail.
                runBlocking{library.removeMetadata(ids[1])}
                waitFor("removed Library entry still in saved definition"){detail(id).items.map{it.id}==listOf(ids[0])}
                click("Delete playlist");compose.onNodeWithText("Delete saved playlist").assertIsDisplayed();direct("Cancel")
                click("Rename playlist");compose.onNodeWithTag("playlist-name").assertIsDisplayed();direct("Cancel")
                click("Delete playlist");direct("Delete saved playlist")
                waitFor("delete not observed"){catalog().none{it.playlist.id==id}}
                assertNotNull(runBlocking{library.find(ids[0])})
            }
        } finally {if(oldFont=="null")shell("settings delete system font_scale") else shell("settings put system font_scale $oldFont")}
    }
}
