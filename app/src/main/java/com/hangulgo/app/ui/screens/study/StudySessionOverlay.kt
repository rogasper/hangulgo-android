package com.hangulgo.app.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.local.WritingProgressEntity
import com.hangulgo.app.data.seed.SeedPayload
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper200
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate500

private val studyModes = listOf(
    1 to "Blok",
    2 to "HVPT",
    3 to "Spec",
    4 to "Dikte"
)

@Composable
fun StudySessionOverlay(
    activeMode: Int,
    payload: SeedPayload?,
    writingProgress: Map<String, WritingProgressEntity>,
    xp: Int,
    isSpeaking: Boolean,
    noRomanizationActive: Boolean,
    onSelectMode: (Int) -> Unit,
    onClose: () -> Unit,
    onToggleNoRomanization: () -> Unit,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onEarnXp: (Int) -> Unit,
    onRecordMastery: (glyph: String, isCorrect: Boolean) -> Unit,
    onRecordWritingStep: (glyph: String) -> Unit,
    onResetWritingGlyph: (glyph: String) -> Unit,
    onReviewWordWithFsrs: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
    ) {
        // Calm White Top Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper50)
                .statusBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(Paper100, CircleShape)
                        .clickable(onClick = onClose),
                    contentAlignment = Alignment.Center
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.CLOSE, size = 15.dp, tint = Onyx800)
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Mode $activeMode dari 4",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Onyx800
                        )
                        Text(
                            text = "$xp XP",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Slate500
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape)
                            .background(Paper200)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(activeMode.coerceIn(1, 4) / 4f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(Onyx800)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .background(
                            if (noRomanizationActive) PopCoral.copy(alpha = 0.12f) else Paper100,
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (noRomanizationActive) PopCoral.copy(alpha = 0.4f) else Slate200,
                            CircleShape
                        )
                        .clickable(onClick = onToggleNoRomanization)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    HangulGoIcon(
                        kind = if (noRomanizationActive) HangulGoIconKind.EYE_OFF else HangulGoIconKind.EYE,
                        size = 12.dp,
                        tint = if (noRomanizationActive) PopCoral else Slate500
                    )
                    Text(
                        text = if (noRomanizationActive) "Buta" else "Latin",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (noRomanizationActive) PopCoral else Onyx800,
                        maxLines = 1
                    )
                }
            }

            // Quiet Segmented Mode Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Paper100, CircleShape)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                studyModes.forEach { (index, shortTitle) ->
                    val active = activeMode == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (active) Onyx800 else Color.Transparent, CircleShape)
                            .clickable { onSelectMode(index) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = shortTitle,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) Paper50 else Slate500,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = Slate200)

        // Active Study Mode Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            when (activeMode) {
                1 -> StudyMode1Syllable(
                    isSpeaking = isSpeaking,
                    soundShiftCards = payload?.soundShiftCards.orEmpty(),
                    writingProgress = writingProgress,
                    noRomanizationActive = noRomanizationActive,
                    onSpeak = onSpeak,
                    onEarnXp = onEarnXp,
                    onRecordMastery = onRecordMastery,
                    onRecordWritingStep = onRecordWritingStep,
                    onResetWritingGlyph = onResetWritingGlyph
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
