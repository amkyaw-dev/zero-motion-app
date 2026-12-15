package com.motion.core.subtitle

import com.motion.core.common.Result
import com.motion.core.common.failure
import com.motion.core.common.success
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.encoding.BomStripper
import com.motion.core.subtitle.encoding.CharsetDetector
import com.motion.core.subtitle.parser.ParserException
import com.motion.core.subtitle.parser.ParserRegistry
import com.motion.core.subtitle.serializer.SubtitleSerializer
import com.motion.core.subtitle.validation.ValidationIssue
import com.motion.core.subtitle.validation.SubtitleValidator
import java.nio.charset.Charset

/**
 * Entry point for all subtitle work: decoding, parsing, validating and
 * serializing. The UI layer talks to this class instead of parsers directly.
 */
class SubtitleRepository(
    private val validator: SubtitleValidator = SubtitleValidator(),
) {

    /**
     * Decodes [bytes] (handling BOM + charset) and parses them into a track.
     * The detected charset is returned alongside so the UI can confirm with the
     * user before committing to a non-UTF-8 interpretation.
     */
    fun parse(
        bytes: ByteArray,
        fileName: String? = null,
        preferredFormat: SubtitleFormat? = null,
    ): Result<ParsedSubtitle> = runCatching {
        val stripped = BomStripper.strip(bytes)
        val detected = stripped.encoding ?: CharsetDetector.detect(stripped.bytes).encoding
        val content = stripped.bytes.toString(Charset.forName(detected))
        val (format, track) = ParserRegistry.parse(content, fileName, preferredFormat)
        ParsedSubtitle(
            track = track,
            format = format,
            detectedEncoding = detected,
            originalName = fileName,
        )
    }.fold(
        onSuccess = { success(it) },
        onFailure = { error ->
            val parseCause = (error as? ParserException)
            failure(
                Result.ErrorCode.PARSE,
                parseCause?.message ?: "Could not read subtitle file",
                error,
            )
        },
    )

    /** Parses already-decoded text. */
    fun parseText(
        content: String,
        fileName: String? = null,
        preferredFormat: SubtitleFormat? = null,
    ): Result<SubtitleTrack> = runCatching {
        ParserRegistry.parse(content, fileName, preferredFormat).second
    }.fold(
        onSuccess = { success(it) },
        onFailure = {
            failure(Result.ErrorCode.PARSE, (it as? ParserException)?.message ?: "Could not parse subtitles", it)
        },
    )

    /** Serializes [track] to [format]. */
    fun serialize(track: SubtitleTrack, format: SubtitleFormat): Result<String> = runCatching {
        when (format) {
            SubtitleFormat.SRT -> SubtitleSerializer.SRT.serialize(track)
            SubtitleFormat.VTT -> SubtitleSerializer.VTT.serialize(track)
            SubtitleFormat.ASS ->
                // Sidecar ASS export is intentionally not supported yet.
                throw IllegalArgumentException("ASS export is not supported yet")
        }
    }.fold(
        onSuccess = { success(it) },
        onFailure = { failure(Result.ErrorCode.UNSUPPORTED_FORMAT, it.message ?: "Serialize failed", it) },
    )

    fun validate(track: SubtitleTrack): List<ValidationIssue> = validator.validate(track)

    fun detectFormat(fileName: String): SubtitleFormat? = ParserRegistry.fromFileName(fileName)
}

/**
 * The outcome of parsing raw bytes: the track plus metadata the UI needs.
 */
data class ParsedSubtitle(
    val track: SubtitleTrack,
    val format: SubtitleFormat,
    val detectedEncoding: String,
    val originalName: String? = null,
)