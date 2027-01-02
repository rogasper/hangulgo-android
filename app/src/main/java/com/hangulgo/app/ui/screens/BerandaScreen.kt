package com.hangulgo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.local.DailyTaskEntity
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.data.seed.DomainSeed
import com.hangulgo.app.ui.components.MascotSyllableBot
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx700
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PeekableRomanizationText
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.theme.neoStickerPill

@Composable
fun BerandaScreen(
    activeDomainTag: String,
    domains: List<DomainSeed>,
    previewCards: List<VocabCardEntity>,
    tasks: List<DailyTaskEntity>,
    streakDays: Int,
    averageMasteryPct: Int,
    noRomanizationActive: Boolean,
    freezeNewCards: Boolean,
    dueCount: Int,
    onDomainTagSelected: (String) -> Unit,
    onToggleNoRomanization: () -> Unit,
    onToggleFreezeNewCards: () -> Unit,
    onOpenFsrsReview: () -> Unit,
    onOpenAllGlossary: () -> Unit,
    onSpeak: (String) -> Unit,
    onClaimTask: (DailyTaskEntity) -> Unit,
    onStartTask: (DailyTaskEntity) -> Unit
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
        // Calm Minimal Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "한글GO!",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800,
                    letterSpacing = (-0.4).sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.FLAME, size = 12.dp, tint = PopCoral)
                    Text(
                        text = "$streakDays hari · Mastery $averageMasteryPct%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate500
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .neoStickerPill(
                            fill = if (noRomanizationActive) PopCoral.copy(alpha = 0.12f) else Paper50,
                            borderColor = if (noRomanizationActive) PopCoral.copy(alpha = 0.45f) else Slate200,
                            borderWidth = 1.dp
                        )
                        .clickable(onClick = onToggleNoRomanization)
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(
                        kind = if (noRomanizationActive) HangulGoIconKind.EYE_OFF else HangulGoIconKind.EYE,
                        size = 13.dp,
                        tint = if (noRomanizationActive) PopCoral else Slate500
                    )
                    Text(
                        text = if (noRomanizationActive) "Buta Latin" else "Latin ON",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (noRomanizationActive) PopCoral else Onyx800
                    )
                }

                MascotSyllableBot(size = 42.dp)
            }
        }

        // Single Primary Focus Card: FSRS-6 Review
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(
                    fill = Onyx800,
                    borderColor = Onyx700,
                    cornerRadius = 24.dp,
                    shadow = NeoShadowSize.LARGE
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "FOKUS HARI INI · FSRS-6",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Volt400,
                    letterSpacing = 0.8.sp
                )
                Text(
                    text = "$dueCount Kartu Siap Diulas",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Paper50
                )
                Text(
                    text = if (freezeNewCards) {
                        "Mode Sibuk aktif — kartu baru dibekukan sementara."
                    } else {
                        "Diurutkan berdasarkan risiko lupa agar sesi tetap < 10 menit."
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate300,
                    lineHeight = 18.sp
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .background(Volt500, CircleShape)
                        .clickable(onClick = onOpenFsrsReview)
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Mulai Ulasan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                    Spacer(modifier = Modifier.padding(start = 6.dp))
                    HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 14.dp, tint = Onyx800)
                }

                Row(
                    modifier = Modifier
                        .background(
                            if (freezeNewCards) PopSky.copy(alpha = 0.2f) else Onyx700,
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (freezeNewCards) PopSky else Onyx700,
                            CircleShape
                        )
                        .clickable(onClick = onToggleFreezeNewCards)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(
                        kind = HangulGoIconKind.SNOWFLAKE,
                        size = 13.dp,
                        tint = if (freezeNewCards) PopSky else Slate300
                    )
                    Text(
                        text = if (freezeNewCards) "Frozen" else "Freeze",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (freezeNewCards) PopSky else Paper50
                    )
                }
            }
        }

        // Blocked Domain Preview
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Istilah FinTech",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
                Text(
                    text = "Lihat semua",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate500,
                    modifier = Modifier.clickable(onClick = onOpenAllGlossary)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CalmFilterChip(
                    label = "Semua",
                    active = activeDomainTag == "ALL",
                    onClick = { onDomainTagSelected("ALL") }
                )
                domains.forEach { domain ->
                    CalmFilterChip(
                        label = domain.chipLabel.removePrefix("#"),
                        active = activeDomainTag == domain.tagKey,
                        onClick = { onDomainTagSelected(domain.tagKey) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                previewCards.forEach { card ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .neoStickerCard(fill = Paper50, cornerRadius = 18.dp, shadow = NeoShadowSize.SMALL)
                            .clickable { onSpeak(card.hangul) }
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = card.hangul,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Onyx800,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 13.dp, tint = Slate400)
                        }

                        PeekableRomanizationText(
                            text = card.romanization,
                            noRomanizationActive = noRomanizationActive,
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = Slate500,
                            showUnderlineWhenActive = false
                        )

                        Text(
                            text = card.meaningId,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                repeat((3 - previewCards.size).coerceAtLeast(0)) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Daily Micro-Sessions (clean unified card with hairline dividers)
        val completedCount = tasks.count { it.statusRaw == "done" }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Target Harian",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
                Text(
                    text = "$completedCount dari ${tasks.size} selesai",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate500
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                tasks.forEachIndexed { index, task ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = task.title,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Onyx800,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${task.subtitle} · +${task.rewardXp} XP",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                color = Slate500,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        when (task.statusRaw) {
                            "claimable" -> {
                                Box(
                                    modifier = Modifier
                                        .background(Volt500, CircleShape)
                                        .clickable { onClaimTask(task) }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "Klaim",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Onyx800
                                    )
                                }
                            }

                            "done" -> {
                                Row(
                                    modifier = Modifier
                                        .background(Paper100, CircleShape)
                                        .padding(horizontal = 11.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 11.dp, tint = Slate400)
                                    Text(
                                        text = "Selesai",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Slate400
                                    )
                                }
                            }

                            else -> {
                                Box(
                                    modifier = Modifier
                                        .background(Paper100, CircleShape)
                                        .border(1.dp, Slate200, CircleShape)
                                        .clickable { onStartTask(task) }
                                        .padding(horizontal = 14.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = "Mulai",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Onyx800
                                    )
                                }
                            }
                        }
                    }

                    if (index < tasks.lastIndex) {
                        HorizontalDivider(color = Paper200)
                    }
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
private fun CalmFilterChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(if (active) Onyx800 else Paper50, CircleShape)
            .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) Paper50 else Slate500,
            maxLines = 1
        )
    }
}
