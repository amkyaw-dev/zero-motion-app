package com.motion.core.storage.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val json: String,
    val createdAt: Long,
    val updatedAt: Long,
)

/**
 * Cached, project-scoped subtitle payload so a project can re-open instantly
 * without re-parsing the original file.
 */
@Entity(tableName = "subtitle_tracks")
data class SubtitleEntity(
    @PrimaryKey val projectId: String,
    val trackJson: String,
    val format: String,
    val sourceFileName: String?,
    val encoding: String,
    val updatedAt: Long,
)

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val fileName: String,
    val mimeType: String?,
    val uriOrPath: String,
    val sizeBytes: Long,
    val importedAt: Long,
)