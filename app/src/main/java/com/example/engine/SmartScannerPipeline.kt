package com.example.engine

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.example.data.model.ScannedItem
import com.example.data.repository.QuickPocketRepository
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.common.moduleinstall.ModuleInstallRequest
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.UUID

/**
 * End-to-end Smart Camera Menu & Receipt Pipeline:
 * Frame/Photo -> Unbundled ML Kit OCR -> Multi-currency PriceParser ->
 * On-Device ML Kit Translation -> Offline Currency Conversion.
 */
class SmartScannerPipeline(
    private val translatorEngine: OnDeviceTranslatorEngine
) {
    // Lazily created only when Scan mode actually runs so app startup never triggers
    // MobileVisionBase preload errors while Play Services downloads the optional OCR module.
    private var recognizer: TextRecognizer? = null

    private fun getOrCreateRecognizer(): TextRecognizer {
        return recognizer ?: TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .also { recognizer = it }
    }

    /**
     * Checks whether the unbundled Play Services OCR module is installed and requests
     * an install if missing. Returns true when ready to scan immediately.
     */
    suspend fun ensureOcrModuleReady(context: Context): Boolean {
        return runCatching {
            val moduleInstallClient = ModuleInstall.getClient(context)
            val optionalApi = getOrCreateRecognizer()
            val availability = moduleInstallClient
                .areModulesAvailable(optionalApi)
                .awaitTask()
            if (availability.areModulesAvailable()) {
                true
            } else {
                val request = ModuleInstallRequest.newBuilder()
                    .addApi(optionalApi)
                    .build()
                moduleInstallClient.installModules(request).awaitTask()
                false
            }
        }.getOrDefault(false)
    }

    fun isModuleDownloadingError(throwable: Throwable): Boolean {
        return throwable is MlKitException && (
            throwable.errorCode == MlKitException.UNAVAILABLE ||
                throwable.message?.contains("optional module", ignoreCase = true) == true
            )
    }

    data class ScanOutput(
        val rawText: String,
        val items: List<ScannedItem>,
        val usedTranslationFallback: Boolean
    )

    @OptIn(ExperimentalGetImage::class)
    suspend fun analyzeImageProxy(
        imageProxy: ImageProxy,
        fallbackForeignCurrency: String,
        homeCurrency: String,
        sourceLang: String,
        targetLang: String,
        ratesFromUsd: Map<String, Double>
    ): Result<ScanOutput> {
        val mediaImage = imageProxy.image ?: return Result.failure(
            IllegalStateException("Camera frame has no image buffer")
        )
        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        return processInputImage(
            inputImage = inputImage,
            fallbackForeignCurrency = fallbackForeignCurrency,
            homeCurrency = homeCurrency,
            sourceLang = sourceLang,
            targetLang = targetLang,
            ratesFromUsd = ratesFromUsd
        )
    }

    suspend fun analyzeUri(
        context: Context,
        uri: Uri,
        fallbackForeignCurrency: String,
        homeCurrency: String,
        sourceLang: String,
        targetLang: String,
        ratesFromUsd: Map<String, Double>
    ): Result<ScanOutput> {
        return runCatching {
            InputImage.fromFilePath(context, uri)
        }.fold(
            onSuccess = { inputImage ->
                processInputImage(
                    inputImage = inputImage,
                    fallbackForeignCurrency = fallbackForeignCurrency,
                    homeCurrency = homeCurrency,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    ratesFromUsd = ratesFromUsd
                )
            },
            onFailure = { Result.failure(it) }
        )
    }

    suspend fun parseAndTranslateRawText(
        rawText: String,
        fallbackForeignCurrency: String,
        homeCurrency: String,
        sourceLang: String,
        targetLang: String,
        ratesFromUsd: Map<String, Double>
    ): ScanOutput {
        val parsedLines = PriceParser.parseMenuText(rawText, fallbackForeignCurrency)
        var fallbackUsed = false

        val items = parsedLines.map { line ->
            val translated = if (sourceLang.equals(targetLang, ignoreCase = true)) {
                line.label
            } else {
                translatorEngine.translate(
                    text = line.label,
                    sourceLang = sourceLang,
                    targetLang = targetLang,
                    allowDownload = false
                ).getOrElse {
                    fallbackUsed = true
                    line.label
                }
            }

            val convertedHome = QuickPocketRepository.convert(
                amount = line.amount,
                fromCurrency = line.currencyCode,
                toCurrency = homeCurrency,
                ratesFromUsd = ratesFromUsd
            )

            ScannedItem(
                id = UUID.randomUUID().toString(),
                originalText = line.label,
                translatedText = translated,
                detectedPrice = line.amount,
                detectedCurrency = line.currencyCode,
                convertedHomePrice = convertedHome,
                homeCurrency = homeCurrency
            )
        }

        return ScanOutput(
            rawText = rawText,
            items = items,
            usedTranslationFallback = fallbackUsed
        )
    }

    private suspend fun processInputImage(
        inputImage: InputImage,
        fallbackForeignCurrency: String,
        homeCurrency: String,
        sourceLang: String,
        targetLang: String,
        ratesFromUsd: Map<String, Double>
    ): Result<ScanOutput> {
        return runCatching {
            val visionText = getOrCreateRecognizer().process(inputImage).awaitTask()
            parseAndTranslateRawText(
                rawText = visionText.text,
                fallbackForeignCurrency = fallbackForeignCurrency,
                homeCurrency = homeCurrency,
                sourceLang = sourceLang,
                targetLang = targetLang,
                ratesFromUsd = ratesFromUsd
            )
        }
    }

    fun close() {
        recognizer?.close()
        recognizer = null
    }
}
