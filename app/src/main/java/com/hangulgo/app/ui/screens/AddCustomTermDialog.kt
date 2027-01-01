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
import com.hangulgo.app.ui.theme.Slate300
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.theme.neoStickerPill
import com.hangulgo.app.ui.viewmodel.CustomTermDraft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddCustomTermDialog(
    domains: List<DomainSeed>,
    knownHangulWords: Set<String>,
    onSaveTerm: (CustomTermDraft) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: + Istilah Baru, 1: Import Spec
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
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Volt500)
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "GLOSSARY & SPEC IMPORTER",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800.copy(alpha = 0.75f)
                    )
                    Text(
                        text = "Tambah Istilah / Cek Spec",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Onyx800
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Onyx800, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CLOSE, size = 15.dp, tint = Paper50)
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(Onyx800)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Segmented tab bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Paper200, CircleShape)
                        .border(1.5.dp, Onyx800, CircleShape)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DialogTabPill(
                        title = "+ Istilah Baru",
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
                            .neoStickerCard(fill = Paper50, cornerRadius = 22.dp)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        NeoFormField(
                            title = "HANGUL (WAJIB)",
                            placeholder = "Contoh: 환급액",
                            value = hangul,
                            onValueChange = { hangul = it }
                        )
                        NeoFormField(
                            title = "ARTI INDONESIA (WAJIB)",
                            placeholder = "Contoh: Nominal pengembalian dana",
                            value = meaningId,
                            onValueChange = { meaningId = it }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            NeoFormField(
                                title = "ROMANISASI",
                                placeholder = "Opsional",
                                value = romanization,
                                onValueChange = { romanization = it },
                                modifier = Modifier.weight(1f)
                            )
                            NeoFormField(
                                title = "TERUCAP",
                                placeholder = "Default = Hangul",
                                value = spokenHangul,
                                onValueChange = { spokenHangul = it },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Domain block selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "DOMAIN BLOCK",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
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
                                            .neoStickerPill(
                                                fill = if (active) Volt500 else Paper50,
                                                borderColor = Onyx800,
                                                borderWidth = 2.dp,
                                                shadow = null
                                            )
                                            .clickable { selectedDomainTag = domain.tagKey }
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = domain.chipLabel,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Onyx800
                                        )
                                    }
                                }
                            }
                        }

                        // Auto batchim preview
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Onyx800, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "ANALISIS BATCHIM OTOMATIS",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Volt400
                            )
                            Text(
                                text = breakdown,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Paper50
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Masukkan ke antrean FSRS-6",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Onyx800
                            )
                            Switch(
                                checked = addToSrsDeck,
                                onCheckedChange = { addToSrsDeck = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Volt500,
                                    checkedTrackColor = Onyx800,
                                    uncheckedThumbColor = Paper50,
                                    uncheckedTrackColor = Slate300
                                )
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .neoStickerPill(
                                    fill = if (canSave) Volt500 else Paper200,
                                    borderColor = if (canSave) Onyx800 else Slate300,
                                    borderWidth = 2.dp,
                                    shadow = if (canSave) NeoShadowSize.SMALL else null
                                )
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
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Simpan ke Glossary",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black,
                                color = if (canSave) Onyx800 else Slate400
                            )
                        }
                    }
                } else {
                    // Tab 1: Import Spec & Lexical Coverage Meter
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .neoStickerCard(fill = Paper50, cornerRadius = 22.dp)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "TEMPEL TEKS SPEC KOREA",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate500
                            )
                            Box(
                                modifier = Modifier
                                    .background(Volt500, CircleShape)
                                    .border(1.dp, Onyx800, CircleShape)
                                    .clickable {
                                        specInput = "송금 요청 시 계좌 잔액과 한도를 확인함. 중복 요청은 오류로 반환됨."
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Contoh Spec",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Onyx800
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 110.dp)
                                .background(Paper100, RoundedCornerShape(14.dp))
                                .border(2.dp, Onyx800, RoundedCornerShape(14.dp))
                                .padding(12.dp)
                        ) {
                            if (specInput.isEmpty()) {
                                Text(
                                    text = "Tempel teks API spec atau dokumen teknis Korea di sini...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Slate400
                                )
                            }
                            BasicTextField(
                                value = specInput,
                                onValueChange = { specInput = it },
                                textStyle = TextStyle(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Onyx800,
                                    lineHeight = 19.sp
                                ),
                                cursorBrush = SolidColor(Onyx800),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Coverage Meter Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Onyx800, RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "LEXICAL COVERAGE METER",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Volt400
                                )
                                Text(
                                    text = "${coverageReport.coveragePct}% (Target 95%–98%)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Paper50
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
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
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                                color = Slate300
                            )
                        }

                        if (coverageReport.unknownTokens.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "KATA BELUM DIKENAL (KETUK UNTUK TAMBAH)",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = PopCoral
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    coverageReport.unknownTokens.forEach { token ->
                                        Box(
                                            modifier = Modifier
                                                .background(PopCoral, CircleShape)
                                                .border(1.5.dp, Onyx800, CircleShape)
                                                .clickable {
                                                    hangul = HangulSpecAnalyzer.normalizeToken(token)
                                                    selectedTab = 0
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "+ $token",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Paper50
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (coverageReport.knownTokens.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "SUDAH DIKENAL",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Slate500
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    coverageReport.knownTokens.forEach { token ->
                                        Box(
                                            modifier = Modifier
                                                .background(Volt400, CircleShape)
                                                .border(1.dp, Onyx800, CircleShape)
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = token,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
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
            .background(if (active) Onyx800 else Color.Transparent, CircleShape)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (active) Volt400 else Onyx800
        )
    }
}

@Composable
private fun NeoFormField(
    title: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Slate500
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper100, RoundedCornerShape(12.dp))
                .border(1.5.dp, Onyx800, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate400
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Onyx800
                ),
                cursorBrush = SolidColor(Onyx800),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
