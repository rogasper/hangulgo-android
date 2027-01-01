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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard

private data class CurriculumModuleItem(
    val mode: Int,
    val tag: String,
    val title: String,
    val description: String,
    val accentFill: Color,
    val accentText: Color
)

private val curriculumModules = listOf(
    CurriculumModuleItem(
        mode = 1,
        tag = "INTERLEAVED · g = 0.67",
        title = "Perakit Suku Kata & Retrieval Batchim",
        description = "Merakit C+V+Batchim dengan blueprint geometris serta tes aktif pergeseran bunyi liaison.",
        accentFill = Volt500,
        accentText = Onyx800
    ),
    CurriculumModuleItem(
        mode = 2,
        tag = "HVPT · g = 0.94",
        title = "Multi-Voice Minimal Pair Ear Drill",
        description = "Latihan persepsi 4 profil suara dengan kartu aturan artikulasi fonetik eksplisit.",
        accentFill = PopViolet,
        accentText = Paper50
    ),
    CurriculumModuleItem(
        mode = 3,
        tag = "SCAFFOLDING FADING",
        title = "Spec Deconstructor (Worked -> Cloze)",
        description = "Transisi bertahap dari contoh kode warna ke soal isian partikel dengan meter cakupan 95%+.",
        accentFill = PopSky,
        accentText = Onyx800
    ),
    CurriculumModuleItem(
        mode = 4,
        tag = "BLOCKED DOMAIN DECKS",
        title = "Dikte & Susun Blok per Topik Kerja",
        description = "Kosakata dikelompokkan per sub-domain (Remittance, Ledger, API) untuk mencegah interferensi.",
        accentFill = PopCoral,
        accentText = Paper50
    )
)

@Composable
fun ModulScreen(
    onOpenStudy: (Int) -> Unit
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
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(Onyx800, CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "EVIDENCE-BASED CURRICULUM",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Volt400
                )
            }
            Text(
                text = "4 Modul Latihan Berbasis Riset",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Onyx800
            )
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            curriculumModules.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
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
                                .background(item.accentFill, CircleShape)
                                .border(1.dp, Onyx800, CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = item.tag,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = item.accentText
                            )
                        }

                        Row(
                            modifier = Modifier
                                .background(Onyx800, CircleShape)
                                .clickable{ onOpenStudy(item.mode) }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Mulai",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Volt400
                            )
                            HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 12.dp, tint = Volt400)
                        }
                    }

                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )

                    Text(
                        text = item.description,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate500,
                        lineHeight = 17.sp
                    )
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