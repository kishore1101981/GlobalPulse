package com.example.data.model

import com.example.ui.screens.CountryZone
import java.time.Instant
import java.time.ZoneId
import java.util.Locale

data class CityTimeSeed(
    val country: String,
    val flag: String,
    val city: String,
    val isCapital: Boolean,
    val zoneIdString: String,
    val abbreviation: String,
    val region: String,
    val zoneLabel: String = ""
)

/**
 * Comprehensive global time-zone directory covering 55+ countries with capitals and key cities.
 * Cities within the same country that share the same time zone/offset are grouped automatically
 * into a single CountryZone card; countries spanning multiple time zones (e.g. Indonesia WIB/WITA/WIT,
 * USA, Canada, Australia) present each distinct time zone cleanly.
 */
object WorldTimeDirectory {

    val allCitySeeds: List<CityTimeSeed> = listOf(
        // India
        CityTimeSeed("India", "🇮🇳", "New Delhi", true, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Mumbai", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Bengaluru", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Chennai", false, "Asia/Kolkata", "IST", "Asia"),

        // Germany (same CET/CEST timezone grouped together)
        CityTimeSeed("Germany", "🇩🇪", "Berlin", true, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Frankfurt", false, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Munich", false, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Hamburg", false, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Cologne", false, "Europe/Berlin", "CET/CEST", "Europe"),

        // Indonesia (3 distinct timezones: WIB, WITA, WIT; cities in same zone grouped)
        CityTimeSeed("Indonesia", "🇮🇩", "Jakarta", true, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Surabaya", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Bandung", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Medan", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Bali (Denpasar)", false, "Asia/Makassar", "WITA", "Asia", "WITA"),
        CityTimeSeed("Indonesia", "🇮🇩", "Makassar", false, "Asia/Makassar", "WITA", "Asia", "WITA"),
        CityTimeSeed("Indonesia", "🇮🇩", "Jayapura", false, "Asia/Jayapura", "WIT", "Asia", "WIT"),
        CityTimeSeed("Indonesia", "🇮🇩", "Ambon", false, "Asia/Jayapura", "WIT", "Asia", "WIT"),

        // United States (grouped per zone)
        CityTimeSeed("United States", "🇺🇸", "Washington, D.C.", true, "America/New_York", "EST/EDT", "Americas", "East"),
        CityTimeSeed("United States", "🇺🇸", "New York", false, "America/New_York", "EST/EDT", "Americas", "East"),
        CityTimeSeed("United States", "🇺🇸", "Miami", false, "America/New_York", "EST/EDT", "Americas", "East"),
        CityTimeSeed("United States", "🇺🇸", "Chicago", false, "America/Chicago", "CST/CDT", "Americas", "Central"),
        CityTimeSeed("United States", "🇺🇸", "Dallas", false, "America/Chicago", "CST/CDT", "Americas", "Central"),
        CityTimeSeed("United States", "🇺🇸", "Denver", false, "America/Denver", "MST/MDT", "Americas", "Mountain"),
        CityTimeSeed("United States", "🇺🇸", "San Francisco", false, "America/Los_Angeles", "PST/PDT", "Americas", "West"),
        CityTimeSeed("United States", "🇺🇸", "Los Angeles", false, "America/Los_Angeles", "PST/PDT", "Americas", "West"),
        CityTimeSeed("United States", "🇺🇸", "Seattle", false, "America/Los_Angeles", "PST/PDT", "Americas", "West"),
        CityTimeSeed("United States", "🇺🇸", "Honolulu", false, "Pacific/Honolulu", "HST", "Americas", "Hawaii"),

        // United Kingdom
        CityTimeSeed("United Kingdom", "🇬🇧", "London", true, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("United Kingdom", "🇬🇧", "Manchester", false, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("United Kingdom", "🇬🇧", "Edinburgh", false, "Europe/London", "GMT/BST", "Europe"),

        // France
        CityTimeSeed("France", "🇫🇷", "Paris", true, "Europe/Paris", "CET/CEST", "Europe"),
        CityTimeSeed("France", "🇫🇷", "Lyon", false, "Europe/Paris", "CET/CEST", "Europe"),
        CityTimeSeed("France", "🇫🇷", "Nice", false, "Europe/Paris", "CET/CEST", "Europe"),

        // Italy
        CityTimeSeed("Italy", "🇮🇹", "Rome", true, "Europe/Rome", "CET/CEST", "Europe"),
        CityTimeSeed("Italy", "🇮🇹", "Milan", false, "Europe/Rome", "CET/CEST", "Europe"),

        // Spain
        CityTimeSeed("Spain", "🇪🇸", "Madrid", true, "Europe/Madrid", "CET/CEST", "Europe"),
        CityTimeSeed("Spain", "🇪🇸", "Barcelona", false, "Europe/Madrid", "CET/CEST", "Europe"),

        // Netherlands & Belgium & Switzerland & Austria & Poland & Nordics
        CityTimeSeed("Netherlands", "🇳🇱", "Amsterdam", true, "Europe/Amsterdam", "CET/CEST", "Europe"),
        CityTimeSeed("Netherlands", "🇳🇱", "Rotterdam", false, "Europe/Amsterdam", "CET/CEST", "Europe"),
        CityTimeSeed("Belgium", "🇧🇪", "Brussels", true, "Europe/Brussels", "CET/CEST", "Europe"),
        CityTimeSeed("Switzerland", "🇨🇭", "Bern", true, "Europe/Zurich", "CET/CEST", "Europe"),
        CityTimeSeed("Switzerland", "🇨🇭", "Zurich", false, "Europe/Zurich", "CET/CEST", "Europe"),
        CityTimeSeed("Switzerland", "🇨🇭", "Geneva", false, "Europe/Zurich", "CET/CEST", "Europe"),
        CityTimeSeed("Austria", "🇦🇹", "Vienna", true, "Europe/Vienna", "CET/CEST", "Europe"),
        CityTimeSeed("Poland", "🇵🇱", "Warsaw", true, "Europe/Warsaw", "CET/CEST", "Europe"),
        CityTimeSeed("Sweden", "🇸🇪", "Stockholm", true, "Europe/Stockholm", "CET/CEST", "Europe"),
        CityTimeSeed("Norway", "🇳🇴", "Oslo", true, "Europe/Oslo", "CET/CEST", "Europe"),
        CityTimeSeed("Denmark", "🇩🇰", "Copenhagen", true, "Europe/Copenhagen", "CET/CEST", "Europe"),
        CityTimeSeed("Finland", "🇫🇮", "Helsinki", true, "Europe/Helsinki", "EET/EEST", "Europe"),
        CityTimeSeed("Greece", "🇬🇷", "Athens", true, "Europe/Athens", "EET/EEST", "Europe"),
        CityTimeSeed("Portugal", "🇵🇹", "Lisbon", true, "Europe/Lisbon", "WET/WEST", "Europe"),
        CityTimeSeed("Portugal", "🇵🇹", "Porto", false, "Europe/Lisbon", "WET/WEST", "Europe"),
        CityTimeSeed("Ireland", "🇮🇪", "Dublin", true, "Europe/Dublin", "GMT/IST", "Europe"),
        CityTimeSeed("Turkey", "🇹🇷", "Ankara", true, "Europe/Istanbul", "TRT", "Europe"),
        CityTimeSeed("Turkey", "🇹🇷", "Istanbul", false, "Europe/Istanbul", "TRT", "Europe"),

        // Middle East
        CityTimeSeed("United Arab Emirates", "🇦🇪", "Abu Dhabi", true, "Asia/Dubai", "GST", "Middle East"),
        CityTimeSeed("United Arab Emirates", "🇦🇪", "Dubai", false, "Asia/Dubai", "GST", "Middle East"),
        CityTimeSeed("Saudi Arabia", "🇸🇦", "Riyadh", true, "Asia/Riyadh", "AST", "Middle East"),
        CityTimeSeed("Saudi Arabia", "🇸🇦", "Jeddah", false, "Asia/Riyadh", "AST", "Middle East"),
        CityTimeSeed("Qatar", "🇶🇦", "Doha", true, "Asia/Qatar", "AST", "Middle East"),
        CityTimeSeed("Oman", "🇴🇲", "Muscat", true, "Asia/Muscat", "GST", "Middle East"),
        CityTimeSeed("Kuwait", "🇰🇼", "Kuwait City", true, "Asia/Kuwait", "AST", "Middle East"),
        CityTimeSeed("Israel", "🇮🇱", "Jerusalem", true, "Asia/Jerusalem", "IST/IDT", "Middle East"),
        CityTimeSeed("Israel", "🇮🇱", "Tel Aviv", false, "Asia/Jerusalem", "IST/IDT", "Middle East"),

        // Asia-Pacific
        CityTimeSeed("Singapore", "🇸🇬", "Singapore", true, "Asia/Singapore", "SGT", "Asia"),
        CityTimeSeed("Malaysia", "🇲🇾", "Kuala Lumpur", true, "Asia/Kuala_Lumpur", "MYT", "Asia"),
        CityTimeSeed("Malaysia", "🇲🇾", "Penang", false, "Asia/Kuala_Lumpur", "MYT", "Asia"),
        CityTimeSeed("Thailand", "🇹🇭", "Bangkok", true, "Asia/Bangkok", "ICT", "Asia"),
        CityTimeSeed("Thailand", "🇹🇭", "Phuket", false, "Asia/Bangkok", "ICT", "Asia"),
        CityTimeSeed("Vietnam", "🇻🇳", "Hanoi", true, "Asia/Ho_Chi_Minh", "ICT", "Asia"),
        CityTimeSeed("Vietnam", "🇻🇳", "Ho Chi Minh City", false, "Asia/Ho_Chi_Minh", "ICT", "Asia"),
        CityTimeSeed("Philippines", "🇵🇭", "Manila", true, "Asia/Manila", "PHT", "Asia"),
        CityTimeSeed("Philippines", "🇵🇭", "Cebu", false, "Asia/Manila", "PHT", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Beijing", true, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Shanghai", false, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Shenzhen", false, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("Hong Kong", "🇭🇰", "Hong Kong", true, "Asia/Hong_Kong", "HKT", "Asia"),
        CityTimeSeed("Taiwan", "🇹🇼", "Taipei", true, "Asia/Taipei", "CST", "Asia"),
        CityTimeSeed("Japan", "🇯🇵", "Tokyo", true, "Asia/Tokyo", "JST", "Asia"),
        CityTimeSeed("Japan", "🇯🇵", "Osaka", false, "Asia/Tokyo", "JST", "Asia"),
        CityTimeSeed("South Korea", "🇰🇷", "Seoul", true, "Asia/Seoul", "KST", "Asia"),
        CityTimeSeed("South Korea", "🇰🇷", "Busan", false, "Asia/Seoul", "KST", "Asia"),
        CityTimeSeed("Sri Lanka", "🇱🇰", "Colombo", true, "Asia/Colombo", "SLST", "Asia"),
        CityTimeSeed("Bangladesh", "🇧🇩", "Dhaka", true, "Asia/Dhaka", "BST", "Asia"),
        CityTimeSeed("Nepal", "🇳🇵", "Kathmandu", true, "Asia/Kathmandu", "NPT", "Asia"),
        CityTimeSeed("Pakistan", "🇵🇰", "Islamabad", true, "Asia/Karachi", "PKT", "Asia"),
        CityTimeSeed("Pakistan", "🇵🇰", "Karachi", false, "Asia/Karachi", "PKT", "Asia"),
        CityTimeSeed("Maldives", "🇲🇻", "Malé", true, "Indian/Maldives", "MVT", "Asia"),

        // Oceania
        CityTimeSeed("Australia", "🇦🇺", "Canberra", true, "Australia/Sydney", "AEST/AEDT", "Oceania", "East"),
        CityTimeSeed("Australia", "🇦🇺", "Sydney", false, "Australia/Sydney", "AEST/AEDT", "Oceania", "East"),
        CityTimeSeed("Australia", "🇦🇺", "Melbourne", false, "Australia/Sydney", "AEST/AEDT", "Oceania", "East"),
        CityTimeSeed("Australia", "🇦🇺", "Perth", false, "Australia/Perth", "AWST", "Oceania", "West"),
        CityTimeSeed("New Zealand", "🇳🇿", "Wellington", true, "Pacific/Auckland", "NZST/NZDT", "Oceania"),
        CityTimeSeed("New Zealand", "🇳🇿", "Auckland", false, "Pacific/Auckland", "NZST/NZDT", "Oceania"),

        // Canada & Latin America
        CityTimeSeed("Canada", "🇨🇦", "Ottawa", true, "America/Toronto", "EST/EDT", "Americas", "East"),
        CityTimeSeed("Canada", "🇨🇦", "Toronto", false, "America/Toronto", "EST/EDT", "Americas", "East"),
        CityTimeSeed("Canada", "🇨🇦", "Montreal", false, "America/Toronto", "EST/EDT", "Americas", "East"),
        CityTimeSeed("Canada", "🇨🇦", "Vancouver", false, "America/Vancouver", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("Mexico", "🇲🇽", "Mexico City", true, "America/Mexico_City", "CST", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "Brasília", true, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "São Paulo", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "Rio de Janeiro", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Argentina", "🇦🇷", "Buenos Aires", true, "America/Argentina/Buenos_Aires", "ART", "Americas"),
        CityTimeSeed("Chile", "🇨🇱", "Santiago", true, "America/Santiago", "CLT/CLST", "Americas"),
        CityTimeSeed("Colombia", "🇨🇴", "Bogotá", true, "America/Bogota", "COT", "Americas"),
        CityTimeSeed("Peru", "🇵🇪", "Lima", true, "America/Lima", "PET", "Americas"),

        // Africa
        CityTimeSeed("Egypt", "🇪🇬", "Cairo", true, "Africa/Cairo", "EET", "Africa"),
        CityTimeSeed("South Africa", "🇿🇦", "Pretoria", true, "Africa/Johannesburg", "SAST", "Africa"),
        CityTimeSeed("South Africa", "🇿🇦", "Johannesburg", false, "Africa/Johannesburg", "SAST", "Africa"),
        CityTimeSeed("South Africa", "🇿🇦", "Cape Town", false, "Africa/Johannesburg", "SAST", "Africa"),
        CityTimeSeed("Kenya", "🇰🇪", "Nairobi", true, "Africa/Nairobi", "EAT", "Africa"),
        CityTimeSeed("Nigeria", "🇳🇬", "Abuja", true, "Africa/Lagos", "WAT", "Africa"),
        CityTimeSeed("Nigeria", "🇳🇬", "Lagos", false, "Africa/Lagos", "WAT", "Africa"),
        CityTimeSeed("Morocco", "🇲🇦", "Rabat", true, "Africa/Casablanca", "WET", "Africa"),
        CityTimeSeed("Morocco", "🇲🇦", "Casablanca", false, "Africa/Casablanca", "WET", "Africa")
    )

    private val defaultQuickCountries = setOf(
        "India", "United States", "United Kingdom", "Germany", "France",
        "United Arab Emirates", "Singapore", "Japan", "Australia",
        "Canada", "Indonesia", "China", "Brazil"
    )

    /**
     * Groups cities within the same country that share the same UTC offset / zoneId.
     * When [query] is blank, displays curated major travel hubs excluding the local offset.
     * When [query] is non-blank, matches any country, capital, key city, abbreviation, or region
     * across all 55+ countries (even if it shares the user's current local offset).
     */
    fun filterAndGroup(
        query: String,
        normalizedLocalZone: String,
        localOffsetSeconds: Int,
        currentInstant: Instant
    ): List<CountryZone> {
        val trimmed = query.trim()

        // Group seeds by (Country + ZoneId/Offset) so same-timezone cities collapse into 1 card
        val grouped = allCitySeeds
            .groupBy { seed ->
                val z = runCatching { ZoneId.of(seed.zoneIdString) }.getOrNull()
                val offsetSec = z?.let { currentInstant.atZone(it).offset.totalSeconds } ?: 0
                Triple(seed.country, offsetSec, seed.zoneLabel.ifBlank { seed.abbreviation })
            }
            .map { (_, group) ->
                val primary = group.firstOrNull { it.isCapital } ?: group.first()
                val orderedCities = buildList {
                    group.filter { it.isCapital }.forEach { add("${it.city} (Capital)") }
                    group.filter { !it.isCapital }.forEach { add(it.city) }
                }.distinct()
                val title = if (primary.zoneLabel.isNotBlank()) {
                    "${primary.country} (${primary.zoneLabel})"
                } else {
                    primary.country
                }
                CountryZone(
                    country = title,
                    flag = primary.flag,
                    primaryCity = orderedCities.joinToString(", "),
                    zoneIdString = primary.zoneIdString,
                    abbreviation = primary.abbreviation,
                    region = primary.region
                )
            }

        return if (trimmed.isBlank()) {
            grouped.filter { zone ->
                val baseCountry = zone.country.substringBefore(" (")
                if (baseCountry !in defaultQuickCountries) return@filter false
                val itemZone = runCatching { ZoneId.of(zone.zoneIdString) }.getOrNull() ?: return@filter true
                val normItem = if (itemZone.id == "Asia/Calcutta") "Asia/Kolkata" else itemZone.id
                val itemOffset = currentInstant.atZone(itemZone).offset.totalSeconds
                normItem != normalizedLocalZone && itemOffset != localOffsetSeconds
            }
        } else {
            val q = trimmed.lowercase(Locale.ROOT)
            grouped.filter { zone ->
                zone.country.lowercase(Locale.ROOT).contains(q) ||
                    zone.primaryCity.lowercase(Locale.ROOT).contains(q) ||
                    zone.abbreviation.lowercase(Locale.ROOT).contains(q) ||
                    zone.region.lowercase(Locale.ROOT).contains(q) ||
                    zone.zoneIdString.lowercase(Locale.ROOT).contains(q)
            }
        }
    }
}
