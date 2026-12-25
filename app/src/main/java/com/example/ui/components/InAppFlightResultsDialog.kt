package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ConnectingAirports
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AirportMeta
import com.example.data.remote.LiveFlightRadarService
import com.example.ui.theme.tabular
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class ResultsSortMode(val label: String) {
    TOP("Top flights"),
    CHEAPEST("Cheapest"),
    FASTEST("Fastest")
}

private enum class ResultsStopFilter(val label: String) {
    ALL("All"),
    NONSTOP("Nonstop"),
    ONE_STOP("1 Stop Transit"),
    LOW_EMISSIONS("Low CO2e")
}

private data class CarrierSpec(
    val name: String,
    val iata: String,
    val badgeBg: Color,
    val badgeText: Color,
    val baseFactor: Double,
    val emissionsDeltaPct: Int,
    val hubIata: String?,
    val hubCity: String?
)

data class FlightLegSummary(
    val flightNumber: String,
    val airline: String,
    val fromIata: String,
    val toIata: String,
    val departTime: String,
    val arriveTime: String,
    val durationText: String,
    val aircraft: String
)

data class InAppFlightItinerary(
    val id: String,
    val airline: String,
    val airlineSummary: String,
    val carrierCode: String,
    val badgeBg: Color,
    val badgeText: Color,
    val departTime: String,
    val arriveTime: String,
    val originIata: String,
    val destIata: String,
    val isNonstop: Boolean,
    val stopSummary: String,
    val durationMinutes: Int,
    val durationLabel: String,
    val emissionsDeltaPct: Int,
    val priceLocal: Int,
    val currencySymbol: String,
    val tripLabel: String,
    val ecoTreesAbsorbed: Int?,
    val transitHubIata: String?,
    val transitLayoverText: String?,
    val legs: List<FlightLegSummary>
)

/**
 * Built-in Google-Flights-style window rendered completely inside WorldPulse:
 * - Price advisory card ("Prices are unlikely to drop below ...", "Prices are currently low/typical/high")
 * - Filter chips (All / Nonstop / 1 Stop Transit / Low CO2e) + Sort toggle
 * - Ranked "Top departing flights" cards with Nonstop + 1-stop transit connections,
 *   carrier badges, CO2e tree savings callout, and expandable leg/layover timelines.
 */
@Composable
fun InAppFlightResultsDialog(
    origin: AirportMeta,
    destination: AirportMeta,
    departureDate: LocalDate,
    returnDate: LocalDate?,
    tripType: FlightTripType,
    passengers: Int,
    cabinClass: FlightCabinClass,
    onDismiss: () -> Unit,
    onBranchToConvert: (String) -> Unit = {},
    onBranchToTranslate: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isoFmt = remember { DateTimeFormatter.ISO_LOCAL_DATE }
    val shortDateFmt = remember { DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH) }

    val distanceKm = remember(origin.iata, destination.iata) {
        LiveFlightRadarService.haversineKm(origin.lat, origin.lon, destination.lat, destination.lon).roundToInt()
            .coerceAtLeast(180)
    }
    val isDomestic = remember(origin.country, destination.country) {
        origin.country.equals(destination.country, ignoreCase = true)
    }
    val currencyMeta = remember(origin.country) { flightCurrencyForCountry(origin.country) }

    val itineraries = remember(origin.iata, destination.iata, distanceKm, isDomestic, cabinClass, tripType, passengers) {
        buildRealisticItineraries(
            origin = origin,
            dest = destination,
            distanceKm = distanceKm,
            isDomestic = isDomestic,
            cabin = cabinClass,
            tripType = tripType,
            passengers = passengers,
            currencySymbol = currencyMeta.symbol,
            ratePerUsd = currencyMeta.ratePerUsd
        )
    }

    val lowestPrice = remember(itineraries) { itineraries.minOfOrNull { it.priceLocal } ?: 0 }
    val highestPrice = remember(itineraries) { itineraries.maxOfOrNull { it.priceLocal } ?: lowestPrice }
    val typicalFloor = remember(lowestPrice) { (lowestPrice * 0.96).roundToInt() }
    val typicalCeil = remember(lowestPrice) { (lowestPrice * 1.38).roundToInt() }
    val priceTier = remember(origin.iata, destination.iata, departureDate) {
        when (abs((origin.iata + destination.iata + departureDate.dayOfYear).hashCode()) % 3) {
            0 -> "low"
            1 -> "typical"
            else -> "high"
        }
    }

    var sortMode by remember { mutableStateOf(ResultsSortMode.TOP) }
    var stopFilter by remember { mutableStateOf(ResultsStopFilter.ALL) }
    var expandedFlightId by remember { mutableStateOf<String?>(null) }
    var showPriceBreakdown by remember { mutableStateOf(false) }
    var selectedSectionTab by remember { mutableIntStateOf(0) } // 0 = Flights, 1 = Prices & Stops

    val visibleFlights = remember(itineraries, sortMode, stopFilter) {
        val base = when (stopFilter) {
            ResultsStopFilter.ALL -> itineraries
            ResultsStopFilter.NONSTOP -> itineraries.filter { it.isNonstop }
            ResultsStopFilter.ONE_STOP -> itineraries.filter { !it.isNonstop }
            ResultsStopFilter.LOW_EMISSIONS -> itineraries.filter { it.emissionsDeltaPct <= 0 }
        }
        when (sortMode) {
            ResultsSortMode.TOP -> base
            ResultsSortMode.CHEAPEST -> base.sortedBy { it.priceLocal }
            ResultsSortMode.FASTEST -> base.sortedBy { it.durationMinutes }
        }
    }

    AnimatedRightPopupDialog(
        onDismiss = onDismiss,
        fullScreen = true
    ) { requestDismiss ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background.copy(alpha = 0.97f))
                .statusBarsPadding()
        ) {
            val isLandscape = maxWidth > maxHeight
            val containerMaxWidth = if (isLandscape) 920.dp else 620.dp

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = containerMaxWidth)
                        .fillMaxSize()
                        .testTag("in_app_flight_results_window")
                ) {
                    // Top header bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        requestDismiss()
                                    }
                                    .testTag("flight_results_back_button")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = "Back to Flight Search",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${origin.city} (${origin.iata}) → ${destination.city} (${destination.iata})",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val dateSpan = if (tripType == FlightTripType.ROUND_TRIP && returnDate != null) {
                                    "${departureDate.format(shortDateFmt)} – ${returnDate.format(shortDateFmt)}"
                                } else {
                                    departureDate.format(shortDateFmt)
                                }
                                Text(
                                    text = "$dateSpan · $passengers ${if (passengers == 1) "Adult" else "Adults"} · ${cabinClass.label} · ~$distanceKm km",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Top Google-style underline tabs (Flights | Transit & Price Guide)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(22.dp)
                    ) {
                        listOf("Flights (${visibleFlights.size})", "Route & Transit Guide").forEachIndexed { idx, label ->
                            val selected = selectedSectionTab == idx
                            Column(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        selectedSectionTab = idx
                                    }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (selected) 72.dp else 0.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (selectedSectionTab == 1) {
                            item(key = "route_transit_guide") {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isDomestic) "Domestic Corridor Overview" else "International & Transit Corridor",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${origin.name} (${origin.state.ifBlank { origin.country }}) → ${destination.name} (${destination.state.ifBlank { destination.country }})",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        val transitStops = itineraries.mapNotNull { it.transitHubIata }.distinct()
                                        if (transitStops.isNotEmpty()) {
                                            Text(
                                                text = "Common connecting hubs: ${transitStops.joinToString(" · ")}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = "Estimated range: ${formatMoney(lowestPrice, currencyMeta.symbol)} – ${formatMoney(highestPrice, currencyMeta.symbol)} (${tripType.label.lowercase()})",
                                            style = MaterialTheme.typography.bodySmall.tabular(),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        DestinationBranchConnectorCard(
                                            queryNodeLabel = "Trip Tools: ${destination.city}, ${destination.country}",
                                            countryName = destination.country,
                                            cityName = destination.city,
                                            onConvertCurrency = {
                                                requestDismiss()
                                                onBranchToConvert(it)
                                            },
                                            onTranslateLocally = {
                                                requestDismiss()
                                                onBranchToTranslate(it)
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            // 1. Price Forecast Card ("Prices are unlikely to drop below ..." + "Prices are currently low/typical/high")
                            item(key = "price_advisory_card") {
                                val tierColor = when (priceTier) {
                                    "low" -> Color(0xFF34C759)
                                    "typical" -> Color(0xFFFACC15)
                                    else -> Color(0xFFFF7A59)
                                }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.80f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .animateContentSize(
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioLowBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showPriceBreakdown = !showPriceBreakdown
                                        }
                                        .testTag("flight_price_advisory_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Text(
                                                    text = when (priceTier) {
                                                        "low" -> "Prices are unlikely to drop below ${formatMoney(lowestPrice, currencyMeta.symbol)}"
                                                        "typical" -> "Typical fares hover around ${formatMoney((lowestPrice * 1.12).roundToInt(), currencyMeta.symbol)}"
                                                        else -> "Fares are trending upward above ${formatMoney(lowestPrice, currencyMeta.symbol)}"
                                                    },
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            Icon(
                                                imageVector = if (showPriceBreakdown) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                                contentDescription = "Toggle price insight",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            PriceStatusGauge(
                                                tier = priceTier,
                                                dotColor = tierColor,
                                                modifier = Modifier.size(width = 30.dp, height = 10.dp)
                                            )
                                            Text(
                                                text = "Prices are currently $priceTier",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        AnimatedVisibility(visible = showPriceBreakdown) {
                                            Text(
                                                text = "The least expensive ${if (isDomestic) "domestic" else "international"} fares for ${origin.iata}–${destination.iata} usually range between ${formatMoney(typicalFloor, currencyMeta.symbol)} and ${formatMoney(typicalCeil, currencyMeta.symbol)} for ${cabinClass.label}. Including 1-stop transit connections can unlock more schedule times.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. Filter chips (All / Nonstop / 1 Stop Transit / Low CO2e)
                            item(key = "stop_filter_row") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ResultsStopFilter.entries.forEach { filter ->
                                        val selected = stopFilter == filter
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .border(
                                                    1.dp,
                                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                                                    RoundedCornerShape(50)
                                                )
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    stopFilter = filter
                                                }
                                                .padding(horizontal = 12.dp, vertical = 7.dp)
                                        ) {
                                            Text(
                                                text = filter.label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }

                            // 3. Top departing flights header + sort control
                            item(key = "top_departing_header") {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Top departing flights",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "Ranked based on price and convenience",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Icon(
                                                imageVector = Icons.Outlined.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Transparent,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                sortMode = when (sortMode) {
                                                    ResultsSortMode.TOP -> ResultsSortMode.CHEAPEST
                                                    ResultsSortMode.CHEAPEST -> ResultsSortMode.FASTEST
                                                    ResultsSortMode.FASTEST -> ResultsSortMode.TOP
                                                }
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = sortMode.label,
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Icon(
                                                imageVector = Icons.Rounded.SwapVert,
                                                contentDescription = "Change flight ranking",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 4. Ranked Flight Cards (Nonstop + 1-stop Transit)
                            if (visibleFlights.isEmpty()) {
                                item(key = "no_matching_filter") {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(18.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "No flights match this filter",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                            )
                                            OutlinedButton(onClick = { stopFilter = ResultsStopFilter.ALL }) {
                                                Text("Show All Departing Flights")
                                            }
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(visibleFlights, key = { _, it -> it.id }) { index, flight ->
                                    val isExpanded = expandedFlightId == flight.id
                                    InAppFlightOptionCard(
                                        flight = flight,
                                        isBestEcoRow = index == 0 && flight.ecoTreesAbsorbed != null,
                                        isExpanded = isExpanded,
                                        onToggleExpand = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            expandedFlightId = if (isExpanded) null else flight.id
                                        },
                                        onOpenGoogleExternal = {
                                            openExternalGoogleFlights(
                                                context = context,
                                                origin = origin,
                                                destination = destination,
                                                departureDate = departureDate.format(isoFmt),
                                                returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate?.format(isoFmt) else null,
                                                tripType = tripType,
                                                passengers = passengers,
                                                cabinClass = cabinClass
                                            )
                                        }
                                    )
                                }
                            }

                            // 5. Optional Live Web Check footer button
                            item(key = "external_fare_footer") {
                                OutlinedButton(
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        openExternalGoogleFlights(
                                            context = context,
                                            origin = origin,
                                            destination = destination,
                                            departureDate = departureDate.format(isoFmt),
                                            returnDate = if (tripType == FlightTripType.ROUND_TRIP) returnDate?.format(isoFmt) else null,
                                            tripType = tripType,
                                            passengers = passengers,
                                            cabinClass = cabinClass
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Compare Live Ticketing on Web")
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceStatusGauge(
    tier: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val midY = size.height / 2f
        val barH = 3.5.dp.toPx()
        drawLine(
            color = Color(0xFF34C759).copy(alpha = 0.7f),
            start = Offset(0f, midY),
            end = Offset(size.width * 0.34f, midY),
            strokeWidth = barH,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFFFACC15).copy(alpha = 0.75f),
            start = Offset(size.width * 0.36f, midY),
            end = Offset(size.width * 0.68f, midY),
            strokeWidth = barH
        )
        drawLine(
            color = Color(0xFFFF7A59).copy(alpha = 0.75f),
            start = Offset(size.width * 0.70f, midY),
            end = Offset(size.width, midY),
            strokeWidth = barH,
            cap = StrokeCap.Round
        )
        val dotX = when (tier) {
            "low" -> size.width * 0.18f
            "typical" -> size.width * 0.52f
            else -> size.width * 0.84f
        }
        drawCircle(color = dotColor, radius = 4.2.dp.toPx(), center = Offset(dotX, midY))
    }
}

@Composable
private fun InAppFlightOptionCard(
    flight: InAppFlightItinerary,
    isBestEcoRow: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenGoogleExternal: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val greenAccent = Color(0xFF34C759)
    val greenSurface = Color(0xFF2E5C3A)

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
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.84f))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f), RoundedCornerShape(18.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("in_app_flight_card_${flight.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Times + Price row (matches screenshot layout)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = flight.departTime,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = flight.arriveTime,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold).tabular(),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = if (flight.transitHubIata != null) {
                            "${flight.originIata} → ${flight.transitHubIata} → ${flight.destIata}"
                        } else {
                            "${flight.originIata}                    ${flight.destIata}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.4.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatMoney(flight.priceLocal, flight.currencySymbol),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold).tabular(),
                        color = if (flight.emissionsDeltaPct < 0) greenAccent else primary
                    )
                    Text(
                        text = flight.tripLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Carrier Badge + Nonstop / 1 Stop Transit + CO2e Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = flight.badgeBg,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = flight.carrierCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = flight.badgeText
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${flight.stopSummary} · ${flight.durationLabel}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!flight.isNonstop && flight.transitLayoverText != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                            ) {
                                Text(
                                    text = flight.transitLayoverText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = flight.airlineSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        val isLowEm = flight.emissionsDeltaPct < 0
                        val emText = when {
                            flight.emissionsDeltaPct < 0 -> "${flight.emissionsDeltaPct}% emissions"
                            flight.emissionsDeltaPct == 0 -> "Avg emissions"
                            else -> "+${flight.emissionsDeltaPct}% emissions"
                        }
                        if (isLowEm) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = greenAccent.copy(alpha = 0.22f)
                            ) {
                                Text(
                                    text = emText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.5.sp),
                                    color = Color(0xFF7BE495),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        } else {
                            Text(
                                text = "· $emText",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Expanded Leg & Transit Layover Timeline
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    flight.legs.forEachIndexed { idx, leg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flight,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column {
                                    Text(
                                        text = "${leg.fromIata} ${leg.departTime} → ${leg.toIata} ${leg.arriveTime}",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold).tabular(),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${leg.airline} ${leg.flightNumber} · ${leg.aircraft} · ${leg.durationText}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        if (idx == 0 && flight.legs.size > 1 && flight.transitLayoverText != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ConnectingAirports,
                                    contentDescription = null,
                                    tint = primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Transit Connection · ${flight.transitLayoverText} · Bag transfer included",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onOpenGoogleExternal,
                            shape = RoundedCornerShape(50),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text("Book / Live Web Fare", style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Green Eco Banner footer matching Google Flights screenshot
        if (isBestEcoRow && flight.ecoTreesAbsorbed != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(greenSurface)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Eco,
                    contentDescription = null,
                    tint = Color(0xFFA7F3D0),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Avoids as much CO2e as ${flight.ecoTreesAbsorbed} trees absorb in a day",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color(0xFFECFDF5),
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFFA7F3D0),
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

private fun buildRealisticItineraries(
    origin: AirportMeta,
    dest: AirportMeta,
    distanceKm: Int,
    isDomestic: Boolean,
    cabin: FlightCabinClass,
    tripType: FlightTripType,
    passengers: Int,
    currencySymbol: String,
    ratePerUsd: Double
): List<InAppFlightItinerary> {
    val oneWayEconomyUsd = if (isDomestic) {
        (38.0 + distanceKm * 0.082).coerceIn(48.0, 390.0)
    } else {
        (92.0 + distanceKm * 0.068).coerceIn(135.0, 1480.0)
    }
    val cabinMult = when (cabin) {
        FlightCabinClass.ECONOMY -> 1.0
        FlightCabinClass.PREMIUM_ECONOMY -> 1.65
        FlightCabinClass.BUSINESS -> 3.15
        FlightCabinClass.FIRST -> 5.30
    }
    val tripMult = if (tripType == FlightTripType.ROUND_TRIP) 1.85 else 1.0
    val baseLocal = (oneWayEconomyUsd * cabinMult * tripMult * passengers * ratePerUsd).roundToInt().coerceAtLeast(1)

    val directFlightMinutes = ((distanceKm / 810.0) * 60.0 + 32).roundToInt().coerceAtLeast(55)
    val carriers = selectRegionalCarriers(origin, dest, isDomestic)

    val slotStartMinutes = listOf(15 * 60 + 10, 7 * 60 + 10, 12 * 60 + 40, 18 * 60 + 25, 22 * 60 + 15)
    val aircraftDirect = if (distanceKm > 4500) "Boeing 787-9" else if (distanceKm > 2000) "Airbus A321neo" else "Airbus A320neo"
    val treesSaved = (140 + distanceKm / 14).coerceIn(120, 620)
    val tripLabel = if (tripType == FlightTripType.ROUND_TRIP) "round trip" else "one way"

    return carriers.mapIndexed { index, spec ->
        val isTransit = spec.hubIata != null && spec.hubIata != origin.iata && spec.hubIata != dest.iata
        val layoverMinutes = if (isTransit) (95 + (index * 25) % 85) else 0
        val extraFlightMinutes = if (isTransit) (45 + (distanceKm * 0.012).roundToInt().coerceAtMost(95)) else 0
        val totalMinutes = directFlightMinutes + layoverMinutes + extraFlightMinutes + (if (index == 2) 5 else 0)

        val depMin = slotStartMinutes[index % slotStartMinutes.size]
        val arrTotalMin = depMin + totalMinutes
        val nextDaySuffix = if (arrTotalMin >= 24 * 60) "+1" else ""
        val depStr = formatMinutesClock(depMin)
        val arrStr = "${formatMinutesClock(arrTotalMin)}$nextDaySuffix"

        val priceLocal = (baseLocal * spec.baseFactor).roundToInt().coerceAtLeast(1)
        val durStr = formatDuration(totalMinutes)

        val legs = if (isTransit && spec.hubIata != null) {
            val leg1Mins = ((directFlightMinutes + extraFlightMinutes) * 0.52).roundToInt().coerceAtLeast(50)
            val leg2Mins = (directFlightMinutes + extraFlightMinutes - leg1Mins).coerceAtLeast(50)
            val hubArrMin = depMin + leg1Mins
            val hubDepMin = hubArrMin + layoverMinutes
            listOf(
                FlightLegSummary(
                    flightNumber = "${spec.iata} ${120 + index * 47}",
                    airline = spec.name,
                    fromIata = origin.iata,
                    toIata = spec.hubIata,
                    departTime = depStr,
                    arriveTime = formatMinutesClock(hubArrMin),
                    durationText = formatDuration(leg1Mins),
                    aircraft = if (distanceKm > 3500) "Boeing 777-300ER" else "Airbus A321neo"
                ),
                FlightLegSummary(
                    flightNumber = "${spec.iata} ${310 + index * 53}",
                    airline = spec.name,
                    fromIata = spec.hubIata,
                    toIata = dest.iata,
                    departTime = formatMinutesClock(hubDepMin),
                    arriveTime = arrStr,
                    durationText = formatDuration(leg2Mins),
                    aircraft = aircraftDirect
                )
            )
        } else {
            listOf(
                FlightLegSummary(
                    flightNumber = "${spec.iata} ${204 + index * 61}",
                    airline = spec.name,
                    fromIata = origin.iata,
                    toIata = dest.iata,
                    departTime = depStr,
                    arriveTime = arrStr,
                    durationText = durStr,
                    aircraft = aircraftDirect
                )
            )
        }

        InAppFlightItinerary(
            id = "${origin.iata}_${dest.iata}_${spec.iata}_$index",
            airline = spec.name,
            airlineSummary = spec.name,
            carrierCode = spec.iata,
            badgeBg = spec.badgeBg,
            badgeText = spec.badgeText,
            departTime = depStr,
            arriveTime = arrStr,
            originIata = origin.iata,
            destIata = dest.iata,
            isNonstop = !isTransit,
            stopSummary = if (isTransit) "1 stop" else "Nonstop",
            durationMinutes = totalMinutes,
            durationLabel = durStr,
            emissionsDeltaPct = spec.emissionsDeltaPct,
            priceLocal = priceLocal,
            currencySymbol = currencySymbol,
            tripLabel = tripLabel,
            ecoTreesAbsorbed = if (spec.emissionsDeltaPct < 0) treesSaved else null,
            transitHubIata = if (isTransit) spec.hubIata else null,
            transitLayoverText = if (isTransit && spec.hubIata != null) {
                "${formatDuration(layoverMinutes)} in ${spec.hubCity ?: spec.hubIata} (${spec.hubIata})"
            } else null,
            legs = legs
        )
    }
}

private fun selectRegionalCarriers(
    origin: AirportMeta,
    dest: AirportMeta,
    isDomestic: Boolean
): List<CarrierSpec> {
    val oCountry = origin.country.lowercase(Locale.ROOT)
    val dCountry = dest.country.lowercase(Locale.ROOT)

    return when {
        isDomestic && oCountry == "india" -> listOf(
            CarrierSpec("IndiGo", "6E", Color(0xFF1E3A8A), Color.White, 1.00, -7, null, null),
            CarrierSpec("IndiGo", "6E", Color(0xFF1E3A8A), Color.White, 1.04, -7, null, null),
            CarrierSpec("Akasa Air", "QP", Color(0xFFEA580C), Color.White, 1.06, 0, null, null),
            CarrierSpec("Air India Express", "IX", Color(0xFFDC2626), Color.White, 1.11, +18, null, null),
            CarrierSpec("Air India (1-Stop BOM)", "AI", Color(0xFFB91C1C), Color.White, 1.16, +26, "BOM", "Mumbai")
        )
        oCountry == "indonesia" || dCountry == "indonesia" -> listOf(
            CarrierSpec("Garuda Indonesia", "GA", Color(0xFF0369A1), Color.White, 1.02, -6, null, null),
            CarrierSpec("Singapore Airlines", "SQ", Color(0xFFB45309), Color.White, 1.09, -4, "SIN", "Singapore"),
            CarrierSpec("Batik Air", "ID", Color(0xFF7C3AED), Color.White, 0.97, 0, null, null),
            CarrierSpec("Malaysia Airlines", "MH", Color(0xFF1D4ED8), Color.White, 1.14, +12, "KUL", "Kuala Lumpur"),
            CarrierSpec("Emirates", "EK", Color(0xFF991B1B), Color.White, 1.24, +19, "DXB", "Dubai")
        )
        oCountry == "philippines" || dCountry == "philippines" -> listOf(
            CarrierSpec("Philippine Airlines", "PR", Color(0xFF1E40AF), Color.White, 1.00, -6, null, null),
            CarrierSpec("Cebu Pacific", "5J", Color(0xFFCA8A04), Color.Black, 0.94, 0, null, null),
            CarrierSpec("Singapore Airlines", "SQ", Color(0xFFB45309), Color.White, 1.12, -4, "SIN", "Singapore"),
            CarrierSpec("Cathay Pacific", "CX", Color(0xFF0F766E), Color.White, 1.15, +9, "HKG", "Hong Kong"),
            CarrierSpec("ANA All Nippon", "NH", Color(0xFF0284C7), Color.White, 1.21, +14, "HND", "Tokyo")
        )
        oCountry == "egypt" || dCountry == "egypt" -> listOf(
            CarrierSpec("EgyptAir", "MS", Color(0xFF1D4ED8), Color.White, 1.00, -5, null, null),
            CarrierSpec("Emirates", "EK", Color(0xFF991B1B), Color.White, 1.11, +8, "DXB", "Dubai"),
            CarrierSpec("Qatar Airways", "QR", Color(0xFF6B213A), Color.White, 1.14, +6, "DOH", "Doha"),
            CarrierSpec("Turkish Airlines", "TK", Color(0xFFDC2626), Color.White, 1.07, 0, "IST", "Istanbul"),
            CarrierSpec("Saudia", "SV", Color(0xFF15803D), Color.White, 1.18, +15, "JED", "Jeddah")
        )
        oCountry == "mexico" || dCountry == "mexico" -> listOf(
            CarrierSpec("Aeromexico", "AM", Color(0xFF1E3A8A), Color.White, 1.00, -8, null, null),
            CarrierSpec("Volaris", "Y4", Color(0xFF7E22CE), Color.White, 0.93, 0, null, null),
            CarrierSpec("United Airlines", "UA", Color(0xFF0369A1), Color.White, 1.10, +11, "IAH", "Houston"),
            CarrierSpec("American Airlines", "AA", Color(0xFF334155), Color.White, 1.13, +14, "DFW", "Dallas"),
            CarrierSpec("Delta Air Lines", "DL", Color(0xFF991B1B), Color.White, 1.17, +17, "ATL", "Atlanta")
        )
        isDomestic && oCountry == "usa" -> listOf(
            CarrierSpec("Delta Air Lines", "DL", Color(0xFF991B1B), Color.White, 1.00, -6, null, null),
            CarrierSpec("United Airlines", "UA", Color(0xFF0369A1), Color.White, 1.04, 0, null, null),
            CarrierSpec("Southwest Airlines", "WN", Color(0xFF1D4ED8), Color.White, 0.98, +4, null, null),
            CarrierSpec("American Airlines", "AA", Color(0xFF334155), Color.White, 1.09, +12, "DFW", "Dallas")
        )
        else -> listOf(
            CarrierSpec("Singapore Airlines", "SQ", Color(0xFFB45309), Color.White, 1.00, -8, null, null),
            CarrierSpec("Emirates", "EK", Color(0xFF991B1B), Color.White, 1.06, 0, "DXB", "Dubai"),
            CarrierSpec("Qatar Airways", "QR", Color(0xFF6B213A), Color.White, 1.09, -3, "DOH", "Doha"),
            CarrierSpec("Turkish Airlines", "TK", Color(0xFFDC2626), Color.White, 1.04, +11, "IST", "Istanbul"),
            CarrierSpec("Lufthansa", "LH", Color(0xFF1E3A8A), Color.White, 1.16, +18, "FRA", "Frankfurt")
        )
    }
}

internal data class FlightCurrencyInfo(
    val symbol: String,
    val ratePerUsd: Double
)

internal fun flightCurrencyForCountry(country: String): FlightCurrencyInfo = when (country.lowercase(Locale.ROOT)) {
    "india" -> FlightCurrencyInfo("₹", 84.5)
    "indonesia" -> FlightCurrencyInfo("Rp ", 15900.0)
    "philippines" -> FlightCurrencyInfo("₱", 57.5)
    "egypt" -> FlightCurrencyInfo("E£", 49.5)
    "mexico" -> FlightCurrencyInfo("MX$", 20.1)
    "singapore" -> FlightCurrencyInfo("S$", 1.34)
    "malaysia" -> FlightCurrencyInfo("RM ", 4.45)
    "thailand" -> FlightCurrencyInfo("฿", 34.5)
    "vietnam" -> FlightCurrencyInfo("₫", 25400.0)
    "uae" -> FlightCurrencyInfo("AED ", 3.67)
    "qatar" -> FlightCurrencyInfo("QAR ", 3.64)
    "saudi arabia" -> FlightCurrencyInfo("SAR ", 3.75)
    "turkey" -> FlightCurrencyInfo("₺", 35.2)
    "sri lanka" -> FlightCurrencyInfo("LKR ", 295.0)
    "united kingdom" -> FlightCurrencyInfo("£", 0.79)
    "france", "germany", "netherlands", "spain", "italy", "ireland", "austria", "portugal" -> FlightCurrencyInfo("€", 0.92)
    "switzerland" -> FlightCurrencyInfo("CHF ", 0.89)
    "japan" -> FlightCurrencyInfo("¥", 154.0)
    "south korea" -> FlightCurrencyInfo("₩", 1420.0)
    "china" -> FlightCurrencyInfo("¥", 7.25)
    "taiwan" -> FlightCurrencyInfo("NT$", 32.5)
    "hong kong" -> FlightCurrencyInfo("HK$", 7.78)
    "australia" -> FlightCurrencyInfo("A$", 1.54)
    "new zealand" -> FlightCurrencyInfo("NZ$", 1.72)
    "canada" -> FlightCurrencyInfo("CA$", 1.41)
    "brazil" -> FlightCurrencyInfo("R$", 5.9)
    "south africa" -> FlightCurrencyInfo("R ", 18.2)
    else -> FlightCurrencyInfo("$", 1.0)
}

private fun formatMinutesClock(totalMinutes: Int): String {
    val wrapped = ((totalMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
    val hour24 = wrapped / 60
    val min = wrapped % 60
    val amPm = if (hour24 >= 12) "PM" else "AM"
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    return "%d:%02d %s".format(Locale.ENGLISH, hour12, min, amPm)
}

private fun formatDuration(totalMinutes: Int): String {
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return when {
        h > 0 && m == 0 -> "$h hr"
        h > 0 -> "$h hr $m min"
        else -> "$m min"
    }
}

private fun formatMoney(amount: Int, symbol: String): String {
    val formatted = java.text.NumberFormat.getIntegerInstance(Locale.US).format(amount)
    return "$symbol$formatted"
}

private fun openExternalGoogleFlights(
    context: Context,
    origin: AirportMeta,
    destination: AirportMeta,
    departureDate: String,
    returnDate: String?,
    tripType: FlightTripType,
    passengers: Int,
    cabinClass: FlightCabinClass
) {
    val query = buildString {
        append("flights from ${origin.city} (${origin.iata}) to ${destination.city} (${destination.iata})")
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
