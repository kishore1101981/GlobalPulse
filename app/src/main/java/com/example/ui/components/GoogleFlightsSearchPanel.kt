package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FlightLand
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.R
import com.example.data.remote.AirportMeta
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import com.example.ui.theme.tabular
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class FlightTripType(val label: String, val queryText: String) {
    ROUND_TRIP("Round Trip", "round trip"),
    ONE_WAY("One Way", "one way")
}

private data class FlightSearchSnapshot(
    val tripType: FlightTripType = FlightTripType.ROUND_TRIP,
    val passengers: Int = 1,
    val cabin: FlightCabinClass = FlightCabinClass.ECONOMY,
    val source: AirportMeta? = null,
    val destination: AirportMeta? = null,
    val sourceOverridden: Boolean = false,
    val departure: LocalDate = LocalDate.now().plusDays(1),
    val returning: LocalDate = LocalDate.now().plusDays(6)
)
private object FlightSearchSession {
    var snapshot = FlightSearchSnapshot()
}

enum class FlightCabinClass(val label: String, val queryText: String) {
    ECONOMY("Economy", "economy"),
    PREMIUM_ECONOMY("Premium Economy", "premium economy"),
    BUSINESS("Business", "business class"),
    FIRST("First Class", "first class")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoogleFlightsSearchPanel(
    nearestAirport: AirportMeta,
    liveFlights: List<LiveAircraftFlight>,
    detectedCountryName: String,
    hasLocationPermission: Boolean,
    onRequestLocation: () -> Unit,
    onSelectLiveFlight: (LiveAircraftFlight) -> Unit,
    isLight: Boolean,
    flowPhase: Float,
    modifier: Modifier = Modifier,
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {},
    expanded: Boolean = true,
    onToggleExpand: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val airports = remember { LiveFlightRadarService.knownAirports }

    val savedSearch = remember { FlightSearchSession.snapshot }
    var tripType by remember { mutableStateOf(savedSearch.tripType) }
    var passengerCount by remember { mutableIntStateOf(savedSearch.passengers) }
    var cabinClass by remember { mutableStateOf(savedSearch.cabin) }
    var userOverrodeSource by remember { mutableStateOf(savedSearch.sourceOverridden) }
    var sourceAirport by remember { mutableStateOf(savedSearch.source ?: nearestAirport) }
    var destinationAirport by remember { mutableStateOf(savedSearch.destination) }

    LaunchedEffect(nearestAirport.iata) {
        if (!userOverrodeSource) {
            sourceAirport = nearestAirport
        }
    }

    var departureDate by remember { mutableStateOf(savedSearch.departure) }
    var returnDate by remember { mutableStateOf(savedSearch.returning) }
    androidx.compose.runtime.SideEffect {
        FlightSearchSession.snapshot = FlightSearchSnapshot(
            tripType, passengerCount, cabinClass, sourceAirport, destinationAirport,
            userOverrodeSource, departureDate, returnDate
        )
    }

    var showPassengerMenu by remember { mutableStateOf(false) }
    var showCabinMenu by remember { mutableStateOf(false) }

    var pickingSource by remember { mutableStateOf(false) }
    var pickingDestination by remember { mutableStateOf(false) }
    var pickingDepartureDate by remember { mutableStateOf(false) }
    var pickingReturnDate by remember { mutableStateOf(false) }
    var showPricesAndForecast by remember { mutableStateOf(false) }
    var showInAppResults by remember { mutableStateOf(false) }
    var pendingOpenResultsAfterPick by remember { mutableStateOf(false) }
    var swapTurn by remember { mutableFloatStateOf(0f) }

    val swapRotation by animateFloatAsState(
        targetValue = swapTurn,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "flight_swap_rotation"
    )

    val longDateFmt = remember { DateTimeFormatter.ofPattern("dd MMMM", Locale.ENGLISH) }
    val chartDateFmt = remember { DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH) }
    val isoDateFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }

    val matchingLiveFlights = remember(liveFlights, sourceAirport.iata, destinationAirport?.iata) {
        val dst = destinationAirport
        if (dst == null) {
            liveFlights.filter {
                val r = it.route ?: return@filter false
                r.originIata.equals(sourceAirport.iata, ignoreCase = true) ||
                    r.destinationIata.equals(sourceAirport.iata, ignoreCase = true)
            }.take(5)
        } else {
            liveFlights.filter {
                val r = it.route ?: return@filter false
                (r.originIata.equals(sourceAirport.iata, ignoreCase = true) &&
                    r.destinationIata.equals(dst.iata, ignoreCase = true)) ||
                    (r.originIata.equals(dst.iata, ignoreCase = true) &&
                        r.destinationIata.equals(sourceAirport.iata, ignoreCase = true))
            }
        }
    }

    val routeDistanceKm = remember(sourceAirport.iata, destinationAirport?.iata) {
        destinationAirport?.let { dst ->
            LiveFlightRadarService.haversineKm(
                sourceAirport.lat, sourceAirport.lon, dst.lat, dst.lon
            ).roundToInt()
        }
    }

    val countryAirports = remember(detectedCountryName, airports) {
        val local = airports.filter { it.country.equals(detectedCountryName, ignoreCase = true) }
        val hubs = listOf("SIN", "DXB", "BKK", "LHR", "NRT", "JFK")
        val extras = airports.filter { it.iata in hubs && it !in local }
        (local.take(4) + extras).take(6)
    }

    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val surface = MaterialTheme.colorScheme.surface
    val surfaceContainer = MaterialTheme.colorScheme.surfaceContainerHigh
    val outline = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .livingFluidGlass(
                shape = RoundedCornerShape(26.dp),
                isLight = isLight,
                accent = primary,
                shimmerPhase = flowPhase
            )
            .padding(bottom = if (expanded) 16.dp else 12.dp),
        verticalArrangement = Arrangement.spacedBy(if (expanded) 12.dp else 0.dp)
    ) {
        // Collapsible Section Header matching Airport Details & Food Guide
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable(enabled = onToggleExpand != null) { onToggleExpand?.invoke() }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = primary.copy(alpha = 0.18f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Flight search",
                            tint = primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Flight Search",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (destinationAirport != null) {
                            "${sourceAirport.iata} → ${destinationAirport!!.iata} · ${cabinClass.label}"
                        } else {
                            "Near ${nearestAirport.city} (${nearestAirport.iata}) · Fares & trends"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (onToggleExpand != null) {
                val chevronAngle by animateFloatAsState(
                    targetValue = if (expanded) 180f else 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "flight_search_chevron"
                )
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse flight search" else "Expand flight search",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronAngle)
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Meaningful Aviation Banner Header (replacing abstract silhouette canvas)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                .background(if (isLight) primary.copy(alpha = 0.08f) else Color(0xFF0A0F17))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_flight_search_hero_1798222577363),
                contentDescription = "Commercial jetliner ascending above sunlit clouds",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Black.copy(alpha = 0.10f),
                            0.55f to Color.Black.copy(alpha = 0.28f),
                            1.0f to Color(0xFF070C14).copy(alpha = 0.84f)
                        )
                    )
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF09111E).copy(alpha = 0.72f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .border(0.75.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
            ) {
                Text(
                    text = "Global + Transit Routes",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (destinationAirport != null) {
                        "${sourceAirport.iata} → ${destinationAirport!!.iata}"
                    } else {
                        "FLIGHT SEARCH"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "Near ${nearestAirport.city} (${nearestAirport.iata})",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 2. Round Trip | One Way Segmented Pill Track
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .background(surfaceContainer.copy(alpha = if (isLight) 0.75f else 0.85f))
                    .border(0.75.dp, outline.copy(alpha = 0.7f), RoundedCornerShape(50))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FlightTripType.entries.forEach { option ->
                    val selected = tripType == option
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) surface.copy(alpha = if (isLight) 0.96f else 0.92f)
                                else Color.Transparent
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                tripType = option
                            }
                            .padding(vertical = 8.dp)
                            .testTag("flight_trip_${option.name.lowercase(Locale.ROOT)}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. Stacked FROM & TO Cards with Floating Circular Vertical Swap Button (matching Panel 1)
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StackedAirportCard(
                        caption = "FROM",
                        value = "${sourceAirport.city}, ${sourceAirport.country} [${sourceAirport.iata}]",
                        subLabel = if (!userOverrodeSource) "Auto-detected via GPS" else sourceAirport.name,
                        leadingIcon = Icons.Outlined.FlightTakeoff,
                        isHighlighted = false,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.62f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingSource = true
                        },
                        modifier = Modifier.testTag("flight_source_combobox")
                    )

                    StackedAirportCard(
                        caption = "TO",
                        value = destinationAirport?.let { "${it.city}, ${it.country} [${it.iata}]" } ?: "Where to?",
                        subLabel = destinationAirport?.name ?: "Tap to choose destination & compare fares",
                        leadingIcon = Icons.Outlined.FlightLand,
                        isHighlighted = destinationAirport == null,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.62f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingDestination = true
                        },
                        modifier = Modifier.testTag("flight_destination_combobox")
                    )
                }

                // Floating vertical swap button on the right seam between FROM and TO
                Surface(
                    shape = CircleShape,
                    color = surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 12.dp)
                        .minimumInteractiveComponentSize()
                        .border(1.dp, outline.copy(alpha = 0.9f), CircleShape)
                        .clip(CircleShape)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val dst = destinationAirport
                            if (dst != null) {
                                val prevSrc = sourceAirport
                                sourceAirport = dst
                                destinationAirport = prevSrc
                                userOverrodeSource = true
                                swapTurn += 180f
                            } else {
                                pickingDestination = true
                            }
                        }
                        .testTag("flight_swap_route_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Swap source and destination",
                            tint = primary,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(swapRotation)
                        )
                    }
                }
            }

            // 4. 2x2 Bento Grid: DEPART | RETURN and PASSENGERS | CLASS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BentoSelectorBox(
                    caption = "DEPART",
                    value = departureDate.format(longDateFmt),
                    showChevron = false,
                    outlineColor = outline,
                    containerColor = surfaceContainer.copy(alpha = 0.56f),
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        pickingDepartureDate = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flight_departure_date_button")
                )

                BentoSelectorBox(
                    caption = "RETURN",
                    value = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(longDateFmt) else "One Way",
                    showChevron = false,
                    enabled = tripType == FlightTripType.ROUND_TRIP,
                    outlineColor = outline,
                    containerColor = surfaceContainer.copy(alpha = if (tripType == FlightTripType.ROUND_TRIP) 0.56f else 0.30f),
                    onClick = {
                        if (tripType == FlightTripType.ROUND_TRIP) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            pickingReturnDate = true
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flight_return_date_button")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    BentoSelectorBox(
                        caption = "PASSENGERS",
                        value = if (passengerCount == 1) "1" else "$passengerCount Adults",
                        showChevron = true,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.56f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showPassengerMenu = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flight_passengers_dropdown")
                    )
                    DropdownMenu(
                        expanded = showPassengerMenu,
                        onDismissRequest = { showPassengerMenu = false }
                    ) {
                        (1..9).forEach { count ->
                            DropdownMenuItem(
                                text = { Text(if (count == 1) "1 passenger" else "$count passengers") },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    passengerCount = count
                                    showPassengerMenu = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    BentoSelectorBox(
                        caption = "CLASS",
                        value = cabinClass.label,
                        showChevron = true,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.56f),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showCabinMenu = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flight_cabin_dropdown")
                    )
                    DropdownMenu(
                        expanded = showCabinMenu,
                        onDismissRequest = { showCabinMenu = false }
                    ) {
                        FlightCabinClass.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    cabinClass = option
                                    showCabinMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // 5. SEARCH FLIGHTS CTA + Prices & Trends Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (destinationAirport != null) {
                            showPricesAndForecast = true
                            showInAppResults = true
                        } else {
                            pendingOpenResultsAfterPick = true
                            pickingDestination = true
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .height(48.dp)
                        .testTag("flight_explore_google_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    AutoSizeSingleLineText(
                        text = if (destinationAirport == null) "SEARCH FLIGHTS" else "SEARCH ${sourceAirport.iata} → ${destinationAirport!!.iata}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        ),
                        color = onPrimary,
                        maxFontSize = 13.sp,
                        minFontSize = 9.5.sp
                    )
                }

                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showPricesAndForecast = !showPricesAndForecast
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("flight_toggle_available_button")
                ) {
                    AutoSizeSingleLineText(
                        text = if (showPricesAndForecast) "Hide Trends" else "Prices & Trends",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = primary,
                        maxFontSize = 12.5.sp,
                        minFontSize = 9.5.sp
                    )
                }
            }

            // 5b. Subtle curved node-to-node connector lines branching from destination query
            // into "Convert Currency" & "Translate Locally" cards
            val activeBranchAirport = destinationAirport
            AnimatedVisibility(
                visible = activeBranchAirport != null,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(),
                exit = shrinkVertically() + scaleOut(targetScale = 0.95f) + fadeOut()
            ) {
                activeBranchAirport?.let { dst ->
                    DestinationBranchConnectorCard(
                        queryNodeLabel = "Destination: ${dst.city}, ${dst.country} [${dst.iata}]",
                        countryName = dst.country,
                        cityName = dst.city,
                        onConvertCurrency = onBranchToConvert,
                        onTranslateLocally = onBranchToTranslate,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // 6. PANEL 2: PRICES, 14-DAY FORECAST & AIRLINE OPTIONS
            AnimatedVisibility(
                visible = showPricesAndForecast,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + scaleIn(
                    initialScale = 0.95f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(),
                exit = shrinkVertically(
                    animationSpec = spring(stiffness = Spring.StiffnessMedium)
                ) + scaleOut(targetScale = 0.96f) + fadeOut()
            ) {
                val dst = destinationAirport
                val effectiveDistance = routeDistanceKm ?: 2450
                val isDomestic = dst != null && sourceAirport.country.equals(dst.country, ignoreCase = true)
                val currencyMeta = remember(sourceAirport.country) {
                    currencyForCountry(sourceAirport.country)
                }
                val selectedFareUsd = remember(effectiveDistance, isDomestic, cabinClass, tripType) {
                    estimateFareUsd(
                        distanceKm = effectiveDistance,
                        isDomestic = isDomestic,
                        cabin = cabinClass,
                        tripType = tripType
                    )
                }
                val selectedTotalUsd = (selectedFareUsd * passengerCount).roundToInt()
                val selectedTotalLocal = (selectedFareUsd * passengerCount * currencyMeta.ratePerUsd).roundToInt()

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                        .clip(RoundedCornerShape(18.dp))
                        .background(surfaceContainer.copy(alpha = 0.58f))
                        .border(1.dp, outline.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Route Prices & Trends Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (dst != null) {
                                "${sourceAirport.iata} → ${dst.iata} · PRICES & TRENDS"
                            } else {
                                "${sourceAirport.iata} · PICK DESTINATION FOR FORECAST"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.4.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (dst == null) {
                            TextButton(
                                onClick = { pickingDestination = true },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = "Choose To",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    if (dst != null && routeDistanceKm != null) {
                        // Current Estimated Fare Banner (matching Panel 2 top card)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(surface.copy(alpha = 0.85f))
                                .border(0.75.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "ESTIMATED FARE: ≈ ${formatCurrencyAmount(selectedTotalLocal, currencyMeta.symbol)} ($${formatPlainNumber(selectedTotalUsd)})",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "GUIDE ESTIMATE · ${cabinClass.label.uppercase(Locale.ROOT)} · ~$routeDistanceKm KM",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Economy, Premium Eco, Business, First Class Cost Cards
                        val fareCards = remember(routeDistanceKm, isDomestic, tripType, passengerCount, currencyMeta) {
                            FlightCabinClass.entries.map { cabin ->
                                val perPaxUsd = estimateFareUsd(
                                    distanceKm = routeDistanceKm,
                                    isDomestic = isDomestic,
                                    cabin = cabin,
                                    tripType = tripType
                                )
                                val totalLocal = (perPaxUsd * passengerCount * currencyMeta.ratePerUsd).roundToInt()
                                val perPaxLocal = (perPaxUsd * currencyMeta.ratePerUsd).roundToInt()
                                Triple(cabin, totalLocal, perPaxLocal)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            fareCards.take(2).forEach { (cabin, totalLocal, perPaxLocal) ->
                                CabinFareCard(
                                    cabin = cabin,
                                    totalFormatted = formatCurrencyAmount(totalLocal, currencyMeta.symbol),
                                    perPaxFormatted = if (passengerCount > 1) "${formatCurrencyAmount(perPaxLocal, currencyMeta.symbol)}/pax" else tripType.label,
                                    selected = cabin == cabinClass,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        cabinClass = cabin
                                        showInAppResults = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            fareCards.drop(2).forEach { (cabin, totalLocal, perPaxLocal) ->
                                CabinFareCard(
                                    cabin = cabin,
                                    totalFormatted = formatCurrencyAmount(totalLocal, currencyMeta.symbol),
                                    perPaxFormatted = if (passengerCount > 1) "${formatCurrencyAmount(perPaxLocal, currencyMeta.symbol)}/pax" else tripType.label,
                                    selected = cabin == cabinClass,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        cabinClass = cabin
                                        showInAppResults = true
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Upcoming 14-Day Forecast Dotted Bar Chart (matching Panel 2)
                        val forecastDays = remember(sourceAirport.iata, dst.iata, selectedTotalLocal, departureDate) {
                            build14DayForecast(
                                seedKey = "${sourceAirport.iata}_${dst.iata}_${cabinClass.name}",
                                basePriceLocal = selectedTotalLocal,
                                startDate = departureDate,
                                formatter = chartDateFmt
                            )
                        }
                        val cheapestDay = remember(forecastDays) { forecastDays.minByOrNull { it.priceLocal } ?: forecastDays.first() }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(surface.copy(alpha = 0.85f))
                                .border(0.75.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "UPCOMING 14-DAY FORECAST",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = primary.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        text = "CHEAPEST: ${cheapestDay.dateLabel.uppercase(Locale.ROOT)} · ${formatCurrencyAmount(cheapestDay.priceLocal, currencyMeta.symbol)}",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp
                                        ).tabular(),
                                        color = primary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            FourteenDayForecastChart(
                                days = forecastDays,
                                cheapestDateLabel = cheapestDay.dateLabel,
                                primary = primary,
                                muted = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(112.dp)
                            )
                        }

                        // Sample Airline Schedule & Guide Options (matching Panel 2 bottom cards)
                        val sampleAirlines = remember(sourceAirport.iata, dst.iata, isDomestic, routeDistanceKm, selectedTotalLocal) {
                            buildSampleAirlineOptions(
                                origin = sourceAirport,
                                dest = dst,
                                isDomestic = isDomestic,
                                distanceKm = routeDistanceKm,
                                baseFareLocal = selectedTotalLocal
                            )
                        }
                        sampleAirlines.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(surface.copy(alpha = 0.88f))
                                    .border(0.75.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showInAppResults = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "${option.airline.uppercase(Locale.ROOT)} · ${option.flightCode}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${option.routeText} · ${option.stopLabel} · ${option.durationText}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Guide: ${option.timesText}",
                                        style = MaterialTheme.typography.labelSmall.tabular(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "≈ ${formatCurrencyAmount(option.fareLocal, currencyMeta.symbol)}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold).tabular(),
                                        color = primary
                                    )
                                    Text(
                                        text = "Tap for Live Fare",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    // Live Airborne Matches (when tracked aircraft match this route)
                    if (matchingLiveFlights.isNotEmpty()) {
                        Text(
                            text = "Live Tracked Aircraft on Radar",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        matchingLiveFlights.take(4).forEach { flight ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(surface.copy(alpha = 0.85f))
                                    .clickable { onSelectLiveFlight(flight) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${flight.airline} · ${flight.iataCode}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${flight.route?.codePair ?: flight.phaseDetail} · ${flight.status.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Track flight",
                                    tint = primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            if (dst != null) {
                                showInAppResults = true
                            } else {
                                pendingOpenResultsAfterPick = true
                                pickingDestination = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("flight_open_google_live_fares_button")
                    ) {
                        Text(
                            text = if (dst != null) {
                                "Open In-App Fares ${sourceAirport.iata} → ${dst.iata}"
                            } else {
                                "Explore In-App Fares from ${sourceAirport.city}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // 7. "Flexible? Discover the best flight deals with AI" Google Flights card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(surfaceContainer.copy(alpha = 0.50f))
                    .border(1.dp, outline.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Flexible? Discover the best flight deals with AI",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Explore Google Flights deals from ${sourceAirport.city} and compare flexible dates worldwide.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        openGoogleFlightsDeals(context = context, origin = sourceAirport)
                    },
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("flight_explore_ai_deals_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Explore deals with AI",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            // 8. Quick Departure / Destination chips
            Text(
                text = "Find cheap flights from $detectedCountryName to anywhere",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 2.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                countryAirports.forEach { airport ->
                    val isSelected = airport.iata == sourceAirport.iata
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) primary.copy(alpha = 0.16f) else surfaceContainer.copy(alpha = 0.5f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primary else outline.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (isSelected) {
                                    openGoogleFlights(
                                        context = context,
                                        origin = airport,
                                        destination = null,
                                        departureDate = departureDate.format(isoDateFmt),
                                        returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(isoDateFmt) else null,
                                        tripType = tripType,
                                        passengers = passengerCount,
                                        cabinClass = cabinClass
                                    )
                                } else {
                                    sourceAirport = airport
                                    userOverrodeSource = true
                                    if (destinationAirport?.iata == airport.iata) {
                                        destinationAirport = null
                                    }
                                    showPricesAndForecast = true
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("flight_chip_${airport.iata.lowercase(Locale.ROOT)}")
                    ) {
                        Text(
                            text = airport.city,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
            }
        }
    }

    // Source airport picker dialog
    if (pickingSource) {
        AirportPickerDialog(
            title = "Select departure city",
            airports = airports,
            selectedIata = sourceAirport.iata,
            nearestAirport = nearestAirport,
            hasLocationPermission = hasLocationPermission,
            showUseCurrentLocation = true,
            onUseCurrentLocation = {
                if (!hasLocationPermission) {
                    onRequestLocation()
                }
                sourceAirport = nearestAirport
                userOverrodeSource = false
                pickingSource = false
            },
            onSelect = { chosen ->
                sourceAirport = chosen
                userOverrodeSource = true
                if (destinationAirport?.iata == chosen.iata) {
                    destinationAirport = null
                }
                pickingSource = false
            },
            onDismiss = { pickingSource = false }
        )
    }

    // Destination airport picker dialog
    if (pickingDestination) {
        AirportPickerDialog(
            title = "Where to?",
            airports = airports.filter { it.iata != sourceAirport.iata },
            selectedIata = destinationAirport?.iata,
            nearestAirport = sourceAirport,
            hasLocationPermission = hasLocationPermission,
            showUseCurrentLocation = false,
            onUseCurrentLocation = {},
            onSelect = { chosen ->
                destinationAirport = chosen
                showPricesAndForecast = true
                pickingDestination = false
                if (pendingOpenResultsAfterPick) {
                    pendingOpenResultsAfterPick = false
                    showInAppResults = true
                }
            },
            onDismiss = {
                pendingOpenResultsAfterPick = false
                pickingDestination = false
            }
        )
    }

    // In-App Google-Flights-style Search Results Window
    val activeDest = destinationAirport
    if (showInAppResults && activeDest != null) {
        InAppFlightResultsDialog(
            origin = sourceAirport,
            destination = activeDest,
            departureDate = departureDate,
            returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate else null,
            tripType = tripType,
            passengers = passengerCount,
            cabinClass = cabinClass,
            onDismiss = { showInAppResults = false },
            onBranchToConvert = onBranchToConvert,
            onBranchToTranslate = onBranchToTranslate
        )
    }

    // Departure DatePickerDialog
    if (pickingDepartureDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = departureDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { pickingDepartureDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        departureDate = picked
                        if (returnDate.isBefore(picked)) {
                            returnDate = picked.plusDays(3)
                        }
                    }
                    pickingDepartureDate = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { pickingDepartureDate = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }

    // Return DatePickerDialog
    if (pickingReturnDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = returnDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { pickingReturnDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        returnDate = if (picked.isBefore(departureDate)) departureDate else picked
                    }
                    pickingReturnDate = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { pickingReturnDate = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
private fun StackedAirportCard(
    caption: String,
    value: String,
    subLabel: String,
    leadingIcon: ImageVector,
    isHighlighted: Boolean,
    outlineColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val borderColor = if (isHighlighted) primary else outlineColor
    val borderWidth = if (isHighlighted) 1.5.dp else 1.dp

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 52.dp, top = 11.dp, bottom = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (isHighlighted) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = if (isHighlighted) primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BentoSelectorBox(
    caption: String,
    value: String,
    showChevron: Boolean,
    outlineColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, outlineColor.copy(alpha = if (enabled) 0.9f else 0.45f), RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 0.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (showChevron) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private data class ForecastDayPoint(
    val dateLabel: String,
    val priceLocal: Int
)

private fun build14DayForecast(
    seedKey: String,
    basePriceLocal: Int,
    startDate: LocalDate,
    formatter: DateTimeFormatter
): List<ForecastDayPoint> {
    val hash = seedKey.hashCode()
    return (0 until 14).map { idx ->
        val day = startDate.plusDays(idx.toLong())
        val wave = sin(idx * 0.62 + (hash % 7) * 0.4) * 0.10 + cos(idx * 0.35) * 0.06
        val weekendBump = if (day.dayOfWeek.value >= 5) 0.08 else -0.04
        val factor = (1.0 + wave + weekendBump).coerceIn(0.84, 1.24)
        ForecastDayPoint(
            dateLabel = day.format(formatter),
            priceLocal = (basePriceLocal * factor).roundToInt().coerceAtLeast(1)
        )
    }
}

@Composable
private fun FourteenDayForecastChart(
    days: List<ForecastDayPoint>,
    cheapestDateLabel: String,
    primary: Color,
    muted: Color,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val minPrice = remember(days) { days.minOfOrNull { it.priceLocal } ?: 1 }
    val maxPrice = remember(days) { (days.maxOfOrNull { it.priceLocal } ?: minPrice + 1).coerceAtLeast(minPrice + 1) }

    Canvas(modifier = modifier) {
        if (days.isEmpty()) return@Canvas
        val w = size.width
        val labelZoneH = 18.dp.toPx()
        val chartH = (size.height - labelZoneH).coerceAtLeast(24f)
        val colW = w / days.size
        val barW = (colW * 0.56f).coerceAtLeast(6f)
        val dotGap = 4.dp.toPx()
        val dotH = 3.dp.toPx()

        val trendPoints = mutableListOf<Offset>()

        days.forEachIndexed { idx, day ->
            val norm = ((day.priceLocal - minPrice).toFloat() / (maxPrice - minPrice).toFloat()).coerceIn(0.20f, 1f)
            val colH = (chartH * (0.28f + norm * 0.64f)).coerceAtLeast(12f)
            val isCheapest = day.dateLabel == cheapestDateLabel
            val cx = idx * colW + colW / 2f
            val x = cx - barW / 2f
            val topY = chartH - colH
            trendPoints += Offset(cx, topY)

            val dotColor = if (isCheapest) primary else muted.copy(alpha = 0.48f)
            var y = chartH - dotH
            while (y >= topY) {
                drawRoundRect(
                    color = dotColor,
                    topLeft = Offset(x, y),
                    size = androidx.compose.ui.geometry.Size(barW, dotH),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                y -= (dotH + dotGap * 0.55f)
            }

            if (isCheapest) {
                drawCircle(color = primary, radius = 4.dp.toPx(), center = Offset(cx, topY - 4.dp.toPx()))
            }

            if (idx % 2 == 0) {
                val measured = textMeasurer.measure(
                    day.dateLabel,
                    style = TextStyle(
                        color = if (isCheapest) primary else muted,
                        fontSize = 8.5.sp,
                        fontWeight = if (isCheapest) FontWeight.Bold else FontWeight.Medium
                    )
                )
                drawText(
                    measured,
                    topLeft = Offset(
                        (cx - measured.size.width / 2f).coerceIn(0f, (w - measured.size.width).coerceAtLeast(0f)),
                        chartH + 3.dp.toPx()
                    )
                )
            }
        }

        if (trendPoints.size >= 2) {
            val linePath = Path().apply {
                moveTo(trendPoints.first().x, trendPoints.first().y)
                for (i in 1 until trendPoints.size) {
                    lineTo(trendPoints[i].x, trendPoints[i].y)
                }
            }
            drawPath(
                path = linePath,
                color = muted.copy(alpha = 0.65f),
                style = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
            )
        }
    }
}

private data class SampleAirlineOption(
    val airline: String,
    val flightCode: String,
    val routeText: String,
    val stopLabel: String,
    val durationText: String,
    val timesText: String,
    val fareLocal: Int
)

private fun buildSampleAirlineOptions(
    origin: AirportMeta,
    dest: AirportMeta,
    isDomestic: Boolean,
    distanceKm: Int,
    baseFareLocal: Int
): List<SampleAirlineOption> {
    val estHours = (distanceKm / 780.0 + 0.45)
    val h = estHours.toInt()
    val m = ((estHours - h) * 60).roundToInt()
    val durText = "${h}h ${m}m"

    return if (isDomestic) {
        listOf(
            SampleAirlineOption(
                airline = "Nonstop Express",
                flightCode = "${origin.iata} Direct",
                routeText = "${origin.iata} → ${dest.iata}",
                stopLabel = "Direct",
                durationText = durText,
                timesText = "07:15 AM – 09:40 AM",
                fareLocal = (baseFareLocal * 0.96).roundToInt()
            ),
            SampleAirlineOption(
                airline = "Flagship Carrier",
                flightCode = "${origin.iata} 538",
                routeText = "${origin.iata} → ${dest.iata}",
                stopLabel = "Direct",
                durationText = durText,
                timesText = "01:30 PM – 04:05 PM",
                fareLocal = (baseFareLocal * 1.05).roundToInt()
            )
        )
    } else {
        val transitHub = when {
            dest.country.equals("Indonesia", true) || dest.country.equals("Philippines", true) -> "SIN"
            dest.country.equals("Egypt", true) -> "DXB"
            dest.country.equals("Mexico", true) -> "DFW"
            else -> "DXB"
        }
        listOf(
            SampleAirlineOption(
                airline = "Direct International",
                flightCode = "AI 129",
                routeText = "${origin.iata} → ${dest.iata}",
                stopLabel = "Nonstop",
                durationText = durText,
                timesText = "09:30 AM – 04:35 PM",
                fareLocal = baseFareLocal
            ),
            SampleAirlineOption(
                airline = "Connecting Transit",
                flightCode = "EK 543",
                routeText = "${origin.iata} → $transitHub → ${dest.iata}",
                stopLabel = "1 Stop",
                durationText = "${h + 2}h ${m}m",
                timesText = "08:15 AM – 05:45 PM",
                fareLocal = (baseFareLocal * 1.08).roundToInt()
            ),
            SampleAirlineOption(
                airline = "Overnight Direct",
                flightCode = "SQ 529",
                routeText = "${origin.iata} → ${dest.iata}",
                stopLabel = "Nonstop",
                durationText = durText,
                timesText = "10:45 PM – 06:10 AM",
                fareLocal = (baseFareLocal * 1.14).roundToInt()
            )
        )
    }
}

@Composable
private fun AirportPickerDialog(
    title: String,
    airports: List<AirportMeta>,
    selectedIata: String?,
    nearestAirport: AirportMeta,
    hasLocationPermission: Boolean,
    showUseCurrentLocation: Boolean,
    onUseCurrentLocation: () -> Unit,
    onSelect: (AirportMeta) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    var selectedCountryChip by remember { mutableStateOf<String?>(null) }

    val quickCountryChips = remember(airports) {
        val preferred = listOf("India", "Indonesia", "Philippines", "Egypt", "Mexico", "USA", "UAE", "Singapore", "UK", "Japan")
        val available = airports.map { it.country }.toSet()
        preferred.filter {
            when (it) {
                "UK" -> "United Kingdom" in available
                else -> it in available
            }
        }
    }

    val groupedByCountryState = remember(airports, query, selectedCountryChip) {
        val q = query.trim().lowercase(Locale.ROOT)
        val countryFilter = selectedCountryChip?.let { if (it == "UK") "United Kingdom" else it }
        val filtered = airports.filter { ap ->
            val matchesChip = countryFilter == null || ap.country.equals(countryFilter, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                ap.country.lowercase(Locale.ROOT).contains(q) ||
                ap.state.lowercase(Locale.ROOT).contains(q) ||
                ap.city.lowercase(Locale.ROOT).contains(q) ||
                ap.name.lowercase(Locale.ROOT).contains(q) ||
                ap.iata.lowercase(Locale.ROOT).contains(q)
            matchesChip && matchesQuery
        }.sortedWith(
            compareBy<AirportMeta>(
                { it.country.lowercase(Locale.ROOT) },
                { it.state.lowercase(Locale.ROOT) },
                { it.city.lowercase(Locale.ROOT) }
            )
        )

        filtered.groupBy { ap ->
            if (ap.state.isNotBlank()) "${ap.country} · ${ap.state}" else ap.country
        }.toList()
    }

    AnimatedRightPopupDialog(
        onDismiss = onDismiss
    ) { requestDismiss ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            val isLandscape = maxWidth > maxHeight
            val dialogMaxW = if (isLandscape) 680.dp else 540.dp
            val dialogMaxH = (maxHeight * 0.92f).coerceAtLeast(240.dp)

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .widthIn(max = dialogMaxW)
                    .fillMaxWidth()
                    .heightIn(max = dialogMaxH)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = "Browse by Country or State · ${airports.size} global hubs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = requestDismiss) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close picker"
                            )
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search country, state, city, or IATA (e.g. Indonesia, Cairo, MEX)") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("flight_airport_search_input")
                    )

                    // Country quick chips so users can filter by Country directly
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allSelected = selectedCountryChip == null
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (allSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCountryChip = null
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "All Countries",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (allSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        quickCountryChips.forEach { chip ->
                            val selected = selectedCountryChip == chip
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedCountryChip = if (selected) null else chip
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (showUseCurrentLocation) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                                .clickable(onClick = onUseCurrentLocation)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("flight_use_current_location_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MyLocation,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Use current location · ${nearestAirport.city} (${nearestAirport.iata})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (hasLocationPermission) "Detected via GPS" else "Tap to grant GPS location access",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        groupedByCountryState.forEach { (countryStateHeader, groupAirports) ->
                            item(key = "header_$countryStateHeader") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp, bottom = 4.dp, start = 4.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = countryStateHeader,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.3.sp
                                        ),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            items(groupAirports, key = { it.iata }) { airport ->
                                val isSelected = airport.iata == selectedIata
                                val distKm = LiveFlightRadarService.haversineKm(
                                    nearestAirport.lat, nearestAirport.lon, airport.lat, airport.lon
                                ).roundToInt()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelect(airport)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${airport.city} · ${airport.name}",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (airport.state.isNotBlank()) "${airport.state}, ${airport.country}" else airport.country,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = airport.iata,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (distKm > 5) {
                                            Text(
                                                text = "$distKm km",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun openGoogleFlights(
    context: Context,
    origin: AirportMeta,
    destination: AirportMeta?,
    departureDate: String,
    returnDate: String?,
    tripType: FlightTripType,
    passengers: Int,
    cabinClass: FlightCabinClass
) {
    val query = buildString {
        if (destination != null) {
            append("flights from ${origin.city} (${origin.iata}) to ${destination.city} (${destination.iata})")
        } else {
            append("cheap flights from ${origin.city} (${origin.iata})")
        }
        append(" on $departureDate")
        if (tripType == FlightTripType.ROUND_TRIP && !returnDate.isNullOrBlank()) {
            append(" returning $returnDate")
        } else {
            append(" one way")
        }
        append(" $passengers ${if (passengers == 1) "passenger" else "passengers"} ${cabinClass.queryText}")
    }
    val url = "https://www.google.com/travel/flights?q=${Uri.encode(query)}"
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private fun openGoogleFlightsDeals(context: Context, origin: AirportMeta) {
    val url = "https://www.google.com/travel/flights?q=${Uri.encode("flight deals from ${origin.city} (${origin.iata}) to anywhere")}"
    runCatching {
        context.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private fun currencyForCountry(country: String): FlightCurrencyInfo = flightCurrencyForCountry(country)

private fun estimateFareUsd(
    distanceKm: Int,
    isDomestic: Boolean,
    cabin: FlightCabinClass,
    tripType: FlightTripType
): Double {
    val oneWayEconomy = if (isDomestic) {
        (36.0 + distanceKm * 0.082).coerceIn(45.0, 420.0)
    } else {
        (78.0 + distanceKm * 0.068).coerceIn(110.0, 1450.0)
    }
    val cabinMult = when (cabin) {
        FlightCabinClass.ECONOMY -> 1.0
        FlightCabinClass.PREMIUM_ECONOMY -> 1.65
        FlightCabinClass.BUSINESS -> 3.2
        FlightCabinClass.FIRST -> 5.4
    }
    val tripMult = if (tripType == FlightTripType.ROUND_TRIP) 1.85 else 1.0
    return oneWayEconomy * cabinMult * tripMult
}

private fun formatCurrencyAmount(amount: Int, symbol: String): String {
    val formatted = java.text.NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return "$symbol$formatted"
}

private fun formatPlainNumber(amount: Int): String =
    java.text.NumberFormat.getIntegerInstance(Locale.US).format(amount)

@Composable
private fun CabinFareCard(
    cabin: FlightCabinClass,
    totalFormatted: String,
    perPaxFormatted: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outlineVariant
    val label = cabin.label

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) primary.copy(alpha = 0.14f) else surface.copy(alpha = 0.88f),
        modifier = modifier
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) primary else outline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(18.dp)
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp)
            .testTag("flight_fare_card_${cabin.name.lowercase(Locale.ROOT)}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            // Top row: pill-bordered auto-resizing cabin label + isolated launch icon with zero overlap
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = if (selected) primary.copy(alpha = 0.18f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 6.dp)
                        .border(
                            width = 0.8.dp,
                            color = if (selected) primary.copy(alpha = 0.55f) else outline.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(percent = 50)
                        )
                ) {
                    AutoSizeSingleLineText(
                        text = label,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                            letterSpacing = (-0.1).sp
                        ),
                        color = if (selected) primary else MaterialTheme.colorScheme.onSurface,
                        maxFontSize = 11.5.sp,
                        minFontSize = 7.5.sp,
                        step = 0.5.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                // Dedicated launch icon pill container completely outside the text pill
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(
                            color = if (selected) primary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Check live $label fare",
                        tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                        modifier = Modifier.size(11.dp)
                    )
                }
            }

            // Price row with auto-sizing to handle large fares gracefully
            AutoSizeSingleLineText(
                text = "≈ $totalFormatted",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold
                ).tabular(),
                color = MaterialTheme.colorScheme.onSurface,
                maxFontSize = 14.sp,
                minFontSize = 10.sp,
                step = 0.5.sp
            )

            // Subtitle row (per pax / trip type)
            Text(
                text = perPaxFormatted,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
