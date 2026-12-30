package com.hangulgo.app.core.hangul

import kotlin.math.roundToInt

data class SpecCoverageReport(
    val totalTokens: Int,
    val knownTokens: List<String>,
    val unknownTokens: List<String>,
    val coveragePct: Int
)

/**
 * Offline helper for analyzing Korean technical spec text against known Glossary terms
 * and auto-generating Hangul batchim breakdowns for custom entries.
 */
object HangulSpecAnalyzer {
    private val trailingParticles: Set<Char> = setOf(
        '은', '는', '이', '가', '을', '를', '에', '의', '로', '시', '함', '됨', '후'
    )

    fun extractHangulTokens(text: String): List<String> {
        val result = mutableListOf<String>()
        val seen = HashSet<String>()
        val buffer = StringBuilder()

        fun flush() {
            if (buffer.isEmpty()) return
            val token = buffer.toString()
            if (seen.add(token)) {
                result.add(token)
            }
            buffer.clear()
        }

        for (char in text) {
            if (isHangulSyllable(char)) {
                buffer.append(char)
            } else {
                flush()
            }
        }
        flush()
        return result
    }

    fun normalizeToken(token: String): String {
        var current = token
        while (current.length >= 2 && current.last() in trailingParticles) {
            current = current.dropLast(1)
        }
        return current
    }

    fun analyzeCoverage(text: String, knownHangulWords: Set<String>): SpecCoverageReport {
        val tokens = extractHangulTokens(text)
        if (tokens.isEmpty()) {
            return SpecCoverageReport(
                totalTokens = 0,
                knownTokens = emptyList(),
                unknownTokens = emptyList(),
                coveragePct = 0
            )
        }

        val known = mutableListOf<String>()
        val unknown = mutableListOf<String>()

        for (token in tokens) {
            val normalized = normalizeToken(token)
            val isExact = token in knownHangulWords || normalized in knownHangulWords
            val hasKnownPrefix = knownHangulWords.any { word ->
                word.length >= 2 && (token.startsWith(word) || normalized.startsWith(word))
            }

            if (isExact || hasKnownPrefix) {
                known.add(token)
            } else {
                unknown.add(token)
            }
        }

        val pct = ((known.size.toDouble() / tokens.size.toDouble()) * 100.0).roundToInt()
        return SpecCoverageReport(
            totalTokens = tokens.size,
            knownTokens = known,
            unknownTokens = unknown,
            coveragePct = pct.coerceIn(0, 100)
        )
    }

    fun autoBatchimBreakdown(hangul: String): String {
        val parts = hangul.mapNotNull { char ->
            val decomposed = HangulEngine.decomposeSyllable(char) ?: return@mapNotNull null
            val batchim = decomposed.third
            if (batchim.isEmpty()) {
                "$char (tanpa batchim)"
            } else {
                "$char (batchim $batchim)"
            }
        }
        return if (parts.isEmpty()) {
            "Masukkan suku kata Hangul untuk analisis batchim"
        } else {
            parts.joinToString(separator = " + ")
        }
    }

    private fun isHangulSyllable(char: Char): Boolean {
        val code = char.code
        return code in 0xAC00..0xD7A3
    }
}
