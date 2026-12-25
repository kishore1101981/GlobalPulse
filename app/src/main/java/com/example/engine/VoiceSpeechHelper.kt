package com.example.engine

import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Lightweight wrapper over Android's built-in SpeechRecognizer and TextToSpeech APIs.
 * Supports both tap-to-speak (auto-stops when speech ends) and press-and-hold dictation,
 * delivering a single final callback so translations can be spoken immediately.
 */
class VoiceSpeechHelper(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady: Boolean = false
    private var pendingSpeak: Pair<String, String>? = null

    private var isHoldingSession: Boolean = false
    private var finalResultDelivered: Boolean = false
    private var finishFallbackRunnable: Runnable? = null
    private var activeLocale: String = "en-US"
    private var accumulatedSegments: MutableList<String> = mutableListOf()
    private var currentPartial: String = ""
    private var activeOnResult: ((String) -> Unit)? = null
    private var activeOnFinalResult: ((String) -> Unit)? = null
    private var activeOnError: ((String) -> Unit)? = null
    private var activeOnStateChanged: ((Boolean) -> Unit)? = null

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                isTtsReady = status == TextToSpeech.SUCCESS
                if (isTtsReady) {
                    runCatching {
                        tts?.setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build()
                        )
                    }
                    val queued = pendingSpeak
                    pendingSpeak = null
                    if (queued != null) {
                        speak(queued.first, queued.second)
                    }
                }
            }
        }
    }

    fun startListening(
        bcp47Locale: String = "en-US",
        holdMode: Boolean = false,
        onResult: (String) -> Unit,
        onFinalResult: ((String) -> Unit)? = null,
        onError: (String) -> Unit,
        onListeningStateChanged: (Boolean) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onError("Speech recognition unavailable on this device")
            return
        }

        // Silence TTS before opening the mic so the speaker doesn't feed back
        runCatching { tts?.stop() }
        cancelInternal()
        isHoldingSession = holdMode
        finalResultDelivered = false
        activeLocale = bcp47Locale
        accumulatedSegments.clear()
        currentPartial = ""
        activeOnResult = onResult
        activeOnFinalResult = onFinalResult
        activeOnError = onError
        activeOnStateChanged = onListeningStateChanged

        launchRecognizerSegment()
    }

    private fun deliverFinal(transcript: String) {
        if (finalResultDelivered) return
        val cleaned = transcript.trim()
        if (cleaned.isBlank()) return
        finalResultDelivered = true
        finishFallbackRunnable?.let { mainHandler.removeCallbacks(it) }
        finishFallbackRunnable = null
        activeOnResult?.invoke(cleaned)
        activeOnFinalResult?.invoke(cleaned)
    }

    private fun launchRecognizerSegment() {
        runCatching {
            speechRecognizer?.destroy()
        }
        val recognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
        speechRecognizer = recognizer

        recognizer.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                activeOnStateChanged?.invoke(true)
            }

            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                if (!isHoldingSession) {
                    activeOnStateChanged?.invoke(false)
                }
            }

            override fun onError(error: Int) {
                if (isHoldingSession && (
                        error == SpeechRecognizer.ERROR_NO_MATCH ||
                            error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT
                        )
                ) {
                    if (currentPartial.isNotBlank()) {
                        accumulatedSegments.add(currentPartial.trim())
                        currentPartial = ""
                    }
                    mainHandler.postDelayed({
                        if (isHoldingSession) launchRecognizerSegment()
                    }, 90L)
                    return
                }

                isHoldingSession = false
                activeOnStateChanged?.invoke(false)
                val combined = buildCombinedTranscript()
                if (combined.isNotBlank() &&
                    (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT)
                ) {
                    deliverFinal(combined)
                    return
                }
                if (finalResultDelivered) return
                val message = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Network needed for voice recognition"
                    SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that — speak clearly"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard — try again"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Microphone permission needed"
                    else -> "Voice input stopped"
                }
                activeOnError?.invoke(message)
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()?.trim().orEmpty()
                if (best.isNotBlank()) {
                    accumulatedSegments.add(best)
                }
                currentPartial = ""
                val combined = buildCombinedTranscript()

                if (isHoldingSession) {
                    if (combined.isNotBlank()) activeOnResult?.invoke(combined)
                    mainHandler.postDelayed({
                        if (isHoldingSession) launchRecognizerSegment()
                    }, 80L)
                } else {
                    activeOnStateChanged?.invoke(false)
                    if (combined.isNotBlank()) {
                        deliverFinal(combined)
                    } else if (!finalResultDelivered) {
                        activeOnError?.invoke("No speech detected")
                    }
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()?.trim().orEmpty()
                if (partial.isNotBlank()) {
                    currentPartial = partial
                    val combined = buildCombinedTranscript()
                    if (combined.isNotBlank()) {
                        activeOnResult?.invoke(combined)
                    }
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, activeLocale)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            if (isHoldingSession) {
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 30_000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 6_000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 4_000L)
            } else {
                // Snappy end-of-speech detection so translation speaks right after user stops
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 2_000L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1_400L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1_100L)
            }
        }

        runCatching {
            activeOnStateChanged?.invoke(true)
            recognizer.startListening(intent)
        }.onFailure {
            isHoldingSession = false
            activeOnStateChanged?.invoke(false)
            activeOnError?.invoke("Could not start microphone")
        }
    }

    private fun buildCombinedTranscript(): String {
        val parts = accumulatedSegments.toMutableList()
        if (currentPartial.isNotBlank()) {
            parts.add(currentPartial)
        }
        return parts.joinToString(" ").trim()
    }

    /**
     * Gracefully ends active listening on button release so Android delivers final results
     * and triggers immediate translation + speaker playback.
     */
    fun finishListening() {
        isHoldingSession = false
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            speechRecognizer?.stopListening()
        }
        activeOnStateChanged?.invoke(false)
        val combined = buildCombinedTranscript()
        if (combined.isNotBlank() && !finalResultDelivered) {
            val fallback = Runnable {
                val latest = buildCombinedTranscript()
                if (latest.isNotBlank()) deliverFinal(latest)
            }
            finishFallbackRunnable = fallback
            mainHandler.postDelayed(fallback, 450L)
        }
    }

    fun stopListening() {
        isHoldingSession = false
        activeOnStateChanged?.invoke(false)
        cancelInternal()
    }

    private fun cancelInternal() {
        mainHandler.removeCallbacksAndMessages(null)
        finishFallbackRunnable = null
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    fun speak(text: String, bcp47Locale: String) {
        if (text.isBlank()) return
        if (!isTtsReady) {
            pendingSpeak = text to bcp47Locale
            return
        }
        runCatching {
            val locale = Locale.forLanguageTag(bcp47Locale)
            val langResult = tts?.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                // Retry with base language tag (e.g., zh instead of zh-CN if voice pack prefers base)
                val baseTag = bcp47Locale.substringBefore('-')
                if (baseTag.isNotBlank()) {
                    tts?.setLanguage(Locale.forLanguageTag(baseTag))
                }
            }
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "qp_tts_${System.currentTimeMillis()}")
        }
    }

    fun release() {
        stopListening()
        pendingSpeak = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
