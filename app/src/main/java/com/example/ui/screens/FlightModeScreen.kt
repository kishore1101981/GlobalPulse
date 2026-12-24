package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.util.LocationTimeZoneResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class FlightStatus(val label: String, val badgeColor: Color) {
    ON_TIME("On Time", Color(0xFF34C759)),
    BOARDING("Boarding", Color(0xFF5AC8FA)),
    DELAYED("Delayed", Color(0xFFFF453A)),
    GATE_OPEN("Gate Open", Color(0xFFFF9F0A)),
    DEPARTED("Departed", Color(0xFF8E8E93))
}

data class FlightInfo(
    val flightNumber: String,
    val airline: String,
    val destinationCode: String,
    val destinationCity: String,
    val departureTime: String,
    val isInternational: Boolean,
    val terminal: String,
    val gate: String,
    val status: FlightStatus,
    val aircraft: String,
    val arrivalTime: String = "18:40",
    val durationLabel: String = "4h 10m",
    val progressPercent: Int = 62,
    val remainingLabel: String = "3h 28m left",
    val weatherTemp: String = "29°"
)

enum class FlightTab {
    ALL, DOMESTIC, INTERNATIONAL
}

@Composable
fun FlightModeScreen(
    modifier: Modifier = Modifier,
    onRollTheme: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    var selectedTab by remember { mutableStateOf(FlightTab.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshStatusMessage by remember { mutableStateOf<String?>(null) }

    // Accurate Chennai default matching user's location
    var airportCode by remember { mutableStateOf("MAA") }
    var airportName by remember { mutableStateOf("Chennai International") }
    var airportCity by remember { mutableStateOf("Chennai, India") }
    var gpsCoordinatesText by remember { mutableStateOf("Live Radar · MAA") }
    var detectedZoneId by remember { mutableStateOf(ZoneId.of("Asia/Kolkata")) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    fun updateAirportForCoordinates(lat: Double, lon: Double) {
        gpsCoordinatesText = "%.2f°N, %.2f°E".format(lat, lon)
        var resolvedCity: String? = null
        var resolvedCountryCode: String? = null
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lon, 1) { addresses ->
                    val addr = addresses.firstOrNull()
                    if (addr != null) {
                        val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea ?: "Chennai"
                        val country = addr.countryName ?: "India"
                        airportCity = "$locality, $country"
                        val tz = LocationTimeZoneResolver.fromCoordinates(lat, lon, locality, addr.countryCode)
                        detectedZoneId = tz.zoneId
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                if (addr != null) {
                    resolvedCity = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                    resolvedCountryCode = addr.countryCode
                    airportCity = "${resolvedCity ?: "Chennai"}, ${addr.countryName ?: "India"}"
                }
            }
        } catch (_: Exception) {
            // Geocoder service optional fallback
        }

        val tz = LocationTimeZoneResolver.fromCoordinates(lat, lon, resolvedCity, resolvedCountryCode)
        detectedZoneId = tz.zoneId

        when {
            lat in 12.0..14.5 && lon in 79.0..81.5 -> {
                airportCode = "MAA"
                airportName = "Chennai International"
                airportCity = "Chennai, India"
            }
            lat in 12.5..13.5 && lon in 77.0..78.5 -> {
                airportCode = "BLR"
                airportName = "Kempegowda International"
                airportCity = "Bengaluru, India"
            }
            lat in 17.0..18.0 && lon in 78.0..79.0 -> {
                airportCode = "HYD"
                airportName = "Rajiv Gandhi International"
                airportCity = "Hyderabad, India"
            }
            lat in 28.0..29.0 && lon in 76.5..77.5 -> {
                airportCode = "DEL"
                airportName = "Indira Gandhi International"
                airportCity = "New Delhi, India"
            }
            lat in 18.5..19.5 && lon in 72.5..73.5 -> {
                airportCode = "BOM"
                airportName = "Chhatrapati Shivaji Maharaj"
                airportCity = "Mumbai, India"
            }
            else -> {
                airportCode = "MAA"
                airportName = "Chennai International"
                airportCity = "Chennai, India"
            }
        }
    }

    // Active Location Service listener
    DisposableEffect(hasLocationPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val locationListener = object : LocationListener {
            override fun onLocationChanged(loc: Location) {
                updateAirportForCoordinates(loc.latitude, loc.longitude)
            }
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }

        if (hasLocationPermission && locationManager != null) {
            try {
                val best = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                    ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                    ?: locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                if (best != null) {
                    updateAirportForCoordinates(best.latitude, best.longitude)
                }
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 5000L, 10f, locationListener)
                }
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000L, 10f, locationListener)
                }
            } catch (_: SecurityException) {
                gpsCoordinatesText = "Live Radar · MAA"
            }
        }

        onDispose {
            try {
                locationManager?.removeUpdates(locationListener)
            } catch (_: SecurityException) {}
        }
    }

    val domesticFlights = remember {
        listOf(
            FlightInfo("6E-214", "IndiGo", "DEL", "New Delhi", "14:10", false, "T1", "G4", FlightStatus.ON_TIME, "Airbus A321neo", "16:55", "2h 45m", 68, "52m left", "22°"),
            FlightInfo("AI-430", "Air India", "BOM", "Mumbai", "14:45", false, "T1", "G7", FlightStatus.BOARDING, "Airbus A320neo", "16:40", "1h 55m", 44, "1h 08m left", "28°"),
            FlightInfo("6E-6154", "IndiGo", "BLR", "Bengaluru", "15:15", false, "T1", "G2", FlightStatus.GATE_OPEN, "ATR 72-600", "16:20", "1h 05m", 32, "Gate Open", "24°"),
            FlightInfo("SG-3023", "SpiceJet", "HYD", "Hyderabad", "15:50", false, "T1", "G9", FlightStatus.ON_TIME, "Boeing 737-800", "17:10", "1h 20m", 55, "36m left", "27°"),
            FlightInfo("6E-7281", "IndiGo", "CJB", "Coimbatore", "16:25", false, "T1", "G1", FlightStatus.ON_TIME, "Airbus A320", "17:20", "55m", 25, "Boarding Soon", "26°"),
            FlightInfo("AI-563", "Air India", "COK", "Kochi", "17:00", false, "T1", "G5", FlightStatus.DELAYED, "Airbus A320", "18:15", "1h 15m", 18, "Delayed +20m", "30°"),
            FlightInfo("QP-1361", "Akasa Air", "GOI", "Goa (Mopa)", "17:35", false, "T1", "G3", FlightStatus.ON_TIME, "Boeing 737 MAX 8", "19:05", "1h 30m", 40, "On Schedule", "29°"),
            FlightInfo("6E-856", "IndiGo", "CCU", "Kolkata", "18:10", false, "T1", "G6", FlightStatus.ON_TIME, "Airbus A321neo", "20:35", "2h 25m", 22, "On Schedule", "25°"),
            FlightInfo("6E-7112", "IndiGo", "TRZ", "Tiruchirappalli", "18:45", false, "T1", "G8", FlightStatus.GATE_OPEN, "ATR 72-600", "19:45", "1h 00m", 14, "Check-in Open", "31°"),
            FlightInfo("IX-1941", "Air India Express", "IXM", "Madurai", "19:20", false, "T1", "G2", FlightStatus.ON_TIME, "Boeing 737-800", "20:25", "1h 05m", 10, "On Schedule", "30°")
        )
    }

    val internationalFlights = remember {
        listOf(
            FlightInfo("SQ-529", "Singapore Airlines", "SIN", "Singapore", "14:30", true, "T2", "G14", FlightStatus.BOARDING, "Boeing 787-10", "21:15", "4h 15m", 62, "3h 28m left", "29°"),
            FlightInfo("EK-543", "Emirates", "DXB", "Dubai", "15:20", true, "T2", "G16", FlightStatus.ON_TIME, "Boeing 777-300ER", "18:10", "4h 20m", 74, "1h 12m left", "25°"),
            FlightInfo("QR-529", "Qatar Airways", "DOH", "Doha", "16:05", true, "T2", "G12", FlightStatus.GATE_OPEN, "Airbus A350-900", "18:40", "4h 35m", 48, "2h 20m left", "24°"),
            FlightInfo("MH-181", "Malaysia Airlines", "KUL", "Kuala Lumpur", "16:55", true, "T2", "G18", FlightStatus.ON_TIME, "Airbus A330-300", "23:20", "3h 55m", 38, "Gate Open", "28°"),
            FlightInfo("UL-122", "SriLankan Airlines", "CMB", "Colombo", "17:40", true, "T2", "G11", FlightStatus.ON_TIME, "Airbus A321", "19:00", "1h 20m", 29, "On Schedule", "30°"),
            FlightInfo("BA-036", "British Airways", "LHR", "London", "18:30", true, "T2", "G15", FlightStatus.DELAYED, "Boeing 787-8", "00:35", "11h 35m", 52, "Delayed +25m", "9°"),
            FlightInfo("TG-338", "Thai Airways", "BKK", "Bangkok", "19:15", true, "T2", "G17", FlightStatus.ON_TIME, "Boeing 777-200ER", "00:25", "3h 40m", 20, "Check-in Open", "31°"),
            FlightInfo("EY-271", "Etihad Airways", "AUH", "Abu Dhabi", "20:00", true, "T2", "G19", FlightStatus.ON_TIME, "Airbus A321LR", "22:55", "4h 25m", 15, "On Schedule", "24°"),
            FlightInfo("KU-344", "Kuwait Airways", "KWI", "Kuwait City", "20:45", true, "T2", "G13", FlightStatus.GATE_OPEN, "Airbus A330-800neo", "23:35", "5h 20m", 12, "On Schedule", "21°")
        )
    }

    val allFlights = remember(domesticFlights, internationalFlights) {
        internationalFlights.take(1) + domesticFlights.take(2) + internationalFlights.drop(1) + domesticFlights.drop(2)
    }

    var featuredFlight by remember { mutableStateOf(internationalFlights.first()) }

    val filteredFlights = remember(allFlights, domesticFlights, internationalFlights, selectedTab, searchQuery) {
        val list = when (selectedTab) {
            FlightTab.ALL -> allFlights
            FlightTab.DOMESTIC -> domesticFlights
            FlightTab.INTERNATIONAL -> internationalFlights
        }
        if (searchQuery.isBlank()) list else {
            list.filter {
                it.flightNumber.contains(searchQuery, ignoreCase = true) ||
                    it.airline.contains(searchQuery, ignoreCase = true) ||
                    it.destinationCity.contains(searchQuery, ignoreCase = true) ||
                    it.destinationCode.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val localTimeZoned = remember(nowMillis, detectedZoneId) {
        Instant.ofEpochMilli(nowMillis).atZone(detectedZoneId)
    }
    val localClockLabel = remember(localTimeZoned) {
        localTimeZoned.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
    }
    val localDateLabel = remember(localTimeZoned) {
        localTimeZoned.format(DateTimeFormatter.ofPattern("EEE, MMM dd", Locale.ENGLISH))
    }
    val tzShortBadge = remember(detectedZoneId) {
        LocationTimeZoneResolver.shortAbbrev(detectedZoneId)
    }

    fun triggerRefresh() {
        if (isRefreshing) return
        isRefreshing = true
        scope.launch {
            if (!hasLocationPermission) {
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
            delay(600)
            isRefreshing = false
            refreshStatusMessage = "Synced live $airportCode departures"
            delay(2400)
            refreshStatusMessage = null
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp)
    ) {
        // 1. COSMIC GLOBE FLIGHT TRACKER HERO (Exact ditto of Reference Image 1!)
        item(key = "globe_hero") {
            CosmicGlobeTrackerHero(
                originCode = airportCode,
                originCity = airportCity.substringBefore(','),
                airportName = airportName,
                featured = featuredFlight,
                dateLabel = localDateLabel,
                localClockLabel = localClockLabel,
                tzBadge = tzShortBadge,
                gpsCoordinatesText = gpsCoordinatesText,
                isLight = isLight,
                isRefreshing = isRefreshing,
                hasLocationPermission = hasLocationPermission,
                refreshMessage = refreshStatusMessage,
                onDetectGps = {
                    if (!hasLocationPermission) {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    } else {
                        triggerRefresh()
                    }
                },
                onRefresh = ::triggerRefresh,
                onToggleSearch = { showSearchBar = !showSearchBar },
                onRollTheme = onRollTheme
            )
        }

        // 2. VIDEO-STYLE CITY SKYLINE EDITORIAL CARD ("Your flight today")
        if (!isLight) {
            item(key = "skyline_card") {
                SkylineEditorialBanner(
                    airportCode = airportCode,
                    airportCity = airportCity,
                    featured = featuredFlight,
                    isLight = false
                )
            }
        } else {
            item(key = "aurora_skyline_card") {
                SkylineEditorialBanner(
                    airportCode = airportCode,
                    airportCity = airportCity,
                    featured = featuredFlight,
                    isLight = true
                )
            }
        }

        // 3. Optional expandable search bar
        item(key = "search_bar") {
            AnimatedVisibility(visible = showSearchBar || searchQuery.isNotBlank()) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search flight #, airline, city or IATA…", style = MaterialTheme.typography.bodyMedium) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(percent = 50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = Color.White.copy(alpha = if (isLight) 0.70f else 0.22f),
                        focusedContainerColor = if (isLight) Color.White.copy(alpha = 0.85f) else Color(0xFF141923).copy(alpha = 0.88f),
                        unfocusedContainerColor = if (isLight) Color.White.copy(alpha = 0.65f) else Color(0xFF11151E).copy(alpha = 0.76f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flight_search_input")
                )
            }
        }

        // 4. SEGMENTED PILL CONTROL (Exact ditto of Reference Image 2 middle screen!)
        item(key = "segmented_tabs") {
            SegmentedFlightTabs(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                isLight = isLight
            )
        }

        // 5. Departure cards — tap any flight to feature it live on the Globe Tracker!
        items(filteredFlights, key = { it.flightNumber }) { flight ->
            IosLiquidFlightCard(
                originCode = airportCode,
                flight = flight,
                isFeatured = flight.flightNumber == featuredFlight.flightNumber,
                isLight = isLight,
                onClick = {
                    featuredFlight = flight
                    scope.launch { listState.animateScrollToItem(0) }
                }
            )
        }
    }
}

@Composable
private fun CosmicGlobeTrackerHero(
    originCode: String,
    originCity: String,
    airportName: String,
    featured: FlightInfo,
    dateLabel: String,
    localClockLabel: String,
    tzBadge: String,
    gpsCoordinatesText: String,
    isLight: Boolean,
    isRefreshing: Boolean,
    hasLocationPermission: Boolean,
    refreshMessage: String?,
    onDetectGps: () -> Unit,
    onRefresh: () -> Unit,
    onToggleSearch: () -> Unit,
    onRollTheme: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "globe_arc")
    val beaconT by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plane_beacon"
    )

    val outerShape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(outerShape)
            .background(Color(0xFF04070D))
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.34f),
                        Color(0xFF5AC8FA).copy(alpha = 0.22f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = outerShape
            )
            .testTag("flight_radar_banner")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // TOP GLOBE VISUAL WITH CURVED FLIGHT ARC (Image 1 ditto!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_globe_dark_1798103776431),
                    contentDescription = "Live globe flight arc",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.25f),
                                0.65f to Color.Transparent,
                                1.0f to Color(0xFF0A0F18)
                            )
                        )
                )

                // Sweeping glowing cyan route arc from origin pill to destination pill
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val start = Offset(w * 0.28f, h * 0.72f)
                    val end = Offset(w * 0.74f, h * 0.24f)
                    val ctrl = Offset(w * 0.32f, h * 0.20f)

                    val trackPath = Path().apply {
                        moveTo(start.x, start.y)
                        quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                    }
                    // Faint remaining flight arc
                    drawPath(
                        path = trackPath,
                        color = Color.White.copy(alpha = 0.28f),
                        style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Bright completed cyan segment
                    val prog = (featured.progressPercent / 100f).coerceIn(0.22f, 0.88f)
                    val dotT = (0.18f + prog * 0.64f + (beaconT - 0.5f) * 0.04f).coerceIn(0.15f, 0.88f)
                    val activePath = Path().apply {
                        moveTo(start.x, start.y)
                        val steps = 28
                        for (i in 1..steps) {
                            val t = dotT * (i.toFloat() / steps)
                            val inv = 1f - t
                            val px = inv * inv * start.x + 2f * inv * t * ctrl.x + t * t * end.x
                            val py = inv * inv * start.y + 2f * inv * t * ctrl.y + t * t * end.y
                            lineTo(px, py)
                        }
                    }
                    drawPath(
                        path = activePath,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF3FA9F5), Color(0xFF8BE2FF), Color.White),
                            start = start,
                            end = end
                        ),
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val inv = 1f - dotT
                    val bx = inv * inv * start.x + 2f * inv * dotT * ctrl.x + dotT * dotT * end.x
                    val by = inv * inv * start.y + 2f * inv * dotT * ctrl.y + dotT * dotT * end.y
                    drawCircle(
                        color = Color(0xFF5AC8FA).copy(alpha = 0.48f),
                        radius = 9.dp.toPx(),
                        center = Offset(bx, by)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 4.2.dp.toPx(),
                        center = Offset(bx, by)
                    )
                }

                // Destination IATA Pill (top right on arc)
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = Color(0xFF0E1420).copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 34.dp, end = 48.dp)
                        .border(0.75.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(percent = 50))
                ) {
                    Text(
                        text = featured.destinationCode,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                // Origin IATA Pill (bottom left on arc)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(bottom = 36.dp, start = 64.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFF0E1420).copy(alpha = 0.90f),
                        modifier = Modifier.border(0.75.dp, Color(0xFF5AC8FA).copy(alpha = 0.45f), RoundedCornerShape(percent = 50))
                    ) {
                        Text(
                            text = originCode,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "● $originCity",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.padding(start = 6.dp, top = 2.dp)
                    )
                }
            }

            // OVERLAPPING SMOKED LIQUID GLASS SUMMARY SHEET (Exact ditto of Image 1 bottom half!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF141B29).copy(alpha = 0.94f),
                                Color(0xFF0C1018).copy(alpha = 0.98f)
                            )
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                // Header row: Destination / Airport + Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = featured.destinationCity,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 21.sp,
                                letterSpacing = (-0.4).sp
                            ),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$airportName · $gpsCoordinatesText",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = Color(0xFF8C9BB2),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color(0xFF9EAAC0)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Row of 4 squircle frosted quick-action buttons (Image 1 ditto!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlobeQuickActionTile(
                        icon = if (hasLocationPermission) Icons.Outlined.MyLocation else Icons.Outlined.GpsFixed,
                        label = "Detect GPS",
                        onClick = onDetectGps,
                        modifier = Modifier.weight(1f)
                    )
                    GlobeQuickActionTile(
                        icon = Icons.Outlined.Refresh,
                        label = "Refresh radar",
                        isLoading = isRefreshing,
                        onClick = onRefresh,
                        modifier = Modifier.weight(1f)
                    )
                    GlobeQuickActionTile(
                        icon = Icons.Outlined.Search,
                        label = "Search flights",
                        onClick = onToggleSearch,
                        modifier = Modifier.weight(1f)
                    )
                    GlobeQuickActionTile(
                        icon = Icons.Outlined.Palette,
                        label = "Switch theme",
                        onClick = onRollTheme,
                        modifier = Modifier.weight(1f)
                    )
                }

                AnimatedVisibility(visible = refreshMessage != null) {
                    Text(
                        text = refreshMessage.orEmpty(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF5AC8FA),
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Hero Active Flight Progress Card (Image 1 middle card ditto!)
                val cardShape = RoundedCornerShape(22.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(cardShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF1F2736).copy(alpha = 0.86f),
                                    Color(0xFF141821).copy(alpha = 0.94f)
                                )
                            )
                        )
                        .border(0.75.dp, Color.White.copy(alpha = 0.16f), cardShape)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${featured.flightNumber} · ${if (featured.isInternational) "International" else "Domestic"}",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                            color = Color(0xFFAAB6CA)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(featured.status.badgeColor.copy(alpha = 0.18f))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = featured.status.badgeColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = featured.status.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = featured.status.badgeColor
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Origin
                        Column(horizontalAlignment = Alignment.Start) {
                            Text(
                                text = originCity,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Color(0xFF8C9BB2)
                            )
                            Text(
                                text = originCode,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = featured.departureTime,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Color(0xFF9EAAC0)
                            )
                        }

                        // Curved semi-circular progress arc gauge (Image 1 ditto!)
                        Box(
                            modifier = Modifier.size(width = 128.dp, height = 66.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeW = 6.dp.toPx()
                                val inset = strokeW / 2f + 2.dp.toPx()
                                val arcW = size.width - inset * 2f
                                val arcH = (size.height - inset) * 2f
                                // Background track
                                drawArc(
                                    color = Color.White.copy(alpha = 0.14f),
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(arcW, arcH),
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                                // Filled white progress arc
                                drawArc(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color(0xFFDDE7F8), Color.White)
                                    ),
                                    startAngle = 180f,
                                    sweepAngle = 180f * (featured.progressPercent / 100f),
                                    useCenter = false,
                                    topLeft = Offset(inset, inset),
                                    size = Size(arcW, arcH),
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(bottom = 2.dp)
                            ) {
                                Text(
                                    text = "${featured.progressPercent}%",
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = featured.remainingLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color(0xFF9EAAC0)
                                )
                            }
                        }

                        // Destination
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = featured.destinationCity,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Color(0xFF8C9BB2),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = featured.destinationCode,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 23.sp
                                ),
                                color = Color.White
                            )
                            Text(
                                text = featured.arrivalTime,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = Color(0xFF9EAAC0)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3 EQUAL BENTO STAT TILES (Image 1 bottom row ditto!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Tile 1: Terminal / Gate / WiFi
                    BentoStatTile(modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = Icons.Rounded.Wifi,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${featured.terminal} · ${featured.gate}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "Gate & Access",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF8B96AB)
                        )
                    }

                    // Tile 2: Rainbow Weather Arc Gauge
                    BentoStatTile(modifier = Modifier.weight(1f)) {
                        Canvas(modifier = Modifier.size(width = 48.dp, height = 22.dp)) {
                            val strokeW = 4.dp.toPx()
                            val inset = strokeW / 2f
                            val arcW = size.width - inset * 2f
                            val arcH = (size.height - inset) * 2f
                            drawArc(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF38BDF8),
                                        Color(0xFF34C759),
                                        Color(0xFFFACC15),
                                        Color(0xFFFF453A)
                                    )
                                ),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(arcW, arcH),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 3.2.dp.toPx(),
                                center = Offset(size.width * 0.70f, size.height * 0.42f)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = featured.weatherTemp,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "Weather",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF8B96AB)
                        )
                    }

                    // Tile 3: Yellow Timezone Badge + Live Local Clock
                    BentoStatTile(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(percent = 50))
                                .background(Color(0xFFFACC15))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = Color(0xFF141820),
                                modifier = Modifier.size(10.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = tzBadge,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp
                                ),
                                color = Color(0xFF141820)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = localClockLabel,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text(
                            text = "Timezone",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = Color(0xFF8B96AB)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlobeQuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(shape)
            .background(Color(0xFF21293A).copy(alpha = 0.80f))
            .border(0.75.dp, Color.White.copy(alpha = 0.14f), shape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = Color.White),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = Color(0xFF5AC8FA)
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White.copy(alpha = 0.90f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun BentoStatTile(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF1A202D).copy(alpha = 0.86f))
            .border(0.75.dp, Color.White.copy(alpha = 0.12f), shape)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content
    )
}

/**
 * Video-inspired "Your flight today" editorial skyline card with frosted liquid glass footer.
 */
@Composable
private fun SkylineEditorialBanner(
    airportCode: String,
    airportCity: String,
    featured: FlightInfo,
    isLight: Boolean
) {
    val cardShape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                if (isLight) Color.White.copy(alpha = 0.72f)
                else Color(0xFF111622).copy(alpha = 0.88f)
            )
            .border(
                width = 0.85.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isLight) 0.90f else 0.24f),
                        Color.White.copy(alpha = if (isLight) 0.30f else 0.08f)
                    )
                ),
                shape = cardShape
            )
            .padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_city_skyline_1798103779564),
                contentDescription = "City skyline view",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.56f)
                        )
                    )
            )
            Text(
                text = "Your flight today",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp
                ),
                color = Color.White.copy(alpha = 0.92f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(Color.Black.copy(alpha = 0.38f))
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            )
            Text(
                text = "$airportCity → ${featured.destinationCity}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = featured.departureTime,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = airportCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = featured.durationLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "· · · ✈ · · ·",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = featured.arrivalTime,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = featured.destinationCode,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SegmentedFlightTabs(
    selectedTab: FlightTab,
    onSelectTab: (FlightTab) -> Unit,
    isLight: Boolean
) {
    val pillShape = RoundedCornerShape(percent = 50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(pillShape)
            .background(
                if (isLight) Color.White.copy(alpha = 0.60f)
                else Color(0xFF141821).copy(alpha = 0.90f)
            )
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = if (isLight) 0.85f else 0.14f),
                shape = pillShape
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FlightTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
            val label = when (tab) {
                FlightTab.ALL -> "All"
                FlightTab.DOMESTIC -> "Domestic"
                FlightTab.INTERNATIONAL -> "International"
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(pillShape)
                    .background(
                        if (isSelected) {
                            if (isLight) MaterialTheme.colorScheme.primary else Color(0xFFDCE7F8)
                        } else Color.Transparent
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary)
                    ) { onSelectTab(tab) }
                    .padding(vertical = 10.dp)
                    .testTag("filter_tab_${tab.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (isSelected) {
                        if (isLight) Color.White else Color(0xFF0A0F1A)
                    } else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun IosLiquidFlightCard(
    originCode: String = "MAA",
    flight: FlightInfo,
    isFeatured: Boolean = false,
    isLight: Boolean = false,
    onClick: () -> Unit = {}
) {
    val cardShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.84f),
                            Color(0xFFEEF2FA).copy(alpha = 0.72f)
                        )
                    } else {
                        listOf(
                            Color(0xFF181E2B).copy(alpha = 0.88f),
                            Color(0xFF10141D).copy(alpha = 0.92f)
                        )
                    }
                )
            )
            .border(
                width = if (isFeatured) 1.1.dp else 0.75.dp,
                brush = Brush.verticalGradient(
                    colors = if (isFeatured) {
                        listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f), Color.White.copy(alpha = 0.25f))
                    } else {
                        listOf(Color.White.copy(alpha = if (isLight) 0.90f else 0.22f), Color.White.copy(alpha = 0.08f))
                    }
                ),
                shape = cardShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary),
                onClick = onClick
            )
            .testTag("flight_card_${flight.flightNumber}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.FlightTakeoff,
                                contentDescription = flight.airline,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${flight.airline} · ${flight.flightNumber}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${flight.aircraft} · ${flight.terminal} ${flight.gate}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = flight.status.badgeColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = flight.status.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = flight.status.badgeColor,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sleek Image-2 flight track: MAA  ---✈---  SIN
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = originCode,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = flight.departureTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                    ) {
                        val y = size.height / 2f
                        drawLine(
                            color = Color.Gray.copy(alpha = 0.45f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                        drawCircle(
                            color = Color(0xFF5AC8FA),
                            radius = 3.dp.toPx(),
                            center = Offset(0f, y)
                        )
                        drawCircle(
                            color = Color(0xFF5AC8FA),
                            radius = 3.dp.toPx(),
                            center = Offset(size.width, y)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                        modifier = Modifier.border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(percent = 50))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(11.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = flight.durationLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = flight.destinationCode,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = flight.destinationCity,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
