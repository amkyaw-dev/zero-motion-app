package com.motion.feature.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motion.core.model.Composition
import com.motion.core.model.Project
import com.motion.core.model.SubtitleTrack
import com.motion.core.storage.ProjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProjectsViewModel(
    private val projectRepository: ProjectRepository,
) : ViewModel() {

    val projects: StateFlow<List<Project>> = projectRepository.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun createProject(name: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val composition = Composition(
                id = "comp-${now}",
                name = "Main",
                subtitleTrack = SubtitleTrack(
                    id = SubtitleTrack.newId(),
                    name = "Subtitles",
                ),
            )
            val project = Project(
                id = "proj-$now",
                name = name.trim().ifBlank { "Untitled project" },
                createdAt = now,
                updatedAt = now,
                activeCompositionId = composition.id,
                compositions = listOf(composition),
            )
            projectRepository.upsert(project)
            onCreated(project.id)
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch { projectRepository.delete(projectId) }
    }
}