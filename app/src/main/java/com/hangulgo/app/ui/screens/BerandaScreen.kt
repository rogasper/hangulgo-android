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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.local.DailyTaskEntity
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.data.seed.DomainSeed
import com.hangulgo.app.ui.components.MascotBatchimStack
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
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.theme.neoStickerPill

@Composable
fun BerandaScreen(
    searchQuery: String,
    activeDomainTag: String,
    domains: List<DomainSeed>,
    previewCards: List<VocabCardEntity>,
    tasks: List<DailyTaskEntity>,
    streakDays: Int,
    averageMasteryPct: Int,
    noRomanizationActive: Boolean,
    freezeNewCards: Boolean,
    dueCount: Int,
    onSearchQueryChange: (String) -> Unit,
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
    ) {
        BerandaHeader(
            searchQuery = searchQuery,
            streakDays = streakDays,
            averageMasteryPct = averageMasteryPct,
            noRomanizationActive = noRomanizationActive,
            onSearchQueryChange = onSearchQueryChange,
            onToggleNoRomanization = onToggleNoRomanization
        )

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FsrsMissionCard(
                dueCount = dueCount,
                freezeNewCards = freezeNewCards,
                onOpenFsrsReview = onOpenFsrsReview,
                onToggleFreezeNewCards = onToggleFreezeNewCards
            )

            BlockedDomainPreviewSection(
                activeDomainTag = activeDomainTag,
                domains = domains,
                previewCards = previewCards,
                noRomanizationActive = noRomanizationActive,
                onDomainTagSelected = onDomainTagSelected,
                onOpenAllGlossary = onOpenAllGlossary,
                onSpeak = onSpeak
            )

            MicroTasksCard(
                tasks = tasks,
                onClaimTask = onClaimTask,
                onStartTask = onStartTask
            )
        }

        Spacer(
            modifier = Modifier
                .height(112.dp)
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun BerandaHeader(
    searchQuery: String,
    streakDays: Int,
    averageMasteryPct: Int,
    noRomanizationActive: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onToggleNoRomanization: () -> Unit
) {
    val headerShape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(headerShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(Volt500, Volt400, Paper100)
                )
            )
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .neoStickerPill(fill = Onyx800, borderColor = Onyx800, borderWidth = 1.dp, shadow = NeoShadowSize.SMALL)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "한글GO! FSRS-6",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Volt400
                )
            }

            Row(
                modifier = Modifier
                    .background(Paper50.copy(alpha = 0.92f), CircleShape)
                    .border(1.5.dp, Onyx800, CircleShape)
                    .padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HangulGoIcon(kind = HangulGoIconKind.FLAME, size = 12.dp, tint = PopCoral)
                Text(
                    text = "$streakDays Hari · Mastery $averageMasteryPct%",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .neoStickerPill(
                        fill = if (noRomanizationActive) PopCoral else Paper50,
                        borderColor = Onyx800,
                        borderWidth = 1.5.dp,
                        shadow = if (noRomanizationActive) NeoShadowSize.SMALL else null
                    )
                    .clickable(onClick = onToggleNoRomanization)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                HangulGoIcon(
                    kind = if (noRomanizationActive) HangulGoIconKind.EYE_OFF else HangulGoIconKind.EYE,
                    size = 12.dp,
                    tint = if (noRomanizationActive) Paper50 else Onyx800
                )
                Text(
                    text = if (noRomanizationActive) "Buta Latin" else "Latin ON",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (noRomanizationActive) Paper50 else Onyx800,
                    maxLines = 1
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Siap Baca Spec Korea!",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Onyx800,
                    letterSpacing = (-0.3).sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Lexical Coverage Spec:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800.copy(alpha = 0.75f)
                    )
                    Text(
                        text = "95.4%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )
                    Text(
                        text = "(Target 95%–98%)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800.copy(alpha = 0.7f),
                        maxLines = 1
                    )
                }
            }

            MascotSyllableBot(size = 62.dp)
        }

        // Search pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerPill(fill = Paper50, borderColor = Onyx800, borderWidth = 2.dp, shadow = NeoShadowSize.SMALL)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HangulGoIcon(kind = HangulGoIconKind.SEARCH, size = 15.dp, tint = Onyx800)
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Cari istilah: 송금, 잔액, 연동, batchim...",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate500
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800
                    ),
                    cursorBrush = SolidColor(Onyx800),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                HangulGoIcon(
                    kind = HangulGoIconKind.CLOSE,
                    size = 13.dp,
                    tint = Slate500,
                    modifier = Modifier.clickable { onSearchQueryChange("") }
                )
            }
        }
    }
}

@Composable
private fun FsrsMissionCard(
    dueCount: Int,
    freezeNewCards: Boolean,
    onOpenFsrsReview: () -> Unit,
    onToggleFreezeNewCards: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Onyx800, borderColor = Onyx800, cornerRadius = 24.dp)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .background(Volt500.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.BOLT, size = 12.dp, tint = Volt400)
                    Text(
                        text = "FSRS-6 · PROTOKOL ANTI-BACKLOG",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Volt400
                    )
                }

                Text(
                    text = "Antrian Ulasan: $dueCount Kartu",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Paper50
                )

                Text(
                    text = if (freezeNewCards) {
                        "Mode Sibuk Aktif: Kartu baru dibekukan, fokus ulasan prioritas."
                    } else {
                        "Diurutkan berdasar forgetting risk agar beban tetap < 10 menit."
                    },
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate300,
                    lineHeight = 15.sp
                )
            }

            MascotBatchimStack(size = 56.dp)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .background(Volt500, CircleShape)
                    .clickable(onClick = onOpenFsrsReview)
                    .padding(vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (dueCount > 0) "Ulas FSRS-6 ($dueCount)" else "Ulas FSRS-6",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Onyx800
                )
                Spacer(modifier = Modifier.padding(start = 6.dp))
                HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 13.dp, tint = Onyx800)
            }

            Row(
                modifier = Modifier
                    .background(if (freezeNewCards) PopSky else Onyx700, CircleShape)
                    .border(1.dp, if (freezeNewCards) PopSky else Slate500, CircleShape)
                    .clickable(onClick = onToggleFreezeNewCards)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                HangulGoIcon(
                    kind = HangulGoIconKind.SNOWFLAKE,
                    size = 13.dp,
                    tint = if (freezeNewCards) Onyx800 else Paper50
                )
                Text(
                    text = if (freezeNewCards) "Frozen" else "Freeze Baru",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (freezeNewCards) Onyx800 else Paper50
                )
            }
        }
    }
}

@Composable
private fun BlockedDomainPreviewSection(
    activeDomainTag: String,
    domains: List<DomainSeed>,
    previewCards: List<VocabCardEntity>,
    noRomanizationActive: Boolean,
    onDomainTagSelected: (String) -> Unit,
    onOpenAllGlossary: () -> Unit,
    onSpeak: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Blocked Domain Decks (FinTech)",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Onyx800
            )
            Text(
                text = "Semua >",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Slate500,
                modifier = Modifier.clickable(onClick = onOpenAllGlossary)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 3.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DomainChipPill(
                label = "#Semua_Domain",
                active = activeDomainTag == "ALL",
                onClick = { onDomainTagSelected("ALL") }
            )
            domains.forEach { domain ->
                DomainChipPill(
                    label = domain.chipLabel,
                    active = activeDomainTag == domain.tagKey,
                    onClick = { onDomainTagSelected(domain.tagKey) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            previewCards.forEach { card ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .neoStickerCard(fill = Paper50, cornerRadius = 16.dp, shadow = NeoShadowSize.SMALL)
                        .clickable { onSpeak(card.hangul) }
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = card.hangul,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = Onyx800,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 13.dp, tint = Onyx800)
                    }

                    PeekableRomanizationText(
                        text = card.romanization,
                        noRomanizationActive = noRomanizationActive,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = PopViolet,
                        showUnderlineWhenActive = false
                    )

                    Text(
                        text = card.meaningId,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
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
}

@Composable
private fun DomainChipPill(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .neoStickerPill(
                fill = if (active) Volt500 else Paper50,
                borderColor = Onyx800,
                borderWidth = 2.dp,
                shadow = if (active) NeoShadowSize.SMALL else null
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Onyx800,
            maxLines = 1
        )
    }
}

@Composable
private fun MicroTasksCard(
    tasks: List<DailyTaskEntity>,
    onClaimTask: (DailyTaskEntity) -> Unit,
    onStartTask: (DailyTaskEntity) -> Unit
) {
    val completedCount = tasks.count { it.statusRaw == "done" }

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
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Volt500, RoundedCornerShape(6.dp))
                    .border(1.dp, Onyx800, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "MICRO-SESSIONS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Onyx800
                )
            }

            Text(
                text = "Target Harian (5–10 Menit)",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Onyx800
            )

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "$completedCount/${tasks.size}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Slate500
            )
        }

        tasks.forEach { task ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Paper100, RoundedCornerShape(16.dp))
                    .border(1.dp, Slate200, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = task.title,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Onyx800,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Box(
                            modifier = Modifier
                                .background(PopViolet.copy(alpha = 0.15f), RoundedCornerShape(5.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "+${task.rewardXp} XP",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = PopViolet
                            )
                        }
                    }

                    Text(
                        text = task.subtitle,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate500,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                when (task.statusRaw) {
                    "claimable" -> {
                        Box(
                            modifier = Modifier
                                .neoStickerPill(fill = Volt500)
                                .clickable { onClaimTask(task) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "Klaim XP",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Onyx800
                            )
                        }
                    }

                    "done" -> {
                        Row(
                            modifier = Modifier
                                .background(Paper200, CircleShape)
                                .padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Selesai",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate500
                            )
                            HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 11.dp, tint = Slate500)
                        }
                    }

                    else -> {
                        Box(
                            modifier = Modifier
                                .background(Onyx800, CircleShape)
                                .clickable { onStartTask(task) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "Mulai",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Paper50
                            )
                        }
                    }
                }
            }
        }
    }
}
