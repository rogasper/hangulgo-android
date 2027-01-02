package com.hangulgo.app

import com.hangulgo.app.data.local.UserProfileEntity
import com.hangulgo.app.data.seed.SeedLoader
import com.hangulgo.app.data.seed.toEntity
import com.hangulgo.app.ui.icons.HangulGoIconKind
import com.hangulgo.app.ui.icons.HangulGoIcons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.roundToInt

class SeedMappingAndDesignSystemTest {

    @Test
    fun seedEntityMappingMatchesExpectedCountsAndMasteryThreshold() {
        val assetFile = listOf(
            File("src/main/assets/fintech_korean_seed.json"),
            File("app/src/main/assets/fintech_korean_seed.json")
        ).firstOrNull { it.exists() }

        requireNotNull(assetFile) { "fintech_korean_seed.json not found in assets" }
        val payload = SeedLoader.parseJson(assetFile.readText(Charsets.UTF_8))

        val cardEntities = payload.cards.mapIndexed { index, seed -> seed.toEntity(index) }
        val metricEntities = payload.heatmapItems.mapIndexed { index, seed -> seed.toEntity(index) }
        val taskEntities = payload.dailyTasks.mapIndexed { index, seed -> seed.toEntity(index) }

        assertEquals(48, cardEntities.size)
        assertEquals(10, metricEntities.size)
        assertEquals(3, taskEntities.size)

        val avgMastery = metricEntities.map { it.accuracyPct }.average().roundToInt()
        assertEquals(0, avgMastery)

        val defaultProfile = UserProfileEntity()
        assertEquals(0, defaultProfile.xp)
        assertEquals(0, defaultProfile.streakDays)
        assertFalse(defaultProfile.isNoRomanizationActive(avgMastery))
        assertTrue(defaultProfile.isNoRomanizationActive(85))
        assertFalse(defaultProfile.isNoRomanizationActive(84))
        assertFalse(defaultProfile.copy(manualNoRomanizationOverride = false).isNoRomanizationActive(90))
        assertTrue(defaultProfile.copy(manualNoRomanizationOverride = true).isNoRomanizationActive(40))
    }

    @Test
    fun allTwentyCustomVectorIconsBuildNonEmptyRoot() {
        assertEquals(20, HangulGoIconKind.entries.size)
        for (kind in HangulGoIconKind.entries) {
            val vector = HangulGoIcons.imageVector(kind)
            assertTrue(
                "Icon root should not be empty for ${kind.name}",
                vector.root.size > 0
            )
        }
    }
}
