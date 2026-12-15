package com.motion.feature.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motion.core.model.Project
import com.motion.core.storage.ProjectRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditorViewModel(
    private val projectRepository: ProjectRepository,
) : ViewModel() {

    data class UiState(
        val projectId: String = "",
        val project: Project? = null,
        val loading: Boolean = true,
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun load(projectId: String) {
        viewModelScope.launch {
            val project = projectRepository.getById(projectId)
            _state.update {
                it.copy(projectId = projectId, project = project, loading = false)
            }
        }
    }
}