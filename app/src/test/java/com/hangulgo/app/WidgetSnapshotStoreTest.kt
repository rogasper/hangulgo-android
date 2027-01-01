package com.hangulgo.app

import com.hangulgo.app.core.widget.HangulGoWidgetSnapshot
import com.hangulgo.app.core.widget.WidgetDeepLink
import com.hangulgo.app.core.widget.WidgetSnapshotStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetSnapshotStoreTest {

    @Test
    fun snapshotJsonRoundTripPreservesAllFields() {
        val original = HangulGoWidgetSnapshot(
            hangul = "잔액",
            spokenHangul = "자낵",
            romanization = "ja-naek",
            meaningId = "Saldo akun tersedia",
            batchimBreakdown = "잔 (ㄴ) + 액 (ㄱ) · Liaison [자낵]",
            tagKey = "정산",
            dueCount = 7,
            streakDays = 21,
            averageMasteryPct = 89,
            noRomanizationActive = true,
            freezeNewCards = true,
            updatedAtEpochSec = 1_760_000_000L
        )

        val encoded = WidgetSnapshotStore.encodeToJson(original)
        val decoded = WidgetSnapshotStore.decodeFromJson(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun fallbackSnapshotRotatesDeterministicallyAcrossSixTerms() {
        val day1 = WidgetSnapshotStore.fallbackSnapshot(dayOfYear = 1, nowEpochSec = 100L)
        val day2 = WidgetSnapshotStore.fallbackSnapshot(dayOfYear = 2, nowEpochSec = 100L)
        val day7 = WidgetSnapshotStore.fallbackSnapshot(dayOfYear = 7, nowEpochSec = 100L)

        assertEquals("송금", day1.hangul)
        assertEquals("환율", day2.hangul)
        assertEquals(day1.hangul, day7.hangul)
    }

    @Test
    fun deepLinkParserHandlesFsrsStudyAndInvalidUris() {
        assertEquals(WidgetDeepLink.FsrsReview, WidgetDeepLink.parse("hangulgo://fsrs-review"))
        assertEquals(WidgetDeepLink.Study(1), WidgetDeepLink.parse("hangulgo://study"))
        assertEquals(WidgetDeepLink.Study(3), WidgetDeepLink.parse("hangulgo://study?mode=3"))
        assertEquals(WidgetDeepLink.Study(4), WidgetDeepLink.parse("hangulgo://study?mode=99"))
        assertNull(WidgetDeepLink.parse("https://hangulgo.app/fsrs-review"))
        assertNull(WidgetDeepLink.parse("hangulgo://unknown"))
        assertNull(WidgetDeepLink.parse(null))
    }
}
