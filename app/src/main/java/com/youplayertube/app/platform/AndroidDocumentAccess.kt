package com.youplayertube.app.platform

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.youplayertube.app.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class AndroidDocumentAccess(context: Context) : LocalDocumentAccess {
    private val context = context.applicationContext
    private val resolver = this.context.contentResolver
    override suspend fun displayName(source: LocalUri): String? = withContext(Dispatchers.IO) {
        resolver.query(Uri.parse(source.uri), arrayOf(OpenableColumns.DISPLAY_NAME),null,null,null)?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                ?.trim()?.take(500)?.takeIf { it.isNotBlank() } else null
        }
    }
    override suspend fun inspect(source: LocalUri): LocalDocument = withContext(Dispatchers.IO) {
        val uri = Uri.parse(source.uri)
        var title: String? = null
        var size: Long? = null
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIndex >= 0 && !cursor.isNull(nameIndex)) title = cursor.getString(nameIndex)
                if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex).takeIf { it >= 0 }
            }
        }
        // Use the player's extractors, not a filename or the platform retriever's narrower container set.
        val reader = androidx.media3.exoplayer.MetadataRetriever.Builder(context,
            androidx.media3.common.MediaItem.fromUri(uri)).build()
        val groups = try { reader.retrieveTrackGroups().get(20, java.util.concurrent.TimeUnit.SECONDS) }
            finally { reader.close() }
        var video = false; var audio = false
        for (g in 0 until groups.length) for (i in 0 until groups[g].length) {
            val mime = groups[g].getFormat(i).sampleMimeType
            video = video || androidx.media3.common.MimeTypes.isVideo(mime)
            audio = audio || androidx.media3.common.MimeTypes.isAudio(mime)
        }
        require(video || audio) { "No audio/video tracks were found" }
        val duration = runCatching {
            val retriever = MediaMetadataRetriever()
            try { retriever.setDataSource(context, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?.takeIf { it >= 0 }
            } finally { retriever.release() }
        }.getOrNull()
        LocalDocument(title?.trim()?.take(500)?.takeIf { it.isNotBlank() } ?: "Imported media",
            if (video) MediaKind.VIDEO else MediaKind.AUDIO,
            resolver.getType(uri)?.takeIf { it.startsWith("audio/") || it.startsWith("video/") }, duration, size)
    }

    override suspend fun availability(source: LocalUri): FileAvailability = withContext(Dispatchers.IO) {
        try {
            resolver.openAssetFileDescriptor(Uri.parse(source.uri), "r")?.use { } ?: return@withContext FileAvailability.UNAVAILABLE
            FileAvailability.AVAILABLE
        } catch (_: SecurityException) { FileAvailability.ACCESS_LOST }
        catch (_: java.io.FileNotFoundException) { FileAvailability.MISSING }
        catch (cause: Exception) {
            if (cause is kotlinx.coroutines.CancellationException) throw cause
            FileAvailability.UNAVAILABLE
        }
    }
    override fun retainRead(source: LocalUri): Boolean {
        val uri = Uri.parse(source.uri)
        if (resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }) return false
        resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        check(resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission })
        return true
    }
    override fun releaseRead(source: LocalUri) {
        resolver.releasePersistableUriPermission(Uri.parse(source.uri), Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
}
