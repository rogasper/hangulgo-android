package com.hangulgo.app.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.seed.SeedPayload
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerPill

private val studyModes = listOf(
    1 to "1. Blok & Batchim",
    2 to "2. HVPT Ear",
    3 to "3. Spec Fading",
    4 to "4. Dikte Blok"
)

@Composable
fun StudySessionOverlay(
    activeMode: Int,
    payload: SeedPayload?,
    xp: Int,
    isSpeaking: Boolean,
    noRomanizationActive: Boolean,
    onSelectMode: (Int) -> Unit,
    onClose: () -> Unit,
    onToggleNoRomanization: () -> Unit,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onEarnXp: (Int) -> Unit,
    onRecordMastery: (glyph: String, isCorrect: Boolean) -> Unit,
    onReviewWordWithFsrs: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
    ) {
        // Top Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Volt500)
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Onyx800, CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CLOSE, size = 15.dp, tint = Paper50)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SESI BELAJAR · FSRS-6",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Onyx800
                        )
                        Text(
                            text = "Mode $activeMode/4 · $xp XP",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Onyx800
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(Onyx800.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((activeMode.coerceIn(1, 4) / 4f))
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Onyx800)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .neoStickerPill(
                            fill = if (noRomanizationActive) PopCoral else Paper50,
                            borderColor = Onyx800,
                            borderWidth = 2.dp,
                            shadow = null
                        )
                        .clickable(onClick = onToggleNoRomanization)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HangulGoIcon(
                        kind = if (noRomanizationActive) HangulGoIconKind.EYE_OFF else HangulGoIconKind.EYE,
                        size = 12.dp,
                        tint = if (noRomanizationActive) Paper50 else Onyx800
                    )
                    Text(
                        text = if (noRomanizationActive) "Buta Latin" else "Latin",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (noRomanizationActive) Paper50 else Onyx800,
                        maxLines = 1
                    )
                }
            }

            // Mode Switcher Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                studyModes.forEach { (index, shortTitle) ->
                    val active = activeMode == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .neoStickerPill(
                                fill = if (active) Onyx800 else Paper50.copy(alpha = 0.92f),
                                borderColor = Onyx800,
                                borderWidth = 2.dp,
                                shadow = if (active) NeoShadowSize.SMALL else null
                            )
                            .clickable { onSelectMode(index) }
                            .padding(horizontal = 4.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shortTitle,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) Volt400 else Onyx800,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Onyx800)
        )

        // Active Study Mode Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            when (activeMode) {
                1 -> StudyMode1Syllable(
                    isSpeaking = isSpeaking,
                    soundShiftCards = payload?.soundShiftCards.orEmpty(),
                    noRomanizationActive = noRomanizationActive,
                    onSpeak = onSpeak,
                    onEarnXp = onEarnXp,
                    onRecordMastery = onRecordMastery
                )

                2 -> StudyMode2EarDrill(
                    isSpeaking = isSpeaking,
                    profiles = payload?.hvptProfiles.orEmpty(),
                    drills = payload?.minimalPairDrills.orEmpty(),
                    noRomanizationActive = noRomanizationActive,
                    onSpeak = onSpeak,
                    onEarnXp = onEarnXp
                )

                3 -> StudyMode3SpecDeconstructor(
                    specs = payload?.specSentences.orEmpty(),
                    noRomanizationActive = noRomanizationActive,
                    onSpeak = onSpeak,
                    onEarnXp = onEarnXp
                )

                else -> StudyMode4Dictation(
                    items = payload?.dictationItems.orEmpty(),
                    onSpeak = onSpeak,
                    onEarnXp = onEarnXp,
                    onReviewWordWithFsrs = onReviewWordWithFsrs
                )
            }

            Spacer(
                modifier = Modifier
                    .height(28.dp)
                    .navigationBarsPadding()
            )
        }
    }
}
