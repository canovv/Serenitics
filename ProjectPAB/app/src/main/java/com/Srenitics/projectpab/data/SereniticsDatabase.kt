package com.Srenitics.projectpab.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class, SleepRecordEntity::class, MoodRecordEntity::class],
    version = 2, // Incremented version number
    exportSchema = false
)
abstract class SereniticsDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun sleepDao(): SleepDao
    abstract fun moodDao(): MoodDao

    companion object {
        @Volatile
        private var INSTANCE: SereniticsDatabase? = null

        fun getInstance(context: Context): SereniticsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SereniticsDatabase::class.java,
                    "serenitics.db"
                )
                    // This will clear the database on schema change. 
                    // For a production app, you'd implement a proper migration.
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}


