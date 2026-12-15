package com.motion.core.export

import android.content.Context
import android.graphics.Bitmap
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.OverlaySettings
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.TransformationRequest
import androidx.media3.transformer.Transformer
import com.motion.core.common.Result
import com.motion.core.common.failure
import com.motion.core.common.success
import java.io.File

/**
 * Encodes a video file with optional per-frame [frameOverlay] (used for
 * subtitle burn-in) through Media3 Transformer.
 */
class VideoEncoder(
    private val context: Context,
) {
    @Volatile
    private var transformer: Transformer? = null
    private var cancelled = false

    fun interface FrameOverlay {
        /** Returns the overlay bitmap for the given presentation timestamp, or null. */
        fun overlayForTimestampUs(timestampUs: Long): Bitmap?
    }

    /**
     * Encodes [inputFile] into [outputFile] at [ExportConfig] settings, feeding
     * [overlay] (if non-null) to an [OverlayEffect].
     */
    fun encode(
        inputFile: File,
        outputFile: File,
        config: ExportConfig,
        overlay: FrameOverlay?,
        onProgress: ((Float) -> Unit)?,
    ): Result<ExportResult> {
        if (outputFile.exists()) outputFile.delete()
        cancelled = false

        return try {
            val requested = TransformationRequest.Builder()
                .setVideoMimeType(config.outputMimeType)
                .setVideoBitrate(config.videoBitrate)
                .setAudioMimeType(MIME_AUDIO_AAC)
                .setAudioBitrate(config.audioBitrate)
                .build()

            val builder = Transformer.Builder(context)
                .setTransformationRequest(requested)
                .setListener(object : Transformer.Listener {
                    override fun onCompleted(composition: Composition, exportResult: ExportResult) = Unit
                    override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) = Unit
                })
            if (overlay != null) {
                builder.addEffect(overlayEffect(overlay))
            }
            val t = builder.build()
            transformer = t

            val item = EditedMediaItem.Builder(inputFile.toUri())
                .removeAudio(!config.exportAudio)
                .build()
            t.start(item, outputFile.toUri())

            val progress = ProgressHolder()
            while (!cancelled && t.getProgress(progress) != Transformer.PROGRESS_STATE_COMPLETED) {
                Thread.sleep(16)
                onProgress?.invoke(progress.progress / 100f)
            }
            if (cancelled) failure<ExportResult>(Result.ErrorCode.CANCELLED, "Export cancelled", null)
            else success(ExportResult(ExportResult.RESULT_CODE_SUCCESS, 0, 0, 0, emptyList(), emptyList()))
        } catch (e: Exception) {
            failure(Result.ErrorCode.EXPORT, e.message ?: "Video encoding failed", e)
        } finally {
            transformer = null
        }
    }

    fun cancel() {
        cancelled = true
        transformer?.cancel()
    }

    private fun overlayEffect(overlay: FrameOverlay): OverlayEffect {
        val subtitleOverlay = object : BitmapOverlay {
            override fun getBitmap(timestampUs: Long): Bitmap? = overlay.overlayForTimestampUs(timestampUs)
        }
        return OverlayEffect(listOf(subtitleOverlay), OverlaySettings.Builder().build())
    }

    private companion object {
        const val MIME_AUDIO_AAC = "audio/mp4a-latm"

        fun File.toUri(): android.net.Uri = android.net.Uri.fromFile(this)
    }
}