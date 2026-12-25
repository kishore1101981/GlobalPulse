package com.example.update

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Zero-dependency GitHub Releases update checker, APK downloader, installer launcher,
 * and status-bar notifier for WorldPulse.
 */
object AppUpdateNotifier {

    const val ACTION_CHECK_UPDATE = "com.example.action.CHECK_APP_UPDATE"
    const val DEEP_LINK_UPDATE = "quickpocket://mode/update"
    const val DEEP_LINK_UPDATE_INSTALL = "quickpocket://mode/update?auto=1"
    private const val CHANNEL_ID = "worldpulse_app_updates"
    private const val NOTIFICATION_ID = 9901
    private const val REQUEST_CODE_ALARM = 9902
    private const val REQUEST_CODE_INSTALL_ACTION = 9903
    private const val JOB_ID_UPDATE_CHECK = 9904
    private const val PREFS_NAME = "worldpulse_update_prefs"
    private const val KEY_LAST_NOTIFIED_TAG = "last_notified_tag"
    private const val KEY_LAST_CHECK_MS = "last_check_ms"
    private const val KEY_AUTO_UPDATE_ENABLED = "auto_update_enabled"
    private const val RESUME_CHECK_COOLDOWN_MS = 45 * 1000L
    private const val PERIODIC_INTERVAL_MS = 15 * 60 * 1000L
    private const val MIN_VALID_APK_BYTES = 100_000L
    const val RELEASES_PAGE_URL = "https://github.com/kishore1101981/PayPannu/releases"
    private val RELEASE_API_ENDPOINTS = listOf(
        "https://api.github.com/repos/kishore1101981/PayPannu/releases/latest",
        "https://api.github.com/repos/kishore1101981/WorldPulse/releases/latest"
    )
    private const val TAG = "AppUpdateNotifier"
    private const val MAX_REDIRECTS = 5

    data class ReleaseInfo(
        val tagName: String,
        val htmlUrl: String,
        val downloadUrl: String,
        val notes: String,
        val assetSizeBytes: Long = 0L,
        val publishedDate: String = "",
        val changelogItems: List<String> = emptyList(),
        val isDirectApk: Boolean = false
    )

    fun isAutoUpdateEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_UPDATE_ENABLED, true)
    }

    fun setAutoUpdateEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_AUTO_UPDATE_ENABLED, enabled).apply()
        if (enabled) {
            schedulePeriodicChecks(context, forceReschedule = true)
        } else {
            cancelPeriodicChecks(context)
        }
    }

    fun getLastCheckMillis(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_LAST_CHECK_MS, 0L)
    }

    fun schedulePeriodicChecks(context: Context, forceReschedule: Boolean = false) {
        if (!isAutoUpdateEnabled(context)) return
        scheduleJobCheck(context, forceReschedule)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AppUpdateReceiver::class.java).apply {
            action = ACTION_CHECK_UPDATE
        }
        if (!forceReschedule) {
            val existing = PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_ALARM,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (existing != null) return
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val firstTrigger = System.currentTimeMillis() + PERIODIC_INTERVAL_MS
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            firstTrigger,
            PERIODIC_INTERVAL_MS,
            pendingIntent
        )
    }

    fun cancelPeriodicChecks(context: Context) {
        val scheduler = context.getSystemService(JobScheduler::class.java)
        runCatching { scheduler?.cancel(JOB_ID_UPDATE_CHECK) }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AppUpdateReceiver::class.java).apply {
            action = ACTION_CHECK_UPDATE
        }
        val existing = PendingIntent.getBroadcast(
            context,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            alarmManager.cancel(existing)
            existing.cancel()
        }
    }

    private fun scheduleJobCheck(context: Context, forceReschedule: Boolean) {
        val scheduler = context.getSystemService(JobScheduler::class.java) ?: return
        val existing = scheduler.allPendingJobs.any { it.id == JOB_ID_UPDATE_CHECK }
        if (existing && !forceReschedule) return
        val job = JobInfo.Builder(
            JOB_ID_UPDATE_CHECK,
            ComponentName(context, UpdateCheckJobService::class.java)
        )
            .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
            .setPeriodic(PERIODIC_INTERVAL_MS)
            .setPersisted(true)
            .build()
        runCatching { scheduler.schedule(job) }
    }

    fun shouldRunResumeCheck(context: Context): Boolean {
        if (!isAutoUpdateEnabled(context)) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val lastCheck = prefs.getLong(KEY_LAST_CHECK_MS, 0L)
        return (System.currentTimeMillis() - lastCheck) >= RESUME_CHECK_COOLDOWN_MS
    }

    suspend fun checkAndNotify(
        context: Context,
        forceCheck: Boolean = false,
        preDownload: Boolean = true
    ): ReleaseInfo? =
        withContext(Dispatchers.IO) {
            if (!forceCheck && !isAutoUpdateEnabled(context)) {
                return@withContext null
            }
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis()).apply()
            val release = fetchLatestRelease() ?: return@withContext null
            if (!isNewerVersion(release.tagName, BuildConfig.VERSION_NAME)) {
                return@withContext null
            }

            // Wait until the APK asset is attached before marking notified or posting the alert
            if (!release.isDirectApk) {
                return@withContext release
            }

            // Pre-download APK silently during background checks so install is 1-tap ready
            if (preDownload && isAutoUpdateEnabled(context) && getCachedApkIfValid(context, release) == null) {
                runCatching {
                    downloadApk(context, release) { _, _ -> }
                }
            }

            val alreadyNotified = prefs.getString(KEY_LAST_NOTIFIED_TAG, null)
            if (!forceCheck && alreadyNotified.equals(release.tagName, ignoreCase = true)) {
                return@withContext release
            }

            if (postUpdateNotification(context, release)) {
                prefs.edit().putString(KEY_LAST_NOTIFIED_TAG, release.tagName).apply()
            }
            release
        }

    fun getCachedApkIfValid(context: Context, release: ReleaseInfo): File? {
        if (!release.isDirectApk) return null
        val updatesDir = File(context.cacheDir, "updates")
        val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val file = File(updatesDir, "WorldPulse-$safeTag.apk")
        if (!file.exists() || !file.isFile) return null
        val len = file.length()
        if (len < MIN_VALID_APK_BYTES) return null
        if (release.assetSizeBytes > 0L && len != release.assetSizeBytes) return null
        return file
    }

    fun fetchLatestRelease(): ReleaseInfo? {
        var bestRelease: ReleaseInfo? = null
        for (endpoint in RELEASE_API_ENDPOINTS) {
            val candidate = fetchReleaseFromEndpoint(endpoint) ?: continue
            if (bestRelease == null || isNewerVersion(candidate.tagName, bestRelease.tagName)) {
                bestRelease = candidate
            }
        }
        return bestRelease
    }

    private fun fetchReleaseFromEndpoint(endpointUrl: String): ReleaseInfo? {
        var connection: HttpURLConnection? = null
        return try {
            val url = URL(endpointUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                useCaches = false
                connectTimeout = 6_000
                readTimeout = 6_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("User-Agent", "WorldPulse-Android/${BuildConfig.VERSION_NAME}")
            }
            if (connection.responseCode !in 200..299) {
                return null
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            parseReleaseJson(body)
        } catch (t: Throwable) {
            Log.w(TAG, "Update check skipped for $endpointUrl: ${t.localizedMessage}")
            null
        } finally {
            connection?.disconnect()
        }
    }

    fun parseReleaseJson(jsonString: String): ReleaseInfo? {
        return runCatching {
            val json = JSONObject(jsonString)
            val tag = json.optString("tag_name").trim()
            val htmlUrl = json.optString("html_url").trim()
            if (tag.isEmpty() || htmlUrl.isEmpty()) return null

            val rawBody = if (json.isNull("body")) "" else json.optString("body", "")
            val changelog = parseChangelogLines(rawBody)
            val summary = changelog.firstOrNull().orEmpty().take(120)

            val publishedRaw = json.optString("published_at").trim()
            val publishedDate = if (publishedRaw.length >= 10 && publishedRaw[4] == '-' && publishedRaw[7] == '-') {
                publishedRaw.substring(0, 10)
            } else {
                ""
            }

            var apkUrl = ""
            var apkSize = 0L
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    if (name.endsWith(".apk", ignoreCase = true)) {
                        apkUrl = asset.optString("browser_download_url").trim()
                        apkSize = asset.optLong("size", 0L).coerceAtLeast(0L)
                        break
                    }
                }
            }

            ReleaseInfo(
                tagName = tag,
                htmlUrl = htmlUrl,
                downloadUrl = apkUrl.ifEmpty { htmlUrl },
                notes = summary,
                assetSizeBytes = apkSize,
                publishedDate = publishedDate,
                changelogItems = changelog,
                isDirectApk = apkUrl.isNotEmpty()
            )
        }.getOrNull()
    }

    fun parseChangelogLines(rawBody: String): List<String> {
        return rawBody.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("---") }
            .map { line ->
                line.removePrefix("- ")
                    .removePrefix("* ")
                    .removePrefix("• ")
                    .replace("**", "")
                    .trim()
            }
            .filter {
                it.isNotEmpty() &&
                    !it.equals("null", ignoreCase = true) &&
                    !it.startsWith("APK Size:", ignoreCase = true) &&
                    !it.startsWith("Full Changelog:", ignoreCase = true) &&
                    !it.startsWith("Initial Release:", ignoreCase = true)
            }
            .take(12)
            .toList()
    }

    fun formatMegabytes(bytes: Long): String {
        if (bytes <= 0L) return ""
        val mb = bytes / (1024.0 * 1024.0)
        return String.format(Locale.US, "%.1f MB", mb)
    }

    /**
     * Downloads the release APK into cacheDir/updates while reporting byte progress.
     */
    suspend fun downloadApk(
        context: Context,
        release: ReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val safeTag = release.tagName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val targetFile = File(updatesDir, "WorldPulse-$safeTag.apk")
        val tempFile = File(updatesDir, "WorldPulse-$safeTag.apk.part")

        var connection: HttpURLConnection? = null
        try {
            if (!release.isDirectApk) {
                return@withContext Result.failure(IllegalStateException("No direct APK attached to this release"))
            }

            // Clean old cached APKs except current target
            updatesDir.listFiles()?.forEach { file ->
                if (file.absolutePath != targetFile.absolutePath && file.absolutePath != tempFile.absolutePath) {
                    file.delete()
                }
            }

            connection = openFollowingRedirects(release.downloadUrl)
            if (connection.responseCode !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Download failed (HTTP ${connection.responseCode})")
                )
            }

            val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: release.assetSizeBytes
            var downloaded = 0L
            var lastEmitMillis = 0L

            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmitMillis >= 80L || (totalBytes > 0 && downloaded >= totalBytes)) {
                            lastEmitMillis = now
                            onProgress(downloaded, totalBytes)
                        }
                    }
                    output.flush()
                }
            }

            if (downloaded < 100_000L) {
                tempFile.delete()
                return@withContext Result.failure(IllegalStateException("Downloaded APK file looks incomplete"))
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            onProgress(downloaded, downloaded)
            Result.success(targetFile)
        } catch (t: Throwable) {
            tempFile.delete()
            Result.failure(t)
        } finally {
            connection?.disconnect()
        }
    }

    private fun openFollowingRedirects(initialUrl: String): HttpURLConnection {
        var currentUrl = initialUrl
        repeat(MAX_REDIRECTS) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                instanceFollowRedirects = false
                connectTimeout = 12_000
                readTimeout = 30_000
                setRequestProperty("User-Agent", "WorldPulse-Android/${BuildConfig.VERSION_NAME}")
                setRequestProperty("Accept", "application/octet-stream")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_MOVED_PERM ||
                code == HttpURLConnection.HTTP_MOVED_TEMP ||
                code == HttpURLConnection.HTTP_SEE_OTHER ||
                code == 307 ||
                code == 308
            ) {
                val location = conn.getHeaderField("Location")
                conn.disconnect()
                if (location.isNullOrBlank()) {
                    throw IllegalStateException("Redirect missing Location header")
                }
                currentUrl = URL(URL(currentUrl), location).toString()
            } else {
                return conn
            }
        }
        throw IllegalStateException("Too many redirects while downloading APK")
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallPermissionSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            runCatching { context.startActivity(intent) }
        }
    }

    fun launchApkInstaller(context: Context, apkFile: File): Boolean {
        if (!apkFile.exists() || apkFile.length() < MIN_VALID_APK_BYTES) return false
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openInBrowser(context: Context, url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Compares semantic versions like "v1.2.0" vs "1.1.9".
     */
    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = extractNumericParts(remoteTag)
        val currentParts = extractNumericParts(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false
        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }

    private fun extractNumericParts(version: String): List<Int> {
        val cleaned = version.trim().removePrefix("v").removePrefix("V")
            .substringBefore("-")
            .substringBefore("+")
        return cleaned.split(".")
            .mapNotNull { it.trim().toIntOrNull() }
    }

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "App Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Alerts in the notification bar when a new WorldPulse update is ready."
            }
            nm.createNotificationChannel(channel)
        }
    }

    private fun postUpdateNotification(context: Context, release: ReleaseInfo): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            return false
        }
        ensureChannel(context)
        val openIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(DEEP_LINK_UPDATE_INSTALL)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val installActionIntent = Intent(context, MainActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            data = Uri.parse(DEEP_LINK_UPDATE_INSTALL)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val installPendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_INSTALL_ACTION,
            installActionIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val sizeText = formatMegabytes(release.assetSizeBytes).takeIf { it.isNotEmpty() }?.let { " ($it)" }.orEmpty()
        val message = release.notes.ifBlank {
            "Tap to download & open the install popup for WorldPulse$sizeText."
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_worldpulse)
            .setContentTitle("WorldPulse ${release.tagName} update ready")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(contentPendingIntent)
            .addAction(0, "Install update", installPendingIntent)
            .setAutoCancel(true)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }
}
