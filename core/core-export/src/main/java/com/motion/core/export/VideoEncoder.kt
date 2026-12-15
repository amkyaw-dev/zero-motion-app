package com.motion.core.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.TransformationRequest
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.google.common.collect.ImmutableList
import com.motion.core.common.Result
import com.motion.core.common.failure
import com.motion.core.common.success
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Encodes a video file with optional per-frame [frameOverlay] (used for
 * subtitle burn-in) through Media3 Transformer.
 */
class VideoEncoder(
    private val context: Context,
) {
    fun interface FrameOverlay {
        /** Returns the overlay bitmap for the given presentation timestamp, or null. */
        fun overlayForTimestampUs(timestampUs: Long): Bitmap?
    }

    @Volatile
    private var transformer: Transformer? = null

    @Volatile
    private var cancelled = false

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
    ): Result<File> {
        if (outputFile.exists()) outputFile.delete()
        cancelled = false

        val finished = CountDownLatch(1)
        var failureCause: Exception? = null

        return try {
            val requested = TransformationRequest.Builder()
                .setVideoMimeType(config.outputMimeType)
                .setAudioMimeType(MIME_AUDIO_AAC)
                .build()

            val encoderFactory = DefaultEncoderFactory.Builder(context)
                .setRequestedVideoEncoderSettings(
                    VideoEncoderSettings.Builder()
                        .setBitrate(config.videoBitrate)
                        .build(),
                )
                .build()

            val listener = object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    finished.countDown()
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException,
                ) {
                    failureCause = exportException
                    finished.countDown()
                }
            }

            val builder = Transformer.Builder(context)
                .setTransformationRequest(requested)
                .setEncoderFactory(encoderFactory)
                .setListener(listener)
            if (overlay != null) {
                builder.setVideoEffects(listOf<Effect>(overlayEffect(overlay)))
            }

            val active = builder.build()
            transformer = active

            val item = EditedMediaItem.Builder(MediaItem.fromUri(inputFile.toUri()))
                .setRemoveAudio(!config.exportAudio)
                .build()
            active.start(item, outputFile.absolutePath)

            val progress = ProgressHolder()
            while (!cancelled && !finished.await(POLL_INTERVAL_MS, TimeUnit.MILLISECONDS)) {
                if (active.getProgress(progress) != Transformer.PROGRESS_STATE_UNAVAILABLE) {
                    onProgress?.invoke(progress.progress / 100f)
                }
            }

            when {
                cancelled -> failure(Result.ErrorCode.CANCELLED, "Export cancelled")
                failureCause != null ->
                    failure(Result.ErrorCode.EXPORT, failureCause?.message ?: "Video encoding failed", failureCause)
                !outputFile.exists() ->
                    failure(Result.ErrorCode.EXPORT, "Encoder produced no output file")
                else -> success(outputFile)
            }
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
        val empty = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888).apply {
            eraseColor(Color.TRANSPARENT)
        }
        val subtitleOverlay = object : BitmapOverlay() {
            override fun getBitmap(presentationTimeUs: Long): Bitmap =
                overlay.overlayForTimestampUs(presentationTimeUs) ?: empty
        }
        return OverlayEffect(
            ImmutableList.of<androidx.media3.effect.TextureOverlay>(subtitleOverlay),
        )
    }

    private companion object {
        const val MIME_AUDIO_AAC = "audio/mp4a-latm"
        const val POLL_INTERVAL_MS = 50L

        fun File.toUri(): android.net.Uri = android.net.Uri.fromFile(this)
    }
}
