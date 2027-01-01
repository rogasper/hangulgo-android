package com.hangulgo.app.ui.screens.study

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
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.seed.SpecSentenceSeed
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PeekableRomanizationText
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt300
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyMode3SpecDeconstructor(
    specs: List<SpecSentenceSeed>,
    noRomanizationActive: Boolean,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onEarnXp: (Int) -> Unit
) {
    if (specs.isEmpty()) return

    var specIdx by remember { mutableIntStateOf(0) }
    var chunkIdx by remember { mutableIntStateOf(1) }
    var fadingStage by remember { mutableIntStateOf(1) } // 1: Worked Ex, 2: Cloze Fading, 3: Raw Spec
    var clozePicked by remember { mutableStateOf<String?>(null) }
    var rewardedClozeSpecs by remember { mutableStateOf<Set<String>>(emptySet()) }

    val spec = specs[specIdx % specs.size]
    val safeChunkIdx = chunkIdx.coerceIn(0, (spec.chunks.size - 1).coerceAtLeast(0))
    val activeChunk = spec.chunks.getOrNull(safeChunkIdx)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Spec switcher + Coverage badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                specs.forEachIndexed { idx, _ ->
                    val active = idx == (specIdx % specs.size)
                    Box(
                        modifier = Modifier
                            .background(if (active) Onyx800 else Paper100, CircleShape)
                            .border(2.dp, Onyx800, CircleShape)
                            .clickable {
                                specIdx = idx
                                chunkIdx = 0
                                clozePicked = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Spec #${idx + 1}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) Volt400 else Onyx800
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .background(Volt500, CircleShape)
                    .border(1.5.dp, Onyx800, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Coverage ${spec.coveragePct}%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace,
                    color = Onyx800
                )
            }
        }

        // 3-Stage Scaffolding Fading Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper200, CircleShape)
                .border(1.5.dp, Onyx800, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(1 to "1. Worked Ex", 2 to "2. Cloze Fading", 3 to "3. Raw Spec").forEach { (stage, title) ->
                val active = fadingStage == stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) Onyx800 else Color.Transparent, CircleShape)
                        .clickable {
                            fadingStage = stage
                            clozePicked = null
                        }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (active) Volt400 else Onyx800
                    )
                }
            }
        }

        // Spec Title + Full Audio Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = spec.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Onyx800
                )
                Text(
                    text = spec.endpoint,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    color = Slate500
                )
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(Volt500, CircleShape)
                    .border(2.dp, Onyx800, CircleShape)
                    .clickable {
                        val sentence = spec.chunks.joinToString(" ") { it.ko }
                        onSpeak(sentence, 0.92f, 1.0f, 0)
                    },
                contentAlignment = Alignment.Center
            ) {
                HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
            }
        }

        // Syntax Chunk Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            spec.chunks.forEachIndexed { idx, chunk ->
                val selected = idx == safeChunkIdx
                val isClozeBlank = fadingStage == 2 && idx == spec.clozeIdx
                val displayKo = if (isClozeBlank) (clozePicked ?: "[ Pilih Partikel ]") else chunk.ko

                Column(
                    modifier = Modifier
                        .background(roleColor(chunk.role, fadingStage), RoundedCornerShape(14.dp))
                        .border(
                            width = if (selected) 3.dp else 2.dp,
                            color = if (selected) PopViolet else Onyx800,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { chunkIdx = idx }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = displayKo,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = Onyx800
                    )
                    if (fadingStage != 3) {
                        Text(
                            text = chunk.roleLabel.uppercase(),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Onyx800.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Cloze Particle Picker (Stage 2)
        if (fadingStage == 2) {
            val correctOpt = spec.chunks.getOrNull(spec.clozeIdx)?.ko.orEmpty()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Volt300.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .border(2.dp, Onyx800, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "LENGKAPI PARTIKEL SINTAKSIS YANG TEPAT:",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Onyx800
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    spec.clozeOptions.forEach { opt ->
                        val picked = clozePicked == opt
                        val isRight = opt == correctOpt
                        val fill = when {
                            !picked -> Paper50
                            isRight -> Volt500
                            else -> PopCoral
                        }
                        val textColor = if (picked && !isRight) Paper50 else Onyx800

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(fill, RoundedCornerShape(12.dp))
                                .border(2.dp, Onyx800, RoundedCornerShape(12.dp))
                                .clickable {
                                    clozePicked = opt
                                    if (isRight && spec.id !in rewardedClozeSpecs) {
                                        rewardedClozeSpecs = rewardedClozeSpecs + spec.id
                                        onEarnXp(25)
                                    }
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }

        // Dark Inspector Panel
        if (activeChunk != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Onyx800, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(Volt500, RoundedCornerShape(5.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = activeChunk.roleLabel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Onyx800
                        )
                    }

                    PeekableRomanizationText(
                        text = "[${activeChunk.rom}]",
                        noRomanizationActive = noRomanizationActive,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = PopSky
                    )
                }

                Text(
                    text = activeChunk.ko,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    color = Volt400
                )

                Text(
                    text = activeChunk.meaningId,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Paper50
                )

                HorizontalDivider(color = Paper50.copy(alpha = 0.15f))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Volt400)) {
                                append("Partikel / Tata Bahasa: ")
                            }
                            withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = Slate300)) {
                                append(activeChunk.particleRule)
                            }
                        },
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = PopSky)) {
                                append("Aturan Batchim: ")
                            }
                            withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = Slate300)) {
                                append(activeChunk.batchimNote)
                            }
                        },
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Full Sentence Translation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper100, RoundedCornerShape(14.dp))
                .border(1.dp, Slate200, RoundedCornerShape(14.dp))
                .padding(12.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold, color = Onyx800)) {
                        append("Terjemahan Kalimat: ")
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.Medium, color = Onyx800)) {
                        append(spec.translationId)
                    }
                },
                fontSize = 11.sp,
                lineHeight = 16.sp
            )
        }
    }
}

private fun roleColor(role: String, fadingStage: Int): Color {
    if (fadingStage == 3) return Paper100
    return when (role) {
        "topic" -> PopSky.copy(alpha = 0.25f)
        "object" -> PopViolet.copy(alpha = 0.22f)
        "condition" -> Volt400
        else -> PopCoral.copy(alpha = 0.25f)
    }
}
