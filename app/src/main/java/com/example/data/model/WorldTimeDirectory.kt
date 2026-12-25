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
 * Cities and countries sharing the same time zone are grouped into Windows 11 style
 * time-based categories, sorted chronologically by UTC offset (from UTC-10:00 to UTC+12:00).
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

        // Latin America / Brazil / Argentina
        CityTimeSeed("Brazil", "🇧🇷", "Brasília", true, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "São Paulo", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Brazil", "🇧🇷", "Rio de Janeiro", false, "America/Sao_Paulo", "BRT", "Americas"),
        CityTimeSeed("Argentina", "🇦🇷", "Buenos Aires", true, "America/Argentina/Buenos_Aires", "ART", "Americas"),

        // Africa
        CityTimeSeed("Egypt", "🇪🇬", "Cairo", true, "Africa/Cairo", "EET", "Africa"),
        CityTimeSeed("South Africa", "🇿🇦", "Johannesburg", false, "Africa/Johannesburg", "SAST", "Africa"),
        CityTimeSeed("Kenya", "🇰🇪", "Nairobi", true, "Africa/Nairobi", "EAT", "Africa")
    )

    private val windows11ZoneTitles: Map<Int, String> = mapOf(
        -36000 to "(UTC-10:00) Hawaii · Honolulu",
        -28800 to "(UTC-08:00) Pacific Time (US & Canada) · Los Angeles, San Francisco, Vancouver",
        -25200 to "(UTC-07:00) Mountain Time (US & Canada) · Denver, Phoenix",
        -21600 to "(UTC-06:00) Central Time (US & Canada) · Chicago, Dallas, Mexico City",
        -18000 to "(UTC-05:00) Eastern Time (US & Canada) · Washington D.C., New York, Toronto, Bogota",
        -10800 to "(UTC-03:00) Brasília, Buenos Aires, São Paulo, Rio de Janeiro",
        0 to "(UTC+00:00) Dublin, Edinburgh, Lisbon, London · GMT / BST",
        3600 to "(UTC+01:00) Amsterdam, Berlin, Bern, Rome, Madrid, Paris, Stockholm, Vienna",
        7200 to "(UTC+02:00) Cairo, Athens, Bucharest, Helsinki · Eastern European Time",
        10800 to "(UTC+03:00) Kuwait, Riyadh, Baghdad, Nairobi, Istanbul · AST",
        14400 to "(UTC+04:00) Abu Dhabi, Muscat, Dubai · Gulf Standard Time",
        18000 to "(UTC+05:00) Islamabad, Karachi · Pakistan Time",
        19800 to "(UTC+05:30) Chennai, Kolkata, Mumbai, New Delhi, Colombo · India Time",
        21600 to "(UTC+06:00) Dhaka, Almaty · Bangladesh Time",
        25200 to "(UTC+07:00) Bangkok, Hanoi, Jakarta · Western Indonesia & Indochina",
        28800 to "(UTC+08:00) Beijing, Hong Kong, Singapore, Kuala Lumpur, Bali · WITA/SGT",
        32400 to "(UTC+09:00) Osaka, Sapporo, Tokyo, Seoul, Jayapura · JST/KST/WIT",
        36000 to "(UTC+10:00) Brisbane, Canberra, Melbourne, Sydney · Australian Eastern",
        39600 to "(UTC+11:00) Solomon Is., New Caledonia · Australian Daylight",
        43200 to "(UTC+12:00) Auckland, Wellington, Fiji · New Zealand Time"
    )

    /**
     * Groups cities and countries based on their Windows 11 style UTC offset category,
     * sorted chronologically by UTC offset (ascending from West to East).
     */
    fun filterAndGroup(
        query: String,
        normalizedLocalZone: String,
        localOffsetSeconds: Int,
        currentInstant: Instant
    ): List<CountryZone> {
        val trimmed = query.trim()

        // Group seeds strictly by UTC Offset, sorted like Windows 11 Date & Time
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

                val windowsTitle = windows11ZoneTitles[offsetSeconds] ?: "($offsetLabel) Global Time Zone"
                val flags = seedsInZone.map { it.flag }.distinct().take(6).joinToString(" ")
                val primaryZoneId = seedsInZone.first().zoneIdString
                val region = seedsInZone.first().region

                // Group by country, highlighting capitals and major cities
                val countriesSummary = seedsInZone.groupBy { it.country }
                    .map { (country, cities) ->
                        val cityNames = cities.map { it.city }.distinct().take(4).joinToString(", ")
                        "$country ($cityNames)"
                    }.joinToString(" · ")

                CountryZone(
                    country = windowsTitle,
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
