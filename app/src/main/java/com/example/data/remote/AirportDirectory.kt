package com.example.data.remote

import java.util.Locale

enum class AmenityCategory(val label: String) {
    FOOD("Food & Dining"),
    LOUNGE("Lounges"),
    TRANSIT("Transit"),
    SERVICES("Services")
}

data class AirportAmenity(
    val name: String,
    val category: AmenityCategory,
    val location: String,
    val hours: String,
    val highlight: String
)

data class AirportDetailsInfo(
    val iata: String,
    val name: String,
    val city: String,
    val country: String,
    val terminalsSummary: String,
    val wifiInfo: String,
    val transitSummary: String,
    val amenities: List<AirportAmenity>
)

/**
 * Curated directory of airport terminal details, food courts, cafes, lounges,
 * ground transit, and passenger services keyed by IATA code.
 */
object AirportDirectory {

    private val directory: Map<String, AirportDetailsInfo> = mapOf(
        "MAA" to AirportDetailsInfo(
            iata = "MAA",
            name = "Chennai International",
            city = "Chennai",
            country = "India",
            terminalsSummary = "T1 & T4 Domestic · T2 International",
            wifiInfo = "Free 45 min Wi-Fi (OTP / Passport kiosk)",
            transitSummary = "Chennai Metro Blue Line (direct link), Suburban Rail Tirusulam, Prepaid Taxi",
            amenities = listOf(
                AirportAmenity("Madras Coffee House", AmenityCategory.FOOD, "T1 & T2 Departures · Gate 4", "24 Hours", "Filter coffee, idli, masala dosa & snacks"),
                AirportAmenity("Sangeetha Veg Express", AmenityCategory.FOOD, "T2 International Security Hold", "24 Hours", "South Indian meals, thali & fresh juices"),
                AirportAmenity("Starbucks & Costa Coffee", AmenityCategory.FOOD, "T2 Check-in Concourse & Gate 12", "05:00 – 01:00", "Espresso, pastries & grab-and-go sandwiches"),
                AirportAmenity("Travel Club Lounge", AmenityCategory.LOUNGE, "T2 International Mezzanine Level", "24 Hours", "Hot buffet, showers, workstations & bar"),
                AirportAmenity("Chennai Metro Airport Station", AmenityCategory.TRANSIT, "Walkway Level · Opp. T1 Arrivals", "04:30 – 23:00", "Direct Blue Line trains to Central & Guindy"),
                AirportAmenity("Forex & Local SIM Desk", AmenityCategory.SERVICES, "T2 International Arrivals Hall", "24 Hours", "Thomas Cook FX, Airtel/Jio eSIM & ATM row")
            )
        ),
        "BLR" to AirportDetailsInfo(
            iata = "BLR",
            name = "Kempegowda International",
            city = "Bengaluru",
            country = "India",
            terminalsSummary = "T1 Domestic · T2 Garden Terminal (Intl & Select Domestic)",
            wifiInfo = "Unlimited Free Airport Wi-Fi",
            transitSummary = "BMTC Vayu Vajra AC Buses (24/7), Airport Halt Rail, Uber/Ola Pickup Zone",
            amenities = listOf(
                AirportAmenity("Rameshwaram Cafe Express", AmenityCategory.FOOD, "T1 & T2 Departures Plaza", "24 Hours", "Ghee podi idli, filter coffee & crisp dosa"),
                AirportAmenity("The Quad Dining & Craft Hall", AmenityCategory.FOOD, "Outside T1 Departures Forecourt", "24 Hours", "Multiple kitchens, bakeries & outdoor seating"),
                AirportAmenity("080 International Lounge", AmenityCategory.LOUNGE, "T2 Level 4 · After Immigration", "24 Hours", "Signature dining, spa pods, library & showers"),
                AirportAmenity("Vayu Vajra KIA Bus Bay", AmenityCategory.TRANSIT, "Arrivals Curb · Lanes 1–6", "24 Hours", "Express AC coaches to MG Road, Whitefield, Electronic City"),
                AirportAmenity("Transit Sleep Pods & Luggage", AmenityCategory.SERVICES, "T1 Arrivals & T2 Concourse", "24 Hours", "Hourly rest pods, cloakroom & medical clinic")
            )
        ),
        "DEL" to AirportDetailsInfo(
            iata = "DEL",
            name = "Indira Gandhi International",
            city = "New Delhi",
            country = "India",
            terminalsSummary = "T1 & T2 Domestic · T3 Domestic & International",
            wifiInfo = "Free Wi-Fi via SMS OTP or Kiosk",
            transitSummary = "Delhi Airport Express Metro (20 min to New Delhi Station), 24h Taxis",
            amenities = listOf(
                AirportAmenity("T3 International Food Court", AmenityCategory.FOOD, "T3 Departures Level 3 · Pier A/B", "24 Hours", "Haldiram's, Curry Kitchen, Subway & Pizza Hut"),
                AirportAmenity("Vaango & Chai Point", AmenityCategory.FOOD, "T3 Domestic Gates 27–32", "24 Hours", "Hot masala chai, South Indian & street snacks"),
                AirportAmenity("Encalm Privé Lounge", AmenityCategory.LOUNGE, "T3 International Departures", "24 Hours", "À la carte dining, nap rooms, showers & wellness"),
                AirportAmenity("Airport Express Metro Line", AmenityCategory.TRANSIT, "T3 Underground Walkway", "04:45 – 23:30", "130 km/h link to Connaught Place / New Delhi"),
                AirportAmenity("24/7 Pharmacy & Left Luggage", AmenityCategory.SERVICES, "T3 Arrivals Concourse Pillar 12", "24 Hours", "Apollo Pharmacy, SIM cards & baggage storage")
            )
        ),
        "BOM" to AirportDetailsInfo(
            iata = "BOM",
            name = "Chhatrapati Shivaji Maharaj",
            city = "Mumbai",
            country = "India",
            terminalsSummary = "T1 Domestic · T2 Integrated International & Domestic",
            wifiInfo = "Free Airport Wi-Fi (OTP / Voucher)",
            transitSummary = "Mumbai Metro Line 3 (Aqua), BEST AC Buses, Black & Yellow Prepaid Cabs",
            amenities = listOf(
                AirportAmenity("Bombay Street Food Court", AmenityCategory.FOOD, "T2 Level 4 · Post-Security", "24 Hours", "Vada pav, Irani chai, biryani & Asian bowls"),
                AirportAmenity("Third Wave & Blue Tokai Coffee", AmenityCategory.FOOD, "T2 Gates 45–52 & 70–75", "24 Hours", "Specialty pour-over, cold brew & croissants"),
                AirportAmenity("Adani / Loyalty Lounge", AmenityCategory.LOUNGE, "T2 Level 3 & Level 4", "24 Hours", "Warm Indian/Continental buffet & spa showers"),
                AirportAmenity("Aqua Line Metro & Ride Pickup", AmenityCategory.TRANSIT, "T2 P4 Parking & Metro Link", "05:30 – 23:30", "Direct underground rail across South Mumbai"),
                AirportAmenity("Niranta Transit Hotel & Lockers", AmenityCategory.SERVICES, "T2 Level 1 Arrivals", "24 Hours", "Hourly transit rooms, forex & baggage wrap")
            )
        ),
        "SIN" to AirportDetailsInfo(
            iata = "SIN",
            name = "Singapore Changi",
            city = "Singapore",
            country = "Singapore",
            terminalsSummary = "T1, T2, T3, T4 + Jewel Changi Complex",
            wifiInfo = "Free #WiFi@Changi (No login hassle)",
            transitSummary = "MRT East-West Line (T2/T3), Skytrain between T1-T3, T4 Shuttle",
            amenities = listOf(
                AirportAmenity("Hawker Street Food Hall", AmenityCategory.FOOD, "T2 & T3 Transit + Jewel B2", "24 Hours", "Chicken rice, laksa, kaya toast & satay"),
                AirportAmenity("Bacha Coffee & TWG Tea", AmenityCategory.FOOD, "T1, T3 & T4 Transit Galleries", "06:00 – 01:00", "Artisan coffees, macarons & gift tins"),
                AirportAmenity("Jewel Canopy & Shake Shack", AmenityCategory.FOOD, "Jewel Changi Level 2 (Landside)", "10:00 – 22:00", "Steps from T1 Arrivals next to Rain Vortex"),
                AirportAmenity("SilverKris / SATS Premier Lounge", AmenityCategory.LOUNGE, "T2 & T3 Transit Upper Level", "24 Hours", "Laksa bar, shower suites & quiet rest zones"),
                AirportAmenity("Changi MRT Station", AmenityCategory.TRANSIT, "Between T2 & T3 Basement", "05:30 – 23:18", "Fast green-line rail into Marina Bay & CBD"),
                AirportAmenity("Butterfly Garden & Snooze Lounges", AmenityCategory.SERVICES, "T3 Transit · T1/T2 Rest Areas", "24 Hours", "Free reclined rest chairs, showers & gardens")
            )
        ),
        "BKK" to AirportDetailsInfo(
            iata = "BKK",
            name = "Suvarnabhumi Airport",
            city = "Bangkok",
            country = "Thailand",
            terminalsSummary = "Main Terminal + SAT-1 Concourse (APM Train)",
            wifiInfo = "Free @AirportTrueFreeWiFi (2 hrs/session)",
            transitSummary = "Airport Rail Link (Basement B1 to Phaya Thai), Public Metered Taxis Level 1",
            amenities = listOf(
                AirportAmenity("Magic Food Point", AmenityCategory.FOOD, "Level 1 Near Gate 8", "24 Hours", "Authentic budget Thai street food, pad thai & mango rice"),
                AirportAmenity("Mango Tree & Dean & DeLuca", AmenityCategory.FOOD, "Concourse D & G Transit", "24 Hours", "Tom yum, green curry, pastries & espresso"),
                AirportAmenity("Miracle & Coral First Class Lounge", AmenityCategory.LOUNGE, "Concourses A, C, D, G & SAT-1", "24 Hours", "Thai massage chairs, hot buffet & shower rooms"),
                AirportAmenity("Airport Rail Link (ARL)", AmenityCategory.TRANSIT, "Basement Level B", "05:30 – 00:00", "26 min express link to BTS Skytrain Phaya Thai"),
                AirportAmenity("VAT Refund & eSIM Kiosks", AmenityCategory.SERVICES, "Level 4 Departures & Level 2 Arrivals", "24 Hours", "AIS/True tourist SIMs, baggage storage & currency")
            )
        ),
        "DXB" to AirportDetailsInfo(
            iata = "DXB",
            name = "Dubai International",
            city = "Dubai",
            country = "UAE",
            terminalsSummary = "T1 Intl · T2 Regional · T3 Concourses A, B, C",
            wifiInfo = "Unlimited Free WOW-Fi High-Speed",
            transitSummary = "Dubai Metro Red Line (T1 & T3), RTA Taxis 24/7",
            amenities = listOf(
                AirportAmenity("Giraffe & Costa Food Hall", AmenityCategory.FOOD, "T3 Concourse B & A Gates", "24 Hours", "All-day breakfast, burgers, shawarma & coffee"),
                AirportAmenity("Al Hallab & Bateel Cafe", AmenityCategory.FOOD, "T1 Concourse D & T3 Concourse B", "24 Hours", "Lebanese grill, Arabic coffee & gourmet dates"),
                AirportAmenity("Marhaba & Emirates Business Lounge", AmenityCategory.LOUNGE, "T1 Concourse D · T3 Concourses A/B/C", "24 Hours", "Hot dining, quiet rooms, showers & spa access"),
                AirportAmenity("Dubai Metro Red Line", AmenityCategory.TRANSIT, "Direct exit from T1 & T3 Arrivals", "05:00 – 00:00", "Direct rail to Burj Khalifa, Marina & Expo"),
                AirportAmenity("Sleep 'n Fly & Dubai Duty Free", AmenityCategory.SERVICES, "T3 Concourse A/B/C · Gate Levels", "24 Hours", "Igloo sleep pods, showers, pharmacy & prayer halls")
            )
        ),
        "DOH" to AirportDetailsInfo(
            iata = "DOH",
            name = "Hamad International",
            city = "Doha",
            country = "Qatar",
            terminalsSummary = "Single Mega Terminal · Concourses A–E & Orchard",
            wifiInfo = "Unlimited Free HIA Qatar Wi-Fi",
            transitSummary = "Doha Metro Gold Line, Karwa Taxis & Limousines",
            amenities = listOf(
                AirportAmenity("The Orchard & Harrods Tea Room", AmenityCategory.FOOD, "North Node Concourse C", "24 Hours", "Indoor tropical garden dining, tea & pastries"),
                AirportAmenity("Lamp Bear Food Court", AmenityCategory.FOOD, "Central Concourse · Near Lamp Bear", "24 Hours", "Middle Eastern mezze, Asian & international grills"),
                AirportAmenity("Al Mourjan Garden Lounge", AmenityCategory.LOUNGE, "Concourse C North Level 2", "24 Hours", "Quiet rooms, spa showers & fine dining"),
                AirportAmenity("Doha Metro Airport Station", AmenityCategory.TRANSIT, "Connected Walkway · Departures Level", "05:30 – 23:59", "Clean rail link to West Bay & Souq Waqif")
            )
        ),
        "LHR" to AirportDetailsInfo(
            iata = "LHR",
            name = "London Heathrow",
            city = "London",
            country = "United Kingdom",
            terminalsSummary = "Terminals 2, 3, 4 & 5",
            wifiInfo = "Free Unlimited Heathrow Wi-Fi",
            transitSummary = "Elizabeth Line, Heathrow Express (15 min to Paddington), Piccadilly Tube",
            amenities = listOf(
                AirportAmenity("Pret A Manger & Gordon Ramsay Plane Food", AmenityCategory.FOOD, "T5 Departures Main Gallery", "05:00 – 22:00", "Fresh sandwiches, coffee & sit-down dining"),
                AirportAmenity("Fortnum & Mason Bar & Dining", AmenityCategory.FOOD, "T5 Airside · Gate A Area", "06:00 – 21:30", "British afternoon tea, seafood & takeaway hampers"),
                AirportAmenity("Plaza Premium & Galleries Lounge", AmenityCategory.LOUNGE, "T2, T3, T4 & T5 Departures", "05:00 – 22:30", "Hot British dishes, shower suites & workstations"),
                AirportAmenity("Elizabeth Line & Heathrow Express", AmenityCategory.TRANSIT, "Underground Rail Stations T2/T3/T5", "05:00 – 23:55", "Direct fast trains into Central London")
            )
        ),
        "FRA" to AirportDetailsInfo(
            iata = "FRA",
            name = "Frankfurt Airport",
            city = "Frankfurt",
            country = "Germany",
            terminalsSummary = "Terminal 1 (Piers A, B, C, Z) · Terminal 2 (Piers D, E)",
            wifiInfo = "Free 24h Telekom Airport Wi-Fi",
            transitSummary = "DB Long-Distance ICE Station (The Squaire) & S-Bahn S8/S9",
            amenities = listOf(
                AirportAmenity("Hausmann's & Käfer Bistro", AmenityCategory.FOOD, "Terminal 1 Pier A/Z & Pier B", "06:00 – 22:00", "German pretzels, schnitzel, craft beer & coffee"),
                AirportAmenity("Kamps Bakery & Asia Hang", AmenityCategory.FOOD, "Terminal 1 Food Plaza & T2 Gate E", "05:30 – 22:30", "Warm pastries, sandwiches & quick noodles"),
                AirportAmenity("Lufthansa Senator & LuxxLounge", AmenityCategory.LOUNGE, "T1 Concourse A/Z & T1 Landside", "06:00 – 22:00", "Showers, hot buffet, quiet nap chairs & workspaces"),
                AirportAmenity("Frankfurt Airport ICE Rail Hub", AmenityCategory.TRANSIT, "Walkway Bridge · Terminal 1", "24 Hours", "Direct ICE trains to Berlin, Munich, Cologne & Paris")
            )
        ),
        "SFO" to AirportDetailsInfo(
            iata = "SFO",
            name = "San Francisco International",
            city = "San Francisco",
            country = "USA",
            terminalsSummary = "Harvey Milk T1, T2, T3 & International (A/G)",
            wifiInfo = "Free Unlimited #SFO FREE WIFI",
            transitSummary = "BART Yellow/Red Line (Intl Terminal), AirTrain Blue/Red Loop, Caltrain via Millbrae",
            amenities = listOf(
                AirportAmenity("Boudin Bakery & Tartine Manufactory", AmenityCategory.FOOD, "T1 & International Terminal G", "05:30 – 22:30", "Sourdough clam chowder bowls & artisan coffee"),
                AirportAmenity("Napa Farms Market", AmenityCategory.FOOD, "T2 Post-Security Concourse", "05:00 – 22:30", "Wood-fired pizzas, Equator Coffee & California wines"),
                AirportAmenity("Amex Centurion & Polaris Lounge", AmenityCategory.LOUNGE, "T3 Connector & Intl Concourse G", "05:00 – 23:00", "Chef buffet, espresso bar & spa showers"),
                AirportAmenity("BART Airport Station", AmenityCategory.TRANSIT, "Intl Terminal Level 3 (AirTrain Red)", "05:00 – 00:00", "30 min direct train to Downtown SF & East Bay")
            )
        ),
        "JFK" to AirportDetailsInfo(
            iata = "JFK",
            name = "John F. Kennedy Intl",
            city = "New York",
            country = "USA",
            terminalsSummary = "Terminals 1, 4, 5, 7 & 8 (AirTrain Linked)",
            wifiInfo = "Free JFK Wi-Fi (4 hrs free/session)",
            transitSummary = "AirTrain JFK to Jamaica (LIRR/E/J/Z) & Howard Beach (A Train)",
            amenities = listOf(
                AirportAmenity("Shake Shack & Danny Meyer Dining", AmenityCategory.FOOD, "Terminal 4 Concourse B · Gate B23/37", "05:00 – 23:00", "ShackBurgers, fries, craft beer & breakfast"),
                AirportAmenity("Blue Bottle & Dunkin' Espresso", AmenityCategory.FOOD, "T4 Retail Hall & T5 Central", "24 Hours", "Coffee, bagels & quick boarding snacks"),
                AirportAmenity("Chase Sapphire / Centurion Lounge", AmenityCategory.LOUNGE, "Terminal 4 Level 2", "05:00 – 23:00", "Fresh cocktails, dining buffet & rest suites"),
                AirportAmenity("AirTrain JFK Rail Link", AmenityCategory.TRANSIT, "All Terminals · Upper Walkways", "24 Hours", "Free inter-terminal loop; connects to LIRR & Subway")
            )
        ),
        "NRT" to AirportDetailsInfo(
            iata = "NRT",
            name = "Narita International",
            city = "Tokyo",
            country = "Japan",
            terminalsSummary = "Terminals 1, 2 & 3",
            wifiInfo = "Free NARITA_FREE_Wi-Fi",
            transitSummary = "Keisei Skyliner (36 min to Ueno), JR Narita Express (N'EX) to Tokyo/Shinjuku",
            amenities = listOf(
                AirportAmenity("Sushi Kyotatsu & Ramen Alley", AmenityCategory.FOOD, "T1 Central Bldg 4F & T2 Gate 61", "07:30 – 21:30", "Fresh Edomae sushi, tonkotsu ramen & matcha sets"),
                AirportAmenity("7-Eleven & Fa-So-La Tax Free", AmenityCategory.FOOD, "T1/T2 Basement & Gate Halls", "06:30 – 22:30", "Onigiri, bento boxes, hot coffee & Royce snacks"),
                AirportAmenity("ANA & JAL Sakura Lounge", AmenityCategory.LOUNGE, "T1 Satellite 5 & T2 Main", "07:00 – 22:30", "Made-to-order noodle bar, sake & showers"),
                AirportAmenity("JR N'EX & Keisei Skyliner", AmenityCategory.TRANSIT, "T1 & T2 Basement B1", "06:30 – 23:00", "High-speed rail directly into Tokyo stations")
            )
        )
    )

    fun detailsFor(airport: AirportMeta): AirportDetailsInfo {
        val key = airport.iata.trim().uppercase(Locale.ROOT)
        directory[key]?.let { return it }
        return AirportDetailsInfo(
            iata = key,
            name = airport.name,
            city = airport.city,
            country = airport.country,
            terminalsSummary = "Main Passenger Terminal · Domestic & Intl Concourses",
            wifiInfo = "Free Airport Public Wi-Fi",
            transitSummary = "Airport Express Shuttle, Official Metered Taxi & Ride-Share Zone",
            amenities = listOf(
                AirportAmenity(
                    name = "${airport.city} Food Court & Cafe Hall",
                    category = AmenityCategory.FOOD,
                    location = "Departures Concourse · Post-Security",
                    hours = "05:00 – 23:30",
                    highlight = "Local cuisine, hot coffee, bakery & grab-and-go meals"
                ),
                AirportAmenity(
                    name = "24/7 Espresso & Travel Deli",
                    category = AmenityCategory.FOOD,
                    location = "Arrivals & Check-in Lobby",
                    hours = "24 Hours",
                    highlight = "Sandwiches, fresh fruit, bottled water & snacks"
                ),
                AirportAmenity(
                    name = "${key} Executive Traveler Lounge",
                    category = AmenityCategory.LOUNGE,
                    location = "Mezzanine Level · Near Central Gates",
                    hours = "05:00 – 23:00",
                    highlight = "Priority Pass access, hot buffet, fast Wi-Fi & showers"
                ),
                AirportAmenity(
                    name = "Ground Transit & Taxi Stand",
                    category = AmenityCategory.TRANSIT,
                    location = "Arrivals Curb · Ground Level",
                    hours = "24 Hours",
                    highlight = "City shuttle buses, rail links & app ride pickup"
                ),
                AirportAmenity(
                    name = "Currency Exchange, SIM & Baggage Desk",
                    category = AmenityCategory.SERVICES,
                    location = "Arrivals Hall · Gate B Exit",
                    hours = "24 Hours",
                    highlight = "FX counters, ATMs, eSIM kiosks & lost luggage"
                )
            )
        )
    }

    fun detailsForRouteCode(
        iata: String,
        cityFallback: String,
        nameFallback: String,
        countryFallback: String = ""
    ): AirportDetailsInfo {
        val code = iata.trim().uppercase(Locale.ROOT)
        directory[code]?.let { return it }
        val known = LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(code, ignoreCase = true) }
        if (known != null) return detailsFor(known)
        return detailsFor(
            AirportMeta(
                iata = code,
                name = nameFallback.ifBlank { "$cityFallback Airport" },
                city = cityFallback.ifBlank { code },
                country = countryFallback,
                lat = 0.0,
                lon = 0.0
            )
        )
    }
}
