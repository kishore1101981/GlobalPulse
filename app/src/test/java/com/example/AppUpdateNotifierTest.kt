package com.example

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
    fun parseReleaseJsonPrefersApkAssetUrl() {
        val json = """
            {
              "tag_name": "v1.1.0",
              "html_url": "https://github.com/kishore1101981/PayPannu/releases/tag/v1.1.0",
              "body": "# Release Notes\nSmaller APK and faster splits.",
              "assets": [
                {
                  "name": "checksums.txt",
                  "browser_download_url": "https://github.com/kishore1101981/PayPannu/releases/download/v1.1.0/checksums.txt"
                },
                {
                  "name": "PayPannu-v1.1.0.apk",
                  "browser_download_url": "https://github.com/kishore1101981/PayPannu/releases/download/v1.1.0/PayPannu-v1.1.0.apk"
                }
              ]
            }
        """.trimIndent()

        val release = AppUpdateNotifier.parseReleaseJson(json)
        assertNotNull(release)
        assertEquals("v1.1.0", release!!.tagName)
        assertEquals(
            "https://github.com/kishore1101981/PayPannu/releases/download/v1.1.0/PayPannu-v1.1.0.apk",
            release.downloadUrl
        )
        assertEquals("Smaller APK and faster splits.", release.notes)
    }

    @Test
    fun parseReleaseJsonFallsBackToHtmlUrlWhenNoApkAsset() {
        val json = """
            {
              "tag_name": "v1.2.0",
              "html_url": "https://github.com/kishore1101981/PayPannu/releases/tag/v1.2.0",
              "body": "",
              "assets": []
            }
        """.trimIndent()

        val release = AppUpdateNotifier.parseReleaseJson(json)
        assertNotNull(release)
        assertEquals(
            "https://github.com/kishore1101981/PayPannu/releases/tag/v1.2.0",
            release!!.downloadUrl
        )
    }

    @Test
    fun parseReleaseJsonReturnsNullWhenMissingRequiredFields() {
        assertNull(AppUpdateNotifier.parseReleaseJson("""{"tag_name": "", "html_url": "https://example.com"}"""))
        assertNull(AppUpdateNotifier.parseReleaseJson("not json"))
    }
}
