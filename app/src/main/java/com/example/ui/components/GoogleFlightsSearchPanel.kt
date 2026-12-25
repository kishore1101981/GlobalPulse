package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.remote.AirportMeta
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightRadarService
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

enum class FlightTripType(val label: String, val queryText: String) {
    ROUND_TRIP("Round trip", "round trip"),
    ONE_WAY("One way", "one way")
}

enum class FlightCabinClass(val label: String, val queryText: String) {
    ECONOMY("Economy", "economy"),
    PREMIUM_ECONOMY("Premium economy", "premium economy"),
    BUSINESS("Business", "business class"),
    FIRST("First", "first class")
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val airports = remember { LiveFlightRadarService.knownAirports }

    var tripType by remember { mutableStateOf(FlightTripType.ROUND_TRIP) }
    var passengerCount by remember { mutableIntStateOf(1) }
    var cabinClass by remember { mutableStateOf(FlightCabinClass.ECONOMY) }

    var userOverrodeSource by remember { mutableStateOf(false) }
    var sourceAirport by remember { mutableStateOf(nearestAirport) }
    var destinationAirport by remember { mutableStateOf<AirportMeta?>(null) }

    LaunchedEffect(nearestAirport.iata) {
        if (!userOverrodeSource) {
            sourceAirport = nearestAirport
        }
    }

    var departureDate by remember { mutableStateOf(LocalDate.now().plusDays(1)) }
    var returnDate by remember { mutableStateOf(LocalDate.now().plusDays(6)) }

    var showTripMenu by remember { mutableStateOf(false) }
    var showPassengerMenu by remember { mutableStateOf(false) }
    var showCabinMenu by remember { mutableStateOf(false) }

    var pickingSource by remember { mutableStateOf(false) }
    var pickingDestination by remember { mutableStateOf(false) }
    var pickingDepartureDate by remember { mutableStateOf(false) }
    var pickingReturnDate by remember { mutableStateOf(false) }
    var showRouteMatches by remember { mutableStateOf(false) }
    var swapTurn by remember { mutableStateOf(0f) }

    val swapRotation by animateFloatAsState(
        targetValue = swapTurn,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "flight_swap_rotation"
    )

    val shortDateFmt = remember { DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH) }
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
            .livingFluidGlass(
                shape = RoundedCornerShape(24.dp),
                isLight = isLight,
                accent = primary,
                shimmerPhase = flowPhase
            )
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Google Flights-inspired scenic header banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        ) {
            ScenicFlightBanner(
                primary = primary,
                surface = surface,
                isLight = isLight,
                modifier = Modifier.fillMaxSize()
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Flights",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Search live fares via Google Flights · Near ${nearestAirport.city} (${nearestAirport.iata})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 2. Trip Type, Passengers, and Cabin Class selector row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    CompactSelectorButton(
                        icon = Icons.Rounded.SwapHoriz,
                        label = tripType.label,
                        onClick = { showTripMenu = true },
                        testTag = "flight_trip_type_dropdown"
                    )
                    DropdownMenu(
                        expanded = showTripMenu,
                        onDismissRequest = { showTripMenu = false }
                    ) {
                        FlightTripType.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    tripType = option
                                    showTripMenu = false
                                }
                            )
                        }
                    }
                }

                Box {
                    CompactSelectorButton(
                        icon = Icons.Outlined.Person,
                        label = "$passengerCount",
                        onClick = { showPassengerMenu = true },
                        testTag = "flight_passengers_dropdown"
                    )
                    DropdownMenu(
                        expanded = showPassengerMenu,
                        onDismissRequest = { showPassengerMenu = false }
                    ) {
                        (1..9).forEach { count ->
                            DropdownMenuItem(
                                text = { Text(if (count == 1) "1 passenger" else "$count passengers") },
                                onClick = {
                                    passengerCount = count
                                    showPassengerMenu = false
                                }
                            )
                        }
                    }
                }

                Box {
                    CompactSelectorButton(
                        icon = null,
                        label = cabinClass.label,
                        onClick = { showCabinMenu = true },
                        testTag = "flight_cabin_dropdown"
                    )
                    DropdownMenu(
                        expanded = showCabinMenu,
                        onDismissRequest = { showCabinMenu = false }
                    ) {
                        FlightCabinClass.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    cabinClass = option
                                    showCabinMenu = false
                                }
                            )
                        }
                    }
                }
            }

            // 3. Side-by-side Source & Destination Combo Boxes with circular Swap button
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AirportComboBox(
                        value = sourceAirport.city,
                        subLabel = sourceAirport.iata,
                        placeholder = "From where?",
                        leadingIcon = Icons.Outlined.RadioButtonUnchecked,
                        isFocusedStyle = false,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.65f),
                        onClick = { pickingSource = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("flight_source_combobox")
                    )

                    AirportComboBox(
                        value = destinationAirport?.city.orEmpty(),
                        subLabel = destinationAirport?.iata,
                        placeholder = "Where to?",
                        leadingIcon = Icons.Outlined.LocationOn,
                        isFocusedStyle = destinationAirport == null,
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.65f),
                        onClick = { pickingDestination = true },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("flight_destination_combobox")
                    )
                }

                // Centered swap icon button overlaying the gap
                Surface(
                    shape = CircleShape,
                    color = surface,
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .border(1.dp, outline, CircleShape)
                        .clip(CircleShape)
                        .clickable {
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
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = "Swap source and destination",
                            tint = primary,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(swapRotation)
                        )
                    }
                }
            }

            // 4. Departure & Return Date Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DateBoxField(
                    label = "Departure",
                    value = departureDate.format(shortDateFmt),
                    onClick = { pickingDepartureDate = true },
                    outlineColor = outline,
                    containerColor = surfaceContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("flight_departure_date_button")
                )

                if (tripType == FlightTripType.ROUND_TRIP) {
                    DateBoxField(
                        label = "Return",
                        value = returnDate.format(shortDateFmt),
                        onClick = { pickingReturnDate = true },
                        outlineColor = outline,
                        containerColor = surfaceContainer.copy(alpha = 0.55f),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("flight_return_date_button")
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = surfaceContainer.copy(alpha = 0.30f),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .border(1.dp, outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    ) {
                        Box(
                            contentAlignment = Alignment.CenterStart,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Text(
                                text = "One way trip",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 5. Centered Google Flights Explore / Search pill CTA
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        showRouteMatches = true
                        openGoogleFlights(
                            context = context,
                            origin = sourceAirport,
                            destination = destinationAirport,
                            departureDate = departureDate.format(isoDateFmt),
                            returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(isoDateFmt) else null,
                            tripType = tripType,
                            passengers = passengerCount,
                            cabinClass = cabinClass
                        )
                    },
                    shape = RoundedCornerShape(28.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = primary,
                        contentColor = onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("flight_explore_google_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (destinationAirport == null) "Explore" else "Search flights",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                    )
                }

                Spacer(Modifier.width(8.dp))

                OutlinedButton(
                    onClick = { showRouteMatches = !showRouteMatches },
                    shape = RoundedCornerShape(28.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("flight_toggle_available_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Flight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (showRouteMatches) "Hide live" else "Live (${matchingLiveFlights.size})",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
            }

            // 6. Expandable In-App Available Flights Matching Selected Route
            AnimatedVisibility(visible = showRouteMatches) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(surfaceContainer.copy(alpha = 0.55f))
                        .border(1.dp, outline.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val dst = destinationAirport
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (dst != null) {
                                    "${sourceAirport.iata} → ${dst.iata} · Estimated Fares & Live Flights"
                                } else {
                                    "Live flights near ${sourceAirport.city} (${sourceAirport.iata})"
                                },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (routeDistanceKm != null) {
                                val estHours = (routeDistanceKm / 780.0 + 0.45)
                                val h = estHours.toInt()
                                val m = ((estHours - h) * 60).roundToInt()
                                Text(
                                    text = "Direct distance ~$routeDistanceKm km · Est. flight ${h}h ${m}m · ${tripType.label} · $passengerCount pax",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Cabin-class estimated cost comparison grid (Economy, Premium Economy, Business, First)
                    if (dst != null && routeDistanceKm != null) {
                        val isDomestic = sourceAirport.country.equals(dst.country, ignoreCase = true)
                        val currencyMeta = remember(sourceAirport.country) {
                            currencyForCountry(sourceAirport.country)
                        }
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

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                            cabinClass = cabin
                                            openGoogleFlights(
                                                context = context,
                                                origin = sourceAirport,
                                                destination = dst,
                                                departureDate = departureDate.format(isoDateFmt),
                                                returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(isoDateFmt) else null,
                                                tripType = tripType,
                                                passengers = passengerCount,
                                                cabinClass = cabin
                                            )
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
                                            cabinClass = cabin
                                            openGoogleFlights(
                                                context = context,
                                                origin = sourceAirport,
                                                destination = dst,
                                                departureDate = departureDate.format(isoDateFmt),
                                                returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(isoDateFmt) else null,
                                                tripType = tripType,
                                                passengers = passengerCount,
                                                cabinClass = cabin
                                            )
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Text(
                                text = "Guide estimates from route distance · Tap any class for live Google Flights price",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (matchingLiveFlights.isEmpty()) {
                        Text(
                            text = if (dst != null) {
                                "No aircraft currently tracked airborne on ${sourceAirport.iata} → ${dst.iata} nearby. Tap any class above or below for live schedules & fares."
                            } else {
                                "Tap 'Where to?' to pick a destination and compare Economy, Business & First Class fares."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        matchingLiveFlights.take(5).forEach { flight ->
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
                            openGoogleFlights(
                                context = context,
                                origin = sourceAirport,
                                destination = destinationAirport,
                                departureDate = departureDate.format(isoDateFmt),
                                returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate.format(isoDateFmt) else null,
                                tripType = tripType,
                                passengers = passengerCount,
                                cabinClass = cabinClass
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("flight_open_google_live_fares_button")
                    ) {
                        Text(
                            text = if (dst != null) {
                                "View live fares ${sourceAirport.iata} → ${dst.iata} on Google Flights"
                            } else {
                                "Explore fares from ${sourceAirport.city} on Google Flights"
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

            // 8. Quick Departure / Destination chips ("Find cheap flights from <Country> to anywhere")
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
                                    showRouteMatches = true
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
                showRouteMatches = true
                pickingDestination = false
            },
            onDismiss = { pickingDestination = false }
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
private fun ScenicFlightBanner(
    primary: Color,
    surface: Color,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    primary.copy(alpha = if (isLight) 0.14f else 0.22f),
                    surface.copy(alpha = 0f)
                )
            )
        )

        // Distant mountain ridge
        val backRidge = Path().apply {
            moveTo(0f, h * 0.72f)
            lineTo(w * 0.18f, h * 0.34f)
            lineTo(w * 0.38f, h * 0.62f)
            lineTo(w * 0.62f, h * 0.24f)
            lineTo(w * 0.84f, h * 0.56f)
            lineTo(w, h * 0.30f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backRidge, color = primary.copy(alpha = if (isLight) 0.10f else 0.16f))

        // Foreground ridge
        val frontRidge = Path().apply {
            moveTo(0f, h * 0.84f)
            lineTo(w * 0.28f, h * 0.56f)
            lineTo(w * 0.52f, h * 0.78f)
            lineTo(w * 0.76f, h * 0.52f)
            lineTo(w, h * 0.74f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontRidge, color = primary.copy(alpha = if (isLight) 0.08f else 0.12f))

        // Tiny airplane silhouette & arc trail
        val arcPath = Path().apply {
            moveTo(w * 0.18f, h * 0.30f)
            quadraticTo(w * 0.45f, h * 0.04f, w * 0.72f, h * 0.26f)
        }
        drawPath(
            path = arcPath,
            color = primary.copy(alpha = 0.26f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
        )
        drawCircle(
            color = primary.copy(alpha = 0.65f),
            radius = 4f,
            center = Offset(w * 0.72f, h * 0.26f)
        )
    }
}

@Composable
private fun CompactSelectorButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector?,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Icon(
            imageVector = Icons.Rounded.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun AirportComboBox(
    value: String,
    subLabel: String?,
    placeholder: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    isFocusedStyle: Boolean,
    outlineColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isFocusedStyle) MaterialTheme.colorScheme.primary else outlineColor
    val borderWidth = if (isFocusedStyle) 1.5.dp else 1.dp
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = modifier
            .height(56.dp)
            .border(borderWidth, borderColor, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = if (isFocusedStyle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (value.isBlank()) FontWeight.Normal else FontWeight.SemiBold
                    ),
                    color = if (value.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subLabel.isNullOrBlank()) {
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DateBoxField(
    label: String,
    value: String,
    onClick: () -> Unit,
    outlineColor: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        modifier = modifier
            .height(52.dp)
            .border(1.dp, outlineColor, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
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
    var query by remember { mutableStateOf("") }
    val filtered = remember(airports, query) {
        val q = query.trim().lowercase(Locale.ROOT)
        if (q.isEmpty()) airports
        else airports.filter {
            it.city.lowercase(Locale.ROOT).contains(q) ||
                it.iata.lowercase(Locale.ROOT).contains(q) ||
                it.name.lowercase(Locale.ROOT).contains(q) ||
                it.country.lowercase(Locale.ROOT).contains(q)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .heightIn(max = 560.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close picker"
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search city, airport, or code (e.g. SIN, Delhi)") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flight_airport_search_input")
                )

                if (showUseCurrentLocation) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                            .clickable(onClick = onUseCurrentLocation)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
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
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(filtered, key = { it.iata }) { airport ->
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
                                .clickable { onSelect(airport) }
                                .padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${airport.city}, ${airport.country}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = airport.name,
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

private data class CurrencyMeta(
    val symbol: String,
    val ratePerUsd: Double
)

private fun currencyForCountry(country: String): CurrencyMeta = when (country.lowercase(Locale.ROOT)) {
    "india" -> CurrencyMeta("₹", 84.5)
    "singapore" -> CurrencyMeta("S$", 1.34)
    "malaysia" -> CurrencyMeta("RM ", 4.45)
    "thailand" -> CurrencyMeta("฿", 34.5)
    "uae" -> CurrencyMeta("AED ", 3.67)
    "qatar" -> CurrencyMeta("QAR ", 3.64)
    "sri lanka" -> CurrencyMeta("LKR ", 295.0)
    "united kingdom" -> CurrencyMeta("£", 0.79)
    "france", "germany" -> CurrencyMeta("€", 0.92)
    "japan" -> CurrencyMeta("¥", 154.0)
    "hong kong" -> CurrencyMeta("HK$", 7.78)
    "australia" -> CurrencyMeta("A$", 1.54)
    else -> CurrencyMeta("$", 1.0)
}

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
    val label = when (cabin) {
        FlightCabinClass.ECONOMY -> "Economy"
        FlightCabinClass.PREMIUM_ECONOMY -> "Premium Eco"
        FlightCabinClass.BUSINESS -> "Business"
        FlightCabinClass.FIRST -> "First Class"
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) primary.copy(alpha = 0.14f) else surface.copy(alpha = 0.88f),
        modifier = modifier
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) primary else outline.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp)
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("flight_fare_card_${cabin.name.lowercase(Locale.ROOT)}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                    ),
                    color = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = "Check live $label fare",
                    tint = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(12.dp)
                )
            }
            Text(
                text = "≈ $totalFormatted",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = perPaxFormatted,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

