package com.hangulgo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.data.seed.DomainSeed
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PeekableRomanizationText
import com.hangulgo.app.ui.theme.Slate200
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.theme.neoStickerPill
import com.hangulgo.app.ui.viewmodel.CustomTermDraft

@Composable
fun GlossaryScreen(
    searchQuery: String,
    activeDomainTag: String,
    domains: List<DomainSeed>,
    allCards: List<VocabCardEntity>,
    filteredCards: List<VocabCardEntity>,
    noRomanizationActive: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onDomainTagSelected: (String) -> Unit,
    onOpenSpecFading: () -> Unit,
    onSpeak: (String) -> Unit,
    onToggleSrsDeck: (VocabCardEntity) -> Unit,
    onAddCustomTerm: (CustomTermDraft) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Calm Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Glossary",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800,
                    letterSpacing = (-0.4).sp
                )
                Text(
                    text = "${filteredCards.size} istilah FinTech",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = Slate500
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .neoStickerPill(fill = Paper50, borderColor = Slate200)
                        .clickable(onClick = onOpenSpecFading)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Spec Fading",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Onyx800
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Volt500, CircleShape)
                        .clickable { showAddDialog = true }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "+ Tambah",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Onyx800
                    )
                }
            }
        }

        // Minimal Search Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerPill(fill = Paper50, borderColor = Slate200)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HangulGoIcon(kind = HangulGoIconKind.SEARCH, size = 15.dp, tint = Slate400)
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Cari istilah Korea, romanisasi, atau arti...",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = Slate400
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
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
            if (searchQuery.isNotEmpty()) {
                HangulGoIcon(
                    kind = HangulGoIconKind.CLOSE,
                    size = 13.dp,
                    tint = Slate400,
                    modifier = Modifier.clickable { onSearchQueryChange("") }
                )
            }
        }

        // Domain filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GlossaryFilterChip(
                label = "Semua",
                active = activeDomainTag == "ALL",
                onClick = { onDomainTagSelected("ALL") }
            )
            domains.forEach { domain ->
                GlossaryFilterChip(
                    label = domain.chipLabel.removePrefix("#"),
                    active = activeDomainTag == domain.tagKey,
                    onClick = { onDomainTagSelected(domain.tagKey) }
                )
            }
        }

        // Glossary Cards
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            filteredCards.forEach { card ->
                GlossaryCardItem(
                    card = card,
                    noRomanizationActive = noRomanizationActive,
                    onSpeak = { onSpeak(card.hangul) },
                    onToggleSrsDeck = { onToggleSrsDeck(card) }
                )
            }
        }

        Spacer(
            modifier = Modifier
                .height(96.dp)
                .navigationBarsPadding()
        )
    }

    if (showAddDialog) {
        AddCustomTermDialog(
            domains = domains,
            knownHangulWords = allCards.map { it.hangul }.toSet(),
            onSaveTerm = { draft ->
                onAddCustomTerm(draft)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
private fun GlossaryFilterChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(if (active) Onyx800 else Paper50, CircleShape)
            .border(1.dp, if (active) Onyx800 else Slate200, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (active) Paper50 else Slate500,
            maxLines = 1
        )
    }
}

@Composable
private fun GlossaryCardItem(
    card: VocabCardEntity,
    noRomanizationActive: Boolean,
    onSpeak: () -> Unit,
    onToggleSrsDeck: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .neoStickerCard(fill = Paper50, cornerRadius = 18.dp, shadow = NeoShadowSize.SMALL)
            .padding(16.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = card.hangul,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Onyx800
                )

                PeekableRomanizationText(
                    text = if (card.spokenHangul == card.hangul) {
                        card.romanization
                    } else {
                        "${card.romanization} [${card.spokenHangul}]"
                    },
                    noRomanizationActive = noRomanizationActive,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    ),
                    color = Slate500
                )
            }

            Text(
                text = card.meaningId,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Onyx800
            )

            Text(
                text = card.batchimBreakdown,
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = Slate500,
                lineHeight = 16.sp
            )
        }

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(Paper100, CircleShape)
                    .border(1.dp, Slate200, CircleShape)
                    .clickable(onClick = onSpeak),
                contentAlignment = Alignment.Center
            ) {
                HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
            }

            Row(
                modifier = Modifier
                    .background(
                        if (card.inSrsDeck) Volt500.copy(alpha = 0.45f) else Paper100,
                        CircleShape
                    )
                    .border(
                        1.dp,
                        if (card.inSrsDeck) Volt500 else Slate200,
                        CircleShape
                    )
                    .clickable(onClick = onToggleSrsDeck)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (card.inSrsDeck) {
                    HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 11.dp, tint = Onyx800)
                }
                Text(
                    text = if (card.inSrsDeck) "FSRS-6" else "+ FSRS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (card.inSrsDeck) Onyx800 else Slate500
                )
            }
        }
    }
}
