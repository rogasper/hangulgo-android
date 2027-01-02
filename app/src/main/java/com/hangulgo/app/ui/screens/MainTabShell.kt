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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hangulgo.app.ui.icons.HangulGoIcon
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.screens.study.FsrsReviewSessionScreen
import com.hangulgo.app.ui.screens.study.StudySessionOverlay
import com.hangulgo.app.ui.theme.Onyx700
import com.hangulgo.app.ui.theme.Onyx800
import com.hangulgo.app.ui.theme.Paper100
import com.hangulgo.app.ui.theme.Paper50
import com.hangulgo.app.ui.theme.PopCoral
import com.hangulgo.app.ui.theme.Slate400
import com.hangulgo.app.ui.theme.Volt400
import com.hangulgo.app.ui.theme.Volt500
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
                    fontWeight = FontWeight.SemiBold,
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
                        activeDomainTag = uiState.activeDomainTag,
                        domains = domains,
                        previewCards = previewCards,
                        tasks = uiState.tasks,
                        streakDays = uiState.profile.streakDays,
                        averageMasteryPct = uiState.averageMasteryPct,
                        noRomanizationActive = uiState.noRomanizationActive,
                        freezeNewCards = uiState.profile.freezeNewCards,
                        dueCount = dueCards.size,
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
                        profile = uiState.profile,
                        cards = uiState.cards,
                        metrics = uiState.metrics,
                        averageMasteryPct = uiState.averageMasteryPct,
                        masteredWritingCount = uiState.masteredWritingCount,
                        onSpeak = { text -> viewModel.speak(text) },
                        onUpdateDisplayName = viewModel::updateDisplayName,
                        onSetReminder = viewModel::setReminder,
                        onSendTestNotification = viewModel::sendTestReminderNotification,
                        onResetAllProgress = viewModel::resetAllProgress
                    )
                }
            }
        }

        // Sleek Calm Floating Dark Pill Dock (unclipped raised center MULAI button)
        if (!uiState.studyModeOpen && !uiState.fsrsReviewOpen) {
            FloatingPillDock(
                activeTab = uiState.activeTab,
                onSelectTab = viewModel::selectTab,
                onStartStudy = { viewModel.openStudy(1) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )
        }

        // Active Study Session Overlay (Modes 1–4)
        AnimatedVisibility(
            visible = uiState.studyModeOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            StudySessionOverlay(
                activeMode = uiState.studyModeIndex,
                payload = uiState.seedPayload,
                writingProgress = uiState.writingProgress,
                xp = uiState.profile.xp,
                isSpeaking = uiState.isSpeaking,
                noRomanizationActive = uiState.noRomanizationActive,
                onSelectMode = viewModel::openStudy,
                onClose = viewModel::closeStudy,
                onToggleNoRomanization = viewModel::toggleNoRomanization,
                onSpeak = viewModel::speak,
                onEarnXp = viewModel::earnXp,
                onRecordMastery = viewModel::recordMastery,
                onRecordWritingStep = viewModel::recordWritingStep,
                onResetWritingGlyph = viewModel::resetWritingGlyph,
                onReviewWordWithFsrs = viewModel::reviewWordWithFsrs
            )
        }

        // FSRS-6 Flashcard Review Overlay
        AnimatedVisibility(
            visible = uiState.fsrsReviewOpen,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            FsrsReviewSessionScreen(
                dueCards = dueCards,
                allCards = uiState.cards,
                scheduler = viewModel.scheduler,
                freezeNewCards = uiState.profile.freezeNewCards,
                xp = uiState.profile.xp,
                isSpeaking = uiState.isSpeaking,
                noRomanizationActive = uiState.noRomanizationActive,
                onToggleNoRomanization = viewModel::toggleNoRomanization,
                onSpeak = viewModel::speak,
                onRateCard = viewModel::rateCardWithFsrs,
                onOpenStudyMode = { viewModel.openStudy(1) },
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
            .padding(horizontal = 16.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        HangulGoIcon(kind = HangulGoIconKind.SPEAKER, size = 14.dp, tint = Volt400)
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Paper50,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        HangulGoIcon(
            kind = HangulGoIconKind.CLOSE,
            size = 13.dp,
            tint = Slate400,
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
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = CircleShape,
                    ambientColor = Onyx800.copy(alpha = 0.16f),
                    spotColor = Onyx800.copy(alpha = 0.16f)
                )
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

        // Raised center MULAI button (unclipped sibling, clean Paper100 cutout ring)
        Column(
            modifier = Modifier
                .padding(bottom = 14.dp)
                .size(56.dp)
                .shadow(
                    elevation = 6.dp,
                    shape = CircleShape,
                    ambientColor = Onyx800.copy(alpha = 0.2f),
                    spotColor = Onyx800.copy(alpha = 0.2f)
                )
                .background(Volt500, CircleShape)
                .border(3.dp, Paper100, CircleShape)
                .clickable(onClick = onStartStudy),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HangulGoIcon(kind = HangulGoIconKind.BOLT, size = 16.dp, tint = Onyx800)
            Text(
                text = "MULAI",
                fontSize = 8.sp,
                fontWeight = FontWeight.ExtraBold,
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
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        HangulGoIcon(kind = icon, size = 17.dp, tint = tint)
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = tint,
            maxLines = 1
        )
    }
}
