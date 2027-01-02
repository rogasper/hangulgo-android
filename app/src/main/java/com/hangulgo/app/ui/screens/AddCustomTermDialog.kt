package com.hangulgo.app.ui.screens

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hangulgo.app.core.hangul.HangulSpecAnalyzer
import com.hangulgo.app.data.seed.DomainSeed
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.viewmodel.CustomTermDraft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomTermDialog(
    domains: List<DomainSeed>,
    knownHangulWords: Set<String>,
    onSaveTerm: (CustomTermDraft) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var hangul by remember { mutableStateOf("") }
    var meaningId by remember { mutableStateOf("") }
    var romanization by remember { mutableStateOf("") }
    var spokenHangul by remember { mutableStateOf("") }
    var selectedDomainTag by remember { mutableStateOf("송금") }
    var addToSrsDeck by remember { mutableStateOf(true) }
    var specInput by remember { mutableStateOf("") }

    val activeDomain = domains.firstOrNull { it.tagKey == selectedDomainTag } ?: domains.firstOrNull()
    val canSave = hangul.trim().isNotEmpty() && meaningId.trim().isNotEmpty()
    val coverageReport = remember(specInput, knownHangulWords) {
        HangulSpecAnalyzer.analyzeCoverage(text = specInput, knownHangulWords = knownHangulWords)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Paper100)
                .navigationBarsPadding()
        ) {
            // Calm White Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Paper50)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Tambah Istilah / Cek Spec",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                    Text(
                        text = "Perkaya glossary atau analisis teks spec Korea",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = Slate500
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Paper100, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CLOSE, size = 15.dp, tint = Onyx800)
                }
            }
            HorizontalDivider(color = Slate200)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Clean segmented tab bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Paper200, CircleShape)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DialogTabPill(
                        title = "Istilah Baru",
                        active = selectedTab == 0,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 0 }
                    )
                    DialogTabPill(
                        title = "Import Spec",
                        active = selectedTab == 1,
                        modifier = Modifier.weight(1f),
                        onClick = { selectedTab = 1 }
                    )
                }

                if (selectedTab == 0) {
                    val trimmedHangul = hangul.trim()
                    val breakdown = HangulSpecAnalyzer.autoBatchimBreakdown(trimmedHangul)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CalmFormField(
                            title = "Hangul (wajib)",
                            placeholder = "Contoh: 환급액",
                            value = hangul,
                            onValueChange = { hangul = it }
                        )
                        CalmFormField(
                            title = "Arti Indonesia (wajib)",
                            placeholder = "Contoh: Nominal pengembalian dana",
                            value = meaningId,
                            onValueChange = { meaningId = it }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CalmFormField(
                                title = "Romanisasi",
                                placeholder = "Opsional",
                                value = romanization,
                                onValueChange = { romanization = it },
                                modifier = Modifier.weight(1f)
                            )
                            CalmFormField(
                                title = "Terucap",
                                placeholder = "Default = Hangul",
                                value = spokenHangul,
                                onValueChange = { spokenHangul = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Domain",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate500
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                domains.forEach { domain ->
                                    val active = selectedDomainTag == domain.tagKey
                                    Box(
                                        modifier = Modifier
                                            .background(if (active) Onyx800 else Paper100, CircleShape)
                                            .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
                                            .clickable { selectedDomainTag = domain.tagKey }
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = domain.chipLabel.removePrefix("#"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (active) Paper50 else Slate500
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Paper100, RoundedCornerShape(14.dp))
                                .border(1.dp, Slate200, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Analisis Batchim Otomatis",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate500
                            )
                            Text(
                                text = breakdown,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Onyx800
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Masukkan ke antrean FSRS-6",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Onyx800
                            )
                            Switch(
                                checked = addToSrsDeck,
                                onCheckedChange = { addToSrsDeck = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Paper50,
                                    checkedTrackColor = Onyx800,
                                    uncheckedThumbColor = Paper50,
                                    uncheckedTrackColor = Slate300
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (canSave) Volt500 else Paper200, CircleShape)
                                .clickable(enabled = canSave) {
                                    val cleanHangul = hangul.trim()
                                    val cleanMeaning = meaningId.trim()
                                    val cleanRom = romanization.trim()
                                    val cleanSpoken = spokenHangul.trim()
                                    onSaveTerm(
                                        CustomTermDraft(
                                            hangul = cleanHangul,
                                            spokenHangul = if (cleanSpoken.isEmpty()) cleanHangul else cleanSpoken,
                                            romanization = if (cleanRom.isEmpty()) cleanHangul else cleanRom,
                                            meaningId = cleanMeaning,
                                            domain = activeDomain?.id ?: "remittance_core",
                                            tagKey = activeDomain?.tagKey ?: "송금",
                                            batchimBreakdown = HangulSpecAnalyzer.autoBatchimBreakdown(cleanHangul),
                                            addToSrsDeck = addToSrsDeck
                                        )
                                    )
                                }
                                .padding(vertical = 13.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Simpan ke Glossary",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (canSave) Onyx800 else Slate400
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tempel teks spec Korea",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Onyx800
                            )
                            Text(
                                text = "Isi contoh",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate500,
                                modifier = Modifier
                                    .background(Paper100, CircleShape)
                                    .border(1.dp, Slate200, CircleShape)
                                    .clickable {
                                        specInput = "송금 요청 시 계좌 잔액과 한도를 확인함. 중복 요청은 오류로 반환됨."
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 110.dp)
                                .background(Paper100, RoundedCornerShape(14.dp))
                                .border(1.dp, Slate200, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            if (specInput.isEmpty()) {
                                Text(
                                    text = "Tempel teks API spec atau dokumen teknis Korea di sini...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = Slate400
                                )
                            }
                            BasicTextField(
                                value = specInput,
                                onValueChange = { specInput = it },
                                textStyle = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Onyx800,
                                    lineHeight = 20.sp
                                ),
                                cursorBrush = SolidColor(Onyx800),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Onyx800, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Lexical Coverage",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Slate300
                                )
                                Text(
                                    text = "${coverageReport.coveragePct}%",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (coverageReport.coveragePct >= 95) Volt400 else Paper50
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(Paper50.copy(alpha = 0.15f))
                            ) {
                                val fraction = (coverageReport.coveragePct / 100f).coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(if (coverageReport.coveragePct >= 95) Volt500 else PopCoral)
                                )
                            }

                            Text(
                                text = "${coverageReport.knownTokens.size} dikenal · ${coverageReport.unknownTokens.size} belum ada di Glossary",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Normal,
                                color = Slate300
                            )
                        }

                        if (coverageReport.unknownTokens.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Belum dikenal (ketuk untuk tambah)",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PopCoral
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    coverageReport.unknownTokens.forEach { token ->
                                        Box(
                                            modifier = Modifier
                                                .background(PopCoral.copy(alpha = 0.12f), CircleShape)
                                                .border(1.dp, PopCoral.copy(alpha = 0.35f), CircleShape)
                                                .clickable {
                                                    hangul = HangulSpecAnalyzer.normalizeToken(token)
                                                    selectedTab = 0
                                                }
                                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "+ $token",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = PopCoral
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (coverageReport.knownTokens.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Sudah dikenal",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Slate500
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    coverageReport.knownTokens.forEach { token ->
                                        Box(
                                            modifier = Modifier
                                                .background(Volt500.copy(alpha = 0.35f), CircleShape)
                                                .padding(horizontal = 11.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = token,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Onyx800
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DialogTabPill(
    title: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(if (active) Paper50 else Color.Transparent, CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) Onyx800 else Slate500
        )
    }
}

@Composable
private fun CalmFormField(
    title: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Slate500
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper100, RoundedCornerShape(12.dp))
                .border(1.dp, Slate200, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate400
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Onyx800
                ),
                cursorBrush = SolidColor(Onyx800),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
