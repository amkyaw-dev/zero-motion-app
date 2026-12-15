package com.motion.core.storage

import com.motion.core.model.Project
import com.motion.core.storage.db.ProjectDao
import com.motion.core.storage.db.ProjectEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Persists [Project] documents through Room.
 */
class ProjectRepository(
    private val dao: ProjectDao,
) {

    fun observeAll(): Flow<List<Project>> =
        dao.observeAll().map { entities -> entities.mapNotNull { ProjectSerializer.tryFromJson(it.json) } }

    fun observeById(id: String): Flow<Project?> =
        dao.observeById(id).map { entity -> entity?.let { ProjectSerializer.tryFromJson(it.json) } }

    suspend fun getById(id: String): Project? =
        dao.getById(id)?.let { ProjectSerializer.tryFromJson(it.json) }

    suspend fun upsert(project: Project) {
        val now = System.currentTimeMillis()
        val merged = if (project.createdAt == 0L) project.copy(createdAt = now, updatedAt = now) else project
        dao.upsert(
            ProjectEntity(
                id = merged.id,
                name = merged.name,
                json = ProjectSerializer.toJson(merged),
                createdAt = merged.createdAt,
                updatedAt = now,
            ),
        )
    }

    suspend fun delete(projectId: String) = dao.deleteById(projectId)
}