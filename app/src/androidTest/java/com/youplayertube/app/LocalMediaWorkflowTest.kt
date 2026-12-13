package com.youplayertube.app

import androidx.media3.common.*
import androidx.media3.exoplayer.ExoPlayer
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.YouPlayerTubeDatabase
import com.youplayertube.app.domain.*
import com.youplayertube.app.platform.AndroidDocumentAccess
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.Test
import org.junit.Assert.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class LocalMediaWorkflowTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private fun source(file: String) = LocalUri("content://com.youplayertube.app.test.fixtures/$file")

    private fun trace(stage: String) {
        instrumentation.sendStatus(2, android.os.Bundle().apply { putString("stream", "Local workflow checkpoint: $stage\n") })
    }
    @Test fun realContentMetadataImportRoomReopenAndDuplicate() = runBlocking {
        val name = "local-workflow-test.db"
        context.deleteDatabase(name) // Isolated test database only, never production library.
        var db = Room.databaseBuilder(context,YouPlayerTubeDatabase::class.java,name).build()
        try {
            val android = AndroidDocumentAccess(context)
            // Test provider does not offer persistable SAF grants. Actual picker/grant retention is a device checklist item.
            val access = object : LocalDocumentAccess {
                override suspend fun inspect(source: LocalUri): LocalDocument {
                    trace("reading ${source.uri}")
                    return android.inspect(source).also { trace("metadata read: ${it.kind}") }
                }
                override fun retainRead(source: LocalUri) = false
                override fun releaseRead(source: LocalUri) = error("No grant acquired")
            }
            val repository = RoomLibraryRepository { db }
            val importer = LocalMediaImporter(access,repository)
            trace("begin audio import")
            val audio = importer.import(source("tone.wav").uri) as ImportResult.Imported
            trace("audio saved; begin video import")
            val video = importer.import(source("clip.mp4").uri) as ImportResult.Imported
            assertEquals(MediaKind.AUDIO,audio.record.kind); assertEquals(MediaKind.VIDEO,video.record.kind)
            assertTrue(audio.record.durationMs!! > 0); assertTrue(video.record.sizeBytes!! > 0)
            trace("video saved; reimport")
            importer.import(source("tone.wav").uri)
            trace("reopen database")
            db.close(); db = Room.databaseBuilder(context,YouPlayerTubeDatabase::class.java,name).build()
            val data = withTimeout(15_000) { repository.observe(LibraryQuery()).filterIsInstance<LoadState.Ready<LibraryData>>().first().value }
            assertEquals(2,data.items.size); assertEquals(1,data.summary.music); assertEquals(1,data.summary.videos)
            assertEquals(audio.record.source,repository.find(audio.record.id)!!.source)
        } finally { db.close(); context.deleteDatabase(name) }
    }
    @Test fun deniedOrMissingContentDoesNotSaveAnEntry() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context,YouPlayerTubeDatabase::class.java).build()
        try {
            val repository = RoomLibraryRepository { db }
            val result = LocalMediaImporter(AndroidDocumentAccess(context),repository).import("content://missing.authority/media/no-file")
            assertTrue(result is ImportResult.Failed)
            val data = withTimeout(15_000) { repository.observe(LibraryQuery()).filterIsInstance<LoadState.Ready<LibraryData>>().first().value }
            assertTrue(data.items.isEmpty())
        } finally { db.close() }
    }
    @Test fun media3ActuallyDecodesLocalAudioAndSeeks() {
        val ready = CountDownLatch(1)
        val playing = CountDownLatch(1)
        val seeked = CountDownLatch(1)
        val failure = AtomicReference<PlaybackException>()
        lateinit var player: ExoPlayer
        instrumentation.runOnMainSync {
            player = ExoPlayer.Builder(context).build()
            player.addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) { if (state == Player.STATE_READY) ready.countDown() }
                override fun onIsPlayingChanged(value: Boolean) { if (value) playing.countDown() }
                override fun onPositionDiscontinuity(old: Player.PositionInfo, new: Player.PositionInfo, reason: Int) {
                    if (reason == Player.DISCONTINUITY_REASON_SEEK && new.positionMs >= 1000) seeked.countDown()
                }
                override fun onPlayerError(error: PlaybackException) { failure.set(error); ready.countDown(); playing.countDown() }
            })
            player.setMediaItem(MediaItem.fromUri(source("tone.wav").uri)); player.prepare(); player.play()
        }
        try {
            assertTrue("Player did not become ready",ready.await(20,TimeUnit.SECONDS))
            assertTrue("Audio did not start",playing.await(20,TimeUnit.SECONDS))
            assertNull(failure.get())
            instrumentation.runOnMainSync {
                assertTrue(player.duration >= 1900); player.pause(); player.seekTo(1000)
                assertFalse(player.playWhenReady)
            }
            assertTrue("Seek not applied",seeked.await(10,TimeUnit.SECONDS))
        } finally { instrumentation.runOnMainSync { player.release() } }
    }
}
