package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.PhotoDao
import com.example.data.local.entity.PhotoEntity

@Database(
    entities = [PhotoEntity::class],
    version = 2,
    exportSchema = false
)
abstract class KdfDatabase : RoomDatabase() {

    abstract fun photoDao(): PhotoDao

    companion object {
        @Volatile
        private var INSTANCE: KdfDatabase? = null

        fun getDatabase(context: Context): KdfDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KdfDatabase::class.java,
                    "kdf_camera_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
