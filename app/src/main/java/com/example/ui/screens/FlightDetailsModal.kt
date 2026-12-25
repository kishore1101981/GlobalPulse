package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlightLand
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TravelBookingDirectory
import com.example.data.remote.AirportMeta
import com.example.data.remote.DistanceUnit
import com.example.data.remote.LiveAircraftFlight
import com.example.ui.components.livingFluidGlass
import com.example.ui.theme.LocalTravelThemeTokens
import kotlin.math.roundToInt

data class TransportServiceOption(
    val name: String,
    val category: String, // "Cab", "Transit", "Food", or "Hotel"
    val badge: String,
    val description: String,
    val etaOrRate: String,
    val color: Color,
    val bookingUrl: String,
    val packageName: String? = null
)

@Composable
fun FullFlightDetailsModal(
    flight: LiveAircraftFlight,
    nearestAirport: AirportMeta,
    nowMillis: Long,
    isLight: Boolean,
    flowPhase: Float,
    distanceUnit: DistanceUnit = DistanceUnit.KM,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalTravelThemeTokens.current
    val shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    val statusColor = flight.status.color()
    val times = remember(flight.hex, flight.route, nowMillis, distanceUnit) {
        flight.computeScheduleTimes(
            nowMillis = nowMillis,
            fallbackAirport = nearestAirport,
            distanceUnit = distanceUnit
        )
    }

    val destCity = flight.route?.destinationCity ?: nearestAirport.city
    val destCountry = flight.route?.destinationCountry ?: nearestAirport.country
    val destLat = flight.route?.destinationLat ?: nearestAirport.lat
    val destLon = flight.route?.destinationLon ?: nearestAirport.lon
    val regionalBookings = remember(destCountry, destCity, destLat, destLon) {
        val code = TravelBookingDirectory.inferCountryCode(destCountry, destLat, destLon)
        TravelBookingDirectory.forCountry(code, destCity)
    }
    val services = remember(flight.hex, destCity, regionalBookings) {
        val list = mutableListOf<TransportServiceOption>()
        // Cabs (dynamic by location)
        regionalBookings.cabs.forEach { app ->
            list.add(
                TransportServiceOption(
                    name = app.name,
                    category = "Cab",
                    badge = app.badge,
                    description = app.subtitle,
                    etaOrRate = "Live ETA",
                    color = app.brandColor,
                    bookingUrl = app.webUrl,
                    packageName = app.packageName
                )
            )
        }
        // Metro & Transit
        list.add(TransportServiceOption("Airport Metro", "Transit", "Direct Express", "High-speed rapid metro link to city center", "Every 10m", Color(0xFF2563EB), "https://www.google.com/maps/search/airport+metro+station+$destCity"))
        list.add(TransportServiceOption("Airport Express Train", "Transit", "Intercity Rail", "Connecting railway station at terminal bay", "Every 20m", Color(0xFF9333EA), "https://www.rome2rio.com"))
        // Hotels (dynamic by location)
        regionalBookings.hotels.forEach { app ->
            list.add(
                TransportServiceOption(
                    name = app.name,
                    category = "Hotel",
                    badge = app.badge,
                    description = app.subtitle,
                    etaOrRate = "Instant",
                    color = app.brandColor,
                    bookingUrl = app.webUrl,
                    packageName = app.packageName
                )
            )
        }
        // Food delivery (dynamic by location)
        regionalBookings.foods.forEach { app ->
            list.add(
                TransportServiceOption(
                    name = app.name,
                    category = "Food",
                    badge = app.badge,
                    description = app.subtitle,
                    etaOrRate = "Delivery",
                    color = app.brandColor,
                    bookingUrl = app.webUrl,
                    packageName = app.packageName
                )
            )
        }
        list
    }

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.925f)
            .border(tokens.borderWidth, tokens.borderColor, shape)
            .testTag("full_flight_details_modal")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Drag handle & close header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = statusColor.copy(alpha = 0.20f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.FlightLand,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = if (flight.iataCode != flight.callsign) "${flight.iataCode} · ${flight.callsign}" else flight.callsign,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${flight.airline} · ${flight.aircraftType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_flight_modal_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close details",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // Flight Status & Route Banner
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .livingFluidGlass(
                        shape = RoundedCornerShape(22.dp),
                        isLight = isLight,
                        accent = statusColor,
                        interiorAlpha = if (isLight) 0.52f else 0.34f,
                        shimmerPhase = flowPhase
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = statusColor.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "${flight.status.label} · ${flight.phaseDetail}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = statusColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "Reg: ${flight.registration}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val route = flight.route
                if (route != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = route.originIata,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = route.originCity,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "➔",
                            style = MaterialTheme.typography.titleLarge,
                            color = statusColor
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = route.destinationIata,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = route.destinationCity,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Departure & Arrival Schedule Times
            Text(
                text = "Schedule & Telemetry",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScheduleTimeBlock(
                    label = "Gate Departure",
                    primaryTime = times.gateDepartureDisplay,
                    scheduledTime = times.scheduledGateDepartureDisplay,
                    modifier = Modifier.weight(1f)
                )
                ScheduleTimeBlock(
                    label = "Landing Arrival",
                    primaryTime = times.landingDisplay,
                    scheduledTime = times.scheduledLandingDisplay,
                    modifier = Modifier.weight(1f)
                )
            }

            // Aircraft & Flight Data Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isLight) 0.65f else 0.45f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AircraftDetailRow("Aircraft Model", flight.aircraftType)
                AircraftDetailRow("Tail Number", flight.registration)
                AircraftDetailRow("Airline Operator", flight.airline)
                AircraftDetailRow("Travel Duration", "${times.totalDurationLabel} (Est.) · Elapsed ${times.elapsedDurationLabel}")
                AircraftDetailRow("Estimated Arrival", times.estimatedArrivalCompact)
                AircraftDetailRow("Ground Speed", flight.groundSpeedKmh?.let { "${distanceUnit.formatSpeed(it)} (${if (distanceUnit == DistanceUnit.KM) "${(it * 0.621371).roundToInt()} mph" else "$it km/h"})" } ?: "Unavailable")
                AircraftDetailRow("Altitude", flight.altitudeFeet?.let { if (it <= 0) "On Ground" else "${String.format(java.util.Locale.US, "%,d", it)} ft" } ?: "Unavailable")
                AircraftDetailRow("Direct Distance", times.directDistanceLabel)
                AircraftDetailRow("Distance to ${nearestAirport.iata}", distanceUnit.formatDistance(flight.distanceKm))
            }

            // Cab, Metro, Train & Hotel Services Based on Arrival
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocalTaxi,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Book Cab, Transit, Hotel & Food in $destCity",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Tap any service to open the installed app directly, or in your browser if not installed:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                services.forEach { service ->
                    val isInstalled = remember(service.packageName) {
                        TravelBookingDirectory.isPackageInstalled(context, service.packageName)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .clickable {
                                TravelBookingDirectory.openUrlOrPackage(
                                    context = context,
                                    webUrl = service.bookingUrl,
                                    packageName = service.packageName
                                )
                            }
                            .testTag("service_option_${service.name.lowercase().replace(" ", "_")}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = service.color.copy(alpha = 0.18f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        val iconVector = when (service.category) {
                                            "Cab" -> Icons.Outlined.DirectionsCar
                                            "Transit" -> Icons.Outlined.Train
                                            "Food" -> Icons.Outlined.Restaurant
                                            else -> Icons.Outlined.Hotel
                                        }
                                        val iconTint = when (service.category) {
                                            "Cab" -> MaterialTheme.colorScheme.primary
                                            "Transit" -> Color(0xFF2563EB)
                                            "Food" -> Color(0xFFF97316)
                                            else -> Color(0xFF3B82F6)
                                        }
                                        Icon(
                                            imageVector = iconVector,
                                            contentDescription = service.name,
                                            tint = iconTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = service.name,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = service.badge,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = service.description,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (isInstalled) "Open App" else service.etaOrRate,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isInstalled) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary
                                )
                                if (service.packageName != null && !isInstalled) {
                                    Text(
                                        text = "Browser",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
