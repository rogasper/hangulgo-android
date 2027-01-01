package com.hangulgo.app.core.hangul

enum class VowelLayoutType {
    RIGHT,
    BOTTOM
}

data class InitialConsonantOption(
    val glyph: String,
    val rom: String,
    val hint: String
)

data class VowelOption(
    val glyph: String,
    val rom: String,
    val orient: String,
    val layoutType: VowelLayoutType
)

data class BatchimOption(
    val glyph: String,
    val label: String,
    val rom: String,
    val sound: String
)

/**
 * Pure Unicode Hangul syllable composition, decomposition, and curriculum tables.
 * Formula: 0xAC00 + (ci * 21 + vi) * 28 + bi
 */
object HangulEngine {
    val CHO: List<String> = listOf(
        "ㄱ", "ㄲ", "ㄴ", "ㄷ", "ㄸ", "ㄹ", "ㅁ", "ㅂ", "ㅃ", "ㅅ",
        "ㅆ", "ㅇ", "ㅈ", "ㅉ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
    )

    val JUNG: List<String> = listOf(
        "ㅏ", "ㅐ", "ㅑ", "ㅒ", "ㅓ", "ㅔ", "ㅕ", "ㅖ", "ㅗ", "ㅘ",
        "ㅙ", "ㅚ", "ㅛ", "ㅜ", "ㅝ", "ㅞ", "ㅟ", "ㅠ", "ㅡ", "ㅢ", "ㅣ"
    )

    val JONG: List<String> = listOf(
        "", "ㄱ", "ㄲ", "ㄳ", "ㄴ", "ㄵ", "ㄶ", "ㄷ", "ㄹ", "ㄺ",
        "ㄻ", "ㄼ", "ㄽ", "ㄾ", "ㄿ", "ㅀ", "ㅁ", "ㅂ", "ㅄ", "ㅅ",
        "ㅆ", "ㅇ", "ㅈ", "ㅊ", "ㅋ", "ㅌ", "ㅍ", "ㅎ"
    )

    val initialConsonants: List<InitialConsonantOption> = listOf(
        InitialConsonantOption("ㄱ", "g/k", "g/k"),
        InitialConsonantOption("ㄴ", "n", "n"),
        InitialConsonantOption("ㄷ", "d/t", "d/t"),
        InitialConsonantOption("ㄹ", "r/l", "r/l"),
        InitialConsonantOption("ㅁ", "m", "m"),
        InitialConsonantOption("ㅂ", "b/p", "b/p"),
        InitialConsonantOption("ㅅ", "s", "s"),
        InitialConsonantOption("ㅇ", "(bisu)", "bisu"),
        InitialConsonantOption("ㅈ", "j", "j"),
        InitialConsonantOption("ㅎ", "h", "h")
    )

    val vowels: List<VowelOption> = listOf(
        VowelOption("ㅏ", "a", "Kanan (Vertikal)", VowelLayoutType.RIGHT),
        VowelOption("ㅓ", "eo", "Kanan (Vertikal)", VowelLayoutType.RIGHT),
        VowelOption("ㅗ", "o", "Bawah (Horizontal)", VowelLayoutType.BOTTOM),
        VowelOption("ㅜ", "u", "Bawah (Horizontal)", VowelLayoutType.BOTTOM),
        VowelOption("ㅡ", "eu", "Bawah (Horizontal)", VowelLayoutType.BOTTOM),
        VowelOption("ㅣ", "i", "Kanan (Vertikal)", VowelLayoutType.RIGHT),
        VowelOption("ㅐ", "ae", "Kanan (Vertikal)", VowelLayoutType.RIGHT)
    )

    val batchims: List<BatchimOption> = listOf(
        BatchimOption("", "Kosong", "", "Suku terbuka (C+V)"),
        BatchimOption("ㄱ", "ㄱ", "k", "Bunyi -k tertahan"),
        BatchimOption("ㄴ", "ㄴ", "n", "Bunyi -n"),
        BatchimOption("ㄹ", "ㄹ", "l", "Bunyi -l (lidah naik)"),
        BatchimOption("ㅁ", "ㅁ", "m", "Bunyi -m"),
        BatchimOption("ㅂ", "ㅂ", "p", "Bunyi -p tertahan"),
        BatchimOption("ㅅ", "ㅅ", "t", "Bunyi -t tertahan"),
        BatchimOption("ㅇ", "ㅇ", "ng", "Bunyi -ng sengau")
    )

    private const val HANGUL_BASE = 0xAC00
    private const val HANGUL_END = 0xD7A3

    fun assembleSyllable(initial: String, vowel: String, batchim: String = ""): String {
        val ci = CHO.indexOf(initial)
        val vi = JUNG.indexOf(vowel)
        val bi = JONG.indexOf(batchim)
        if (ci < 0 || vi < 0 || bi < 0) return "$initial$vowel$batchim"
        val codePoint = HANGUL_BASE + (ci * 21 + vi) * 28 + bi
        return codePoint.toChar().toString()
    }

    fun composeJamoSequence(jamos: List<String>): List<String> {
        val blocks = mutableListOf<String>()
        var i = 0
        while (i < jamos.size) {
            val ch = jamos[i]
            val ci = CHO.indexOf(ch)
            val vi = if (i + 1 < jamos.size) JUNG.indexOf(jamos[i + 1]) else -1

            if (ci >= 0 && vi >= 0) {
                var bi = 0
                var step = 2
                if (i + 2 < jamos.size) {
                    val candB = jamos[i + 2]
                    val candBi = JONG.indexOf(candB)
                    val nextIsVowel = i + 3 < jamos.size && JUNG.indexOf(jamos[i + 3]) >= 0
                    if (candBi > 0 && !nextIsVowel) {
                        bi = candBi
                        step = 3
                    }
                }
                val codePoint = HANGUL_BASE + (ci * 21 + vi) * 28 + bi
                blocks.add(codePoint.toChar().toString())
                i += step
            } else {
                blocks.add(ch)
                i += 1
            }
        }
        return blocks
    }

    fun decomposeSyllable(syllable: Char): Triple<String, String, String>? {
        val code = syllable.code
        if (code !in HANGUL_BASE..HANGUL_END) return null
        val offset = code - HANGUL_BASE
        val ci = offset / (21 * 28)
        val vi = (offset % (21 * 28)) / 28
        val bi = offset % 28
        return Triple(CHO[ci], JUNG[vi], JONG[bi])
    }

    fun romanize(initial: String, vowel: String, batchim: String = ""): String {
        val lead = if (initial == "ㅇ") {
            ""
        } else {
            initialConsonants.firstOrNull { it.glyph == initial }
                ?.rom
                ?.substringBefore("/")
                .orEmpty()
        }
        val mid = vowels.firstOrNull { it.glyph == vowel }?.rom.orEmpty()
        val tail = batchims.firstOrNull { it.glyph == batchim }?.rom.orEmpty()
        return "$lead$mid$tail"
    }
}
