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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.hangul.BatchimGroup
import com.hangulgo.app.core.hangul.ConsonantGroup
import com.hangulgo.app.core.hangul.HangulEngine
import com.hangulgo.app.core.hangul.VowelGroup
import com.hangulgo.app.core.hangul.VowelLayoutType
import com.hangulgo.app.data.seed.SoundShiftCardSeed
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

@Composable
fun StudyMode1Syllable(
    isSpeaking: Boolean,
    soundShiftCards: List<SoundShiftCardSeed>,
    noRomanizationActive: Boolean,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onEarnXp: (Int) -> Unit,
    onRecordMastery: (glyph: String, isCorrect: Boolean) -> Unit
) {
    var selInitial by remember { mutableStateOf("ㅎ") }
    var selVowel by remember { mutableStateOf("ㅗ") }
    var selBatchim by remember { mutableStateOf("ㄱ") }

    var consonantTab by remember { mutableStateOf(ConsonantGroup.BASIC) }
    var vowelTab by remember { mutableStateOf(VowelGroup.BASIC) }
    var batchimTab by remember { mutableStateOf(BatchimGroup.COMMON) }

    var selectedShiftId by remember { mutableStateOf("hwagin") }
    var pickedShiftChoice by remember { mutableStateOf<String?>(null) }
    var rewardedShiftIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val assembled = HangulEngine.assembleSyllable(selInitial, selVowel, selBatchim)
    val assembledRom = HangulEngine.romanize(selInitial, selVowel, selBatchim)
    val activeVowel = HangulEngine.vowels.firstOrNull { it.glyph == selVowel } ?: HangulEngine.vowels.first()
    val activeBatchim = HangulEngine.batchims.firstOrNull { it.glyph == selBatchim } ?: HangulEngine.batchims.first()
    val activeShift = soundShiftCards.firstOrNull { it.id == selectedShiftId } ?: soundShiftCards.firstOrNull()

    val visibleConsonants = remember(consonantTab) {
        HangulEngine.initialConsonants.filter { it.group == consonantTab }
    }
    val visibleVowels = remember(vowelTab) {
        HangulEngine.vowels.filter { it.group == vowelTab }
    }
    val visibleBatchims = remember(batchimTab) {
        HangulEngine.batchims.filter { it.group == batchimTab }
    }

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

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Complete Hangul Block Builder Card (19 Consonants · 21 Vowels · 27 Batchims)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 22.dp, shadow = NeoShadowSize.SMALL)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Perakit Suku Kata",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                    Text(
                        text = "19 konsonan · 21 vokal · 27 batchim",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Normal,
                        color = Slate500
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Volt500, CircleShape)
                        .clickable { onSpeak(assembled, 0.95f, 1.0f, 0) }
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isSpeaking) {
                        AnimatedWaveformIcon(isAnimating = true, size = 14.dp, color = Onyx800)
                    } else {
                        HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
                    }
                    Text(
                        text = "Bunyikan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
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

            // 1. Initial Consonants (14 Dasar + 5 Ganda)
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
                        MiniCategoryPill(
                            label = "Dasar (14)",
                            active = consonantTab == ConsonantGroup.BASIC,
                            onClick = { consonantTab = ConsonantGroup.BASIC }
                        )
                        MiniCategoryPill(
                            label = "Ganda (5)",
                            active = consonantTab == ConsonantGroup.DOUBLE,
                            onClick = { consonantTab = ConsonantGroup.DOUBLE }
                        )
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
                                    .clickable { selInitial = item.glyph }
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

            // 2. Vowels (10 Dasar + 11 Gabungan)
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
                        MiniCategoryPill(
                            label = "Dasar (10)",
                            active = vowelTab == VowelGroup.BASIC,
                            onClick = { vowelTab = VowelGroup.BASIC }
                        )
                        MiniCategoryPill(
                            label = "Gabungan (11)",
                            active = vowelTab == VowelGroup.COMPOUND,
                            onClick = { vowelTab = VowelGroup.COMPOUND }
                        )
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
                                    .clickable { selVowel = item.glyph }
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

            // 3. Batchims (Umum 8 · Tunggal 9 · Rangkap 11)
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
                        MiniCategoryPill(
                            label = "Umum",
                            active = batchimTab == BatchimGroup.COMMON,
                            onClick = { batchimTab = BatchimGroup.COMMON }
                        )
                        MiniCategoryPill(
                            label = "Lainnya",
                            active = batchimTab == BatchimGroup.OTHER_SINGLE,
                            onClick = { batchimTab = BatchimGroup.OTHER_SINGLE }
                        )
                        MiniCategoryPill(
                            label = "Rangkap",
                            active = batchimTab == BatchimGroup.DOUBLE,
                            onClick = { batchimTab = BatchimGroup.DOUBLE }
                        )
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
                                    .clickable { selBatchim = item.glyph }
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

        // Sound Shift + Active Retrieval Card
        if (activeShift != null) {
            val isNasal = activeShift.ruleType == "nasalization"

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

                // Shift selector pills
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
                                .clickable {
                                    selectedShiftId = card.id
                                    pickedShiftChoice = null
                                }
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

                // Transformation card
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
                            Text(
                                text = "TERTULIS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate400
                            )
                            Text(
                                text = activeShift.written,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Onyx800
                            )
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
                            Text(
                                text = "TERUCAP",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Volt400
                            )
                            Text(
                                text = activeShift.spoken,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Volt400
                            )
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
                            Text(
                                text = "Putar 1.0x",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Onyx800
                            )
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
                            Text(
                                text = "0.65x",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate500
                            )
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
                                        .clickable {
                                            val wasAlreadyPicked = pickedShiftChoice != null
                                            pickedShiftChoice = choice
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
            .size(64.dp)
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
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = if (hasBatchim) Paper50 else Slate400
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
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = textColor
        )
    }
}
