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
import com.hangulgo.app.core.hangul.HangulEngine
import com.hangulgo.app.core.hangul.VowelLayoutType
import com.hangulgo.app.data.seed.SoundShiftCardSeed
import com.hangulgo.app.ui.icons.AnimatedWaveformIcon
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Onyx900
import com.hangulgo.app.ui.theme.Paper100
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
import com.hangulgo.app.ui.theme.neoStickerPill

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
    var selectedShiftId by remember { mutableStateOf("hwagin") }
    var pickedShiftChoice by remember { mutableStateOf<String?>(null) }
    var rewardedShiftIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    val assembled = HangulEngine.assembleSyllable(selInitial, selVowel, selBatchim)
    val assembledRom = HangulEngine.romanize(selInitial, selVowel, selBatchim)
    val activeVowel = HangulEngine.vowels.firstOrNull { it.glyph == selVowel } ?: HangulEngine.vowels.first()
    val activeBatchim = HangulEngine.batchims.firstOrNull { it.glyph == selBatchim } ?: HangulEngine.batchims.first()
    val activeShift = soundShiftCards.firstOrNull { it.id == selectedShiftId } ?: soundShiftCards.firstOrNull()

    val transition = rememberInfiniteTransition(label = "shift_arrow")
    val arrowOffsetX by transition.animateFloat(
        initialValue = -2f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_x"
    )

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Interleaved Block Builder Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Volt500, RoundedCornerShape(6.dp))
                        .border(1.dp, Onyx800, RoundedCornerShape(6.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "INTERLEAVED BLOCK BUILDER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Onyx800, CircleShape)
                        .clickable { onSpeak(assembled, 0.95f, 1.0f, 0) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isSpeaking) {
                        AnimatedWaveformIcon(isAnimating = true, size = 14.dp, color = Volt400)
                    } else {
                        HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Volt400)
                    }
                    Text(
                        text = "Bunyikan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Volt400
                    )
                }
            }

            // Dark preview + geometric blueprint
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Onyx800, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(Volt500, RoundedCornerShape(16.dp))
                        .border(2.dp, Paper50, RoundedCornerShape(16.dp)),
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
                    isRight = activeVowel.layoutType == VowelLayoutType.RIGHT,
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
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            color = Volt400
                        )
                        PeekableRomanizationText(
                            text = "[$assembledRom]",
                            noRomanizationActive = noRomanizationActive,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            ),
                            color = PopSky
                        )
                    }
                    Text(
                        text = activeVowel.orient,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate300
                    )
                    Text(
                        text = activeBatchim.sound,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Volt400
                    )
                }
            }

            // 1. Initial Consonants (5 columns)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "1. KONSONAN AWAL (초성)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate500
                )
                HangulEngine.initialConsonants.chunked(5).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        rowItems.forEach { item ->
                            val active = selInitial == item.glyph
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (active) Volt500 else Paper100, RoundedCornerShape(12.dp))
                                    .border(2.dp, if (active) Onyx800 else Slate200, RoundedCornerShape(12.dp))
                                    .clickable { selInitial = item.glyph }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.glyph,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Onyx800
                                )
                                PeekableRomanizationText(
                                    text = item.hint,
                                    noRomanizationActive = noRomanizationActive,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp
                                    ),
                                    color = Slate500,
                                    showUnderlineWhenActive = false
                                )
                            }
                        }
                    }
                }
            }

            // 2. Vowels (7 columns)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "2. VOKAL (중성)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate500
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulEngine.vowels.forEach { item ->
                        val active = selVowel == item.glyph
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(if (active) PopViolet else Paper100, RoundedCornerShape(12.dp))
                                .border(2.dp, if (active) Onyx800 else Slate200, RoundedCornerShape(12.dp))
                                .clickable { selVowel = item.glyph }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = item.glyph,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) Paper50 else Onyx800
                            )
                            PeekableRomanizationText(
                                text = item.rom,
                                noRomanizationActive = noRomanizationActive,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 8.sp
                                ),
                                color = if (active) Paper50.copy(alpha = 0.9f) else Slate500,
                                showUnderlineWhenActive = false
                            )
                        }
                    }
                }
            }

            // 3. Batchims (4 columns)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "3. BATCHIM / KONSONAN AKHIR (받침)",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate500
                )
                HangulEngine.batchims.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        rowItems.forEach { item ->
                            val active = selBatchim == item.glyph
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (active) PopCoral else Paper100, RoundedCornerShape(12.dp))
                                    .border(2.dp, if (active) Onyx800 else Slate200, RoundedCornerShape(12.dp))
                                    .clickable { selBatchim = item.glyph }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = item.label,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (active) Paper50 else Onyx800
                                )
                                PeekableRomanizationText(
                                    text = if (item.rom.isEmpty()) "tanpa" else "-${item.rom}",
                                    noRomanizationActive = noRomanizationActive,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 8.sp
                                    ),
                                    color = if (active) Paper50.copy(alpha = 0.9f) else Slate500,
                                    showUnderlineWhenActive = false
                                )
                            }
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
                    .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Geser Bunyi + Active Retrieval",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )
                    Box(
                        modifier = Modifier
                            .background(if (isNasal) PopSky else PopViolet, CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = activeShift.rule,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isNasal) Onyx800 else Paper50
                        )
                    }
                }

                // Shift selector pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    soundShiftCards.forEach { card ->
                        val active = card.id == activeShift.id
                        Box(
                            modifier = Modifier
                                .neoStickerPill(
                                    fill = if (active) Onyx800 else Paper100,
                                    borderColor = Onyx800,
                                    borderWidth = 2.dp,
                                    shadow = if (active) NeoShadowSize.SMALL else null
                                )
                                .clickable {
                                    selectedShiftId = card.id
                                    pickedShiftChoice = null
                                }
                                .padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = card.written,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (active) Volt400 else Onyx800
                            )
                        }
                    }
                }

                // Inner transformation & quiz card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Paper100, RoundedCornerShape(16.dp))
                        .border(2.dp, Onyx800, RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                .border(1.dp, Slate300, RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "TERTULIS",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate400
                            )
                            Text(
                                text = activeShift.written,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Onyx800
                            )
                        }

                        Box(
                            modifier = Modifier
                                .offset(x = arrowOffsetX.dp)
                                .size(32.dp)
                                .background(Volt500, CircleShape)
                                .border(2.dp, Onyx800, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 16.dp, tint = Onyx800)
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .background(Onyx800, RoundedCornerShape(12.dp))
                                .padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "TERUCAP",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Volt400
                            )
                            Text(
                                text = activeShift.spoken,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Volt400
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .neoStickerPill(fill = Volt500)
                                .clickable { onSpeak(activeShift.written, 0.95f, 1.0f, 0) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 12.dp, tint = Onyx800)
                            Text(
                                text = "Putar 1.0x",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Onyx800
                            )
                        }

                        Row(
                            modifier = Modifier
                                .background(Onyx800, CircleShape)
                                .clickable { onSpeak(activeShift.written, 0.65f, 1.0f, 0) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            HangulGoIcon(kind = HangulGoIconKind.TURTLE, size = 12.dp, tint = Volt400)
                            Text(
                                text = "0.65x Lambat",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Paper50
                            )
                        }
                    }

                    Text(
                        text = activeShift.arrowDesc,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800.copy(alpha = 0.8f),
                        lineHeight = 16.sp
                    )

                    HorizontalDivider(color = Slate200)

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "TES CEPAT: BAGAIMANA PELAFALAN ALAMI \"${activeShift.written}\"?",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Onyx800
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activeShift.quizChoices.forEach { choice ->
                                val isPicked = pickedShiftChoice == choice
                                val isRight = choice == activeShift.spoken
                                val fillColor = when {
                                    pickedShiftChoice == null -> Paper50
                                    isRight -> Volt500
                                    isPicked -> PopCoral
                                    else -> Paper50
                                }
                                val textColor = if (pickedShiftChoice != null && isPicked && !isRight) Paper50 else Onyx800

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(fillColor, RoundedCornerShape(12.dp))
                                        .border(2.dp, Onyx800, RoundedCornerShape(12.dp))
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
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = choice,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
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
private fun BlueprintDiagram(
    isRight: Boolean,
    batchim: String
) {
    val hasBatchim = batchim.isNotEmpty()

    Column(
        modifier = Modifier
            .size(64.dp)
            .background(Onyx900, RoundedCornerShape(12.dp))
            .border(1.dp, Slate500, RoundedCornerShape(12.dp))
            .padding(5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        if (isRight) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                BlueprintCell("C", Volt500.copy(alpha = 0.25f), Volt400, Volt400, Modifier.weight(1f).fillMaxHeight())
                BlueprintCell("V", PopViolet.copy(alpha = 0.3f), PopViolet, Paper50, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                BlueprintCell("C", Volt500.copy(alpha = 0.25f), Volt400, Volt400, Modifier.fillMaxWidth().weight(1f))
                BlueprintCell("V", PopViolet.copy(alpha = 0.3f), PopViolet, Paper50, Modifier.fillMaxWidth().weight(1f))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .background(if (hasBatchim) PopCoral else Color.Transparent, RoundedCornerShape(4.dp))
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
                fontWeight = FontWeight.ExtraBold,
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
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            color = textColor
        )
    }
}
