package com.hangulgo.app.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.seed.HvptProfileSeed
import com.hangulgo.app.data.seed.MinimalPairDrillSeed
import com.hangulgo.app.data.seed.MinimalPairOptionSeed
import com.hangulgo.app.ui.icons.AnimatedWaveformIcon
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx700
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PeekableRomanizationText
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard

@Composable
fun StudyMode2EarDrill(
    isSpeaking: Boolean,
    profiles: List<HvptProfileSeed>,
    drills: List<MinimalPairDrillSeed>,
    noRomanizationActive: Boolean,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onEarnXp: (Int) -> Unit
) {
    if (drills.isEmpty()) return

    var hvptProfileIdx by remember { mutableIntStateOf(0) }
    var drillIdx by remember { mutableIntStateOf(0) }
    var pickedOptionIdx by remember { mutableStateOf<Int?>(null) }

    val activeProfile = if (profiles.isEmpty()) {
        HvptProfileSeed("v1", "Suara 1 (Pria · Pitch 0.92)", "Suara 1", 0.92, 0.95)
    } else {
        profiles[hvptProfileIdx % profiles.size]
    }
    val drill = drills[drillIdx % drills.size]

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 22.dp, shadow = NeoShadowSize.SMALL)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = drill.category,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = PopViolet,
                modifier = Modifier
                    .background(PopViolet.copy(alpha = 0.12f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Text(
                text = "${(drillIdx % drills.size) + 1} / ${drills.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = Slate500
            )
        }

        // Voice Profile Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            profiles.forEachIndexed { idx, profile ->
                val active = idx == (hvptProfileIdx % profiles.size.coerceAtLeast(1))
                Box(
                    modifier = Modifier
                        .background(if (active) Onyx800 else Paper100, CircleShape)
                        .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
                        .clickable { hvptProfileIdx = idx }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = profile.shortLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) Paper50 else Slate500
                    )
                }
            }
        }

        // Clean Dark Audio Stage
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Onyx800, RoundedCornerShape(20.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AnimatedWaveformIcon(isAnimating = isSpeaking, size = 15.dp, color = Volt400)
                Text(
                    text = activeProfile.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate300,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .background(Volt500, CircleShape)
                        .clickable {
                            onSpeak(
                                drill.audioWord,
                                activeProfile.rate.toFloat(),
                                activeProfile.pitch.toFloat(),
                                hvptProfileIdx
                            )
                        }
                        .padding(horizontal = 18.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 15.dp, tint = Onyx800)
                    Text(
                        text = "Putar Audio",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Onyx700, CircleShape)
                        .clickable {
                            onSpeak(
                                drill.audioWord,
                                0.65f,
                                activeProfile.pitch.toFloat(),
                                hvptProfileIdx
                            )
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.TURTLE, size = 14.dp, tint = Slate300)
                    Text(
                        text = "0.65x",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Paper50
                    )
                }
            }

            Text(
                text = drill.prompt,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Slate300,
                textAlign = TextAlign.Center
            )
        }

        // 2-Column Minimal Pair Options
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            drill.options.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEachIndexed { colIdx, opt ->
                        val idx = rowIdx * 2 + colIdx
                        MinimalPairOptionCard(
                            option = opt,
                            answered = pickedOptionIdx != null,
                            isPicked = pickedOptionIdx == idx,
                            noRomanizationActive = noRomanizationActive,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                if (pickedOptionIdx == null) {
                                    pickedOptionIdx = idx
                                    if (opt.correct) onEarnXp(20)
                                }
                            }
                        )
                    }
                }
            }
        }

        // Explicit Phonetic Articulation Feedback
        val picked = pickedOptionIdx
        if (picked != null && picked in drill.options.indices) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Onyx800, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Penjelasan Fonetik",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Volt400
                )
                Text(
                    text = drill.options[picked].articulation,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate200,
                    lineHeight = 18.sp
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Volt500, CircleShape)
                        .clickable {
                            drillIdx = (drillIdx + 1) % drills.size
                            pickedOptionIdx = null
                        }
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lanjut Soal",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                    Spacer(modifier = Modifier.padding(start = 6.dp))
                    HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 14.dp, tint = Onyx800)
                }
            }
        }
    }
}

@Composable
private fun MinimalPairOptionCard(
    option: MinimalPairOptionSeed,
    answered: Boolean,
    isPicked: Boolean,
    noRomanizationActive: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val fillColor = when {
        !answered -> Paper100
        option.correct -> Volt500
        isPicked -> PopCoral.copy(alpha = 0.14f)
        else -> Paper100.copy(alpha = 0.5f)
    }
    val borderColor = when {
        !answered -> Slate200
        option.correct -> Volt500
        isPicked -> PopCoral
        else -> Slate200
    }
    val foregroundColor = when {
        !answered -> Onyx800
        option.correct -> Onyx800
        isPicked -> PopCoral
        else -> Slate400
    }

    Column(
        modifier = modifier
            .heightIn(min = 120.dp)
            .background(fillColor, RoundedCornerShape(18.dp))
            .border(1.dp, borderColor, RoundedCornerShape(18.dp))
            .clickable(enabled = !answered, onClick = onClick)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (answered && option.correct) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(Onyx800, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 11.dp, tint = Volt400)
                }
            } else if (answered && isPicked) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(PopCoral, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CLOSE, size = 11.dp, tint = Paper50)
                }
            } else {
                Spacer(modifier = Modifier.size(22.dp))
            }
        }

        Text(
            text = option.hangul,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            color = foregroundColor
        )

        PeekableRomanizationText(
            text = option.rom,
            noRomanizationActive = if (answered) false else noRomanizationActive,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium,
                fontSize = 10.sp
            ),
            color = foregroundColor.copy(alpha = 0.8f),
            showUnderlineWhenActive = false
        )
    }
}
