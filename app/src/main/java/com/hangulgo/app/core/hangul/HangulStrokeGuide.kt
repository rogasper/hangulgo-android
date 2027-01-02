package com.hangulgo.app.core.hangul

import kotlin.math.roundToInt

data class StrokePoint(val x: Float, val y: Float)

/**
 * Normalized (0f..1f) guided stroke path for standard Korean stroke order (left->right, top->bottom).
 */
data class GuidedStroke(
    val points: List<StrokePoint>,
    val isCircle: Boolean = false
)

data class StrokeEvalResult(
    val scorePct: Int,
    val recallPct: Int,
    val precisionPct: Int,
    val passed: Boolean
)

object HangulStrokeGuide {

    private fun pt(x: Float, y: Float) = StrokePoint(x, y)

    /**
     * Standard Korean stroke order guides for all 14 basic consonants and 10 basic vowels.
     */
    private val guides: Map<String, List<GuidedStroke>> = mapOf(
        // 14 Basic Consonants (초성)
        "ㄱ" to listOf(
            GuidedStroke(listOf(pt(0.28f, 0.30f), pt(0.72f, 0.30f), pt(0.72f, 0.74f)))
        ),
        "ㄴ" to listOf(
            GuidedStroke(listOf(pt(0.30f, 0.28f), pt(0.30f, 0.72f), pt(0.74f, 0.72f)))
        ),
        "ㄷ" to listOf(
            GuidedStroke(listOf(pt(0.28f, 0.28f), pt(0.72f, 0.28f))),
            GuidedStroke(listOf(pt(0.30f, 0.28f), pt(0.30f, 0.72f), pt(0.74f, 0.72f)))
        ),
        "ㄹ" to listOf(
            GuidedStroke(listOf(pt(0.28f, 0.26f), pt(0.72f, 0.26f), pt(0.72f, 0.49f))),
            GuidedStroke(listOf(pt(0.28f, 0.50f), pt(0.72f, 0.50f))),
            GuidedStroke(listOf(pt(0.30f, 0.50f), pt(0.30f, 0.74f), pt(0.74f, 0.74f)))
        ),
        "ㅁ" to listOf(
            GuidedStroke(listOf(pt(0.30f, 0.28f), pt(0.30f, 0.72f))),
            GuidedStroke(listOf(pt(0.30f, 0.28f), pt(0.72f, 0.28f), pt(0.72f, 0.72f))),
            GuidedStroke(listOf(pt(0.30f, 0.72f), pt(0.72f, 0.72f)))
        ),
        "ㅂ" to listOf(
            GuidedStroke(listOf(pt(0.30f, 0.24f), pt(0.30f, 0.76f))),
            GuidedStroke(listOf(pt(0.70f, 0.24f), pt(0.70f, 0.76f))),
            GuidedStroke(listOf(pt(0.30f, 0.50f), pt(0.70f, 0.50f))),
            GuidedStroke(listOf(pt(0.30f, 0.74f), pt(0.70f, 0.74f)))
        ),
        "ㅅ" to listOf(
            GuidedStroke(listOf(pt(0.50f, 0.24f), pt(0.45f, 0.52f), pt(0.26f, 0.76f))),
            GuidedStroke(listOf(pt(0.50f, 0.46f), pt(0.74f, 0.76f)))
        ),
        "ㅇ" to listOf(
            GuidedStroke(
                points = listOf(pt(0.50f, 0.26f), pt(0.28f, 0.50f), pt(0.50f, 0.74f), pt(0.72f, 0.50f)),
                isCircle = true
            )
        ),
        "ㅈ" to listOf(
            GuidedStroke(listOf(pt(0.26f, 0.30f), pt(0.74f, 0.30f))),
            GuidedStroke(listOf(pt(0.50f, 0.30f), pt(0.45f, 0.54f), pt(0.26f, 0.76f))),
            GuidedStroke(listOf(pt(0.50f, 0.48f), pt(0.74f, 0.76f)))
        ),
        "ㅊ" to listOf(
            GuidedStroke(listOf(pt(0.42f, 0.22f), pt(0.58f, 0.22f))),
            GuidedStroke(listOf(pt(0.26f, 0.34f), pt(0.74f, 0.34f))),
            GuidedStroke(listOf(pt(0.50f, 0.34f), pt(0.45f, 0.56f), pt(0.26f, 0.78f))),
            GuidedStroke(listOf(pt(0.50f, 0.52f), pt(0.74f, 0.78f)))
        ),
        "ㅋ" to listOf(
            GuidedStroke(listOf(pt(0.28f, 0.28f), pt(0.72f, 0.28f), pt(0.72f, 0.74f))),
            GuidedStroke(listOf(pt(0.30f, 0.50f), pt(0.70f, 0.50f)))
        ),
        "ㅌ" to listOf(
            GuidedStroke(listOf(pt(0.28f, 0.26f), pt(0.72f, 0.26f))),
            GuidedStroke(listOf(pt(0.30f, 0.50f), pt(0.68f, 0.50f))),
            GuidedStroke(listOf(pt(0.30f, 0.26f), pt(0.30f, 0.74f), pt(0.74f, 0.74f)))
        ),
        "ㅍ" to listOf(
            GuidedStroke(listOf(pt(0.26f, 0.28f), pt(0.74f, 0.28f))),
            GuidedStroke(listOf(pt(0.38f, 0.28f), pt(0.38f, 0.72f))),
            GuidedStroke(listOf(pt(0.62f, 0.28f), pt(0.62f, 0.72f))),
            GuidedStroke(listOf(pt(0.26f, 0.72f), pt(0.74f, 0.72f)))
        ),
        "ㅎ" to listOf(
            GuidedStroke(listOf(pt(0.42f, 0.20f), pt(0.58f, 0.20f))),
            GuidedStroke(listOf(pt(0.24f, 0.34f), pt(0.76f, 0.34f))),
            GuidedStroke(
                points = listOf(pt(0.50f, 0.44f), pt(0.32f, 0.61f), pt(0.50f, 0.78f), pt(0.68f, 0.61f)),
                isCircle = true
            )
        ),

        // 10 Basic Vowels (중성)
        "ㅏ" to listOf(
            GuidedStroke(listOf(pt(0.44f, 0.22f), pt(0.44f, 0.78f))),
            GuidedStroke(listOf(pt(0.44f, 0.50f), pt(0.70f, 0.50f)))
        ),
        "ㅑ" to listOf(
            GuidedStroke(listOf(pt(0.44f, 0.22f), pt(0.44f, 0.78f))),
            GuidedStroke(listOf(pt(0.44f, 0.40f), pt(0.70f, 0.40f))),
            GuidedStroke(listOf(pt(0.44f, 0.60f), pt(0.70f, 0.60f)))
        ),
        "ㅓ" to listOf(
            GuidedStroke(listOf(pt(0.30f, 0.50f), pt(0.56f, 0.50f))),
            GuidedStroke(listOf(pt(0.56f, 0.22f), pt(0.56f, 0.78f)))
        ),
        "ㅕ" to listOf(
            GuidedStroke(listOf(pt(0.30f, 0.40f), pt(0.56f, 0.40f))),
            GuidedStroke(listOf(pt(0.30f, 0.60f), pt(0.56f, 0.60f))),
            GuidedStroke(listOf(pt(0.56f, 0.22f), pt(0.56f, 0.78f)))
        ),
        "ㅗ" to listOf(
            GuidedStroke(listOf(pt(0.50f, 0.30f), pt(0.50f, 0.58f))),
            GuidedStroke(listOf(pt(0.22f, 0.58f), pt(0.78f, 0.58f)))
        ),
        "ㅛ" to listOf(
            GuidedStroke(listOf(pt(0.40f, 0.30f), pt(0.40f, 0.58f))),
            GuidedStroke(listOf(pt(0.60f, 0.30f), pt(0.60f, 0.58f))),
            GuidedStroke(listOf(pt(0.22f, 0.58f), pt(0.78f, 0.58f)))
        ),
        "ㅜ" to listOf(
            GuidedStroke(listOf(pt(0.22f, 0.42f), pt(0.78f, 0.42f))),
            GuidedStroke(listOf(pt(0.50f, 0.42f), pt(0.50f, 0.72f)))
        ),
        "ㅠ" to listOf(
            GuidedStroke(listOf(pt(0.22f, 0.42f), pt(0.78f, 0.42f))),
            GuidedStroke(listOf(pt(0.40f, 0.42f), pt(0.40f, 0.72f))),
            GuidedStroke(listOf(pt(0.60f, 0.42f), pt(0.60f, 0.72f)))
        ),
        "ㅡ" to listOf(
            GuidedStroke(listOf(pt(0.22f, 0.50f), pt(0.78f, 0.50f)))
        ),
        "ㅣ" to listOf(
            GuidedStroke(listOf(pt(0.50f, 0.22f), pt(0.50f, 0.78f)))
        )
    )

    fun strokesFor(glyph: String): List<GuidedStroke> = guides[glyph].orEmpty()

    fun supportedGlyphs(): Set<String> = guides.keys

    /**
     * Pure offline stroke evaluation comparing a dilated template mask against a user ink mask.
     * Balances recall (covering the glyph) and precision (staying near the glyph, preventing scribble cheating).
     */
    fun evaluateStrokeCoverage(
        templateCore: BooleanArray,
        templateTolerance: BooleanArray,
        userInk: BooleanArray
    ): StrokeEvalResult {
        if (templateCore.size != userInk.size || templateTolerance.size != userInk.size) {
            return StrokeEvalResult(0, 0, 0, false)
        }
        var templatePixels = 0
        var coveredTemplatePixels = 0
        var userPixels = 0
        var onTargetUserPixels = 0

        for (i in templateCore.indices) {
            val isCore = templateCore[i]
            val isUser = userInk[i]
            if (isCore) {
                templatePixels++
                if (isUser) coveredTemplatePixels++
            }
            if (isUser) {
                userPixels++
                if (templateTolerance[i]) onTargetUserPixels++
            }
        }

        if (templatePixels == 0 || userPixels == 0) {
            return StrokeEvalResult(0, 0, 0, false)
        }

        val recall = coveredTemplatePixels.toDouble() / templatePixels.toDouble()
        val precision = onTargetUserPixels.toDouble() / userPixels.toDouble()
        val combined = (0.65 * recall + 0.35 * precision).coerceIn(0.0, 1.0)

        val scorePct = (combined * 100.0).roundToInt()
        val recallPct = (recall * 100.0).roundToInt()
        val precisionPct = (precision * 100.0).roundToInt()
        val passed = scorePct >= 60 && recall >= 0.45 && precision >= 0.35

        return StrokeEvalResult(
            scorePct = scorePct,
            recallPct = recallPct,
            precisionPct = precisionPct,
            passed = passed
        )
    }
}
