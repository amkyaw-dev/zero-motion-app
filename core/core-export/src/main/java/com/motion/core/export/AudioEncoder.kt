package com.motion.core.export

import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import com.motion.core.common.Result
import com.motion.core.common.failure
import com.motion.core.common.success
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer

/**
 * Encodes raw PCM audio (16-bit, input [sampleRate] mono) to AAC packaged as a
 * raw `.aac` stream. Android's offline audio pipeline intentionally stays
 * small: PCM comes from the composition's audio track, and the OS encoder does
 * the rest before [Muxer] combines streams.
 */
class AudioEncoder {

    fun encode(
        pcm: ShortArray,
        sampleRate: Int,
        channels: Int,
        output: File,
        bitrate: Int,
    ): Result<File> {
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, channels).apply {
            setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16 * 1024)
        }

        return try {
            val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            try {
                codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                codec.start()

                val outputStream = FileOutputStream(output)
                val bufferInfo = MediaCodec.BufferInfo()
                var inputOffset = 0

                while (true) {
                    val inIndex = codec.dequeueInputBuffer(10_000L)
                    if (inIndex >= 0) {
                        val input = codec.getInputBuffer(inIndex)
                        val inputBuffer = requireNotNull(input)
                        val remaining = pcm.size - inputOffset
                        if (remaining <= 0) {
                            codec.queueInputBuffer(inIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        } else {
                            inputBuffer.clear()
                            val chunk = minOf(remaining, inputBuffer.remaining() / 2)
                            for (i in 0 until chunk) {
                                inputBuffer.putShort(pcm[inputOffset + i])
                            }
                            codec.queueInputBuffer(inIndex, 0, chunk * 2, sampleTime(inputOffset, sampleRate), 0)
                            inputOffset += chunk
                        }
                    }

                    val outIndex = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                    if (outIndex >= 0) {
                        val outputBuffer = codec.getOutputBuffer(outIndex) ?: continue
                        if (bufferInfo.size > 0) {
                            outputBuffer.position(bufferInfo.offset)
                            outputBuffer.limit(bufferInfo.offset + bufferInfo.size)
                            val data = ByteArray(bufferInfo.size)
                            outputBuffer.get(data)
                            outputStream.write(data)
                        }
                        codec.releaseOutputBuffer(outIndex, false)
                        if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) break
                    } else {
                        Thread.sleep(1)
                    }
                }

                codec.stop()
                outputStream.flush()
                outputStream.close()
                success(output)
            } finally {
                codec.release()
            }
        } catch (e: Exception) {
            failure(Result.ErrorCode.EXPORT, e.message ?: "Audio encoding failed", e)
        }
    }

    private fun sampleTime(samplesEncoded: Int, sampleRate: Int): Long =
        (samplesEncoded * 1_000_000L) / sampleRate
}