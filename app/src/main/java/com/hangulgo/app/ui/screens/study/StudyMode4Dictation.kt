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
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard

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
                text = item.domainBlock,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = PopCoral,
                modifier = Modifier
                    .background(PopCoral.copy(alpha = 0.12f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
            Text(
                text = "${(dictIdx % items.size) + 1} / ${items.size}",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = Slate500
            )
        }

        // Audio Prompt Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Onyx800, RoundedCornerShape(20.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = item.meaningId,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Paper50,
                textAlign = TextAlign.Center
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .background(Volt500, CircleShape)
                        .clickable { onSpeak(item.targetWord, 0.9f, 1.0f, 0) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
                    Text(
                        text = "Dengar Audio",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Onyx700, CircleShape)
                        .clickable { showHint = !showHint }
                        .padding(horizontal = 13.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.LIGHTBULB, size = 14.dp, tint = Slate300)
                    Text(
                        text = "Petunjuk",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Paper50
                    )
                }
            }

            if (showHint) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Onyx900, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.hint,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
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
                    text = "Susun $targetLength blok suku kata",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate500
                )

                Row(
                    modifier = Modifier
                        .background(Paper100, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .clickable {
                            if (checkState != DictationCheckState.CORRECT && dictJamos.isNotEmpty()) {
                                dictJamos = dictJamos.dropLast(1)
                                checkState = DictationCheckState.IDLE
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.BACKSPACE, size = 13.dp, tint = Slate500)
                    Text(
                        text = "Hapus",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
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
                        DictationCheckState.WRONG -> PopCoral.copy(alpha = 0.14f)
                    }
                    val slotBorder = when (checkState) {
                        DictationCheckState.IDLE -> if (block.isNotEmpty()) Onyx800 else Slate200
                        DictationCheckState.CORRECT -> Volt500
                        DictationCheckState.WRONG -> PopCoral
                    }
                    val slotTextColor = when {
                        block.isEmpty() -> Slate300
                        checkState == DictationCheckState.WRONG -> PopCoral
                        else -> Onyx800
                    }

                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .background(slotFill, RoundedCornerShape(16.dp))
                            .border(1.5.dp, slotBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = block.ifEmpty { "·" },
                            fontSize = if (block.isEmpty()) 22.sp else 32.sp,
                            fontWeight = FontWeight.Black,
                            color = slotTextColor
                        )
                    }
                }
            }
        }

        // Jamo Tile Pad
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val padEntries: List<String?> = item.jamoPool + listOf(null)
            padEntries.chunked(5).forEach { rowEntries ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    rowEntries.forEach { entry ->
                        if (entry != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Paper100, RoundedCornerShape(12.dp))
                                    .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                                    .clickable(enabled = checkState != DictationCheckState.CORRECT) {
                                        if (dictJamos.size < 9) {
                                            dictJamos = dictJamos + entry
                                            checkState = DictationCheckState.IDLE
                                        }
                                    }
                                    .padding(vertical = 11.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = entry,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Onyx800
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(Onyx800, RoundedCornerShape(12.dp))
                                    .clickable {
                                        dictJamos = emptyList()
                                        checkState = DictationCheckState.IDLE
                                    }
                                    .padding(vertical = 13.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Reset",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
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
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(Volt500, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 14.dp, tint = Onyx800)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Benar! +35 XP",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Volt400
                    )
                    Text(
                        text = "${item.targetWord} = ${item.meaningId}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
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
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                }
            }
        } else {
            val hasInput = userWord.isNotEmpty()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (hasInput) Volt500 else Paper200, CircleShape)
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
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (checkState == DictationCheckState.WRONG) {
                        "Belum pas — periksa lagi susunannya"
                    } else {
                        "Periksa Jawaban"
                    },
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasInput) Onyx800 else Slate400
                )
            }
        }
    }
}
