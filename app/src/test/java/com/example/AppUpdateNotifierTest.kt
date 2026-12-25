package com.example

import android.app.job.JobScheduler
import androidx.test.core.app.ApplicationProvider
import com.example.update.AppUpdateNotifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppUpdateNotifierTest {

    @Test
    fun isNewerVersionHandlesSemverAndVPrefix() {
        assertTrue(AppUpdateNotifier.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(AppUpdateNotifier.isNewerVersion("v2.0.0", "1.9.9"))
        assertTrue(AppUpdateNotifier.isNewerVersion("1.2", "1.1.9"))
        assertFalse(AppUpdateNotifier.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(AppUpdateNotifier.isNewerVersion("1.0.0", "v1.0.1"))
        assertFalse(AppUpdateNotifier.isNewerVersion("invalid", "1.0.0"))
    }

    @Test
    fun parseReleaseJsonPrefersApkAssetUrlAndExtractsMetadata() {
        val json = """
            {
              "tag_name": "v1.1.0",
              "published_at": "2026-12-23T08:30:00Z",
              "html_url": "https://github.com/kishore1101981/WorldPulse/releases/tag/v1.1.0",
              "body": "# Release Notes\nAPK Size: **11.1 MB**\n### Features\n- Added full-screen update UI\n- Faster group splits\n**Full Changelog:** v1.0.1...v1.1.0",
              "assets": [
                {
                  "name": "checksums.txt",
                  "size": 120,
                  "browser_download_url": "https://github.com/kishore1101981/WorldPulse/releases/download/v1.1.0/checksums.txt"
                },
                {
                  "name": "WorldPulse-v1.1.0.apk",
                  "size": 11643914,
                  "browser_download_url": "https://github.com/kishore1101981/WorldPulse/releases/download/v1.1.0/WorldPulse-v1.1.0.apk"
                }
              ]
            }
        """.trimIndent()

        val release = AppUpdateNotifier.parseReleaseJson(json)
        assertNotNull(release)
        assertEquals("v1.1.0", release!!.tagName)
        assertEquals("2026-12-23", release.publishedDate)
        assertEquals(11643914L, release.assetSizeBytes)
        assertTrue(release.isDirectApk)
        assertEquals("11.1 MB", AppUpdateNotifier.formatMegabytes(release.assetSizeBytes))
        assertEquals(
            "https://github.com/kishore1101981/WorldPulse/releases/download/v1.1.0/WorldPulse-v1.1.0.apk",
            release.downloadUrl
        )
        assertEquals(
            listOf("Added full-screen update UI", "Faster group splits"),
            release.changelogItems
        )
        assertEquals("Added full-screen update UI", release.notes)
    }

    @Test
    fun parseReleaseJsonFallsBackToHtmlUrlWhenNoApkAsset() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "html_url": "https://github.com/kishore1101981/WorldPulse/releases/tag/v1.2.0",
              "body": "",
              "assets": []
            }
        """.trimIndent()

        val release = AppUpdateNotifier.parseReleaseJson(json)
        assertNotNull(release)
        assertFalse(release!!.isDirectApk)
        assertEquals(0L, release.assetSizeBytes)
        assertEquals("", AppUpdateNotifier.formatMegabytes(release.assetSizeBytes))
        assertEquals(
            "https://github.com/kishore1101981/WorldPulse/releases/tag/v1.2.0",
            release.downloadUrl
        )
    }

    @Test
    fun parseReleaseJsonTreatsNullBodyAsEmpty() {
        val json = """
            {
              "tag_name": "v1.0.4",
              "html_url": "https://github.com/kishore1101981/PayPannu/releases/tag/v1.0.4",
              "body": null,
              "assets": []
            }
        """.trimIndent()

        val release = AppUpdateNotifier.parseReleaseJson(json)
        assertNotNull(release)
        assertEquals("", release!!.notes)
        assertTrue(release.changelogItems.isEmpty())
    }

    @Test
    fun getCachedApkIfValidRequiresDirectApkAndMatchingSize() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        val updatesDir = File(ctx.cacheDir, "updates").apply { mkdirs() }
        val apkFile = File(updatesDir, "WorldPulse-v1.0.6.apk")
        apkFile.writeBytes(ByteArray(120_000) { 1 })

        val matching = AppUpdateNotifier.ReleaseInfo(
            tagName = "v1.0.6",
            htmlUrl = "https://example.com",
            downloadUrl = "https://example.com/app.apk",
            notes = "",
            assetSizeBytes = 120_000L,
            isDirectApk = true
        )
        assertNotNull(AppUpdateNotifier.getCachedApkIfValid(ctx, matching))

        val mismatched = matching.copy(assetSizeBytes = 250_000L)
        assertNull(AppUpdateNotifier.getCachedApkIfValid(ctx, mismatched))
        apkFile.delete()
    }

    @Test
    fun schedulePeriodicChecksRegistersJobSchedulerJob() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        AppUpdateNotifier.schedulePeriodicChecks(ctx, forceReschedule = true)
        val scheduler = ctx.getSystemService(JobScheduler::class.java)
        assertNotNull(scheduler)
        assertTrue(scheduler!!.allPendingJobs.isNotEmpty())
    }

    @Test
    fun parseReleaseJsonReturnsNullWhenMissingRequiredFields() {
        assertNull(AppUpdateNotifier.parseReleaseJson("""{"tag_name": "", "html_url": "https://example.com"}"""))
        assertNull(AppUpdateNotifier.parseReleaseJson("not json"))
    }

    @Test
    fun autoUpdateTogglePersistsAndControlsScheduledChecks() {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        AppUpdateNotifier.setAutoUpdateEnabled(ctx, true)
        assertTrue(AppUpdateNotifier.isAutoUpdateEnabled(ctx))

        AppUpdateNotifier.setAutoUpdateEnabled(ctx, false)
        assertFalse(AppUpdateNotifier.isAutoUpdateEnabled(ctx))
        assertFalse(AppUpdateNotifier.shouldRunResumeCheck(ctx))

        AppUpdateNotifier.setAutoUpdateEnabled(ctx, true)
        assertTrue(AppUpdateNotifier.isAutoUpdateEnabled(ctx))
    }

    @Test
    fun releasesPagePointsToWorldPulse() {
        assertEquals(
            "https://github.com/kishore1101981/WorldPulse/releases",
            AppUpdateNotifier.RELEASES_PAGE_URL
        )
    }
}
