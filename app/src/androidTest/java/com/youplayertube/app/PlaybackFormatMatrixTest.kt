package com.youplayertube.app

import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.Player
import com.youplayertube.app.ui.*
import com.youplayertube.app.domain.*
import com.youplayertube.app.platform.AndroidDocumentAccess
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*

class PlaybackFormatMatrixTest {
    private val instrument get() = InstrumentationRegistry.getInstrumentation()
    @Test fun representativeContainersParseAndDecodeInActualPlayer() {
        val formats = listOf("mp4" to "video/avc|audio/mp4a-latm", "mkv" to "video/avc|audio/mp4a-latm",
            "webm" to "video/x-vnd.on2.vp9|audio/opus", "mp3" to "audio/mpeg", "m4a" to "audio/mp4a-latm",
            "wav" to "audio/raw", "ogg" to "audio/vorbis", "flac" to "audio/flac")
        val access = AndroidDocumentAccess(instrument.targetContext)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            for ((extension, expected) in formats) {
                val source = LocalUri("content://com.youplayertube.app.test.fixtures/sample.$extension")
                val metadata = runBlocking { access.inspect(source) }
                val record = MediaRecord("format-$extension",source,"Sample $extension",metadata.kind,1)
                scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(record) }
                val deadline = System.currentTimeMillis()+15_000
                var actual = ""; var ready = false; var failure: Throwable? = null
                while (System.currentTimeMillis()<deadline && !ready && failure==null) {
                    scenario.onActivity {
                        val session = ViewModelProvider(it)[LocalPlaybackViewModel::class.java]
                        val p = session.player
                        if (session.currentId==record.id) {
                            failure=p.playerError
                            actual=listOfNotNull(p.videoFormat?.sampleMimeType,p.audioFormat?.sampleMimeType).joinToString("|")
                            ready=p.playbackState==Player.STATE_READY && p.isPlaying && actual==expected && (metadata.kind!=MediaKind.VIDEO || p.videoSize.width>0)
                        }
                    }
                    if (!ready) Thread.sleep(100)
                }
                assertNull("$extension decode failed",failure)
                assertTrue("$extension did not decode expected=$expected actual=$actual",ready)
                instrument.sendStatus(2,android.os.Bundle().apply { putString("stream","VERIFIED FORMAT $extension codecs=$actual\n") })
            }
        }
    }
    @Test fun damagedAndAsfContainersAreRejectedByActualExtractors() {
        val access=AndroidDocumentAccess(instrument.targetContext)
        for (name in listOf("damaged.mp4","sample.wmv")) {
            try { runBlocking { access.inspect(LocalUri("content://com.youplayertube.app.test.fixtures/$name")) }; fail("Unsupported fixture accepted: $name") }
            catch (_: Exception) { }
        }
        // Importer failures retain existing records/grants in LocalMediaImportTest; this checks actual extractors.
    }
    @Test fun unsupportedPlaybackReportsErrorAndKeepsLibraryEntry() {
        val context=instrument.targetContext
        val db=com.youplayertube.app.data.local.YouPlayerTubeDatabase.open(context)
        val repo=com.youplayertube.app.data.RoomLibraryRepository { db }
        val record=MediaRecord("unsupported-format-test",LocalUri("content://com.youplayertube.app.test.fixtures/sample.wmv"),"Unsupported fixture",MediaKind.VIDEO,1)
        runBlocking { assertEquals(WriteResult.Saved,repo.save(record)) }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.onActivity { ViewModelProvider(it)[AppViewModel::class.java].play(record) }
                var message: String?=null; val deadline=System.currentTimeMillis()+15_000
                while(message==null && System.currentTimeMillis()<deadline) {
                    scenario.onActivity { message=ViewModelProvider(it)[LocalPlaybackViewModel::class.java].state.value.error }
                    if(message==null) Thread.sleep(100)
                }
                assertNotNull("Expected useful unsupported-format error",message)
                assertEquals(record,runBlocking { repo.find(record.id) })
            }
        } finally { runBlocking { repo.removeMetadata(record.id) }; db.close() }
    }
}
