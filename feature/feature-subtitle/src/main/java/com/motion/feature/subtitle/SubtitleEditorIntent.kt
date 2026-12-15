package com.motion.feature.subtitle

import android.net.Uri
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleStyle

/**
 * Every operation the subtitle editor UI can request. The ViewModel reduces
 * these into new [SubtitleEditorState].
 */
sealed interface SubtitleEditorIntent {

    /** Loads the subtitle track belonging to [projectId]; [track] is the
     * in-memory starting point when the caller already holds one. */
    data class Initialize(val projectId: String, val track: com.motion.core.model.SubtitleTrack? = null) : SubtitleEditorIntent

    // -- Import -----------------------------------------------------------
    data class PickFile(val launcherAvailable: Boolean = true) : SubtitleEditorIntent
    data class ImportUri(val uri: Uri) : SubtitleEditorIntent
    data class ConfirmImportEncoding(val encoding: String) : SubtitleEditorIntent
    data object DismissImport : SubtitleEditorIntent
    data object LoadSample : SubtitleEditorIntent

    // -- Cue selection / timeline ----------------------------------------
    data class SelectCue(val cueId: String?) : SubtitleEditorIntent
    data class SetPlayhead(val timeMs: Long) : SubtitleEditorIntent
    data object TogglePlayback : SubtitleEditorIntent
    data class AddCue(val atMs: Long? = null) : SubtitleEditorIntent
    data class DeleteCue(val cueId: String) : SubtitleEditorIntent
    data class DuplicateCue(val cueId: String) : SubtitleEditorIntent

    // -- Cue editing ------------------------------------------------------
    data class UpdateCueText(val cueId: String, val text: String) : SubtitleEditorIntent
    data class UpdateCueTiming(val cueId: String, val startMs: Long, val endMs: Long) : SubtitleEditorIntent
    data class NudgeSelected(val deltaMs: Long) : SubtitleEditorIntent

    // -- Style ------------------------------------------------------------
    data class UpdateStyle(val transform: (SubtitleStyle) -> SubtitleStyle) : SubtitleEditorIntent

    // -- Sheets / dialogs --------------------------------------------------
    data class SetSheet(val sheet: SubtitleEditorState.Sheet?) : SubtitleEditorIntent
    data object DismissAll : SubtitleEditorIntent
    data object RefreshValidation : SubtitleEditorIntent
    data class ShowToast(val message: String) : SubtitleEditorIntent

    // -- Tools -------------------------------------------------------------
    data class ApplyTimeShift(val offsetMs: Long) : SubtitleEditorIntent
    data class ApplyAutoSplit(val maxCharsPerCue: Int) : SubtitleEditorIntent
    data class ApplyAutoMerge(val maxDurationMs: Long, val maxChars: Int) : SubtitleEditorIntent
    data class ApplySearchReplace(val find: String, val replace: String, val caseSensitive: Boolean) : SubtitleEditorIntent

    // -- Export / persistence ---------------------------------------------
    data class ExportSubtitles(val format: SubtitleFormat) : SubtitleEditorIntent
    data class PersistCopy(val targetProjectId: String) : SubtitleEditorIntent
    data object ClearToast : SubtitleEditorIntent
}