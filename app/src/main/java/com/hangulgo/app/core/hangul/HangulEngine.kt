package com.hangulgo.app.core.hangul

enum class VowelLayoutType {
    RIGHT,
    BOTTOM,
    COMPOUND
}

enum class ConsonantGroup {
    BASIC,
    DOUBLE
}

enum class VowelGroup {
    BASIC,
    COMPOUND
}

enum class BatchimGroup {
    COMMON,
    OTHER_SINGLE,
    DOUBLE
}

data class InitialConsonantOption(
    val glyph: String,
    val rom: String,
    val hint: String,
    val group: ConsonantGroup = ConsonantGroup.BASIC
)

data class VowelOption(
    val glyph: String,
    val rom: String,
    val orient: String,
    val layoutType: VowelLayoutType,
    val group: VowelGroup = VowelGroup.BASIC
)

data class BatchimOption(
    val glyph: String,
    val label: String,
    val rom: String,
    val sound: String,
    val group: BatchimGroup = BatchimGroup.COMMON
)

/**
 * Pure Unicode Hangul syllable composition, decomposition, and complete modern Hangul tables
 * (19 initial consonants, 21 vowels, 27 batchims = 11,172 modern Hangul syllables).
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

    // Complete 19 initial consonants (14 basic + 5 tense/double)
    val initialConsonants: List<InitialConsonantOption> = listOf(
        InitialConsonantOption("ㄱ", "g/k", "g/k", ConsonantGroup.BASIC),
        InitialConsonantOption("ㄴ", "n", "n", ConsonantGroup.BASIC),
        InitialConsonantOption("ㄷ", "d/t", "d/t", ConsonantGroup.BASIC),
        InitialConsonantOption("ㄹ", "r/l", "r/l", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅁ", "m", "m", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅂ", "b/p", "b/p", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅅ", "s", "s", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅇ", "(bisu)", "bisu", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅈ", "j", "j", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅊ", "ch", "ch", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅋ", "k", "k'", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅌ", "t", "t'", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅍ", "p", "p'", ConsonantGroup.BASIC),
        InitialConsonantOption("ㅎ", "h", "h", ConsonantGroup.BASIC),
        InitialConsonantOption("ㄲ", "kk", "kk", ConsonantGroup.DOUBLE),
        InitialConsonantOption("ㄸ", "tt", "tt", ConsonantGroup.DOUBLE),
        InitialConsonantOption("ㅃ", "pp", "pp", ConsonantGroup.DOUBLE),
        InitialConsonantOption("ㅆ", "ss", "ss", ConsonantGroup.DOUBLE),
        InitialConsonantOption("ㅉ", "jj", "jj", ConsonantGroup.DOUBLE)
    )

    // Complete 21 vowels (10 basic + 11 compound/diphthongs)
    val vowels: List<VowelOption> = listOf(
        VowelOption("ㅏ", "a", "Kanan (Vertikal)", VowelLayoutType.RIGHT, VowelGroup.BASIC),
        VowelOption("ㅑ", "ya", "Kanan (Vertikal)", VowelLayoutType.RIGHT, VowelGroup.BASIC),
        VowelOption("ㅓ", "eo", "Kanan (Vertikal)", VowelLayoutType.RIGHT, VowelGroup.BASIC),
        VowelOption("ㅕ", "yeo", "Kanan (Vertikal)", VowelLayoutType.RIGHT, VowelGroup.BASIC),
        VowelOption("ㅗ", "o", "Bawah (Horizontal)", VowelLayoutType.BOTTOM, VowelGroup.BASIC),
        VowelOption("ㅛ", "yo", "Bawah (Horizontal)", VowelLayoutType.BOTTOM, VowelGroup.BASIC),
        VowelOption("ㅜ", "u", "Bawah (Horizontal)", VowelLayoutType.BOTTOM, VowelGroup.BASIC),
        VowelOption("ㅠ", "yu", "Bawah (Horizontal)", VowelLayoutType.BOTTOM, VowelGroup.BASIC),
        VowelOption("ㅡ", "eu", "Bawah (Horizontal)", VowelLayoutType.BOTTOM, VowelGroup.BASIC),
        VowelOption("ㅣ", "i", "Kanan (Vertikal)", VowelLayoutType.RIGHT, VowelGroup.BASIC),
        VowelOption("ㅐ", "ae", "Kanan (Gabungan)", VowelLayoutType.RIGHT, VowelGroup.COMPOUND),
        VowelOption("ㅒ", "yae", "Kanan (Gabungan)", VowelLayoutType.RIGHT, VowelGroup.COMPOUND),
        VowelOption("ㅔ", "e", "Kanan (Gabungan)", VowelLayoutType.RIGHT, VowelGroup.COMPOUND),
        VowelOption("ㅖ", "ye", "Kanan (Gabungan)", VowelLayoutType.RIGHT, VowelGroup.COMPOUND),
        VowelOption("ㅘ", "wa", "Bawah + Kanan", VowelLayoutType.COMPOUND, VowelGroup.COMPOUND),
        VowelOption("ㅙ", "wae", "Bawah + Kanan", VowelLayoutType.COMPOUND, VowelGroup.COMPOUND),
        VowelOption("ㅚ", "oe", "Bawah + Kanan", VowelLayoutType.COMPOUND, VowelGroup.COMPOUND),
        VowelOption("ㅝ", "wo", "Bawah + Kanan", VowelLayoutType.COMPOUND, VowelGroup.COMPOUND),
        VowelOption("ㅞ", "we", "Bawah + Kanan", VowelLayoutType.COMPOUND, VowelGroup.COMPOUND),
        VowelOption("ㅟ", "wi", "Bawah + Kanan", VowelLayoutType.COMPOUND, VowelGroup.COMPOUND),
        VowelOption("ㅢ", "ui", "Bawah + Kanan", VowelLayoutType.COMPOUND, VowelGroup.COMPOUND)
    )

    // Complete 28 batchim slots (Empty + 27 modern final consonants)
    val batchims: List<BatchimOption> = listOf(
        // Common (Empty + 7 core closing sounds)
        BatchimOption("", "Kosong", "", "Suku terbuka (C+V)", BatchimGroup.COMMON),
        BatchimOption("ㄱ", "ㄱ", "k", "Bunyi penutup -k tertahan", BatchimGroup.COMMON),
        BatchimOption("ㄴ", "ㄴ", "n", "Bunyi penutup -n", BatchimGroup.COMMON),
        BatchimOption("ㄷ", "ㄷ", "t", "Bunyi penutup -t tertahan", BatchimGroup.COMMON),
        BatchimOption("ㄹ", "ㄹ", "l", "Bunyi penutup -l (lidah naik)", BatchimGroup.COMMON),
        BatchimOption("ㅁ", "ㅁ", "m", "Bunyi penutup -m", BatchimGroup.COMMON),
        BatchimOption("ㅂ", "ㅂ", "p", "Bunyi penutup -p tertahan", BatchimGroup.COMMON),
        BatchimOption("ㅇ", "ㅇ", "ng", "Bunyi penutup -ng sengau", BatchimGroup.COMMON),
        // Other single & double-same batchims (9)
        BatchimOption("ㅅ", "ㅅ", "t", "Penutup -t tertahan (seperti ㄷ)", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㅈ", "ㅈ", "t", "Penutup -t tertahan (seperti ㄷ)", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㅊ", "ㅊ", "t", "Penutup -t tertahan (seperti ㄷ)", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㅋ", "ㅋ", "k", "Penutup -k tertahan (seperti ㄱ)", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㅌ", "ㅌ", "t", "Penutup -t tertahan (seperti ㄷ)", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㅍ", "ㅍ", "p", "Penutup -p tertahan (seperti ㅂ)", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㅎ", "ㅎ", "t", "Penutup -t / aspirasi konsonan berikut", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㄲ", "ㄲ", "k", "Penutup -k tertahan (seperti ㄱ)", BatchimGroup.OTHER_SINGLE),
        BatchimOption("ㅆ", "ㅆ", "t", "Penutup -t tertahan (seperti ㄷ)", BatchimGroup.OTHER_SINGLE),
        // 11 compound batchims / 겹받침
        BatchimOption("ㄳ", "ㄳ", "k", "Rangkap: diucapkan -k (ㄱ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄵ", "ㄵ", "n", "Rangkap: diucapkan -n (ㄴ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄶ", "ㄶ", "n", "Rangkap: diucapkan -n (ㄴ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄺ", "ㄺ", "k", "Rangkap: umumnya diucapkan -k (ㄱ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄻ", "ㄻ", "m", "Rangkap: diucapkan -m (ㅁ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄼ", "ㄼ", "l", "Rangkap: umumnya diucapkan -l (ㄹ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄽ", "ㄽ", "l", "Rangkap: diucapkan -l (ㄹ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄾ", "ㄾ", "l", "Rangkap: diucapkan -l (ㄹ)", BatchimGroup.DOUBLE),
        BatchimOption("ㄿ", "ㄿ", "p", "Rangkap: diucapkan -p (ㅂ)", BatchimGroup.DOUBLE),
        BatchimOption("ㅀ", "ㅀ", "l", "Rangkap: diucapkan -l (ㄹ)", BatchimGroup.DOUBLE),
        BatchimOption("ㅄ", "ㅄ", "p", "Rangkap: diucapkan -p (ㅂ)", BatchimGroup.DOUBLE)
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
