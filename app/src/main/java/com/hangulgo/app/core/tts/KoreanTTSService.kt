package com.hangulgo.app.core.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale
import java.util.UUID

/**
 * Offline-first Korean (ko-KR) TextToSpeech wrapper supporting HVPT multi-voice/pitch/rate drills.
 */
class KoreanTTSService(context: Context) : TextToSpeech.OnInitListener {
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _lastBannerText = MutableStateFlow<String?>(null)
    val lastBannerText: StateFlow<String?> = _lastBannerText.asStateFlow()

    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    private var pendingRequest: PendingSpeech? = null
    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)

    private data class PendingSpeech(
        val text: String,
        val rate: Float,
        val pitch: Float,
        val voiceIndex: Int
    )

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.KOREAN
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    _isSpeaking.value = true
                }

                override fun onDone(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    _isSpeaking.value = false
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    _isSpeaking.value = false
                }
            })
            _isReady.value = true
            pendingRequest?.let { req ->
                pendingRequest = null
                performSpeak(req.text, req.rate, req.pitch, req.voiceIndex)
            }
        } else {
            _isReady.value = false
            pendingRequest = null
        }
    }

    fun speak(
        text: String,
        rate: Float = 0.95f,
        pitch: Float = 1.0f,
        voiceIndex: Int = 0
    ) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        _lastBannerText.value = String.format(
            Locale.US,
            "Audio ko-KR: \"%s\" (%.2fx · Pitch %.2f)",
            trimmed,
            rate,
            pitch
        )

        if (!_isReady.value) {
            pendingRequest = PendingSpeech(trimmed, rate, pitch, voiceIndex)
            return
        }

        performSpeak(trimmed, rate, pitch, voiceIndex)
    }

    private fun performSpeak(
        text: String,
        rate: Float,
        pitch: Float,
        voiceIndex: Int
    ) {
        val koVoices = tts.voices
            ?.filter { it.locale?.language.equals("ko", ignoreCase = true) }
            ?.sortedBy { it.name }
            .orEmpty()

        if (koVoices.isNotEmpty()) {
            val safeIndex = Math.floorMod(voiceIndex, koVoices.size)
            tts.voice = koVoices[safeIndex]
        } else {
            tts.language = Locale.KOREAN
        }

        tts.setSpeechRate(rate.coerceIn(0.4f, 1.5f))
        tts.setPitch(pitch.coerceIn(0.5f, 2.0f))

        val utteranceId = UUID.randomUUID().toString()
        _isSpeaking.value = true
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts.stop()
        _isSpeaking.value = false
    }

    fun dismissBanner() {
        _lastBannerText.value = null
    }

    fun shutdown() {
        pendingRequest = null
        _isSpeaking.value = false
        tts.stop()
        tts.shutdown()
    }
}
