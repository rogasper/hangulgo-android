package com.hangulgo.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.notification.FsrsReminderScheduler
import com.hangulgo.app.data.local.MasteryMetricEntity
import com.hangulgo.app.data.local.UserProfileEntity
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.ui.components.MascotSpecChip
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import java.util.Locale

private data class RoadmapPhase(
    val phase: String,
    val label: String,
    val pct: String,
    val active: Boolean
)

private val reminderTimePresets = listOf(
    8 to 0,
    12 to 30,
    19 to 0,
    21 to 0
)

@Composable
fun ProgresScreen(
    profile: UserProfileEntity,
    cards: List<VocabCardEntity>,
    metrics: List<MasteryMetricEntity>,
    averageMasteryPct: Int,
    masteredWritingCount: Int,
    onSpeak: (String) -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onSetReminder: (enabled: Boolean, hour: Int?, minute: Int?) -> Unit,
    onSendTestNotification: () -> Unit,
    onResetAllProgress: () -> Unit
) {
    val context = LocalContext.current
    var showEditNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile.displayName) { mutableStateOf(profile.displayName) }
    var showResetDialog by remember { mutableStateOf(false) }
    var permissionDeniedNote by remember { mutableStateOf(false) }

    val roadmapPhases = remember(averageMasteryPct, masteredWritingCount, cards) {
        val writingPct = ((masteredWritingCount * 100) / 40).coerceIn(0, 100)
        val phase1Pct = ((averageMasteryPct + writingPct) / 2).coerceIn(0, 100)
        val reviewedCount = cards.count { it.reps > 0 }
        val phase2Pct = if (cards.isEmpty()) 0 else ((reviewedCount * 100) / cards.size).coerceIn(0, 100)
        val stableCount = cards.count { it.stateRaw == "REVIEW" && it.stability >= 7.0 }
        val phase3Pct = if (cards.isEmpty()) 0 else ((stableCount * 100) / cards.size).coerceIn(0, 100)

        listOf(
            RoadmapPhase("Minggu 1–4", "Hangul, Batchim & HVPT Intensif", "$phase1Pct%", phase1Pct < 80),
            RoadmapPhase("Bulan 2–3", "Blocked Domain Decks & Spec Fading", "$phase2Pct%", phase1Pct >= 80 && phase2Pct < 80),
            RoadmapPhase("Bulan 4–6", "Raw Spec 98% Coverage & Meeting", "$phase3Pct%", phase1Pct >= 80 && phase2Pct >= 80)
        )
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onSetReminder(true, null, null)
        } else {
            permissionDeniedNote = true
            onSetReminder(false, null, null)
        }
    }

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
                    text = "Progres & Profil",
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

        // Profile, FSRS Reminder & Reset Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Profile Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Onyx800, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profile.displayName.take(1).uppercase(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Volt500
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = profile.displayName,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                    Text(
                        text = "${profile.xp} XP · $masteredWritingCount huruf hafal tulis",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate500
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Paper100, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .clickable {
                            draftName = profile.displayName
                            showEditNameDialog = true
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Edit",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800
                    )
                }
            }

            HorizontalDivider(color = Paper200)

            // FSRS-6 Daily Reminder Toggle
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            text = "Pengingat Ulasan FSRS-6",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Onyx800
                        )
                        val formattedTime = String.format(
                            Locale.US,
                            "%02d:%02d",
                            profile.reminderHour,
                            profile.reminderMinute
                        )
                        Text(
                            text = if (profile.reminderEnabled) {
                                "Aktif setiap hari pukul $formattedTime"
                            } else {
                                "Ingatkan saat ada kartu jatuh tempo"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = Slate500
                        )
                    }

                    Switch(
                        checked = profile.reminderEnabled,
                        onCheckedChange = { wantEnabled ->
                            if (wantEnabled) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !FsrsReminderScheduler.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    permissionDeniedNote = false
                                    onSetReminder(true, null, null)
                                }
                            } else {
                                permissionDeniedNote = false
                                onSetReminder(false, null, null)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Paper50,
                            checkedTrackColor = Onyx800,
                            uncheckedThumbColor = Paper50,
                            uncheckedTrackColor = Slate300
                        )
                    )
                }

                if (permissionDeniedNote) {
                    Text(
                        text = "Izin notifikasi belum diberikan. Aktifkan di Pengaturan perangkat agar pengingat FSRS-6 bisa muncul.",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = PopCoral,
                        lineHeight = 16.sp
                    )
                }

                if (profile.reminderEnabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        reminderTimePresets.forEach { (h, m) ->
                            val selected = profile.reminderHour == h && profile.reminderMinute == m
                            val label = String.format(Locale.US, "%02d:%02d", h, m)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) Onyx800 else Paper100, CircleShape)
                                    .border(1.dp, if (selected) Onyx800 else Slate200, CircleShape)
                                    .clickable { onSetReminder(true, h, m) }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (selected) Paper50 else Slate500
                                )
                            }
                        }
                    }

                    Text(
                        text = "Kirim notifikasi tes",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800,
                        modifier = Modifier
                            .background(Volt500.copy(alpha = 0.4f), CircleShape)
                            .clickable(onClick = onSendTestNotification)
                            .padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(color = Paper200)

            // Reset Progress Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showResetDialog = true }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Reset Semua Progres",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PopCoral
                    )
                    Text(
                        text = "Kembalikan XP, streak, jadwal FSRS-6 & tulisan 3/3 ke awal",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Slate500
                    )
                }
            }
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
            StatColumn(value = "${profile.xp}", label = "Total XP", modifier = Modifier.weight(1f))
            StatColumn(value = "${profile.streakDays} Hari", label = "Streak", modifier = Modifier.weight(1f))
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
                                    .background(calmHeatmapColor(metric.accuracyPct, metric.attempts), RoundedCornerShape(14.dp))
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

    // Edit Profile Name Dialog
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = Paper50,
            title = {
                Text("Edit Nama Profil", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Onyx800)
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Paper100, RoundedCornerShape(12.dp))
                        .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    BasicTextField(
                        value = draftName,
                        onValueChange = { draftName = it },
                        singleLine = true,
                        textStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Onyx800),
                        cursorBrush = SolidColor(Onyx800),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateDisplayName(draftName)
                        showEditNameDialog = false
                    }
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold, color = Onyx800)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Batal", color = Slate500)
                }
            }
        )
    }

    // Reset Progress Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = Paper50,
            title = {
                Text("Reset Semua Progres?", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Onyx800)
            },
            text = {
                Text(
                    text = "XP akan kembali ke 0, streak ke 0, semua jadwal FSRS-6 & progres menulis 3/3 akan dimulai ulang dari awal. Nama profilmu tetap disimpan.",
                    fontSize = 13.sp,
                    color = Slate500,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAllProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("Reset", fontWeight = FontWeight.Bold, color = PopCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Batal", color = Slate500)
                }
            }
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

private fun calmHeatmapColor(pct: Int, attempts: Int): Color {
    if (attempts == 0) return Paper100
    return when {
        pct >= 85 -> Volt500.copy(alpha = 0.32f)
        pct >= 75 -> Paper100
        else -> PopCoral.copy(alpha = 0.14f)
    }
}
