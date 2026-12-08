package com.youplayertube.app.platform

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.youplayertube.app.domain.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidDocumentAccess(context: Context) : LocalDocumentAccess {
    private val context = context.applicationContext
    private val resolver = this.context.contentResolver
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
        // Inspect actual tracks; do not accept a renamed text file on MIME alone.
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val video = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO) == "yes"
            val audio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes"
            require(video || audio) { "No supported media tracks" }
            LocalDocument(title?.trim()?.take(500)?.takeIf { it.isNotBlank() } ?: "Imported media",
                if (video) MediaKind.VIDEO else MediaKind.AUDIO,
                resolver.getType(uri)?.takeIf { it.startsWith("audio/") || it.startsWith("video/") },
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()?.takeIf { it >= 0 }, size)
        } finally { retriever.release() }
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
