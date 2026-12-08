package com.permwatch.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PermEventEntity::class], version = 1, exportSchema = false)
abstract class PermWatchDatabase : RoomDatabase() {
    abstract fun permEventDao(): PermEventDao

    companion object {
        @Volatile
        private var INSTANCE: PermWatchDatabase? = null

        fun getInstance(context: Context): PermWatchDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PermWatchDatabase::class.java,
                    "perm_watch.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
