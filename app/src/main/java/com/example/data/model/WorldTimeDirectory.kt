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
 * Global time-zone directory covering 55+ countries and key cities.
 * Cities and countries sharing the same time zone category (UTC offset & timezone classification)
 * are grouped together into unified Time Zone Category cards (e.g. Central European Time,
 * Western Indonesia & Indochina, Eastern Time Americas).
 */
object WorldTimeDirectory {

    val allCitySeeds: List<CityTimeSeed> = listOf(
        // India & Sri Lanka
        CityTimeSeed("India", "🇮🇳", "New Delhi", true, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Mumbai", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Bengaluru", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("India", "🇮🇳", "Chennai", false, "Asia/Kolkata", "IST", "Asia"),
        CityTimeSeed("Sri Lanka", "🇱🇰", "Colombo", true, "Asia/Colombo", "SLST", "Asia"),

        // Germany, France, Spain, Italy, Central Europe (CET/CEST)
        CityTimeSeed("Germany", "🇩🇪", "Berlin", true, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Frankfurt", false, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("Germany", "🇩🇪", "Munich", false, "Europe/Berlin", "CET/CEST", "Europe"),
        CityTimeSeed("France", "🇫🇷", "Paris", true, "Europe/Paris", "CET/CEST", "Europe"),
        CityTimeSeed("France", "🇫🇷", "Lyon", false, "Europe/Paris", "CET/CEST", "Europe"),
        CityTimeSeed("Spain", "🇪🇸", "Madrid", true, "Europe/Madrid", "CET/CEST", "Europe"),
        CityTimeSeed("Spain", "🇪🇸", "Barcelona", false, "Europe/Madrid", "CET/CEST", "Europe"),
        CityTimeSeed("Italy", "🇮🇹", "Rome", true, "Europe/Rome", "CET/CEST", "Europe"),
        CityTimeSeed("Italy", "🇮🇹", "Milan", false, "Europe/Rome", "CET/CEST", "Europe"),
        CityTimeSeed("Switzerland", "🇨🇭", "Zurich", false, "Europe/Zurich", "CET/CEST", "Europe"),
        CityTimeSeed("Switzerland", "🇨🇭", "Geneva", false, "Europe/Zurich", "CET/CEST", "Europe"),
        CityTimeSeed("Netherlands", "🇳🇱", "Amsterdam", true, "Europe/Amsterdam", "CET/CEST", "Europe"),
        CityTimeSeed("Belgium", "🇧🇪", "Brussels", true, "Europe/Brussels", "CET/CEST", "Europe"),
        CityTimeSeed("Austria", "🇦🇹", "Vienna", true, "Europe/Vienna", "CET/CEST", "Europe"),
        CityTimeSeed("Poland", "🇵🇱", "Warsaw", true, "Europe/Warsaw", "CET/CEST", "Europe"),
        CityTimeSeed("Sweden", "🇸🇪", "Stockholm", true, "Europe/Stockholm", "CET/CEST", "Europe"),
        CityTimeSeed("Norway", "🇳🇴", "Oslo", true, "Europe/Oslo", "CET/CEST", "Europe"),
        CityTimeSeed("Denmark", "🇩🇰", "Copenhagen", true, "Europe/Copenhagen", "CET/CEST", "Europe"),

        // Indonesia (3 distinct timezones: WIB, WITA, WIT)
        CityTimeSeed("Indonesia", "🇮🇩", "Jakarta", true, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Surabaya", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Bandung", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Medan", false, "Asia/Jakarta", "WIB", "Asia", "WIB"),
        CityTimeSeed("Indonesia", "🇮🇩", "Bali (Denpasar)", false, "Asia/Makassar", "WITA", "Asia", "WITA"),
        CityTimeSeed("Indonesia", "🇮🇩", "Makassar", false, "Asia/Makassar", "WITA", "Asia", "WITA"),
        CityTimeSeed("Indonesia", "🇮🇩", "Jayapura", false, "Asia/Jayapura", "WIT", "Asia", "WIT"),
        CityTimeSeed("Indonesia", "🇮🇩", "Ambon", false, "Asia/Jayapura", "WIT", "Asia", "WIT"),

        // Indochina & Southeast Asia (ICT)
        CityTimeSeed("Thailand", "🇹🇭", "Bangkok", true, "Asia/Bangkok", "ICT", "Asia"),
        CityTimeSeed("Thailand", "🇹🇭", "Phuket", false, "Asia/Bangkok", "ICT", "Asia"),
        CityTimeSeed("Vietnam", "🇻🇳", "Hanoi", true, "Asia/Ho_Chi_Minh", "ICT", "Asia"),
        CityTimeSeed("Vietnam", "🇻🇳", "Ho Chi Minh City", false, "Asia/Ho_Chi_Minh", "ICT", "Asia"),

        // SGT, MYT, PHT, CST, HKT
        CityTimeSeed("Singapore", "🇸🇬", "Singapore", true, "Asia/Singapore", "SGT", "Asia"),
        CityTimeSeed("Malaysia", "🇲🇾", "Kuala Lumpur", true, "Asia/Kuala_Lumpur", "MYT", "Asia"),
        CityTimeSeed("Philippines", "🇵🇭", "Manila", true, "Asia/Manila", "PHT", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Beijing", true, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("China", "🇨🇳", "Shanghai", false, "Asia/Shanghai", "CST", "Asia"),
        CityTimeSeed("Hong Kong", "🇭🇰", "Hong Kong", true, "Asia/Hong_Kong", "HKT", "Asia"),
        CityTimeSeed("Taiwan", "🇹🇼", "Taipei", true, "Asia/Taipei", "CST", "Asia"),

        // Japan & Korea
        CityTimeSeed("Japan", "🇯🇵", "Tokyo", true, "Asia/Tokyo", "JST", "Asia"),
        CityTimeSeed("Japan", "🇯🇵", "Osaka", false, "Asia/Tokyo", "JST", "Asia"),
        CityTimeSeed("South Korea", "🇰🇷", "Seoul", true, "Asia/Seoul", "KST", "Asia"),

        // United Kingdom, Ireland, Portugal (GMT/BST/WET)
        CityTimeSeed("United Kingdom", "🇬🇧", "London", true, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("United Kingdom", "🇬🇧", "Manchester", false, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("United Kingdom", "🇬🇧", "Edinburgh", false, "Europe/London", "GMT/BST", "Europe"),
        CityTimeSeed("Ireland", "🇮🇪", "Dublin", true, "Europe/Dublin", "GMT/IST", "Europe"),
        CityTimeSeed("Portugal", "🇵🇹", "Lisbon", true, "Europe/Lisbon", "WET/WEST", "Europe"),

        // United States & Americas
        CityTimeSeed("United States", "🇺🇸", "Washington, D.C.", true, "America/New_York", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("United States", "🇺🇸", "New York", false, "America/New_York", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("United States", "🇺🇸", "Miami", false, "America/New_York", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("Canada", "🇨🇦", "Toronto", false, "America/Toronto", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("Canada", "🇨🇦", "Montreal", false, "America/Toronto", "EST/EDT", "Americas", "Eastern"),
        CityTimeSeed("Colombia", "🇨🇴", "Bogotá", true, "America/Bogota", "COT", "Americas"),
        CityTimeSeed("Peru", "🇵🇪", "Lima", true, "America/Lima", "PET", "Americas"),

        CityTimeSeed("United States", "🇺🇸", "Chicago", false, "America/Chicago", "CST/CDT", "Americas", "Central"),
        CityTimeSeed("United States", "🇺🇸", "Dallas", false, "America/Chicago", "CST/CDT", "Americas", "Central"),
        CityTimeSeed("Mexico", "🇲🇽", "Mexico City", true, "America/Mexico_City", "CST", "Americas"),

        CityTimeSeed("United States", "🇺🇸", "Denver", false, "America/Denver", "MST/MDT", "Americas", "Mountain"),
        CityTimeSeed("United States", "🇺🇸", "Phoenix", false, "America/Phoenix", "MST", "Americas", "Mountain"),

        CityTimeSeed("United States", "🇺🇸", "Los Angeles", false, "America/Los_Angeles", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("United States", "🇺🇸", "San Francisco", false, "America/Los_Angeles", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("United States", "🇺🇸", "Seattle", false, "America/Los_Angeles", "PST/PDT", "Americas", "Pacific"),
        CityTimeSeed("Canada", "🇨🇦", "Vancouver", false, "America/Vancouver", "PST/PDT", "Americas", "Pacific"),

        CityTimeSeed("United States", "🇺🇸", "Honolulu", false, "Pacific/Honolulu", "HST", "Americas", "Hawaii"),

        // Middle East & Gulf
        CityTimeSeed("United Arab Emirates", "🇦🇪", "Dubai", false, "Asia/Dubai", "GST", "Middle East"),
        CityTimeSeed("United Arab Emirates", "🇦🇪", "Abu Dhabi", true, "Asia/Dubai", "GST", "Middle East"),
        CityTimeSeed("Oman", "🇴🇲", "Muscat", true, "Asia/Muscat", "GST", "Middle East"),
        CityTimeSeed("Saudi Arabia", "🇸🇦", "Riyadh", true, "Asia/Riyadh", "AST", "Middle East"),
        CityTimeSeed("Qatar", "🇶🇦", "Doha", true, "Asia/Qatar", "AST", "Middle East"),
        CityTimeSeed("Kuwait", "🇰🇼", "Kuwait City", true, "Asia/Kuwait", "AST", "Middle East"),
        CityTimeSeed("Turkey", "🇹🇷", "Istanbul", false, "Europe/Istanbul", "TRT", "Europe"),
        CityTimeSeed("Turkey", "🇹🇷", "Ankara", true, "Europe/Istanbul", "TRT", "Europe"),

        // Oceania
        CityTimeSeed("Australia", "🇦🇺", "Sydney", false, "Australia/Sydney", "AEST/AEDT", "Oceania", "Eastern"),
        CityTimeSeed("Australia", "🇦🇺", "Melbourne", false, "Australia/Sydney", "AEST/AEDT", "Oceania", "Eastern"),
        CityTimeSeed("Australia", "🇦🇺", "Canberra", true, "Australia/Sydney", "AEST/AEDT", "Oceania", "Eastern"),
        CityTimeSeed("Australia", "🇦🇺", "Perth", false, "Australia/Perth", "AWST", "Oceania", "Western"),
        CityTimeSeed("New Zealand", "🇳🇿", "Auckland", false, "Pacific/Auckland", "NZST/NZDT", "Oceania"),
        CityTimeSeed("New Zealand", "🇳🇿", "Wellington", true, "Pacific/Auckland", "NZST/NZDT", "Oceania"),

        // Latin America
        CityTimeSeed("Brazil", "🇧🇷", "São Paulo", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "Rio de Janeiro", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Argentina", "🇦🇷", "Buenos Aires", true, "America/Argentina/Buenos_Aires", "ART", "Americas"),

        // Africa
        CityTimeSeed("Egypt", "🇪🇬", "Cairo", true, "Africa/Cairo", "EET", "Africa"),
        CityTimeSeed("South Africa", "🇿🇦", "Johannesburg", false, "Africa/Johannesburg", "SAST", "Africa"),
        CityTimeSeed("Kenya", "🇰🇪", "Nairobi", true, "Africa/Nairobi", "EAT", "Africa")
    )

    private val zoneCategoryNames: Map<Int, String> = mapOf(
        3600 to "Central European Time (CET/CEST)",
        0 to "Greenwich Mean Time (GMT/BST/WET)",
        7200 to "Eastern European & Egypt Time (EET/CAT)",
        10800 to "Arabia & East Africa Time (AST/EAT/TRT)",
        14400 to "Gulf Standard Time (GST)",
        18000 to "Pakistan & West Asia Time (PKT)",
        19800 to "India & Sri Lanka Time (IST)",
        21600 to "Bangladesh Standard Time (BST)",
        25200 to "W. Indonesia & Indochina (WIB/ICT)",
        28800 to "C. Indonesia, SGT & China (WITA/SGT/CST)",
        32400 to "E. Indonesia, Japan & Korea (WIT/JST/KST)",
        36000 to "Australian Eastern Time (AEST/AEDT)",
        39600 to "Australian Eastern Daylight (AEDT)",
        43200 to "New Zealand Time (NZST/NZDT)",
        -10800 to "Brasília & Argentina Time (BRT/ART)",
        -18000 to "Eastern Time Americas (EST/EDT)",
        -21600 to "Central Time Americas (CST/CDT)",
        -25200 to "Mountain Time Americas (MST/MDT)",
        -28800 to "Pacific Time Americas (PST/PDT)",
        -36000 to "Hawaii-Aleutian Time (HST)"
    )

    /**
     * Groups cities and countries based on their Time Zone Category (UTC offset + standard classification).
     * Cities and countries sharing the same time zone are grouped into a single unified card.
     */
    fun filterAndGroup(
        query: String,
        normalizedLocalZone: String,
        localOffsetSeconds: Int,
        currentInstant: Instant
    ): List<CountryZone> {
        val trimmed = query.trim()

        // Group seeds strictly by UTC Offset / Time Zone Category
        val groupedByZone = allCitySeeds
            .groupBy { seed ->
                val z = runCatching { ZoneId.of(seed.zoneIdString) }.getOrNull()
                z?.let { currentInstant.atZone(it).offset.totalSeconds } ?: 0
            }
            .map { (offsetSeconds, seedsInZone) ->
                val offsetHours = offsetSeconds / 3600
                val offsetMins = (kotlin.math.abs(offsetSeconds) % 3600) / 60
                val offsetLabel = if (offsetSeconds >= 0) {
                    if (offsetMins == 0) String.format(Locale.US, "UTC+%02d:00", offsetHours)
                    else String.format(Locale.US, "UTC+%02d:%02d", offsetHours, offsetMins)
                } else {
                    if (offsetMins == 0) String.format(Locale.US, "UTC-%02d:00", kotlin.math.abs(offsetHours))
                    else String.format(Locale.US, "UTC-%02d:%02d", kotlin.math.abs(offsetHours), offsetMins)
                }

                val categoryTitle = zoneCategoryNames[offsetSeconds] ?: "World Time Zone ($offsetLabel)"
                val flags = seedsInZone.map { it.flag }.distinct().take(6).joinToString(" ")
                val primaryZoneId = seedsInZone.first().zoneIdString
                val region = seedsInZone.first().region

                // Group by country, highlighting capitals and major cities
                val countriesSummary = seedsInZone.groupBy { it.country }
                    .map { (country, cities) ->
                        val cityNames = cities.map { it.city }.distinct().take(3).joinToString(", ")
                        "$country ($cityNames)"
                    }.joinToString(" · ")

                CountryZone(
                    country = categoryTitle,
                    flag = flags,
                    primaryCity = countriesSummary,
                    zoneIdString = primaryZoneId,
                    abbreviation = offsetLabel,
                    region = region
                )
            }
            .sortedBy { zone ->
                val z = runCatching { ZoneId.of(zone.zoneIdString) }.getOrNull()
                z?.let { currentInstant.atZone(it).offset.totalSeconds } ?: 0
            }

        return if (trimmed.isBlank()) {
            groupedByZone.filter { zone ->
                val itemZone = runCatching { ZoneId.of(zone.zoneIdString) }.getOrNull() ?: return@filter true
                val itemOffset = currentInstant.atZone(itemZone).offset.totalSeconds
                itemOffset != localOffsetSeconds
            }
        } else {
            val q = trimmed.lowercase(Locale.ROOT)
            groupedByZone.filter { zone ->
                zone.country.lowercase(Locale.ROOT).contains(q) ||
                    zone.primaryCity.lowercase(Locale.ROOT).contains(q) ||
                    zone.abbreviation.lowercase(Locale.ROOT).contains(q) ||
                    zone.region.lowercase(Locale.ROOT).contains(q) ||
                    zone.zoneIdString.lowercase(Locale.ROOT).contains(q)
            }
        }
    }
}
