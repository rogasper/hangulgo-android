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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.hangul.HangulEngine
import com.hangulgo.app.data.seed.SeedLoader
import com.hangulgo.app.ui.theme.HangulgoTheme
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Paper100)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Volt500)
                .border(2.dp, Onyx800, RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "한글GO!",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800
                )
                Text(
                    text = "Android Setup Ready (Phase 1)",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Onyx800)
                .border(2.dp, Onyx800, RoundedCornerShape(20.dp))
                .padding(18.dp)
        ) {
            seedResult.fold(
                onSuccess = { payload ->
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "SEED CONTRACT v${payload.schemaVersion}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Volt400
                        )
                        Text(
                            text = "${payload.cards.size} FinTech Cards · ${payload.specSentences.size} Spec Sentences · ${payload.minimalPairDrills.size} HVPT Drills",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Paper50
                        )
                    }
                },
                onFailure = { error ->
                    Text(
                        text = "Seed error: ${error.localizedMessage ?: "Unknown"}",
                        fontSize = 13.sp,
                        color = Paper50
                    )
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Paper50)
                .border(2.dp, Onyx800, RoundedCornerShape(20.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "HangulEngine Unicode Check",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = PopViolet
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ㅎ + ㅗ + ㄱ -> $sampleSyllable",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .background(Volt500)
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
    }
}

@Preview(showBackground = true)
@Composable
fun HangulgoSetupPreview() {
    HangulgoTheme {
        HangulgoSetupScreen()
    }
}
