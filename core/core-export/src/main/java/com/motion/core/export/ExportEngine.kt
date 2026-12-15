package com.motion.core.export

import android.content.Context
import com.motion.core.common.Result
import com.motion.core.common.failure
import com.motion.core.common.success
import com.motion.core.export.subtitle.SubtitleBurnInExporter
import com.motion.core.export.subtitle.SubtitleSidecarExporter
import com.motion.core.model.Composition
import com.motion.core.model.SubtitleFormat
import com.motion.core.subtitle.SubtitleRepository
import java.io.File

/**
 * Top-level export orchestrator: encodes the video (optionally burning in the
 * subtitle track) and writes a sidecar subtitle file when requested.
 */
class ExportEngine(
    private val context: Context,
    private val videoEncoder: VideoEncoder = VideoEncoder(context),
    private val sidecarExporter: SubtitleSidecarExporter = SubtitleSidecarExporter(
        SubtitleRepository(),
    ),
) {

    data class ExportOutput(
        val videoFile: File,
        val sidecarFile: File?,
    )

    @Volatile
    private var burnIn: SubtitleBurnInExporter? = null

    /**
     * @param sourceVideo file of the raw composition render (no subtitles).
     * @param composition used for dimensions; subtitle track read from
     *        [composition.subtitleTrack] unless [subtitleTrack] overrides it.
     */
    fun export(
        sourceVideo: File,
        outputDir: File,
        baseName: String,
        composition: Composition,
        config: ExportConfig,
        onProgress: ((Float) -> Unit)? = null,
    ): Result<ExportOutput> {
        val track = composition.subtitleTrack.takeIf { config.burnInSubtitles && composition.subtitleTrack.enabled }

        val overlay = if (track != null) {
            SubtitleBurnInExporter(track).also { burnIn = it }
        } else {
            null
        }

        val videoOut = File(outputDir, "$baseName.mp4")
        val encoded = videoEncoder.encode(sourceVideo, videoOut, config, overlay, onProgress)
        if (encoded is Result.Failure) {
            burnIn?.release()
            return failure(encoded.error.code, encoded.error.message, encoded.error.cause)
        }

        val sidecarFile = writeSidecar(track, outputDir, baseName, config)
        return success(
            ExportOutput(
                videoFile = videoOut,
                sidecarFile = sidecarFile,
            ),
        )
    }

    private fun writeSidecar(
        track: com.motion.core.model.SubtitleTrack?,
        outputDir: File,
        baseName: String,
        config: ExportConfig,
    ): File? {
        if (track == null) return null
        val format = when (config.subtitleFormat) {
            SubtitleFormat.SRT, SubtitleFormat.VTT -> config.subtitleFormat
            SubtitleFormat.ASS -> SubtitleFormat.SRT
        }
        val result = sidecarExporter.export(track, format, outputDir, baseName)
        return (result as? Result.Success)?.value
    }

    fun cancel() {
        videoEncoder.cancel()
        burnIn?.release()
        burnIn = null
    }
}