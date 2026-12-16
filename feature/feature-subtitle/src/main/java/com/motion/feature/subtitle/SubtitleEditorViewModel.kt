package com.motion.feature.subtitle

import com.motion.feature.subtitle.upload.UploadProgressState

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motion.core.common.getOrNull
import com.motion.core.imports.ImportManager
import com.motion.core.imports.ImportResult
import com.motion.core.model.SubtitleCue
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.storage.SubtitleAssetStore
import com.motion.core.subtitle.SubtitleConstants
import com.motion.core.subtitle.SubtitleRepository
import com.motion.core.subtitle.operations.AutoMergeOperation
import com.motion.core.subtitle.operations.AutoSplitOperation
import com.motion.core.subtitle.operations.SearchReplaceOperation
import com.motion.core.subtitle.operations.SubtitleEditor
import com.motion.core.subtitle.operations.TimeShiftOperation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Reducer for the subtitle editor. All mutating operations run through
 * [onIntent]; the resulting state is exposed as a [StateFlow].
 */
class SubtitleEditorViewModel(
    private val repository: SubtitleRepository,
    private val importManager: ImportManager,
    private val subtitleStore: SubtitleAssetStore,
) : ViewModel() {

    private val _state = MutableStateFlow(SubtitleEditorState())
    val state: StateFlow<SubtitleEditorState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            while (true) {
                delay(TICK_MS)
                val current = _state.value
                if (current.isPlaying) {
                    val next = current.playheadMs + TICK_MS
                    val max = current.track.durationMs.coerceAtLeast(1)
                    _state.update { it.copy(playheadMs = if (next >= max) 0L else next) }
                }
            }
        }
    }

    fun onIntent(intent: SubtitleEditorIntent) {
        when (intent) {
            is SubtitleEditorIntent.Initialize -> initialize(intent)
            is SubtitleEditorIntent.ImportUri -> importUri(intent.uri)
            is SubtitleEditorIntent.ConfirmImportEncoding -> confirmEncoding(intent.encoding)
            is SubtitleEditorIntent.DismissImport -> _state.update { it.copy(pendingImport = null) }
            is SubtitleEditorIntent.LoadSample -> loadSample()
            is SubtitleEditorIntent.SelectCue -> selectCue(intent.cueId)
            is SubtitleEditorIntent.SetPlayhead -> _state.update { it.copy(playheadMs = intent.timeMs.coerceAtLeast(0)) }
            is SubtitleEditorIntent.TogglePlayback -> _state.update { it.copy(isPlaying = !it.isPlaying) }
            is SubtitleEditorIntent.AddCue -> addCue(intent.atMs)
            is SubtitleEditorIntent.DeleteCue -> deleteCue(intent.cueId)
            is SubtitleEditorIntent.DuplicateCue -> duplicateCue(intent.cueId)
            is SubtitleEditorIntent.UpdateCueText -> updateCueText(intent.cueId, intent.text)
            is SubtitleEditorIntent.UpdateCueTiming -> updateCueTiming(intent.cueId, intent.startMs, intent.endMs)
            is SubtitleEditorIntent.NudgeSelected -> nudgeSelected(intent.deltaMs)
            is SubtitleEditorIntent.UpdateStyle -> updateStyle(intent.transform)
            is SubtitleEditorIntent.SetSheet -> _state.update { it.copy(sheet = intent.sheet) }
            is SubtitleEditorIntent.DismissAll -> _state.update { it.copy(sheet = null, pendingImport = null) }
            is SubtitleEditorIntent.RefreshValidation -> refreshValidation()
            is SubtitleEditorIntent.ShowToast -> _state.update { it.copy(toast = intent.message) }
            is SubtitleEditorIntent.ApplyTimeShift -> applyTimeShift(intent.offsetMs)
            is SubtitleEditorIntent.ApplyAutoSplit -> applyAutoSplit(intent.maxCharsPerCue)
            is SubtitleEditorIntent.ApplyAutoMerge -> applyAutoMerge(intent.maxDurationMs, intent.maxChars)
            is SubtitleEditorIntent.ApplySearchReplace -> applySearchReplace(intent.find, intent.replace, intent.caseSensitive)
            is SubtitleEditorIntent.ExportSubtitles -> exportSubtitles(intent.format)
            is SubtitleEditorIntent.PersistCopy -> persistToProject(intent.targetProjectId)
            is SubtitleEditorIntent.ClearToast -> _state.update { it.copy(toast = null) }
            is SubtitleEditorIntent.PickFile -> Unit // file picking is done in the UI layer
        }
    }

    // ------------------------------------------------------------------
    // Import
    // ------------------------------------------------------------------

    private fun initialize(intent: SubtitleEditorIntent.Initialize) {
        _state.update {
            it.copy(
                projectId = intent.projectId,
                track = intent.track ?: it.track,
            )
        }
        if (intent.track != null) {
            _state.update {
                it.copy(
                    selectedCueId = intent.track.cues.firstOrNull()?.id,
                    sourceFileName = null,
                )
            }
            refreshValidation()
            return
        }
        viewModelScope.launch {
            val saved = withContext(Dispatchers.IO) { subtitleStore.load(intent.projectId) }
            if (saved != null) {
                _state.update {
                    it.copy(
                        track = saved,
                        selectedCueId = saved.cues.firstOrNull()?.id,
                    )
                }
            }
            refreshValidation()
        }
    }

    private fun importUri(uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(upload = UploadProgressState(isUploading = true)) }
            when (val result = withContext(Dispatchers.IO) { importManager.import(uri) }) {
                is ImportResult.Subtitle -> handleSubtitleImport(result)
                is ImportResult.Media -> _state.update {
                    it.copy(
                        upload = UploadProgressState(),
                        toast = "«${result.fileName}» is a media file, not a subtitle",
                    )
                }
                is ImportResult.Failure -> _state.update {
                    it.copy(
                        upload = UploadProgressState(),
                        toast = result.message,
                    )
                }
            }
        }
    }

    private fun handleSubtitleImport(result: ImportResult.Subtitle) {
        val needsEncodingConfirm = !result.detectedEncoding.equals("UTF-8", ignoreCase = true)
        if (needsEncodingConfirm) {
            _state.update {
                it.copy(
                    upload = UploadProgressState(),
                    pendingImport = PendingImport(
                        fileName = result.fileName,
                        track = result.track,
                        format = result.format,
                        detectedEncoding = result.detectedEncoding,
                        sizeBytes = result.sizeBytes,
                    ),
                )
            }
        } else {
            commitTrack(result.track, result.format, result.fileName, result.detectedEncoding)
        }
    }

    private fun confirmEncoding(encoding: String) {
        val pending = _state.value.pendingImport ?: return
        commitTrack(pending.track, pending.format, pending.fileName, encoding)
    }

    private fun loadSample() {
        val parsed = repository.parse(SubtitleConstants.SAMPLE_SRT.toByteArray(), "sample.srt")
        val track = parsed.getOrNull()?.track
        if (track != null) {
            commitTrack(track, SubtitleFormat.SRT, "sample.srt", "UTF-8")
        }
    }

    /** Applies an imported/created track, persists it, and selects the first cue. */
    private fun commitTrack(track: SubtitleTrack, format: SubtitleFormat, fileName: String?, encoding: String) {
        val normalized = SubtitleEditor.normalize(track)
        _state.update {
            it.copy(
                track = normalized,
                selectedCueId = normalized.cues.firstOrNull()?.id,
                sourceFileName = fileName,
                detectedEncoding = encoding,
                pendingImport = null,
                upload = UploadProgressState(),
                playheadMs = 0L,
                sheet = null,
                toast = "Loaded ${normalized.cues.size} cue(s)",
            )
        }
        persist(normalized, format, fileName)
        refreshValidation()
    }

    // ------------------------------------------------------------------
    // Cue mutations
    // ------------------------------------------------------------------

    private fun selectCue(cueId: String?) {
        _state.update { it.copy(selectedCueId = cueId) }
    }

    private fun addCue(atMs: Long?) {
        val state = _state.value
        val time = atMs ?: state.playheadMs
        val cue = SubtitleCue(
            id = SubtitleCue.newId(),
            startMs = time,
            endMs = time + DEFAULT_CUE_DURATION,
            lines = listOf("New cue"),
        )
        mutateAndPersist(state.track, state.sourceFileName) { SubtitleEditor.insertSorted(it, cue) }
        _state.update { it.copy(selectedCueId = cue.id, toast = "Cue added") }
    }

    private fun deleteCue(cueId: String) {
        val state = _state.value
        val remaining = state.track.cues.filterNot { it.id == cueId }
        mutateAndPersist(state.track, state.sourceFileName) { SubtitleEditor.removeCue(it, cueId) }
        _state.update { it.copy(selectedCueId = remaining.firstOrNull()?.id) }
    }

    private fun duplicateCue(cueId: String) {
        val state = _state.value
        val source = state.track.cues.firstOrNull { it.id == cueId } ?: return
        val clone = source.copy(
            id = SubtitleCue.newId(),
            startMs = source.endMs,
            endMs = source.endMs + source.durationMs,
        )
        mutateAndPersist(state.track, state.sourceFileName) { SubtitleEditor.insertSorted(it, clone) }
    }

    private fun updateCueText(cueId: String, text: String) {
        val state = _state.value
        val lines = text.split("\n")
        mutateAndPersist(state.track, state.sourceFileName) { track ->
            SubtitleEditor.updateCue(track, cueId) { it.copy(lines = lines) }
        }
    }

    private fun updateCueTiming(cueId: String, startMs: Long, endMs: Long) {
        val clampedStart = startMs.coerceAtLeast(0)
        val clampedEnd = endMs.coerceAtLeast(clampedStart)
        val state = _state.value
        mutateAndPersist(state.track, state.sourceFileName) { track ->
            SubtitleEditor.updateCue(track, cueId) { it.copy(startMs = clampedStart, endMs = clampedEnd) }
        }
    }

    private fun nudgeSelected(deltaMs: Long) {
        val cue = _state.value.selectedCue ?: return
        updateCueTiming(cue.id, cue.startMs + deltaMs, cue.endMs + deltaMs)
    }

    private fun updateStyle(transform: (com.motion.core.model.SubtitleStyle) -> com.motion.core.model.SubtitleStyle) {
        val state = _state.value
        val newTrack = state.track.copy(style = transform(state.track.style))
        mutateAndPersist(newTrack, state.sourceFileName) { it }
    }

    // ------------------------------------------------------------------
    // Tools
    // ------------------------------------------------------------------

    private fun applyTimeShift(offsetMs: Long) {
        val state = _state.value
        val result = TimeShiftOperation.apply(state.track, offsetMs)
        mutateAndPersist(result.track, state.sourceFileName) { it }
        _state.update {
            it.copy(sheet = null, toast = "Cues shifted by $offsetMs ms (±${result.clampedCues} clamped)")
        }
        refreshValidation()
    }

    private fun applyAutoSplit(maxCharsPerCue: Int) {
        val state = _state.value
        val result = AutoSplitOperation.apply(state.track, maxCharsPerCue)
        mutateAndPersist(result.track, state.sourceFileName) { it }
        if (result.splitCount > 0) {
            _state.update { it.copy(sheet = null, toast = "Split ${result.splitCount + 1} into ${result.splitCount} extra cue(s)") }
        } else {
            _state.update { it.copy(sheet = null, toast = "No cue needed splitting") }
        }
        refreshValidation()
    }

    private fun applyAutoMerge(maxDurationMs: Long, maxChars: Int) {
        val state = _state.value
        val result = AutoMergeOperation.apply(state.track, maxDurationMs, maxChars)
        mutateAndPersist(result.track, state.sourceFileName) { it }
        _state.update {
            it.copy(sheet = null, toast = "Merged ${result.mergedCount} cue(s)")
        }
        refreshValidation()
    }

    private fun applySearchReplace(find: String, replace: String, caseSensitive: Boolean) {
        val state = _state.value
        val result = SearchReplaceOperation.apply(
            state.track,
            SearchReplaceOperation.Query(find, replace, caseSensitive),
        )
        if (result.replacements == 0) {
            _state.update { it.copy(sheet = null, toast = "No matches for “$find”") }
            return
        }
        mutateAndPersist(result.track, state.sourceFileName) { it }
        _state.update { it.copy(sheet = null, toast = "Replaced ${result.replacements} match(es)") }
        refreshValidation()
    }

    // ------------------------------------------------------------------
    // Export / persistence
    // ------------------------------------------------------------------

    private fun exportSubtitles(format: SubtitleFormat) {
        val result = repository.serialize(_state.value.track, format)
        val content = result.getOrNull()
        if (content == null) {
            _state.update { it.copy(toast = "Could not serialize to ${format.extension}") }
            return
        }
        _state.update {
            it.copy(sheet = null, toast = "${format.extension.uppercase()} exported (${content.length} chars)")
        }
        // The exporter writes the sidecar in the export feature; kept here for
        // the toast plus future storage wiring.
    }

    private fun persistToProject(targetProjectId: String) {
        val state = _state.value
        _state.update { it.copy(projectId = targetProjectId) }
        persist(state.track, state.track.format, state.sourceFileName)
        _state.update { it.copy(toast = "Subtitles saved to project") }
    }

    private fun refreshValidation() {
        val issues = repository.validate(_state.value.track)
        _state.update { it.copy(validationIssues = issues) }
    }

    // ------------------------------------------------------------------
    // Persistence helper
    // ------------------------------------------------------------------

    private fun mutateAndPersist(
        current: SubtitleTrack,
        sourceFileName: String?,
        mutate: (SubtitleTrack) -> SubtitleTrack,
    ) {
        val track = mutate(current)
        _state.update { it.copy(track = track) }
        persist(track, track.format, null)
    }

    private fun persist(track: SubtitleTrack, format: SubtitleFormat, fileName: String?) {
        val projectId = _state.value.projectId
        if (projectId.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            subtitleStore.save(projectId, track, format, fileName)
        }
    }

    private companion object {
        const val TICK_MS = 50L
        const val DEFAULT_CUE_DURATION = 2_000L
    }
}
