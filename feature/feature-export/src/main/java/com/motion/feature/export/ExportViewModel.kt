package com.motion.feature.export

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motion.core.export.ExportConfig
import com.motion.core.model.SubtitleFormat
import com.motion.core.storage.ProjectRepository
import com.motion.core.subtitle.SubtitleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExportViewModel(
    private val projectRepository: ProjectRepository,
    private val subtitleRepository: SubtitleRepository,
) : ViewModel() {

    data class UiState(
        val projectId: String = "",
        val projectName: String = "",
        val cueCount: Int = 0,
        val issueCount: Int = 0,
        val config: ExportConfig = ExportConfig(),
        val isExporting: Boolean = false,
        val progress: Float = 0f,
        val message: String? = null,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun load(projectId: String) {
        viewModelScope.launch {
            val project = projectRepository.getById(projectId)
            val track = project?.activeComposition?.subtitleTrack
            _state.update {
                it.copy(
                    projectId = projectId,
                    projectName = project?.name ?: "Untitled",
                    cueCount = track?.cues?.size ?: 0,
                    issueCount = track?.let { subtitleRepository.validate(it).size } ?: 0,
                    config = project?.activeComposition?.let { comp ->
                        it.config.copy(
                            width = comp.width,
                            height = comp.height,
                            fps = comp.fps,
                            subtitleFormat = comp.subtitleTrack.format,
                        )
                    } ?: it.config,
                )
            }
        }
    }

    fun updateConfig(transform: (ExportConfig) -> ExportConfig) {
        _state.update { it.copy(config = transform(it.config)) }
    }

    fun setResolution(width: Int, height: Int) =
        updateConfig { it.copy(width = width, height = height) }

    fun setFps(fps: Float) = updateConfig { it.copy(fps = fps) }

    fun setBurnIn(enabled: Boolean) = updateConfig { it.copy(burnInSubtitles = enabled) }

    fun setSubtitleFormat(format: SubtitleFormat) =
        updateConfig { it.copy(subtitleFormat = format) }

    fun clearMessage() = _state.update { it.copy(message = null) }

    fun requestExport(projectId: String) {
        val state = _state.value
        val summary = if (state.config.burnInSubtitles) {
            "Burn-in render queued at ${state.config.width}×${state.config.height} @ ${state.config.fps.toInt()} fps"
        } else {
            "MP4 encode + .${state.config.subtitleFormat.extension} sidecar queued"
        }
        _state.update { it.copy(message = "$summary · ${state.cueCount} cue(s)") }
    }
}