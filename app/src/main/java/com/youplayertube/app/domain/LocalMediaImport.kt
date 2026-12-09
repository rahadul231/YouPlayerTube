package com.youplayertube.app.domain

import java.security.MessageDigest
import kotlinx.coroutines.CancellationException

/** Platform boundary: only a user-selected SAF document; never an arbitrary URL. */
data class LocalDocument(val title: String, val kind: MediaKind, val mime: String?,
    val durationMs: Long?, val sizeBytes: Long?)
interface LocalDocumentAccess {
    suspend fun inspect(source: LocalUri): LocalDocument
    /** Returns true only when a new durable grant was acquired. */
    fun retainRead(source: LocalUri): Boolean
    fun releaseRead(source: LocalUri)
}
sealed interface ImportResult {
    data class Imported(val record: MediaRecord) : ImportResult
    data class Failed(val message: String) : ImportResult
}
fun localMediaId(source: LocalUri): String = "local-" + MessageDigest.getInstance("SHA-256")
    .digest(source.uri.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
fun localPlaybackSource(record: MediaRecord): LocalUri? = record.source as? LocalUri

class LocalMediaImporter(private val access: LocalDocumentAccess, private val library: LibraryRepository,
    private val now: () -> Long = System::currentTimeMillis) {
    suspend fun import(uri: String): ImportResult {
        var acquired = false
        var source: LocalUri? = null
        try {
            val local = LocalUri(uri); source = local
            val metadata = access.inspect(local)
            require(metadata.kind == MediaKind.AUDIO || metadata.kind == MediaKind.VIDEO)
            acquired = access.retainRead(local)
            val id = localMediaId(local)
            val existing = library.find(id)
            val timestamp = now().coerceAtLeast(existing?.updatedAt ?: 0)
            val record = MediaRecord(id, local, metadata.title, metadata.kind,
                createdAt = existing?.createdAt ?: timestamp, updatedAt = timestamp,
                mime = metadata.mime, durationMs = metadata.durationMs, sizeBytes = metadata.sizeBytes)
            when (library.save(record)) {
                WriteResult.Saved -> { acquired = false; return ImportResult.Imported(record) }
                is WriteResult.Failed -> return ImportResult.Failed("Import could not be saved. Existing library data is unchanged. Try again.")
            }
        } catch (cause: Exception) {
            if (cause is CancellationException) throw cause
            return ImportResult.Failed("Could not import this file. It may be damaged, use an unsupported container, or lack lasting read access. Choose another readable audio/video file; existing entries are kept.")
        } finally {
            // Roll back only a newly acquired grant, never an existing library item's grant.
            if (acquired && source != null) runCatching { access.releaseRead(source) }
        }
    }
}
