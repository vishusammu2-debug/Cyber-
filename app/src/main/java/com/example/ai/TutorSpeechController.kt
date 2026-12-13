package com.example.ai

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.local.TutorVoiceGender
import com.example.data.local.TutorVoiceStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "TutorSpeechController"

sealed interface VoiceAvailability {
    data object Checking : VoiceAvailability
    data class Ready(val voiceLabel: String) : VoiceAvailability
    data class TextOnlyFallback(val reason: String) : VoiceAvailability
}

data class SpeechUiState(
    val isTtsInitialized: Boolean = false,
    val isSpeaking: Boolean = false,
    val isPaused: Boolean = false,
    val hasSpokenBefore: Boolean = false,
    val currentSentenceIndex: Int = 0,
    val totalSentences: Int = 0,
    val currentRate: Float = 1.0f,
    val isListening: Boolean = false,
    val sttSupported: Boolean = false,
    val sttError: String? = null,
    val voiceAvailability: VoiceAvailability = VoiceAvailability.Checking
)

class TutorSpeechController(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow(
        SpeechUiState(
            sttSupported = SpeechRecognizer.isRecognitionAvailable(appContext)
        )
    )
    val state: StateFlow<SpeechUiState> = _state.asStateFlow()

    private var sentences: List<String> = emptyList()
    private var currentIdx: Int = 0
    private var lastFullText: String = ""
    private var activeLanguage: TutorLanguage = IndianLanguagesCatalog.ENGLISH
    private var activeGender: TutorVoiceGender = TutorVoiceGender.FEMALE
    private var activeStyle: TutorVoiceStyle = TutorVoiceStyle.CLEAR_TEACHER
    private var activeRate: Float = 1.0f

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                val ok = status == TextToSpeech.SUCCESS
                _state.value = _state.value.copy(isTtsInitialized = ok)
                if (ok) {
                    attachUtteranceListener()
                    configureTtsVoice(activeLanguage, activeGender, activeStyle, activeRate)
                } else {
                    _state.value = _state.value.copy(
                        voiceAvailability = VoiceAvailability.TextOnlyFallback(
                            "Text-to-Speech engine unavailable on this device. Text teaching remains active."
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "TextToSpeech initialization failed", e)
            _state.value = _state.value.copy(
                isTtsInitialized = false,
                voiceAvailability = VoiceAvailability.TextOnlyFallback(
                    "Text-to-Speech unavailable on this device. Text teaching remains active."
                )
            )
        }
    }

    private fun attachUtteranceListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = true, isPaused = false)
            }

            override fun onDone(utteranceId: String?) {
                val idx = utteranceId?.removePrefix("sent_")?.toIntOrNull()
                if (idx != null) {
                    val next = idx + 1
                    if (next < sentences.size && !_state.value.isPaused) {
                        currentIdx = next
                        _state.value = _state.value.copy(currentSentenceIndex = next)
                    } else if (next >= sentences.size) {
                        currentIdx = 0
                        _state.value = _state.value.copy(
                            isSpeaking = false,
                            isPaused = false,
                            currentSentenceIndex = 0
                        )
                    }
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _state.value = _state.value.copy(isSpeaking = false, isPaused = false)
            }
        })
    }

    fun checkLanguageVoiceAvailability(
        language: TutorLanguage,
        gender: TutorVoiceGender
    ): VoiceAvailability {
        val engine = tts ?: return VoiceAvailability.TextOnlyFallback(
            "Speech synthesizer not initialized; text teaching active."
        )
        if (!_state.value.isTtsInitialized) {
            return VoiceAvailability.Checking
        }

        val resolvedLang = if (language.code == "auto") IndianLanguagesCatalog.ENGLISH else language
        val locale = Locale.forLanguageTag(resolvedLang.bcp47Tag)
        val availabilityCode = try {
            engine.isLanguageAvailable(locale)
        } catch (_: Exception) {
            TextToSpeech.LANG_NOT_SUPPORTED
        }

        return when {
            availabilityCode >= TextToSpeech.LANG_AVAILABLE -> {
                val matchedVoice = selectBestVoice(engine, locale, gender)
                val voiceDesc = if (matchedVoice != null) {
                    "${resolvedLang.name} (${gender.label.substringBefore(" ")})"
                } else {
                    "${resolvedLang.name} (System Voice)"
                }
                VoiceAvailability.Ready(voiceDesc)
            }
            availabilityCode == TextToSpeech.LANG_MISSING_DATA -> {
                VoiceAvailability.TextOnlyFallback(
                    "Voice pack for ${resolvedLang.name} is not installed on this device. Showing clear text teaching instead."
                )
            }
            else -> {
                VoiceAvailability.TextOnlyFallback(
                    "Spoken ${resolvedLang.name} voice is unavailable on this device's TTS engine. Full ${resolvedLang.name} text teaching is active."
                )
            }
        }
    }

    private fun selectBestVoice(
        engine: TextToSpeech,
        locale: Locale,
        gender: TutorVoiceGender
    ): Voice? {
        val voices = try {
            engine.voices.orEmpty()
        } catch (_: Exception) {
            emptySet()
        }
        if (voices.isEmpty()) return null

        val langMatches = voices.filter {
            it.locale.language.equals(locale.language, ignoreCase = true)
        }
        if (langMatches.isEmpty()) return null

        val targetHint = if (gender == TutorVoiceGender.MALE) "male" else "female"
        val altHint = if (gender == TutorVoiceGender.MALE) listOf("-m-", "_m_", "man", "male")
        else listOf("-f-", "_f_", "woman", "female")

        val gendered = langMatches.firstOrNull { v ->
            val n = v.name.lowercase()
            targetHint in n || altHint.any { it in n } ||
                v.features.any { f -> targetHint in f.lowercase() }
        }
        return gendered ?: langMatches.firstOrNull { !it.isNetworkConnectionRequired } ?: langMatches.firstOrNull()
    }

    fun configureTtsVoice(
        language: TutorLanguage,
        gender: TutorVoiceGender,
        style: TutorVoiceStyle,
        rate: Float
    ) {
        activeLanguage = language
        activeGender = gender
        activeStyle = style
        activeRate = rate.coerceIn(0.65f, 1.45f)

        val engine = tts
        val availability = checkLanguageVoiceAvailability(language, gender)
        _state.value = _state.value.copy(
            currentRate = activeRate,
            voiceAvailability = availability
        )

        if (engine == null || !_state.value.isTtsInitialized) return

        val resolvedLang = if (language.code == "auto") IndianLanguagesCatalog.ENGLISH else language
        val locale = Locale.forLanguageTag(resolvedLang.bcp47Tag)
        if (availability is VoiceAvailability.Ready) {
            try {
                engine.language = locale
                selectBestVoice(engine, locale, gender)?.let { engine.voice = it }
            } catch (e: Exception) {
                Log.w(TAG, "Could not bind specific voice", e)
            }
        }

        // Subtle pitch calibration (never overrides device volume)
        val pitchBase = style.pitch + if (gender == TutorVoiceGender.MALE) -0.10f else 0.04f
        engine.setPitch(pitchBase.coerceIn(0.75f, 1.25f))
        engine.setSpeechRate(activeRate)
    }

    fun speak(
        text: String,
        language: TutorLanguage,
        gender: TutorVoiceGender,
        style: TutorVoiceStyle,
        rate: Float
    ) {
        val clean = sanitizeForSpeech(text)
        if (clean.isBlank()) return

        lastFullText = clean
        sentences = splitIntoSentences(clean)
        currentIdx = 0
        configureTtsVoice(language, gender, style, rate)

        if (_state.value.voiceAvailability !is VoiceAvailability.Ready) {
            _state.value = _state.value.copy(
                isSpeaking = false,
                isPaused = false,
                hasSpokenBefore = true
            )
            return
        }

        enqueueFromIndex(0)
    }

    private fun enqueueFromIndex(startIndex: Int) {
        val engine = tts ?: return
        if (!_state.value.isTtsInitialized || sentences.isEmpty()) return

        engine.stop()
        val safeStart = startIndex.coerceIn(0, sentences.lastIndex)
        currentIdx = safeStart

        _state.value = _state.value.copy(
            isSpeaking = true,
            isPaused = false,
            hasSpokenBefore = true,
            currentSentenceIndex = safeStart,
            totalSentences = sentences.size
        )

        for (i in safeStart until sentences.size) {
            val mode = if (i == safeStart) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(sentences[i], mode, null, "sent_$i")
            if (i < sentences.lastIndex) {
                // Natural brief teacher pause between sentences
                engine.playSilentUtterance(180L, TextToSpeech.QUEUE_ADD, "pause_$i")
            }
        }
    }

    fun pause() {
        tts?.stop()
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = sentences.isNotEmpty()
        )
    }

    fun resume() {
        if (sentences.isEmpty() && lastFullText.isNotBlank()) {
            sentences = splitIntoSentences(lastFullText)
        }
        if (sentences.isNotEmpty()) {
            enqueueFromIndex(currentIdx)
        }
    }

    fun stop() {
        tts?.stop()
        currentIdx = 0
        _state.value = _state.value.copy(
            isSpeaking = false,
            isPaused = false,
            currentSentenceIndex = 0
        )
    }

    fun repeat() {
        if (lastFullText.isNotBlank()) {
            speak(lastFullText, activeLanguage, activeGender, activeStyle, activeRate)
        }
    }

    fun adjustRate(delta: Float): Float {
        val next = (activeRate + delta).coerceIn(0.65f, 1.45f)
        activeRate = next
        tts?.setSpeechRate(next)
        _state.value = _state.value.copy(currentRate = next)
        if (_state.value.isSpeaking && sentences.isNotEmpty()) {
            enqueueFromIndex(currentIdx)
        }
        return next
    }

    // Push-to-talk SpeechRecognizer (never listens in background)
    fun startListening(
        language: TutorLanguage,
        onResultText: (String) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            _state.value = _state.value.copy(
                isListening = false,
                sttSupported = false,
                sttError = "On-device voice input is unavailable. You can type your question anytime."
            )
            return
        }

        // Pause TTS so tutor stops speaking while student talks
        if (_state.value.isSpeaking) pause()

        try {
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
            speechRecognizer = recognizer

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    _state.value = _state.value.copy(isListening = true, sttError = null)
                }

                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    _state.value = _state.value.copy(isListening = false)
                }

                override fun onError(error: Int) {
                    val msg = when (error) {
                        SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that. Please try speaking again or type below."
                        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech detected. Tap the mic when ready."
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission is required for voice questions."
                        SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                            "Speech service offline or slow. Type your question below."
                        else -> "Voice input paused (code $error). You can type your question below."
                    }
                    _state.value = _state.value.copy(isListening = false, sttError = msg)
                }

                override fun onResults(results: Bundle?) {
                    _state.value = _state.value.copy(isListening = false, sttError = null)
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val spoken = matches?.firstOrNull().orEmpty().trim()
                    if (spoken.isNotBlank()) {
                        onResultText(spoken)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })

            val resolved = if (language.code == "auto") IndianLanguagesCatalog.ENGLISH else language
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, resolved.bcp47Tag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            }
            _state.value = _state.value.copy(isListening = true, sttError = null)
            recognizer.startListening(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start SpeechRecognizer", e)
            _state.value = _state.value.copy(
                isListening = false,
                sttError = "Could not start voice input. Please type your question."
            )
        }
    }

    fun stopListening() {
        try {
            speechRecognizer?.stopListening()
        } catch (_: Exception) {
        }
        _state.value = _state.value.copy(isListening = false)
    }

    fun clearSttError() {
        _state.value = _state.value.copy(sttError = null)
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
            speechRecognizer?.destroy()
        } catch (_: Exception) {
        }
        tts = null
        speechRecognizer = null
    }

    companion object {
        fun sanitizeForSpeech(raw: String): String {
            return raw
                .replace(Regex("```[\\s\\S]*?```"), " code example on screen ")
                .replace(Regex("[*_`#>]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        fun splitIntoSentences(text: String): List<String> {
            if (text.isBlank()) return emptyList()
            return text
                .split(Regex("(?<=[.!?।॥])\\s+"))
                .map { it.trim() }
                .filter { it.isNotBlank() }
        }
    }
}
