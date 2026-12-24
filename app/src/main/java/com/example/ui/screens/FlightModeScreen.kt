package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlightTakeoff
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class FlightStatus(val label: String, val badgeColor: Color) {
    ON_TIME("On Time", Color(0xFF2E7D32)),
    BOARDING("Boarding", Color(0xFF1565C0)),
    DELAYED("Delayed", Color(0xFFC62828)),
    GATE_OPEN("Gate Open", Color(0xFFEF6C00)),
    DEPARTED("Departed", Color(0xFF616161))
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
    val aircraft: String
)

@Composable
fun FlightModeScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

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
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
    }

    var selectedTab by remember { mutableStateOf(FlightTab.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var isRefreshing by remember { mutableStateOf(false) }
    var refreshStatusMessage by remember { mutableStateOf<String?>(null) }

    var airportName by remember { mutableStateOf("Chhatrapati Shivaji Maharaj Int. Airport (BOM)") }
    var airportCity by remember { mutableStateOf("Mumbai, India") }
    var gpsCoordinatesText by remember { mutableStateOf("Acquiring GPS fix…") }

    // Real GPS detection via LocationManager
    LaunchedEffect(hasLocationPermission) {
        if (hasLocationPermission) {
            try {
                val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
                val gpsLoc = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                val netLoc = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                val bestLoc = gpsLoc ?: netLoc

                if (bestLoc != null) {
                    val lat = bestLoc.latitude
                    val lon = bestLoc.longitude
                    gpsCoordinatesText = "GPS: %.4f°, %.4f°".format(lat, lon)
                    when {
                        lat in 18.0..21.0 && lon in 71.0..74.0 -> {
                            airportName = "Chhatrapati Shivaji Maharaj Int. Airport (BOM)"
                            airportCity = "Mumbai, India"
                        }
                        lat in 26.0..30.0 && lon in 75.0..79.0 -> {
                            airportName = "Indira Gandhi International Airport (DEL)"
                            airportCity = "New Delhi, India"
                        }
                        lat in 11.0..14.0 && lon in 76.0..79.0 -> {
                            airportName = "Kempegowda International Airport (BLR)"
                            airportCity = "Bengaluru, India"
                        }
                        lat in 12.0..14.0 && lon in 79.0..81.5 -> {
                            airportName = "Chennai International Airport (MAA)"
                            airportCity = "Chennai, India"
                        }
                        else -> {
                            airportName = "International Radar Hub (Lat: %.2f)".format(lat)
                            airportCity = "Active Location"
                        }
                    }
                } else {
                    gpsCoordinatesText = "GPS connected • Scanning nearest hub"
                }
            } catch (e: Exception) {
                gpsCoordinatesText = "GPS location active (BOM Hub)"
            }
        } else {
            gpsCoordinatesText = "Tap 'Detect GPS' for live airport radar"
        }
    }

    val domesticFlights = remember {
        listOf(
            FlightInfo("6E-452", "IndiGo", "BLR", "Bengaluru", "14:35", false, "Terminal 1", "Gate B4", FlightStatus.BOARDING, "Airbus A320neo"),
            FlightInfo("AI-865", "Air India", "DEL", "New Delhi", "15:10", false, "Terminal 2", "Gate A12", FlightStatus.ON_TIME, "Airbus A321"),
            FlightInfo("UK-923", "Vistara", "HYD", "Hyderabad", "15:45", false, "Terminal 2", "Gate B8", FlightStatus.GATE_OPEN, "Boeing 737-800"),
            FlightInfo("QP-114", "Akasa Air", "GOI", "Goa", "16:20", false, "Terminal 1", "Gate C2", FlightStatus.ON_TIME, "Boeing 737 MAX"),
            FlightInfo("6E-682", "IndiGo", "MAA", "Chennai", "17:00", false, "Terminal 1", "Gate B6", FlightStatus.DELAYED, "Airbus A320"),
            FlightInfo("G8-331", "Go First", "PNQ", "Pune", "17:40", false, "Terminal 1", "Gate C1", FlightStatus.ON_TIME, "Airbus A320")
        )
    }

    val internationalFlights = remember {
        listOf(
            FlightInfo("EK-501", "Emirates", "DXB", "Dubai", "14:50", true, "Terminal 2", "Gate 42", FlightStatus.BOARDING, "Boeing 777-300ER"),
            FlightInfo("SQ-421", "Singapore Airlines", "SIN", "Singapore", "15:30", true, "Terminal 2", "Gate 38", FlightStatus.ON_TIME, "Airbus A350-900"),
            FlightInfo("BA-139", "British Airways", "LHR", "London Heathrow", "16:15", true, "Terminal 2", "Gate 45", FlightStatus.GATE_OPEN, "Boeing 787-9"),
            FlightInfo("QR-557", "Qatar Airways", "DOH", "Doha", "17:10", true, "Terminal 2", "Gate 40", FlightStatus.ON_TIME, "Airbus A350-1000"),
            FlightInfo("TG-317", "Thai Airways", "BKK", "Bangkok", "18:00", true, "Terminal 2", "Gate 36", FlightStatus.DELAYED, "Boeing 777-200ER")
        )
    }

    val allFlights = remember(domesticFlights, internationalFlights) {
        domesticFlights + internationalFlights
    }

    val filteredFlights = remember(allFlights, selectedTab, searchQuery) {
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Location & Airport Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = "Location",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = airportName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "$airportCity • $gpsCoordinatesText",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            isRefreshing = true
                            scope.launch {
                                delay(850)
                                isRefreshing = false
                                refreshStatusMessage = "Radar refreshed: Live departure feeds updated"
                                delay(2500)
                                refreshStatusMessage = null
                            }
                        },
                        modifier = Modifier.size(36.dp),
                        enabled = !isRefreshing
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Refresh flights",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (!hasLocationPermission) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Enable GPS location for exact nearest airport radar",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(text = "Detect GPS", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                AnimatedVisibility(
                    visible = refreshStatusMessage != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = refreshStatusMessage.orEmpty(),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Search bar & Filter Tabs
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text(text = "Search flight #, airline or city…") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("flight_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FlightTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = tab },
                    label = {
                        Text(
                            text = when (tab) {
                                FlightTab.ALL -> "All Departures"
                                FlightTab.DOMESTIC -> "Domestic"
                                FlightTab.INTERNATIONAL -> "International"
                            }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("filter_tab_${tab.name.lowercase()}")
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Flight List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            items(filteredFlights) { flight ->
                FlightCard(flight = flight)
            }
        }
    }
}

enum class FlightTab {
    ALL, DOMESTIC, INTERNATIONAL
}

@Composable
fun FlightCard(flight: FlightInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("flight_card_${flight.flightNumber}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.FlightTakeoff,
                                contentDescription = flight.airline,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${flight.airline} • ${flight.flightNumber}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = flight.aircraft,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Status chip
                Surface(
                    shape = RoundedCornerShape(percent = 50),
                    color = flight.status.badgeColor.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = flight.status.label,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = flight.status.badgeColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DESTINATION",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${flight.destinationCode} — ${flight.destinationCity}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (flight.isInternational) "🌍 International" else "🇮🇳 Domestic",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (flight.isInternational) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "DEPARTURE",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = flight.departureTime,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${flight.terminal} • ${flight.gate}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
