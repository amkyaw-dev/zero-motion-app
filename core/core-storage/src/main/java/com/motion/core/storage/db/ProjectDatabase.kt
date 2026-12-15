package com.motion.core.storage.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ProjectEntity::class,
        SubtitleEntity::class,
        AssetEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class ProjectDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao
    abstract fun subtitleDao(): SubtitleDao
    abstract fun assetDao(): AssetDao

    companion object {
        @Volatile
        private var instance: ProjectDatabase? = null

        fun get(context: Context): ProjectDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    ProjectDatabase::class.java,
                    "zero_motion.db",
                ).build().also { instance = it }
            }
    }
}