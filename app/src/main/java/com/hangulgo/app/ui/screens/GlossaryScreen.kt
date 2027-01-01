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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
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
    val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
            .verticalScroll(rememberScrollState())
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(headerShape)
                .background(Brush.verticalGradient(listOf(Volt500, Paper100)))
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .background(Onyx800, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "FINTECH GLOSSARY & FSRS-6",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Volt400
                    )
                }
                Text(
                    text = "Blocked Domain Glossary",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Onyx800
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .neoStickerPill(fill = Paper50, borderColor = Onyx800, borderWidth = 2.dp, shadow = NeoShadowSize.SMALL)
                        .clickable { showAddDialog = true }
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "+ Tambah",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Onyx800
                    )
                }

                Box(
                    modifier = Modifier
                        .background(Onyx800, CircleShape)
                        .clickable(onClick = onOpenSpecFading)
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Spec Fading",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Volt400
                    )
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .neoStickerPill(fill = Paper50, borderColor = Onyx800, borderWidth = 2.dp, shadow = NeoShadowSize.SMALL)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HangulGoIcon(kind = HangulGoIconKind.SEARCH, size = 15.dp, tint = Onyx800)
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Cari istilah Korea, romanisasi, atau arti...",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Slate500
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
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
                        tint = Slate500,
                        modifier = Modifier.clickable { onSearchQueryChange("") }
                    )
                }
            }

            // Domain filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlossaryFilterChip(
                    label = "#Semua_Domain",
                    active = activeDomainTag == "ALL",
                    onClick = { onDomainTagSelected("ALL") }
                )
                domains.forEach { domain ->
                    GlossaryFilterChip(
                        label = domain.chipLabel,
                        active = activeDomainTag == domain.tagKey,
                        onClick = { onDomainTagSelected(domain.tagKey) }
                    )
                }
            }

            // Glossary cards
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
        }

        Spacer(
            modifier = Modifier
                .height(112.dp)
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
            .neoStickerPill(
                fill = if (active) Volt500 else Paper50,
                borderColor = Onyx800,
                borderWidth = 2.dp,
                shadow = null
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Onyx800,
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
            .padding(13.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = card.hangul,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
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
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = PopViolet
                )
            }

            Text(
                text = card.meaningId,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Onyx800
            )

            Text(
                text = card.batchimBreakdown,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Slate500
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
                    .border(2.dp, Onyx800, CircleShape)
                    .clickable(onClick = onSpeak),
                contentAlignment = Alignment.Center
            ) {
                HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Onyx800)
            }

            Row(
                modifier = Modifier
                    .background(if (card.inSrsDeck) Volt500 else Onyx800, CircleShape)
                    .border(2.dp, Onyx800, CircleShape)
                    .clickable(onClick = onToggleSrsDeck)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (card.inSrsDeck) {
                    HangulGoIcon(kind = HangulGoIconKind.CHECK, size = 11.dp, tint = Onyx800)
                }
                Text(
                    text = if (card.inSrsDeck) "Di FSRS-6" else "+ FSRS-6",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (card.inSrsDeck) Onyx800 else Paper50
                )
            }
        }
    }
}
