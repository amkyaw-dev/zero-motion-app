package com.motion.core.subtitle.encoding

/**
 * Best-effort charset detection for subtitle files.
 *
 * Detection order:
 *  1. UTF-8 with BOM (handled by [BomStripper])
 *  2. Strictly valid UTF-8 sequence
 *  3. UTF-16 LE/BE by NUL-byte pattern
 *  4. fall back to Windows-1252 (general ANSI) so accented scripts still parse.
 */
object CharsetDetector {

    const val ENCODING_UTF_8 = "UTF-8"
    const val ENCODING_UTF_16LE = "UTF-16LE"
    const val ENCODING_UTF_16BE = "UTF-16BE"
    const val ENCODING_WINDOWS_1252 = "windows-1252"

    data class Detection(val encoding: String, val confidence: Float)

    fun detect(bytes: ByteArray): Detection {
        if (looksLikeUtf16(bytes)) {
            return if (looksLikeUtf16LittleEndian(bytes)) {
                Detection(ENCODING_UTF_16LE, 0.9f)
            } else {
                Detection(ENCODING_UTF_16BE, 0.9f)
            }
        }

        val utf8Score = countUtf8Validity(bytes)
        // Require the full buffer to be valid UTF-8, unless only a couple of
        // exotic bytes suggest otherwise.
        if (utf8Score >= bytes.size * 0.99f) {
            return Detection(ENCODING_UTF_8, 0.97f)
        }

        return Detection(ENCODING_WINDOWS_1252, 0.5f)
    }

    private fun looksLikeUtf16(bytes: ByteArray): Boolean {
        if (bytes.size < 4) return false
        val evenNulls = countByte(bytes, 0.toByte(), start = 0)
        val oddNulls = countByte(bytes, 0.toByte(), start = 1)
        val total = bytes.size / 2
        return (evenNulls > total * 0.35f) || (oddNulls > total * 0.35f)
    }

    private fun looksLikeUtf16LittleEndian(bytes: ByteArray): Boolean {
        // LE: printable byte at odd index, NUL at even index.
        var score = 0
        var total = 0
        var i = 0
        while (i + 1 < bytes.size) {
            total++
            val hi = bytes[i].toInt() and 0xFF
            val lo = bytes[i + 1].toInt() and 0xFF
            if (hi == 0 && lo in 0x20..0x7E) score++
            i += 2
        }
        return total > 0 && score >= total * 0.6f
    }

    private fun countUtf8Validity(bytes: ByteArray): Int {
        var valid = 0
        var i = 0
        while (i < bytes.size) {
            val b = bytes[i].toInt() and 0xFF
            when {
                b < 0x80 -> {
                    valid++
                    i++
                }
                b in 0xC2..0xDF -> {
                    if (isContinuation(bytes, i + 1)) {
                        valid += 2
                        i += 2
                    } else {
                        i++
                    }
                }
                b == 0xE0 -> {
                    val b1 = bytes.getOrNull(i + 1)?.toInt()?.and(0xFF) ?: 0
                    val b2 = bytes.getOrNull(i + 2)?.toInt()?.and(0xFF) ?: 0
                    if (b1 in 0xA0..0xBF && isContinuation(bytes, i + 2)) {
                        valid += 3
                        i += 3
                    } else {
                        i++
                    }
                }
                b in 0xE1..0xEC -> {
                    if (isContinuation(bytes, i + 1) && isContinuation(bytes, i + 2)) {
                        valid += 3
                        i += 3
                    } else {
                        i++
                    }
                }
                b == 0xED -> {
                    val b1 = bytes.getOrNull(i + 1)?.toInt()?.and(0xFF) ?: 0
                    if (b1 in 0x80..0x9F && isContinuation(bytes, i + 2)) {
                        valid += 3
                        i += 3
                    } else {
                        i++
                    }
                }
                b in 0xEE..0xEF -> {
                    if (isContinuation(bytes, i + 1) && isContinuation(bytes, i + 2)) {
                        valid += 3
                        i += 3
                    } else {
                        i++
                    }
                }
                b in 0xF0..0xF4 -> {
                    if (isContinuation(bytes, i + 1) && isContinuation(bytes, i + 2) && isContinuation(bytes, i + 3)) {
                        valid += 4
                        i += 4
                    } else {
                        i++
                    }
                }
                else -> i++
            }
        }
        return valid
    }

    private fun isContinuation(bytes: ByteArray, index: Int): Boolean {
        val b = bytes.getOrNull(index)?.toInt()?.and(0xFF) ?: return false
        return b in 0x80..0xBF
    }

    private fun countByte(bytes: ByteArray, target: Byte, start: Int): Int {
        var count = 0
        var i = start
        while (i < bytes.size) {
            if (bytes[i] == target) count++
            i += 2
        }
        return count
    }
}