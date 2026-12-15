package com.motion.feature.subtitle

import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleStyle
import com.motion.core.model.SubtitleTrack
import com.motion.core.subtitle.validation.ValidationIssue

/**
 * Immutable UI state for the subtitle editor. Mutations flow through
 * [SubtitleEditorViewModel] intents; composables read the latest snapshot via a
 * StateFlow.
 */
data class SubtitleEditorState(
    val projectId: String = "",
    val track: SubtitleTrack = SubtitleTrack(),
    val selectedCueId: String? = null,
    val sourceFileName: String? = null,
    val detectedEncoding: String? = "UTF-8",
    val validationIssues: List<ValidationIssue> = emptyList(),
    val playheadMs: Long = 0L,
    val isPlaying: Boolean = false,
    val upload: UploadProgressState = UploadProgressState(),
    val sheet: Sheet? = null,
    val pendingImport: PendingImport? = null,
    val toast: String? = null,
) {

    val selectedCue: SubtitleCue?
        get() = track.cues.firstOrNull { it.id == selectedCueId }

    val sortedCues: List<SubtitleCue> get() = track.sortedCues

    val validationErrorCount: Int
        get() = validationIssues.count { it.severity == ValidationIssue.Severity.Error }

    val validationWarningCount: Int
        get() = validationIssues.count { it.severity == ValidationIssue.Severity.Warning }

    val style: SubtitleStyle get() = track.style

    fun withStyle(transform: (SubtitleStyle) -> SubtitleStyle): SubtitleEditorState {
        val newStyle = transform(track.style)
        if (newStyle == track.style) return this
        return copy(track = track.copy(style = newStyle))
    }

    enum class Sheet {
        Style,
        FontPicker,
        ColorPicker,
        PositionGrid,
        Upload,
        Export,
        BurnIn,
        TimeShift,
        Sync,
        AutoSplit,
        AutoMerge,
        SearchReplace,
        Validation,
    }
}

/** A parsed-but-uncommitted import waiting on an encoding decision. */
data class PendingImport(
    val fileName: String,
    val track: SubtitleTrack,
    val format: SubtitleFormat,
    val detectedEncoding: String,
    val sizeBytes: Long,
)

data class UploadProgressState(
    val isUploading: Boolean = false,
    val progress: Float = 0f,
    val fileName: String? = null,
)