package com.example.ui.components

import androidx.compose.ui.graphics.Color
import java.util.Calendar

enum class SeasonalOrnament {
    CHRISTMAS_BEANIE,
    NEW_YEAR_PARTY_HAT,
    VALENTINE_HEART,
    CHINESE_LANTERN,
    PONGAL_KITE,
    INDIA_TRICOLOR,
    HOLI_SPLASH,
    SHAMROCK,
    SAKURA_BLOSSOM,
    SONGKRAN_DROP,
    EARTH_LEAF,
    DRAGON_WAVE,
    TANABATA_STAR,
    SUMMER_SUN,
    MONSOON_DROP,
    MID_AUTUMN_MOON,
    EID_CRESCENT,
    COMPASS_STAR,
    HALLOWEEN_HAT,
    DIWALI_DIYA,
    MAPLE_LEAF,
    WINTER_SNOWFLAKE,
    SPRING_BLOSSOM,
    AUTUMN_LEAF
}

enum class SeasonalParticleStyle {
    SNOWFLAKES,
    CONFETTI_SPARKLES,
    HEARTS,
    LANTERN_EMBERS,
    KITE_DIAMONDS,
    TRICOLOR_PETALS,
    COLOR_POWDER,
    EMERALD_LEAVES,
    SAKURA_PETALS,
    WATER_DROPLETS,
    STARS_CRESCENT,
    SUN_SHIMMER,
    AUTUMN_LEAVES,
    SPOOKY_SPARKS
}

data class SeasonalEventInfo(
    val id: String,
    val label: String,
    val description: String,
    val ornament: SeasonalOrnament,
    val particleStyle: SeasonalParticleStyle,
    val accentColor: Color,
    val particleColorsDark: List<Color>,
    val particleColorsLight: List<Color>,
    val particleCount: Int = 18,
    val isFestival: Boolean = true
)

/**
 * Year-round global seasonal & cultural holiday calendar covering major celebrations
 * across the world (Global, Chinese, Indian, Japanese, Thai, Islamic, and Western),
 * with smooth seasonal baselines so every day of the year has a tailored title theme
 * and animated ambient particles.
 */
object GlobalSeasonalCalendar {

    private val chineseNewYearDates = mapOf(
        2024 to (2 to 10),
        2025 to (1 to 29),
        2026 to (2 to 17),
        2027 to (2 to 6),
        2028 to (1 to 26),
        2029 to (2 to 13),
        2030 to (2 to 3),
        2031 to (1 to 23),
        2032 to (2 to 11),
        2033 to (1 to 31),
        2034 to (2 to 19),
        2035 to (2 to 8)
    )

    private val holiDates = mapOf(
        2024 to (3 to 25),
        2025 to (3 to 14),
        2026 to (3 to 4),
        2027 to (3 to 22),
        2028 to (3 to 11),
        2029 to (3 to 1),
        2030 to (3 to 20),
        2031 to (3 to 9),
        2032 to (3 to 27),
        2033 to (3 to 16),
        2034 to (3 to 6),
        2035 to (3 to 24)
    )

    private val diwaliDates = mapOf(
        2024 to (11 to 1),
        2025 to (10 to 20),
        2026 to (11 to 8),
        2027 to (10 to 29),
        2028 to (10 to 17),
        2029 to (11 to 5),
        2030 to (10 to 26),
        2031 to (11 to 14),
        2032 to (11 to 2),
        2033 to (10 to 22),
        2034 to (11 to 10),
        2035 to (10 to 30)
    )

    private val dragonBoatDates = mapOf(
        2024 to (6 to 10),
        2025 to (5 to 31),
        2026 to (6 to 19),
        2027 to (6 to 9),
        2028 to (5 to 28),
        2029 to (6 to 16),
        2030 to (6 to 5)
    )

    private val midAutumnDates = mapOf(
        2024 to (9 to 17),
        2025 to (10 to 6),
        2026 to (9 to 25),
        2027 to (9 to 15),
        2028 to (10 to 3),
        2029 to (9 to 22),
        2030 to (9 to 12)
    )

    private val eidAlFitrDates = mapOf(
        2024 to (4 to 10),
        2025 to (3 to 30),
        2026 to (3 to 20),
        2027 to (3 to 9),
        2028 to (2 to 26),
        2029 to (2 to 14),
        2030 to (2 to 4)
    )

    fun currentEvent(calendar: Calendar = Calendar.getInstance()): SeasonalEventInfo {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1 // 1..12
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // 1. High-priority fixed & lunar cultural holidays
        if (month == 12 && day in 15..26) return christmasEvent()
        if ((month == 12 && day >= 27) || (month == 1 && day <= 5)) return newYearEvent()
        if (isWithinWindow(calendar, year, chineseNewYearDates[year], daysBefore = 2, daysAfter = 6)) {
            return chineseNewYearEvent()
        }
        if (isWithinWindow(calendar, year, diwaliDates[year], daysBefore = 3, daysAfter = 3)) {
            return diwaliEvent()
        }
        if (isWithinWindow(calendar, year, holiDates[year], daysBefore = 1, daysAfter = 2)) {
            return holiEvent()
        }
        if (isWithinWindow(calendar, year, eidAlFitrDates[year], daysBefore = 1, daysAfter = 2)) {
            return eidEvent()
        }
        if (month == 1 && day in 13..16) return pongalEvent()
        if (month == 1 && day in 25..27) return indiaRepublicDayEvent()
        if (month == 2 && day in 12..16) return valentinesEvent()
        if (month == 3 && day in 15..18) return stPatricksEvent()
        if (month == 4 && day in 12..16) return songkranEvent()
        if (month == 4 && day in 20..24) return earthDayEvent()
        if (isWithinWindow(calendar, year, dragonBoatDates[year], daysBefore = 1, daysAfter = 2)) {
            return dragonBoatEvent()
        }
        if (month == 7 && day in 5..9) return tanabataEvent()
        if (month == 8 && day in 14..16) return indiaIndependenceDayEvent()
        if (isWithinWindow(calendar, year, midAutumnDates[year], daysBefore = 2, daysAfter = 2)) {
            return midAutumnEvent()
        }
        if (month == 9 && day in 26..28) return worldTourismDayEvent()
        if (month == 10 && day >= 24 || (month == 11 && day <= 1)) return halloweenEvent()

        // 2. Broad regional / global seasonal backdrops filling the entire year
        return when {
            (month == 3 && day >= 20) || (month == 4 && day <= 19) -> sakuraSeasonEvent()
            month == 11 && day >= 16 -> japanMomijiEvent()
            month == 1 || month == 2 || month == 12 -> winterSnowEvent()
            month in 3..5 -> springBlossomEvent()
            month in 6..7 -> summerSunEvent()
            month == 8 -> monsoonSeasonEvent()
            else -> autumnLeafEvent()
        }
    }

    private fun isWithinWindow(
        calendar: Calendar,
        year: Int,
        monthDay: Pair<Int, Int>?,
        daysBefore: Int,
        daysAfter: Int
    ): Boolean {
        if (monthDay == null) return false
        val target = Calendar.getInstance().apply {
            clear()
            set(year, monthDay.first - 1, monthDay.second)
        }
        val current = Calendar.getInstance().apply {
            clear()
            set(year, calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
        }
        val diffDays = ((current.timeInMillis - target.timeInMillis) / 86_400_000L).toInt()
        return diffDays in -daysBefore..daysAfter
    }

    fun wishFor(event: SeasonalEventInfo): String = when (event.id) {
        "christmas" -> "Merry Christmas! Wishing you joyful skies & safe travels."
        "new_year" -> "Happy New Year! Here's to bright journeys ahead."
        "chinese_new_year" -> "Happy Lunar New Year! Wishing prosperity & smooth flights."
        "pongal" -> "Happy Pongal & Sankranti! Warm wishes for safe journeys."
        "republic_day" -> "Happy Republic Day! Celebrating skies that unite us."
        "independence_day" -> "Happy Independence Day! Proud wishes for clear horizons."
        "valentines" -> "Happy Valentine's Day! Share every mile with love."
        "holi" -> "Happy Holi! Wishing colorful days & joyful travels."
        "st_patricks" -> "Happy St. Patrick's Day! Lucky skies wherever you fly."
        "eid" -> "Eid Mubarak! Wishing peace, blessings & safe journeys."
        "sakura" -> "Enjoy Sakura Season! Wishing gentle breezes & bright trips."
        "songkran" -> "Happy Songkran! Refreshing wishes for the year ahead."
        "earth_day" -> "Happy Earth Day! Travel mindful, explore kindly."
        "dragon_boat" -> "Happy Dragon Boat Festival! Fair winds & smooth skies."
        "tanabata" -> "Happy Tanabata! May every journey fulfill a wish."
        "mid_autumn" -> "Happy Mid-Autumn Festival! Warm wishes under bright skies."
        "world_tourism" -> "Happy World Tourism Day! Go further, stay connected."
        "halloween" -> "Happy Halloween! Wishing thrilling trips & safe landings."
        "diwali" -> "Happy Diwali! Wishing bright lights & smooth flights."
        "momiji" -> "Enjoy Momiji Season! Crisp golden views on every route."
        "winter" -> "Cozy winter skies · Safe journeys across every time zone."
        "spring" -> "Fresh spring breezes · Happy travels worldwide."
        "summer" -> "Sunny summer skies · Wishing effortless getaways."
        "monsoon" -> "Monsoon travel season · Stay live with real-time radar."
        "autumn" -> "Crisp autumn skies · Smooth departures everywhere."
        else -> "Safe travels across every time zone."
    }

    private fun christmasEvent() = SeasonalEventInfo(
        id = "christmas",
        label = "Christmas",
        description = "Christmas Santa beanie hat with falling snow",
        ornament = SeasonalOrnament.CHRISTMAS_BEANIE,
        particleStyle = SeasonalParticleStyle.SNOWFLAKES,
        accentColor = Color(0xFFDC2626),
        particleColorsDark = listOf(Color.White, Color(0xFFE0F2FE), Color(0xFFBAE6FD)),
        particleColorsLight = listOf(Color(0xFF60A5FA), Color(0xFF93C5FD), Color(0xFFFFFFFF)),
        particleCount = 22
    )

    private fun newYearEvent() = SeasonalEventInfo(
        id = "new_year",
        label = "New Year",
        description = "New Year party hat with golden confetti sparkles",
        ornament = SeasonalOrnament.NEW_YEAR_PARTY_HAT,
        particleStyle = SeasonalParticleStyle.CONFETTI_SPARKLES,
        accentColor = Color(0xFFF59E0B),
        particleColorsDark = listOf(Color(0xFFFDE047), Color(0xFF38BDF8), Color(0xFFF472B6), Color.White),
        particleColorsLight = listOf(Color(0xFFD97706), Color(0xFF0284C7), Color(0xFFDB2777), Color(0xFF7C3AED)),
        particleCount = 20
    )

    private fun chineseNewYearEvent() = SeasonalEventInfo(
        id = "chinese_new_year",
        label = "Lunar New Year",
        description = "Chinese red lantern with rising gold sparks",
        ornament = SeasonalOrnament.CHINESE_LANTERN,
        particleStyle = SeasonalParticleStyle.LANTERN_EMBERS,
        accentColor = Color(0xFFDC2626),
        particleColorsDark = listOf(Color(0xFFFACC15), Color(0xFFEF4444), Color(0xFFFDBA74)),
        particleColorsLight = listOf(Color(0xFFDC2626), Color(0xFFD97706), Color(0xFFEA580C)),
        particleCount = 18
    )

    private fun pongalEvent() = SeasonalEventInfo(
        id = "pongal",
        label = "Pongal & Sankranti",
        description = "Festival kite with soaring color diamonds",
        ornament = SeasonalOrnament.PONGAL_KITE,
        particleStyle = SeasonalParticleStyle.KITE_DIAMONDS,
        accentColor = Color(0xFFF59E0B),
        particleColorsDark = listOf(Color(0xFFFBBF24), Color(0xFF34D399), Color(0xFFFB7185), Color(0xFF38BDF8)),
        particleColorsLight = listOf(Color(0xFFD97706), Color(0xFF059669), Color(0xFFE11D48), Color(0xFF0284C7)),
        particleCount = 16
    )

    private fun indiaRepublicDayEvent() = SeasonalEventInfo(
        id = "republic_day",
        label = "Republic Day",
        description = "Indian tricolor emblem with drifting saffron, white, and green petals",
        ornament = SeasonalOrnament.INDIA_TRICOLOR,
        particleStyle = SeasonalParticleStyle.TRICOLOR_PETALS,
        accentColor = Color(0xFFFF9933),
        particleColorsDark = listOf(Color(0xFFFF9933), Color.White, Color(0xFF138808)),
        particleColorsLight = listOf(Color(0xFFEA580C), Color(0xFF64748B), Color(0xFF15803D)),
        particleCount = 18
    )

    private fun indiaIndependenceDayEvent() = SeasonalEventInfo(
        id = "independence_day",
        label = "Independence Day",
        description = "Indian tricolor emblem with drifting saffron, white, and green petals",
        ornament = SeasonalOrnament.INDIA_TRICOLOR,
        particleStyle = SeasonalParticleStyle.TRICOLOR_PETALS,
        accentColor = Color(0xFFFF9933),
        particleColorsDark = listOf(Color(0xFFFF9933), Color.White, Color(0xFF138808)),
        particleColorsLight = listOf(Color(0xFFEA580C), Color(0xFF64748B), Color(0xFF15803D)),
        particleCount = 18
    )

    private fun valentinesEvent() = SeasonalEventInfo(
        id = "valentines",
        label = "Valentine's",
        description = "Valentine heart with floating rose hearts",
        ornament = SeasonalOrnament.VALENTINE_HEART,
        particleStyle = SeasonalParticleStyle.HEARTS,
        accentColor = Color(0xFFE11D48),
        particleColorsDark = listOf(Color(0xFFFB7185), Color(0xFFF43F5E), Color(0xFFFDA4AF)),
        particleColorsLight = listOf(Color(0xFFE11D48), Color(0xFFEC4899), Color(0xFFFB7185)),
        particleCount = 15
    )

    private fun holiEvent() = SeasonalEventInfo(
        id = "holi",
        label = "Holi",
        description = "Festival of colors splash with floating gulal powder puffs",
        ornament = SeasonalOrnament.HOLI_SPLASH,
        particleStyle = SeasonalParticleStyle.COLOR_POWDER,
        accentColor = Color(0xFFEC4899),
        particleColorsDark = listOf(Color(0xFFEC4899), Color(0xFFFACC15), Color(0xFF22D3EE), Color(0xFFA78BFA), Color(0xFF4ADE80)),
        particleColorsLight = listOf(Color(0xFFDB2777), Color(0xFFD97706), Color(0xFF0891B2), Color(0xFF7C3AED), Color(0xFF16A34A)),
        particleCount = 20
    )

    private fun stPatricksEvent() = SeasonalEventInfo(
        id = "st_patricks",
        label = "St. Patrick's",
        description = "Lucky shamrock with floating emerald leaves",
        ornament = SeasonalOrnament.SHAMROCK,
        particleStyle = SeasonalParticleStyle.EMERALD_LEAVES,
        accentColor = Color(0xFF16A34A),
        particleColorsDark = listOf(Color(0xFF4ADE80), Color(0xFF22C55E), Color(0xFFFDE047)),
        particleColorsLight = listOf(Color(0xFF15803D), Color(0xFF16A34A), Color(0xFF059669)),
        particleCount = 16
    )

    private fun eidEvent() = SeasonalEventInfo(
        id = "eid",
        label = "Eid Mubarak",
        description = "Crescent moon and twinkling golden stars",
        ornament = SeasonalOrnament.EID_CRESCENT,
        particleStyle = SeasonalParticleStyle.STARS_CRESCENT,
        accentColor = Color(0xFF10B981),
        particleColorsDark = listOf(Color(0xFFFDE047), Color(0xFF34D399), Color.White),
        particleColorsLight = listOf(Color(0xFF059669), Color(0xFFD97706), Color(0xFF0D9488)),
        particleCount = 18
    )

    private fun sakuraSeasonEvent() = SeasonalEventInfo(
        id = "sakura",
        label = "Sakura Season",
        description = "Japanese cherry blossom with drifting pink petals",
        ornament = SeasonalOrnament.SAKURA_BLOSSOM,
        particleStyle = SeasonalParticleStyle.SAKURA_PETALS,
        accentColor = Color(0xFFF472B6),
        particleColorsDark = listOf(Color(0xFFFBCFE8), Color(0xFFF9A8D4), Color(0xFFF472B6)),
        particleColorsLight = listOf(Color(0xFFEC4899), Color(0xFFF472B6), Color(0xFFFB7185)),
        particleCount = 18,
        isFestival = true
    )

    private fun songkranEvent() = SeasonalEventInfo(
        id = "songkran",
        label = "Songkran",
        description = "Thai New Year water splash with cool droplets",
        ornament = SeasonalOrnament.SONGKRAN_DROP,
        particleStyle = SeasonalParticleStyle.WATER_DROPLETS,
        accentColor = Color(0xFF0EA5E9),
        particleColorsDark = listOf(Color(0xFF7DD3FC), Color(0xFF38BDF8), Color.White),
        particleColorsLight = listOf(Color(0xFF0284C7), Color(0xFF0EA5E9), Color(0xFF38BDF8)),
        particleCount = 18
    )

    private fun earthDayEvent() = SeasonalEventInfo(
        id = "earth_day",
        label = "Earth Day",
        description = "Green leaf emblem with drifting nature sparkles",
        ornament = SeasonalOrnament.EARTH_LEAF,
        particleStyle = SeasonalParticleStyle.EMERALD_LEAVES,
        accentColor = Color(0xFF22C55E),
        particleColorsDark = listOf(Color(0xFF4ADE80), Color(0xFF38BDF8), Color(0xFF86EFAC)),
        particleColorsLight = listOf(Color(0xFF16A34A), Color(0xFF0284C7), Color(0xFF10B981)),
        particleCount = 16
    )

    private fun dragonBoatEvent() = SeasonalEventInfo(
        id = "dragon_boat",
        label = "Dragon Boat",
        description = "Chinese Dragon Boat wave with sparkling water droplets",
        ornament = SeasonalOrnament.DRAGON_WAVE,
        particleStyle = SeasonalParticleStyle.WATER_DROPLETS,
        accentColor = Color(0xFF14B8A6),
        particleColorsDark = listOf(Color(0xFF5EEAD4), Color(0xFF38BDF8), Color(0xFFFACC15)),
        particleColorsLight = listOf(Color(0xFF0F766E), Color(0xFF0284C7), Color(0xFFD97706)),
        particleCount = 16
    )

    private fun tanabataEvent() = SeasonalEventInfo(
        id = "tanabata",
        label = "Tanabata",
        description = "Japanese Star Festival with twinkling wish stars",
        ornament = SeasonalOrnament.TANABATA_STAR,
        particleStyle = SeasonalParticleStyle.STARS_CRESCENT,
        accentColor = Color(0xFF38BDF8),
        particleColorsDark = listOf(Color(0xFFFDE047), Color(0xFF7DD3FC), Color(0xFFC4B5FD), Color.White),
        particleColorsLight = listOf(Color(0xFF0284C7), Color(0xFF7C3AED), Color(0xFFD97706)),
        particleCount = 20
    )

    private fun midAutumnEvent() = SeasonalEventInfo(
        id = "mid_autumn",
        label = "Mid-Autumn",
        description = "Golden full moon with warm floating lantern embers",
        ornament = SeasonalOrnament.MID_AUTUMN_MOON,
        particleStyle = SeasonalParticleStyle.LANTERN_EMBERS,
        accentColor = Color(0xFFFBBF24),
        particleColorsDark = listOf(Color(0xFFFDE68A), Color(0xFFFBBF24), Color(0xFFF97316)),
        particleColorsLight = listOf(Color(0xFFD97706), Color(0xFFEA580C), Color(0xFFB45309)),
        particleCount = 18
    )

    private fun worldTourismDayEvent() = SeasonalEventInfo(
        id = "world_tourism",
        label = "World Tourism",
        description = "Travel compass star with golden sparkles",
        ornament = SeasonalOrnament.COMPASS_STAR,
        particleStyle = SeasonalParticleStyle.CONFETTI_SPARKLES,
        accentColor = Color(0xFF38BDF8),
        particleColorsDark = listOf(Color(0xFF38BDF8), Color(0xFFFBBF24), Color(0xFF34D399)),
        particleColorsLight = listOf(Color(0xFF0284C7), Color(0xFFD97706), Color(0xFF059669)),
        particleCount = 16
    )

    private fun halloweenEvent() = SeasonalEventInfo(
        id = "halloween",
        label = "Halloween",
        description = "Witch hat with floating orange and violet sparks",
        ornament = SeasonalOrnament.HALLOWEEN_HAT,
        particleStyle = SeasonalParticleStyle.SPOOKY_SPARKS,
        accentColor = Color(0xFFF97316),
        particleColorsDark = listOf(Color(0xFFF97316), Color(0xFFA78BFA), Color(0xFFFDE047)),
        particleColorsLight = listOf(Color(0xFFEA580C), Color(0xFF7C3AED), Color(0xFFD97706)),
        particleCount = 18
    )

    private fun diwaliEvent() = SeasonalEventInfo(
        id = "diwali",
        label = "Diwali",
        description = "Festival of lights diya with warm rising golden sparks",
        ornament = SeasonalOrnament.DIWALI_DIYA,
        particleStyle = SeasonalParticleStyle.LANTERN_EMBERS,
        accentColor = Color(0xFFF59E0B),
        particleColorsDark = listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFFB923C), Color(0xFFF472B6)),
        particleColorsLight = listOf(Color(0xFFD97706), Color(0xFFEA580C), Color(0xFFDB2777)),
        particleCount = 22
    )

    private fun japanMomijiEvent() = SeasonalEventInfo(
        id = "momiji",
        label = "Momiji Autumn",
        description = "Japanese maple leaf with drifting crimson and gold leaves",
        ornament = SeasonalOrnament.MAPLE_LEAF,
        particleStyle = SeasonalParticleStyle.AUTUMN_LEAVES,
        accentColor = Color(0xFFDC2626),
        particleColorsDark = listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFBBF24)),
        particleColorsLight = listOf(Color(0xFFDC2626), Color(0xFFEA580C), Color(0xFFD97706)),
        particleCount = 16,
        isFestival = true
    )

    private fun winterSnowEvent() = SeasonalEventInfo(
        id = "winter",
        label = "Winter",
        description = "Winter snowflake with gentle drifting snow",
        ornament = SeasonalOrnament.WINTER_SNOWFLAKE,
        particleStyle = SeasonalParticleStyle.SNOWFLAKES,
        accentColor = Color(0xFF7DD3FC),
        particleColorsDark = listOf(Color.White, Color(0xFFBAE6FD)),
        particleColorsLight = listOf(Color(0xFF60A5FA), Color(0xFF93C5FD)),
        particleCount = 14,
        isFestival = false
    )

    private fun springBlossomEvent() = SeasonalEventInfo(
        id = "spring",
        label = "Spring",
        description = "Spring blossom with soft floating petals",
        ornament = SeasonalOrnament.SPRING_BLOSSOM,
        particleStyle = SeasonalParticleStyle.SAKURA_PETALS,
        accentColor = Color(0xFFF472B6),
        particleColorsDark = listOf(Color(0xFFF9A8D4), Color(0xFF86EFAC), Color(0xFFFDE047)),
        particleColorsLight = listOf(Color(0xFFEC4899), Color(0xFF22C55E), Color(0xFFEAB308)),
        particleCount = 12,
        isFestival = false
    )

    private fun summerSunEvent() = SeasonalEventInfo(
        id = "summer",
        label = "Summer",
        description = "Bright summer sun with warm floating shimmer",
        ornament = SeasonalOrnament.SUMMER_SUN,
        particleStyle = SeasonalParticleStyle.SUN_SHIMMER,
        accentColor = Color(0xFFF59E0B),
        particleColorsDark = listOf(Color(0xFFFDE047), Color(0xFFFBBF24), Color(0xFF7DD3FC)),
        particleColorsLight = listOf(Color(0xFFD97706), Color(0xFFEAB308), Color(0xFF0284C7)),
        particleCount = 12,
        isFestival = false
    )

    private fun monsoonSeasonEvent() = SeasonalEventInfo(
        id = "monsoon",
        label = "Monsoon",
        description = "Monsoon raindrop with gentle slanted raindrops",
        ornament = SeasonalOrnament.MONSOON_DROP,
        particleStyle = SeasonalParticleStyle.WATER_DROPLETS,
        accentColor = Color(0xFF38BDF8),
        particleColorsDark = listOf(Color(0xFF7DD3FC), Color(0xFF38BDF8), Color(0xFF94A3B8)),
        particleColorsLight = listOf(Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFF64748B)),
        particleCount = 14,
        isFestival = false
    )

    private fun autumnLeafEvent() = SeasonalEventInfo(
        id = "autumn",
        label = "Autumn",
        description = "Autumn leaf with gently drifting amber leaves",
        ornament = SeasonalOrnament.AUTUMN_LEAF,
        particleStyle = SeasonalParticleStyle.AUTUMN_LEAVES,
        accentColor = Color(0xFFEA580C),
        particleColorsDark = listOf(Color(0xFFFB923C), Color(0xFFFBBF24), Color(0xFFEF4444)),
        particleColorsLight = listOf(Color(0xFFEA580C), Color(0xFFD97706), Color(0xFFDC2626)),
        particleCount = 12,
        isFestival = false
    )
}
