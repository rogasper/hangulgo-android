package com.hangulgo.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.hangulgo.app.core.fsrs.FSRSSnapshot
import com.hangulgo.app.core.fsrs.FSRSState

@Entity(tableName = "vocab_cards")
data class VocabCardEntity(
    @PrimaryKey val cardId: String,
    val domain: String,
    val tagKey: String,
    val hangul: String,
    val spokenHangul: String,
    val romanization: String,
    val meaningId: String,
    val batchimRule: String,
    val batchimBreakdown: String,
    val inSrsDeck: Boolean,
    val sortOrder: Int,
    // FSRS-6 persisted state
    val stability: Double = 0.0,
    val difficulty: Double = 5.0,
    val elapsedDays: Int = 0,
    val scheduledDays: Int = 0,
    val reps: Int = 0,
    val lapses: Int = 0,
    val stateRaw: String = FSRSState.NEW.rawValue,
    val dueTimestamp: Long = 0L,
    val lastReviewTimestamp: Long = 0L
) {
    fun toFsrsSnapshot(): FSRSSnapshot {
        return FSRSSnapshot(
            stability = stability,
            difficulty = difficulty,
            elapsedDays = elapsedDays,
            scheduledDays = scheduledDays,
            reps = reps,
            lapses = lapses,
            state = FSRSState.fromRaw(stateRaw),
            dueTimestamp = dueTimestamp,
            lastReviewTimestamp = lastReviewTimestamp
        )
    }

    fun withFsrsSnapshot(snapshot: FSRSSnapshot): VocabCardEntity {
        return copy(
            stability = snapshot.stability,
            difficulty = snapshot.difficulty,
            elapsedDays = snapshot.elapsedDays,
            scheduledDays = snapshot.scheduledDays,
            reps = snapshot.reps,
            lapses = snapshot.lapses,
            stateRaw = snapshot.state.rawValue,
            dueTimestamp = snapshot.dueTimestamp,
            lastReviewTimestamp = snapshot.lastReviewTimestamp
        )
    }
}

@Entity(tableName = "mastery_metrics")
data class MasteryMetricEntity(
    @PrimaryKey val glyph: String,
    val category: String,
    val accuracyPct: Int,
    val attempts: Int = 20,
    val correctCount: Int = 0,
    val sortOrder: Int
)

@Entity(tableName = "daily_tasks")
data class DailyTaskEntity(
    @PrimaryKey val taskId: String,
    val title: String,
    val subtitle: String,
    val rewardXp: Int,
    val targetMode: Int,
    val statusRaw: String,
    val sortOrder: Int
)

@Entity(tableName = "writing_progress")
data class WritingProgressEntity(
    @PrimaryKey val glyph: String,
    val repCount: Int = 0,
    val rewarded: Boolean = false
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val profileKey: String = "default",
    val displayName: String = "Learner",
    val xp: Int = 480,
    val streakDays: Int = 14,
    val lastStudyTimestamp: Long = 0L,
    val freezeNewCards: Boolean = false,
    val manualNoRomanizationOverride: Boolean? = null,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 19,
    val reminderMinute: Int = 0
) {
    /**
     * Automatic mastery threshold >= 85% unless manually overridden by the learner.
     */
    fun isNoRomanizationActive(averageMasteryPct: Int): Boolean {
        return manualNoRomanizationOverride ?: (averageMasteryPct >= 85)
    }
}
