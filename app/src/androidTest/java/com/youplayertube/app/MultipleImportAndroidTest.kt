package com.youplayertube.app

import android.app.Activity
import android.app.Instrumentation
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.content.pm.ActivityInfo
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.local.YouPlayerTubeDatabase
import com.youplayertube.app.domain.*
import com.youplayertube.app.ui.AppViewModel
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.abs

/** Real grant/metadata/Room/UI tests. Only the external picker result is controlled. */
class MultipleImportAndroidTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrument get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrument.targetContext
    private val container get()=(context.applicationContext as YouPlayerTubeApplication).container
    private val control=Uri.parse("content://com.youplayertube.app.test.recovery.control")
    private val uris=mutableListOf<Uri>()
    private fun <T> main(block:()->T):T {val result=AtomicReference<T>();instrument.runOnMainSync{result.set(block())};return result.get()}
    private fun waitFor(label:String,block:()->Boolean){try{compose.waitUntil(60_000,block)}catch(cause:Throwable){throw AssertionError(label,cause)}}
    private fun shell(command:String)=ParcelFileDescriptor.AutoCloseInputStream(instrument.uiAutomation.executeShellCommand(command)).bufferedReader().use{it.readText().trim()}
    private fun create(name:String,asset:String):Uri {
        context.contentResolver.call(control,"create",name,Bundle().apply{putString("asset",asset)})
        context.contentResolver.call(control,"grant",name,null)
        return Uri.parse("content://com.youplayertube.app.test.recovery/$name").also{uris+=it}
    }
    private fun three()=listOf(create("multi-a.wav","tone-long.wav"),create("multi-b.mp4","clip-wide.mp4"),create("multi-c.flac","formats/sample.flac"))
    private fun result(selected:List<Uri>,single:Boolean=false):Intent = Intent().apply {
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        if(single)data=selected.single() else clipData=ClipData.newRawUri("Selected test documents",selected.first()).also{clip->selected.drop(1).forEach{clip.addItem(ClipData.Item(it))}}
    }
    private fun model(scenario:ActivityScenario<MainActivity>):AppViewModel {lateinit var model:AppViewModel;scenario.onActivity{model=ViewModelProvider(it)[AppViewModel::class.java]};return model}
    private fun pick(response:Intent?,code:Int=Activity.RESULT_OK,action:()->Unit):Intent {
        val request=AtomicReference<Intent>();var launches=0
        val monitor=object:Instrumentation.ActivityMonitor(){override fun onStartActivity(intent:Intent):Instrumentation.ActivityResult? {
            if(intent.action!=Intent.ACTION_OPEN_DOCUMENT)return null
            launches++;request.set(Intent(intent));return Instrumentation.ActivityResult(code,response)
        }}
        instrument.addMonitor(monitor)
        try {action();waitFor("picker was not launched"){request.get()!=null};assertEquals(1,launches);return request.get()}
        finally{instrument.removeMonitor(monitor)}
    }
    private fun openLibrary(){compose.onNode(hasText("Library") and hasClickAction()).performClick()}
    private fun importClick(){compose.onNodeWithText("Import audio or video").performScrollTo().performClick()}
    private fun rows(selected:List<Uri>)=runBlocking{selected.map{container.library.findLocal(LocalUri(it.toString()))}}
    @Before fun setup(){shell("input keyevent 224");shell("wm dismiss-keyguard");main{container.playback.close()};runBlocking{container.preferences.setBackgroundPlayback(false)}}
    @After fun cleanup(){
        main{container.playback.close()}
        runBlocking{uris.forEach{uri->container.library.findLocal(LocalUri(uri.toString()))?.let{container.library.removeMetadata(it.id)}};container.preferences.setBackgroundPlayback(false)}
        uris.forEach{uri->runCatching{context.contentResolver.releasePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)};context.contentResolver.call(control,"revoke",uri.lastPathSegment,null)}
    }
    @Test fun threeFilesFromOnePickerResultRetainAllGrantsAndReopenInRoom() {
        val selected=three()
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            val vm=model(scenario);openLibrary();val request=pick(result(selected)){importClick()}
            assertTrue(request.getBooleanExtra(Intent.EXTRA_ALLOW_MULTIPLE,false));assertArrayEquals(arrayOf("*/*"),request.getStringArrayExtra(Intent.EXTRA_MIME_TYPES));assertEquals("*/*",request.type)
            waitFor("three imports did not complete"){!vm.state.value.importing&&vm.state.value.importResults.size==3}
            assertEquals("3 imported · 0 already in Library · 0 failed",vm.state.value.importMessage)
            assertEquals(listOf(MediaKind.AUDIO,MediaKind.VIDEO,MediaKind.AUDIO),rows(selected).map{it!!.kind})
            for(uri in selected)assertTrue(context.contentResolver.persistedUriPermissions.any{it.uri==uri&&it.isReadPermission})
            val db=YouPlayerTubeDatabase.open(context)
            try {for(record in rows(selected))runBlocking{assertEquals(record!!.title,db.library().find(record.id)!!.title)}}finally{db.close()}
            scenario.recreate();assertEquals(3,model(scenario).state.value.importResults.size)
            compose.onNodeWithText("View import results (3)").performScrollTo().performClick()
            compose.onNodeWithTag("import-results").performScrollToNode(hasText("3. multi-c.flac"));compose.onNodeWithText("3. multi-c.flac").assertIsDisplayed()
            compose.onNodeWithContentDescription("Close import results").performClick()
        }
    }
    @Test fun mixedExistingDamagedAndGoodFilesReportIndividuallyAndKeepSuccesses() {
        val selected=listOf(create("multi-existing.wav","tone-long.wav"),create("multi-broken.mp4","formats/damaged.mp4"),create("multi-good.mp4","clip-wide.mp4"))
        val original=runBlocking{container.importer.import(selected.first().toString()) as ImportResult.Imported}.record
        val oldFont=shell("settings get system font_scale")
        try {ActivityScenario.launch(MainActivity::class.java).use{scenario->
            val vm=model(scenario);openLibrary();pick(result(selected)){importClick()}
            waitFor("partial batch did not finish"){!vm.state.value.importing&&vm.state.value.importResults.size==3}
            assertEquals("1 imported · 1 already in Library · 1 failed",vm.state.value.importMessage)
            assertEquals(original.id,rows(selected)[0]!!.id);assertEquals(original.createdAt,rows(selected)[0]!!.createdAt)
            assertNull(rows(selected)[1]);assertNotNull(rows(selected)[2]);assertFalse(context.contentResolver.persistedUriPermissions.any{it.uri==selected[1]})
            assertEquals("multi-broken.mp4",vm.state.value.importResults[1].displayName)
            compose.onNodeWithText("View import results (3)").performScrollTo().performClick()
            shell("settings put system font_scale 2.0");scenario.onActivity{it.requestedOrientation=ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE}
            waitFor("landscape font layout"){context.resources.configuration.fontScale==2f&&context.resources.configuration.orientation==android.content.res.Configuration.ORIENTATION_LANDSCAPE&&
                runCatching{val b=compose.onNodeWithTag("import-results").fetchSemanticsNode().boundsInRoot;b.width>b.height&&b.height>0}.getOrDefault(false)}
            compose.waitForIdle()
            for(title in listOf("2. multi-broken.mp4","3. multi-good.mp4")) {
                // Materialize the lazy item, then bring the actual heading into view.
                // A long error row is taller than this 200% landscape viewport.
                compose.onNodeWithTag("import-results").performScrollToNode(hasText(title))
                compose.onNodeWithText(title).performScrollTo().assertIsDisplayed()
                instrument.sendStatus(2,Bundle().apply{putString("stream","IMPORT_RESULTS_LANDSCAPE heading=$title bounds=${compose.onNodeWithText(title).fetchSemanticsNode().boundsInRoot} fontScale=${context.resources.configuration.fontScale}\n")})
            }
            compose.onNodeWithContentDescription("Close import results").assertIsDisplayed()
            val bounds=compose.onNodeWithContentDescription("Close import results").fetchSemanticsNode().touchBoundsInRoot
            val minimum=with(compose.density){androidx.compose.ui.unit.Dp(48f).toPx()};assertTrue(bounds.width+.5>=minimum&&bounds.height+.5>=minimum)
        }}finally{shell("settings put system font_scale ${oldFont.toFloatOrNull() ?: 1f}")}
    }
    @Test fun oneFileAndCancelledSelectionStillWorkWithoutDuplicateRows() {
        val selected=listOf(create("multi-single.wav","tone-long.wav"))
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            val vm=model(scenario);openLibrary();pick(result(selected,true)){importClick()}
            waitFor("single file"){!vm.state.value.importing&&vm.state.value.importResults.size==1}
            val original=rows(selected).single()!!;assertEquals("Imported: multi-single.wav",vm.state.value.importMessage)
            pick(result(selected,true)){importClick()};waitFor("duplicate refresh"){!vm.state.value.importing&&vm.state.value.importMessage?.startsWith("Already in Library:")==true}
            assertEquals(original.id,rows(selected).single()!!.id)
            val before=vm.state.value.importResults;pick(null,Activity.RESULT_CANCELED){importClick()};compose.waitForIdle()
            assertEquals(before,vm.state.value.importResults);assertFalse(vm.state.value.importing)
        }
    }
    @Test fun importingThreeKeepsExistingQueuePositionSelectionAndPreferences() {
        val current=create("multi-current.wav","tone-long.wav");val selected=three()
        val existing=runBlocking{container.importer.import(current.toString()) as ImportResult.Imported}.record
        runBlocking{container.preferences.setLibrarySort(LibrarySort.TYPE)}
        ActivityScenario.launch(MainActivity::class.java).use{scenario->
            val vm=model(scenario);main{container.playback.startLibraryQueue(listOf(existing.id))}
            waitFor("existing queue"){main{container.playback.player.isPlaying}}
            main{container.playback.pause();container.playback.seekTo(4000)}
            waitFor("seek"){main{abs(container.playback.player.currentPosition-4000)<300}}
            val original=main{container.playback.player};openLibrary();main{vm.toggleQueueSelection(existing)}
            pick(result(selected)){importClick()};waitFor("batch"){!vm.state.value.importing&&vm.state.value.importResults.size==3}
            assertTrue(main{original===container.playback.player&&original.mediaItemCount==1&&container.playback.currentId==existing.id&&!original.playWhenReady&&abs(original.currentPosition-4000)<300})
            assertEquals(listOf(existing.id),vm.state.value.queueSelection);assertEquals(LibrarySort.TYPE,vm.state.value.sort);assertFalse(vm.state.value.backgroundPlayback)
        }
    }
}
