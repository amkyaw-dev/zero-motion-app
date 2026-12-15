package com.motion.core.subtitle.encoding

import java.nio.charset.Charset

/**
 * Removes byte-order marks and exposes which encoding they belonged to.
 */
object BomStripper {

    data class Result(val encoding: String?, val bytes: ByteArray) {
        /** Convenience: decode stripped bytes with [encoding] or UTF-8. */
        fun decode(): String = bytes.toString(Charset.forName(encoding ?: CharsetDetector.ENCODING_UTF_8))
    }

    fun strip(bytes: ByteArray): Result {
        if (bytes.size >= 3 &&
            bytes[0] == 0xEF.toByte() &&
            bytes[1] == 0xBB.toByte() &&
            bytes[2] == 0xBF.toByte()
        ) {
            return Result(CharsetDetector.ENCODING_UTF_8, bytes.copyOfRange(3, bytes.size))
        }
        if (bytes.size >= 2 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xFE.toByte()) {
            return Result(CharsetDetector.ENCODING_UTF_16LE, bytes.copyOfRange(2, bytes.size))
        }
        if (bytes.size >= 2 && bytes[0] == 0xFE.toByte() && bytes[1] == 0xFF.toByte()) {
            return Result(CharsetDetector.ENCODING_UTF_16BE, bytes.copyOfRange(2, bytes.size))
        }
        return Result(null, bytes)
    }
}