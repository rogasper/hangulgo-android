package com.hangulgo.app.ui.viewmodel

import android.app.Application
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.hangulgo.app.core.fsrs.FSRS6Scheduler
import com.hangulgo.app.core.fsrs.FSRSQueueItem
import com.hangulgo.app.core.tts.KoreanTTSService
import com.hangulgo.app.core.widget.HangulGoWidgetSnapshot
import com.hangulgo.app.core.widget.WidgetDeepLink
import com.hangulgo.app.core.widget.WidgetSnapshotStore
import com.hangulgo.app.data.local.DailyTaskEntity
import com.hangulgo.app.data.local.HangulGoDatabase
import com.hangulgo.app.data.local.MasteryMetricEntity
import com.hangulgo.app.data.local.UserProfileEntity
import com.hangulgo.app.data.local.VocabCardEntity
import com.hangulgo.app.data.seed.SeedPayload
import com.hangulgo.app.data.seed.SeedRepository
import com.hangulgo.app.widget.HangulGoWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import com.hangulgo.app.core.fsrs.ReviewRating
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID


enum class AppTab {
    BERANDA,
    MODUL,
    GLOSSARY,
    PROGRES
}

data class CustomTermDraft(
    val hangul: String,
    val spokenHangul: String,
    val romanization: String,
    val meaningId: String,
    val domain: String,
    val tagKey: String,
    val batchimBreakdown: String,
    val addToSrsDeck: Boolean
)

data class HangulGoUiState(
    val activeTab: AppTab = AppTab.BERANDA,
    val studyModeOpen: Boolean = false,
    val fsrsReviewOpen: Boolean = false,
    val studyModeIndex: Int = 1,
    val activeDomainTag: String = "ALL",
    val searchQuery: String = "",
    val seedPayload: SeedPayload? = null,
    val seedErrorMessage: String? = null,
    val cards: List<VocabCardEntity> = emptyList(),
    val metrics: List<MasteryMetricEntity> = emptyList(),
    val tasks: List<DailyTaskEntity> = emptyList(),
    val profile: UserProfileEntity = UserProfileEntity(),
    val isSpeaking: Boolean = false,
    val audioBannerText: String? = null
) {
    val averageMasteryPct: Int
        get() = if (metrics.isEmpty()) {
            0
        } else {
            metrics.map { it.accuracyPct }.average().roundToInt()
        }

    val noRomanizationActive: Boolean
        get() = profile.isNoRomanizationActive(averageMasteryPct)

    fun dueCards(
        scheduler: FSRS6Scheduler = FSRS6Scheduler(),
        nowUnixSeconds: Long = System.currentTimeMillis() / 1000L
    ): List<VocabCardEntity> {
        val queueItems = cards.map { FSRSQueueItem(id = it.cardId, snapshot = it.toFsrsSnapshot()) }
        val orderedIds = scheduler.buildDueQueue(
            items = queueItems,
            freezeNewCards = profile.freezeNewCards,
            nowUnixSeconds = nowUnixSeconds
        ).map { it.id }
        val cardsById = cards.associateBy { it.cardId }
        return orderedIds.mapNotNull { cardsById[it] }
    }

    fun filteredCards(): List<VocabCardEntity> {
        val query = searchQuery.trim().lowercase()
        return cards.filter { card ->
            val matchDomain = activeDomainTag == "ALL" || card.tagKey == activeDomainTag
            val matchQuery = query.isEmpty() || card.hangul.lowercase().contains(query) || card.romanization.lowercase().contains(query) || card.meaningId.lowercase().contains(query)
            matchDomain && matchQuery
        }
    }

    fun filteredPreviewCards(): List<VocabCardEntity> {
        return filteredCards().take(3)
    }
}

class HangulGoViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HangulGoDatabase.getInstance(application)
    private val tts = KoreanTTSService(application)
    val scheduler = FSRS6Scheduler()

    private val _uiState = MutableStateFlow(HangulGoUiState())
    val uiState: StateFlow<HangulGoUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            runCatching { SeedRepository.seedIfNeeded(application, db) }
                .onSuccess { payload ->  _uiState.update { it.copy(seedPayload = payload, seedErrorMessage = null) } }
                .onFailure { error -> _uiState.update { it.copy(seedErrorMessage = error.localizedMessage ?: "Gagal memuat seed data") } }
        }

        viewModelScope.launch {
            db.vocabCardDao().observeAll().collect { list ->
                _uiState.update { it.copy(cards = list) }
                syncWidgetSnapshot()
            }
        }

        viewModelScope.launch {
            db.masteryMetricDao().observeAll().collect { list ->
                _uiState.update { it.copy(metrics = list) }
                syncWidgetSnapshot()
            }
        }

        viewModelScope.launch {
            db.dailyTaskDao().observeAll().collect { list -> _uiState.update { it.copy(tasks = list) } }
        }

        viewModelScope.launch {
            db.userProfileDao().observeProfile().collect { profile ->
                if (profile != null) {
                    _uiState.update { it.copy(profile = profile) }
                    syncWidgetSnapshot()
                }
            }
        }
        viewModelScope.launch {
            tts.isSpeaking.collect { speaking ->
                _uiState.update { it.copy(isSpeaking = speaking) }
            }
        }
        viewModelScope.launch {
            tts.lastBannerText.collect { banner ->
                _uiState.update { it.copy(audioBannerText = banner) }
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun openStudy(mode: Int) {
        _uiState.update {
            it.copy(
                fsrsReviewOpen = false,
                studyModeIndex = mode.coerceIn(1, 4),
                studyModeOpen = true
            )
        }
    }

    fun closeStudy() {
        _uiState.update { it.copy(studyModeOpen = false) }
    }

    fun openFsrsReview() {
        _uiState.update {
            it.copy(
                studyModeOpen = false,
                fsrsReviewOpen = true
            )
        }
    }

    fun closeFsrsReview() {
        _uiState.update { it.copy(fsrsReviewOpen = false) }
    }

    fun handleDeepLink(uriString: String?) {
        when (val link = WidgetDeepLink.parse(uriString)) {
            WidgetDeepLink.FsrsReview -> openFsrsReview()
            is WidgetDeepLink.Study -> openStudy(link.mode)
            null -> Unit
        }
    }

    private fun syncWidgetSnapshot() {
        val state = _uiState.value
        if (state.cards.isEmpty()) return
        val due = state.dueCards(scheduler)
        val featured = due.firstOrNull() ?: state.cards.firstOrNull()
        val fallback = WidgetSnapshotStore.fallbackSnapshot()
        val snapshot = HangulGoWidgetSnapshot(
            hangul = featured?.hangul ?: fallback.hangul,
            spokenHangul = featured?.spokenHangul ?: fallback.spokenHangul,
            romanization = featured?.romanization ?: fallback.romanization,
            meaningId = featured?.meaningId ?: fallback.meaningId,
            batchimBreakdown = featured?.batchimBreakdown ?: fallback.batchimBreakdown,
            tagKey = featured?.tagKey ?: fallback.tagKey,
            dueCount = due.size,
            streakDays = state.profile.streakDays,
            averageMasteryPct = state.averageMasteryPct,
            noRomanizationActive = state.noRomanizationActive,
            freezeNewCards = state.profile.freezeNewCards,
            updatedAtEpochSec = System.currentTimeMillis() / 1000L
        )
        val appContext = getApplication<Application>()
        WidgetSnapshotStore.save(appContext, snapshot)
        viewModelScope.launch {
            runCatching { HangulGoWidget().updateAll(appContext) }
        }
    }

    fun setActiveDomainTag(tag: String) {
        _uiState.update { it.copy(activeDomainTag = tag) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun speak(text: String, rate: Float = 0.95f, pitch: Float = 1.0f, voiceIndex: Int = 0) {
        tts.speak(text = text, rate = rate, pitch = pitch, voiceIndex = voiceIndex)
    }

    fun stopSpeech() {
        tts.stop()
    }

    fun dismissAudioBanner() {
        tts.dismissBanner()
    }

    private suspend fun ensureProfile(): UserProfileEntity {
        val existing = db.userProfileDao().getProfile()
        if(existing != null) return existing
        val created = UserProfileEntity()
        db.userProfileDao().upsert(created)
        return created
    }

    fun toggleNoRomanization() {
        viewModelScope.launch {
            val user = ensureProfile()
            val nextValue = !_uiState.value.noRomanizationActive
            db.userProfileDao().upsert(user.copy(manualNoRomanizationOverride = nextValue))
        }
    }

    fun toggleFreezeNewCards() {
        viewModelScope.launch {
            val user = ensureProfile()
            db.userProfileDao().upsert(user.copy(freezeNewCards = !user.freezeNewCards))
        }
    }

    fun claimTask(task: DailyTaskEntity) {
        if (task.statusRaw != "claimable") return
        viewModelScope.launch {
            val user = ensureProfile()
            db.userProfileDao().upsert(user.copy(xp = user.xp + task.rewardXp))
            db.dailyTaskDao().upsert(task.copy(statusRaw = "done"))
        }
    }

    fun startTask(task: DailyTaskEntity) {
        viewModelScope.launch {
            if (task.statusRaw == "todo") {
                db.dailyTaskDao().upsert(task.copy(statusRaw = "claimable"))
            }
            openStudy(task.targetMode)
        }
    }

    fun earnXp(amount: Int) {
        if (amount <= 0) return
        viewModelScope.launch {
            val nowUnix = System.currentTimeMillis() / 1000L
            val user = ensureProfile()
            db.userProfileDao().upsert(user.copy(xp = user.xp + amount, lastStudyTimestamp = nowUnix))
        }
    }

    fun rateCardWithFsrs(card: VocabCardEntity, rating: ReviewRating) {
        viewModelScope.launch {
            val nowUnix = System.currentTimeMillis() / 1000L
            val updated = scheduler.review(
                snapshot = card.toFsrsSnapshot(),
                rating = rating,
                nowUnixSeconds = nowUnix
            )
            db.vocabCardDao().upsert(card.withFsrsSnapshot(updated).copy(inSrsDeck = true))

            val user = ensureProfile()
            val zone = ZoneId.systemDefault()
            val today = Instant.ofEpochSecond(nowUnix).atZone(zone).toLocalDate()
            val nextStreak = if (user.lastStudyTimestamp > 0L) {
                val lastDate: LocalDate = Instant.ofEpochSecond(user.lastStudyTimestamp).atZone(zone).toLocalDate()
                if (lastDate != today) user.streakDays + 1 else user.streakDays
            } else {
                user.streakDays
            }

            db.userProfileDao().upsert(
                user.copy(
                    xp = user.xp + 15,
                    streakDays = nextStreak,
                    lastStudyTimestamp = nowUnix
                )
            )
        }
    }

    fun recordMastery(glyph: String, isCorrect: Boolean) {
        viewModelScope.launch {
            val metric = _uiState.value.metrics.firstOrNull { it.glyph == glyph } ?: return@launch
            val attempts = metric.attempts + 1
            val correctCount = if (isCorrect) metric.correctCount + 1 else metric.correctCount
            val accuracyPct = ((correctCount.toDouble() / attempts.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
            db.masteryMetricDao().upsert(
                metric.copy(
                    attempts = attempts,
                    correctCount = correctCount,
                    accuracyPct = accuracyPct
                )
            )
        }
    }

    fun reviewWordWithFsrs(hangul: String) {
        viewModelScope.launch {
            val card = _uiState.value.cards.firstOrNull { it.hangul == hangul } ?: return@launch
            val updated = scheduler.review(
                snapshot = card.toFsrsSnapshot(),
                rating = ReviewRating.GOOD
            )
            db.vocabCardDao().upsert(card.withFsrsSnapshot(updated).copy(inSrsDeck = true))
        }
    }

    fun toggleSrsDeck(card: VocabCardEntity) {
        viewModelScope.launch {
            db.vocabCardDao().upsert(card.copy(inSrsDeck = !card.inSrsDeck))
        }
    }

    fun addCustomTerm(draft: CustomTermDraft) {
        viewModelScope.launch {
            val entity = VocabCardEntity(
                cardId = "custom_${UUID.randomUUID().toString().take(8)}",
                domain = draft.domain,
                tagKey = draft.tagKey,
                hangul = draft.hangul,
                spokenHangul = draft.spokenHangul,
                romanization = draft.romanization,
                meaningId = draft.meaningId,
                batchimRule = "custom",
                batchimBreakdown = draft.batchimBreakdown,
                inSrsDeck = draft.addToSrsDeck,
                sortOrder = _uiState.value.cards.size
            )
            db.vocabCardDao().upsert(entity)
        }
    }

    override fun onCleared() {
        tts.shutdown()
        super.onCleared()
    }
}