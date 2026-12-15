package com.motion.core.imports.subtitle

import com.motion.core.common.Result
import com.motion.core.imports.ImportResult
import com.motion.core.model.SubtitleFormat
import com.motion.core.subtitle.SubtitleRepository

/**
 * Handles picking → decoding → parsing a subtitle file into an import result.
 */
class SrtImportHandler(
    private val repository: SubtitleRepository,
) {

    fun import(
        bytes: ByteArray,
        fileName: String,
        preferredFormat: SubtitleFormat?,
        sizeBytes: Long,
    ): ImportResult {
        val parsed = repository.parse(bytes, fileName, preferredFormat)
        return when (parsed) {
            is Result.Success -> ImportResult.Subtitle(
                fileName = fileName,
                sizeBytes = sizeBytes,
                track = parsed.value.track,
                format = parsed.value.format,
                detectedEncoding = parsed.value.detectedEncoding,
            )
            is Result.Failure -> ImportResult.Failure(
                fileName = fileName,
                sizeBytes = sizeBytes,
                message = parsed.error.message,
                code = when (parsed.error.code) {
                    Result.ErrorCode.PARSE -> ImportResult.FailureCode.ParseError
                    Result.ErrorCode.IO -> ImportResult.FailureCode.ReadError
                    Result.ErrorCode.UNSUPPORTED_FORMAT -> ImportResult.FailureCode.UnsupportedFormat
                    Result.ErrorCode.FILE_TOO_LARGE -> ImportResult.FailureCode.TooLarge
                    else -> ImportResult.FailureCode.ReadError
                },
            )
        }
    }
}