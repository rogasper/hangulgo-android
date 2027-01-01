package com.hangulgo.app.core.widget

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate

@Serializable
data class HangulGoWidgetSnapshot(
    val hangul: String,
    val spokenHangul: String,
    val romanization: String,
    val meaningId: String,
    val batchimBreakdown: String,
    val tagKey: String,
    val dueCount: Int,
    val streakDays: Int,
    val averageMasteryPct: Int,
    val noRomanizationActive: Boolean,
    val freezeNewCards: Boolean,
    val updatedAtEpochSec: Long
)

sealed class WidgetDeepLink {
    data object FsrsReview : WidgetDeepLink()
    data class Study(val mode: Int = 1) : WidgetDeepLink()

    companion object {
        const val SCHEME = "hangulgo"
        const val FSRS_REVIEW_URI = "hangulgo://fsrs-review"
        const val STUDY_URI = "hangulgo://study"

        fun parse(uriString: String?): WidgetDeepLink? {
            if (uriString.isNullOrBlank()) return null
            val trimmed = uriString.trim()
            val schemePrefix = "$SCHEME://"
            if (!trimmed.startsWith(schemePrefix, ignoreCase = true)) return null

            val afterScheme = trimmed.substring(schemePrefix.length)
            val host = afterScheme.substringBefore('/').substringBefore('?').lowercase()
            return when (host) {
                "fsrs-review" -> FsrsReview
                "study" -> {
                    val query = afterScheme.substringAfter('?', "")
                    val modeParam = query.split('&')
                        .mapNotNull { part ->
                            val kv = part.split('=')
                            if (kv.size == 2 && kv[0].equals("mode", ignoreCase = true)) {
                                kv[1].toIntOrNull()
                            } else {
                                null
                            }
                        }
                        .firstOrNull()
                    Study(mode = (modeParam ?: 1).coerceIn(1, 4))
                }
                else -> null
            }
        }
    }
}

object WidgetSnapshotStore {
    private const val PREFS_NAME = "hangulgo_widget_prefs"
    private const val STORAGE_KEY = "hangulgo_widget_snapshot_v1"

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private data class FallbackTerm(
        val hangul: String,
        val spoken: String,
        val rom: String,
        val meaning: String,
        val breakdown: String,
        val tag: String
    )

    private val fallbackTerms = listOf(
        FallbackTerm("송금", "송금", "song-geum", "Transfer dana / remitansi", "송 (ㅇ=-ng) + 금 (ㅁ=-m)", "송금"),
        FallbackTerm("환율", "화뉼", "hwan-yul", "Kurs / Nilai tukar valas", "환 (ㄴ=-n) + 율 (ㄹ=-l)", "환율"),
        FallbackTerm("정산", "정산", "jeong-san", "Settlement & rekonsiliasi", "정 (ㅇ=-ng) + 산 (ㄴ=-n)", "정산"),
        FallbackTerm("잔액", "자낵", "ja-naek", "Saldo akun tersedia", "잔 (ㄴ) + 액 (ㄱ) · Liaison [자낵]", "정산"),
        FallbackTerm("확인", "화긴", "hwa-gin", "Konfirmasi / verifikasi", "확 (ㄱ) + 인 (ㅇ) · Liaison [화긴]", "송금"),
        FallbackTerm("연동", "연동", "yeon-dong", "Integrasi API / sistem", "연 (ㄴ=-n) + 동 (ㅇ=-ng)", "연동")
    )

    fun encodeToJson(snapshot: HangulGoWidgetSnapshot): String {
        return json.encodeToString(HangulGoWidgetSnapshot.serializer(), snapshot)
    }

    fun decodeFromJson(raw: String): HangulGoWidgetSnapshot? {
        return runCatching {
            json.decodeFromString(HangulGoWidgetSnapshot.serializer(), raw)
        }.getOrNull()
    }

    fun save(context: Context, snapshot: HangulGoWidgetSnapshot) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(STORAGE_KEY, encodeToJson(snapshot)).apply()
    }

    fun load(
        context: Context,
        dayOfYear: Int = LocalDate.now().dayOfYear,
        nowEpochSec: Long = System.currentTimeMillis() / 1000L
    ): HangulGoWidgetSnapshot {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(STORAGE_KEY, null)
        if (raw != null) {
            decodeFromJson(raw)?.let { return it }
        }
        return fallbackSnapshot(dayOfYear = dayOfYear, nowEpochSec = nowEpochSec)
    }

    fun fallbackSnapshot(
        dayOfYear: Int = LocalDate.now().dayOfYear,
        nowEpochSec: Long = System.currentTimeMillis() / 1000L
    ): HangulGoWidgetSnapshot {
        val safeIdx = Math.floorMod(dayOfYear - 1, fallbackTerms.size)
        val item = fallbackTerms[safeIdx]
        return HangulGoWidgetSnapshot(
            hangul = item.hangul,
            spokenHangul = item.spoken,
            romanization = item.rom,
            meaningId = item.meaning,
            batchimBreakdown = item.breakdown,
            tagKey = item.tag,
            dueCount = 12,
            streakDays = 14,
            averageMasteryPct = 85,
            noRomanizationActive = false,
            freezeNewCards = false,
            updatedAtEpochSec = nowEpochSec
        )
    }
}
