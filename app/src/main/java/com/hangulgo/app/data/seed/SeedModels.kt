package com.hangulgo.app.data.seed

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeedPayload(
    @SerialName("schema_version") val schemaVersion: String,
    val domains: List<DomainSeed>,
    val cards: List<VocabCardSeed>,
    @SerialName("spec_sentences") val specSentences: List<SpecSentenceSeed>,
    @SerialName("sound_shift_cards") val soundShiftCards: List<SoundShiftCardSeed>,
    @SerialName("hvpt_profiles") val hvptProfiles: List<HvptProfileSeed>,
    @SerialName("minimal_pair_drills") val minimalPairDrills: List<MinimalPairDrillSeed>,
    @SerialName("dictation_items") val dictationItems: List<DictationItemSeed>,
    @SerialName("heatmap_items") val heatmapItems: List<HeatmapItemSeed>,
    @SerialName("daily_tasks") val dailyTasks: List<DailyTaskSeed>
)

@Serializable
data class DomainSeed(
    val id: String,
    @SerialName("tag_key") val tagKey: String,
    @SerialName("chip_label") val chipLabel: String,
    val title: String
)

@Serializable
data class VocabCardSeed(
    val id: String,
    val domain: String,
    @SerialName("tag_key") val tagKey: String,
    val hangul: String,
    @SerialName("spoken_hangul") val spokenHangul: String,
    val romanization: String,
    @SerialName("meaning_id") val meaningId: String,
    @SerialName("batchim_rule") val batchimRule: String,
    @SerialName("batchim_breakdown") val batchimBreakdown: String,
    @SerialName("in_default_deck") val inDefaultDeck: Boolean,
    val fsrs: FsrsSeedState
)

@Serializable
data class FsrsSeedState(
    val stability: Double,
    val difficulty: Double,
    @SerialName("elapsed_days") val elapsedDays: Int,
    @SerialName("scheduled_days") val scheduledDays: Int,
    val reps: Int,
    val lapses: Int,
    val state: String,
    @SerialName("due_timestamp") val dueTimestamp: Long
)

@Serializable
data class SpecSentenceSeed(
    val id: String,
    val title: String,
    val endpoint: String,
    @SerialName("coverage_pct") val coveragePct: Int,
    @SerialName("cloze_idx") val clozeIdx: Int,
    @SerialName("cloze_options") val clozeOptions: List<String>,
    @SerialName("translation_id") val translationId: String,
    val chunks: List<SpecChunkSeed>
)

@Serializable
data class SpecChunkSeed(
    val ko: String,
    val rom: String,
    val role: String,
    @SerialName("role_label") val roleLabel: String,
    @SerialName("particle_rule") val particleRule: String,
    @SerialName("batchim_note") val batchimNote: String,
    @SerialName("meaning_id") val meaningId: String
)

@Serializable
data class SoundShiftCardSeed(
    val id: String,
    val written: String,
    val spoken: String,
    @SerialName("rom_written") val romWritten: String,
    @SerialName("rom_spoken") val romSpoken: String,
    val rule: String,
    @SerialName("rule_type") val ruleType: String,
    @SerialName("meaning_id") val meaningId: String,
    @SerialName("arrow_desc") val arrowDesc: String,
    @SerialName("quiz_choices") val quizChoices: List<String>
)

@Serializable
data class HvptProfileSeed(
    val id: String,
    val label: String,
    @SerialName("short_label") val shortLabel: String,
    val pitch: Double,
    val rate: Double
)

@Serializable
data class MinimalPairDrillSeed(
    val id: String,
    val category: String,
    @SerialName("audio_word") val audioWord: String,
    val prompt: String,
    val options: List<MinimalPairOptionSeed>
)

@Serializable
data class MinimalPairOptionSeed(
    val hangul: String,
    val rom: String,
    val correct: Boolean,
    val articulation: String
)

@Serializable
data class DictationItemSeed(
    val id: String,
    @SerialName("domain_block") val domainBlock: String,
    @SerialName("target_word") val targetWord: String,
    @SerialName("meaning_id") val meaningId: String,
    val hint: String,
    @SerialName("jamo_pool") val jamoPool: List<String>
)

@Serializable
data class HeatmapItemSeed(
    val glyph: String,
    @SerialName("initial_accuracy_pct") val initialAccuracyPct: Int,
    val category: String
)

@Serializable
data class DailyTaskSeed(
    val id: String,
    val title: String,
    val subtitle: String,
    @SerialName("reward_xp") val rewardXp: Int,
    @SerialName("target_mode") val targetMode: Int,
    @SerialName("initial_status") val initialStatus: String
)
