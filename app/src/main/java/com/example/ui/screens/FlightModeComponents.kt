package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlightLand
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.remote.AirportMeta
import com.example.data.remote.AirportRelation
import com.example.data.remote.DistanceUnit
import com.example.data.remote.LiveAircraftFlight
import com.example.data.remote.LiveFlightStatus
import com.example.ui.components.alivePressable
import com.example.ui.components.livingFluidGlass
import com.example.ui.theme.LocalTravelThemeTokens
import com.example.ui.theme.tabular
import kotlin.math.roundToInt

fun LiveFlightStatus.color(): Color = when (this) {
    LiveFlightStatus.IN_AIR -> Color(0xFF34C759)
    LiveFlightStatus.ARRIVED -> Color(0xFF5AC8FA)
    LiveFlightStatus.SCHEDULED -> Color(0xFFFF9F0A)
}

@Composable
fun WorldPulseSkylineBanner(
    airport: AirportMeta,
    inAirCount: Int,
    arrivedCount: Int,
    scheduledCount: Int,
    localAirportCount: Int,
    onlyThisAirport: Boolean,
    onToggleOnlyThisAirport: () -> Unit,
    lastUpdatedText: String,
    isLight: Boolean,
    flowPhase: Float
) {
    val cardShape = RoundedCornerShape(26.dp)
    val totalCount = inAirCount + arrivedCount + scheduledCount

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = cardShape,
                isLight = isLight,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = if (isLight) 0.48f else 0.32f,
                shimmerPhase = flowPhase
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Airspace Traffic · ${airport.iata}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (totalCount > 0) "$totalCount flights tracked · Updated $lastUpdatedText"
                    else "WorldPulse Radar · Updated $lastUpdatedText",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            ) {
                Text(
                    text = airport.city,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        // Live status summary pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusCountPill(
                label = "In Air",
                count = inAirCount,
                accent = LiveFlightStatus.IN_AIR.color(),
                isLight = isLight,
                modifier = Modifier.weight(1f)
            )
            StatusCountPill(
                label = "Arrived",
                count = arrivedCount,
                accent = LiveFlightStatus.ARRIVED.color(),
                isLight = isLight,
                modifier = Modifier.weight(1f)
            )
            StatusCountPill(
                label = "Scheduled",
                count = scheduledCount,
                accent = LiveFlightStatus.SCHEDULED.color(),
                isLight = isLight,
                modifier = Modifier.weight(1f)
            )
        }

        // Toggle between all nearby traffic (including overflights) vs flights strictly to/from detected airport
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val scopeAccent = MaterialTheme.colorScheme.primary
            Row(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (!onlyThisAirport) scopeAccent.copy(alpha = if (isLight) 0.18f else 0.24f)
                        else Color.Transparent
                    )
                    .border(
                        0.75.dp,
                        if (!onlyThisAirport) scopeAccent.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                        RoundedCornerShape(14.dp)
                    )
                    .alivePressable(onClick = { if (onlyThisAirport) onToggleOnlyThisAirport() })
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("scope_all_nearby_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "All Nearby ($totalCount)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (!onlyThisAirport) scopeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (onlyThisAirport) scopeAccent.copy(alpha = if (isLight) 0.18f else 0.24f)
                        else Color.Transparent
                    )
                    .border(
                        0.75.dp,
                        if (onlyThisAirport) scopeAccent.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                        RoundedCornerShape(14.dp)
                    )
                    .alivePressable(onClick = { if (!onlyThisAirport) onToggleOnlyThisAirport() })
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("scope_local_airport_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${airport.iata} Only ($localAirportCount)",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = if (onlyThisAirport) scopeAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun StatusCountPill(
    label: String,
    count: Int,
    accent: Color,
    isLight: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(accent.copy(alpha = if (isLight) 0.14f else 0.16f))
            .border(0.75.dp, accent.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Medium),
            color = if (isLight) Color(0xFF1A2230) else Color.White.copy(alpha = 0.88f),
            maxLines = 1
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = accent
        )
    }
}

@Composable
fun LiveSearchSuggestionsCard(
    airportCode: String,
    suggestions: List<LiveAircraftFlight>,
    query: String,
    isSearchingGlobal: Boolean,
    hasSearchedGlobal: Boolean,
    isLight: Boolean,
    flowPhase: Float,
    onSelect: (LiveAircraftFlight) -> Unit,
    onRunGlobalSearch: () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = shape,
                isLight = isLight,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = if (isLight) 0.82f else 0.72f,
                shimmerPhase = flowPhase
            )
            .padding(vertical = 6.dp)
            .testTag("flight_search_suggestions_list")
    ) {
        val visibleSuggestions = suggestions.take(6)
        if (visibleSuggestions.isNotEmpty()) {
            visibleSuggestions.forEachIndexed { index, flight ->
                val statusColor = flight.status.color()
                val relation = flight.relationTo(airportCode)
                val primaryCode = if (flight.iataCode != flight.callsign) {
                    "${flight.iataCode} · ${flight.callsign}"
                } else {
                    flight.callsign
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .alivePressable(onClick = { onSelect(flight) })
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("search_suggestion_${flight.callsign}"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = primaryCode,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                            if (flight.isInternational()) {
                                IntlBadge()
                            }
                            if (flight.isCargo) {
                                CargoBadge()
                            }
                            if (relation != AirportRelation.UNKNOWN) {
                                RelationBadge(relation = relation, airportCode = airportCode)
                            }
                        }
                        Text(
                            text = buildString {
                                append(flight.airline)
                                flight.route?.let {
                                    append(" · ")
                                    append(it.codePair)
                                    append(" (")
                                    append(it.cityPair)
                                    append(")")
                                } ?: run {
                                    append(" · ")
                                    append(flight.aircraftType)
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = statusColor.copy(alpha = 0.20f)
                    ) {
                        Text(
                            text = flight.status.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
                if (index < visibleSuggestions.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        } else if (hasSearchedGlobal && !isSearchingGlobal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Flight \"${query.trim()}\" not found or not available right now.",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Direct action row to trigger global lookup with Enter/Tap
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .alivePressable(onClick = onRunGlobalSearch)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("search_global_action_row"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isSearchingGlobal) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Searching worldwide radar for \"${query.trim().uppercase()}\"…",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search globally",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Search live worldwide for \"${query.trim().uppercase()}\"",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun IntlBadge() {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFF38BDF8).copy(alpha = 0.22f),
        modifier = Modifier.border(
            0.75.dp,
            Color(0xFF38BDF8).copy(alpha = 0.65f),
            RoundedCornerShape(6.dp)
        )
    ) {
        Text(
            text = "INTL",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                letterSpacing = 0.4.sp
            ),
            color = Color(0xFF7DD3FC),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun CargoBadge() {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = Color(0xFFFF9F0A).copy(alpha = 0.22f),
        modifier = Modifier.border(
            0.75.dp,
            Color(0xFFFF9F0A).copy(alpha = 0.65f),
            RoundedCornerShape(6.dp)
        )
    ) {
        Text(
            text = "CARGO",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.4.sp
            ),
            color = Color(0xFFFFB340),
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun RelationBadge(relation: AirportRelation, airportCode: String) {
    val (label, color) = when (relation) {
        AirportRelation.ARRIVAL -> "TO $airportCode" to Color(0xFF34C759)
        AirportRelation.DEPARTURE -> "FROM $airportCode" to Color(0xFF5AC8FA)
        AirportRelation.OVERFLIGHT -> "OVERFLIGHT" to Color(0xFFA78BFA)
        AirportRelation.UNKNOWN -> return
    }
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.18f),
        modifier = Modifier.border(
            0.75.dp,
            color.copy(alpha = 0.55f),
            RoundedCornerShape(6.dp)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 8.5.sp,
                letterSpacing = 0.3.sp
            ),
            color = color,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

@Composable
fun LiveAircraftRadarCard(
    airportCode: String,
    flight: LiveAircraftFlight,
    isFeatured: Boolean,
    isLight: Boolean,
    flowPhase: Float,
    distanceUnit: DistanceUnit = DistanceUnit.KM,
    onClick: () -> Unit
) {
    val tokens = LocalTravelThemeTokens.current
    val cardShape = tokens.cardShape
    val statusColor = flight.status.color()
    val relation = flight.relationTo(airportCode)
    val statusIcon = when (flight.status) {
        LiveFlightStatus.IN_AIR -> Icons.Rounded.AirplanemodeActive
        LiveFlightStatus.ARRIVED -> Icons.Outlined.FlightLand
        LiveFlightStatus.SCHEDULED -> Icons.Outlined.Schedule
    }
    val flightTitle = if (flight.iataCode != flight.callsign) {
        "${flight.iataCode} · ${flight.callsign}"
    } else {
        flight.callsign
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = cardShape,
                isLight = isLight,
                accent = tokens.flightAccent,
                interiorAlpha = if (isLight) 0.50f else 0.34f,
                borderWidth = if (isFeatured) 1.3.dp else tokens.borderWidth,
                shimmerPhase = flowPhase,
                highlightBorder = isFeatured
            )
            .alivePressable(onClick = onClick)
            .testTag("live_flight_card_${flight.callsign}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = statusColor.copy(alpha = 0.18f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = flight.status.label,
                                tint = statusColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = flightTitle,
                                style = MaterialTheme.typography.titleSmall.tabular().copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (flight.isInternational()) {
                                IntlBadge()
                            }
                            if (flight.isCargo) {
                                CargoBadge()
                            }
                            if (relation != AirportRelation.UNKNOWN) {
                                RelationBadge(relation = relation, airportCode = airportCode)
                            }
                        }
                        Text(
                            text = "${flight.airline} · ${flight.aircraftType} · ${flight.registration}",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = statusColor.copy(alpha = 0.20f)
                    ) {
                        Text(
                            text = flight.status.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = flight.phaseDetail,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp, end = 2.dp)
                    )
                }
            }

            // Route row when real Origin -> Destination is resolved
            val route = flight.route
            if (route != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = route.originIata,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = route.originCity,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                                color = statusColor.copy(alpha = 0.55f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                            )
                            drawCircle(color = statusColor, radius = 3.2.dp.toPx(), center = Offset(0f, y))
                            drawCircle(color = statusColor, radius = 3.2.dp.toPx(), center = Offset(size.width, y))
                        }
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            modifier = Modifier.border(
                                0.75.dp,
                                Color.White.copy(alpha = 0.22f),
                                RoundedCornerShape(percent = 50)
                            )
                        ) {
                            Text(
                                text = "${distanceUnit.formatDistance(flight.distanceKm)} from $airportCode",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = route.destinationIata,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = route.destinationCity,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                val times = remember(flight.hex, flight.route, distanceUnit) {
                    flight.computeScheduleTimes(distanceUnit = distanceUnit)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Dep ${times.takeoffDisplay}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Arr ${times.landingDisplay}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color(0xFF34C759)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (flight.altitudeFeet == null || flight.altitudeFeet == 0) "On ground" else "Alt ${flight.altitudeFeet} ft",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = distanceUnit.formatSpeed(flight.groundSpeedKmh) + (flight.headingDeg?.let { " · HDG $it°" } ?: ""),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                // Real-time telemetry bar when route is not yet resolved
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = if (flight.altitudeFeet == null || flight.altitudeFeet == 0) "GND" else "${flight.altitudeFeet} ft",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Altitude",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
                            drawCircle(color = statusColor, radius = 3.dp.toPx(), center = Offset(0f, y))
                            drawCircle(color = statusColor, radius = 3.dp.toPx(), center = Offset(size.width, y))
                        }
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            modifier = Modifier.border(
                                0.75.dp,
                                Color.White.copy(alpha = 0.22f),
                                RoundedCornerShape(percent = 50)
                            )
                        ) {
                            Text(
                                text = "${distanceUnit.formatDistance(flight.distanceKm)} from $airportCode",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = distanceUnit.formatSpeed(flight.groundSpeedKmh),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = flight.headingDeg?.let { "HDG $it°" } ?: "Speed",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (relation == AirportRelation.OVERFLIGHT && route != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Passing near $airportCode on ${route.codePair} (not arriving at or departing from $airportCode).",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = Color(0xFFC4B5FD)
                )
            } else if (flight.isCargo) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Cargo freighter — usually omitted from passenger terminal boards.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = Color(0xFFFFB340).copy(alpha = 0.90f)
                )
            }
        }
    }
}

@Composable
fun RadarStateFeedbackCard(
    isLoading: Boolean,
    errorMessage: String?,
    emptySearchQuery: String?,
    selectedStatusLabel: String?,
    airport: AirportMeta,
    isLight: Boolean,
    flowPhase: Float,
    onRetry: () -> Unit,
    onClearSearch: () -> Unit,
    onSearchWorldwide: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = shape,
                isLight = isLight,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = if (isLight) 0.58f else 0.40f,
                shimmerPhase = flowPhase
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when {
            isLoading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(28.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Scanning WorldPulse live radar near ${airport.city} (${airport.iata})…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
            !emptySearchQuery.isNullOrBlank() -> {
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Flight \"$emptySearchQuery\" not found or not available",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "We checked nearby and live radar codes. The flight may be completed, inactive, or not broadcasting right now.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onClearSearch,
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier.testTag("clear_search_empty_button")
                    ) {
                        Text("Clear search")
                    }
                    Button(
                        onClick = onSearchWorldwide,
                        shape = RoundedCornerShape(percent = 50),
                        modifier = Modifier.testTag("search_worldwide_empty_button")
                    ) {
                        Text("Retry search")
                    }
                }
            }
            errorMessage != null -> {
                Icon(
                    imageVector = Icons.Rounded.WifiOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Live radar signal unavailable",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "$errorMessage\nWorldPulse never displays placeholder flights as live. Check your connection and retry.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier.testTag("retry_live_radar_button")
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Retry radar")
                }
            }
            else -> {
                Icon(
                    imageVector = Icons.Outlined.Radar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = if (selectedStatusLabel != null && selectedStatusLabel != "All") {
                        "No $selectedStatusLabel flights near ${airport.iata} right now"
                    } else {
                        "No flights broadcasting near ${airport.iata} right now"
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Pull down to refresh or search any flight number worldwide.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    shape = RoundedCornerShape(percent = 50),
                    modifier = Modifier.testTag("refresh_empty_radar_button")
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Refresh radar")
                }
            }
        }
    }
}

@Composable
fun FlightTimesAndAircraftCard(
    flight: LiveAircraftFlight,
    airport: AirportMeta,
    nowMillis: Long,
    isLight: Boolean,
    flowPhase: Float,
    distanceUnit: DistanceUnit = DistanceUnit.KM,
    onOpenDetails: (() -> Unit)? = null
) {
    val times = remember(flight.hex, flight.route, nowMillis, distanceUnit) {
        flight.computeScheduleTimes(
            nowMillis = nowMillis,
            fallbackAirport = airport,
            distanceUnit = distanceUnit
        )
    }
    val shape = RoundedCornerShape(26.dp)
    val speedMph = flight.groundSpeedKmh?.let { (it * 0.621371).roundToInt() }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = shape,
                isLight = isLight,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = if (isLight) 0.56f else 0.36f,
                shimmerPhase = flowPhase
            )
            .padding(16.dp)
            .testTag("flight_times_and_aircraft_card"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Section 1: Departure Times (Mandatory)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlightTakeoff,
                    contentDescription = "Departure times",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Departure Times",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = flight.route?.originIata ?: airport.iata,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScheduleTimeBlock(
                label = "Gate Departure",
                primaryTime = times.gateDepartureDisplay,
                scheduledTime = times.scheduledGateDepartureDisplay,
                modifier = Modifier.weight(1f)
            )
            ScheduleTimeBlock(
                label = "Takeoff",
                primaryTime = times.takeoffDisplay,
                scheduledTime = times.scheduledTakeoffDisplay,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "Taxi Out Time: ${times.taxiOutMinutes} minutes",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))

        // Section 2: Arrival Times (Mandatory)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlightLand,
                    contentDescription = "Arrival times",
                    tint = Color(0xFF34C759),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Arrival Times",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Surface(
                shape = RoundedCornerShape(percent = 50),
                color = Color(0xFF34C759).copy(alpha = 0.18f)
            ) {
                Text(
                    text = times.etaRemainingLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = Color(0xFF34C759),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScheduleTimeBlock(
                label = "Landing",
                primaryTime = times.landingDisplay,
                scheduledTime = times.scheduledLandingDisplay,
                modifier = Modifier.weight(1f)
            )
            ScheduleTimeBlock(
                label = "Gate Arrival",
                primaryTime = times.gateArrivalDisplay,
                scheduledTime = times.scheduledGateArrivalDisplay,
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "Taxi In Time: ${times.taxiInMinutes} minutes",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))

        // Section 3: Aircraft Details & Flight Data
        Text(
            text = "Aircraft Details & Flight Data",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            AircraftDetailRow("Aircraft Type", flight.aircraftType)
            AircraftDetailRow("Registration", flight.registration)
            AircraftDetailRow("Airline", flight.airline)
            AircraftDetailRow("Travel Duration", "${times.totalDurationLabel} (Est.) · Elapsed ${times.elapsedDurationLabel}")
            AircraftDetailRow("Estimated Arrival", times.estimatedArrivalCompact)
            AircraftDetailRow(
                "Speed",
                if (flight.groundSpeedKmh != null && speedMph != null) {
                    if (distanceUnit == DistanceUnit.KM) {
                        "${flight.groundSpeedKmh} km/h ($speedMph mph)"
                    } else {
                        "$speedMph mph (${flight.groundSpeedKmh} km/h)"
                    }
                } else "Unavailable"
            )
            AircraftDetailRow(
                "Altitude",
                flight.altitudeFeet?.let { if (it <= 0) "On ground (0 ft)" else "${String.format(java.util.Locale.US, "%,d", it)} ft" } ?: "Unavailable"
            )
            AircraftDetailRow("Direct Distance", times.directDistanceLabel)
        }

        if (onOpenDetails != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f))
            Button(
                onClick = onOpenDetails,
                shape = RoundedCornerShape(percent = 50),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("flight_times_card_open_bookings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FlightLand,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Book Taxi, Metro, Train & Hotel on Arrival")
            }
        }
    }
}

@Composable
fun ScheduleTimeBlock(
    label: String,
    primaryTime: String,
    scheduledTime: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.48f))
            .border(
                0.75.dp,
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = primaryTime,
            style = MaterialTheme.typography.titleSmall.tabular().copy(
                fontWeight = FontWeight.Bold,
                lineHeight = 17.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2
        )
        Text(
            text = scheduledTime,
            style = MaterialTheme.typography.labelSmall.tabular().copy(
                fontSize = 9.5.sp,
                lineHeight = 13.sp
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2
        )
    }
}

@Composable
fun AircraftDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 12.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.tabular().copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun CurrentLocationArrivalsSection(
    airport: AirportMeta,
    arrivals: List<LiveAircraftFlight>,
    isLight: Boolean,
    flowPhase: Float,
    onSelectFlight: (LiveAircraftFlight) -> Unit
) {
    if (arrivals.isEmpty()) return
    val shape = RoundedCornerShape(26.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = shape,
                isLight = isLight,
                accent = Color(0xFF34C759),
                interiorAlpha = if (isLight) 0.52f else 0.34f,
                shimmerPhase = flowPhase
            )
            .padding(14.dp)
            .testTag("current_location_arrivals_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF34C759).copy(alpha = 0.20f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.FlightLand,
                            contentDescription = null,
                            tint = Color(0xFF34C759),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "Arrivals at Current Location (${airport.iata})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${airport.name} · ${arrivals.size} incoming flights",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        arrivals.take(4).forEach { flight ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = if (isLight) 0.78f else 0.55f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.75.dp, Color(0xFF34C759).copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .alivePressable(onClick = { onSelectFlight(flight) })
                    .testTag("current_arrival_item_${flight.callsign}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${flight.airline} · ${flight.iataCode}",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = flight.route?.let { "From ${it.originCity} (${it.originIata})" } ?: flight.aircraftType,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = Color(0xFF34C759).copy(alpha = 0.20f)
                    ) {
                        Text(
                            text = flight.status.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = Color(0xFF34C759),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}


