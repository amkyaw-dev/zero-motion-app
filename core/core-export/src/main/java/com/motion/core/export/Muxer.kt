package com.motion.core.export

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import com.motion.core.common.Result
import com.motion.core.common.failure
import com.motion.core.common.success
import java.io.File
import java.nio.ByteBuffer

/**
 * Combines an encoded `.aac` audio stream with a `.mp4` video into one file.
 * (Media3 Transformer already muxes when exporting from a single item; this
 * class is used when audio came from a separate PCM→AAC pass.)
 */
class Muxer(private val context: Context) {

    fun mux(
        videoFile: File,
        audioFile: File,
        outputFile: File,
    ): Result<File> {
        if (outputFile.exists()) outputFile.delete()

        return try {
            val videoExtractor = MediaExtractor()
            videoExtractor.setDataSource(context, android.net.Uri.fromFile(videoFile), null)
            val audioExtractor = MediaExtractor()
            audioExtractor.setDataSource(context, android.net.Uri.fromFile(audioFile), null)

            val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var videoTrack = -1
            var audioTrack = -1

            muxTracks(muxer, videoExtractor) { format ->
                videoTrack = muxer.addTrack(format)
            }
            muxTracks(muxer, audioExtractor) { format ->
                audioTrack = muxer.addTrack(format)
            }

            muxer.start()
            if (videoTrack >= 0) copyTrack(muxer, videoExtractor, videoTrack)
            if (audioTrack >= 0) copyTrack(muxer, audioExtractor, audioTrack)
            muxer.stop()
            muxer.release()

            success(outputFile)
        } catch (e: Exception) {
            failure(Result.ErrorCode.EXPORT, e.message ?: "Muxing failed", e)
        }
    }

    private fun muxTracks(muxer: MediaMuxer, extractor: MediaExtractor, onTrack: (MediaFormat) -> Unit) {
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            extractor.selectTrack(i)
            if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                onTrack(format)
                return
            }
        }
    }

    private fun copyTrack(muxer: MediaMuxer, extractor: MediaExtractor, trackIndex: Int) {
        extractor.selectTrack(trackIndex)
        val buffer = ByteBuffer.allocateDirect(1024 * 1024)
        val bufferInfo = android.media.MediaCodec.BufferInfo()
        var sawEos = false
        while (!sawEos) {
            bufferInfo.offset = 0
            bufferInfo.size = extractor.readSampleData(buffer, 0)
            if (bufferInfo.size < 0) {
                bufferInfo.size = 0
                sawEos = true
            } else {
                bufferInfo.presentationTimeUs = extractor.sampleTime
                bufferInfo.flags = extractor.sampleFlags
                muxer.writeSampleData(trackIndex, buffer, bufferInfo)
                extractor.advance()
            }
        }
    }
}