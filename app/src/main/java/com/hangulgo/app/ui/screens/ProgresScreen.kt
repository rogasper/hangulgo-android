package com.hangulgo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.local.MasteryMetricEntity
import com.hangulgo.app.ui.components.MascotSpecChip
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard

private data class RoadmapPhase(
    val phase: String,
    val label: String,
    val pct: String,
    val active: Boolean
)

private val roadmapPhases = listOf(
    RoadmapPhase("Minggu 1–4", "Hangul, Batchim & HVPT Intensif", "85%", true),
    RoadmapPhase("Bulan 2–3", "Blocked Domain Decks & Spec Fading", "35%", false),
    RoadmapPhase("Bulan 4–6", "Raw Spec 98% Coverage & Meeting", "10%", false)
)

@Composable
fun ProgresScreen(
    metrics: List<MasteryMetricEntity>,
    averageMasteryPct: Int,
    streakDays: Int,
    onSpeak: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Calm Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Progres",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "Target kompetensi < 6 bulan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate500
                )
            }
            MascotSpecChip(size = 44.dp)
        }

        // Unified 3-column metrics card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatColumn(value = "$averageMasteryPct%", label = "Mastery", modifier = Modifier.weight(1f))
            StatColumn(value = "95.4%", label = "Spec Coverage", modifier = Modifier.weight(1f))
            StatColumn(value = "$streakDays Hari", label = "Streak", modifier = Modifier.weight(1f))
        }

        // Calm Mastery Heatmap
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Mastery Heatmap",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                    Text(
                        text = "Ketuk huruf untuk mendengar pelafalan",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Slate500
                    )
                }
                Box(
                    modifier = Modifier
                        .background(Paper100, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Avg $averageMasteryPct%",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        color = Onyx800
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                metrics.chunked(5).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { metric ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(calmHeatmapColor(metric.accuracyPct), RoundedCornerShape(14.dp))
                                    .border(1.dp, Slate200, RoundedCornerShape(14.dp))
                                    .clickable { onSpeak(metric.glyph) }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = metric.glyph,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Onyx800
                                )
                                Text(
                                    text = "${metric.accuracyPct}%",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Medium,
                                    fontFamily = FontFamily.Monospace,
                                    color = Slate500
                                )
                            }
                        }
                        repeat((5 - rowItems.size).coerceAtLeast(0)) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Roadmap Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(
                text = "Peta Target < 6 Bulan",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Onyx800,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            roadmapPhases.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = item.phase,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.active) Onyx800 else Slate500
                        )
                        Text(
                            text = item.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Onyx800
                        )
                    }
                    Box(
                        modifier = Modifier
                            .background(
                                if (item.active) Volt500.copy(alpha = 0.45f) else Paper100,
                                CircleShape
                            )
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = item.pct,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            color = Onyx800
                        )
                    }
                }
                if (index < roadmapPhases.lastIndex) {
                    HorizontalDivider(color = Paper200)
                }
            }
        }

        Spacer(
            modifier = Modifier
                .height(96.dp)
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun StatColumn(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = value,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Onyx800
        )
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Slate500
        )
    }
}

private fun calmHeatmapColor(pct: Int): Color {
    return when {
        pct >= 85 -> Volt500.copy(alpha = 0.32f)
        pct >= 75 -> Paper100
        else -> PopCoral.copy(alpha = 0.14f)
    }
}
