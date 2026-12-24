package com.example.engine

import android.content.Context
import android.content.Intent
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
 * Supports extended press-and-hold continuous dictation as well as tap-to-speak.
 */
class VoiceSpeechHelper(context: Context) {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var isTtsReady: Boolean = false

    private var isHoldingSession: Boolean = false
    private var activeLocale: String = "en-US"
    private var accumulatedSegments: MutableList<String> = mutableListOf()
    private var currentPartial: String = ""
    private var activeOnResult: ((String) -> Unit)? = null
    private var activeOnError: ((String) -> Unit)? = null
    private var activeOnStateChanged: ((Boolean) -> Unit)? = null

    init {
        runCatching {
            tts = TextToSpeech(appContext) { status ->
                isTtsReady = status == TextToSpeech.SUCCESS
            }
        }
    }

    fun startListening(
        bcp47Locale: String = "en-US",
        holdMode: Boolean = false,
        onResult: (String) -> Unit,
        onError: (String) -> Unit,
        onListeningStateChanged: (Boolean) -> Unit
    ) {
        if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
            onError("Speech recognition unavailable on this device")
            return
        }

        cancelInternal()
        isHoldingSession = holdMode
        activeLocale = bcp47Locale
        accumulatedSegments.clear()
        currentPartial = ""
        activeOnResult = onResult
        activeOnError = onError
        activeOnStateChanged = onListeningStateChanged

        launchRecognizerSegment()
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
                    // Keep listening seamlessly while the user continues holding the Speak button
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
                    activeOnResult?.invoke(combined)
                    return
                }
                val message = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT ->
                        "Network needed for voice recognition"
                    SpeechRecognizer.ERROR_NO_MATCH -> "Didn't catch that — hold longer & speak clearly"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech heard — hold the button while speaking"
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
                    if (combined.isNotBlank()) activeOnResult?.invoke(combined)
                    else activeOnError?.invoke("No speech detected")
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
            // Prevent Android from cutting off long phrases prematurely
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 30_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 8_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 6_000L)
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
     * instead of discarding the recorded audio.
     */
    fun finishListening() {
        isHoldingSession = false
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            speechRecognizer?.stopListening()
        }
        activeOnStateChanged?.invoke(false)
        val combined = buildCombinedTranscript()
        if (combined.isNotBlank()) {
            activeOnResult?.invoke(combined)
        }
    }

    fun stopListening() {
        isHoldingSession = false
        activeOnStateChanged?.invoke(false)
        cancelInternal()
    }

    private fun cancelInternal() {
        mainHandler.removeCallbacksAndMessages(null)
        runCatching {
            speechRecognizer?.cancel()
            speechRecognizer?.destroy()
        }
        speechRecognizer = null
    }

    fun speak(text: String, bcp47Locale: String) {
        if (!isTtsReady || text.isBlank()) return
        runCatching {
            val locale = Locale.forLanguageTag(bcp47Locale)
            tts?.language = locale
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "qp_tts_${System.currentTimeMillis()}")
        }
    }

    fun release() {
        stopListening()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
    }
}
