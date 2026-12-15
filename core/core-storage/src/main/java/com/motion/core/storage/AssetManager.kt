package com.motion.core.storage

import android.content.Context
import android.net.Uri
import com.motion.core.storage.db.AssetDao
import com.motion.core.storage.db.AssetEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Manages media assets: copies picked files into app storage and keeps a
 * Room index per project.
 */
class AssetManager(
    private val appContext: Context,
    private val assetDao: AssetDao,
) {
    private val assetsDir: File = File(appContext.filesDir, "assets").apply { mkdirs() }

    /**
     * Copies [uri] into app-private storage and registers it under [projectId].
     *
     * Media imported through the document picker may be large and the source
     * provider can revoke access at any time, so we copy immediately.
     */
    suspend fun import(
        projectId: String,
        uri: Uri,
        fileName: String,
        mimeType: String?,
        sizeBytes: Long,
    ): AssetEntity = withContext(Dispatchers.IO) {
        val safeName = fileName.replace(Regex("""[^A-Za-z0-9._-]"""), "_")
        val destination = File(assetsDir, "${System.currentTimeMillis()}-$safeName")

        appContext.contentResolver.openInputStream(uri)?.use { input ->
            destination.outputStream().use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Cannot open $uri")

        val entity = AssetEntity(
            id = "asset-${System.currentTimeMillis()}",
            projectId = projectId,
            fileName = fileName,
            mimeType = mimeType,
            uriOrPath = destination.absolutePath,
            sizeBytes = sizeBytes,
            importedAt = System.currentTimeMillis(),
        )
        assetDao.upsert(entity)
        entity
    }

    suspend fun forProject(projectId: String): List<AssetEntity> =
        assetDao.getForProject(projectId)

    fun resolveFile(entity: AssetEntity): File? {
        val file = File(entity.uriOrPath)
        return file.takeIf { it.exists() }
    }

    suspend fun deleteForProject(projectId: String) {
        assetDao.getForProject(projectId).forEach { entity ->
            File(entity.uriOrPath).delete()
        }
        assetDao.deleteForProject(projectId)
    }
}