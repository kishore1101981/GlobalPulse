package com.example.util

import java.time.ZoneId

/**
 * Resolves an IANA ZoneId and friendly region label from GPS coordinates
 * or an ISO country code returned by Android's Geocoder.
 */
data class DetectedTimeZoneInfo(
    val zoneId: ZoneId,
    val label: String,
    val shortBadge: String,
    val isFromGps: Boolean
)

object LocationTimeZoneResolver {

    fun fromCoordinates(
        lat: Double,
        lon: Double,
        cityHint: String? = null,
        countryCode: String? = null
    ): DetectedTimeZoneInfo {
        val code = countryCode?.uppercase()?.trim().orEmpty()
        val zonePair: Pair<String, String> = when {
            // India (Chennai, Bengaluru, Hyderabad, Mumbai, Delhi, etc.)
            code == "IN" || (lat in 6.0..37.5 && lon in 68.0..97.5) -> {
                val city = cityHint?.takeIf { it.isNotBlank() } ?: when {
                    lat in 12.0..14.5 && lon in 79.0..81.5 -> "Chennai"
                    lat in 12.5..13.5 && lon in 77.0..78.5 -> "Bengaluru"
                    lat in 17.0..18.0 && lon in 78.0..79.0 -> "Hyderabad"
                    lat in 18.5..19.5 && lon in 72.5..73.5 -> "Mumbai"
                    lat in 28.0..29.2 && lon in 76.5..77.6 -> "New Delhi"
                    else -> "India"
                }
                "Asia/Kolkata" to city
            }
            // UAE
            code == "AE" || (lat in 22.5..26.5 && lon in 51.0..56.5) -> "Asia/Dubai" to (cityHint ?: "Dubai")
            // Qatar
            code == "QA" || (lat in 24.4..26.2 && lon in 50.6..51.7) -> "Asia/Qatar" to (cityHint ?: "Doha")
            // Sri Lanka
            code == "LK" || (lat in 5.8..9.9 && lon in 79.5..81.9) -> "Asia/Colombo" to (cityHint ?: "Colombo")
            // Singapore
            code == "SG" || (lat in 1.1..1.5 && lon in 103.6..104.1) -> "Asia/Singapore" to (cityHint ?: "Singapore")
            // Malaysia
            code == "MY" || (lat in 1.0..7.0 && lon in 99.6..104.6) -> "Asia/Kuala_Lumpur" to (cityHint ?: "Kuala Lumpur")
            // Thailand
            code == "TH" || (lat in 5.6..20.5 && lon in 97.3..105.6) -> "Asia/Bangkok" to (cityHint ?: "Bangkok")
            // Japan
            code == "JP" || (lat in 30.0..46.0 && lon in 129.0..146.0) -> "Asia/Tokyo" to (cityHint ?: "Tokyo")
            // South Korea
            code == "KR" || (lat in 33.0..39.0 && lon in 124.5..131.0) -> "Asia/Seoul" to (cityHint ?: "Seoul")
            // Hong Kong / Macau / China
            code == "HK" || (lat in 22.1..22.6 && lon in 113.8..114.5) -> "Asia/Hong_Kong" to (cityHint ?: "Hong Kong")
            code == "CN" || (lat in 18.0..54.0 && lon in 73.5..135.0) -> "Asia/Shanghai" to (cityHint ?: "China")
            // Australia
            code == "AU" -> {
                if (lon < 129.0) "Australia/Perth" to (cityHint ?: "Perth")
                else "Australia/Sydney" to (cityHint ?: "Sydney")
            }
            // United Kingdom
            code == "GB" || (lat in 49.8..60.9 && lon in -8.7..1.8) -> "Europe/London" to (cityHint ?: "London")
            // Continental Europe (Western / Central)
            code in setOf("DE", "FR", "IT", "ES", "NL", "CH", "AT", "BE", "SE", "NO", "DK", "PL") ->
                "Europe/Berlin" to (cityHint ?: "Europe")
            // Brazil
            code == "BR" -> "America/Sao_Paulo" to (cityHint ?: "São Paulo")
            // Canada
            code == "CA" -> {
                if (lon < -114.0) "America/Vancouver" to (cityHint ?: "Vancouver")
                else "America/Toronto" to (cityHint ?: "Toronto")
            }
            // United States
            code == "US" || (lat in 24.0..50.0 && lon in -125.0..-66.0) -> {
                when {
                    lon <= -114.0 -> "America/Los_Angeles" to (cityHint ?: "US West")
                    lon <= -101.0 -> "America/Denver" to (cityHint ?: "US Mountain")
                    lon <= -86.0 -> "America/Chicago" to (cityHint ?: "US Central")
                    else -> "America/New_York" to (cityHint ?: "US East")
                }
            }
            else -> {
                // Longitude-based fallback to Etc/GMT offset rounded to nearest hour
                val offsetHours = kotlin.math.round(lon / 15.0).toInt().coerceIn(-12, 14)
                val zoneStr = when {
                    offsetHours == 0 -> "UTC"
                    offsetHours > 0 -> "Etc/GMT-$offsetHours"
                    else -> "Etc/GMT+${kotlin.math.abs(offsetHours)}"
                }
                zoneStr to (cityHint ?: "Local Area")
            }
        }

        val resolvedZone = runCatching { ZoneId.of(zonePair.first) }.getOrElse { ZoneId.systemDefault() }
        return DetectedTimeZoneInfo(
            zoneId = resolvedZone,
            label = zonePair.second,
            shortBadge = shortAbbrev(resolvedZone),
            isFromGps = true
        )
    }

    fun fromSystemDefault(): DetectedTimeZoneInfo {
        val zone = runCatching { ZoneId.systemDefault() }.getOrElse { ZoneId.of("UTC") }
        val city = zone.id.substringAfterLast('/').replace('_', ' ')
        return DetectedTimeZoneInfo(
            zoneId = zone,
            label = city,
            shortBadge = shortAbbrev(zone),
            isFromGps = false
        )
    }

    fun shortAbbrev(zoneId: ZoneId): String = when (zoneId.id) {
        "Asia/Kolkata", "Asia/Calcutta" -> "IST"
        "Asia/Dubai" -> "GST"
        "Asia/Qatar" -> "AST"
        "Asia/Singapore" -> "SGT"
        "Asia/Kuala_Lumpur" -> "MYT"
        "Asia/Bangkok" -> "ICT"
        "Asia/Tokyo" -> "JST"
        "Asia/Seoul" -> "KST"
        "Asia/Hong_Kong" -> "HKT"
        "Asia/Shanghai" -> "CST"
        "Asia/Colombo" -> "IST"
        "Europe/London" -> "GMT"
        "Europe/Berlin", "Europe/Paris" -> "CET"
        "America/New_York", "America/Toronto" -> "EST"
        "America/Chicago" -> "CST"
        "America/Denver" -> "MST"
        "America/Los_Angeles", "America/Vancouver" -> "PST"
        "America/Sao_Paulo" -> "BRT"
        "Australia/Sydney" -> "AEST"
        "Australia/Perth" -> "AWST"
        else -> zoneId.id.substringAfterLast('/').take(3).uppercase()
    }
}
