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
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LocalActivity
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.UnfoldLess
import androidx.compose.material.icons.outlined.UnfoldMore
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.RateSnapshot
import com.example.data.model.TravelBookingDirectory
import com.example.data.remote.AirportMeta
import com.example.data.remote.AirportRelation
import com.example.data.remote.DistanceUnit
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveFlightStatus
import com.example.data.remote.LiveRadarResult
import com.example.data.remote.LiveRadarSession
import com.example.ui.components.CollapsibleSectionCard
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
import com.example.widget.WidgetDataBridge
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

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
    activeTheme: AppTheme = AppTheme.MINIMALIST_MONO,
    rateSnapshot: RateSnapshot = RateSnapshot(emptyMap(), 0L, false, ""),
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
    val session by LiveRadarSession.state.collectAsStateWithLifecycle()
    var isLiveAlertPinned by remember { mutableStateOf(false) }
    var showHeroFullscreen by remember { mutableStateOf(false) }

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

    var selectedTab by remember {
        mutableStateOf(FlightTab.entries.getOrElse(session.selectedTabIndex) { FlightTab.ALL })
    }
    var onlyThisAirport by remember { mutableStateOf(session.onlyThisAirport) }
    var searchQuery by remember { mutableStateOf(session.boardSearchQuery) }
    var showSearchBar by remember { mutableStateOf(session.boardSearchQuery.isNotBlank()) }
    var isSearchingGlobal by remember { mutableStateOf(false) }
    var hasSearchedGlobal by remember { mutableStateOf(false) }
    var globalSearchResults by remember { mutableStateOf<List<LiveAircraftFlight>>(emptyList()) }
    var isLoadingRadar by remember { mutableStateOf(session.flights.isEmpty()) }
    var isEnrichingRoutes by remember { mutableStateOf(false) }
    var radarError by remember { mutableStateOf<String?>(null) }
    var liveFlights by remember { mutableStateOf(session.flights) }
    var featuredCallsign by remember { mutableStateOf(session.featuredCallsign) }
    var refreshStatusMessage by remember { mutableStateOf<String?>(null) }
    var lastUpdatedText by remember { mutableStateOf(session.lastUpdatedText) }

    // Section expand/collapse states — ALL collapsed by default, single-open accordion behavior
    var expandSearchSection by remember { mutableStateOf(false) }
    var expandRadarSection by remember { mutableStateOf(false) }
    var expandFlightDetailsSection by remember { mutableStateOf(false) }
    var expandArrivalsSection by remember { mutableStateOf(false) }
    var expandIntlDeparturesSection by remember { mutableStateOf(false) }
    var expandBookingsSection by remember { mutableStateOf(false) }
    var expandAirportGuideSection by remember { mutableStateOf(false) }
    val allSectionsExpanded = expandSearchSection && expandRadarSection && expandFlightDetailsSection &&
        expandArrivalsSection && expandIntlDeparturesSection && expandBookingsSection && expandAirportGuideSection

    fun toggleFlightSection(sectionKey: String) {
        val nextSearch = if (sectionKey == "search") !expandSearchSection else false
        val nextRadar = if (sectionKey == "radar") !expandRadarSection else false
        val nextDetails = if (sectionKey == "details") !expandFlightDetailsSection else false
        val nextArrivals = if (sectionKey == "arrivals") !expandArrivalsSection else false
        val nextIntlDep = if (sectionKey == "intl_dep") !expandIntlDeparturesSection else false
        val nextBookings = if (sectionKey == "bookings") !expandBookingsSection else false
        val nextAirport = if (sectionKey == "airport") !expandAirportGuideSection else false
        expandSearchSection = nextSearch
        expandRadarSection = nextRadar
        expandFlightDetailsSection = nextDetails
        expandArrivalsSection = nextArrivals
        expandIntlDeparturesSection = nextIntlDep
        expandBookingsSection = nextBookings
        expandAirportGuideSection = nextAirport
    }

    // Retain detected or default airport across tab transitions
    var currentLat by remember { mutableDoubleStateOf(session.currentLat) }
    var currentLon by remember { mutableDoubleStateOf(session.currentLon) }
    var nearestAirport by remember { mutableStateOf(session.nearestAirport) }
    var detectedCountryCode by remember {
        mutableStateOf(
            TravelBookingDirectory.inferCountryCode(
                countryName = session.nearestAirport.country,
                lat = session.currentLat,
                lon = session.currentLon
            )
        )
    }
    var detectedCityHint by remember { mutableStateOf<String?>(session.nearestAirport.city) }
    var gpsCoordinatesText by remember { mutableStateOf("${session.nearestAirport.iata} · Live GPS") }
    var detectedZoneId by remember {
        mutableStateOf(
            LocationTimeZoneResolver.fromCoordinates(
                session.currentLat,
                session.currentLon,
                session.nearestAirport.city,
                TravelBookingDirectory.inferCountryCode(
                    session.nearestAirport.country,
                    session.currentLat,
                    session.currentLon
                )
            ).zoneId
        )
    }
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
                    val retained = featuredCallsign?.takeIf { cs -> liveFlights.any { it.callsign == cs } }
                    if (retained == null) {
                        featuredCallsign = liveFlights.firstOrNull()?.callsign
                    }
                    LiveRadarSession.update {
                        it.copy(
                            lastFetchedAtMillis = res.fetchedAtMillis,
                            flights = liveFlights,
                            featuredCallsign = featuredCallsign
                        )
                    }
                    refreshStatusMessage = "Live: ${res.flights.size} flights within 250 NM of ${airport.iata}"
                    isLoadingRadar = false
                    // Enrich true Origin -> Destination routes in the background (prioritizing international carriers)
                    isEnrichingRoutes = true
                    try {
                        val enriched = LiveFlightRadarService.enrichRoutes(res.flights, maxLookups = 52)
                        val sorted = sortForAirport(enriched, airport.iata)
                        liveFlights = sorted
                        val keptCallsign = featuredCallsign?.takeIf { cs -> sorted.any { it.callsign == cs } }
                        if (keptCallsign == null) {
                            featuredCallsign = sorted.firstOrNull()?.callsign
                        }
                        LiveRadarSession.update {
                            it.copy(
                                flights = sorted,
                                featuredCallsign = featuredCallsign
                            )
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
            delay(2_000L)
        }
    }

    // Fetch real-time radar on launch or airport change, reusing recent session cache across tab switches
    LaunchedEffect(nearestAirport.iata) {
        val cacheFresh = session.flights.isNotEmpty() &&
            session.nearestAirport.iata == nearestAirport.iata &&
            (System.currentTimeMillis() - session.lastFetchedAtMillis) < 90_000L
        if (cacheFresh) {
            liveFlights = session.flights
            featuredCallsign = session.featuredCallsign ?: session.flights.firstOrNull()?.callsign
            lastUpdatedText = session.lastUpdatedText
            isLoadingRadar = false
        } else {
            fetchRadarNow(currentLat, currentLon, nearestAirport)
        }
    }

    // Sync LiveRadarSession when user edits selections or switches tabs
    LaunchedEffect(
        nearestAirport.iata,
        liveFlights,
        featuredCallsign,
        currentLat,
        currentLon,
        lastUpdatedText,
        isLoadingRadar,
        selectedTab,
        onlyThisAirport,
        searchQuery
    ) {
        LiveRadarSession.update { snap ->
            snap.copy(
                nearestAirport = nearestAirport,
                flights = if (liveFlights.isNotEmpty()) liveFlights else snap.flights,
                featuredCallsign = featuredCallsign ?: snap.featuredCallsign,
                currentLat = currentLat,
                currentLon = currentLon,
                lastUpdatedText = lastUpdatedText,
                isLoading = isLoadingRadar,
                selectedTabIndex = selectedTab.ordinal,
                onlyThisAirport = onlyThisAirport,
                boardSearchQuery = searchQuery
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

    // Keep home-screen Flight Widget synced with the user's currently selected aircraft & distance unit
    LaunchedEffect(featuredFlight?.hex, featuredFlight?.route, session.distanceUnit, nearestAirport.iata) {
        val f = featuredFlight ?: return@LaunchedEffect
        val times = f.computeScheduleTimes(
            nowMillis = nowMillis,
            fallbackAirport = nearestAirport,
            distanceUnit = session.distanceUnit
        )
        val routePair = f.route?.codePair ?: "${nearestAirport.iata} · ${session.distanceUnit.formatDistance(f.distanceKm)}"
        val altStr = f.altitudeFeet?.let { if (it <= 0) "GND" else "${String.format(Locale.US, "%,d", it)} ft" } ?: "—"
        WidgetDataBridge.saveFlightSnapshot(
            context = context,
            title = "${f.iataCode} · $routePair",
            subtitle = "${f.airline} · ${times.totalDurationLabel} · $altStr · ETA ${times.estimatedArrivalCompact}",
            badge = when (f.status) {
                LiveFlightStatus.IN_AIR -> "IN FLIGHT"
                LiveFlightStatus.ARRIVED -> "LANDED"
                LiveFlightStatus.SCHEDULED -> "SCHED"
            }
        )
    }

    if (showHeroFullscreen) {
        Dialog(
            onDismissRequest = { showHeroFullscreen = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            BackHandler { showHeroFullscreen = false }
            val fullBg = if (isLight) Color(0xFFEEEEF1) else Color(0xFF0A0A0C)
            val fullFg = if (isLight) Color(0xFF0B0B0D) else Color.White
            val fullBorder = if (isLight) Color.Black.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.22f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(fullBg)
                    .testTag("hero_map_fullscreen_dialog")
            ) {
                FlightRouteMapViewport(
                    airport = nearestAirport,
                    featured = featuredFlight,
                    totalLiveCount = liveFlights.size,
                    isRefreshing = isLoadingRadar,
                    hasCustomWallpaper = hasCustomWallpaper,
                    distanceUnit = session.distanceUnit,
                    nowMillis = nowMillis,
                    lastFetchedAtMillis = session.lastFetchedAtMillis,
                    isFullscreen = true,
                    onMinimize = { showHeroFullscreen = false },
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .displayCutoutPadding()
                )

                // Top-left pill back button & Flight tag
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = if (isLight) Color.White.copy(alpha = 0.92f) else Color(0xFF121216).copy(alpha = 0.92f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(0.9.dp, fullBorder, RoundedCornerShape(percent = 50))
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showHeroFullscreen = false
                            }
                            .testTag("hero_fullscreen_back_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back from fullscreen radar",
                                tint = fullFg,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Back",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = fullFg
                            )
                        }
                    }

                    featuredFlight?.let { active ->
                        val times = remember(active.hex, active.route, nowMillis, session.distanceUnit) {
                            active.computeScheduleTimes(
                                nowMillis = nowMillis,
                                fallbackAirport = nearestAirport,
                                distanceUnit = session.distanceUnit
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isLight) Color.White.copy(alpha = 0.92f) else Color(0xFF121216).copy(alpha = 0.92f),
                            modifier = Modifier.border(0.8.dp, fullBorder, RoundedCornerShape(percent = 50))
                        ) {
                            Text(
                                text = "${active.iataCode} · ${active.airline} · ${times.totalDurationLabel}",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = fullFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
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
            // 0. Global Expand All / Collapse All toolbar for all Flights sections
            item(key = "flights_section_controls") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${nearestAirport.iata} · ${nearestAirport.city}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = if (isLight) 0.85f else 0.45f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(percent = 50))
                            .border(
                                0.8.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                RoundedCornerShape(percent = 50)
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val target = !allSectionsExpanded
                                expandSearchSection = target
                                expandRadarSection = target
                                expandFlightDetailsSection = target
                                expandArrivalsSection = target
                                expandIntlDeparturesSection = target
                                expandBookingsSection = target
                                expandAirportGuideSection = target
                            }
                            .testTag("flights_toggle_all_sections_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (allSectionsExpanded) Icons.Outlined.UnfoldLess else Icons.Outlined.UnfoldMore,
                                contentDescription = if (allSectionsExpanded) "Collapse all sections" else "Expand all sections",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (allSectionsExpanded) "Collapse All" else "Expand All",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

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
                            listState.animateScrollToItem(2)
                        }
                    },
                    isLight = isLight,
                    flowPhase = flowPhase,
                    onBranchToConvert = onBranchToConvert,
                    onBranchToTranslate = onBranchToTranslate,
                    expanded = expandSearchSection,
                    onToggleExpand = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        expandSearchSection = !expandSearchSection
                        if (expandSearchSection) {
                            expandRadarSection = false
                            expandFlightDetailsSection = false
                            expandArrivalsSection = false
                            expandIntlDeparturesSection = false
                            expandBookingsSection = false
                            expandAirportGuideSection = false
                        }
                    }
                )
            }

            // 2. Live Flight Radar
            item(key = "globe_hero") {
                CollapsibleSectionCard(
                    title = "Live Flight Radar",
                    subtitle = "${nearestAirport.iata} · ${liveFlights.size} aircraft tracked · $lastUpdatedText",
                    icon = Icons.Outlined.Radar,
                    expanded = expandRadarSection,
                    onToggleExpand = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        toggleFlightSection("radar")
                    },
                    isLight = isLight,
                    flowPhase = flowPhase,
                    testTag = "section_live_radar"
                ) {
                    LiveRadarHero(
                        airport = nearestAirport,
                        featured = featuredFlight,
                        totalLiveCount = liveFlights.size,
                        lastUpdatedText = lastUpdatedText,
                        nowMillis = nowMillis,
                        lastFetchedAtMillis = session.lastFetchedAtMillis,
                        distanceUnit = session.distanceUnit,
                        isLight = isLight,
                        gpsCoordinatesText = gpsCoordinatesText,
                        hasCustomWallpaper = hasCustomWallpaper,
                        flowPhase = flowPhase,
                        isRefreshing = isLoadingRadar,
                        isLiveAlertPinned = isLiveAlertPinned,
                        hasLocationPermission = hasLocationPermission,
                        refreshMessage = refreshStatusMessage,
                        onToggleDistanceUnit = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            LiveRadarSession.toggleDistanceUnit()
                        },
                        onMaximizeMap = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showHeroFullscreen = true
                        },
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
                                    listState.animateScrollToItem(if (featuredFlight != null) 7 else 6)
                                }
                            }
                        },
                        onOpenLiveMap = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenLiveMap()
                        }
                    )
                }
            }

            if (featuredFlight != null) {
                item(key = "featured_times_details") {
                    CollapsibleSectionCard(
                        title = "Schedule & Aircraft Details",
                        subtitle = "${featuredFlight.iataCode} · ${featuredFlight.airline}",
                        icon = Icons.Rounded.AirplanemodeActive,
                        expanded = expandFlightDetailsSection,
                        onToggleExpand = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            toggleFlightSection("details")
                        },
                        isLight = isLight,
                        flowPhase = flowPhase,
                        testTag = "section_flight_details"
                    ) {
                        FlightTimesAndAircraftCard(
                            flight = featuredFlight,
                            airport = nearestAirport,
                            nowMillis = nowMillis,
                            isLight = isLight,
                            flowPhase = flowPhase,
                            distanceUnit = session.distanceUnit
                        )
                    }
                }
            }

            // 3. Arrivals & Departures Section
            item(key = "intl_domestic_board") {
                CollapsibleSectionCard(
                    title = "Arrivals & Departures",
                    subtitle = "${nearestAirport.city} (${nearestAirport.iata}) live terminal board",
                    icon = Icons.Outlined.FlightTakeoff,
                    expanded = expandArrivalsSection,
                    onToggleExpand = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        toggleFlightSection("arrivals")
                    },
                    isLight = isLight,
                    flowPhase = flowPhase,
                    testTag = "section_arrivals_departures"
                ) {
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
                                listState.animateScrollToItem(2)
                            }
                        }
                    )
                }
            }

            // 4. International Departures Section
            item(key = "international_departures_card") {
                CollapsibleSectionCard(
                    title = "International Departures",
                    subtitle = "Global outbound routes from ${nearestAirport.iata}",
                    icon = Icons.Outlined.Public,
                    expanded = expandIntlDeparturesSection,
                    onToggleExpand = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        toggleFlightSection("intl_dep")
                    },
                    isLight = isLight,
                    flowPhase = flowPhase,
                    accent = Color(0xFF38BDF8),
                    testTag = "section_intl_departures"
                ) {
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
                                listState.animateScrollToItem(2)
                            }
                        }
                    )
                }
            }

            // 5. Quick Bookings Section
            item(key = "dynamic_travel_bookings") {
                CollapsibleSectionCard(
                    title = "Quick Bookings",
                    subtitle = "Hotels, cabs & food tailored to your location",
                    icon = Icons.Outlined.LocalActivity,
                    expanded = expandBookingsSection,
                    onToggleExpand = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        toggleFlightSection("bookings")
                    },
                    isLight = isLight,
                    flowPhase = flowPhase,
                    testTag = "section_quick_bookings"
                ) {
                    TravelBookingPanel(
                        countryCode = detectedCountryCode,
                        cityHint = detectedCityHint,
                        isLight = isLight,
                        flowPhase = flowPhase
                    )
                }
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
                flowPhase = flowPhase,
                expanded = expandAirportGuideSection,
                onToggleExpand = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    toggleFlightSection("airport")
                }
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
                    distanceUnit = session.distanceUnit,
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
    nowMillis: Long,
    lastFetchedAtMillis: Long,
    distanceUnit: DistanceUnit,
    isLight: Boolean,
    gpsCoordinatesText: String,
    hasCustomWallpaper: Boolean,
    flowPhase: Float,
    isRefreshing: Boolean,
    isLiveAlertPinned: Boolean,
    hasLocationPermission: Boolean,
    refreshMessage: String?,
    onToggleDistanceUnit: () -> Unit,
    onMaximizeMap: () -> Unit,
    onPinLiveAlert: () -> Unit,
    onDetectGps: () -> Unit,
    onRefresh: () -> Unit,
    onToggleSearch: () -> Unit,
    onOpenLiveMap: () -> Unit
) {
    // Nothing OS monochrome surfaces for Light & Dark
    val cardBg = if (isLight) Color(0xFFFDFDFD) else Color(0xFF0C0C0E)
    val subCardBg = if (isLight) Color(0xFFF4F4F6) else Color(0xFF141418)
    val borderStroke = if (isLight) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.16f)
    val primaryText = if (isLight) Color(0xFF0B0B0D) else Color.White
    val secondaryText = if (isLight) Color(0xFF5A5A64) else Color(0xFF9C9CA8)
    val pillBg = if (isLight) Color(0xFF0B0B0D) else Color(0xFFEAEAEF)
    val pillFg = if (isLight) Color.White else Color(0xFF0B0B0D)

    val outerShape = RoundedCornerShape(28.dp)
    Surface(
        shape = outerShape,
        color = cardBg,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .border(0.9.dp, borderStroke, outerShape)
            .testTag("flight_radar_banner")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Nothing OS Monochrome Header: Flight radar | FLIGHT TRACKING / 01 | ● LIVE
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flight_name_header_card"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Flight radar",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.5).sp
                        ),
                        color = primaryText,
                        maxLines = 1
                    )
                    Text(
                        text = "FLIGHT TRACKING / 01 · ${airport.iata} · $gpsCoordinatesText",
                        style = MaterialTheme.typography.labelSmall.tabular().copy(
                            fontSize = 10.sp,
                            letterSpacing = 1.0.sp
                        ),
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = subCardBg,
                        modifier = Modifier.border(0.8.dp, borderStroke, RoundedCornerShape(percent = 50))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isRefreshing -> secondaryText
                                            totalLiveCount > 0 -> primaryText
                                            else -> secondaryText.copy(alpha = 0.5f)
                                        }
                                    )
                            )
                            Text(
                                text = when {
                                    isRefreshing -> "SYNCING"
                                    totalLiveCount > 0 -> "LIVE"
                                    else -> "OFFLINE"
                                },
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                color = primaryText
                            )
                        }
                    }
                }
            }

            // 2. Clipped, rounded Nothing OS dotted-matrix live radar frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(228.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(0.9.dp, borderStroke, RoundedCornerShape(22.dp))
            ) {
                FlightRouteMapViewport(
                    airport = airport,
                    featured = featured,
                    totalLiveCount = totalLiveCount,
                    isRefreshing = isRefreshing,
                    hasCustomWallpaper = hasCustomWallpaper,
                    distanceUnit = distanceUnit,
                    nowMillis = nowMillis,
                    lastFetchedAtMillis = lastFetchedAtMillis,
                    isFullscreen = false,
                    onMaximize = onMaximizeMap,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // 3. Docked Nothing OS Selected Flight Card (matching mockup)
            if (featured != null) {
                val realProgress = featured.routeProgress()
                val progressFraction = (realProgress?.fraction ?: when (featured.status) {
                    LiveFlightStatus.IN_AIR -> 0.58f
                    LiveFlightStatus.ARRIVED -> 0.96f
                    LiveFlightStatus.SCHEDULED -> 0.16f
                }).coerceIn(0.05f, 1f)
                val originCode = featured.route?.originIata ?: airport.iata
                val destCode = featured.route?.destinationIata ?: "TRACK"
                val times = remember(featured.hex, featured.route, nowMillis, distanceUnit) {
                    featured.computeScheduleTimes(
                        nowMillis = nowMillis,
                        fallbackAirport = airport,
                        distanceUnit = distanceUnit
                    )
                }
                val distanceDisplay = if (realProgress != null) {
                    distanceUnit.formatDistance(realProgress.totalKm)
                } else {
                    distanceUnit.formatDistance(featured.distanceKm)
                }
                val durationDisplay = times.totalDurationLabel
                val altitudeDisplay = featured.altitudeFeet?.let {
                    if (it <= 0) "GND (0 ft)" else "${String.format(Locale.US, "%,d", it)} ft"
                } ?: "Unavailable"
                val speedDisplay = distanceUnit.formatSpeed(featured.groundSpeedKmh)
                val statusTagText = when (featured.status) {
                    LiveFlightStatus.IN_AIR -> "• IN FLIGHT"
                    LiveFlightStatus.ARRIVED -> "• LANDED"
                    LiveFlightStatus.SCHEDULED -> "• SCHEDULED"
                }
                val telemetryHonesty = if (featured.altitudeFeet != null || featured.groundSpeedKmh != null) {
                    if (featured.route != null) "LIVE ADS-B · EST. SCHEDULE" else "LIVE ADS-B · ROUTE PENDING"
                } else {
                    "EST. / TELEMETRY UNAVAILABLE"
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(subCardBg)
                        .border(0.85.dp, borderStroke, RoundedCornerShape(22.dp))
                        .padding(14.dp)
                        .testTag("nothing_selected_flight_card"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header row: SELECTED FLIGHT + airline/flight# & • IN FLIGHT + km/mi toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "SELECTED FLIGHT · ${featured.iataCode}",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = featured.airline,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = cardBg,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .border(0.8.dp, borderStroke, RoundedCornerShape(percent = 50))
                                    .clip(RoundedCornerShape(percent = 50))
                                    .clickable(onClick = onToggleDistanceUnit)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                                    .testTag("hero_distance_unit_toggle")
                            ) {
                                Text(
                                    text = if (distanceUnit == DistanceUnit.KM) "km ⇄ mi" else "mi ⇄ km",
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = primaryText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(percent = 50),
                                color = pillBg
                            ) {
                                Text(
                                    text = statusTagText,
                                    style = MaterialTheme.typography.labelSmall.tabular().copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = pillFg,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    // Prominent ORIGIN ──→ DEST row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = originCode,
                            style = MaterialTheme.typography.headlineSmall.tabular().copy(fontWeight = FontWeight.Bold),
                            color = primaryText
                        )
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LinearProgressIndicator(
                                progress = { progressFraction },
                                color = primaryText,
                                trackColor = borderStroke,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.AirplanemodeActive,
                                contentDescription = null,
                                tint = primaryText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = destCode,
                            style = MaterialTheme.typography.headlineSmall.tabular().copy(fontWeight = FontWeight.Bold),
                            color = primaryText
                        )
                    }

                    HorizontalDivider(color = borderStroke)

                    // 3-Column Metrics Row: DISTANCE | DURATION | ALTITUDE
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DISTANCE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                color = secondaryText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = distanceDisplay,
                                style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                color = primaryText,
                                maxLines = 1
                            )
                            Text(
                                text = realProgress?.let { "${distanceUnit.formatDistance(it.remainingKm)} left" }
                                    ?: "${distanceUnit.formatDistance(featured.distanceKm)} away",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 10.sp),
                                color = secondaryText,
                                maxLines = 1
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DURATION",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                color = secondaryText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = durationDisplay,
                                style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                color = primaryText,
                                maxLines = 1
                            )
                            Text(
                                text = "ETA ${times.estimatedArrivalCompact}",
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 10.sp),
                                color = secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                            Text(
                                text = "ALTITUDE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    letterSpacing = 1.1.sp
                                ),
                                color = secondaryText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = altitudeDisplay,
                                style = MaterialTheme.typography.titleMedium.tabular().copy(fontWeight = FontWeight.Bold),
                                color = primaryText,
                                maxLines = 1
                            )
                            Text(
                                text = speedDisplay,
                                style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 10.sp),
                                color = secondaryText,
                                maxLines = 1
                            )
                        }
                    }

                    // Bottom Telemetry Honesty & Pin Live strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "$telemetryHonesty · $lastUpdatedText",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.5.sp),
                            color = secondaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                        )
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (isLiveAlertPinned) pillBg else cardBg,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(0.8.dp, borderStroke, RoundedCornerShape(percent = 50))
                                .clip(RoundedCornerShape(percent = 50))
                                .alivePressable(onClick = onPinLiveAlert)
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                                .testTag("pin_live_alert_button")
                        ) {
                            Text(
                                text = if (isLiveAlertPinned) "● Pinned" else "Pin Live",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isLiveAlertPinned) pillFg else primaryText
                            )
                        }
                    }
                }
            }

            // 4. Image-Backed Animated Quick Actions Strip (reusing existing bundled drawable assets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GlobeQuickActionTile(
                    icon = if (hasLocationPermission) Icons.Outlined.MyLocation else Icons.Outlined.GpsFixed,
                    label = "GPS",
                    imageRes = R.drawable.img_hero_jet_dark_1798103775719,
                    isLight = isLight,
                    onClick = onDetectGps,
                    modifier = Modifier.weight(1f)
                )
                GlobeQuickActionTile(
                    icon = Icons.Outlined.Refresh,
                    label = "Refresh",
                    imageRes = R.drawable.img_globe_dark_1798103776431,
                    isLight = isLight,
                    isLoading = isRefreshing,
                    onClick = onRefresh,
                    modifier = Modifier.weight(1f)
                )
                GlobeQuickActionTile(
                    icon = Icons.Outlined.Search,
                    label = "Search",
                    imageRes = R.drawable.img_city_skyline_1798103779564,
                    isLight = isLight,
                    onClick = onToggleSearch,
                    modifier = Modifier.weight(1f)
                )
                GlobeQuickActionTile(
                    icon = Icons.Outlined.Map,
                    label = "Live Map",
                    imageRes = R.drawable.img_aurora_frost_1798103779410,
                    isLight = isLight,
                    onClick = onOpenLiveMap,
                    modifier = Modifier.weight(1f)
                )
            }

            AnimatedVisibility(visible = refreshMessage != null) {
                Text(
                    text = refreshMessage.orEmpty(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = primaryText,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
private fun GlobeQuickActionTile(
    icon: ImageVector,
    label: String,
    imageRes: Int,
    isLight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "quick_action_scale_$label"
    )
    val grayscaleFilter = remember {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
    }
    val shape = RoundedCornerShape(16.dp)
    val borderColor = if (isLight) Color.Black.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.22f)
    val fgColor = if (isLight) Color(0xFF0B0B0D) else Color.White

    Box(
        modifier = modifier
            .scale(scale)
            .minimumInteractiveComponentSize()
            .height(54.dp)
            .clip(shape)
            .border(0.8.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true)
            ) { onClick() }
            .testTag("radar_action_${label.lowercase(Locale.ROOT).replace(' ', '_')}"),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = grayscaleFilter,
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (pressed) 0.42f else if (isLight) 0.18f else 0.28f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isLight) {
                            listOf(
                                Color.White.copy(alpha = 0.72f),
                                Color(0xFFF0F0F4).copy(alpha = 0.86f)
                            )
                        } else {
                            listOf(
                                Color(0xFF141418).copy(alpha = 0.65f),
                                Color(0xFF0A0A0D).copy(alpha = 0.85f)
                            )
                        }
                    )
                )
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = fgColor
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = fgColor,
                    modifier = Modifier.size(17.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = fgColor,
                maxLines = 1
            )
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
                if (isLight) Color(0xFFEEEEF1) else Color(0xFF121216)
            )
            .border(
                width = 0.8.dp,
                color = if (isLight) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.16f),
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
                            if (isLight) Color(0xFF0B0B0D) else Color.White
                        } else Color.Transparent
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true)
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
                        if (isLight) Color.White else Color(0xFF0B0B0D)
                    } else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
