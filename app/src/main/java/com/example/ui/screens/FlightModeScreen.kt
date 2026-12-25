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
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.TravelBookingDirectory
import com.example.data.remote.AirportMeta
import com.example.data.remote.AirportRelation
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveFlightStatus
import com.example.data.remote.LiveRadarResult
import com.example.data.remote.LiveRadarSession
import com.example.ui.components.InternationalDeparturesCard
import com.example.ui.components.IntlDomesticFlightBoard
import com.example.ui.components.TravelBookingPanel
import com.example.ui.components.alivePressable
import com.example.ui.components.livingFluidGlass
import com.example.ui.components.rememberLivingShimmerPhase
import com.example.ui.theme.AppTheme
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.tabular
import com.example.update.FlightLiveAlertNotifier
import com.example.util.LocationTimeZoneResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

enum class FlightTab(val label: String) {
    ALL("All"),
    IN_AIR("In Air"),
    ARRIVED("Arrived"),
    SCHEDULED("Scheduled"),
    INTERNATIONAL("Intl")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlightModeScreen(
    modifier: Modifier = Modifier,
    activeTheme: AppTheme = AppTheme.MINIMAL_VIBRANT,
    onOpenLiveMap: () -> Unit = {},
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val tokens = LocalTravelThemeTokens.current
    val hasCustomWallpaper = !tokens.isTonalNoShadow
    val flowPhase = rememberLivingShimmerPhase(durationMillis = 6200)
    var isLiveAlertPinned by remember { mutableStateOf(false) }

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
    var onlyThisAirport by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    var isSearchingGlobal by remember { mutableStateOf(false) }
    var hasSearchedGlobal by remember { mutableStateOf(false) }
    var globalSearchResults by remember { mutableStateOf<List<LiveAircraftFlight>>(emptyList()) }
    var isLoadingRadar by remember { mutableStateOf(true) }
    var isEnrichingRoutes by remember { mutableStateOf(false) }
    var radarError by remember { mutableStateOf<String?>(null) }
    var liveFlights by remember { mutableStateOf<List<LiveAircraftFlight>>(emptyList()) }
    var featuredCallsign by remember { mutableStateOf<String?>(null) }
    var refreshStatusMessage by remember { mutableStateOf<String?>(null) }
    var lastUpdatedText by remember { mutableStateOf("Syncing…") }

    // Default to Chennai (MAA) until live GPS coordinates lock in
    var currentLat by remember { mutableDoubleStateOf(12.9941) }
    var currentLon by remember { mutableDoubleStateOf(80.1709) }
    var nearestAirport by remember { mutableStateOf(LiveFlightRadarService.knownAirports.first()) }
    var detectedCountryCode by remember {
        mutableStateOf(
            TravelBookingDirectory.inferCountryCode(
                countryName = LiveFlightRadarService.knownAirports.first().country,
                lat = 12.9941,
                lon = 80.1709
            )
        )
    }
    var detectedCityHint by remember { mutableStateOf<String?>(LiveFlightRadarService.knownAirports.first().city) }
    var gpsCoordinatesText by remember { mutableStateOf("Default MAA · Grant GPS") }
    var detectedZoneId by remember { mutableStateOf(ZoneId.of("Asia/Kolkata")) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    fun postAlertForFlight(flight: LiveAircraftFlight): Boolean {
        val altText = flight.altitudeFeet?.let { if (it == 0) "On ground" else "$it ft" } ?: "Tracking"
        val realProgress = flight.routeProgress()
        val progressPct = realProgress?.percent ?: when (flight.status) {
            LiveFlightStatus.SCHEDULED -> 18
            LiveFlightStatus.IN_AIR -> if (flight.phaseDetail == "Climbing") 35 else 68
            LiveFlightStatus.ARRIVED -> 94
        }
        val codeDisplay = if (flight.iataCode != flight.callsign) flight.iataCode else flight.callsign
        val route = flight.route
        return FlightLiveAlertNotifier.postFlightLiveAlert(
            context = context,
            originCode = route?.originIata ?: nearestAirport.iata,
            destinationCode = route?.destinationIata ?: flight.status.label.uppercase(Locale.ROOT),
            destinationCity = route?.destinationCity ?: "${flight.distanceKm} km away",
            flightNumber = codeDisplay,
            airline = flight.airline,
            statusLabel = "${flight.status.label} · ${flight.phaseDetail}",
            gateLabel = "$altText · ${flight.groundSpeedKmh ?: 0} km/h",
            remainingLabel = realProgress?.let { "${it.remainingKm} km to ${route?.destinationIata}" }
                ?: "${flight.distanceKm} km from ${nearestAirport.iata}",
            progressPercent = progressPct
        )
    }

    fun sortForAirport(flights: List<LiveAircraftFlight>, airportIata: String): List<LiveAircraftFlight> =
        flights.sortedWith(
            compareBy<LiveAircraftFlight> {
                when (it.relationTo(airportIata)) {
                    AirportRelation.ARRIVAL -> 0
                    AirportRelation.DEPARTURE -> 1
                    AirportRelation.UNKNOWN -> 2
                    AirportRelation.OVERFLIGHT -> 3
                }
            }
                .thenBy { if (it.isCargo) 1 else 0 }
                .thenBy {
                    when (it.status) {
                        LiveFlightStatus.IN_AIR -> 0
                        LiveFlightStatus.ARRIVED -> 1
                        LiveFlightStatus.SCHEDULED -> 2
                    }
                }
                .thenBy { it.distanceKm }
        )

    fun fetchRadarNow(lat: Double, lon: Double, airport: AirportMeta) {
        scope.launch {
            isLoadingRadar = true
            radarError = null
            when (val res = LiveFlightRadarService.fetchLiveTraffic(lat, lon, radiusNm = 250)) {
                is LiveRadarResult.Success -> {
                    liveFlights = sortForAirport(res.flights, airport.iata)
                    radarError = null
                    val fetchedZoned = Instant.ofEpochMilli(res.fetchedAtMillis).atZone(detectedZoneId)
                    lastUpdatedText = fetchedZoned.format(DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH))
                    if (featuredCallsign == null || res.flights.none { it.callsign == featuredCallsign }) {
                        featuredCallsign = liveFlights.firstOrNull()?.callsign
                    }
                    refreshStatusMessage = "Live: ${res.flights.size} flights within 250 NM of ${airport.iata}"
                    isLoadingRadar = false
                    // Enrich true Origin -> Destination routes in the background (prioritizing international carriers)
                    isEnrichingRoutes = true
                    try {
                        val enriched = LiveFlightRadarService.enrichRoutes(res.flights, maxLookups = 52)
                        val sorted = sortForAirport(enriched, airport.iata)
                        liveFlights = sorted
                        if (featuredCallsign == null || sorted.none { it.callsign == featuredCallsign }) {
                            featuredCallsign = sorted.firstOrNull()?.callsign
                        }
                    } finally {
                        isEnrichingRoutes = false
                    }
                }
                is LiveRadarResult.Error -> {
                    radarError = res.message
                    lastUpdatedText = "Offline"
                    refreshStatusMessage = "Radar signal unavailable — tap Retry"
                    isLoadingRadar = false
                    isEnrichingRoutes = false
                }
            }
            delay(2800)
            refreshStatusMessage = null
        }
    }

    fun executeGlobalOrLocalSearch() {
        val trimmed = searchQuery.trim()
        if (trimmed.isBlank()) return
        keyboardController?.hide()

        val localHits = liveFlights.filter { LiveFlightRadarService.matchesQuery(it, trimmed) }
        if (localHits.isNotEmpty()) {
            selectedTab = FlightTab.ALL
            featuredCallsign = localHits.first().callsign
            hasSearchedGlobal = true
            scope.launch {
                listState.animateScrollToItem(1)
            }
        }

        scope.launch {
            isSearchingGlobal = true
            when (val res = LiveFlightRadarService.searchGlobalFlight(trimmed, currentLat, currentLon)) {
                is LiveRadarResult.Success -> {
                    globalSearchResults = res.flights
                    hasSearchedGlobal = true
                    if (res.flights.isNotEmpty()) {
                        selectedTab = FlightTab.ALL
                        featuredCallsign = res.flights.first().callsign
                        refreshStatusMessage = "Found ${res.flights.size} live match(es) for ${trimmed.uppercase(Locale.ROOT)}"
                    } else if (localHits.isEmpty()) {
                        refreshStatusMessage = "Flight \"${trimmed.uppercase(Locale.ROOT)}\" not found or not available"
                    }
                }
                is LiveRadarResult.Error -> {
                    hasSearchedGlobal = true
                    if (localHits.isEmpty()) {
                        refreshStatusMessage = "Unable to check global radar right now"
                    }
                }
            }
            isSearchingGlobal = false
            delay(3000)
            refreshStatusMessage = null
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    // Fetch real-time radar automatically on launch & whenever nearest airport changes
    LaunchedEffect(nearestAirport.iata) {
        fetchRadarNow(currentLat, currentLon, nearestAirport)
    }

    // Keep shared LiveRadarSession synchronized so the dedicated Live Map tab stays up to date
    LaunchedEffect(
        nearestAirport.iata,
        liveFlights,
        featuredCallsign,
        currentLat,
        currentLon,
        lastUpdatedText,
        isLoadingRadar
    ) {
        LiveRadarSession.update { snap ->
            snap.copy(
                nearestAirport = nearestAirport,
                flights = if (liveFlights.isNotEmpty()) liveFlights else snap.flights,
                featuredCallsign = featuredCallsign ?: snap.featuredCallsign,
                currentLat = currentLat,
                currentLon = currentLon,
                lastUpdatedText = lastUpdatedText,
                isLoading = isLoadingRadar
            )
        }
    }

    fun updateLocation(lat: Double, lon: Double) {
        currentLat = lat
        currentLon = lon
        gpsCoordinatesText = "%.2f°N, %.2f°E".format(Locale.US, lat, lon)
        val matched = LiveFlightRadarService.nearestAirport(lat, lon)
        val airportChanged = matched.iata != nearestAirport.iata
        nearestAirport = matched

        var resolvedCity: String? = null
        var resolvedCountryCode: String? = null
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lon, 1) { addresses ->
                    val addr = addresses.firstOrNull()
                    if (addr != null) {
                        val city = addr.locality ?: addr.subAdminArea ?: matched.city
                        val tz = LocationTimeZoneResolver.fromCoordinates(
                            lat, lon, city, addr.countryCode
                        )
                        detectedZoneId = tz.zoneId
                        if (!addr.countryCode.isNullOrBlank()) {
                            detectedCountryCode = addr.countryCode.uppercase(Locale.ROOT)
                        }
                        detectedCityHint = city
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                if (addr != null) {
                    resolvedCity = addr.locality ?: addr.subAdminArea
                    resolvedCountryCode = addr.countryCode
                }
            }
        } catch (_: Exception) {
        }
        detectedZoneId = LocationTimeZoneResolver.fromCoordinates(lat, lon, resolvedCity, resolvedCountryCode).zoneId
        detectedCountryCode = resolvedCountryCode?.uppercase(Locale.ROOT)?.takeIf { it.isNotBlank() }
            ?: TravelBookingDirectory.inferCountryCode(matched.country, lat, lon)
        detectedCityHint = resolvedCity?.takeIf { it.isNotBlank() } ?: matched.city
        if (airportChanged) {
            fetchRadarNow(lat, lon, matched)
        }
    }

    DisposableEffect(hasLocationPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(loc: Location) {
                updateLocation(loc.latitude, loc.longitude)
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
                    updateLocation(best.latitude, best.longitude)
                }
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 15_000L, 100f, listener)
                }
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 15_000L, 100f, listener)
                }
            } catch (_: SecurityException) {
            }
        }
        onDispose {
            try {
                locationManager?.removeUpdates(listener)
            } catch (_: SecurityException) {
            }
        }
    }

    // Focus keyboard immediately whenever user opens search
    LaunchedEffect(showSearchBar) {
        if (showSearchBar) {
            listState.animateScrollToItem(if (featuredCallsign != null || liveFlights.isNotEmpty()) 6 else 5)
            delay(120)
            try {
                searchFocusRequester.requestFocus()
            } catch (_: Exception) {
            }
        }
    }

    // Merge local nearby flights with any global search matches (deduped by transponder hex)
    val allKnownFlights = remember(liveFlights, globalSearchResults) {
        val map = LinkedHashMap<String, LiveAircraftFlight>()
        globalSearchResults.forEach { map[it.hex] = it }
        liveFlights.forEach { map.putIfAbsent(it.hex, it) }
        map.values.toList()
    }

    val inAirCount = remember(liveFlights) { liveFlights.count { it.status == LiveFlightStatus.IN_AIR } }
    val arrivedCount = remember(liveFlights) { liveFlights.count { it.status == LiveFlightStatus.ARRIVED } }
    val scheduledCount = remember(liveFlights) { liveFlights.count { it.status == LiveFlightStatus.SCHEDULED } }
    val localAirportCount = remember(liveFlights, nearestAirport.iata) {
        liveFlights.count {
            val rel = it.relationTo(nearestAirport.iata)
            rel == AirportRelation.ARRIVAL || rel == AirportRelation.DEPARTURE
        }
    }

    val featuredFlight = remember(allKnownFlights, featuredCallsign) {
        allKnownFlights.firstOrNull { it.callsign == featuredCallsign } ?: liveFlights.firstOrNull()
    }

    val queryMatches = remember(allKnownFlights, searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else allKnownFlights.filter { LiveFlightRadarService.matchesQuery(it, searchQuery) }
    }

    val filteredFlights = remember(liveFlights, allKnownFlights, selectedTab, searchQuery, onlyThisAirport, nearestAirport.iata) {
        val base = if (searchQuery.isNotBlank()) allKnownFlights else liveFlights
        val byScope = if (onlyThisAirport && searchQuery.isBlank()) {
            base.filter {
                val rel = it.relationTo(nearestAirport.iata)
                rel == AirportRelation.ARRIVAL || rel == AirportRelation.DEPARTURE
            }
        } else base
        val byQuery = if (searchQuery.isBlank()) byScope else byScope.filter {
            LiveFlightRadarService.matchesQuery(it, searchQuery)
        }
        when (selectedTab) {
            FlightTab.ALL -> byQuery
            FlightTab.IN_AIR -> byQuery.filter { it.status == LiveFlightStatus.IN_AIR }
            FlightTab.ARRIVED -> byQuery.filter { it.status == LiveFlightStatus.ARRIVED }
            FlightTab.SCHEDULED -> byQuery.filter { it.status == LiveFlightStatus.SCHEDULED }
            FlightTab.INTERNATIONAL -> byQuery.filter { it.isInternational() }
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

    PullToRefreshBox(
        isRefreshing = isLoadingRadar,
        onRefresh = {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            fetchRadarNow(currentLat, currentLon, nearestAirport)
        },
        modifier = modifier.fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 104.dp)
        ) {
            // 1. Flight Search (Top of menu)
            item(key = "google_flights_search") {
                com.example.ui.components.GoogleFlightsSearchPanel(
                    nearestAirport = nearestAirport,
                    liveFlights = liveFlights,
                    detectedCountryName = nearestAirport.country,
                    hasLocationPermission = hasLocationPermission,
                    onRequestLocation = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    onSelectLiveFlight = { selected ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        featuredCallsign = selected.callsign
                        if (isLiveAlertPinned) {
                            postAlertForFlight(selected)
                        }
                        scope.launch {
                            listState.animateScrollToItem(1)
                        }
                    },
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onBranchToConvert = onBranchToConvert,
                    onBranchToTranslate = onBranchToTranslate
                )
            }

            // 2. Live Flight Details (Hero Radar Tracker + Schedule & Aircraft Details)
            item(key = "globe_hero") {
                LiveRadarHero(
                    airport = nearestAirport,
                    featured = featuredFlight,
                    totalLiveCount = liveFlights.size,
                    lastUpdatedText = lastUpdatedText,
                    dateLabel = localDateLabel,
                    localClockLabel = localClockLabel,
                    tzBadge = tzShortBadge,
                    gpsCoordinatesText = gpsCoordinatesText,
                    hasCustomWallpaper = hasCustomWallpaper,
                    flowPhase = flowPhase,
                    isRefreshing = isLoadingRadar,
                    isLiveAlertPinned = isLiveAlertPinned,
                    hasLocationPermission = hasLocationPermission,
                    refreshMessage = refreshStatusMessage,
                    onPinLiveAlert = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        val flight = featuredFlight
                        if (isLiveAlertPinned) {
                            FlightLiveAlertNotifier.dismissFlightLiveAlert(context)
                            isLiveAlertPinned = false
                            refreshStatusMessage = "Unpinned from Live Alerts"
                        } else if (flight != null) {
                            val posted = postAlertForFlight(flight)
                            isLiveAlertPinned = posted
                            refreshStatusMessage = if (posted) {
                                "Pinned live flight ${flight.iataCode}"
                            } else {
                                "Enable Notifications permission to pin Live Alerts"
                            }
                        } else {
                            refreshStatusMessage = "Wait for live radar aircraft to lock in"
                        }
                        scope.launch {
                            delay(2600)
                            refreshStatusMessage = null
                        }
                    },
                    onDetectGps = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (!hasLocationPermission) {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        } else {
                            fetchRadarNow(currentLat, currentLon, nearestAirport)
                        }
                    },
                    onRefresh = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        fetchRadarNow(currentLat, currentLon, nearestAirport)
                    },
                    onToggleSearch = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showSearchBar = !showSearchBar
                        if (showSearchBar) {
                            scope.launch {
                                listState.animateScrollToItem(if (featuredFlight != null) 6 else 5)
                            }
                        }
                    },
                    onOpenLiveMap = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenLiveMap()
                    }
                )
            }

            if (featuredFlight != null) {
                item(key = "featured_times_details") {
                    FlightTimesAndAircraftCard(
                        flight = featuredFlight,
                        airport = nearestAirport,
                        nowMillis = nowMillis,
                        isLight = isLight,
                        flowPhase = flowPhase
                    )
                }
            }

            // 3. Arrivals & Departures Section
            item(key = "intl_domestic_board") {
                IntlDomesticFlightBoard(
                    airport = nearestAirport,
                    flights = liveFlights,
                    featuredCallsign = featuredFlight?.callsign,
                    nowMillis = nowMillis,
                    isLoading = isLoadingRadar,
                    isEnrichingRoutes = isEnrichingRoutes,
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onSelectFlight = { selected ->
                        featuredCallsign = selected.callsign
                        if (isLiveAlertPinned) {
                            postAlertForFlight(selected)
                        }
                        scope.launch {
                            listState.animateScrollToItem(1)
                        }
                    }
                )
            }

            // 4. International Departures Section
            item(key = "international_departures_card") {
                InternationalDeparturesCard(
                    airport = nearestAirport,
                    flights = liveFlights,
                    featuredCallsign = featuredFlight?.callsign,
                    nowMillis = nowMillis,
                    isLoading = isLoadingRadar,
                    isEnrichingRoutes = isEnrichingRoutes,
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onSelectFlight = { selected ->
                        featuredCallsign = selected.callsign
                        if (isLiveAlertPinned) {
                            postAlertForFlight(selected)
                        }
                        scope.launch {
                            listState.animateScrollToItem(1)
                        }
                    }
                )
            }

            // 5. Quick Bookings Section
            item(key = "dynamic_travel_bookings") {
                TravelBookingPanel(
                    countryCode = detectedCountryCode,
                    cityHint = detectedCityHint,
                    isLight = isLight,
                    flowPhase = flowPhase
                )
            }

        // 1. Search bar with Enter/Search button + Live suggestions dropdown
        item(key = "search_bar") {
            AnimatedVisibility(
                visible = showSearchBar || searchQuery.isNotBlank(),
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + scaleIn(initialScale = 0.96f) + fadeIn(),
                exit = shrinkVertically() + scaleOut(targetScale = 0.96f) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { next ->
                            searchQuery = next
                            if (next.isBlank()) {
                                globalSearchResults = emptyList()
                                hasSearchedGlobal = false
                            } else {
                                hasSearchedGlobal = false
                            }
                        },
                        placeholder = {
                            Text(
                                "Flight no. (AS1463, 6E214), airline, or aircraft…",
                                style = MaterialTheme.typography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Search,
                                contentDescription = "Search flights",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        if (searchQuery.isNotEmpty()) {
                                            searchQuery = ""
                                            globalSearchResults = emptyList()
                                            hasSearchedGlobal = false
                                        } else {
                                            showSearchBar = false
                                        }
                                    },
                                    modifier = Modifier.testTag("flight_search_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear or close search",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (searchQuery.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            executeGlobalOrLocalSearch()
                                        },
                                        modifier = Modifier.testTag("flight_search_submit_button")
                                    ) {
                                        if (isSearchingGlobal) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(percent = 50),
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(30.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                        contentDescription = "Search flight now",
                                                        tint = MaterialTheme.colorScheme.onPrimary,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Search,
                            capitalization = KeyboardCapitalization.Characters
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = { executeGlobalOrLocalSearch() }
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(percent = 50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.White.copy(alpha = if (isLight) 0.70f else 0.24f),
                            focusedContainerColor = if (isLight) Color.White.copy(alpha = 0.88f) else Color(0xFF141923).copy(alpha = 0.86f),
                            unfocusedContainerColor = if (isLight) Color.White.copy(alpha = 0.68f) else Color(0xFF11151E).copy(alpha = 0.74f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester)
                            .testTag("flight_search_input")
                    )

                    if (searchQuery.isNotBlank()) {
                        LiveSearchSuggestionsCard(
                            airportCode = nearestAirport.iata,
                            suggestions = queryMatches,
                            query = searchQuery,
                            isSearchingGlobal = isSearchingGlobal,
                            hasSearchedGlobal = hasSearchedGlobal,
                            isLight = isLight,
                            flowPhase = flowPhase,
                            onSelect = { selected ->
                                keyboardController?.hide()
                                searchQuery = selected.iataCode
                                selectedTab = FlightTab.ALL
                                onlyThisAirport = false
                                featuredCallsign = selected.callsign
                                if (isLiveAlertPinned) {
                                    postAlertForFlight(selected)
                                }
                                scope.launch {
                                    // Ensure route is loaded immediately if user tapped before background pass reached it
                                    if (selected.route == null) {
                                        LiveFlightRadarService.fetchRouteForCallsign(selected.callsign)?.let { route ->
                                            val updated = selected.copy(route = route)
                                            liveFlights = liveFlights.map { if (it.hex == updated.hex) updated else it }
                                            globalSearchResults = globalSearchResults.map { if (it.hex == updated.hex) updated else it }
                                        }
                                    }
                                    listState.animateScrollToItem(1)
                                }
                            },
                            onRunGlobalSearch = { executeGlobalOrLocalSearch() }
                        )
                    }
                }
            }
        }

        // 2. Pure WorldPulse Airspace Summary Banner (In Air / Arrived / Scheduled counts + airport scope toggle)
        item(key = "skyline_card") {
            WorldPulseSkylineBanner(
                airport = nearestAirport,
                inAirCount = inAirCount,
                arrivedCount = arrivedCount,
                scheduledCount = scheduledCount,
                localAirportCount = localAirportCount,
                onlyThisAirport = onlyThisAirport,
                onToggleOnlyThisAirport = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onlyThisAirport = !onlyThisAirport
                },
                lastUpdatedText = lastUpdatedText,
                isLight = isLight,
                flowPhase = flowPhase
            )
        }

        // 2b. Airport Details, Terminals, Transit & Food/Lounge Locations
        item(key = "airport_details_amenities") {
            AirportDetailsAndAmenitiesCard(
                nearestAirport = nearestAirport,
                featuredFlight = featuredFlight,
                isLight = isLight,
                flowPhase = flowPhase
            )
        }

        // 3. Status tabs: All / In Air / Arrived / Scheduled
        item(key = "segmented_tabs") {
            SegmentedFlightTabs(
                selectedTab = selectedTab,
                onSelectTab = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    selectedTab = it
                },
                isLight = isLight
            )
        }

        // 4. Real-time flights list OR honest loading / empty / not-found / offline state
        if (isLoadingRadar && liveFlights.isEmpty()) {
            item(key = "loading_state") {
                RadarStateFeedbackCard(
                    isLoading = true,
                    errorMessage = null,
                    emptySearchQuery = null,
                    selectedStatusLabel = null,
                    airport = nearestAirport,
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onRetry = { fetchRadarNow(currentLat, currentLon, nearestAirport) },
                    onClearSearch = {
                        searchQuery = ""
                        globalSearchResults = emptyList()
                        hasSearchedGlobal = false
                    },
                    onSearchWorldwide = { executeGlobalOrLocalSearch() }
                )
            }
        } else if (radarError != null && allKnownFlights.isEmpty()) {
            item(key = "error_state") {
                RadarStateFeedbackCard(
                    isLoading = false,
                    errorMessage = radarError,
                    emptySearchQuery = null,
                    selectedStatusLabel = null,
                    airport = nearestAirport,
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onRetry = { fetchRadarNow(currentLat, currentLon, nearestAirport) },
                    onClearSearch = {
                        searchQuery = ""
                        globalSearchResults = emptyList()
                        hasSearchedGlobal = false
                    },
                    onSearchWorldwide = { executeGlobalOrLocalSearch() }
                )
            }
        } else if (filteredFlights.isEmpty()) {
            item(key = "empty_state") {
                RadarStateFeedbackCard(
                    isLoading = false,
                    errorMessage = null,
                    emptySearchQuery = searchQuery.takeIf { it.isNotBlank() },
                    selectedStatusLabel = selectedTab.label,
                    airport = nearestAirport,
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onRetry = { fetchRadarNow(currentLat, currentLon, nearestAirport) },
                    onClearSearch = {
                        searchQuery = ""
                        globalSearchResults = emptyList()
                        hasSearchedGlobal = false
                    },
                    onSearchWorldwide = { executeGlobalOrLocalSearch() }
                )
            }
        } else {
            items(filteredFlights, key = { it.hex }) { flight ->
                LiveAircraftRadarCard(
                    airportCode = nearestAirport.iata,
                    flight = flight,
                    isFeatured = flight.callsign == featuredFlight?.callsign,
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onClick = {
                        featuredCallsign = flight.callsign
                        if (isLiveAlertPinned) {
                            postAlertForFlight(flight)
                        }
                        scope.launch {
                            if (flight.route == null) {
                                LiveFlightRadarService.fetchRouteForCallsign(flight.callsign)?.let { route ->
                                    val updated = flight.copy(route = route)
                                    liveFlights = liveFlights.map { if (it.hex == updated.hex) updated else it }
                                    globalSearchResults = globalSearchResults.map { if (it.hex == updated.hex) updated else it }
                                    if (isLiveAlertPinned) {
                                        postAlertForFlight(updated)
                                    }
                                }
                            }
                            listState.animateScrollToItem(1)
                        }
                    }
                )
            }
        }
    }
    }
}

@Composable
private fun LiveRadarHero(
    airport: AirportMeta,
    featured: LiveAircraftFlight?,
    totalLiveCount: Int,
    lastUpdatedText: String,
    dateLabel: String,
    localClockLabel: String,
    tzBadge: String,
    gpsCoordinatesText: String,
    hasCustomWallpaper: Boolean,
    flowPhase: Float,
    isRefreshing: Boolean,
    isLiveAlertPinned: Boolean,
    hasLocationPermission: Boolean,
    refreshMessage: String?,
    onPinLiveAlert: () -> Unit,
    onDetectGps: () -> Unit,
    onRefresh: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenLiveMap: () -> Unit
) {
    val outerShape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .livingFluidGlass(
                shape = outerShape,
                isLight = false,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = 0.28f,
                borderWidth = 1.dp,
                shimmerPhase = flowPhase,
                highlightBorder = false
            )
            .testTag("flight_radar_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Dedicated Flight Name & Route Header — cleanly separated ABOVE the map
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF141B29).copy(alpha = 0.72f),
                                Color(0xFF0A0E17).copy(alpha = 0.80f)
                            )
                        )
                    )
                    .border(
                        width = 0.75.dp,
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("flight_name_header_card"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = featured?.let { "${it.airline} · ${it.iataCode}" } ?: airport.city,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 19.sp,
                            letterSpacing = (-0.4).sp
                        ),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${airport.name} · $gpsCoordinatesText",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = Color(0xFFB4C0D2),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = Color(0xFFCFD8E6)
                )
            }

            // 2. Clipped, rounded live map frame — zero tile bleed over flight name or controls
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 0.85.dp,
                        color = Color.White.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(20.dp)
                    )
            ) {
                FlightRouteMapViewport(
                    airport = airport,
                    featured = featured,
                    totalLiveCount = totalLiveCount,
                    isRefreshing = isRefreshing,
                    hasCustomWallpaper = hasCustomWallpaper,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 3. Quick actions & live telemetry section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (hasCustomWallpaper) {
                                listOf(
                                    Color(0xFF101622).copy(alpha = 0.34f),
                                    Color(0xFF070B12).copy(alpha = 0.50f)
                                )
                            } else {
                                listOf(
                                    Color(0xFF141B29).copy(alpha = 0.50f),
                                    Color(0xFF0A0E17).copy(alpha = 0.64f)
                                )
                            }
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {

                // 4 quick-action buttons: Detect GPS, Refresh, Search, Live Map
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
                        label = "Refresh live radar",
                        isLoading = isRefreshing,
                        onClick = onRefresh,
                        modifier = Modifier.weight(1f)
                    )
                    GlobeQuickActionTile(
                        icon = Icons.Outlined.Search,
                        label = "Search live flights",
                        onClick = onToggleSearch,
                        modifier = Modifier.weight(1f)
                    )
                    GlobeQuickActionTile(
                        icon = Icons.Outlined.Map,
                        label = "Live Map",
                        onClick = onOpenLiveMap,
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

                // Active Live Activity Card (matching Panel 4 from mockup)
                if (featured != null) {
                    val statusColor = featured.status.color()
                    val realProgress = featured.routeProgress()
                    val progressFraction = (realProgress?.fraction ?: when (featured.status) {
                        LiveFlightStatus.IN_AIR -> 0.62f
                        LiveFlightStatus.ARRIVED -> 0.96f
                        LiveFlightStatus.SCHEDULED -> 0.16f
                    }).coerceIn(0.05f, 1f)
                    val originCode = featured.route?.originIata ?: airport.iata
                    val destCode = featured.route?.destinationIata ?: featured.phaseDetail.uppercase(Locale.ROOT).take(3)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .livingFluidGlass(
                                shape = RoundedCornerShape(22.dp),
                                isLight = false,
                                accent = statusColor,
                                interiorAlpha = 0.28f,
                                shimmerPhase = flowPhase,
                                highlightBorder = isLiveAlertPinned
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ACTIVE · ${featured.iataCode} · ${featured.status.label.uppercase(Locale.ROOT)} · ${featured.phaseDetail.uppercase(Locale.ROOT)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                ),
                                color = statusColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(end = 8.dp)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(percent = 50))
                                    .background(
                                        if (isLiveAlertPinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.34f)
                                        else Color.White.copy(alpha = 0.14f)
                                    )
                                    .border(
                                        0.75.dp,
                                        if (isLiveAlertPinned) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.30f),
                                        RoundedCornerShape(percent = 50)
                                    )
                                    .alivePressable(onClick = onPinLiveAlert)
                                    .padding(horizontal = 11.dp, vertical = 6.dp)
                                    .testTag("pin_live_alert_button")
                            ) {
                                Text(
                                    text = if (isLiveAlertPinned) "● Live" else "Pin Live",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = originCode,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold).tabular(),
                                color = Color.White
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    color = Color.White,
                                    trackColor = Color.White.copy(alpha = 0.22f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(4.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Rounded.AirplanemodeActive,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = destCode,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold).tabular(),
                                color = Color.White
                            )
                        }

                        Text(
                            text = if (realProgress != null && featured.route != null) {
                                "${realProgress.remainingKm} KM REMAINING (${realProgress.percent}%) · ${featured.airline} · $lastUpdatedText"
                            } else {
                                "${featured.distanceKm} KM FROM ${airport.iata} · ${featured.aircraftType} · $lastUpdatedText"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp).tabular(),
                            color = Color(0xFFB4C0D2),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // 3 live bento telemetry tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BentoStatTile(modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = featured?.groundSpeedKmh?.let { "$it km/h" } ?: "—",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text("Ground Speed", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFB4C0D2))
                    }
                    BentoStatTile(modifier = Modifier.weight(1f)) {
                        Canvas(modifier = Modifier.size(width = 44.dp, height = 20.dp)) {
                            val strokeW = 4.dp.toPx()
                            val inset = strokeW / 2f
                            drawArc(
                                brush = Brush.horizontalGradient(
                                    listOf(Color(0xFF38BDF8), Color(0xFF34C759), Color(0xFFFACC15), Color(0xFFFF453A))
                                ),
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2f, (size.height - inset) * 2f),
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = featured?.altitudeFeet?.let { if (it == 0) "GND" else "$it ft" } ?: "—",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text("Altitude", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFB4C0D2))
                    }
                    BentoStatTile(modifier = Modifier.weight(1f)) {
                        Surface(shape = RoundedCornerShape(percent = 50), color = Color(0xFFFFD60A)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = Color.Black, modifier = Modifier.size(10.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = tzBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                                    color = Color.Black
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = localClockLabel,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
                            color = Color.White,
                            maxLines = 1
                        )
                        Text("Local Time", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color(0xFFB4C0D2))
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
            .livingFluidGlass(
                shape = shape,
                isLight = false,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = 0.30f
            )
            .alivePressable(onClick = onClick)
            .testTag("radar_action_${label.lowercase(Locale.ROOT).replace(' ', '_')}"),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White.copy(alpha = 0.94f),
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
            .livingFluidGlass(
                shape = shape,
                isLight = false,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = 0.28f
            )
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        content = content
    )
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
                if (isLight) Color.White.copy(alpha = 0.62f)
                else Color(0xFF141821).copy(alpha = 0.86f)
            )
            .border(
                width = 0.75.dp,
                color = Color.White.copy(alpha = if (isLight) 0.85f else 0.16f),
                shape = pillShape
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        FlightTab.entries.forEach { tab ->
            val isSelected = selectedTab == tab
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
                    .testTag("filter_tab_${tab.name.lowercase(Locale.ROOT)}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 11.5.sp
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
