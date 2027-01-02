package com.hangulgo.app

import com.hangulgo.app.core.hangul.HangulEngine
import org.junit.Assert.assertEquals
import org.junit.Test

class HangulEngineTest {

    @Test
    fun assembleSyllable_withAndWithoutBatchim_matchesUnicode() {
        assertEquals("혹", HangulEngine.assembleSyllable("ㅎ", "ㅗ", "ㄱ"))
        assertEquals("송", HangulEngine.assembleSyllable("ㅅ", "ㅗ", "ㅇ"))
        assertEquals("아", HangulEngine.assembleSyllable("ㅇ", "ㅏ", ""))
        assertEquals("환", HangulEngine.assembleSyllable("ㅎ", "ㅘ", "ㄴ"))
        assertEquals("액", HangulEngine.assembleSyllable("ㅇ", "ㅐ", "ㄱ"))
    }

    @Test
    fun composeJamoSequence_buildsFinTechTermsAccurately() {
        assertEquals(
            listOf("송", "금"),
            HangulEngine.composeJamoSequence(listOf("ㅅ", "ㅗ", "ㅇ", "ㄱ", "ㅡ", "ㅁ"))
        )
        assertEquals(
            listOf("환", "율"),
            HangulEngine.composeJamoSequence(listOf("ㅎ", "ㅘ", "ㄴ", "ㅇ", "ㅠ", "ㄹ"))
        )
        assertEquals(
            listOf("확", "인"),
            HangulEngine.composeJamoSequence(listOf("ㅎ", "ㅘ", "ㄱ", "ㅇ", "ㅣ", "ㄴ"))
        )
        assertEquals(
            listOf("잔", "액"),
            HangulEngine.composeJamoSequence(listOf("ㅈ", "ㅏ", "ㄴ", "ㅇ", "ㅐ", "ㄱ"))
        )
        assertEquals(
            listOf("정", "산"),
            HangulEngine.composeJamoSequence(listOf("ㅈ", "ㅓ", "ㅇ", "ㅅ", "ㅏ", "ㄴ"))
        )
        assertEquals(
            listOf("연", "동"),
            HangulEngine.composeJamoSequence(listOf("ㅇ", "ㅕ", "ㄴ", "ㄷ", "ㅗ", "ㅇ"))
        )
    }

    @Test
    fun composeJamoSequence_lookaheadPreventsWrongBatchimBeforeVowel() {
        assertEquals(
            listOf("하", "나"),
            HangulEngine.composeJamoSequence(listOf("ㅎ", "ㅏ", "ㄴ", "ㅏ"))
        )
    }

    @Test
    fun decomposeSyllable_returnsExpectedJamos() {
        assertEquals(Triple("ㅅ", "ㅗ", "ㅇ"), HangulEngine.decomposeSyllable('송'))
        assertEquals(Triple("ㅇ", "ㅏ", ""), HangulEngine.decomposeSyllable('아'))
    }

    @Test
    fun romanize_handlesSilentIeungAndBatchim() {
        assertEquals("hok", HangulEngine.romanize("ㅎ", "ㅗ", "ㄱ"))
        assertEquals("aek", HangulEngine.romanize("ㅇ", "ㅐ", "ㄱ"))
        assertEquals("song", HangulEngine.romanize("ㅅ", "ㅗ", "ㅇ"))
        assertEquals("ga", HangulEngine.romanize("ㄱ", "ㅏ", ""))
        assertEquals("kkwaek", HangulEngine.romanize("ㄲ", "ㅙ", "ㄳ"))
    }

    @Test
    fun curriculumTables_cover100PercentOfModernHangul() {
        assertEquals(HangulEngine.CHO.toSet(), HangulEngine.initialConsonants.map { it.glyph }.toSet())
        assertEquals(HangulEngine.JUNG.toSet(), HangulEngine.vowels.map { it.glyph }.toSet())
        assertEquals(HangulEngine.JONG.toSet(), HangulEngine.batchims.map { it.glyph }.toSet())
        assertEquals(19, HangulEngine.initialConsonants.size)
        assertEquals(21, HangulEngine.vowels.size)
        assertEquals(28, HangulEngine.batchims.size)
    }
}
