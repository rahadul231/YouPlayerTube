package com.youplayertube.app

import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.platform.app.InstrumentationRegistry
import com.youplayertube.app.data.RoomLibraryRepository
import com.youplayertube.app.data.local.*
import com.youplayertube.app.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import org.junit.*
import org.junit.Assert.*

class LibraryBrowseDatabaseTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var db: YouPlayerTubeDatabase
    private lateinit var repo: RoomLibraryRepository
    private fun record(n: Int): MediaRecord {
        val id = n.toString().padStart(4, '0')
        val title = when (n) {
            8 -> "100%_Live.wav"
            9 -> "নতুন গান.flac"
            else -> "Title ${n / 3}.wav"
        }
        return MediaRecord(id, LocalUri("content://documents/library/$id"), title,
            if (n % 2 == 0) MediaKind.AUDIO else MediaKind.VIDEO, (n / 4).toLong())
    }
    @Before fun open() {
        db = Room.inMemoryDatabaseBuilder(context, YouPlayerTubeDatabase::class.java)
            .openHelperFactory(PreservingOpenHelperFactory()).build()
        repo = RoomLibraryRepository { db }
    }
    @After fun close() { db.close() }
    private suspend fun page(query: LibraryQuery) = withTimeout(15_000) {
        repo.observe(query).filterIsInstance<LoadState.Ready<LibraryData>>().first().value
    }
    @Test fun everyEntryBeyondOneThousandIsReachableInEachStableSortAndLiteralSearch() = runBlocking {
        val records = (0 until 1005).map(::record)
        db.withTransaction { records.forEach { db.library().save(it.toEntity()) } }
        for (sort in LibrarySort.entries) {
            val expected = when (sort) {
                LibrarySort.NAME -> records.sortedWith(compareBy<MediaRecord> { it.title.lowercase() }.thenBy { it.id })
                LibrarySort.DATE -> records.sortedWith(compareByDescending<MediaRecord> { it.createdAt }.thenBy { it.id })
                LibrarySort.TYPE -> records.sortedWith(compareBy<MediaRecord> { it.kind.name }.thenBy { it.id })
            }
            val ids = mutableListOf<String>()
            for (offset in 0 until records.size step 50) {
                val data = page(LibraryQuery(sort, limit = 50, offset = offset))
                assertEquals(1005, data.totalMatches)
                assertTrue(data.items.size in 1..50)
                ids += data.items.map { it.id }
            }
            assertEquals(expected.map { it.id }, ids)
            assertEquals(1005, ids.toSet().size)
            assertTrue(page(LibraryQuery(sort, limit = 50, offset = 1050)).items.isEmpty())
        }
        assertEquals("0008", page(LibraryQuery(text = "%_")).items.single().id)
        assertEquals("0009", page(LibraryQuery(text = "নতুন")).items.single().id)
        assertTrue(page(LibraryQuery(text = "tItLe 12")).items.all { it.title.startsWith("Title 12") })
        assertEquals(0, page(LibraryQuery(text = "definitely absent")).totalMatches)
        assertEquals(1005, page(LibraryQuery()).totalMatches)
        assertEquals(1005, db.library().all().size)
    }
    @Test fun unchangedCountRelinkRefreshesSearchAndSelectedIdentityWithoutReclassifying() = runBlocking {
        val original = record(1); assertEquals(WriteResult.Saved, repo.save(original))
        repo.savePlaylist(Playlist("browse-list", "Saved association", 1))
        repo.addToPlaylist("browse-list", original.id)
        val initial = CompletableDeferred<Unit>()
        val observed = async(start = CoroutineStart.UNDISPATCHED) {
            repo.observe(LibraryQuery(text = "Recovered")).filterIsInstance<LoadState.Ready<LibraryData>>()
                .onEach { if (it.value.totalMatches == 0) initial.complete(Unit) }
                .first { it.value.totalMatches == 1 }.value
        }
        // Ensure the count-preserving title/source mutation invalidates the observer.
        withTimeout(15_000) { initial.await() }
        val replacement = original.copy(source = LocalUri("content://documents/recovered/one"),
            title = "Recovered filename.wav", updatedAt = original.createdAt + 1)
        assertEquals(RelinkResult.Saved, repo.relinkLocal(original.source as LocalUri, replacement))
        val data = withTimeout(15_000) { observed.await() }
        assertEquals(original.id, data.items.single().id)
        assertEquals(original.createdAt, data.items.single().createdAt)
        assertEquals(listOf(original.id), db.library().entries("browse-list").map { it.mediaId })
        assertEquals(1, db.library().all().size)
        assertEquals(WriteResult.Saved, repo.removeMetadata(original.id))
        assertEquals(0, page(LibraryQuery(text = "Recovered")).totalMatches)
    }
    @Test fun moreThanOneHundredRowsAndTheirSortedPagesSurviveRealDatabaseReopen() = runBlocking {
        val name = "browse-reopen-fixture.db"
        context.deleteDatabase(name) // Dedicated test file only; never production Library.
        val expected = (0 until 151).map(::record)
        try {
            YouPlayerTubeDatabase.open(context, name).let { disk ->
                try { disk.withTransaction { expected.forEach { disk.library().save(it.toEntity()) } } }
                finally { disk.close() }
            }
            YouPlayerTubeDatabase.open(context, name).let { disk ->
                try {
                    val reopened = RoomLibraryRepository { disk }
                    val data = withTimeout(15_000) {
                        reopened.observe(LibraryQuery(LibrarySort.DATE, limit = 50, offset = 100))
                            .filterIsInstance<LoadState.Ready<LibraryData>>().first().value
                    }
                    assertEquals(151, data.totalMatches)
                    assertEquals(50, data.items.size)
                    assertEquals(expected.sortedWith(compareByDescending<MediaRecord> { it.createdAt }.thenBy { it.id })
                        .drop(100).take(50).map { it.id }, data.items.map { it.id })
                } finally { disk.close() }
            }
        } finally { context.deleteDatabase(name) }
    }
}
