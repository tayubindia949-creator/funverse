package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        WatchHistoryEntity::class,
        DownloadEntity::class,
        CustomStreamEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FunverseDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun watchHistoryDao(): WatchHistoryDao
    abstract fun downloadDao(): DownloadDao
    abstract fun customStreamDao(): CustomStreamDao

    companion object {
        @Volatile
        private var INSTANCE: FunverseDatabase? = null

        fun getInstance(context: Context): FunverseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FunverseDatabase::class.java,
                    "funverse_library.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
