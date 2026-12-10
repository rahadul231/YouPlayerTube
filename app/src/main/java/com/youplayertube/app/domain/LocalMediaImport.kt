package com.youplayertube.app.domain

import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Platform boundary: only a user-selected SAF document; never an arbitrary URL. */
data class LocalDocument(val title: String, val kind: MediaKind, val mime: String?,
    val durationMs: Long?, val sizeBytes: Long?)
interface LocalDocumentAccess {
    suspend fun inspect(source: LocalUri): LocalDocument
    suspend fun displayName(source: LocalUri): String? = null
    suspend fun availability(source: LocalUri): FileAvailability = FileAvailability.UNCHECKED
    /** Returns true only when a new durable grant was acquired. */
    fun retainRead(source: LocalUri): Boolean
    fun releaseRead(source: LocalUri)
}
sealed interface ImportResult {
    data class Imported(val record: MediaRecord, val alreadyInLibrary: Boolean = false) : ImportResult
    data class Failed(val message: String) : ImportResult
}
data class DocumentImportOutcome(val displayName: String, val result: ImportResult)
data class ImportProgress(val completed: Int, val total: Int)
data class ImportBatch(val outcomes: List<DocumentImportOutcome>, val repeatedSelections: Int = 0) {
    val imported get() = outcomes.count { it.result is ImportResult.Imported && !it.result.alreadyInLibrary }
    val existing get() = outcomes.count { it.result is ImportResult.Imported && it.result.alreadyInLibrary }
    val failed get() = outcomes.count { it.result is ImportResult.Failed }
}
fun localMediaId(source: LocalUri): String = "local-" + MessageDigest.getInstance("SHA-256")
    .digest(source.uri.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
fun localPlaybackSource(record: MediaRecord): LocalUri? = record.source as? LocalUri

class LocalMediaImporter(private val access: LocalDocumentAccess, private val library: LibraryRepository,
    private val mutation: Mutex = Mutex(),
    private val now: () -> Long = System::currentTimeMillis) {
    suspend fun import(uri: String): ImportResult = mutation.withLock { importLocked(uri) }
    /** Each document commits independently. Cancellation never rolls back earlier successes. */
    suspend fun importMany(uris: List<String>, onProgress: (ImportProgress) -> Unit = {}): ImportBatch {
        val unique = uris.distinct()
        val outcomes = mutableListOf<DocumentImportOutcome>()
        onProgress(ImportProgress(0,unique.size))
        for ((index,uri) in unique.withIndex()) {
            val result = import(uri)
            val label = if (result is ImportResult.Imported) result.record.title else try {
                access.displayName(LocalUri(uri))
            } catch (cause: Exception) {
                if (cause is CancellationException) throw cause
                null
            }
            outcomes += DocumentImportOutcome(label ?: "Selected file ${index+1}",result)
            onProgress(ImportProgress(index+1,unique.size))
        }
        return ImportBatch(outcomes.toList(),uris.size-unique.size)
    }
    private suspend fun importLocked(uri: String): ImportResult {
        var acquired = false
        var source: LocalUri? = null
        try {
            val local = LocalUri(uri); source = local
            val metadata = access.inspect(local)
            require(metadata.kind == MediaKind.AUDIO || metadata.kind == MediaKind.VIDEO)
            acquired = access.retainRead(local)
            val existing = library.findLocal(local)
            val preferred = localMediaId(local)
            // A relink retains its old ID. Reimporting the old URI must not overwrite it.
            val id = existing?.id ?: if (library.find(preferred) == null) preferred else "local-${java.util.UUID.randomUUID()}"
            val timestamp = now().coerceAtLeast(existing?.updatedAt ?: 0)
            val record = MediaRecord(id, local, metadata.title, metadata.kind,
                createdAt = existing?.createdAt ?: timestamp, updatedAt = timestamp,
                mime = metadata.mime, durationMs = metadata.durationMs, sizeBytes = metadata.sizeBytes)
            when (library.save(record)) {
                WriteResult.Saved -> { acquired = false; return ImportResult.Imported(record, existing != null) }
                is WriteResult.Failed -> return ImportResult.Failed("Import could not be saved. Existing library data is unchanged. Try again.")
            }
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            return ImportResult.Failed("Could not import this file. It may be damaged, use an unsupported container, or lack lasting read access. Choose another readable audio/video file; existing entries are kept.")
        } finally {
            // Roll back only a newly acquired grant, never an existing library item's grant.
            if (acquired && source != null) withContext(NonCancellable) {
                runCatching { if (library.findLocal(source) == null) access.releaseRead(source) }
            }
        }
    }
}
