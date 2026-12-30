package com.hangulgo.app

import com.hangulgo.app.core.fsrs.FSRS6Scheduler
import com.hangulgo.app.core.fsrs.FSRSQueueItem
import com.hangulgo.app.core.fsrs.FSRSSnapshot
import com.hangulgo.app.core.fsrs.FSRSState
import com.hangulgo.app.core.fsrs.ReviewRating
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FSRS6SchedulerTest {
    private val scheduler = FSRS6Scheduler()
    private val baseUnix = 1_760_000_000L

    @Test
    fun initialReviewsByRatingProduceExpectedStates() {
        val again = scheduler.review(FSRSSnapshot.Initial, ReviewRating.AGAIN, baseUnix)
        assertEquals(FSRSState.LEARNING, again.state)
        assertEquals(1, again.reps)
        assertEquals(1, again.lapses)
        assertEquals(0, again.scheduledDays)
        assertTrue(again.dueTimestamp > baseUnix)

        val hard = scheduler.review(FSRSSnapshot.Initial, ReviewRating.HARD, baseUnix)
        assertEquals(FSRSState.LEARNING, hard.state)
        assertEquals(0, hard.lapses)
        assertTrue(hard.scheduledDays >= 1)

        val good = scheduler.review(FSRSSnapshot.Initial, ReviewRating.GOOD, baseUnix)
        assertEquals(FSRSState.REVIEW, good.state)
        assertEquals(1, good.reps)
        assertTrue(good.stability > hard.stability)

        val easy = scheduler.review(FSRSSnapshot.Initial, ReviewRating.EASY, baseUnix)
        assertEquals(FSRSState.REVIEW, easy.state)
        assertTrue(easy.scheduledDays > good.scheduledDays)
    }

    @Test
    fun consecutiveGoodReviewsIncreaseIntervalAndAgainTriggersRelearning() {
        val first = scheduler.review(FSRSSnapshot.Initial, ReviewRating.GOOD, baseUnix)
        val afterDays = baseUnix + maxOf(2, first.scheduledDays).toLong() * 86_400L
        val second = scheduler.review(first, ReviewRating.GOOD, afterDays)

        assertEquals(FSRSState.REVIEW, second.state)
        assertEquals(2, second.reps)
        assertTrue(second.stability > first.stability)
        assertTrue(second.scheduledDays > first.scheduledDays)

        val afterFiveDays = afterDays + 5L * 86_400L
        val lapsed = scheduler.review(second, ReviewRating.AGAIN, afterFiveDays)
        assertEquals(FSRSState.RELEARNING, lapsed.state)
        assertEquals(1, lapsed.lapses)
        assertTrue(lapsed.stability < second.stability)
    }

    @Test
    fun buildDueQueuePrioritizesLowestRetrievabilityAndRespectsFreezeNewCards() {
        val lowRisk = FSRSQueueItem(
            id = "low_risk",
            snapshot = FSRSSnapshot(
                stability = 12.0,
                difficulty = 4.0,
                elapsedDays = 2,
                scheduledDays = 10,
                reps = 3,
                lapses = 0,
                state = FSRSState.REVIEW,
                dueTimestamp = baseUnix - 3_600L,
                lastReviewTimestamp = baseUnix - 2L * 86_400L
            )
        )

        val highRisk = FSRSQueueItem(
            id = "high_risk",
            snapshot = FSRSSnapshot(
                stability = 2.0,
                difficulty = 6.5,
                elapsedDays = 8,
                scheduledDays = 2,
                reps = 2,
                lapses = 1,
                state = FSRSState.REVIEW,
                dueTimestamp = baseUnix - 6L * 86_400L,
                lastReviewTimestamp = baseUnix - 8L * 86_400L
            )
        )

        val futureCard = FSRSQueueItem(
            id = "future",
            snapshot = FSRSSnapshot(
                stability = 5.0,
                difficulty = 5.0,
                elapsedDays = 0,
                scheduledDays = 5,
                reps = 1,
                lapses = 0,
                state = FSRSState.REVIEW,
                dueTimestamp = baseUnix + 5L * 86_400L,
                lastReviewTimestamp = baseUnix
            )
        )

        val newCard = FSRSQueueItem(id = "new_card", snapshot = FSRSSnapshot.Initial)

        val normalQueue = scheduler.buildDueQueue(
            items = listOf(lowRisk, newCard, futureCard, highRisk),
            freezeNewCards = false,
            nowUnixSeconds = baseUnix
        )
        assertEquals(listOf("high_risk", "low_risk", "new_card"), normalQueue.map { it.id })

        val frozenQueue = scheduler.buildDueQueue(
            items = listOf(lowRisk, newCard, futureCard, highRisk),
            freezeNewCards = true,
            nowUnixSeconds = baseUnix
        )
        assertEquals(listOf("high_risk", "low_risk"), frozenQueue.map { it.id })
    }

    @Test
    fun previewIntervalsFormatsAllFourRatings() {
        val previews = scheduler.previewIntervals(FSRSSnapshot.Initial, baseUnix)
        assertEquals(4, previews.size)
        assertEquals("10m", previews[ReviewRating.AGAIN])

        val hardDays = scheduler.review(FSRSSnapshot.Initial, ReviewRating.HARD, baseUnix).scheduledDays
        val easyDays = scheduler.review(FSRSSnapshot.Initial, ReviewRating.EASY, baseUnix).scheduledDays
        assertTrue(easyDays > hardDays)
        assertNotNull(previews[ReviewRating.HARD])
        assertNotNull(previews[ReviewRating.GOOD])
        assertNotNull(previews[ReviewRating.EASY])
    }

    @Test
    fun reviewedGoodCardLeavesDueQueue() {
        val reviewed = scheduler.review(FSRSSnapshot.Initial, ReviewRating.GOOD, baseUnix)
        val items = listOf(
            FSRSQueueItem(id = "term_songgeum", snapshot = reviewed),
            FSRSQueueItem(id = "term_janaek", snapshot = FSRSSnapshot.Initial)
        )

        val queue = scheduler.buildDueQueue(
            items = items,
            freezeNewCards = false,
            nowUnixSeconds = baseUnix
        )
        assertEquals(listOf("term_janaek"), queue.map { it.id })
    }
}
