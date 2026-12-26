package com.example

import com.example.data.model.ConverterCategory
import com.example.data.model.CurrencyMeta
import com.example.data.model.GroupEntity
import com.example.data.model.GroupInviteCodec
import com.example.data.model.LanguageOption
import com.example.data.model.UnitConverterEngine
import com.example.data.model.WorldTimeDirectory
import com.example.data.remote.AirportDirectory
import com.example.data.remote.AmenityCategory
import com.example.data.remote.FlightRoute
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveFlightStatus
import com.example.ui.theme.AppTheme
import com.example.ui.theme.GeminiLightColorScheme
import com.example.ui.theme.resolveThemeTokens
import com.example.ui.theme.tabular
import androidx.compose.ui.text.TextStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GroupInviteCodecTest {

    @Test
    fun defaultCurrency_isInr() {
        assertEquals("INR", CurrencyMeta.DEFAULT_HOME_CURRENCY)
        assertEquals("₹", CurrencyMeta.byCode("INR").symbol)
    }

    @Test
    fun encodeAndParseInvite_roundTripsGroupDetails() {
        val original = GroupEntity(
            name = "Goa Weekend",
            emoji = "🏖️",
            isPersonal = false,
            currency = "INR",
            membersCsv = "You,Aarav,Priya",
            joinCode = "QP-GOA4"
        )
        val encoded = GroupInviteCodec.encodeInvite(original)
        val decoded = GroupInviteCodec.parseJoinInput(encoded, fallbackCurrency = "INR")

        assertNotNull(decoded)
        assertEquals("Goa Weekend", decoded!!.name)
        assertEquals("INR", decoded.currency)
        assertEquals("QP-GOA4", decoded.joinCode)
        assertEquals("🏖️", decoded.emoji)
        assertTrue(decoded.members.contains("Aarav"))
        assertTrue(decoded.members.contains("You"))
    }

    @Test
    fun buildJoinLink_roundTripsThroughParseJoinInput() {
        val original = GroupEntity(
            name = "Bangkok Trip",
            emoji = "🇹🇭",
            isPersonal = false,
            currency = "THB",
            membersCsv = "You,Karthik,Senthil",
            joinCode = "QP-BKK9"
        )
        val link = GroupInviteCodec.buildJoinLink(original)
        assertTrue(link.startsWith(GroupInviteCodec.JOIN_LINK_BASE))

        val decoded = GroupInviteCodec.parseJoinInput(link, fallbackCurrency = "INR")
        assertNotNull(decoded)
        assertEquals("Bangkok Trip", decoded!!.name)
        assertEquals("THB", decoded.currency)
        assertEquals("QP-BKK9", decoded.joinCode)
        assertTrue(decoded.members.contains("Karthik"))
    }

    @Test
    fun parseJoinInput_acceptsShortInviteCode() {
        val decoded = GroupInviteCodec.parseJoinInput("flt2ab", fallbackCurrency = "INR")
        assertNotNull(decoded)
        assertEquals("QP-FLT2AB", decoded!!.joinCode)
        assertEquals("INR", decoded.currency)
    }

    @Test
    fun translateLanguagesIncludeThai() {
        val thai = LanguageOption.supported.firstOrNull { it.code == "th" }
        assertNotNull(thai)
        assertEquals("Thai", thai!!.label)
        assertEquals("th-TH", thai.bcp47)
    }

    @Test
    fun travelThemeSystem_hasAll20ThemesAndTabularNumerals() {
        assertEquals(20, AppTheme.entries.size)
        assertTrue(
            AppTheme.entries.containsAll(
                listOf(
                    AppTheme.MINIMAL_VIBRANT,
                    AppTheme.AMOLED_NEON,
                    AppTheme.PASTEL_DOVE,
                    AppTheme.NEOMORPHIC_GLASS,
                    AppTheme.RETRO_NEON_80S,
                    AppTheme.MINIMALIST_MONO,
                    AppTheme.EDITORIAL_IOS,
                    AppTheme.NATURE_SEASONAL,
                    AppTheme.INTERACTIVE_3D,
                    AppTheme.OEM_STOCK_HUB,
                    AppTheme.APPLE_IOS,
                    AppTheme.SAMSUNG_ONE_UI,
                    AppTheme.VIVO_FUNTOUCH,
                    AppTheme.OPPO_COLOROS,
                    AppTheme.XIAOMI_HYPEROS,
                    AppTheme.HUAWEI_HARMONYOS,
                    AppTheme.NOTHING_OS,
                    AppTheme.ONEPLUS_OXYGENOS,
                    AppTheme.GOOGLE_PIXEL,
                    AppTheme.SONY_XPERIA
                )
            )
        )
        assertEquals(AppTheme.entries.size, AppTheme.entries.map { it.id }.toSet().size)
        assertTrue(LiveFlightRadarService.knownAirports.map { it.country }.distinct().size >= 95)
        assertEquals(AppTheme.MINIMALIST_MONO, AppTheme.fromId("unknown_theme"))
        assertEquals(AppTheme.AMOLED_NEON, AppTheme.fromId("red_eye_cockpit"))
        assertEquals("tnum", TextStyle.Default.tabular().fontFeatureSettings)

        val tokens = resolveThemeTokens(AppTheme.RETRO_NEON_80S, isDark = true, colorScheme = GeminiLightColorScheme)
        assertTrue(tokens.hasCenterSplitFlaps)
        val glassTokens = resolveThemeTokens(AppTheme.NEOMORPHIC_GLASS, isDark = false, colorScheme = GeminiLightColorScheme)
        assertTrue(glassTokens.isGlassEffect)
        assertEquals(4, listOf(tokens.sunriseGradient, tokens.daylightGradient, tokens.duskGradient, tokens.nightGradient).size)
    }

    @Test
    fun worldTimeDirectory_groupsGermanyAndIndonesiaTimeZonesOnSearch() {
        val now = java.time.Instant.ofEpochSecond(1_735_100_000L)
        val germany = WorldTimeDirectory.filterAndGroup(
            query = "Germany",
            normalizedLocalZone = "Asia/Kolkata",
            localOffsetSeconds = 19800,
            currentInstant = now
        )
        assertEquals(1, germany.size)
        assertTrue(germany.first().country.contains("UTC+01:00"))
        assertTrue(germany.first().primaryCity.contains("Germany"))
        assertTrue(germany.first().primaryCity.contains("Berlin"))

        val indonesia = WorldTimeDirectory.filterAndGroup(
            query = "indonesia",
            normalizedLocalZone = "Asia/Kolkata",
            localOffsetSeconds = 19800,
            currentInstant = now
        )
        assertEquals(3, indonesia.size)
        assertTrue(indonesia.any { it.primaryCity.contains("Jakarta") })
        assertTrue(indonesia.any { it.primaryCity.contains("Bali") })
        assertTrue(indonesia.any { it.primaryCity.contains("Jayapura") })
    }

    @Test
    fun unitConverterEngine_convertsLinearTempAndNumberSystemsAccurately() {
        val kmToM = UnitConverterEngine.convert(ConverterCategory.LENGTH, "km", "m", "1.5")
        assertEquals("1,500", kmToM)

        val cToF = UnitConverterEngine.convert(ConverterCategory.TEMPERATURE, "c", "f", "100")
        assertEquals("212", cToF)

        val decToHex = UnitConverterEngine.convert(ConverterCategory.NUMBER_SYSTEM, "dec", "hex", "255")
        assertEquals("FF", decToHex)

        val hexToBin = UnitConverterEngine.convert(ConverterCategory.NUMBER_SYSTEM, "hex", "bin", "1A")
        assertEquals("11010", hexToBin)
    }

    @Test
    fun airportDirectory_returnsAmenitiesAndFoodForMajorHubs() {
        val fra = AirportDirectory.detailsForRouteCode("FRA", "Frankfurt", "Frankfurt Airport", "Germany")
        assertEquals("FRA", fra.iata)
        assertTrue(fra.amenities.any { it.category == AmenityCategory.FOOD })
        assertTrue(fra.amenities.any { it.category == AmenityCategory.LOUNGE })
    }

    @Test
    fun curatedFlightLookup_returnsNullForUnknownAndComputesMandatoryTimes() {
        assertNull(LiveFlightRadarService.generateCuratedFlight("ZZ9999", 12.9941, 80.1709))

        val sq529 = LiveFlightRadarService.generateCuratedFlight("SQ529", 12.9941, 80.1709)
        assertNotNull(sq529)
        assertTrue(sq529!!.isInternational())
        val times = sq529.computeScheduleTimes(nowMillis = 1_735_000_000_000L)
        assertTrue(times.gateDepartureDisplay.isNotBlank())
        assertTrue(times.takeoffDisplay.isNotBlank())
        assertTrue(times.landingDisplay.isNotBlank())
        assertTrue(times.gateArrivalDisplay.isNotBlank())
        assertTrue(times.directDistanceLabel.contains("km"))
    }

    @Test
    fun domesticFlight_isNotMarkedInternational() {
        val domestic = LiveAircraftFlight(
            hex = "test_dom",
            callsign = "IGO214",
            iataCode = "6E214",
            airline = "IndiGo",
            aircraftType = "Airbus A320neo",
            registration = "VT-IZK",
            altitudeFeet = 34000,
            groundSpeedKmh = 790,
            headingDeg = 140,
            verticalRateFpm = 0,
            distanceKm = 45,
            latitude = 15.0,
            longitude = 77.0,
            status = LiveFlightStatus.IN_AIR,
            phaseDetail = "Cruising",
            isCargo = false,
            squawk = "2145",
            route = FlightRoute(
                originIata = "BOM",
                originCity = "Mumbai",
                originName = "CSMIA",
                destinationIata = "MAA",
                destinationCity = "Chennai",
                destinationName = "Chennai Intl",
                originLat = 19.0896,
                originLon = 72.8656,
                destinationLat = 12.9941,
                destinationLon = 80.1709,
                originCountry = "India",
                destinationCountry = "India"
            )
        )
        assertFalse(domestic.isInternational())
    }

    @Test
    fun longDomesticRoute_maaToDel_isNotMarkedInternational() {
        val domesticLongHaul = LiveAircraftFlight(
            hex = "test_maa_del",
            callsign = "AIC440",
            iataCode = "AI440",
            airline = "Air India",
            aircraftType = "Airbus A321neo",
            registration = "VT-RTD",
            altitudeFeet = 36000,
            groundSpeedKmh = 840,
            headingDeg = 350,
            verticalRateFpm = 0,
            distanceKm = 120,
            latitude = 20.5,
            longitude = 78.6,
            status = LiveFlightStatus.IN_AIR,
            phaseDetail = "Cruising",
            isCargo = false,
            squawk = "4401",
            route = FlightRoute(
                originIata = "MAA",
                originCity = "Chennai",
                originName = "Chennai International",
                destinationIata = "DEL",
                destinationCity = "New Delhi",
                destinationName = "Indira Gandhi International",
                originLat = 12.9941,
                originLon = 80.1709,
                destinationLat = 28.5562,
                destinationLon = 77.1000,
                originCountry = "India",
                destinationCountry = "India"
            )
        )
        assertFalse(domesticLongHaul.isInternational())
    }
}
