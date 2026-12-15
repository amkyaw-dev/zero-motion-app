package com.motion.core.storage.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AssetDao {

    @Query("SELECT * FROM assets WHERE projectId = :projectId ORDER BY importedAt DESC")
    suspend fun getForProject(projectId: String): List<AssetEntity>

    @Query("SELECT * FROM assets WHERE id = :id")
    suspend fun getById(id: String): AssetEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AssetEntity)

    @Query("DELETE FROM assets WHERE projectId = :projectId")
    suspend fun deleteForProject(projectId: String)
}