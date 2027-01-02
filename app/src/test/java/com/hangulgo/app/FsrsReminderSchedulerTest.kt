package com.hangulgo.app

import com.hangulgo.app.core.notification.FsrsReminderScheduler
import com.hangulgo.app.data.local.WritingProgressEntity
import com.hangulgo.app.ui.viewmodel.HangulGoUiState
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class FsrsReminderSchedulerTest {

    @Test
    fun computeInitialDelayMillis_schedulesSameDayIfFutureAndNextDayIfPast() {
        val zone = ZoneId.of("Asia/Jakarta")
        val morning = ZonedDateTime.of(2027, 1, 2, 10, 0, 0, 0, zone)

        // 19:00 is 9 hours ahead -> 9 * 3600 * 1000 ms
        val sameDayDelay = FsrsReminderScheduler.computeInitialDelayMillis(morning, hour = 19, minute = 0)
        assertEquals(9L * 3_600_000L, sameDayDelay)

        // 08:00 already passed -> 22 hours ahead (next day 08:00)
        val nextDayDelay = FsrsReminderScheduler.computeInitialDelayMillis(morning, hour = 8, minute = 0)
        assertEquals(22L * 3_600_000L, nextDayDelay)
    }

    @Test
    fun masteredWritingCount_countsOnlyGlyphsAtThreeReps() {
        val state = HangulGoUiState(
            writingProgress = mapOf(
                "ㄱ" to WritingProgressEntity(glyph = "ㄱ", repCount = 3, rewarded = true),
                "ㄴ" to WritingProgressEntity(glyph = "ㄴ", repCount = 2, rewarded = false),
                "ㅏ" to WritingProgressEntity(glyph = "ㅏ", repCount = 3, rewarded = true)
            )
        )
        assertEquals(2, state.masteredWritingCount)
    }
}
