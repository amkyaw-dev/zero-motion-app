package com.motion.core.imports

import android.content.Context
import android.net.Uri
import com.motion.core.imports.media.MediaImportHandler
import com.motion.core.imports.picker.DocumentReader
import com.motion.core.imports.picker.UriMetadataReader
import com.motion.core.imports.subtitle.SrtImportHandler
import com.motion.core.model.SubtitleFormat
import com.motion.core.subtitle.SubtitleRepository
import com.motion.core.subtitle.SubtitleConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Central file-upload service. Given a picked [Uri], it reads metadata, reads
 * bytes, then routes to the subtitle or media handler.
 */
class ImportManager(
    context: Context,
    private val repository: SubtitleRepository = SubtitleRepository(),
) {
    private val metadataReader = UriMetadataReader(context)
    private val documentReader = DocumentReader(context)
    private val subtitleHandler = SrtImportHandler(repository)
    private val mediaHandler = MediaImportHandler()

    suspend fun import(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val metadata = runCatching { metadataReader.read(uri) }.getOrElse {
            return@withContext ImportResult.Failure(
                fileName = "unknown",
                sizeBytes = 0,
                message = "Could not read file metadata",
                code = ImportResult.FailureCode.ReadError,
            )
        }

        if (metadata.sizeBytes > SubtitleConstants.MAX_FILE_BYTES) {
            return@withContext ImportResult.Failure(
                fileName = metadata.displayName,
                sizeBytes = metadata.sizeBytes,
                message = "File is too large (${metadata.sizeBytes / 1024 / 1024} MB)",
                code = ImportResult.FailureCode.TooLarge,
            )
        }

        if (isSubtitleFile(metadata)) {
            val bytes = runCatching { documentReader.readBytes(uri) }.getOrElse {
                return@withContext ImportResult.Failure(
                    fileName = metadata.displayName,
                    sizeBytes = metadata.sizeBytes,
                    message = it.message ?: "Could not read subtitle file",
                    code = ImportResult.FailureCode.ReadError,
                )
            }
            val preferred = SubtitleFormat.fromExtension(metadata.extension)
            subtitleHandler.import(bytes, metadata.displayName, preferred, metadata.sizeBytes)
        } else {
            mediaHandler.import(uri, metadata.displayName, metadata.mimeType, metadata.sizeBytes)
        }
    }

    private fun isSubtitleFile(metadata: UriMetadataReader.Metadata): Boolean {
        val ext = metadata.extension
        val mime = metadata.mimeType.orEmpty().lowercase()
        return ext in SubtitleConstants.MIME_TYPES ||
            mime.contains("subrip") ||
            mime == "text/vtt" ||
            mime.contains("x-ssa") ||
            (mime == "text/plain" && ext in listOf("srt", "vtt", "ass", "ssa"))
    }
}