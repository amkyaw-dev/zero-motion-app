package com.motion.core.storage.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface SubtitleDao {

    @Query("SELECT * FROM subtitle_tracks WHERE projectId = :projectId")
    suspend fun getForProject(projectId: String): SubtitleEntity?

    @Query("SELECT * FROM subtitle_tracks")
    suspend fun getAll(): List<SubtitleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: SubtitleEntity)

    @Query("DELETE FROM subtitle_tracks WHERE projectId = :projectId")
    suspend fun deleteForProject(projectId: String)

    @Query("SELECT COUNT(*) FROM subtitle_tracks")
    suspend fun count(): Int
}