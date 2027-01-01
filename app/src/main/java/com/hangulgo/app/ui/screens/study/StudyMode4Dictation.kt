package com.hangulgo.app.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.hangul.HangulEngine
import com.hangulgo.app.data.seed.DictationItemSeed
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx700
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Onyx900
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.theme.neoStickerPill

private enum class DictationCheckState {
    IDLE,
    CORRECT,
    WRONG
}

@Composable
fun StudyMode4Dictation(
    items: List<DictationItemSeed>,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onEarnXp: (Int) -> Unit,
    onReviewWordWithFsrs: (String) -> Unit
) {
    if (items.isEmpty()) return

    var dictIdx by remember { mutableIntStateOf(0) }
    var dictJamos by remember { mutableStateOf<List<String>>(emptyList()) }
    var showHint by remember { mutableStateOf(false) }
    var checkState by remember { mutableStateOf(DictationCheckState.IDLE) }

    val item = items[dictIdx % items.size]
    val composedBlocks = HangulEngine.composeJamoSequence(dictJamos)
    val userWord = composedBlocks.joinToString("")
    val targetLength = item.targetWord.length.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .background(PopCoral, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = item.domainBlock,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Paper50
                )
            }
            Text(
                text = "Kata ${(dictIdx % items.size) + 1}/${items.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                color = Onyx800
            )
        }

        // Audio Prompt Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Onyx800, RoundedCornerShape(18.dp))
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "BLOCKED DOMAIN DICTATION · SUSUN HANGUL:",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Slate300
            )
            Text(
                text = item.meaningId,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Volt400,
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .background(Volt500, CircleShape)
                        .clickable { onSpeak(item.targetWord, 0.9f, 1.0f, 0) }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
                    Text(
                        text = "Dengar Audio",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Onyx700, CircleShape)
                        .clickable { showHint = !showHint }
                        .padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.LIGHTBULB, size = 14.dp, tint = Volt400)
                    Text(
                        text = "Petunjuk",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Paper50
                    )
                }
            }

            if (showHint) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Onyx900, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.hint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = PopSky
                    )
                }
            }
        }

        // Live Syllable Block Slots
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Slot Blok Suku Kata ($targetLength Blok)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Slate500
                )

                Row(
                    modifier = Modifier
                        .background(Paper200, RoundedCornerShape(7.dp))
                        .clickable {
                            if (checkState != DictationCheckState.CORRECT && dictJamos.isNotEmpty()) {
                                dictJamos = dictJamos.dropLast(1)
                                checkState = DictationCheckState.IDLE
                            }
                        }
                        .padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.BACKSPACE, size = 13.dp, tint = Onyx800)
                    Text(
                        text = "Hapus",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                for (slotIdx in 0 until targetLength) {
                    val block = composedBlocks.getOrElse(slotIdx) { "" }
                    val slotFill = when (checkState) {
                        DictationCheckState.IDLE -> Paper100
                        DictationCheckState.CORRECT -> Volt500
                        DictationCheckState.WRONG -> PopCoral.copy(alpha = 0.16f)
                    }
                    val slotBorder = if (checkState == DictationCheckState.WRONG) PopCoral else Onyx800
                    val slotTextColor = when {
                        block.isEmpty() -> Slate300
                        checkState == DictationCheckState.WRONG -> PopCoral
                        else -> Onyx800
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(slotFill, RoundedCornerShape(16.dp))
                            .border(2.dp, slotBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = block.ifEmpty { "?" },
                            fontSize = if (block.isEmpty()) 18.sp else 30.sp,
                            fontWeight = FontWeight.Black,
                            color = slotTextColor
                        )
                    }
                }
            }
        }

        // Jamo Tile Pad (5 columns + Reset tile)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "KETUK UBIN JAMO (HURUF DASAR)",
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Slate500
            )

            val padEntries: List<String?> = item.jamoPool + listOf(null) // null represents Reset tile
            padEntries.chunked(5).forEach { rowEntries ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowEntries.forEach { entry ->
                        if (entry != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .neoStickerCard(fill = Paper100, cornerRadius = 12.dp, shadow = NeoShadowSize.SMALL)
                                    .clickable(enabled = checkState != DictationCheckState.CORRECT) {
                                        if (dictJamos.size < 9) {
                                            dictJamos = dictJamos + entry
                                            checkState = DictationCheckState.IDLE
                                        }
                                    }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Onyx800
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Onyx800, RoundedCornerShape(12.dp))
                                    .border(2.dp, Onyx800, RoundedCornerShape(12.dp))
                                    .clickable {
                                        dictJamos = emptyList()
                                        checkState = DictationCheckState.IDLE
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Reset",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Paper50
                                )
                            }
                        }
                    }
                    repeat((5 - rowEntries.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Validation / Celebration Footer
        if (checkState == DictationCheckState.CORRECT) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Onyx800, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(Volt500, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 15.dp, tint = Onyx800)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Benar! +35 XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Volt400
                    )
                    Text(
                        text = "${item.targetWord} = ${item.meaningId}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate300
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Volt500, CircleShape)
                        .clickable {
                            dictIdx = (dictIdx + 1) % items.size
                            dictJamos = emptyList()
                            showHint = false
                            checkState = DictationCheckState.IDLE
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Lanjut",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )
                }
            }
        } else {
            val hasInput = userWord.isNotEmpty()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .neoStickerPill(
                        fill = if (hasInput) Volt500 else Paper200,
                        borderColor = if (hasInput) Onyx800 else Slate300,
                        borderWidth = 2.dp,
                        shadow = if (hasInput) NeoShadowSize.SMALL else null
                    )
                    .clickable(enabled = hasInput) {
                        if (userWord == item.targetWord) {
                            checkState = DictationCheckState.CORRECT
                            onSpeak(item.targetWord, 0.95f, 1.0f, 0)
                            onEarnXp(35)
                            onReviewWordWithFsrs(item.targetWord)
                        } else {
                            checkState = DictationCheckState.WRONG
                        }
                    }
                    .padding(vertical = 11.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (checkState == DictationCheckState.WRONG) {
                        "Belum Pas — Periksa Susunan Huruf"
                    } else {
                        "Periksa Jawaban"
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (hasInput) Onyx800 else Slate400
                )
            }
        }
    }
}
