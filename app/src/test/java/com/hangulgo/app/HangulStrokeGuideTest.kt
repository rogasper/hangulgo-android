package com.hangulgo.app

import com.hangulgo.app.core.hangul.ConsonantGroup
import com.hangulgo.app.core.hangul.HangulEngine
import com.hangulgo.app.core.hangul.HangulStrokeGuide
import com.hangulgo.app.core.hangul.VowelGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HangulStrokeGuideTest {

    @Test
    fun strokeGuideCoversAll14BasicConsonantsAnd10BasicVowels() {
        val basicConsonants = HangulEngine.initialConsonants
            .filter { it.group == ConsonantGroup.BASIC }
            .map { it.glyph }
        val basicVowels = HangulEngine.vowels
            .filter { it.group == VowelGroup.BASIC }
            .map { it.glyph }

        assertEquals(14, basicConsonants.size)
        assertEquals(10, basicVowels.size)

        (basicConsonants + basicVowels).forEach { glyph ->
            val strokes = HangulStrokeGuide.strokesFor(glyph)
            assertTrue("Missing stroke guide for $glyph", strokes.isNotEmpty())
            strokes.forEach { stroke ->
                assertTrue("Stroke must have at least 2 points for $glyph", stroke.points.size >= 2)
                stroke.points.forEach { pt ->
                    assertTrue("x out of bounds for $glyph: ${pt.x}", pt.x in 0f..1f)
                    assertTrue("y out of bounds for $glyph: ${pt.y}", pt.y in 0f..1f)
                }
            }
        }
    }

    @Test
    fun evaluateStrokeCoveragePassesMatchingAndRejectsEmptyOrFullScribble() {
        val total = 100
        val core = BooleanArray(total) { it in 10 until 30 } // 20 pixels
        val tolerance = BooleanArray(total) { it in 5 until 35 } // 30 pixels

        // Exact match passes
        val exact = HangulStrokeGuide.evaluateStrokeCoverage(core, tolerance, core)
        assertTrue(exact.passed)
        assertEquals(100, exact.scorePct)

        // Empty ink fails
        val empty = HangulStrokeGuide.evaluateStrokeCoverage(core, tolerance, BooleanArray(total))
        assertFalse(empty.passed)
        assertEquals(0, empty.scorePct)

        // Full canvas scribble fails due to low precision (30/100 = 0.30 < 0.35)
        val scribble = HangulStrokeGuide.evaluateStrokeCoverage(core, tolerance, BooleanArray(total) { true })
        assertFalse(scribble.passed)
        assertEquals(30, scribble.precisionPct)
    }
}
