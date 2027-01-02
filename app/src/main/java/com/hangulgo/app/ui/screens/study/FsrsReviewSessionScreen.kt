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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.core.fsrs.FSRS6Scheduler
import com.hangulgo.app.core.fsrs.FSRSState
import com.hangulgo.app.core.fsrs.ReviewRating
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.ui.components.MascotBatchimStack
import com.hangulgo.app.ui.components.MascotSyllableBot
import com.hangulgo.app.ui.icons.AnimatedWaveformIcon
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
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

@Composable
fun FsrsReviewSessionScreen(
    dueCards: List<VocabCardEntity>,
    allCards: List<VocabCardEntity>,
    scheduler: FSRS6Scheduler,
    freezeNewCards: Boolean,
    xp: Int,
    isSpeaking: Boolean,
    noRomanizationActive: Boolean,
    onToggleNoRomanization: () -> Unit,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onRateCard: (VocabCardEntity, ReviewRating) -> Unit,
    onOpenStudyMode: () -> Unit,
    onClose: () -> Unit
) {
    var queueIds by remember { mutableStateOf<List<String>>(emptyList()) }
    var initialTotal by remember { mutableIntStateOf(0) }
    var isAnswerRevealed by remember { mutableStateOf(false) }
    var reviewedCount by remember { mutableIntStateOf(0) }
    var earnedXp by remember { mutableIntStateOf(0) }
    var didInitialize by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!didInitialize) {
            didInitialize = true
            val ids = dueCards.map { it.cardId }
            queueIds = ids
            initialTotal = ids.size
        }
    }

    val currentCard = queueIds.firstOrNull()?.let { nextId ->
        allCards.firstOrNull { it.cardId == nextId }
    }
    val progressFraction = if (initialTotal > 0) {
        ((initialTotal - queueIds.size).coerceAtLeast(0).toFloat() / initialTotal.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    fun handleRating(card: VocabCardEntity, rating: ReviewRating) {
        onRateCard(card, rating)
        reviewedCount += 1
        earnedXp += 15
        if (queueIds.isNotEmpty()) {
            val currentId = queueIds.first()
            val rest = queueIds.drop(1)
            queueIds = if (rating == ReviewRating.AGAIN) rest + currentId else rest
        }
        isAnswerRevealed = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
    ) {
        // Calm White Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Paper50)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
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
                        text = "Ulasan FSRS-6",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800
                    )
                    Text(
                        text = "Sisa ${queueIds.size} · $xp XP",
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
                            .fillMaxWidth(progressFraction)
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
        HorizontalDivider(color = Slate200)

        // Content Body
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            when {
                initialTotal == 0 -> EmptyOrFrozenReviewState(
                    freezeNewCards = freezeNewCards,
                    onOpenStudyMode = onOpenStudyMode
                )

                currentCard != null -> ActiveReviewCard(
                    card = currentCard,
                    scheduler = scheduler,
                    isSpeaking = isSpeaking,
                    isAnswerRevealed = isAnswerRevealed,
                    noRomanizationActive = noRomanizationActive,
                    onSpeak = onSpeak,
                    onRevealAnswer = { isAnswerRevealed = true },
                    onRate = { rating -> handleRating(currentCard, rating) }
                )

                else -> CompletedReviewState(
                    reviewedCount = reviewedCount,
                    earnedXp = earnedXp,
                    onClose = onClose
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

@Composable
private fun ActiveReviewCard(
    card: VocabCardEntity,
    scheduler: FSRS6Scheduler,
    isSpeaking: Boolean,
    isAnswerRevealed: Boolean,
    noRomanizationActive: Boolean,
    onSpeak: (text: String, rate: Float, pitch: Float, voiceIndex: Int) -> Unit,
    onRevealAnswer: () -> Unit,
    onRate: (ReviewRating) -> Unit
) {
    val previews = remember(card.cardId, card.reps, card.stability, card.stateRaw) {
        scheduler.previewIntervals(card.toFsrsSnapshot())
    }

    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
        // Spacious Calm Flashcard
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 24.dp, shadow = NeoShadowSize.REGULAR)
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#${card.tagKey}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Slate500,
                    modifier = Modifier
                        .background(Paper100, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )

                Text(
                    text = card.stateRaw,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace,
                    color = stateBadgeTextColor(card.stateRaw),
                    modifier = Modifier
                        .background(stateBadgeFillColor(card.stateRaw), CircleShape)
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 12.dp)
            ) {
                Text(
                    text = card.hangul,
                    fontSize = 52.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800
                )
                Text(
                    text = "Ingat pelafalan dan artinya sebelum membuka jawaban",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate500,
                    textAlign = TextAlign.Center
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .background(Paper100, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .clickable { onSpeak(card.hangul, 0.95f, 1.0f, 0) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isSpeaking) {
                        AnimatedWaveformIcon(isAnimating = true, size = 14.dp, color = Onyx800)
                    } else {
                        HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
                    }
                    Text(
                        text = "Putar 1.0x",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800
                    )
                }

                Row(
                    modifier = Modifier
                        .background(Paper100, CircleShape)
                        .border(1.dp, Slate200, CircleShape)
                        .clickable { onSpeak(card.hangul, 0.65f, 1.0f, 0) }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    HangulGoIcon(kind = HangulGoIconKind.TURTLE, size = 13.dp, tint = Slate500)
                    Text(
                        text = "0.65x",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate500
                    )
                }
            }
        }

        if (!isAnswerRevealed) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Volt500, CircleShape)
                    .clickable(onClick = onRevealAnswer)
                    .padding(vertical = 15.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HangulGoIcon(kind = HangulGoIconKind.EYE, size = 16.dp, tint = Onyx800)
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Text(
                    text = "Tampilkan Jawaban",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
            }
        } else {
            // Answer & Batchim Panel
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .neoStickerCard(fill = Onyx800, borderColor = Onyx800, cornerRadius = 22.dp, shadow = NeoShadowSize.SMALL)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (card.spokenHangul != card.hangul) {
                        Box(
                            modifier = Modifier
                                .background(Volt500.copy(alpha = 0.2f), CircleShape)
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Terucap [${card.spokenHangul}]",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Volt400
                            )
                        }
                    }

                    PeekableRomanizationText(
                        text = card.romanization,
                        noRomanizationActive = noRomanizationActive,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        ),
                        color = Slate300
                    )
                }

                Text(
                    text = card.meaningId,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Paper50
                )

                HorizontalDivider(color = Paper50.copy(alpha = 0.14f))

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Analisis Batchim",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Volt400
                    )
                    Text(
                        text = card.batchimBreakdown,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = Slate300,
                        lineHeight = 18.sp
                    )
                }
            }

            // 4-Button FSRS-6 Rating Bar
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Seberapa mudah kartu ini diingat?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate500
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FsrsRatingButton(
                        label = "Again",
                        interval = previews[ReviewRating.AGAIN] ?: "10m",
                        fill = PopCoral.copy(alpha = 0.14f),
                        borderColor = PopCoral.copy(alpha = 0.35f),
                        textColor = PopCoral,
                        modifier = Modifier.weight(1f),
                        onClick = { onRate(ReviewRating.AGAIN) }
                    )
                    FsrsRatingButton(
                        label = "Hard",
                        interval = previews[ReviewRating.HARD] ?: "1 hr",
                        fill = Paper50,
                        borderColor = Slate200,
                        textColor = Onyx800,
                        modifier = Modifier.weight(1f),
                        onClick = { onRate(ReviewRating.HARD) }
                    )
                    FsrsRatingButton(
                        label = "Good",
                        interval = previews[ReviewRating.GOOD] ?: "3 hr",
                        fill = Volt500,
                        borderColor = Volt500,
                        textColor = Onyx800,
                        modifier = Modifier.weight(1f),
                        onClick = { onRate(ReviewRating.GOOD) }
                    )
                    FsrsRatingButton(
                        label = "Easy",
                        interval = previews[ReviewRating.EASY] ?: "8 hr",
                        fill = PopSky.copy(alpha = 0.15f),
                        borderColor = PopSky.copy(alpha = 0.35f),
                        textColor = Onyx800,
                        modifier = Modifier.weight(1f),
                        onClick = { onRate(ReviewRating.EASY) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FsrsRatingButton(
    label: String,
    interval: String,
    fill: Color,
    borderColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .background(fill, RoundedCornerShape(16.dp))
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 13.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
        Text(
            text = interval,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            color = textColor.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun EmptyOrFrozenReviewState(
    freezeNewCards: Boolean,
    onOpenStudyMode: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 24.dp, shadow = NeoShadowSize.SMALL)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MascotBatchimStack(size = 64.dp)

        Text(
            text = if (freezeNewCards) "Kartu Baru Sedang Dibekukan" else "Semua Ulasan Sudah Selesai",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Onyx800,
            textAlign = TextAlign.Center
        )

        Text(
            text = if (freezeNewCards) {
                "Mode Sibuk aktif dan belum ada kartu ulasan yang jatuh tempo hari ini. Matikan Freeze di Beranda jika ingin menambah kartu baru."
            } else {
                "Antrean FSRS-6 sedang kosong. Lanjutkan latihan aktif lewat 4 mode belajar."
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = Slate500,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Volt500, CircleShape)
                .clickable(onClick = onOpenStudyMode)
                .padding(vertical = 13.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Buka 4 Mode Belajar",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Onyx800
            )
            Spacer(modifier = Modifier.padding(start = 6.dp))
            HangulGoIcon(kind = HangulGoIconKind.ARROW_RIGHT, size = 14.dp, tint = Onyx800)
        }
    }
}

@Composable
private fun CompletedReviewState(
    reviewedCount: Int,
    earnedXp: Int,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 24.dp, shadow = NeoShadowSize.SMALL)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MascotSyllableBot(size = 64.dp)

        Text(
            text = "Sesi FSRS-6 Selesai!",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            color = Onyx800
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Paper100, RoundedCornerShape(16.dp))
                    .border(1.dp, Slate200, RoundedCornerShape(16.dp))
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "$reviewedCount",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
                Text(
                    text = "Kartu Diulas",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Slate500
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(Volt500.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "+$earnedXp XP",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )
                Text(
                    text = "Bonus Review",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = Onyx800.copy(alpha = 0.75f)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Onyx800, CircleShape)
                .clickable(onClick = onClose)
                .padding(vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Kembali ke Beranda",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Paper50
            )
        }
    }
}

private fun stateBadgeFillColor(stateRaw: String): Color {
    return when (stateRaw) {
        FSRSState.NEW.rawValue -> PopViolet.copy(alpha = 0.12f)
        FSRSState.LEARNING.rawValue, FSRSState.RELEARNING.rawValue -> PopCoral.copy(alpha = 0.12f)
        else -> Paper100
    }
}

private fun stateBadgeTextColor(stateRaw: String): Color {
    return when (stateRaw) {
        FSRSState.NEW.rawValue -> PopViolet
        FSRSState.LEARNING.rawValue, FSRSState.RELEARNING.rawValue -> PopCoral
        else -> Slate500
    }
}
