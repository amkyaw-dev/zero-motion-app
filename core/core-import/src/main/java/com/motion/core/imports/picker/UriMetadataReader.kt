package com.motion.core.imports.picker

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap

/**
 * Reads file metadata from a content [Uri] via [OpenableColumns].
 */
class UriMetadataReader(private val context: Context) {

    data class Metadata(
        val displayName: String,
        val sizeBytes: Long,
        val mimeType: String?,
        val extension: String,
        val uri: Uri,
    )

    fun read(uri: Uri): Metadata {
        val (name, size) = queryColumns(uri)
        val mime = context.contentResolver.getType(uri)
        val displayName = if (name.isNullOrBlank()) "untitled" else name
        return Metadata(
            displayName = displayName,
            sizeBytes = size.takeIf { it >= 0 } ?: 0L,
            mimeType = mime,
            extension = displayName.substringAfterLast('.', "").lowercase(),
            uri = uri,
        )
    }

    private fun queryColumns(uri: Uri): Pair<String?, Long> {
        var name: String? = null
        var size = -1L
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIndex >= 0) name = cursor.getString(nameIndex)
                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) size = cursor.getLong(sizeIndex)
                }
            }
        }
        return name to size
    }

    /**
     * Best-effort mime detection from the file extension, used when the
     * provider returns null.
     */
    fun fromExtension(extension: String): String? =
        MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase())
}