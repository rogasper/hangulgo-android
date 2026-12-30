package com.hangulgo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.fsrs.FSRS6Scheduler
import com.hangulgo.app.core.fsrs.FSRSSnapshot
import com.hangulgo.app.core.fsrs.ReviewRating
import com.hangulgo.app.core.hangul.HangulEngine
import com.hangulgo.app.core.hangul.HangulSpecAnalyzer
import com.hangulgo.app.data.seed.SeedLoader
import com.hangulgo.app.ui.components.MascotBatchimStack
import com.hangulgo.app.ui.components.MascotSpecChip
import com.hangulgo.app.ui.components.MascotSyllableBot
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.HangulgoTheme
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PeekableRomanizationText
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopSky
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.theme.neoStickerPill

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HangulgoTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = Paper100
                ) { innerPadding ->
                    HangulgoSetupScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun HangulgoSetupScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val seedResult = remember(context) {
        runCatching { SeedLoader.loadFromAssets(context) }
    }
    val sampleSyllable = remember {
        HangulEngine.assembleSyllable(initial = "ㅎ", vowel = "ㅗ", batchim = "ㄱ")
    }
    val fsrsPreview = remember {
        val scheduler = FSRS6Scheduler()
        scheduler.previewIntervals(FSRSSnapshot.Initial)
    }
    val specCoverage = remember {
        HangulSpecAnalyzer.analyzeCoverage(
            text = "POST /v1/송금: 잔액을 확인함",
            knownHangulWords = setOf("송금", "잔액", "확인")
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Paper100)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Volt500, shadow = NeoShadowSize.LARGE)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HangulGoIcon(kind = HangulGoIconKind.BOLT, size = 22.dp, tint = Onyx800)
                Text(
                    text = "한글GO!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800
                )
            }
            Text(
                text = "Phase 2 Ready — Step A1 & A2",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Onyx800
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(label = "FSRS-6", fill = Paper50, icon = HangulGoIconKind.LAYERS)
                StatusPill(label = "20 Ikon", fill = PopSky, icon = HangulGoIconKind.SPARKLES)
                StatusPill(label = "Room DB", fill = PopViolet, icon = HangulGoIconKind.CHECK, contentColor = Paper50)
            }
        }

        // Original Brand Mascots card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, shadow = NeoShadowSize.REGULAR)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "MASKOT ORISINAL HANGULGO",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PopViolet
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MascotBatchimStack(size = 64.dp)
                    Text("Batchim", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Onyx800)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MascotSyllableBot(size = 72.dp)
                    Text("SyllableBot", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Onyx800)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    MascotSpecChip(size = 64.dp)
                    Text("SpecChip", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Onyx800)
                }
            }
        }

        // Seed Contract Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Onyx800, cornerRadius = 20.dp, shadow = NeoShadowSize.REGULAR)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            seedResult.fold(
                onSuccess = { payload ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HangulGoIcon(kind = HangulGoIconKind.BOOK_CODE, size = 16.dp, tint = Volt400)
                        Text(
                            text = "SEED CONTRACT v${payload.schemaVersion}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Volt400
                        )
                    }
                    Text(
                        text = "${payload.cards.size} FinTech Cards · ${payload.specSentences.size} Spec Sentences · ${payload.minimalPairDrills.size} HVPT Drills",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Paper50
                    )
                    Text(
                        text = "Spec Coverage Check: ${specCoverage.coveragePct}% (${specCoverage.knownTokens.size}/${specCoverage.totalTokens})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PopSky
                    )
                },
                onFailure = { error ->
                    Text(
                        text = "Seed error: ${error.localizedMessage ?: "Unknown"}",
                        fontSize = 13.sp,
                        color = PopCoral
                    )
                }
            )
        }

        // Engine & Romanization Peek Check
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.REGULAR)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "HangulEngine & FSRS-6",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PopViolet
                )
                Text(
                    text = "ㅎ + ㅗ + ㄱ -> $sampleSyllable · Good: ${fsrsPreview[ReviewRating.GOOD]}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
                PeekableRomanizationText(
                    text = "Tap untuk intip: hok",
                    noRomanizationActive = true
                )
            }
            Box(
                modifier = Modifier
                    .background(Volt500, RoundedCornerShape(14.dp))
                    .border(2.dp, Onyx800, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = sampleSyllable,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800
                )
            }
        }

        // Icon Row Sample
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 20.dp, shadow = NeoShadowSize.SMALL)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(
                HangulGoIconKind.HOME,
                HangulGoIconKind.BLOCKS,
                HangulGoIconKind.BOOK_CODE,
                HangulGoIconKind.USER_CHART,
                HangulGoIconKind.FLAME,
                HangulGoIconKind.SPEAKER,
                HangulGoIconKind.TURTLE,
                HangulGoIconKind.SNOWFLAKE
            ).forEach { kind ->
                HangulGoIcon(
                    kind = kind,
                    size = 18.dp,
                    tint = if (kind == HangulGoIconKind.FLAME) PopCoral else Onyx800
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun StatusPill(
    label: String,
    fill: androidx.compose.ui.graphics.Color,
    icon: HangulGoIconKind,
    contentColor: androidx.compose.ui.graphics.Color = Onyx800
) {
    Row(
        modifier = Modifier
            .neoStickerPill(fill = fill, borderWidth = 1.5.dp, shadow = NeoShadowSize.SMALL)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HangulGoIcon(kind = icon, size = 12.dp, tint = contentColor)
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = contentColor
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HangulgoSetupPreview() {
    HangulgoTheme {
        HangulgoSetupScreen()
    }
}
