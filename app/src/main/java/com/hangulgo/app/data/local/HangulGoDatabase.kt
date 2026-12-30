package com.hangulgo.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        VocabCardEntity::class,
        MasteryMetricEntity::class,
        DailyTaskEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HangulGoDatabase : RoomDatabase() {
    abstract fun vocabCardDao(): VocabCardDao
    abstract fun masteryMetricDao(): MasteryMetricDao
    abstract fun dailyTaskDao(): DailyTaskDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: HangulGoDatabase? = null

        fun getInstance(context: Context): HangulGoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HangulGoDatabase::class.java,
                    "hangulgo.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
