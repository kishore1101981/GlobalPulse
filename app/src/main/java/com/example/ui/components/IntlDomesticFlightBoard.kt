package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AirportMeta
import com.example.data.remote.AirportRelation
import com.example.data.remote.LiveAircraftFlight
import com.example.ui.screens.color
import com.example.ui.theme.tabular

enum class FlightBoardTab(val label: String) {
    INTERNATIONAL("International"),
    DOMESTIC("Domestic")
}

private const val DEFAULT_ROWS_PER_SECTION = 4

/**
 * Terminal Arrivals & Departures card (Arrivals + Domestic Departures, with International Arrivals tab option).
 * International Departures are showcased in the dedicated [InternationalDeparturesCard] immediately below
 * so there are zero duplicate flight sections on the Flights screen.
 */
@Composable
fun IntlDomesticFlightBoard(
    airport: AirportMeta,
    flights: List<LiveAircraftFlight>,
    featuredCallsign: String?,
    nowMillis: Long,
    isLoading: Boolean,
    isEnrichingRoutes: Boolean,
    isLight: Boolean,
    flowPhase: Float,
    onSelectFlight: (LiveAircraftFlight) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(FlightBoardTab.DOMESTIC) }
    var expandIntlArrivals by remember { mutableStateOf(false) }
    var expandDomArrivals by remember { mutableStateOf(false) }
    var expandDomDepartures by remember { mutableStateOf(false) }

    val partitioned = remember(flights, airport.iata) {
        val intlArr = mutableListOf<LiveAircraftFlight>()
        val domArr = mutableListOf<LiveAircraftFlight>()
        val domDep = mutableListOf<LiveAircraftFlight>()

        for (flight in flights) {
            val relation = flight.relationTo(airport.iata)
            if (relation != AirportRelation.ARRIVAL && relation != AirportRelation.DEPARTURE) continue
            val isIntl = flight.isInternational()
            when {
                isIntl && relation == AirportRelation.ARRIVAL -> intlArr.add(flight)
                !isIntl && relation == AirportRelation.ARRIVAL -> domArr.add(flight)
                !isIntl && relation == AirportRelation.DEPARTURE -> domDep.add(flight)
            }
        }
        BoardPartition(intlArr, emptyList(), domArr, domDep)
    }

    val intlTotal = partitioned.intlArrivals.size
    val domTotal = partitioned.domArrivals.size + partitioned.domDepartures.size
    val cardShape = RoundedCornerShape(26.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = cardShape,
                isLight = isLight,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = if (isLight) 0.60f else 0.38f,
                shimmerPhase = flowPhase
            )
            .padding(14.dp)
            .testTag("intl_domestic_board"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Title & airport badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Arrivals & Departures",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${airport.city} (${airport.iata}) · Domestic & Intl arrivals board",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isLoading || isEnrichingRoutes) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(percent = 50))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(11.dp),
                        strokeWidth = 1.6.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (isLoading) "Syncing" else "Routes…",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                    modifier = Modifier.border(
                        0.75.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.38f),
                        RoundedCornerShape(percent = 50)
                    )
                ) {
                    Text(
                        text = airport.iata,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Two clean tabs: Domestic | Intl Arrivals (International Departures sit in their own dedicated section below)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    if (isLight) Color.Black.copy(alpha = 0.05f)
                    else Color.White.copy(alpha = 0.07f)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            BoardTabPill(
                label = FlightBoardTab.DOMESTIC.label,
                count = domTotal,
                icon = Icons.Rounded.Flight,
                accent = Color(0xFF22C55E),
                selected = selectedTab == FlightBoardTab.DOMESTIC,
                isLight = isLight,
                onClick = { selectedTab = FlightBoardTab.DOMESTIC },
                testTag = "board_tab_domestic",
                modifier = Modifier.weight(1f)
            )
            BoardTabPill(
                label = "Intl Arrivals",
                count = intlTotal,
                icon = Icons.Rounded.Public,
                accent = Color(0xFF38BDF8),
                selected = selectedTab == FlightBoardTab.INTERNATIONAL,
                isLight = isLight,
                onClick = { selectedTab = FlightBoardTab.INTERNATIONAL },
                testTag = "board_tab_international",
                modifier = Modifier.weight(1f)
            )
        }

        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(130)) },
            label = "intl_domestic_board_tab_switch"
        ) { tab ->
            if (tab == FlightBoardTab.DOMESTIC) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    FlightDirectionSection(
                        title = "Domestic Arrivals",
                        subtitle = "TO ${airport.iata}",
                        icon = Icons.Rounded.FlightLand,
                        accent = Color(0xFF34C759),
                        flights = partitioned.domArrivals,
                        airport = airport,
                        isArrival = true,
                        featuredCallsign = featuredCallsign,
                        nowMillis = nowMillis,
                        isLoading = isLoading,
                        isEnrichingRoutes = isEnrichingRoutes,
                        isExpanded = expandDomArrivals,
                        isLight = isLight,
                        emptyText = "No confirmed domestic arrivals at ${airport.iata} right now.",
                        testTag = "board_arrivals_section",
                        onToggleExpand = {
                            expandDomArrivals = !expandDomArrivals
                            if (expandDomArrivals) expandDomDepartures = false
                        },
                        onSelectFlight = onSelectFlight
                    )
                    FlightDirectionSection(
                        title = "Domestic Departures",
                        subtitle = "FROM ${airport.iata}",
                        icon = Icons.Rounded.FlightTakeoff,
                        accent = Color(0xFF5AC8FA),
                        flights = partitioned.domDepartures,
                        airport = airport,
                        isArrival = false,
                        featuredCallsign = featuredCallsign,
                        nowMillis = nowMillis,
                        isLoading = isLoading,
                        isEnrichingRoutes = isEnrichingRoutes,
                        isExpanded = expandDomDepartures,
                        isLight = isLight,
                        emptyText = "No confirmed domestic departures from ${airport.iata} right now.",
                        testTag = "board_departures_section",
                        onToggleExpand = {
                            expandDomDepartures = !expandDomDepartures
                            if (expandDomDepartures) expandDomArrivals = false
                        },
                        onSelectFlight = onSelectFlight
                    )
                }
            } else {
                FlightDirectionSection(
                    title = "International Arrivals",
                    subtitle = "TO ${airport.iata}",
                    icon = Icons.Rounded.FlightLand,
                    accent = Color(0xFF38BDF8),
                    flights = partitioned.intlArrivals,
                    airport = airport,
                    isArrival = true,
                    featuredCallsign = featuredCallsign,
                    nowMillis = nowMillis,
                    isLoading = isLoading,
                    isEnrichingRoutes = isEnrichingRoutes,
                    isExpanded = expandIntlArrivals,
                    isLight = isLight,
                    emptyText = "No confirmed international arrivals at ${airport.iata} right now.",
                    testTag = "board_arrivals_section",
                    onToggleExpand = { expandIntlArrivals = !expandIntlArrivals },
                    onSelectFlight = onSelectFlight
                )
            }
        }
    }
}

/**
 * Dedicated International Departures card positioned right after Arrivals & Departures
 * and directly above Quick Bookings.
 */
@Composable
fun InternationalDeparturesCard(
    airport: AirportMeta,
    flights: List<LiveAircraftFlight>,
    featuredCallsign: String?,
    nowMillis: Long,
    isLoading: Boolean,
    isEnrichingRoutes: Boolean,
    isLight: Boolean,
    flowPhase: Float,
    onSelectFlight: (LiveAircraftFlight) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val intlDepartures = remember(flights, airport.iata) {
        flights.filter { flight ->
            val rel = flight.relationTo(airport.iata)
            flight.isInternational() && (rel == AirportRelation.DEPARTURE || rel == AirportRelation.OVERFLIGHT)
        }
    }

    val cardShape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = cardShape,
                isLight = isLight,
                accent = Color(0xFF38BDF8),
                interiorAlpha = if (isLight) 0.60f else 0.38f,
                shimmerPhase = flowPhase
            )
            .padding(14.dp)
            .testTag("international_departures_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FlightDirectionSection(
            title = "International Departures",
            subtitle = "INTL FROM ${airport.iata}",
            icon = Icons.Rounded.Public,
            accent = Color(0xFF38BDF8),
            flights = intlDepartures,
            airport = airport,
            isArrival = false,
            featuredCallsign = featuredCallsign,
            nowMillis = nowMillis,
            isLoading = isLoading,
            isEnrichingRoutes = isEnrichingRoutes,
            isExpanded = expanded,
            isLight = isLight,
            emptyText = "No live international departures outbound from ${airport.iata} right now.",
            testTag = "intl_departures_section",
            onToggleExpand = { expanded = !expanded },
            onSelectFlight = onSelectFlight
        )
    }
}

private data class BoardPartition(
    val intlArrivals: List<LiveAircraftFlight>,
    val intlDepartures: List<LiveAircraftFlight>,
    val domArrivals: List<LiveAircraftFlight>,
    val domDepartures: List<LiveAircraftFlight>
)

@Composable
private fun BoardTabPill(
    label: String,
    count: Int,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    isLight: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                if (selected) {
                    if (isLight) Color.White.copy(alpha = 0.94f) else accent.copy(alpha = 0.24f)
                } else {
                    Color.Transparent
                }
            )
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) accent.copy(alpha = if (isLight) 0.55f else 0.72f) else Color.Transparent,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "$label flights",
            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 12.sp
            ),
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.width(5.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(
                    if (selected) accent.copy(alpha = 0.20f)
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                )
                .padding(horizontal = 6.dp, vertical = 1.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                ),
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FlightDirectionSection(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    flights: List<LiveAircraftFlight>,
    airport: AirportMeta,
    isArrival: Boolean,
    featuredCallsign: String?,
    nowMillis: Long,
    isLoading: Boolean,
    isEnrichingRoutes: Boolean,
    isExpanded: Boolean,
    isLight: Boolean,
    emptyText: String,
    testTag: String,
    onToggleExpand: () -> Unit,
    onSelectFlight: (LiveAircraftFlight) -> Unit
) {
    val containerShape = RoundedCornerShape(18.dp)
    val visibleFlights = if (isExpanded) flights else flights.take(DEFAULT_ROWS_PER_SECTION)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(
                if (isLight) Color.White.copy(alpha = 0.72f)
                else Color(0xFF0E1420).copy(alpha = 0.62f)
            )
            .border(
                width = 0.75.dp,
                color = accent.copy(alpha = if (isLight) 0.35f else 0.32f),
                shape = containerShape
            )
            .padding(vertical = 8.dp)
            .testTag(testTag)
    ) {
        // Section header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = accent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = "$subtitle · ${flights.size}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.5.sp
                    ),
                    color = accent,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        if (flights.isEmpty()) {
            Text(
                text = when {
                    isLoading -> "Scanning live flights around ${airport.iata}…"
                    isEnrichingRoutes -> "Resolving live origin & destination routes for ${airport.iata}…"
                    else -> emptyText
                },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(4.dp))
            visibleFlights.forEachIndexed { index, flight ->
                BoardFlightRow(
                    flight = flight,
                    airport = airport,
                    isArrival = isArrival,
                    isFeatured = flight.callsign == featuredCallsign,
                    nowMillis = nowMillis,
                    accent = accent,
                    onClick = { onSelectFlight(flight) }
                )
                if (index < visibleFlights.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            if (flights.size > DEFAULT_ROWS_PER_SECTION) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onToggleExpand)
                        .padding(top = 6.dp, bottom = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isExpanded) "Show fewer" else "Show all ${flights.size} flights",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = accent
                    )
                }
            }
        }
    }
}

@Composable
private fun BoardFlightRow(
    flight: LiveAircraftFlight,
    airport: AirportMeta,
    isArrival: Boolean,
    isFeatured: Boolean,
    nowMillis: Long,
    accent: Color,
    onClick: () -> Unit
) {
    val route = flight.route
    val times = remember(flight.hex, flight.route, nowMillis) {
        flight.computeScheduleTimes(nowMillis = nowMillis, fallbackAirport = airport)
    }
    val statusColor = flight.status.color()
    val counterpartCity = if (isArrival) route?.originCity else route?.destinationCity
    val counterpartIata = if (isArrival) route?.originIata else route?.destinationIata
    val timeLabel = if (isArrival) times.landingDisplay else times.takeoffDisplay

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .background(if (isFeatured) accent.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag("board_flight_${flight.callsign}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (flight.iataCode != flight.callsign) flight.iataCode else flight.callsign,
                    style = MaterialTheme.typography.labelLarge.tabular().copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                if (!counterpartIata.isNullOrBlank()) {
                    Text(
                        text = if (isArrival) "$counterpartIata → ${airport.iata}" else "${airport.iata} → $counterpartIata",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        ),
                        color = accent,
                        maxLines = 1
                    )
                }
            }
            Text(
                text = buildString {
                    append(flight.airline)
                    if (!counterpartCity.isNullOrBlank()) {
                        append(if (isArrival) " · from $counterpartCity" else " · to $counterpartCity")
                    }
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelSmall.tabular().copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = flight.status.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp
                ),
                color = statusColor,
                maxLines = 1
            )
        }
    }
}
