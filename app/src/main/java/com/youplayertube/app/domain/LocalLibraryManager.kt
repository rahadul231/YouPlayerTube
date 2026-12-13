package com.youplayertube.app.domain

import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit

enum class FileAvailability(val message: String) {
    UNCHECKED("File access has not been checked."),
    AVAILABLE("File is readable."),
    MISSING("File is missing or its provider cannot find it. Locate the file to restore access."),
    ACCESS_LOST("Read access was lost. Locate the file to grant access again."),
    UNAVAILABLE("File provider is unavailable. Retry, or locate a readable local copy.")
}
sealed interface RelinkResult { data object Saved : RelinkResult; data object Conflict : RelinkResult; data object Failed : RelinkResult }
data class LibraryChange(val changed: Boolean, val message: String)

/** Metadata mutations never delete, rename, copy or write the original document. */
class LocalLibraryManager(private val access: LocalDocumentAccess, private val library: LibraryRepository,
    private val mutation: Mutex = Mutex(), private val invalidatePlayback: suspend (String) -> Unit = {},
    private val now: () -> Long = System::currentTimeMillis) {
    private val probes = Semaphore(2)
    suspend fun availability(item: MediaRecord): FileAvailability = probes.withPermit {
        val source = item.source as? LocalUri ?: return@withPermit FileAvailability.UNCHECKED
        access.availability(source)
    }
    suspend fun remove(id: String): LibraryChange = mutation.withLock {
        try {
            val old = library.find(id) ?: return@withLock LibraryChange(false, "This entry is no longer in Library.")
            // Complete commit + playback invalidation together even if the screen is disposed.
            withContext(NonCancellable) {
                when (library.removeMetadata(id)) {
                    is WriteResult.Failed -> LibraryChange(false, "Removal could not be saved. Your entry and original file are kept.")
                    WriteResult.Saved -> finish(old, "Removed from Library. The original file was not deleted.")
                }
            }
        } catch (cause: Exception) { failure(cause, "Removal failed. Retry; no original file was deleted.") }
    }
    suspend fun relink(id: String, uri: String): LibraryChange = mutation.withLock {
        var acquired = false
        var selected: LocalUri? = null
        try {
            val old = library.find(id) ?: return@withLock LibraryChange(false, "This entry is no longer in Library.")
            val original = old.source as? LocalUri ?: return@withLock LibraryChange(false, "Only imported local files can be located.")
            val source = LocalUri(uri); selected = source
            val metadata = access.inspect(source)
            require(metadata.kind == MediaKind.AUDIO || metadata.kind == MediaKind.VIDEO)
            require(old.kind == MediaKind.UNKNOWN || old.kind == metadata.kind)
            acquired = access.retainRead(source)
            val replacement = old.copy(source = source, title = metadata.title, kind = metadata.kind,
                updatedAt = now().coerceAtLeast(old.updatedAt), mime = metadata.mime,
                durationMs = metadata.durationMs, sizeBytes = metadata.sizeBytes)
            withContext(NonCancellable) {
                when (library.relinkLocal(original, replacement)) {
                    RelinkResult.Conflict -> LibraryChange(false, "That file is already used by another Library entry. Both entries are kept. Choose another file, or remove the unwanted entry.")
                    RelinkResult.Failed -> LibraryChange(false, "Relink could not be saved. The original entry is kept. Retry.")
                    RelinkResult.Saved -> {
                        acquired = false
                        finish(old.takeIf { original != source }, "File relinked. Library identity and collections are preserved. Play to reopen it.", id)
                    }
                }
            }
        } catch (cause: Exception) { failure(cause, "Could not relink. Choose a readable file of the same media type. The original entry is kept.") }
        finally {
            if (acquired && selected != null) withContext(NonCancellable) {
                // A failing database lookup must keep the grant, not revoke access blindly.
                runCatching { if (library.findLocal(selected) == null) access.releaseRead(selected) }
            }
        }
    }
    private suspend fun finish(old: MediaRecord?, message: String, id: String = requireNotNull(old).id): LibraryChange = withContext(NonCancellable) {
        try { invalidatePlayback(id) }
        catch (_: Exception) { return@withContext LibraryChange(true, "$message Stop playback before reopening this item.") }
        val source = old?.source as? LocalUri
        if (source != null) runCatching { if (library.findLocal(source) == null) access.releaseRead(source) }
        LibraryChange(true, message)
    }
    private fun failure(cause: Exception, message: String): LibraryChange {
        if (cause is CancellationException) throw cause
        return LibraryChange(false, message)
    }
}
