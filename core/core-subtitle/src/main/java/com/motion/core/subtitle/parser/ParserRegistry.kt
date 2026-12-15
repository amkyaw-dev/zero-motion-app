package com.motion.core.subtitle.parser

import com.motion.core.model.SubtitleFormat

/**
 * Central registry mapping [SubtitleFormat] to its parser, plus content- and
 * extension-based detection.
 */
object ParserRegistry {

    private val parsers: Map<SubtitleFormat, SubtitleParser> = listOf(
        SrtParser(),
        VttParser(),
        AssParser(),
    ).associateBy { it.format }

    fun parserFor(format: SubtitleFormat): SubtitleParser =
        parsers.getValue(format)

    fun supportedFormats(): List<SubtitleFormat> = parsers.keys.toList()

    /**
     * Detects the most likely format purely from text content.
     */
    fun detectFromContent(content: String): SubtitleFormat {
        val head = content.trimStart().take(4096)
        return when {
            head.startsWith("WEBVTT") -> SubtitleFormat.VTT
            head.contains("[Script Info]") &&
                (head.contains("[Events]") || head.contains("[V4+ Styles]")) ->
                SubtitleFormat.ASS
            head.contains("\uFEFFWEBVTT") -> SubtitleFormat.VTT
            else -> SubtitleFormat.SRT
        }
    }

    /**
     * Returns the format matching a file extension (e.g. "srt", ".vtt", "ass").
     */
    fun fromFileName(fileName: String): SubtitleFormat? {
        val ext = fileName.substringAfterLast('.', "").lowercase()
        return SubtitleFormat.fromExtension(ext)
    }

    /**
     * Picks the parser and parses [content]. Uses [preferredFormat] when given,
     * otherwise falls back to content sniffing, then extension.
     */
    fun parse(
        content: String,
        fileName: String? = null,
        preferredFormat: SubtitleFormat? = null,
    ): Pair<SubtitleFormat, com.motion.core.model.SubtitleTrack> {
        val format = preferredFormat
            ?: fileName?.let(::fromFileName)
            ?: detectFromContent(content)
        val track = parserFor(format).parse(content)
        return format to track
    }
}