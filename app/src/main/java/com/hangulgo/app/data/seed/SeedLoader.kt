package com.hangulgo.app.data.seed

import android.content.Context
import kotlinx.serialization.json.Json

object SeedLoader {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    fun parseJson(rawJson: String): SeedPayload {
        return json.decodeFromString(SeedPayload.serializer(), rawJson)
    }

    fun loadFromAssets(
        context: Context,
        fileName: String = "fintech_korean_seed.json"
    ): SeedPayload {
        val raw = context.assets.open(fileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return parseJson(raw)
    }
}
