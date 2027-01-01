package com.hangulgo.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.theme.NeoShadowSize
import com.hangulgo.app.ui.theme.Onyx700
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.PopViolet
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Slate500
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
import com.hangulgo.app.ui.theme.neoStickerCard
import com.hangulgo.app.ui.theme.neoStickerPill
import com.hangulgo.app.ui.viewmodel.AppTab
import com.hangulgo.app.ui.viewmodel.HangulGoViewModel

@Composable
fun MainTabShell(
    viewModel: HangulGoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val dueCards = remember(uiState.cards, uiState.profile.freezeNewCards) {
        uiState.dueCards(viewModel.scheduler)
    }
    val filteredCards = remember(uiState.cards, uiState.activeDomainTag, uiState.searchQuery) {
        uiState.filteredCards()
    }
    val previewCards = remember(filteredCards) {
        filteredCards.take(3)
    }
    val domains = uiState.seedPayload?.domains.orEmpty()

    BackHandler(enabled = uiState.studyModeOpen || uiState.fsrsReviewOpen) {
        when {
            uiState.fsrsReviewOpen -> viewModel.closeFsrsReview()
            uiState.studyModeOpen -> viewModel.closeStudy()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Optional audio toast banner
            uiState.audioBannerText?.let { banner ->
                AudioToastBanner(
                    text = banner,
                    onDismiss = viewModel::dismissAudioBanner
                )
            }

            // Optional seed error banner
            uiState.seedErrorMessage?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Paper50,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PopCoral)
                        .statusBarsPadding()
                        .padding(10.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (uiState.activeTab) {
                    AppTab.BERANDA -> BerandaScreen(
                        searchQuery = uiState.searchQuery,
                        activeDomainTag = uiState.activeDomainTag,
                        domains = domains,
                        previewCards = previewCards,
                        tasks = uiState.tasks,
                        streakDays = uiState.profile.streakDays,
                        averageMasteryPct = uiState.averageMasteryPct,
                        noRomanizationActive = uiState.noRomanizationActive,
                        freezeNewCards = uiState.profile.freezeNewCards,
                        dueCount = dueCards.size,
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onDomainTagSelected = viewModel::setActiveDomainTag,
                        onToggleNoRomanization = viewModel::toggleNoRomanization,
                        onToggleFreezeNewCards = viewModel::toggleFreezeNewCards,
                        onOpenFsrsReview = viewModel::openFsrsReview,
                        onOpenAllGlossary = { viewModel.selectTab(AppTab.GLOSSARY) },
                        onSpeak = { text -> viewModel.speak(text) },
                        onClaimTask = viewModel::claimTask,
                        onStartTask = viewModel::startTask
                    )

                    AppTab.MODUL -> ModulScreen(
                        onOpenStudy = viewModel::openStudy
                    )

                    AppTab.GLOSSARY -> GlossaryScreen(
                        searchQuery = uiState.searchQuery,
                        activeDomainTag = uiState.activeDomainTag,
                        domains = domains,
                        allCards = uiState.cards,
                        filteredCards = filteredCards,
                        noRomanizationActive = uiState.noRomanizationActive,
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onDomainTagSelected = viewModel::setActiveDomainTag,
                        onOpenSpecFading = { viewModel.openStudy(3) },
                        onSpeak = { text -> viewModel.speak(text) },
                        onToggleSrsDeck = viewModel::toggleSrsDeck,
                        onAddCustomTerm = viewModel::addCustomTerm
                    )

                    AppTab.PROGRES -> ProgresScreen(
                        metrics = uiState.metrics,
                        averageMasteryPct = uiState.averageMasteryPct,
                        streakDays = uiState.profile.streakDays,
                        onSpeak = { text -> viewModel.speak(text) }
                    )
                }
            }
        }

        // Floating Dark Pill Dock (unclipped raised center MULAI button)
        if (!uiState.studyModeOpen && !uiState.fsrsReviewOpen) {
            FloatingPillDock(
                activeTab = uiState.activeTab,
                onSelectTab = viewModel::selectTab,
                onStartStudy = { viewModel.openStudy(1) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }

        // Temporary Step A4 Study Session Overlay
        AnimatedVisibility(
            visible = uiState.studyModeOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            StudySessionPlaceholderOverlay(
                activeMode = uiState.studyModeIndex,
                xp = uiState.profile.xp,
                onSelectMode = viewModel::openStudy,
                onClose = viewModel::closeStudy
            )
        }

        // Temporary Step A4 FSRS-6 Review Overlay
        AnimatedVisibility(
            visible = uiState.fsrsReviewOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            FsrsReviewPlaceholderOverlay(
                dueCount = dueCards.size,
                nextCard = dueCards.firstOrNull(),
                xp = uiState.profile.xp,
                onClose = viewModel::closeFsrsReview
            )
        }
    }
}

@Composable
private fun AudioToastBanner(
    text: String,
    onDismiss: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Onyx800)
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Volt400)
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Volt400,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        HangulGoIcon(
            kind = HangulGoIconKind.CLOSE,
            size = 13.dp,
            tint = Paper50,
            modifier = Modifier.clickable(onClick = onDismiss)
        )
    }
}

@Composable
private fun FloatingPillDock(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onStartStudy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Dark capsule bar layer (no clipping applied to the raised MULAI button)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 12.dp, shape = CircleShape)
                .background(Onyx800, CircleShape)
                .border(1.dp, Onyx700, CircleShape)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockTabButton(
                icon = HangulGoIconKind.HOME,
                label = "Beranda",
                selected = activeTab == AppTab.BERANDA,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.BERANDA) }
            )
            DockTabButton(
                icon = HangulGoIconKind.BLOCKS,
                label = "Modul",
                selected = activeTab == AppTab.MODUL,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.MODUL) }
            )
            Spacer(modifier = Modifier.weight(1f))
            DockTabButton(
                icon = HangulGoIconKind.BOOK_CODE,
                label = "Glossary",
                selected = activeTab == AppTab.GLOSSARY,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.GLOSSARY) }
            )
            DockTabButton(
                icon = HangulGoIconKind.USER_CHART,
                label = "Progres",
                selected = activeTab == AppTab.PROGRES,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.PROGRES) }
            )
        }

        // Raised center MULAI button layered as sibling so it is never clipped
        Column(
            modifier = Modifier
                .padding(bottom = 16.dp)
                .size(60.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Volt500,
                    spotColor = Volt500
                )
                .background(Volt500, CircleShape)
                .border(4.dp, Onyx800, CircleShape)
                .clickable(onClick = onStartStudy),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HangulGoIcon(kind = HangulGoIconKind.BOLT, size = 17.dp, tint = Onyx800)
            Text(
                text = "MULAI",
                fontSize = 9.sp,
                fontWeight = FontWeight.Black,
                color = Onyx800
            )
        }
    }
}

@Composable
private fun DockTabButton(
    icon: HangulGoIconKind,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val tint = if (selected) Volt400 else Slate400
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HangulGoIcon(kind = icon, size = 17.dp, tint = tint)
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun StudySessionPlaceholderOverlay(
    activeMode: Int,
    xp: Int,
    onSelectMode: (Int) -> Unit,
    onClose: () -> Unit
) {
    val modeTitle = when (activeMode) {
        1 -> "Perakit Suku Kata & Retrieval Batchim"
        2 -> "Multi-Voice Minimal Pair Ear Drill"
        3 -> "Spec Deconstructor (Worked -> Cloze)"
        else -> "Dikte & Susun Blok per Topik Kerja"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .neoStickerPill(fill = Volt500, shadow = NeoShadowSize.SMALL)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$xp XP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Onyx800, CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                HangulGoIcon(kind = HangulGoIconKind.CLOSE, size = 15.dp, tint = Paper50)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            (1..4).forEach { mode ->
                val active = activeMode == mode
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .neoStickerPill(
                            fill = if (active) Onyx800 else Paper50,
                            borderColor = Onyx800,
                            shadow = if (active) NeoShadowSize.SMALL else null
                        )
                        .clickable { onSelectMode(mode) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Mode $mode",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (active) Volt400 else Onyx800
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Paper50, cornerRadius = 24.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "SESI BELAJAR · MODE $activeMode",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = PopViolet
            )
            Text(
                text = modeTitle,
                fontSize = 19.sp,
                fontWeight = FontWeight.Black,
                color = Onyx800
            )
            Text(
                text = "Shell sesi aktif siap digunakan. Drill interaktif Mode 1–4 akan dihubungkan pada Step A4.",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = Slate500,
                lineHeight = 19.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Onyx800, CircleShape)
                    .clickable(onClick = onClose)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kembali",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Volt400
                )
            }
        }
    }
}

@Composable
private fun FsrsReviewPlaceholderOverlay(
    dueCount: Int,
    nextCard: VocabCardEntity?,
    xp: Int,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper100)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .background(Onyx800, CircleShape)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "FSRS-6 · $dueCount Kartu · $xp XP",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Volt400
                )
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Onyx800, CircleShape)
                    .clickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                HangulGoIcon(kind = HangulGoIconKind.CLOSE, size = 15.dp, tint = Paper50)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .neoStickerCard(fill = Onyx800, cornerRadius = 24.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "ANTRIAN ULASAN FSRS-6",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Volt400
            )
            Text(
                text = nextCard?.hangul ?: "Semua Kartu Selesai",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = Paper50
            )
            if (nextCard != null) {
                Text(
                    text = nextCard.meaningId,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Volt400
                )
            }
            Text(
                text = "Antrean aktif berisi $dueCount kartu siap ulas. Rating Again / Hard / Good / Easy dengan preview interval akan dihubungkan pada Step A4.",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFCBD5E1),
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Volt500, RoundedCornerShape(999.dp))
                    .clickable(onClick = onClose)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tutup Preview",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Onyx800
                )
            }
        }
    }
}
