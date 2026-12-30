package com.hangulgo.app

import com.hangulgo.app.data.seed.SeedLoader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class SeedLoaderTest {

    @Test
    fun parseJson_fromSharedAssets_decodesAllSections() {
        val assetFile = listOf(
            File("src/main/assets/fintech_korean_seed.json"),
            File("app/src/main/assets/fintech_korean_seed.json")
        ).firstOrNull { it.exists() }

        requireNotNull(assetFile) { "fintech_korean_seed.json not found in assets" }
        val payload = SeedLoader.parseJson(assetFile.readText(Charsets.UTF_8))

        assertEquals("1.0.0", payload.schemaVersion)
        assertEquals(5, payload.domains.size)
        assertEquals(30, payload.cards.size)
        assertEquals(5, payload.specSentences.size)
        assertEquals(6, payload.soundShiftCards.size)
        assertEquals(4, payload.hvptProfiles.size)
        assertEquals(6, payload.minimalPairDrills.size)
        assertEquals(10, payload.dictationItems.size)
        assertEquals(10, payload.heatmapItems.size)
        assertEquals(3, payload.dailyTasks.size)
        assertTrue(payload.cards.all { it.fsrs.state == "NEW" })
    }
}
