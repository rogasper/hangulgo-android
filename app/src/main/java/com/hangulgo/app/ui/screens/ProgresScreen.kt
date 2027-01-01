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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt300
import com.hangulgo.app.ui.theme.Volt400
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

private fun heatmapTileColor(pct: Int): Color  {
    return when {
        pct >= 85 -> Volt400
        pct >= 75 -> Paper100
        else -> PopCoral.copy(alpha = 0.25f)
    }
}

@Composable
fun ProgresScreen(
    metrics: List<MasteryMetricEntity>,
    averageMasteryPct: Int,
    streakDays: Int,
    onSpeak: (String) -> Unit
) {
    val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(headerShape)
                .background(Brush.verticalGradient(listOf(Volt500, Paper100)))
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Onyx800, CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "KOMPETENSI & ROADMAP < 6 BULAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Volt400
                        )
                    }
                    Text(
                        text = "Mastery & Lexical Coverage",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )
                }

                MascotSpecChip(size = 58.dp)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(Onyx800, RoundedCornerShape(16.dp))
                        .border(2.dp, Onyx800, RoundedCornerShape(16.dp))
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "$averageMasteryPct%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Volt400
                    )
                    Text(
                        text = "MASTERY HURUF",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate300
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .neoStickerCard(
                            fill = Paper50,
                            cornerRadius = 16.dp,
                            shadow = NeoShadowSize.SMALL
                        )
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "95.4%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Onyx800
                    )
                    Text(
                        text = "SPEC COVERAGE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate500
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .neoStickerCard(
                            fill = Paper50,
                            cornerRadius = 16.dp,
                            shadow = NeoShadowSize.SMALL
                        )
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "$streakDays Hari",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = PopViolet
                    )
                    Text(
                        text = "STREAK AKTIF",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate500
                    )
                }
            }
        }
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Heatmap Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Mastery Heatmap (Trigger Buta Latin >= 85%)",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Onyx800
                                )
                                Text(
                                    text = "Ketuk huruf untuk mendengar pelafalan",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Slate500
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(Onyx800, CircleShape)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Avg $averageMasteryPct%",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Volt400
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            metrics.chunked(5).forEach { rowItems ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    rowItems.forEach { metric ->
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(heatmapTileColor(metric.accuracyPct), RoundedCornerShape(12.dp))
                                                .border(2.dp, Onyx800, RoundedCornerShape(12.dp))
                                                .clickable { onSpeak(metric.glyph) }
                                                .padding(vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = metric.glyph,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Onyx800
                                            )
                                            Text(
                                                text = "${metric.accuracyPct}%",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Monospace,
                                                color = Onyx800.copy(alpha = 0.8f)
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
                            .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Peta Target < 6 Bulan",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Onyx800
                        )

                        roadmapPhases.forEach { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (item.active) Volt300.copy(alpha = 0.45f) else Paper100,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .border(
                                        1.5.dp,
                                        if (item.active) Onyx800 else Slate200,
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.phase} · ${item.label}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Onyx800,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = item.pct,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Onyx800
                                )
                            }
                        }
                    }
                }

                Spacer(
                    modifier = Modifier
                        .height(112.dp)
                        .navigationBarsPadding()
                )
    }
}