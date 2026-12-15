package com.motion.core.imports.media

import android.net.Uri
import com.motion.core.imports.ImportResult
import com.motion.core.imports.MediaSubtype

/**
 * Resolves an imported media [Uri] to a typed [ImportResult.Media].
 */
class MediaImportHandler {

    fun import(uri: Uri, fileName: String, mimeType: String?, sizeBytes: Long): ImportResult.Media {
        val subtype = classify(mimeType, fileName)
        return ImportResult.Media(
            fileName = fileName,
            sizeBytes = sizeBytes,
            uri = uri,
            mimeType = mimeType,
            mimeSubtype = subtype,
        )
    }

    private fun classify(mimeType: String?, fileName: String): MediaSubtype {
        val mime = mimeType.orEmpty().lowercase()
        if (mime.startsWith("image/")) return MediaSubtype.Image
        if (mime.startsWith("video/")) return MediaSubtype.Video
        if (mime.startsWith("audio/")) return MediaSubtype.Audio

        val ext = fileName.substringAfterLast('.', "").lowercase()
        return when (ext) {
            "jpg", "jpeg", "png", "webp", "gif", "heic", "bmp" -> MediaSubtype.Image
            "mp4", "mov", "mkv", "webm", "avi", "m4v" -> MediaSubtype.Video
            "mp3", "aac", "wav", "flac", "ogg", "m4a" -> MediaSubtype.Audio
            else -> MediaSubtype.Video
        }
    }
}