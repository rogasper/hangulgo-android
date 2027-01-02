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
import com.hangulgo.app.ui.theme.NeoShadowSize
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
    var fadingStage by remember { mutableIntStateOf(1) }
    var clozePicked by remember { mutableStateOf<String?>(null) }
    var rewardedClozeSpecs by remember { mutableStateOf<Set<String>>(emptySet()) }

    val spec = specs[specIdx % specs.size]
    val safeChunkIdx = chunkIdx.coerceIn(0, (spec.chunks.size - 1).coerceAtLeast(0))
    val activeChunk = spec.chunks.getOrNull(safeChunkIdx)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 22.dp, shadow = NeoShadowSize.SMALL)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                            .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
                            .clickable {
                                specIdx = idx
                                chunkIdx = 0
                                clozePicked = null
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Spec #${idx + 1}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (active) Paper50 else Slate500
                        )
                    }
                }
            }

            Text(
                text = "${spec.coveragePct}%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Onyx800,
                modifier = Modifier
                    .background(Volt500.copy(alpha = 0.4f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
        }

        // 3-Stage Scaffolding Fading Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper100, CircleShape)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(1 to "Worked Ex", 2 to "Cloze Fading", 3 to "Raw Spec").forEach { (stage, title) ->
                val active = fadingStage == stage
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) Paper50 else Color.Transparent, CircleShape)
                        .clickable {
                            fadingStage = stage
                            clozePicked = null
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) Onyx800 else Slate500
                    )
                }
            }
        }

        // Spec Title + Full Audio Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = spec.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
                Text(
                    text = spec.endpoint,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.Monospace,
                    color = Slate500
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Volt500, CircleShape)
                    .clickable {
                        val sentence = spec.chunks.joinToString(" ") { it.ko }
                        onSpeak(sentence, 0.92f, 1.0f, 0)
                    },
                contentAlignment = Alignment.Center
            ) {
                HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 15.dp, tint = Onyx800)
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
                val displayKo = if (isClozeBlank) (clozePicked ?: "[ Pilih ]") else chunk.ko

                Column(
                    modifier = Modifier
                        .background(calmRoleColor(chunk.role, fadingStage), RoundedCornerShape(14.dp))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) Onyx800 else Slate200,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { chunkIdx = idx }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = displayKo,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                    if (fadingStage != 3) {
                        Text(
                            text = chunk.roleLabel,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = Slate500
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
                    .background(Paper100, RoundedCornerShape(16.dp))
                    .border(1.dp, Slate200, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Pilih partikel sintaksis yang tepat:",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Onyx800
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    spec.clozeOptions.forEach { opt ->
                        val picked = clozePicked == opt
                        val isRight = opt == correctOpt
                        val fill = when {
                            !picked -> Paper50
                            isRight -> Volt500
                            else -> PopCoral.copy(alpha = 0.14f)
                        }
                        val borderColor = when {
                            !picked -> Slate200
                            isRight -> Volt500
                            else -> PopCoral
                        }
                        val textColor = if (picked && !isRight) PopCoral else Onyx800

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(fill, RoundedCornerShape(12.dp))
                                .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                                .clickable {
                                    clozePicked = opt
                                    if (isRight && spec.id !in rewardedClozeSpecs) {
                                        rewardedClozeSpecs = rewardedClozeSpecs + spec.id
                                        onEarnXp(25)
                                    }
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = opt,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = textColor
                            )
                        }
                    }
                }
            }
        }

        // Inspector Panel
        if (activeChunk != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Onyx800, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = activeChunk.roleLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Volt400
                    )

                    PeekableRomanizationText(
                        text = "[${activeChunk.rom}]",
                        noRomanizationActive = noRomanizationActive,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        ),
                        color = Slate300
                    )
                }

                Text(
                    text = activeChunk.ko,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Paper50
                )

                Text(
                    text = activeChunk.meaningId,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Volt400
                )

                HorizontalDivider(color = Paper50.copy(alpha = 0.14f))

                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Paper50)) {
                                append("Tata Bahasa: ")
                            }
                            withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = Slate300)) {
                                append(activeChunk.particleRule)
                            }
                        },
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Paper50)) {
                                append("Batchim: ")
                            }
                            withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = Slate300)) {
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
                .border(1.dp, Paper200, RoundedCornerShape(14.dp))
                .padding(13.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Onyx800)) {
                        append("Terjemahan: ")
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = Slate500)) {
                        append(spec.translationId)
                    }
                },
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

private fun calmRoleColor(role: String, fadingStage: Int): Color {
    if (fadingStage == 3) return Paper100
    return when (role) {
        "topic" -> PopSky.copy(alpha = 0.12f)
        "object" -> PopViolet.copy(alpha = 0.10f)
        "condition" -> Volt500.copy(alpha = 0.30f)
        else -> PopCoral.copy(alpha = 0.10f)
    }
}
