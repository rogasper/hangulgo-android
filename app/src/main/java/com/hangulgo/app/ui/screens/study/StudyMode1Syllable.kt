package com.hangulgo.app.ui.screens.study

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.hangul.BatchimGroup
import com.hangulgo.app.core.hangul.ConsonantGroup
import com.hangulgo.app.core.hangul.HangulEngine
import com.hangulgo.app.core.hangul.HangulStrokeGuide
import com.hangulgo.app.core.hangul.StrokeEvalResult
import com.hangulgo.app.core.hangul.VowelGroup
import com.hangulgo.app.core.hangul.VowelLayoutType
import com.hangulgo.app.data.seed.SoundShiftCardSeed
import com.hangulgo.app.ui.components.HangulDrawingCanvas
import com.hangulgo.app.ui.components.HangulStrokeEvaluator
import com.hangulgo.app.ui.icons.AnimatedWaveformIcon
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Onyx900
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PeekableRomanizationText
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard

private enum class Mode1SubTab(val label: String) {
    WRITE("Huruf & Tulis"),
    BUILD("Rakit Blok"),
    SHIFT("Geser Bunyi")
}

private enum class PracticeGroup(val label: String) {
    CONSONANT_BASIC("Konsonan 14"),
    CONSONANT_DOUBLE("Ganda 5"),
    VOWEL_BASIC("Vokal 10"),
    VOWEL_COMPOUND("Gabungan 11"),
    ASSEMBLED("Blok Rakitan")
}

private data class PracticeGlyphItem(
    val glyph: String,
    val speakText: String,
    val rom: String,
    val subtitle: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyMode1Syllable(
    isSpeaking: Boolean,
    soundShiftCards: List<SoundShiftCardSeed>,
    noRomanizationActive: Boolean,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onEarnXp: (Int) -> Unit,
    onRecordMastery: (glyph: String, isCorrect: Boolean) -> Unit
) {
    var activeSubTab by remember { mutableStateOf(Mode1SubTab.WRITE) }

    // Block Builder state
    var selInitial by remember { mutableStateOf("ㅎ") }
    var selVowel by remember { mutableStateOf("ㅗ") }
    var selBatchim by remember { mutableStateOf("ㄱ") }
    var consonantTab by remember { mutableStateOf(ConsonantGroup.BASIC) }
    var vowelTab by remember { mutableStateOf(VowelGroup.BASIC) }
    var batchimTab by remember { mutableStateOf(BatchimGroup.COMMON) }

    // Memorize & Write state (with 3x Progressive Fading target per glyph)
    var practiceGroup by remember { mutableStateOf(PracticeGroup.CONSONANT_BASIC) }
    var practiceIdx by remember { mutableIntStateOf(0) }
    var drawnStrokes by remember { mutableStateOf<List<List<Offset>>>(emptyList()) }
    var canvasSizePx by remember { mutableFloatStateOf(0f) }
    var showGuide by remember { mutableStateOf(true) }
    var showStrokeOrder by remember { mutableStateOf(true) }
    var evalResult by remember { mutableStateOf<StrokeEvalResult?>(null) }
    var repProgressMap by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var rewardedGlyphs by remember { mutableStateOf<Set<String>>(emptySet()) }

    // Sound shift state
    var selectedShiftId by remember { mutableStateOf("hwagin") }
    var pickedShiftChoice by remember { mutableStateOf<String?>(null) }
    var rewardedShiftIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val assembled = HangulEngine.assembleSyllable(selInitial, selVowel, selBatchim)
    val assembledRom = HangulEngine.romanize(selInitial, selVowel, selBatchim)
    val activeVowel = HangulEngine.vowels.firstOrNull { it.glyph == selVowel } ?: HangulEngine.vowels.first()
    val activeBatchim = HangulEngine.batchims.firstOrNull { it.glyph == selBatchim } ?: HangulEngine.batchims.first()
    val activeShift = soundShiftCards.firstOrNull { it.id == selectedShiftId } ?: soundShiftCards.firstOrNull()

    val practiceItems = remember(practiceGroup, assembled, assembledRom, selInitial, selVowel, selBatchim) {
        when (practiceGroup) {
            PracticeGroup.CONSONANT_BASIC -> HangulEngine.initialConsonants
                .filter { it.group == ConsonantGroup.BASIC }
                .map {
                    PracticeGlyphItem(
                        glyph = it.glyph,
                        speakText = HangulEngine.assembleSyllable(it.glyph, "ㅏ"),
                        rom = it.rom,
                        subtitle = "Konsonan dasar · bunyi awal ${it.hint}"
                    )
                }

            PracticeGroup.CONSONANT_DOUBLE -> HangulEngine.initialConsonants
                .filter { it.group == ConsonantGroup.DOUBLE }
                .map {
                    PracticeGlyphItem(
                        glyph = it.glyph,
                        speakText = HangulEngine.assembleSyllable(it.glyph, "ㅏ"),
                        rom = it.rom,
                        subtitle = "Konsonan ganda (tense) · tekanan tegas"
                    )
                }

            PracticeGroup.VOWEL_BASIC -> HangulEngine.vowels
                .filter { it.group == VowelGroup.BASIC }
                .map {
                    PracticeGlyphItem(
                        glyph = it.glyph,
                        speakText = HangulEngine.assembleSyllable("ㅇ", it.glyph),
                        rom = it.rom,
                        subtitle = "Vokal dasar · posisi ${it.orient}"
                    )
                }

            PracticeGroup.VOWEL_COMPOUND -> HangulEngine.vowels
                .filter { it.group == VowelGroup.COMPOUND }
                .map {
                    PracticeGlyphItem(
                        glyph = it.glyph,
                        speakText = HangulEngine.assembleSyllable("ㅇ", it.glyph),
                        rom = it.rom,
                        subtitle = "Vokal gabungan · posisi ${it.orient}"
                    )
                }

            PracticeGroup.ASSEMBLED -> listOf(
                PracticeGlyphItem(
                    glyph = assembled,
                    speakText = assembled,
                    rom = assembledRom,
                    subtitle = "Blok rakitan: $selInitial + $selVowel${if (selBatchim.isEmpty()) "" else " + $selBatchim"}"
                )
            )
        }
    }

    val safePracticeIdx = practiceIdx.coerceIn(0, (practiceItems.size - 1).coerceAtLeast(0))
    val currentPractice = practiceItems[safePracticeIdx]
    val guidedStrokes = remember(currentPractice.glyph) {
        HangulStrokeGuide.strokesFor(currentPractice.glyph)
    }
    val currentReps = (repProgressMap[currentPractice.glyph] ?: 0).coerceIn(0, 3)
    val isCurrentMastered = currentReps >= 3

    fun applyStageGuides(reps: Int, hasGuidedStrokes: Boolean) {
        when (reps) {
            0 -> {
                showGuide = true
                showStrokeOrder = hasGuidedStrokes
            }
            1 -> {
                showGuide = !hasGuidedStrokes
                showStrokeOrder = hasGuidedStrokes
            }
            else -> {
                showGuide = false
                showStrokeOrder = false
            }
        }
    }

    fun selectPracticeItem(nextIdx: Int, nextGroup: PracticeGroup = practiceGroup) {
        practiceGroup = nextGroup
        practiceIdx = nextIdx
        drawnStrokes = emptyList()
        evalResult = null
    }

    fun resetCanvas() {
        drawnStrokes = emptyList()
        evalResult = null
    }

    // Sync progressive fading guides whenever glyph or repetition step changes
    androidx.compose.runtime.LaunchedEffect(currentPractice.glyph, currentReps) {
        applyStageGuides(currentReps, guidedStrokes.isNotEmpty())
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Calm Minimal 3-way Sub-Tab Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper200, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Mode1SubTab.entries.forEach { tab ->
                val active = activeSubTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) Paper50 else Color.Transparent, CircleShape)
                        .clickable { activeSubTab = tab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Onyx800 else Slate500
                    )
                }
            }
        }

        when (activeSubTab) {
            Mode1SubTab.WRITE -> {
                // Group selector
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PracticeGroup.entries.forEach { group ->
                        val active = practiceGroup == group
                        Box(
                            modifier = Modifier
                                .background(if (active) Onyx800 else Paper50, CircleShape)
                                .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
                                .clickable {
                                    practiceGroup = group
                                    practiceIdx = 0
                                    resetCanvas()
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = group.label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) Paper50 else Slate500
                            )
                        }
                    }
                }

                // Quick character strip for 1-by-1 memorization
                if (practiceItems.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        practiceItems.forEachIndexed { idx, item ->
                            val active = idx == safePracticeIdx
                            val done = item.glyph in rewardedGlyphs
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(
                                        when {
                                            active -> Onyx800
                                            done -> Volt500.copy(alpha = 0.35f)
                                            else -> Paper50
                                        },
                                        RoundedCornerShape(12.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (active) Onyx800 else Slate200,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        practiceIdx = idx
                                        resetCanvas()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.glyph,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) Paper50 else Onyx800
                                )
                            }
                        }
                    }
                }

                // Memorize & Touchscreen Writing Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neoStickerCard(fill = Paper50, cornerRadius = 22.dp, shadow = NeoShadowSize.SMALL)
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header info + Speak button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Onyx800, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = currentPractice.glyph,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Volt400
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (practiceItems.size > 1) {
                                            "${safePracticeIdx + 1} / ${practiceItems.size}"
                                        } else {
                                            "Blok Rakitan"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Onyx800
                                    )
                                    PeekableRomanizationText(
                                        text = "[${currentPractice.rom}]",
                                        noRomanizationActive = noRomanizationActive,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = PopViolet
                                    )
                                }
                                Text(
                                    text = currentPractice.subtitle,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Slate500
                                )
                                if (guidedStrokes.isNotEmpty()) {
                                    Text(
                                        text = "${guidedStrokes.size} goresan standar (kiri→kanan, atas→bawah)",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Slate400
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Paper100, CircleShape)
                                .border(1.dp, Slate200, CircleShape)
                                .clickable { onSpeak(currentPractice.speakText, 0.9f, 1.0f, 0) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSpeaking) {
                                AnimatedWaveformIcon(isAnimating = true, size = 15.dp, color = Onyx800)
                            } else {
                                HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 15.dp, tint = Onyx800)
                            }
                        }
                    }

                    // 3x Progressive Fading Target Bar
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (currentReps) {
                                    0 -> "Target 1/3 · Ikuti panduan"
                                    1 -> "Target 2/3 · Ingat bentuk"
                                    2 -> "Target 3/3 · Tes ingatan polos"
                                    else -> "Selesai 3/3 · Huruf hafal!"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCurrentMastered) Onyx800 else Slate500
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (currentReps > 0) {
                                    Text(
                                        text = "Ulangi",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Slate500,
                                        modifier = Modifier
                                            .background(Paper100, CircleShape)
                                            .border(1.dp, Slate200, CircleShape)
                                            .clickable {
                                                repProgressMap = repProgressMap - currentPractice.glyph
                                                resetCanvas()
                                            }
                                            .padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                                Text(
                                    text = "$currentReps / 3",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Onyx800
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (step in 1..3) {
                                val filled = currentReps >= step
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .background(
                                            when {
                                                isCurrentMastered -> Volt500
                                                filled -> Onyx800
                                                else -> Paper200
                                            },
                                            CircleShape
                                        )
                                )
                            }
                        }
                    }

                    // Touchscreen Drawing Canvas (Level 1 + Level 2)
                    HangulDrawingCanvas(
                        glyph = currentPractice.glyph,
                        strokes = drawnStrokes,
                        guidedStrokes = guidedStrokes,
                        showGuide = showGuide,
                        showStrokeOrder = showStrokeOrder,
                        onAddStroke = { stroke ->
                            drawnStrokes = drawnStrokes + listOf(stroke)
                            evalResult = null
                        },
                        onCanvasSizeChanged = { px -> canvasSizePx = px }
                    )

                    // Quiet Canvas Controls (FlowRow prevents squeezing on narrow screens)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CanvasControlPill(
                            label = "Undo",
                            active = false,
                            enabled = drawnStrokes.isNotEmpty(),
                            onClick = {
                                if (drawnStrokes.isNotEmpty()) {
                                    drawnStrokes = drawnStrokes.dropLast(1)
                                    evalResult = null
                                }
                            }
                        )
                        CanvasControlPill(
                            label = "Hapus",
                            active = false,
                            enabled = drawnStrokes.isNotEmpty(),
                            onClick = { resetCanvas() }
                        )
                        CanvasControlPill(
                            label = if (showGuide) "Panduan ON" else "Panduan OFF",
                            active = showGuide,
                            enabled = true,
                            onClick = { showGuide = !showGuide }
                        )
                        if (guidedStrokes.isNotEmpty()) {
                            CanvasControlPill(
                                label = if (showStrokeOrder) "Urutan ON" else "Urutan OFF",
                                active = showStrokeOrder,
                                enabled = true,
                                onClick = { showStrokeOrder = !showStrokeOrder }
                            )
                        }
                    }

                    // Evaluation Feedback Banner
                    evalResult?.let { result ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (result.passed) Volt500.copy(alpha = 0.35f) else PopCoral.copy(alpha = 0.12f),
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        result.passed && isCurrentMastered -> "Hafal 3/3! (+15 XP)"
                                        result.passed -> "Bagus! ${result.scorePct}% — lanjut ${currentReps + 1}/3"
                                        else -> "Coba lagi (${result.scorePct}%)"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (result.passed) Onyx800 else PopCoral
                                )
                                Text(
                                    text = when {
                                        result.passed && isCurrentMastered -> "Kamu sudah bisa menulis ${currentPractice.glyph} tanpa panduan."
                                        result.passed && currentReps == 1 -> "Sekarang coba tulis lagi dengan panduan lebih tipis."
                                        result.passed && currentReps == 2 -> "Terakhir! Coba tulis di kanvas polos dari ingatan."
                                        else -> "Ikuti garis panduan atau perbesar goresan di tengah kotak."
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Slate500
                                )
                            }
                            if (result.passed) {
                                HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 16.dp, tint = Onyx800)
                            }
                        }
                    }

                    // Primary CTA + Previous / Next Navigation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (practiceItems.size > 1) {
                            Box(
                                modifier = Modifier
                                    .background(Paper100, CircleShape)
                                    .border(1.dp, Slate200, CircleShape)
                                    .clickable {
                                        practiceIdx = (safePracticeIdx - 1 + practiceItems.size) % practiceItems.size
                                        resetCanvas()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "←",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Onyx800
                                )
                            }
                        }

                        val hasInk = drawnStrokes.isNotEmpty()
                        val showNextPrimary = isCurrentMastered && !hasInk && practiceItems.size > 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (hasInk || showNextPrimary) Volt500 else Paper200, CircleShape)
                                .clickable(enabled = hasInk || showNextPrimary) {
                                    if (showNextPrimary) {
                                        selectPracticeItem((safePracticeIdx + 1) % practiceItems.size)
                                    } else {
                                        val res = HangulStrokeEvaluator.evaluate(
                                            glyph = currentPractice.glyph,
                                            strokes = drawnStrokes,
                                            canvasSizePx = canvasSizePx
                                        )
                                        evalResult = res
                                        onRecordMastery(currentPractice.glyph, res.passed)
                                        if (res.passed) {
                                            onSpeak(currentPractice.speakText, 0.9f, 1.0f, 0)
                                            val nextReps = (currentReps + 1).coerceAtMost(3)
                                            repProgressMap = repProgressMap + (currentPractice.glyph to nextReps)
                                            drawnStrokes = emptyList()
                                            if (nextReps == 3 && currentPractice.glyph !in rewardedGlyphs) {
                                                rewardedGlyphs = rewardedGlyphs + currentPractice.glyph
                                                onEarnXp(15)
                                            }
                                        }
                                    }
                                }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (showNextPrimary) "Huruf Berikutnya →" else "Periksa Tulisan",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasInk || showNextPrimary) Onyx800 else Slate400
                            )
                        }

                        if (practiceItems.size > 1) {
                            Box(
                                modifier = Modifier
                                    .background(Onyx800, CircleShape)
                                    .clickable {
                                        practiceIdx = (safePracticeIdx + 1) % practiceItems.size
                                        resetCanvas()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = "→",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Paper50
                                )
                            }
                        }
                    }
                }
            }

            Mode1SubTab.BUILD -> {
                BlockBuilderCard(
                    assembled = assembled,
                    assembledRom = assembledRom,
                    selInitial = selInitial,
                    selVowel = selVowel,
                    selBatchim = selBatchim,
                    activeVowel = activeVowel,
                    activeBatchim = activeBatchim,
                    consonantTab = consonantTab,
                    vowelTab = vowelTab,
                    batchimTab = batchimTab,
                    isSpeaking = isSpeaking,
                    noRomanizationActive = noRomanizationActive,
                    onSelectInitial = { selInitial = it },
                    onSelectVowel = { selVowel = it },
                    onSelectBatchim = { selBatchim = it },
                    onConsonantTab = { consonantTab = it },
                    onVowelTab = { vowelTab = it },
                    onBatchimTab = { batchimTab = it },
                    onSpeak = { onSpeak(assembled, 0.95f, 1.0f, 0) },
                    onPracticeWriteBlock = {
                        practiceGroup = PracticeGroup.ASSEMBLED
                        practiceIdx = 0
                        resetCanvas()
                        activeSubTab = Mode1SubTab.WRITE
                    }
                )
            }

            Mode1SubTab.SHIFT -> {
                if (activeShift != null) {
                    SoundShiftSection(
                        soundShiftCards = soundShiftCards,
                        activeShift = activeShift,
                        pickedShiftChoice = pickedShiftChoice,
                        onSelectShift = { id ->
                            selectedShiftId = id
                            pickedShiftChoice = null
                        },
                        onSpeak = onSpeak,
                        onPickChoice = { choice ->
                            val wasAlreadyPicked = pickedShiftChoice != null
                            pickedShiftChoice = choice
                            val isRight = choice == activeShift.spoken
                            if (!wasAlreadyPicked) {
                                val metricGlyph = if (activeShift.ruleType == "nasalization") "비음" else "연음"
                                onRecordMastery(metricGlyph, isRight)
                                if (isRight) {
                                    onSpeak(activeShift.spoken, 0.95f, 1.0f, 0)
                                    if (activeShift.id !in rewardedShiftIds) {
                                        rewardedShiftIds = rewardedShiftIds + activeShift.id
                                        onEarnXp(15)
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasControlPill(
    label: String,
    active: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                when {
                    active -> Onyx800
                    else -> Paper100
                },
                CircleShape
            )
            .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            color = when {
                !enabled -> Slate300
                active -> Paper50
                else -> Slate500
            }
        )
    }
}

@Composable
private fun BlockBuilderCard(
    assembled: String,
    assembledRom: String,
    selInitial: String,
    selVowel: String,
    selBatchim: String,
    activeVowel: com.hangulgo.app.core.hangul.VowelOption,
    activeBatchim: com.hangulgo.app.core.hangul.BatchimOption,
    consonantTab: ConsonantGroup,
    vowelTab: VowelGroup,
    batchimTab: BatchimGroup,
    isSpeaking: Boolean,
    noRomanizationActive: Boolean,
    onSelectInitial: (String) -> Unit,
    onSelectVowel: (String) -> Unit,
    onSelectBatchim: (String) -> Unit,
    onConsonantTab: (ConsonantGroup) -> Unit,
    onVowelTab: (VowelGroup) -> Unit,
    onBatchimTab: (BatchimGroup) -> Unit,
    onSpeak: () -> Unit,
    onPracticeWriteBlock: () -> Unit
) {
    val visibleConsonants = remember(consonantTab) {
        HangulEngine.initialConsonants.filter { it.group == consonantTab }
    }
    val visibleVowels = remember(vowelTab) {
        HangulEngine.vowels.filter { it.group == vowelTab }
    }
    val visibleBatchims = remember(batchimTab) {
        HangulEngine.batchims.filter { it.group == batchimTab }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 22.dp, shadow = NeoShadowSize.SMALL)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Perakit Suku Kata",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
                Text(
                    text = "19 konsonan · 21 vokal · 27 batchim",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate500
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(Paper100, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .clickable(onClick = onPracticeWriteBlock)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Latih Tulis",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .background(Volt500, CircleShape)
                        .clickable(onClick = onSpeak)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    if (isSpeaking) {
                        AnimatedWaveformIcon(isAnimating = true, size = 14.dp, color = Onyx800)
                    } else {
                        HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
                    }
                    Text(
                        text = "Bunyikan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        // Dark preview + geometric blueprint
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Onyx800, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(Volt500, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = assembled,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800
                )
            }

            BlueprintDiagram(
                layoutType = activeVowel.layoutType,
                batchim = selBatchim
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$selInitial+$selVowel${if (selBatchim.isEmpty()) "" else "+$selBatchim"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = Volt400
                    )
                    PeekableRomanizationText(
                        text = "[$assembledRom]",
                        noRomanizationActive = noRomanizationActive,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = Slate300
                    )
                }
                Text(
                    text = activeVowel.orient,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate300
                )
                Text(
                    text = activeBatchim.sound,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Volt400
                )
            }
        }

        // 1. Initial Consonants
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Konsonan Awal (초성)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate500
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniCategoryPill("Dasar (14)", consonantTab == ConsonantGroup.BASIC) {
                        onConsonantTab(ConsonantGroup.BASIC)
                    }
                    MiniCategoryPill("Ganda (5)", consonantTab == ConsonantGroup.DOUBLE) {
                        onConsonantTab(ConsonantGroup.DOUBLE)
                    }
                }
            }

            val cols = if (consonantTab == ConsonantGroup.DOUBLE) 5 else 7
            visibleConsonants.chunked(cols).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    rowItems.forEach { item ->
                        val active = selInitial == item.glyph
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) Onyx800 else Paper100, RoundedCornerShape(12.dp))
                                .border(1.dp, if (active) Onyx800 else Slate200, RoundedCornerShape(12.dp))
                                .clickable { onSelectInitial(item.glyph) }
                                .padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.glyph,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Paper50 else Onyx800
                            )
                            PeekableRomanizationText(
                                text = item.hint,
                                noRomanizationActive = noRomanizationActive,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 8.sp
                                ),
                                color = if (active) Slate300 else Slate500,
                                showUnderlineWhenActive = false
                            )
                        }
                    }
                    repeat((cols - rowItems.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. Vowels
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Vokal (중성)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate500
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniCategoryPill("Dasar (10)", vowelTab == VowelGroup.BASIC) {
                        onVowelTab(VowelGroup.BASIC)
                    }
                    MiniCategoryPill("Gabungan (11)", vowelTab == VowelGroup.COMPOUND) {
                        onVowelTab(VowelGroup.COMPOUND)
                    }
                }
            }

            val cols = if (vowelTab == VowelGroup.BASIC) 5 else 6
            visibleVowels.chunked(cols).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    rowItems.forEach { item ->
                        val active = selVowel == item.glyph
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) Onyx800 else Paper100, RoundedCornerShape(12.dp))
                                .border(1.dp, if (active) Onyx800 else Slate200, RoundedCornerShape(12.dp))
                                .clickable { onSelectVowel(item.glyph) }
                                .padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.glyph,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Volt400 else Onyx800
                            )
                            PeekableRomanizationText(
                                text = item.rom,
                                noRomanizationActive = noRomanizationActive,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 8.sp
                                ),
                                color = if (active) Slate300 else Slate500,
                                showUnderlineWhenActive = false
                            )
                        }
                    }
                    repeat((cols - rowItems.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 3. Batchims
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Batchim (받침)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate500
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniCategoryPill("Umum", batchimTab == BatchimGroup.COMMON) {
                        onBatchimTab(BatchimGroup.COMMON)
                    }
                    MiniCategoryPill("Lainnya", batchimTab == BatchimGroup.OTHER_SINGLE) {
                        onBatchimTab(BatchimGroup.OTHER_SINGLE)
                    }
                    MiniCategoryPill("Rangkap", batchimTab == BatchimGroup.DOUBLE) {
                        onBatchimTab(BatchimGroup.DOUBLE)
                    }
                }
            }

            val cols = if (batchimTab == BatchimGroup.COMMON) 4 else 6
            visibleBatchims.chunked(cols).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    rowItems.forEach { item ->
                        val active = selBatchim == item.glyph
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) Onyx800 else Paper100, RoundedCornerShape(12.dp))
                                .border(1.dp, if (active) Onyx800 else Slate200, RoundedCornerShape(12.dp))
                                .clickable { onSelectBatchim(item.glyph) }
                                .padding(vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.label,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) Paper50 else Onyx800
                            )
                            PeekableRomanizationText(
                                text = if (item.rom.isEmpty()) "tanpa" else "-${item.rom}",
                                noRomanizationActive = noRomanizationActive,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 8.sp
                                ),
                                color = if (active) Slate300 else Slate500,
                                showUnderlineWhenActive = false
                            )
                        }
                    }
                    repeat((cols - rowItems.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundShiftSection(
    soundShiftCards: List<SoundShiftCardSeed>,
    activeShift: SoundShiftCardSeed,
    pickedShiftChoice: String?,
    onSelectShift: (String) -> Unit,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onPickChoice: (String) -> Unit
) {
    val isNasal = activeShift.ruleType == "nasalization"
    val transition = rememberInfiniteTransition(label = "shift_arrow")
    val arrowOffsetX by transition.animateFloat(
        initialValue = -1.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_x"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 22.dp, shadow = NeoShadowSize.SMALL)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Geser Bunyi",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Onyx800
            )
            Text(
                text = activeShift.rule,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isNasal) Onyx800 else PopViolet,
                modifier = Modifier
                    .background(
                        if (isNasal) PopSky.copy(alpha = 0.16f) else PopViolet.copy(alpha = 0.12f),
                        CircleShape
                    )
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            soundShiftCards.forEach { card ->
                val active = card.id == activeShift.id
                Box(
                    modifier = Modifier
                        .background(if (active) Onyx800 else Paper100, CircleShape)
                        .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
                        .clickable { onSelectShift(card.id) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = card.written,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) Paper50 else Slate500
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper100, RoundedCornerShape(16.dp))
                .border(1.dp, Slate200, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Paper50, RoundedCornerShape(12.dp))
                        .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("TERTULIS", fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = Slate400)
                    Text(activeShift.written, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Onyx800)
                }

                Box(
                    modifier = Modifier
                        .offset(x = arrowOffsetX.dp)
                        .size(30.dp)
                        .background(Paper50, CircleShape)
                        .border(1.dp, Slate200, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 14.dp, tint = Onyx800)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Onyx800, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text("TERUCAP", fontSize = 8.sp, fontWeight = FontWeight.SemiBold, color = Volt400)
                    Text(activeShift.spoken, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Volt400)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .background(Paper50, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .clickable { onSpeak(activeShift.written, 0.95f, 1.0f, 0) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 12.dp, tint = Onyx800)
                    Text("Putar 1.0x", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Onyx800)
                }

                Row(
                    modifier = Modifier
                        .background(Paper50, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .clickable { onSpeak(activeShift.written, 0.65f, 1.0f, 0) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.TURTLE, size = 12.dp, tint = Slate500)
                    Text("0.65x", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Slate500)
                }
            }

            Text(
                text = activeShift.arrowDesc,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Slate500,
                lineHeight = 17.sp
            )

            HorizontalDivider(color = Paper200)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pelafalan alami \"${activeShift.written}\" adalah:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Onyx800
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeShift.quizChoices.forEach { choice ->
                        val isPicked = pickedShiftChoice == choice
                        val isRight = choice == activeShift.spoken
                        val fillColor = when {
                            pickedShiftChoice == null -> Paper50
                            isRight -> Volt500
                            isPicked -> PopCoral.copy(alpha = 0.16f)
                            else -> Paper50
                        }
                        val borderColor = when {
                            pickedShiftChoice == null -> Slate200
                            isRight -> Volt500
                            isPicked -> PopCoral
                            else -> Slate200
                        }
                        val textColor = if (pickedShiftChoice != null && isPicked && !isRight) PopCoral else Onyx800

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(fillColor, RoundedCornerShape(12.dp))
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable { onPickChoice(choice) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = choice,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCategoryPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(if (active) Onyx800 else Paper100, CircleShape)
            .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) Paper50 else Slate500
        )
    }
}

@Composable
private fun BlueprintDiagram(
    layoutType: VowelLayoutType,
    batchim: String
) {
    val hasBatchim = batchim.isNotEmpty()

    Column(
        modifier = Modifier
            .size(68.dp)
            .background(Onyx900, RoundedCornerShape(12.dp))
            .border(1.dp, Slate500.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        when (layoutType) {
            VowelLayoutType.RIGHT -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    BlueprintCell("C", Volt500.copy(alpha = 0.2f), Volt400, Volt400, Modifier.weight(1f).fillMaxHeight())
                    BlueprintCell("V", PopViolet.copy(alpha = 0.25f), PopViolet, Paper50, Modifier.weight(1f).fillMaxHeight())
                }
            }

            VowelLayoutType.BOTTOM -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    BlueprintCell("C", Volt500.copy(alpha = 0.2f), Volt400, Volt400, Modifier.fillMaxWidth().weight(1f))
                    BlueprintCell("V", PopViolet.copy(alpha = 0.25f), PopViolet, Paper50, Modifier.fillMaxWidth().weight(1f))
                }
            }

            VowelLayoutType.COMPOUND -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        BlueprintCell("C", Volt500.copy(alpha = 0.2f), Volt400, Volt400, Modifier.fillMaxWidth().weight(1f))
                        BlueprintCell("V1", PopViolet.copy(alpha = 0.25f), PopViolet, Paper50, Modifier.fillMaxWidth().weight(0.75f))
                    }
                    BlueprintCell("V2", PopViolet.copy(alpha = 0.25f), PopViolet, Paper50, Modifier.weight(0.8f).fillMaxHeight())
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .background(if (hasBatchim) PopCoral.copy(alpha = 0.85f) else Color.Transparent, RoundedCornerShape(4.dp))
                .drawBehind {
                    val stroke = if (hasBatchim) {
                        Stroke(width = 1.dp.toPx())
                    } else {
                        Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f), 0f)
                        )
                    }
                    drawRoundRect(
                        color = if (hasBatchim) PopCoral else Slate500,
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        style = stroke
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (hasBatchim) "받침 $batchim" else "tanpa 받침",
                style = TextStyle(
                    fontSize = 7.sp,
                    lineHeight = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = if (hasBatchim) Paper50 else Slate400,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }
    }
}

@Composable
private fun BlueprintCell(
    label: String,
    fill: Color,
    border: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(fill, RoundedCornerShape(4.dp))
            .border(1.dp, border, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontSize = 8.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = textColor,
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            )
        )
    }
}
