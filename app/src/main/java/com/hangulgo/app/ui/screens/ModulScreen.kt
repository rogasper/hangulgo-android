package com.hangulgo.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard

private data class CurriculumModuleItem(
    val mode: Int,
    val tag: String,
    val title: String,
    val description: String,
    val accentTint: Color,
    val accentText: Color
)

private val curriculumModules = listOf(
    CurriculumModuleItem(
        mode = 1,
        tag = "Mode 1 · Interleaved",
        title = "Perakit Suku Kata & Batchim",
        description = "Merakit C+V+Batchim dengan blueprint geometris serta tes aktif pergeseran bunyi liaison.",
        accentTint = Volt500.copy(alpha = 0.35f),
        accentText = Onyx800
    ),
    CurriculumModuleItem(
        mode = 2,
        tag = "Mode 2 · HVPT Audio",
        title = "Minimal Pair Ear Drill",
        description = "Latihan persepsi 4 profil suara dengan kartu aturan artikulasi fonetik eksplisit.",
        accentTint = PopViolet.copy(alpha = 0.12f),
        accentText = PopViolet
    ),
    CurriculumModuleItem(
        mode = 3,
        tag = "Mode 3 · Scaffolding Fading",
        title = "Spec Deconstructor",
        description = "Transisi bertahap dari contoh kode warna ke soal isian partikel dengan cakupan 95%+.",
        accentTint = PopSky.copy(alpha = 0.14f),
        accentText = Onyx800
    ),
    CurriculumModuleItem(
        mode = 4,
        tag = "Mode 4 · Blocked Domain",
        title = "Dikte & Susun Blok Kerja",
        description = "Kosakata dikelompokkan per sub-domain (Remittance, Ledger, API) agar tidak tertukar.",
        accentTint = PopCoral.copy(alpha = 0.12f),
        accentText = PopCoral
    )
)

@Composable
fun ModulScreen(
    onOpenStudy: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Modul Latihan",
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Onyx800,
                letterSpacing = (-0.4).sp
            )
            Text(
                text = "Pilih satu fokus latihan sesuai target belajarmu",
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                color = Slate500
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            curriculumModules.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                        .clickable { onOpenStudy(item.mode) }
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(item.accentTint, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = item.tag,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = item.accentText
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Paper100, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 14.dp, tint = Onyx800)
                        }
                    }

                    Text(
                        text = item.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )

                    Text(
                        text = item.description,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Slate500,
                        lineHeight = 18.sp
                    )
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
