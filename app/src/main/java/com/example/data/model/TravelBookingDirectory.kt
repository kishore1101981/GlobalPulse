package com.example.data.model

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.Color
import java.util.Locale

enum class BookingCategory(val label: String) {
    HOTEL("Hotel"),
    CAB("Cab"),
    FOOD("Food")
}

data class BookingAppOption(
    val id: String,
    val name: String,
    val category: BookingCategory,
    val subtitle: String,
    val badge: String,
    val brandColor: Color,
    val webUrl: String,
    val packageName: String? = null
)

data class RegionalBookingSet(
    val countryCode: String,
    val regionLabel: String,
    val hotels: List<BookingAppOption>,
    val cabs: List<BookingAppOption>,
    val foods: List<BookingAppOption>
) {
    fun appsFor(category: BookingCategory): List<BookingAppOption> = when (category) {
        BookingCategory.HOTEL -> hotels
        BookingCategory.CAB -> cabs
        BookingCategory.FOOD -> foods
    }
}

/**
 * Dynamic region-aware directory of Hotel, Cab, and Food booking apps
 * based on the user's current phone location / country code.
 */
object TravelBookingDirectory {

    // --- Hotel & Stay Apps ---
    private val bookingCom = BookingAppOption(
        id = "booking",
        name = "Booking.com",
        category = BookingCategory.HOTEL,
        subtitle = "Global hotels & flexible stays",
        badge = "Global",
        brandColor = Color(0xFF003580),
        webUrl = "https://www.booking.com",
        packageName = "com.booking"
    )
    private val expedia = BookingAppOption(
        id = "expedia",
        name = "Expedia",
        category = BookingCategory.HOTEL,
        subtitle = "Hotels, flights & bundles",
        badge = "Popular",
        brandColor = Color(0xFF1D4ED8),
        webUrl = "https://www.expedia.com",
        packageName = "com.expedia.bookings"
    )
    private val agoda = BookingAppOption(
        id = "agoda",
        name = "Agoda",
        category = BookingCategory.HOTEL,
        subtitle = "Top rates across Asia & global",
        badge = "Asia",
        brandColor = Color(0xFF2563EB),
        webUrl = "https://www.agoda.com",
        packageName = "com.agoda.mobile.consumer"
    )
    private val airbnb = BookingAppOption(
        id = "airbnb",
        name = "Airbnb",
        category = BookingCategory.HOTEL,
        subtitle = "Homes, apartments & villas",
        badge = "Stays",
        brandColor = Color(0xFFFF385C),
        webUrl = "https://www.airbnb.com",
        packageName = "com.airbnb.android"
    )
    private val tripCom = BookingAppOption(
        id = "trip",
        name = "Trip.com",
        category = BookingCategory.HOTEL,
        subtitle = "Hotels, trains & flights",
        badge = "Asia",
        brandColor = Color(0xFF287DFA),
        webUrl = "https://www.trip.com",
        packageName = "ctrip.english"
    )
    private val hotelsCom = BookingAppOption(
        id = "hotels",
        name = "Hotels.com",
        category = BookingCategory.HOTEL,
        subtitle = "Member pricing & rewards",
        badge = "Deals",
        brandColor = Color(0xFFD32F2F),
        webUrl = "https://www.hotels.com",
        packageName = "com.hcom.android"
    )
    private val priceline = BookingAppOption(
        id = "priceline",
        name = "Priceline",
        category = BookingCategory.HOTEL,
        subtitle = "US deals & express rooms",
        badge = "Deals",
        brandColor = Color(0xFF007AFF),
        webUrl = "https://www.priceline.com",
        packageName = "com.priceline.android.negotiator"
    )
    private val hotelTonight = BookingAppOption(
        id = "hoteltonight",
        name = "HotelTonight",
        category = BookingCategory.HOTEL,
        subtitle = "Last-minute rooms nearby",
        badge = "Tonight",
        brandColor = Color(0xFF5B21B6),
        webUrl = "https://www.hoteltonight.com",
        packageName = "com.hoteltonight.android.prod"
    )
    private val oyo = BookingAppOption(
        id = "oyo",
        name = "OYO",
        category = BookingCategory.HOTEL,
        subtitle = "Budget AC rooms & 24/7 check-in",
        badge = "India",
        brandColor = Color(0xFFE11D48),
        webUrl = "https://www.oyorooms.com",
        packageName = "com.oyo.consumer"
    )
    private val makeMyTrip = BookingAppOption(
        id = "makemytrip",
        name = "MakeMyTrip",
        category = BookingCategory.HOTEL,
        subtitle = "Domestic & airport hotels",
        badge = "India",
        brandColor = Color(0xFFDC2626),
        webUrl = "https://www.makemytrip.com/hotels/",
        packageName = "com.makemytrip"
    )
    private val goibibo = BookingAppOption(
        id = "goibibo",
        name = "Goibibo",
        category = BookingCategory.HOTEL,
        subtitle = "Fast domestic stay deals",
        badge = "India",
        brandColor = Color(0xFFEA580C),
        webUrl = "https://www.goibibo.com/hotels/",
        packageName = "com.goibibo"
    )

    // --- Cab & Ride-Hailing Apps ---
    private val uber = BookingAppOption(
        id = "uber",
        name = "Uber",
        category = BookingCategory.CAB,
        subtitle = "Global cars, SUVs & airport rides",
        badge = "Global",
        brandColor = Color(0xFF18181B),
        webUrl = "https://m.uber.com",
        packageName = "com.ubercab"
    )
    private val ola = BookingAppOption(
        id = "ola",
        name = "OLA",
        category = BookingCategory.CAB,
        subtitle = "Prime sedan, mini & auto cabs",
        badge = "India",
        brandColor = Color(0xFF16A34A),
        webUrl = "https://www.olacabs.com",
        packageName = "com.olacabs.customer"
    )
    private val rapido = BookingAppOption(
        id = "rapido",
        name = "Rapido",
        category = BookingCategory.CAB,
        subtitle = "Quick bike, auto & budget cab",
        badge = "India",
        brandColor = Color(0xFFCA8A04),
        webUrl = "https://www.rapido.bike",
        packageName = "com.rapido.passenger"
    )
    private val lyft = BookingAppOption(
        id = "lyft",
        name = "Lyft",
        category = BookingCategory.CAB,
        subtitle = "Fast airport & city pickups",
        badge = "North America",
        brandColor = Color(0xFFFF00BF),
        webUrl = "https://www.lyft.com",
        packageName = "me.lyft.android"
    )
    private val bolt = BookingAppOption(
        id = "bolt",
        name = "Bolt",
        category = BookingCategory.CAB,
        subtitle = "Cabs, scooters & quick rides",
        badge = "Fast",
        brandColor = Color(0xFF22C55E),
        webUrl = "https://bolt.eu",
        packageName = "ee.mtakso.client"
    )
    private val freeNow = BookingAppOption(
        id = "freenow",
        name = "Free Now",
        category = BookingCategory.CAB,
        subtitle = "European taxi & ride mobility",
        badge = "Europe",
        brandColor = Color(0xFFE11D48),
        webUrl = "https://www.free-now.com",
        packageName = "taxi.android.client"
    )
    private val grab = BookingAppOption(
        id = "grab",
        name = "Grab",
        category = BookingCategory.CAB,
        subtitle = "Cars, bikes & airport transfers",
        badge = "SE Asia",
        brandColor = Color(0xFF00B14F),
        webUrl = "https://www.grab.com",
        packageName = "com.grabtaxi.passenger"
    )
    private val didi = BookingAppOption(
        id = "didi",
        name = "DiDi",
        category = BookingCategory.CAB,
        subtitle = "Express cars & local taxis",
        badge = "Regional",
        brandColor = Color(0xFFFF7A00),
        webUrl = "https://www.didiglobal.com",
        packageName = "com.didiglobal.passenger"
    )
    private val careem = BookingAppOption(
        id = "careem",
        name = "Careem",
        category = BookingCategory.CAB,
        subtitle = "Airport rides & city taxis",
        badge = "Middle East",
        brandColor = Color(0xFF10B981),
        webUrl = "https://www.careem.com",
        packageName = "com.careem.acma"
    )
    private val cabify = BookingAppOption(
        id = "cabify",
        name = "Cabify",
        category = BookingCategory.CAB,
        subtitle = "Safe taxis & private cars",
        badge = "Regional",
        brandColor = Color(0xFF7145D6),
        webUrl = "https://cabify.com",
        packageName = "com.cabify.rider"
    )

    // --- Food Delivery Apps ---
    private val zomato = BookingAppOption(
        id = "zomato",
        name = "Zomato",
        category = BookingCategory.FOOD,
        subtitle = "Restaurant delivery & dining",
        badge = "India",
        brandColor = Color(0xFFE23744),
        webUrl = "https://www.zomato.com",
        packageName = "com.application.zomato"
    )
    private val swiggy = BookingAppOption(
        id = "swiggy",
        name = "Swiggy",
        category = BookingCategory.FOOD,
        subtitle = "Food delivery & quick commerce",
        badge = "India",
        brandColor = Color(0xFFFC8019),
        webUrl = "https://www.swiggy.com",
        packageName = "in.swiggy.android"
    )
    private val uberEats = BookingAppOption(
        id = "ubereats",
        name = "Uber Eats",
        category = BookingCategory.FOOD,
        subtitle = "Global restaurant delivery",
        badge = "Global",
        brandColor = Color(0xFF06C167),
        webUrl = "https://www.ubereats.com",
        packageName = "com.ubercab.eats"
    )
    private val doorDash = BookingAppOption(
        id = "doordash",
        name = "DoorDash",
        category = BookingCategory.FOOD,
        subtitle = "Top US food delivery",
        badge = "US/CA",
        brandColor = Color(0xFFFF3008),
        webUrl = "https://www.doordash.com",
        packageName = "com.dd.doordash"
    )
    private val grubhub = BookingAppOption(
        id = "grubhub",
        name = "Grubhub",
        category = BookingCategory.FOOD,
        subtitle = "Local city takeout & delivery",
        badge = "US",
        brandColor = Color(0xFFF63440),
        webUrl = "https://www.grubhub.com",
        packageName = "com.grubhub.android"
    )
    private val deliveroo = BookingAppOption(
        id = "deliveroo",
        name = "Deliveroo",
        category = BookingCategory.FOOD,
        subtitle = "Fast city restaurant delivery",
        badge = "UK/EU",
        brandColor = Color(0xFF00CCBC),
        webUrl = "https://deliveroo.co.uk",
        packageName = "com.deliveroo.orderapp"
    )
    private val justEat = BookingAppOption(
        id = "justeat",
        name = "Just Eat",
        category = BookingCategory.FOOD,
        subtitle = "Takeaway & local favorites",
        badge = "Europe",
        brandColor = Color(0xFFFF8000),
        webUrl = "https://www.justeattakeaway.com",
        packageName = "com.justeat.app.uk"
    )
    private val wolt = BookingAppOption(
        id = "wolt",
        name = "Wolt",
        category = BookingCategory.FOOD,
        subtitle = "Nordics & Central Europe food",
        badge = "Europe",
        brandColor = Color(0xFF009DE0),
        webUrl = "https://wolt.com",
        packageName = "com.wolt.android"
    )
    private val glovo = BookingAppOption(
        id = "glovo",
        name = "Glovo",
        category = BookingCategory.FOOD,
        subtitle = "Food & essentials delivery",
        badge = "Europe",
        brandColor = Color(0xFF00A082),
        webUrl = "https://glovoapp.com",
        packageName = "com.glovo"
    )
    private val grabFood = BookingAppOption(
        id = "grabfood",
        name = "GrabFood",
        category = BookingCategory.FOOD,
        subtitle = "Top SE Asia food delivery",
        badge = "SE Asia",
        brandColor = Color(0xFF00B14F),
        webUrl = "https://food.grab.com",
        packageName = "com.grabtaxi.passenger"
    )
    private val foodpanda = BookingAppOption(
        id = "foodpanda",
        name = "foodpanda",
        category = BookingCategory.FOOD,
        subtitle = "Asia-Pacific quick delivery",
        badge = "APAC",
        brandColor = Color(0xFFD70F64),
        webUrl = "https://www.foodpanda.com",
        packageName = "com.global.foodpanda.android"
    )
    private val meituan = BookingAppOption(
        id = "meituan",
        name = "Meituan",
        category = BookingCategory.FOOD,
        subtitle = "China's leading delivery app",
        badge = "China",
        brandColor = Color(0xFFF59E0B),
        webUrl = "https://www.meituan.com",
        packageName = "com.sankuai.meituan"
    )

    private val northAmerica = setOf("US", "CA")
    private val ukIreland = setOf("GB", "IE")
    private val spainPortugal = setOf("ES", "PT")
    private val nordicsCentralEu = setOf("SE", "NO", "FI", "DK", "DE", "AT", "PL", "CZ", "HU", "EE", "LV", "LT", "IL")
    private val southWestEu = setOf("FR", "IT", "NL", "BE", "CH", "GR", "RO", "BG", "HR")
    private val southeastAsia = setOf("SG", "MY", "TH", "ID", "VN", "PH")
    private val eastAsiaNonCn = setOf("JP", "KR", "HK", "TW", "MO")
    private val middleEast = setOf("AE", "SA", "QA", "KW", "BH", "OM", "JO", "LB")
    private val africa = setOf("ZA", "NG", "KE", "EG", "GH", "MA", "TZ", "UG")
    private val latAm = setOf("BR", "MX", "AR", "CL", "CO", "PE", "EC", "UY")
    private val oceania = setOf("AU", "NZ")

    fun forCountry(countryCode: String?, cityHint: String? = null): RegionalBookingSet {
        val code = countryCode?.uppercase(Locale.ROOT)?.trim().orEmpty()
            .ifBlank { Locale.getDefault().country.uppercase(Locale.ROOT).ifBlank { "US" } }

        val countryName = runCatching {
            Locale("", code).getDisplayCountry(Locale.ENGLISH).takeIf { it.isNotBlank() }
        }.getOrNull() ?: code
        val regionLabel = if (!cityHint.isNullOrBlank()) "$cityHint, $code" else "$countryName ($code)"

        return when {
            code == "IN" -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(oyo, airbnb, makeMyTrip, goibibo, bookingCom, agoda),
                cabs = listOf(ola, uber, rapido),
                foods = listOf(zomato, swiggy)
            )

            code in northAmerica -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(expedia, bookingCom, airbnb, hotelsCom, priceline, hotelTonight),
                cabs = listOf(uber, lyft),
                foods = listOf(doorDash, uberEats, grubhub)
            )

            code in ukIreland -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, airbnb, expedia, hotelsCom),
                cabs = listOf(uber, bolt, freeNow),
                foods = listOf(deliveroo, justEat, uberEats)
            )

            code in spainPortugal -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, airbnb, expedia, hotelsCom),
                cabs = listOf(cabify, bolt, uber),
                foods = listOf(glovo, uberEats, deliveroo, justEat)
            )

            code in nordicsCentralEu -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, airbnb, expedia, hotelsCom),
                cabs = listOf(bolt, uber, freeNow),
                foods = listOf(wolt, justEat, uberEats, deliveroo)
            )

            code in southWestEu -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, airbnb, expedia, hotelsCom),
                cabs = listOf(bolt, uber, freeNow),
                foods = listOf(glovo, deliveroo, justEat, uberEats)
            )

            code in southeastAsia -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(agoda, tripCom, bookingCom, airbnb),
                cabs = listOf(grab, bolt, uber),
                foods = listOf(grabFood, foodpanda)
            )

            code == "CN" -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(tripCom, agoda, bookingCom, airbnb),
                cabs = listOf(didi),
                foods = listOf(meituan)
            )

            code in eastAsiaNonCn -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(agoda, tripCom, bookingCom, airbnb),
                cabs = listOf(uber, didi),
                foods = listOf(uberEats, foodpanda)
            )

            code in middleEast -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, airbnb, expedia, agoda),
                cabs = listOf(careem, uber),
                foods = listOf(deliveroo, uberEats)
            )

            code in africa -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, airbnb, expedia),
                cabs = listOf(bolt, uber),
                foods = listOf(uberEats, glovo)
            )

            code in latAm -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, airbnb, expedia),
                cabs = listOf(uber, cabify, didi),
                foods = listOf(uberEats, doorDash)
            )

            code in oceania -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, expedia, airbnb, agoda),
                cabs = listOf(uber, didi),
                foods = listOf(uberEats, doorDash)
            )

            else -> RegionalBookingSet(
                countryCode = code,
                regionLabel = regionLabel,
                hotels = listOf(bookingCom, expedia, agoda, airbnb, tripCom),
                cabs = listOf(uber, bolt),
                foods = listOf(uberEats, doorDash, deliveroo)
            )
        }
    }

    /** Infers an ISO country code from an airport country string or coordinates when Geocoder hasn't responded yet. */
    fun inferCountryCode(countryName: String?, lat: Double, lon: Double): String {
        val raw = countryName?.trim()?.lowercase(Locale.ROOT).orEmpty()
        when {
            raw.contains("india") -> return "IN"
            raw.contains("united states") || raw == "usa" || raw == "us" -> return "US"
            raw.contains("canada") -> return "CA"
            raw.contains("united kingdom") || raw == "uk" || raw.contains("britain") -> return "GB"
            raw.contains("ireland") -> return "IE"
            raw.contains("germany") -> return "DE"
            raw.contains("france") -> return "FR"
            raw.contains("spain") -> return "ES"
            raw.contains("portugal") -> return "PT"
            raw.contains("italy") -> return "IT"
            raw.contains("netherlands") -> return "NL"
            raw.contains("switzerland") -> return "CH"
            raw.contains("austria") -> return "AT"
            raw.contains("belgium") -> return "BE"
            raw.contains("sweden") -> return "SE"
            raw.contains("norway") -> return "NO"
            raw.contains("finland") -> return "FI"
            raw.contains("denmark") -> return "DK"
            raw.contains("poland") -> return "PL"
            raw.contains("singapore") -> return "SG"
            raw.contains("malaysia") -> return "MY"
            raw.contains("thailand") -> return "TH"
            raw.contains("indonesia") -> return "ID"
            raw.contains("vietnam") -> return "VN"
            raw.contains("philippines") -> return "PH"
            raw.contains("japan") -> return "JP"
            raw.contains("korea") -> return "KR"
            raw.contains("hong kong") -> return "HK"
            raw.contains("taiwan") -> return "TW"
            raw.contains("china") -> return "CN"
            raw.contains("uae") || raw.contains("emirates") || raw.contains("dubai") -> return "AE"
            raw.contains("qatar") || raw.contains("doha") -> return "QA"
            raw.contains("saudi") -> return "SA"
            raw.contains("australia") -> return "AU"
            raw.contains("new zealand") -> return "NZ"
            raw.contains("brazil") -> return "BR"
            raw.contains("mexico") -> return "MX"
            raw.contains("south africa") -> return "ZA"
        }

        // Coordinate fallback
        return when {
            lat in 6.0..37.5 && lon in 68.0..97.5 -> "IN"
            lat in 22.5..26.5 && lon in 51.0..56.5 -> "AE"
            lat in 24.4..26.2 && lon in 50.6..51.7 -> "QA"
            lat in 1.1..1.5 && lon in 103.6..104.1 -> "SG"
            lat in 1.0..7.0 && lon in 99.6..104.6 -> "MY"
            lat in 5.6..20.5 && lon in 97.3..105.6 -> "TH"
            lat in 30.0..46.0 && lon in 129.0..146.0 -> "JP"
            lat in 33.0..39.0 && lon in 124.5..131.0 -> "KR"
            lat in 18.0..54.0 && lon in 73.5..135.0 -> "CN"
            lat in 49.8..60.9 && lon in -8.7..1.8 -> "GB"
            lat in 24.0..50.0 && lon in -125.0..-66.0 -> "US"
            lat in 41.0..83.0 && lon in -141.0..-52.0 -> "CA"
            lat in -44.0..-10.0 && lon in 112.0..154.0 -> "AU"
            lat in 36.0..43.8 && lon in -9.5..3.5 -> "ES"
            lat in 47.0..55.2 && lon in 5.8..15.1 -> "DE"
            lat in 41.3..51.2 && lon in -5.2..9.6 -> "FR"
            else -> Locale.getDefault().country.uppercase(Locale.ROOT).ifBlank { "US" }
        }
    }

    /** Returns true when the given package is installed and visible to the app on this device. */
    fun isPackageInstalled(context: Context, packageName: String?): Boolean {
        if (packageName.isNullOrBlank()) return false
        val pm = context.packageManager
        if (runCatching { pm.getLaunchIntentForPackage(packageName) }.getOrNull() != null) {
            return true
        }
        return runCatching { pm.getPackageInfo(packageName, 0) }.isSuccess
    }

    /** Returns true when the booking app is installed on this device. */
    fun isAppInstalled(context: Context, option: BookingAppOption): Boolean =
        isPackageInstalled(context, option.packageName)

    /** Opens the booking app directly if installed, otherwise opens its official web URL in the browser. */
    fun openBookingApp(context: Context, option: BookingAppOption) {
        openUrlOrPackage(context, option.webUrl, option.packageName)
    }

    /** Opens the target app directly when installed, falling back to the default browser with the web URL. */
    fun openUrlOrPackage(context: Context, webUrl: String, packageName: String?) {
        val pm = context.packageManager
        if (!packageName.isNullOrBlank()) {
            // 1. Try direct app launcher intent first
            val launchIntent = runCatching { pm.getLaunchIntentForPackage(packageName) }.getOrNull()
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (runCatching { context.startActivity(launchIntent) }.isSuccess) return
            }

            // 2. Try deep-linking directly into the installed package with the URL
            val appViewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)).apply {
                setPackage(packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(appViewIntent) }.isSuccess) return
        }

        // 3. Fallback to opening the URL via browser
        runCatching {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(browserIntent)
        }.onFailure {
            runCatching {
                val fallbackIntent = Intent(Intent.ACTION_VIEW, Uri.parse(webUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
            }
        }
    }
}
