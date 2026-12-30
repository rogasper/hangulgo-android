package com.hangulgo.app

import com.hangulgo.app.core.hangul.HangulSpecAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Test

class HangulSpecAnalyzerTest {

    @Test
    fun extractHangulTokensDeduplicatesAndIgnoresAscii() {
        val tokens = HangulSpecAnalyzer.extractHangulTokens("POST /v1/송금: 송금 요청 시 잔액을 확인함.")
        assertEquals(listOf("송금", "요청", "시", "잔액을", "확인함"), tokens)
    }

    @Test
    fun analyzeCoverageMatchesStemsAndCalculatesPercentage() {
        val known = setOf("송금", "잔액", "확인")
        val report = HangulSpecAnalyzer.analyzeCoverage(
            text = "송금 잔액을 먼저 확인함",
            knownHangulWords = known
        )

        assertEquals(4, report.totalTokens)
        assertEquals(listOf("송금", "잔액을", "확인함"), report.knownTokens)
        assertEquals(listOf("먼저"), report.unknownTokens)
        assertEquals(75, report.coveragePct)
    }

    @Test
    fun autoBatchimBreakdownDescribesEachSyllable() {
        val breakdown = HangulSpecAnalyzer.autoBatchimBreakdown("한도")
        assertEquals("한 (batchim ㄴ) + 도 (tanpa batchim)", breakdown)
    }
}
