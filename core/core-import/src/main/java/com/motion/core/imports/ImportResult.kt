package com.motion.core.imports

import android.net.Uri
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack

sealed interface ImportResult {
    val fileName: String
    val sizeBytes: Long

    data class Subtitle(
        override val fileName: String,
        override val sizeBytes: Long,
        val track: SubtitleTrack,
        val format: SubtitleFormat,
        val detectedEncoding: String,
    ) : ImportResult

    data class Media(
        override val fileName: String,
        override val sizeBytes: Long,
        val uri: Uri,
        val mimeType: String?,
        val mimeSubtype: MediaSubtype,
    ) : ImportResult

    data class Failure(
        override val fileName: String,
        override val sizeBytes: Long,
        val message: String,
        val code: FailureCode,
    ) : ImportResult
}

enum class MediaSubtype { Image, Video, Audio }
enum class FailureCode { TooLarge, UnsupportedFormat, ParseError, ReadError, Cancelled }