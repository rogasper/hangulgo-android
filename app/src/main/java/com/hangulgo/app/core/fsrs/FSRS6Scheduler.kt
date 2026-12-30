package com.hangulgo.app.core.fsrs

import java.util.Locale
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

enum class ReviewRating(val value: Int) {
    AGAIN(1),
    HARD(2),
    GOOD(3),
    EASY(4)
}

enum class FSRSState(val rawValue: String) {
    NEW("NEW"),
    LEARNING("LEARNING"),
    REVIEW("REVIEW"),
    RELEARNING("RELEARNING");

    companion object {
        fun fromRaw(raw: String): FSRSState {
            return entries.firstOrNull { it.rawValue == raw } ?: NEW
        }
    }
}

data class FSRSSnapshot(
    val stability: Double,
    val difficulty: Double,
    val elapsedDays: Int,
    val scheduledDays: Int,
    val reps: Int,
    val lapses: Int,
    val state: FSRSState,
    val dueTimestamp: Long,
    val lastReviewTimestamp: Long
) {
    companion object {
        val Initial = FSRSSnapshot(
            stability = 0.0,
            difficulty = 5.0,
            elapsedDays = 0,
            scheduledDays = 0,
            reps = 0,
            lapses = 0,
            state = FSRSState.NEW,
            dueTimestamp = 0L,
            lastReviewTimestamp = 0L
        )
    }
}

data class FSRSQueueItem(
    val id: String,
    val snapshot: FSRSSnapshot
)

/**
 * Offline-first FSRS-6 spaced repetition scheduler with anti-backlog freeze support.
 */
class FSRS6Scheduler(
    weights: List<Double> = DEFAULT_WEIGHTS,
    desiredRetention: Double = 0.9,
    maximumIntervalDays: Int = 36500
) {
    val weights: List<Double> = if (weights.size == 21) weights else DEFAULT_WEIGHTS
    val desiredRetention: Double = desiredRetention.coerceIn(0.7, 0.99)
    val maximumIntervalDays: Int = max(1, maximumIntervalDays)

    fun retrievability(stability: Double, elapsedDays: Double): Double {
        if (stability <= 0.0) return 0.0
        val elapsed = max(0.0, elapsedDays)
        val decay = max(0.01, weights[20])
        val factor = 0.9.pow(-1.0 / decay) - 1.0
        return (1.0 + factor * (elapsed / stability)).pow(-decay)
    }

    fun nextIntervalDays(stability: Double): Int {
        val decay = max(0.01, weights[20])
        val factor = 0.9.pow(-1.0 / decay) - 1.0
        val rawInterval = (max(0.1, stability) / factor) * (desiredRetention.pow(-1.0 / decay) - 1.0)
        return min(maximumIntervalDays, max(1, rawInterval.roundToInt()))
    }

    fun review(
        snapshot: FSRSSnapshot,
        rating: ReviewRating,
        nowUnixSeconds: Long = System.currentTimeMillis() / 1000L
    ): FSRSSnapshot {
        val elapsedDays = if (snapshot.lastReviewTimestamp > 0L) {
            max(0, ((nowUnixSeconds - snapshot.lastReviewTimestamp) / 86_400L).toInt())
        } else {
            0
        }

        val newStability: Double
        val newDifficulty: Double
        val nextState: FSRSState
        var newLapses = snapshot.lapses
        val newReps = snapshot.reps + 1

        if (snapshot.state == FSRSState.NEW || snapshot.reps == 0) {
            newStability = max(0.1, initStability(rating))
            newDifficulty = clampDifficulty(initDifficulty(rating))
            when (rating) {
                ReviewRating.AGAIN -> {
                    nextState = FSRSState.LEARNING
                    newLapses += 1
                }
                ReviewRating.HARD -> {
                    nextState = FSRSState.LEARNING
                }
                ReviewRating.GOOD, ReviewRating.EASY -> {
                    nextState = FSRSState.REVIEW
                }
            }
        } else {
            newDifficulty = nextDifficulty(current = snapshot.difficulty, rating = rating)
            newStability = if (elapsedDays < 1) {
                max(0.1, shortTermStability(stability = snapshot.stability, rating = rating))
            } else {
                val r = retrievability(stability = snapshot.stability, elapsedDays = elapsedDays.toDouble())
                if (rating == ReviewRating.AGAIN) {
                    max(0.1, forgetStability(difficulty = newDifficulty, stability = snapshot.stability, retrievability = r))
                } else {
                    max(0.1, recallStability(difficulty = newDifficulty, stability = snapshot.stability, retrievability = r, rating = rating))
                }
            }

            if (rating == ReviewRating.AGAIN) {
                nextState = FSRSState.RELEARNING
                newLapses += 1
            } else {
                nextState = FSRSState.REVIEW
            }
        }

        val scheduledDays: Int
        val dueTimestamp: Long
        if (rating == ReviewRating.AGAIN && (nextState == FSRSState.LEARNING || nextState == FSRSState.RELEARNING)) {
            scheduledDays = 0
            dueTimestamp = nowUnixSeconds + 600L
        } else {
            scheduledDays = nextIntervalDays(newStability)
            dueTimestamp = nowUnixSeconds + scheduledDays.toLong() * 86_400L
        }

        return FSRSSnapshot(
            stability = newStability,
            difficulty = newDifficulty,
            elapsedDays = elapsedDays,
            scheduledDays = scheduledDays,
            reps = newReps,
            lapses = newLapses,
            state = nextState,
            dueTimestamp = dueTimestamp,
            lastReviewTimestamp = nowUnixSeconds
        )
    }

    /**
     * Orders due reviews by highest forgetting risk (lowest retrievability) first.
     * When [freezeNewCards] is enabled, [FSRSState.NEW] cards are excluded from the queue.
     */
    fun buildDueQueue(
        items: List<FSRSQueueItem>,
        freezeNewCards: Boolean,
        nowUnixSeconds: Long = System.currentTimeMillis() / 1000L
    ): List<FSRSQueueItem> {
        val eligible = items.filter { item ->
            if (freezeNewCards && item.snapshot.state == FSRSState.NEW) {
                false
            } else {
                item.snapshot.state == FSRSState.NEW || item.snapshot.dueTimestamp <= nowUnixSeconds
            }
        }

        return eligible.sortedWith { lhs, rhs ->
            val lhsIsNew = lhs.snapshot.state == FSRSState.NEW
            val rhsIsNew = rhs.snapshot.state == FSRSState.NEW
            if (lhsIsNew != rhsIsNew) {
                return@sortedWith if (lhsIsNew) 1 else -1
            }
            if (lhsIsNew && rhsIsNew) {
                return@sortedWith lhs.id.compareTo(rhs.id)
            }
            val lhsElapsed = if (lhs.snapshot.lastReviewTimestamp > 0L) {
                max(0L, nowUnixSeconds - lhs.snapshot.lastReviewTimestamp).toDouble() / 86_400.0
            } else {
                0.0
            }
            val rhsElapsed = if (rhs.snapshot.lastReviewTimestamp > 0L) {
                max(0L, nowUnixSeconds - rhs.snapshot.lastReviewTimestamp).toDouble() / 86_400.0
            } else {
                0.0
            }
            val lhsR = retrievability(stability = lhs.snapshot.stability, elapsedDays = lhsElapsed)
            val rhsR = retrievability(stability = rhs.snapshot.stability, elapsedDays = rhsElapsed)
            if (abs(lhsR - rhsR) > 1e-6) {
                return@sortedWith lhsR.compareTo(rhsR)
            }
            lhs.snapshot.dueTimestamp.compareTo(rhs.snapshot.dueTimestamp)
        }
    }

    /**
     * Computes human-readable Indonesian interval labels for each rating button.
     */
    fun previewIntervals(
        snapshot: FSRSSnapshot,
        nowUnixSeconds: Long = System.currentTimeMillis() / 1000L
    ): Map<ReviewRating, String> {
        val result = LinkedHashMap<ReviewRating, String>(ReviewRating.entries.size)
        for (rating in ReviewRating.entries) {
            val simulated = review(snapshot = snapshot, rating = rating, nowUnixSeconds = nowUnixSeconds)
            val days = simulated.scheduledDays
            result[rating] = when {
                days == 0 -> "10m"
                days == 1 -> "1 hr"
                days < 30 -> "$days hr"
                days < 365 -> {
                    val months = max(1, (days.toDouble() / 30.0).roundToInt())
                    "$months bln"
                }
                else -> String.format(Locale.US, "%.1f thn", days.toDouble() / 365.0)
            }
        }
        return result
    }

    // FSRS-6 Core Equations

    private fun initStability(rating: ReviewRating): Double {
        return weights[rating.value - 1]
    }

    private fun initDifficulty(rating: ReviewRating): Double {
        return weights[4] - exp(weights[5] * (rating.value - 1).toDouble()) + 1.0
    }

    private fun clampDifficulty(d: Double): Double {
        return d.coerceIn(1.0, 10.0)
    }

    private fun linearDamping(delta: Double, oldDifficulty: Double): Double {
        return delta * (10.0 - oldDifficulty) / 9.0
    }

    private fun meanReversion(initialD: Double, currentD: Double): Double {
        return weights[7] * initialD + (1.0 - weights[7]) * currentD
    }

    private fun nextDifficulty(current: Double, rating: ReviewRating): Double {
        val delta = -weights[6] * (rating.value - 3).toDouble()
        val updated = current + linearDamping(delta = delta, oldDifficulty = current)
        return clampDifficulty(meanReversion(initialD = initDifficulty(ReviewRating.EASY), currentD = updated))
    }

    private fun shortTermStability(stability: Double, rating: ReviewRating): Double {
        val sync = exp(weights[17] * ((rating.value - 3).toDouble() + weights[18])) *
            max(0.1, stability).pow(-weights[19])
        val multiplier = if (rating == ReviewRating.AGAIN || rating == ReviewRating.HARD) {
            min(1.0, sync)
        } else {
            max(1.0, sync)
        }
        return stability * multiplier
    }

    private fun recallStability(
        difficulty: Double,
        stability: Double,
        retrievability: Double,
        rating: ReviewRating
    ): Double {
        val hardPenalty = if (rating == ReviewRating.HARD) weights[15] else 1.0
        val easyBonus = if (rating == ReviewRating.EASY) weights[16] else 1.0
        val factor = exp(weights[8]) *
            (11.0 - difficulty) *
            max(0.1, stability).pow(-weights[9]) *
            (exp((1.0 - retrievability) * weights[10]) - 1.0) *
            hardPenalty *
            easyBonus
        return stability * (1.0 + factor)
    }

    private fun forgetStability(
        difficulty: Double,
        stability: Double,
        retrievability: Double
    ): Double {
        val newS = weights[11] *
            difficulty.pow(-weights[12]) *
            ((max(0.1, stability) + 1.0).pow(weights[13]) - 1.0) *
            exp((1.0 - retrievability) * weights[14])
        return min(stability, newS)
    }

    companion object {
        val DEFAULT_WEIGHTS: List<Double> = listOf(
            0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194,
            0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629,
            1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542
        )
    }
}
