package com.motion.core.storage

import android.content.Context
import com.motion.core.common.getOrNull
import com.motion.core.model.SubtitleFormat
import com.motion.core.model.SubtitleTrack
import com.motion.core.storage.db.SubtitleDao
import com.motion.core.storage.db.SubtitleEntity
import com.motion.core.subtitle.SubtitleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Saves subtitle data per project — both a serialized cache (Room) for fast
 * reopening and a real sidecar file in app storage that can be shared/exported.
 */
class SubtitleAssetStore(
    private val appContext: Context,
    private val subtitleDao: SubtitleDao,
    private val repository: SubtitleRepository,
) {
    private val subtitlesDir: File = File(appContext.filesDir, "subtitles").apply { mkdirs() }

    suspend fun save(projectId: String, track: SubtitleTrack, format: SubtitleFormat, sourceFileName: String?) {
        val now = System.currentTimeMillis()
        subtitleDao.upsert(
            SubtitleEntity(
                projectId = projectId,
                trackJson = kotlinx.serialization.json.Json.encodeToString(
                    SubtitleTrack.serializer(),
                    track,
                ),
                format = format.name,
                sourceFileName = sourceFileName,
                encoding = "UTF-8",
                updatedAt = now,
            ),
        )
        persistSidecarFile(projectId, track, format)
    }

    suspend fun load(projectId: String): SubtitleTrack? = withContext(Dispatchers.IO) {
        val entity = subtitleDao.getForProject(projectId) ?: return@withContext null
        runCatching {
            kotlinx.serialization.json.Json.decodeFromString(
                SubtitleTrack.serializer(),
                entity.trackJson,
            )
        }.getOrNull()
    }

    suspend fun delete(projectId: String) {
        subtitleDao.deleteForProject(projectId)
        subtitlesDir.listFiles()?.filter { it.name.startsWith(projectId) }?.forEach { it.delete() }
    }

    /**
     * Materializes the current track as `{projectId}.{ext}` under filesDir.
     */
    fun persistSidecarFile(projectId: String, track: SubtitleTrack, format: SubtitleFormat): File {
        val text = when (format) {
            SubtitleFormat.SRT -> repository.serialize(track, SubtitleFormat.SRT).getOrNull()
            SubtitleFormat.VTT -> repository.serialize(track, SubtitleFormat.VTT).getOrNull()
            SubtitleFormat.ASS -> null
        } ?: return File(subtitlesDir, "$projectId.txt")
        val file = File(subtitlesDir, "$projectId.${format.extension}")
        file.writeText(text)
        return file
    }

    suspend fun sidecarFile(projectId: String): File? {
        val track = load(projectId) ?: return null
        val entity = subtitleDao.getForProject(projectId) ?: return null
        val format = runCatching { SubtitleFormat.valueOf(entity.format) }.getOrNull() ?: return null
        return persistSidecarFile(projectId, track, format)
    }

    fun sidecarFileSync(projectId: String, format: SubtitleFormat, content: String): File {
        val file = File(subtitlesDir, "$projectId.${format.extension}")
        file.writeText(content)
        return file
    }
}