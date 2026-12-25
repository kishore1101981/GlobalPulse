package com.example.update

import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Exports the currently installed WorldPulse APK into FileProvider's `cache/exports/` directory
 * and launches Android's system share sheet so users can send the APK directly to nearby phones.
 */
object AppApkSharer {

    private const val MIN_APK_BYTES = 50_000L

    fun installedApkSizeLabel(context: Context): String {
        val sourcePath = context.applicationInfo?.publicSourceDir
            ?: context.applicationInfo?.sourceDir
            ?: return ""
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists() || sourceFile.length() < MIN_APK_BYTES) return ""
        val mb = sourceFile.length() / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }

    suspend fun copyInstalledApkToExports(context: Context): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val sourcePath = context.applicationInfo?.publicSourceDir
                ?: context.applicationInfo?.sourceDir
                ?: error("Installed APK path unavailable on this device")
            val sourceFile = File(sourcePath)
            require(sourceFile.exists() && sourceFile.canRead() && sourceFile.length() >= MIN_APK_BYTES) {
                "Unable to read installed APK package"
            }

            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeVer = BuildConfig.VERSION_NAME.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val targetApk = File(exportsDir, "WorldPulse-v$safeVer.apk")

            // Clean stale exported APKs from older versions
            exportsDir.listFiles()?.forEach { existing ->
                if (existing.name.startsWith("WorldPulse-") &&
                    existing.name.endsWith(".apk") &&
                    existing.absolutePath != targetApk.absolutePath
                ) {
                    existing.delete()
                }
            }

            if (!targetApk.exists() || targetApk.length() != sourceFile.length()) {
                sourceFile.copyTo(targetApk, overwrite = true)
            }
            targetApk
        }
    }

    suspend fun shareInstalledApk(context: Context): Result<Boolean> {
        val fileResult = copyInstalledApkToExports(context)
        val apkFile = fileResult.getOrElse { err ->
            return Result.failure(err)
        }
        return withContext(Dispatchers.Main) {
            runCatching {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    apkFile
                )
                val sizeLabel = installedApkSizeLabel(context)
                val shareMessage = buildString {
                    append("Install WorldPulse v${BuildConfig.VERSION_NAME}")
                    if (sizeLabel.isNotBlank()) append(" ($sizeLabel)")
                    append(" — Live Flight Radar, Airport Guide, World Time, Converters & Voice Translator.")
                }
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, "WorldPulse v${BuildConfig.VERSION_NAME} APK")
                    putExtra(Intent.EXTRA_TEXT, shareMessage)
                    clipData = ClipData.newRawUri("WorldPulse v${BuildConfig.VERSION_NAME} APK", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(sendIntent, "Share WorldPulse APK").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(chooser)
                true
            }
        }
    }
}
