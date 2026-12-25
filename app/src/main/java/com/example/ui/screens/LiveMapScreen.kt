package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.remote.AirportMeta
import com.example.data.remote.DistanceUnit
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.data.remote.LiveFlightStatus
import com.example.data.remote.LiveRadarResult
import com.example.data.remote.LiveRadarSession
import com.example.ui.theme.tabular
import com.example.update.FlightLiveAlertNotifier
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Dedicated Live Radar Map tab powered by public Open Map APIs
 * (OpenTopoMap Terrain, Esri World Imagery Satellite, and OpenStreetMap Street).
 */
@Composable
fun LiveMapScreen(
    modifier: Modifier = Modifier,
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val session by LiveRadarSession.state.collectAsStateWithLifecycle()
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    var mapLayer by remember { mutableStateOf(FlightMapLayer.TERRAIN) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var isLivePinned by remember { mutableStateOf(false) }
    var showBranchTools by remember { mutableStateOf(false) }
    var isFullscreenZoom by remember { mutableStateOf(false) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val flights = session.flights
    val nearestAirport = session.nearestAirport

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(2_000L)
        }
    }

    // Auto-load radar if user opened Live Map directly before Flights fetched
    LaunchedEffect(Unit) {
        if (session.flights.isEmpty() && !session.isLoading) {
            LiveRadarSession.update { it.copy(isLoading = true) }
            when (val res = LiveFlightRadarService.fetchLiveTraffic(session.currentLat, session.currentLon, radiusNm = 250)) {
                is LiveRadarResult.Success -> {
                    val timeLabel = Instant.ofEpochMilli(res.fetchedAtMillis)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH))
                    LiveRadarSession.update { snap ->
                        snap.copy(
                            flights = res.flights,
                            featuredCallsign = snap.featuredCallsign ?: res.flights.firstOrNull()?.callsign,
                            lastUpdatedText = timeLabel,
                            lastFetchedAtMillis = res.fetchedAtMillis,
                            isLoading = false
                        )
                    }
                    val enriched = LiveFlightRadarService.enrichRoutes(res.flights, maxLookups = 36)
                    LiveRadarSession.update { it.copy(flights = enriched) }
                }
                is LiveRadarResult.Error -> {
                    statusBanner = res.message
                    LiveRadarSession.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    val filteredFlights = remember(flights, searchQuery) {
        if (searchQuery.isBlank()) flights
        else flights.filter { LiveFlightRadarService.matchesQuery(it, searchQuery) }
    }

    val featured = remember(flights, filteredFlights, session.featuredCallsign) {
        flights.firstOrNull { it.callsign == session.featuredCallsign }
            ?: filteredFlights.firstOrNull()
            ?: flights.firstOrNull()
    }

    fun refreshRadar() {
        scope.launch {
            LiveRadarSession.update { it.copy(isLoading = true) }
            statusBanner = null
            when (val res = LiveFlightRadarService.fetchLiveTraffic(session.currentLat, session.currentLon, radiusNm = 250)) {
                is LiveRadarResult.Success -> {
                    val timeLabel = Instant.ofEpochMilli(res.fetchedAtMillis)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH))
                    LiveRadarSession.update { snap ->
                        snap.copy(
                            flights = res.flights,
                            featuredCallsign = snap.featuredCallsign
                                ?.takeIf { cs -> res.flights.any { it.callsign == cs } }
                                ?: res.flights.firstOrNull()?.callsign,
                            lastUpdatedText = timeLabel,
                            lastFetchedAtMillis = res.fetchedAtMillis,
                            isLoading = false
                        )
                    }
                    val enriched = LiveFlightRadarService.enrichRoutes(res.flights, maxLookups = 40)
                    LiveRadarSession.update { it.copy(flights = enriched) }
                }
                is LiveRadarResult.Error -> {
                    statusBanner = res.message
                    LiveRadarSession.update { it.copy(isLoading = false) }
                }
            }
        }
    }

    fun runSearch() {
        val q = searchQuery.trim()
        if (q.isBlank()) return
        keyboardController?.hide()
        val localMatch = flights.firstOrNull { LiveFlightRadarService.matchesQuery(it, q) }
        if (localMatch != null) {
            LiveRadarSession.selectCallsign(localMatch.callsign)
            statusBanner = "Focused on ${localMatch.iataCode} (${localMatch.airline})"
            return
        }
        // Check if query matches a known airport city or code
        val airportMatch = LiveFlightRadarService.knownAirports.firstOrNull {
            it.iata.equals(q, ignoreCase = true) ||
                it.city.contains(q, ignoreCase = true) ||
                it.name.contains(q, ignoreCase = true)
        }
        scope.launch {
            isSearching = true
            val lat = airportMatch?.lat ?: session.currentLat
            val lon = airportMatch?.lon ?: session.currentLon
            if (airportMatch != null) {
                when (val res = LiveFlightRadarService.fetchLiveTraffic(lat, lon, radiusNm = 200)) {
                    is LiveRadarResult.Success -> {
                        val enriched = LiveFlightRadarService.enrichRoutes(res.flights, maxLookups = 24)
                        LiveRadarSession.update {
                            it.copy(
                                nearestAirport = airportMatch,
                                flights = enriched,
                                featuredCallsign = enriched.firstOrNull()?.callsign,
                                currentLat = lat,
                                currentLon = lon
                            )
                        }
                        statusBanner = "${enriched.size} flights near ${airportMatch.city} (${airportMatch.iata})"
                    }
                    is LiveRadarResult.Error -> statusBanner = res.message
                }
            } else {
                when (val res = LiveFlightRadarService.searchGlobalFlight(q, lat, lon)) {
                    is LiveRadarResult.Success -> {
                        val hit = res.flights.firstOrNull()
                        if (hit != null) {
                            LiveRadarSession.update { snap ->
                                val merged = (listOf(hit) + snap.flights).distinctBy { it.hex }
                                snap.copy(flights = merged, featuredCallsign = hit.callsign)
                            }
                            statusBanner = "Tracking ${hit.iataCode} · ${hit.airline}"
                        } else {
                            statusBanner = "No live aircraft matching \"$q\""
                        }
                    }
                    is LiveRadarResult.Error -> statusBanner = res.message
                }
            }
            isSearching = false
        }
    }

    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outlineVariant

    val onTapAircraft: (LiveAircraftFlight) -> Unit = { tapped ->
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        LiveRadarSession.selectCallsign(tapped.callsign)
        scope.launch {
            if (tapped.route == null) {
                LiveFlightRadarService.fetchRouteForCallsign(tapped.callsign)?.let { route ->
                    LiveRadarSession.update { snap ->
                        snap.copy(
                            flights = snap.flights.map {
                                if (it.hex == tapped.hex) it.copy(route = route) else it
                            }
                        )
                    }
                }
            }
        }
    }

    if (isFullscreenZoom) {
        Dialog(
            onDismissRequest = { isFullscreenZoom = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            BackHandler { isFullscreenZoom = false }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0A1628))
                    .testTag("live_map_fullscreen_dialog")
            ) {
                LiveOpenMapRadarCanvas(
                    airport = nearestAirport,
                    flights = filteredFlights,
                    featured = featured,
                    mapLayer = mapLayer,
                    distanceUnit = session.distanceUnit,
                    nowMillis = nowMillis,
                    lastFetchedAtMillis = session.lastFetchedAtMillis,
                    isFullscreen = true,
                    onSelectFlight = onTapAircraft,
                    onMaximize = {},
                    onMinimize = { isFullscreenZoom = false }
                )

                // Top-left Pill-shaped Back button icon + Top-right Compact Layer Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .displayCutoutPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFF0B1220).copy(alpha = 0.88f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(0.9.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(percent = 50))
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isFullscreenZoom = false
                            }
                            .testTag("live_map_fullscreen_back_button")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back from fullscreen map",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    CompactMapLayerBar(
                        selectedLayer = mapLayer,
                        isLight = false,
                        onSelectLayer = { layer ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mapLayer = layer
                        }
                    )
                }

                // Bottom-center compact featured flight pill in fullscreen mode
                featured?.let { active ->
                    val route = active.route
                    val originCode = route?.originIata ?: nearestAirport.iata
                    val destCode = route?.destinationIata ?: active.phaseDetail.uppercase(Locale.ROOT).take(3)
                    val altText = active.altitudeFeet?.let { if (it <= 0) "GND" else "FL${it / 100}" } ?: "—"
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFF0B1220).copy(alpha = 0.86f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 72.dp, vertical = 12.dp)
                            .border(0.75.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(percent = 50))
                    ) {
                        Text(
                            text = "${active.iataCode} · $originCode → $destCode · $altText",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun HeaderRow() {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "LIVE RADAR MAP",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = statusBanner
                        ?: "${flights.size} live aircraft near ${nearestAirport.city} (${nearestAirport.iata})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    refreshRadar()
                },
                modifier = Modifier.testTag("live_map_refresh_button")
            ) {
                if (session.isLoading || isSearching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Refresh live radar map",
                        tint = primary
                    )
                }
            }
        }
    }

    @Composable
    fun SearchField() {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    "Search flight, airline, airport…",
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            searchQuery = ""
                            statusBanner = null
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                runSearch()
                            },
                            modifier = Modifier.testTag("live_map_search_submit")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Search flight or airport",
                                tint = primary
                            )
                        }
                    }
                }
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Search,
                capitalization = KeyboardCapitalization.Characters
            ),
            keyboardActions = KeyboardActions(onSearch = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                runSearch()
            }),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = primary,
                unfocusedBorderColor = outline.copy(alpha = 0.7f),
                focusedContainerColor = surface.copy(alpha = if (isLight) 0.90f else 0.78f),
                unfocusedContainerColor = surface.copy(alpha = if (isLight) 0.78f else 0.64f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("live_map_search_input")
        )
    }

    @Composable
    fun NearbyAircraftChips() {
        if (filteredFlights.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredFlights.take(12).forEach { flight ->
                    val selected = flight.callsign == featured?.callsign
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) primary else surface.copy(alpha = 0.76f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                1.dp,
                                if (selected) primary else outline.copy(alpha = 0.6f),
                                RoundedCornerShape(50)
                            )
                            .clip(RoundedCornerShape(50))
                            .clickable { onTapAircraft(flight) }
                            .padding(horizontal = 11.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = flight.route?.codePair?.let { "${flight.iataCode} · $it" } ?: flight.iataCode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    @Composable
    fun SelectedFlightSheet() {
        val active = featured ?: return
        val distanceUnit = session.distanceUnit
        val route = active.route
        val originCode = route?.originIata ?: nearestAirport.iata
        val destCode = route?.destinationIata ?: "TRACK"
        val progress = active.routeProgress()
        val progressFraction = (progress?.fraction ?: when (active.status) {
            LiveFlightStatus.IN_AIR -> 0.58f
            LiveFlightStatus.ARRIVED -> 0.96f
            LiveFlightStatus.SCHEDULED -> 0.16f
        }).coerceIn(0.05f, 1f)
        val times = remember(active.hex, active.route, nowMillis, distanceUnit) {
            active.computeScheduleTimes(
                nowMillis = nowMillis,
                fallbackAirport = nearestAirport,
                distanceUnit = distanceUnit
            )
        }
        val altText = active.altitudeFeet?.let { if (it <= 0) "GND (0 ft)" else "%,d ft".format(Locale.US, it) } ?: "Unavailable"
        val speedText = distanceUnit.formatSpeed(active.groundSpeedKmh)
        val distText = progress?.let { distanceUnit.formatDistance(it.totalKm) }
            ?: distanceUnit.formatDistance(active.distanceKm)
        val remainingText = progress?.let { "${distanceUnit.formatDistance(it.remainingKm)} left" }
            ?: "${distanceUnit.formatDistance(active.distanceKm)} away"

        val monoCardBg = if (isLight) Color(0xFFFDFDFD) else Color(0xFF0E0E11)
        val monoBorder = if (isLight) Color.Black.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.18f)
        val monoPrimary = if (isLight) Color(0xFF0B0B0D) else Color.White
        val monoSecondary = if (isLight) Color(0xFF5A5A64) else Color(0xFF9C9CA8)
        val monoPillBg = if (isLight) Color(0xFF0B0B0D) else Color(0xFFEAEAEF)
        val monoPillFg = if (isLight) Color.White else Color(0xFF0B0B0D)
        val grayscaleFilter = remember {
            ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                .clip(RoundedCornerShape(22.dp))
                .background(monoCardBg)
                .border(0.9.dp, monoBorder, RoundedCornerShape(22.dp))
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    showBranchTools = !showBranchTools
                }
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("live_map_selected_flight_sheet"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "${active.iataCode} · ${active.airline}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = monoPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${active.aircraftType} · ${if (route != null) "LIVE ADS-B · EST. ETA" else "LIVE ADS-B"}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = monoSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLight) Color(0xFFF0F0F4) else Color(0xFF1A1A20),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(0.8.dp, monoBorder, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                LiveRadarSession.toggleDistanceUnit()
                            }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                            .testTag("live_map_unit_toggle")
                    ) {
                        Text(
                            text = if (distanceUnit == DistanceUnit.KM) "km ⇄ mi" else "mi ⇄ km",
                            style = MaterialTheme.typography.labelSmall.tabular().copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp
                            ),
                            color = monoPrimary
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLivePinned) monoPillBg else Color.Transparent,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(0.85.dp, monoBorder, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                if (isLivePinned) {
                                    FlightLiveAlertNotifier.dismissFlightLiveAlert(context)
                                    isLivePinned = false
                                } else {
                                    val posted = FlightLiveAlertNotifier.postFlightLiveAlert(
                                        context = context,
                                        originCode = originCode,
                                        destinationCode = destCode,
                                        destinationCity = route?.destinationCity ?: nearestAirport.city,
                                        flightNumber = active.iataCode,
                                        airline = active.airline,
                                        statusLabel = "${active.status.label} · ${active.phaseDetail}",
                                        gateLabel = "$altText · $speedText",
                                        remainingLabel = remainingText,
                                        progressPercent = (progressFraction * 100).roundToInt()
                                    )
                                    isLivePinned = posted
                                }
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("live_map_pin_button")
                    ) {
                        Text(
                            text = if (isLivePinned) "● Pinned" else "Pin Live",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isLivePinned) monoPillFg else monoPrimary
                        )
                    }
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
                    color = monoPrimary
                )
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LinearProgressIndicator(
                        progress = { progressFraction },
                        color = monoPrimary,
                        trackColor = monoBorder,
                        modifier = Modifier
                            .weight(1f)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.AirplanemodeActive,
                        contentDescription = null,
                        tint = monoPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = destCode,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold).tabular(),
                    color = monoPrimary
                )
            }

            HorizontalDivider(color = monoBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("DISTANCE", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp), color = monoSecondary)
                    Text(distText, style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold), color = monoPrimary)
                    Text(remainingText, style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.5.sp), color = monoSecondary, maxLines = 1)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("DURATION", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp), color = monoSecondary)
                    Text(times.totalDurationLabel, style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold), color = monoPrimary)
                    Text("ETA ${times.estimatedArrivalCompact}", style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.5.sp), color = monoSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text("ALT / SPEED", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 1.sp), color = monoSecondary)
                    Text(altText, style = MaterialTheme.typography.labelLarge.tabular().copy(fontWeight = FontWeight.Bold), color = monoPrimary, maxLines = 1)
                    Text(speedText, style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 9.5.sp), color = monoSecondary, maxLines = 1)
                }
            }

            // Monochrome image-backed branch hint bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(0.75.dp, monoBorder, RoundedCornerShape(12.dp))
                    .height(28.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_jet_dark_1798103775719),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = grayscaleFilter,
                    modifier = Modifier.fillMaxSize().alpha(if (isLight) 0.14f else 0.24f)
                )
                Text(
                    text = if (showBranchTools) "Tap to collapse destination tools ▲" else "Tap for currency & local translation tools ▼",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.SemiBold),
                    color = monoPrimary
                )
            }

            val branchCountry = route?.destinationCountry
                ?: LiveFlightRadarService.knownAirports.firstOrNull { it.iata.equals(destCode, true) }?.country
                ?: nearestAirport.country
            val branchCity = route?.destinationCity ?: nearestAirport.city
            AnimatedVisibility(
                visible = showBranchTools,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + scaleIn(initialScale = 0.94f) + fadeIn(),
                exit = shrinkVertically() + scaleOut(targetScale = 0.96f) + fadeOut()
            ) {
                com.example.ui.components.DestinationBranchConnectorCard(
                    queryNodeLabel = "Track ${active.iataCode} → $branchCity ($destCode)",
                    countryName = branchCountry,
                    cityName = branchCity,
                    onConvertCurrency = onBranchToConvert,
                    onTranslateLocally = onBranchToTranslate,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLandscapeCompact = maxWidth > maxHeight && maxHeight < 560.dp

        if (isLandscapeCompact) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Small layer switcher bar cleanly outside the map viewport
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactMapLayerBar(
                            selectedLayer = mapLayer,
                            isLight = isLight,
                            onSelectLayer = { layer ->
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                mapLayer = layer
                            }
                        )
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = surface.copy(alpha = 0.78f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .border(0.75.dp, outline.copy(alpha = 0.6f), RoundedCornerShape(percent = 50))
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    isFullscreenZoom = true
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                                .testTag("live_map_fullscreen_chip")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Fullscreen,
                                    contentDescription = "Fullscreen map",
                                    tint = primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Full View",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                    color = primary
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .border(1.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
                            .testTag("live_map_viewport")
                    ) {
                        LiveOpenMapRadarCanvas(
                            airport = nearestAirport,
                            flights = filteredFlights,
                            featured = featured,
                            mapLayer = mapLayer,
                            distanceUnit = session.distanceUnit,
                            nowMillis = nowMillis,
                            lastFetchedAtMillis = session.lastFetchedAtMillis,
                            isFullscreen = false,
                            onSelectFlight = onTapAircraft,
                            onMaximize = { isFullscreenZoom = true },
                            onMinimize = {}
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeaderRow()
                    SearchField()
                    NearbyAircraftChips()
                    SelectedFlightSheet()
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
                    .padding(top = 4.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeaderRow()
                SearchField()
                NearbyAircraftChips()

                // Compact Layer Switcher Strip OUTSIDE & ABOVE the map viewport
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompactMapLayerBar(
                        selectedLayer = mapLayer,
                        isLight = isLight,
                        onSelectLayer = { layer ->
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            mapLayer = layer
                        }
                    )
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = surface.copy(alpha = if (isLight) 0.85f else 0.65f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(0.75.dp, outline.copy(alpha = 0.6f), RoundedCornerShape(percent = 50))
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                isFullscreenZoom = true
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                            .testTag("live_map_fullscreen_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Fullscreen,
                                contentDescription = "Fullscreen map",
                                tint = primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Full Screen",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                color = primary
                            )
                        }
                    }
                }

                // Clean unobstructed Map Viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(1.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                        .testTag("live_map_viewport")
                ) {
                    LiveOpenMapRadarCanvas(
                        airport = nearestAirport,
                        flights = filteredFlights,
                        featured = featured,
                        mapLayer = mapLayer,
                        distanceUnit = session.distanceUnit,
                        nowMillis = nowMillis,
                        lastFetchedAtMillis = session.lastFetchedAtMillis,
                        isFullscreen = false,
                        onSelectFlight = onTapAircraft,
                        onMaximize = { isFullscreenZoom = true },
                        onMinimize = {}
                    )
                }

                SelectedFlightSheet()
            }
        }
    }
}

@Composable
private fun CompactMapLayerBar(
    selectedLayer: FlightMapLayer,
    isLight: Boolean,
    onSelectLayer: (FlightMapLayer) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(
                if (isLight) Color.White.copy(alpha = 0.88f)
                else Color(0xFF0E1626).copy(alpha = 0.86f)
            )
            .border(
                0.75.dp,
                if (isLight) Color.Black.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.22f),
                RoundedCornerShape(50)
            )
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FlightMapLayer.entries.forEach { layer ->
            val selected = layer == selectedLayer
            Surface(
                shape = RoundedCornerShape(50),
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { onSelectLayer(layer) }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("live_map_layer_${layer.name.lowercase(Locale.ROOT)}")
            ) {
                Text(
                    text = layer.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) MaterialTheme.colorScheme.onPrimary
                    else if (isLight) Color(0xFF1E293B) else Color.White.copy(alpha = 0.86f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun LiveOpenMapRadarCanvas(
    airport: AirportMeta,
    flights: List<LiveAircraftFlight>,
    featured: LiveAircraftFlight?,
    mapLayer: FlightMapLayer,
    distanceUnit: DistanceUnit,
    nowMillis: Long,
    lastFetchedAtMillis: Long,
    isFullscreen: Boolean,
    onSelectFlight: (LiveAircraftFlight) -> Unit,
    onMaximize: () -> Unit,
    onMinimize: () -> Unit
) {
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val textMeasurer = rememberTextMeasurer()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .background(
                when (mapLayer) {
                    FlightMapLayer.SATELLITE -> Color(0xFF0A0A0D)
                    FlightMapLayer.TERRAIN -> Color(0xFF0E0E12)
                    FlightMapLayer.STREET -> Color(0xFF141418)
                }
            )
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }

        val route = featured?.route
        val hasRouteCoords = route != null && route.originLat != null && route.originLon != null &&
            route.destinationLat != null && route.destinationLon != null

        val originLat = if (hasRouteCoords) route!!.originLat!! else airport.lat
        val originLon = if (hasRouteCoords) route!!.originLon!! else airport.lon
        val originLabel = if (hasRouteCoords) route!!.originIata else airport.iata
        val destLat = if (hasRouteCoords) route!!.destinationLat!! else (featured?.latitude ?: airport.lat + 2.0)
        val destLon = if (hasRouteCoords) route!!.destinationLon!! else (featured?.longitude ?: airport.lon + 2.5)
        val destLabel = if (hasRouteCoords) route!!.destinationIata else (featured?.iataCode ?: airport.iata)
        val livePos = remember(featured?.hex, featured?.latitude, featured?.longitude, nowMillis, lastFetchedAtMillis) {
            featured?.interpolatedLatLon(nowMillis, lastFetchedAtMillis)
        }
        val planeLat = livePos?.first ?: featured?.latitude ?: airport.lat
        val planeLon = livePos?.second ?: featured?.longitude ?: airport.lon

        val autoZoom = remember(hasRouteCoords, featured?.hex, originLat, destLat, planeLat, widthPx, heightPx) {
            if (hasRouteCoords) {
                val minLat = minOf(originLat, destLat, planeLat)
                val maxLat = maxOf(originLat, destLat, planeLat)
                val minLon = minOf(originLon, destLon, planeLon)
                val maxLon = maxOf(originLon, destLon, planeLon)
                computeAutoFitZoom(minLat, maxLat, minLon, maxLon, widthPx, heightPx)
            } else {
                6.2f
            }
        }
        val autoCenterLat = if (hasRouteCoords) (originLat + destLat + planeLat) / 3.0 else planeLat
        val autoCenterLon = if (hasRouteCoords) (originLon + destLon + planeLon) / 3.0 else planeLon

        var centerLat by remember(airport.iata) { mutableStateOf(autoCenterLat) }
        var centerLon by remember(airport.iata) { mutableStateOf(autoCenterLon) }
        var zoomFloat by remember(airport.iata) { mutableFloatStateOf(autoZoom) }
        var tileTick by remember { mutableIntStateOf(0) }

        LaunchedEffect(featured?.hex) {
            centerLat = autoCenterLat
            centerLon = autoCenterLon
            zoomFloat = autoZoom
        }

        val latestFlights by rememberUpdatedState(flights)
        val latestOnSelect by rememberUpdatedState(onSelectFlight)
        val latestNowMillis by rememberUpdatedState(nowMillis)
        val latestFetchedMillis by rememberUpdatedState(lastFetchedAtMillis)

        val tileZoom = zoomFloat.roundToInt().coerceIn(2, 14)
        val tileDisplayPx = (256.0 * 2.0.pow((zoomFloat - tileZoom).toDouble())).toFloat()
        val nTiles = 1 shl tileZoom

        val centerWorldX = lonToWorldX(centerLon, zoomFloat.toDouble())
        val centerWorldY = latToWorldY(centerLat, zoomFloat.toDouble())

        val minTx = floor((centerWorldX - widthPx / 2.0) / tileDisplayPx).toInt() - 1
        val maxTx = floor((centerWorldX + widthPx / 2.0) / tileDisplayPx).toInt() + 1
        val minTy = floor((centerWorldY - heightPx / 2.0) / tileDisplayPx).toInt().coerceAtLeast(0)
        val maxTy = floor((centerWorldY + heightPx / 2.0) / tileDisplayPx).toInt().coerceAtMost(nTiles - 1)

        LaunchedEffect(mapLayer, tileZoom, minTx, maxTx, minTy, maxTy) {
            coroutineScope {
                val jobs = buildList {
                    for (ty in minTy..maxTy) {
                        for (tx in minTx..maxTx) {
                            val wrappedTx = ((tx % nTiles) + nTiles) % nTiles
                            add(async {
                                if (SlippyTileCache.loadTile(mapLayer, tileZoom, wrappedTx, ty) != null) {
                                    tileTick++
                                }
                            })
                        }
                    }
                }
                jobs.awaitAll()
            }
        }

        val gcPoints = remember(originLat, originLon, destLat, destLon) {
            sampleGreatCircleLatLngs(originLat, originLon, destLat, destLon, steps = 54)
        }
        val progress = remember(featured, nowMillis) { featured?.routeProgress() }
        val flownFrac = (progress?.fraction ?: 0.5f).coerceIn(0f, 1f)
        val flownCount = max(2, (gcPoints.size * flownFrac).toInt())
        val flownPoints = remember(gcPoints, flownCount) { gcPoints.take(flownCount) }
        val remainingPoints = remember(gcPoints, flownCount) {
            if (flownCount >= gcPoints.size) listOf(gcPoints.last()) else gcPoints.drop(flownCount - 1)
        }

        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
                .pointerInput(Unit) {
                    detectTapGestures { tapOffset ->
                        val cWorldX = lonToWorldX(centerLon, zoomFloat.toDouble())
                        val cWorldY = latToWorldY(centerLat, zoomFloat.toDouble())
                        val nearest = latestFlights.mapNotNull { fl ->
                            val pos = fl.interpolatedLatLon(latestNowMillis, latestFetchedMillis)
                            val fLat = pos?.first ?: fl.latitude ?: return@mapNotNull null
                            val fLon = pos?.second ?: fl.longitude ?: return@mapNotNull null
                            val wx = lonToWorldX(fLon, zoomFloat.toDouble())
                            val wy = latToWorldY(fLat, zoomFloat.toDouble())
                            val sx = widthPx / 2f + (wx - cWorldX).toFloat()
                            val sy = heightPx / 2f + (wy - cWorldY).toFloat()
                            val d = hypot(tapOffset.x - sx, tapOffset.y - sy)
                            if (d <= 54f) fl to d else null
                        }.minByOrNull { it.second }?.first
                        if (nearest != null) {
                            latestOnSelect(nearest)
                        }
                    }
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoomChange, _ ->
                        val nextZoom = (zoomFloat + ln(zoomChange.toDouble()).toFloat() / ln(2f)).coerceIn(2.0f, 14.0f)
                        val curCenterX = lonToWorldX(centerLon, nextZoom.toDouble()) - pan.x
                        val curCenterY = latToWorldY(centerLat, nextZoom.toDouble()) - pan.y
                        val totalWorldPx = 256.0 * 2.0.pow(nextZoom.toDouble())
                        centerLon = worldXToLon(curCenterX, nextZoom.toDouble()).let { lon ->
                            when {
                                lon > 180.0 -> lon - 360.0
                                lon < -180.0 -> lon + 360.0
                                else -> lon
                            }
                        }
                        centerLat = worldYToLat(curCenterY.coerceIn(0.0, totalWorldPx), nextZoom.toDouble())
                        zoomFloat = nextZoom
                    }
                }
        ) {
            @Suppress("UNUSED_VARIABLE")
            val redrawTrigger = tileTick

            fun project(lat: Double, lon: Double): Offset {
                val wx = lonToWorldX(lon, zoomFloat.toDouble())
                val wy = latToWorldY(lat, zoomFloat.toDouble())
                return Offset(
                    x = size.width / 2f + (wx - centerWorldX).toFloat(),
                    y = size.height / 2f + (wy - centerWorldY).toFloat()
                )
            }

            // 1. Open Map Tiles (Terrain / Satellite / Street)
            val drawTilePx = ceil(tileDisplayPx).toInt() + 1
            for (ty in minTy..maxTy) {
                for (tx in minTx..maxTx) {
                    val wrappedTx = ((tx % nTiles) + nTiles) % nTiles
                    val left = (size.width / 2f + tx * tileDisplayPx - centerWorldX).toFloat()
                    val top = (size.height / 2f + ty * tileDisplayPx - centerWorldY).toFloat()
                    val bmp = SlippyTileCache.get("${mapLayer.name}_$tileZoom/$wrappedTx/$ty")
                    if (bmp != null) {
                        drawImage(
                            image = bmp,
                            dstOffset = IntOffset(left.roundToInt(), top.roundToInt()),
                            dstSize = IntSize(drawTilePx, drawTilePx)
                        )
                    } else {
                        drawRect(
                            color = Color(0xFF101218),
                            topLeft = Offset(left, top),
                            size = Size(drawTilePx.toFloat(), drawTilePx.toFloat())
                        )
                    }
                }
            }

            drawRect(color = Color.Black.copy(alpha = 0.20f))

            // 2. Nearby live aircraft silhouettes across open airspace (smooth real-time motion)
            flights.take(45).forEach { fl ->
                if (fl.callsign == featured?.callsign) return@forEach
                val pos = fl.interpolatedLatLon(nowMillis, lastFetchedAtMillis)
                val lat = pos?.first ?: fl.latitude ?: return@forEach
                val lon = pos?.second ?: fl.longitude ?: return@forEach
                val pt = project(lat, lon)
                if (pt.x < -30f || pt.x > size.width + 30f || pt.y < -30f || pt.y > size.height + 30f) return@forEach
                val rot = fl.headingDeg?.toFloat() ?: 0f
                rotate(degrees = rot, pivot = pt) {
                    val s = 6.5.dp.toPx()
                    val jet = Path().apply {
                        moveTo(pt.x, pt.y - s)
                        lineTo(pt.x + s * 0.25f, pt.y - s * 0.2f)
                        lineTo(pt.x + s * 0.95f, pt.y + s * 0.3f)
                        lineTo(pt.x + s * 0.22f, pt.y + s * 0.2f)
                        lineTo(pt.x + s * 0.22f, pt.y + s * 0.78f)
                        lineTo(pt.x + s * 0.45f, pt.y + s)
                        lineTo(pt.x, pt.y + s * 0.85f)
                        lineTo(pt.x - s * 0.45f, pt.y + s)
                        lineTo(pt.x - s * 0.22f, pt.y + s * 0.78f)
                        lineTo(pt.x - s * 0.22f, pt.y + s * 0.2f)
                        lineTo(pt.x - s * 0.95f, pt.y + s * 0.3f)
                        lineTo(pt.x - s * 0.25f, pt.y - s * 0.2f)
                        close()
                    }
                    drawPath(jet, color = Color(0xFF0A0A0D).copy(alpha = 0.78f), style = Stroke(width = 2.dp.toPx()))
                    drawPath(jet, color = Color.White.copy(alpha = 0.86f))
                }
            }

            // 3. Featured flight great-circle path (Monochrome dotted track)
            if (featured != null) {
                val remainOffsets = (remainingPoints.ifEmpty { gcPoints }).map { project(it.latitude, it.longitude) }
                if (remainOffsets.size >= 2) {
                    val remainPath = Path().apply {
                        moveTo(remainOffsets.first().x, remainOffsets.first().y)
                        for (i in 1 until remainOffsets.size) lineTo(remainOffsets[i].x, remainOffsets[i].y)
                    }
                    drawPath(
                        remainPath,
                        color = Color.Black.copy(alpha = 0.48f),
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                    drawPath(
                        remainPath,
                        color = Color.White.copy(alpha = 0.76f),
                        style = Stroke(
                            width = 2.4.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(8f, 10f), 0f)
                        )
                    )
                }
                val flownOffsets = flownPoints.map { project(it.latitude, it.longitude) }
                if (flownOffsets.size >= 2) {
                    val flownPath = Path().apply {
                        moveTo(flownOffsets.first().x, flownOffsets.first().y)
                        for (i in 1 until flownOffsets.size) lineTo(flownOffsets[i].x, flownOffsets[i].y)
                    }
                    drawPath(flownPath, color = Color.Black.copy(alpha = 0.52f), style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(flownPath, color = Color.White, style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round))
                }

                // Origin & Destination airport badges
                drawAirportLabel(textMeasurer, project(originLat, originLon), originLabel, Color.White, Color(0xFF0A0A0C))
                if (hasRouteCoords) {
                    drawAirportLabel(textMeasurer, project(destLat, destLon), destLabel, Color.White, Color(0xFF0A0A0C))
                }

                // Highlighted active aircraft marker + circular contrast badge
                val planePt = project(planeLat, planeLon)
                drawCircle(color = Color.White.copy(alpha = 0.22f), radius = 20.dp.toPx(), center = planePt)
                drawCircle(color = Color.White, radius = 14.dp.toPx(), center = planePt)
                val heading = featured.headingDeg?.toFloat() ?: 0f
                rotate(degrees = heading, pivot = planePt) {
                    val s = 9.dp.toPx()
                    val jet = Path().apply {
                        moveTo(planePt.x, planePt.y - s * 1.1f)
                        lineTo(planePt.x + s * 0.22f, planePt.y - s * 0.32f)
                        lineTo(planePt.x + s * 1.05f, planePt.y + s * 0.24f)
                        lineTo(planePt.x + s * 1.05f, planePt.y + s * 0.48f)
                        lineTo(planePt.x + s * 0.22f, planePt.y + s * 0.24f)
                        lineTo(planePt.x + s * 0.16f, planePt.y + s * 0.72f)
                        lineTo(planePt.x + s * 0.48f, planePt.y + s * 0.96f)
                        lineTo(planePt.x + s * 0.48f, planePt.y + s * 1.12f)
                        lineTo(planePt.x, planePt.y + s * 0.96f)
                        lineTo(planePt.x - s * 0.48f, planePt.y + s * 1.12f)
                        lineTo(planePt.x - s * 0.48f, planePt.y + s * 0.96f)
                        lineTo(planePt.x - s * 0.16f, planePt.y + s * 0.72f)
                        lineTo(planePt.x - s * 0.22f, planePt.y + s * 0.24f)
                        lineTo(planePt.x - s * 1.05f, planePt.y + s * 0.48f)
                        lineTo(planePt.x - s * 1.05f, planePt.y + s * 0.24f)
                        lineTo(planePt.x - s * 0.22f, planePt.y - s * 0.32f)
                        close()
                    }
                    drawPath(jet, color = Color(0xFF0A0A0C))
                }

                val flLabel = featured.altitudeFeet?.let { if (it <= 0) "GND" else "FL${it / 100}" } ?: ""
                val tag = "${featured.iataCode} $flLabel".trim()
                val measured = textMeasurer.measure(
                    tag,
                    style = TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                )
                val boxW = measured.size.width + 10.dp.toPx()
                val boxH = measured.size.height + 4.dp.toPx()
                val bx = (planePt.x + 16.dp.toPx()).coerceIn(6f, (size.width - boxW - 6f).coerceAtLeast(6f))
                val by = (planePt.y - boxH / 2f).coerceIn(6f, (size.height - boxH - 6f).coerceAtLeast(6f))
                drawRoundRect(
                    color = Color(0xFF0A0A0D).copy(alpha = 0.90f),
                    topLeft = Offset(bx, by),
                    size = Size(boxW, boxH),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                )
                drawText(measured, topLeft = Offset(bx + 5.dp.toPx(), by + 2.dp.toPx()))
            }
        }

        // Top-Right (inline only): My Airport Quick Center button
        if (!isFullscreen) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF0E0E12).copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .minimumInteractiveComponentSize()
                    .border(0.75.dp, Color.White.copy(alpha = 0.26f), CircleShape)
                    .clip(CircleShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        centerLat = airport.lat
                        centerLon = airport.lon
                        zoomFloat = 6.5f
                    }
                    .testTag("live_map_my_location_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Outlined.MyLocation,
                        contentDescription = "Center on my airport",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        // Bottom-Left: Explicit scale bar matching active DistanceUnit (never bare "100 km")
        val metersPerPixel = (156543.03392 * cos(Math.toRadians(centerLat))) / 2.0.pow(zoomFloat.toDouble())
        val rawKm = (metersPerPixel * 120.0) / 1000.0
        val scaleKm = when {
            rawKm >= 1200 -> 1000
            rawKm >= 600 -> 500
            rawKm >= 300 -> 250
            rawKm >= 150 -> 100
            rawKm >= 70 -> 50
            rawKm >= 30 -> 25
            else -> 10
        }
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFF0E0E12).copy(alpha = 0.86f),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .then(if (isFullscreen) Modifier.navigationBarsPadding() else Modifier)
                .padding(10.dp)
                .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
        ) {
            Text(
                text = "Scale: ${distanceUnit.formatDistance(scaleKm)}",
                style = MaterialTheme.typography.labelSmall.tabular().copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
            )
        }

        // Bottom-Right: Separate Maximize (inline) or Minimize (fullscreen) + Zoom In + Zoom Out (unused 3rd button removed)
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .then(if (isFullscreen) Modifier.navigationBarsPadding() else Modifier)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!isFullscreen) {
                MapFloatingControl(
                    icon = Icons.Rounded.Fullscreen,
                    contentDescription = "Maximize map",
                    onClick = onMaximize,
                    modifier = Modifier.testTag("live_map_maximize_button")
                )
            } else {
                MapFloatingControl(
                    icon = Icons.Rounded.FullscreenExit,
                    contentDescription = "Minimize map",
                    onClick = onMinimize,
                    modifier = Modifier.testTag("live_map_minimize_button")
                )
            }
            MapFloatingControl(
                icon = Icons.Outlined.Add,
                contentDescription = "Zoom in",
                onClick = { zoomFloat = (zoomFloat + 0.8f).coerceAtMost(14.0f) }
            )
            MapFloatingControl(
                icon = Icons.Outlined.Remove,
                contentDescription = "Zoom out",
                onClick = { zoomFloat = (zoomFloat - 0.8f).coerceAtLeast(2.0f) }
            )
        }
    }
}

@Composable
private fun MapFloatingControl(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0B1220).copy(alpha = 0.86f),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
