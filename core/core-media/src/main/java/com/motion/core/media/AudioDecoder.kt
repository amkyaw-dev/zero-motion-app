package com.motion.core.media

import android.content.Context
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * Extracts the best audio track from a media file. Used by the export pipeline
 * when the composition carries background audio that should be mixed in.
 */
class AudioDecoder(private val context: Context) {

    data class AudioTrackData(
        val mimeType: String,
        val sampleRate: Int,
        val channelCount: Int,
        val file: File,
    )

    /**
     * Copies the first audio track into [outputFile] (a raw elementary stream).
     */
    fun extractAudio(uri: Uri, outputFile: File): AudioTrackData? {
        val extractor = MediaExtractor()
        try {
            extractor.setDataSource(context, uri, null)
            return copyFirstAudio(extractor, outputFile)
        } catch (e: Exception) {
            return null
        } finally {
            extractor.release()
        }
    }

    private fun copyFirstAudio(extractor: MediaExtractor, outputFile: File): AudioTrackData? {
        for (i in 0 until extractor.trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            if (!mime.startsWith("audio/")) continue

            extractor.selectTrack(i)
            val sampleRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

            FileOutputStream(outputFile).use { out ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    val size = extractor.readSampleData(
                        java.nio.ByteBuffer.wrap(buffer),
                        0,
                    )
                    if (size < 0) break
                    out.write(buffer, 0, size)
                    extractor.advance()
                }
            }
            return AudioTrackData(mime, sampleRate, channels, outputFile)
        }
        return null
    }
}