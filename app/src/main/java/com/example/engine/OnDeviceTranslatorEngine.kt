package com.example.engine

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Lightweight wrapper around ML Kit On-Device Translation.
 * Language packs (~30 MB each) are downloaded on demand instead of inflating the APK.
 */
class OnDeviceTranslatorEngine {

    private var cachedTranslator: Translator? = null
    private var cachedPair: Pair<String, String>? = null
    private val modelManager = RemoteModelManager.getInstance()

    suspend fun isModelDownloaded(languageCode: String): Boolean {
        val mlCode = TranslateLanguage.fromLanguageTag(languageCode) ?: return false
        val model = TranslateRemoteModel.Builder(mlCode).build()
        return runCatching { modelManager.isModelDownloaded(model).awaitTask() }.getOrDefault(false)
    }

    suspend fun ensureModelDownloaded(languageCode: String, requireWifi: Boolean = false): Result<Unit> {
        val mlCode = TranslateLanguage.fromLanguageTag(languageCode)
            ?: return Result.failure(IllegalArgumentException("Unsupported language: $languageCode"))
        val model = TranslateRemoteModel.Builder(mlCode).build()
        val conditions = DownloadConditions.Builder().apply {
            if (requireWifi) requireWifi()
        }.build()
        return runCatching {
            modelManager.download(model, conditions).awaitTask()
            Unit
        }
    }

    /**
     * Translates text using the on-device ML Kit model, downloading if needed.
     * Falls back cleanly with a Result.failure when offline without the model pack.
     */
    suspend fun translate(
        text: String,
        sourceLang: String,
        targetLang: String,
        allowDownload: Boolean = true
    ): Result<String> {
        val clean = text.trim()
        if (clean.isEmpty()) return Result.success("")
        if (sourceLang.equals(targetLang, ignoreCase = true)) return Result.success(clean)

        val src = TranslateLanguage.fromLanguageTag(sourceLang)
            ?: return Result.failure(IllegalArgumentException("Unsupported source: $sourceLang"))
        val dst = TranslateLanguage.fromLanguageTag(targetLang)
            ?: return Result.failure(IllegalArgumentException("Unsupported target: $targetLang"))

        val translator = getOrCreateTranslator(src, dst)
        return runCatching {
            if (allowDownload) {
                val conditions = DownloadConditions.Builder().build()
                translator.downloadModelIfNeeded(conditions).awaitTask()
            }
            translator.translate(clean).awaitTask()
        }
    }

    private fun getOrCreateTranslator(src: String, dst: String): Translator {
        val pair = src to dst
        val existing = cachedTranslator
        if (existing != null && cachedPair == pair) return existing

        existing?.close()
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(src)
            .setTargetLanguage(dst)
            .build()
        return Translation.getClient(options).also {
            cachedTranslator = it
            cachedPair = pair
        }
    }

    fun close() {
        cachedTranslator?.close()
        cachedTranslator = null
        cachedPair = null
    }
}

/**
 * Tiny zero-dependency await extension for Google Play Services Task<T>.
 */
internal suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { exception ->
        if (cont.isActive) cont.resumeWithException(exception)
    }
    addOnCanceledListener {
        cont.cancel()
    }
}
