package com.hangulgo.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        VocabCardEntity::class,
        MasteryMetricEntity::class,
        DailyTaskEntity::class,
        WritingProgressEntity::class,
        UserProfileEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class HangulGoDatabase : RoomDatabase() {
    abstract fun vocabCardDao(): VocabCardDao
    abstract fun masteryMetricDao(): MasteryMetricDao
    abstract fun dailyTaskDao(): DailyTaskDao
    abstract fun writingProgressDao(): WritingProgressDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: HangulGoDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS writing_progress (
                        glyph TEXT NOT NULL PRIMARY KEY,
                        repCount INTEGER NOT NULL,
                        rewarded INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("ALTER TABLE user_profile ADD COLUMN displayName TEXT NOT NULL DEFAULT 'Learner'")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN reminderEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN reminderHour INTEGER NOT NULL DEFAULT 19")
                db.execSQL("ALTER TABLE user_profile ADD COLUMN reminderMinute INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): HangulGoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HangulGoDatabase::class.java,
                    "hangulgo.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
