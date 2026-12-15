package com.motion.core.export.subtitle

import com.motion.core.common.Result
import com.motion.core.common.failure
import com.motion.core.common.success
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.SubtitleRepository
import java.io.File

/**
 * Writes a [SubtitleTrack] as a standalone `.srt`/`.vtt` file next to the
 * exported video (sidecar), so players can enable captions separately.
 */
class SubtitleSidecarExporter(
    private val repository: SubtitleRepository = SubtitleRepository(),
) {

    fun export(
        track: SubtitleTrack,
        format: SubtitleFormat = SubtitleFormat.SRT,
        outputDirectory: File,
        baseName: String = "captions",
    ): Result<File> = runCatching {
        when (format) {
            SubtitleFormat.SRT, SubtitleFormat.VTT -> {
                val content = repository.serialize(track, format)
                if (content is Result.Success) {
                    val target = File(outputDirectory, "$baseName.${format.extension}")
                    target.writeText(content.value)
                    target
                } else {
                    throw IllegalStateException((content as Result.Failure).error.message)
                }
            }
            SubtitleFormat.ASS -> throw IllegalArgumentException("ASS sidecar export is not supported yet")
        }
    }.fold(
        onSuccess = { file -> success(file) },
        onFailure = { throwable ->
            failure(Result.ErrorCode.EXPORT, throwable.message ?: "Sidecar export failed", throwable)
        },
    )
}