package com.hangulgo.app

import com.hangulgo.app.core.fsrs.FSRS6Scheduler
import com.hangulgo.app.core.fsrs.FSRSState
import com.hangulgo.app.data.local.MasteryMetricEntity
import com.hangulgo.app.data.local.UserProfileEntity
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.ui.viewmodel.HangulGoUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HangulGoUiStateTest {
    private val sampleCards = listOf(
        VocabCardEntity(
            cardId = "c1",
            domain = "remittance_core",
            tagKey = "송금",
            hangul = "송금",
            spokenHangul = "송금",
            romanization = "song-geum",
            meaningId = "Transfer dana",
            batchimRule = "nasal",
            batchimBreakdown = "송 + 금",
            inSrsDeck = true,
            sortOrder = 0,
            stateRaw = FSRSState.NEW.rawValue
        ),
        VocabCardEntity(
            cardId = "c2",
            domain = "remittance_core",
            tagKey = "송금",
            hangul = "잔액",
            spokenHangul = "자낵",
            romanization = "jan-aek",
            meaningId = "Saldo rekening",
            batchimRule = "liaison",
            batchimBreakdown = "잔 + 액",
            inSrsDeck = true,
            sortOrder = 1,
            stability = 2.0,
            difficulty = 6.0,
            reps = 2,
            stateRaw = FSRSState.REVIEW.rawValue,
            dueTimestamp = 1_759_000_000L,
            lastReviewTimestamp = 1_758_500_000L
        ),
        VocabCardEntity(
            cardId = "c3",
            domain = "api_spec",
            tagKey = "연동",
            hangul = "연동",
            spokenHangul = "연동",
            romanization = "yeon-dong",
            meaningId = "Integrasi API",
            batchimRule = "nasal",
            batchimBreakdown = "연 + 동",
            inSrsDeck = false,
            sortOrder = 2,
            stateRaw = FSRSState.NEW.rawValue
        ),
        VocabCardEntity(
            cardId = "c4",
            domain = "remittance_core",
            tagKey = "송금",
            hangul = "한도",
            spokenHangul = "한도",
            romanization = "han-do",
            meaningId = "Limit transfer",
            batchimRule = "nasal",
            batchimBreakdown = "한 + 도",
            inSrsDeck = true,
            sortOrder = 3,
            stateRaw = FSRSState.NEW.rawValue
        )
    )

    @Test
    fun averageMasteryAndNoRomanizationThresholdWorkCorrectly() {
        val metrics = listOf(
            MasteryMetricEntity(glyph = "송", category = "batchim", accuracyPct = 90, sortOrder = 0),
            MasteryMetricEntity(glyph = "금", category = "batchim", accuracyPct = 80, sortOrder = 1)
        )
        val state = HangulGoUiState(metrics = metrics)
        assertEquals(85, state.averageMasteryPct)
        assertTrue(state.noRomanizationActive)

        val overriddenOff = state.copy(profile = UserProfileEntity(manualNoRomanizationOverride = false))
        assertFalse(overriddenOff.noRomanizationActive)

        val lowMastery = HangulGoUiState(
            metrics = listOf(MasteryMetricEntity(glyph = "액", category = "batchim", accuracyPct = 70, sortOrder = 0))
        )
        assertEquals(70, lowMastery.averageMasteryPct)
        assertFalse(lowMastery.noRomanizationActive)

        val emptyMastery = HangulGoUiState()
        assertEquals(0, emptyMastery.averageMasteryPct)
        assertFalse(emptyMastery.noRomanizationActive)
    }

    @Test
    fun filteredCardsAndPreviewRespectDomainAndSearchQuery() {
        val base = HangulGoUiState(cards = sampleCards)
        assertEquals(4, base.filteredCards().size)
        assertEquals(3, base.filteredPreviewCards().size)

        val byDomain = base.copy(activeDomainTag = "연동")
        assertEquals(listOf("c3"), byDomain.filteredCards().map { it.cardId })

        val byMeaning = base.copy(searchQuery = "saldo")
        assertEquals(listOf("c2"), byMeaning.filteredCards().map { it.cardId })

        val byRom = base.copy(searchQuery = "HAN-DO")
        assertEquals(listOf("c4"), byRom.filteredCards().map { it.cardId })

        val byHangul = base.copy(searchQuery = "송금")
        assertEquals(listOf("c1"), byHangul.filteredCards().map { it.cardId })
    }

    @Test
    fun dueCardsOrderReviewBeforeNewAndRespectFreezeFlag() {
        val scheduler = FSRS6Scheduler()
        val nowUnix = 1_760_000_000L

        val normalState = HangulGoUiState(cards = sampleCards, profile = UserProfileEntity(freezeNewCards = false))
        assertEquals(
            listOf("c2", "c1", "c3", "c4"),
            normalState.dueCards(scheduler, nowUnix).map { it.cardId }
        )

        val frozenState = HangulGoUiState(cards = sampleCards, profile = UserProfileEntity(freezeNewCards = true))
        assertEquals(
            listOf("c2"),
            frozenState.dueCards(scheduler, nowUnix).map { it.cardId }
        )
    }
}
