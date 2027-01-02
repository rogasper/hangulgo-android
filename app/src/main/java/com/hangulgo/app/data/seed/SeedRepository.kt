package com.hangulgo.app.data.seed

import android.content.Context
import com.hangulgo.app.data.local.DailyTaskEntity
import com.hangulgo.app.data.local.HangulGoDatabase
import com.hangulgo.app.data.local.MasteryMetricEntity
import com.hangulgo.app.data.local.UserProfileEntity
import com.hangulgo.app.data.local.VocabCardEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

fun VocabCardSeed.toEntity(sortOrder: Int): VocabCardEntity {
    return VocabCardEntity(
        cardId = id,
        domain = domain,
        tagKey = tagKey,
        hangul = hangul,
        spokenHangul = spokenHangul,
        romanization = romanization,
        meaningId = meaningId,
        batchimRule = batchimRule,
        batchimBreakdown = batchimBreakdown,
        inSrsDeck = inDefaultDeck,
        sortOrder = sortOrder,
        stability = fsrs.stability,
        difficulty = fsrs.difficulty,
        elapsedDays = fsrs.elapsedDays,
        scheduledDays = fsrs.scheduledDays,
        reps = fsrs.reps,
        lapses = fsrs.lapses,
        stateRaw = fsrs.state,
        dueTimestamp = fsrs.dueTimestamp,
        lastReviewTimestamp = 0L
    )
}

fun HeatmapItemSeed.toEntity(sortOrder: Int, attempts: Int = 0): MasteryMetricEntity {
    val resolvedAttempts = if (initialAccuracyPct > 0 && attempts == 0) 20 else attempts
    return MasteryMetricEntity(
        glyph = glyph,
        category = category,
        accuracyPct = initialAccuracyPct,
        attempts = resolvedAttempts,
        correctCount = (resolvedAttempts.toDouble() * initialAccuracyPct.toDouble() / 100.0).roundToInt(),
        sortOrder = sortOrder
    )
}

fun DailyTaskSeed.toEntity(sortOrder: Int): DailyTaskEntity {
    return DailyTaskEntity(
        taskId = id,
        title = title,
        subtitle = subtitle,
        rewardXp = rewardXp,
        targetMode = targetMode,
        statusRaw = initialStatus,
        sortOrder = sortOrder
    )
}

object SeedRepository {
    suspend fun seedIfNeeded(
        context: Context,
        db: HangulGoDatabase
    ): SeedPayload = withContext(Dispatchers.IO) {
        val payload = SeedLoader.loadFromAssets(context)

        val cardEntities = payload.cards.mapIndexed { index, card -> card.toEntity(index) }
        db.vocabCardDao().insertIgnore(cardEntities)

        val metricEntities = payload.heatmapItems.mapIndexed { index, metric -> metric.toEntity(index) }
        db.masteryMetricDao().insertIgnore(metricEntities)

        val taskEntities = payload.dailyTasks.mapIndexed { index, task -> task.toEntity(index) }
        db.dailyTaskDao().insertIgnore(taskEntities)

        if (db.userProfileDao().getProfile() == null) {
            db.userProfileDao().insertIgnore(UserProfileEntity())
        }

        payload
    }
}
