package com.example.ui.screens

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GpsFixed
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.util.DetectedTimeZoneInfo
import com.example.util.LocationTimeZoneResolver
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class CountryZone(
    val country: String,
    val flag: String,
    val primaryCity: String,
    val zoneIdString: String,
    val abbreviation: String,
    val region: String
)

private val MajorTenCountryZones = listOf(
    CountryZone("India", "🇮🇳", "Chennai / New Delhi", "Asia/Kolkata", "IST", "Asia"),
    CountryZone("United States (East)", "🇺🇸", "New York", "America/New_York", "EST/EDT", "Americas"),
    CountryZone("United States (West)", "🇺🇸", "Los Angeles / SF", "America/Los_Angeles", "PST/PDT", "Americas"),
    CountryZone("United Kingdom", "🇬🇧", "London", "Europe/London", "GMT/BST", "Europe"),
    CountryZone("European Union", "🇩🇪", "Berlin / Paris", "Europe/Berlin", "CET/CEST", "Europe"),
    CountryZone("United Arab Emirates", "🇦🇪", "Dubai", "Asia/Dubai", "GST", "Middle East"),
    CountryZone("Singapore", "🇸🇬", "Singapore", "Asia/Singapore", "SGT", "Asia"),
    CountryZone("Japan", "🇯🇵", "Tokyo", "Asia/Tokyo", "JST", "Asia"),
    CountryZone("Australia", "🇦🇺", "Sydney / Melbourne", "Australia/Sydney", "AEST/AEDT", "Oceania"),
    CountryZone("Canada", "🇨🇦", "Toronto", "America/Toronto", "EST/EDT", "Americas"),
    CountryZone("China / Hong Kong", "🇨🇳", "Beijing / Hong Kong", "Asia/Hong_Kong", "CST/HKT", "Asia"),
    CountryZone("Brazil", "🇧🇷", "São Paulo", "America/Sao_Paulo", "BRT", "Americas")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldTimeScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    var isPullRefreshing by remember { mutableStateOf(false) }

    var systemZoneInfo by remember { mutableStateOf(LocationTimeZoneResolver.fromSystemDefault()) }
    var gpsZoneInfo by remember { mutableStateOf<DetectedTimeZoneInfo?>(null) }
    var preferGpsZone by remember { mutableStateOf(true) }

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

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    // Listen for live system timezone changes (e.g. user traveling or toggling clock settings)
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                systemZoneInfo = LocationTimeZoneResolver.fromSystemDefault()
            }
        }
        val filter = IntentFilter(Intent.ACTION_TIMEZONE_CHANGED)
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun resolveFromLocation(lat: Double, lon: Double) {
        var cityHint: String? = null
        var countryCode: String? = null
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                geocoder.getFromLocation(lat, lon, 1) { addresses ->
                    val addr = addresses.firstOrNull()
                    val city = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                    gpsZoneInfo = LocationTimeZoneResolver.fromCoordinates(
                        lat = lat,
                        lon = lon,
                        cityHint = city,
                        countryCode = addr?.countryCode
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                val addr = geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                cityHint = addr?.locality ?: addr?.subAdminArea ?: addr?.adminArea
                countryCode = addr?.countryCode
            }
        } catch (_: Exception) {
            // Fall back to pure lat/lon lookup
        }
        gpsZoneInfo = LocationTimeZoneResolver.fromCoordinates(lat, lon, cityHint, countryCode)
    }

    // Resolve current timezone from active GPS / network location when permitted
    DisposableEffect(hasLocationPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(loc: Location) {
                resolveFromLocation(loc.latitude, loc.longitude)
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
                    resolveFromLocation(best.latitude, best.longitude)
                }
                if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 15_000L, 500f, listener)
                }
                if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                    locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 15_000L, 500f, listener)
                }
            } catch (_: SecurityException) {
                // Keep device system clock fallback
            }
        }

        onDispose {
            runCatching { locationManager?.removeUpdates(listener) }
        }
    }

    val activeZoneInfo = if (preferGpsZone && gpsZoneInfo != null) {
        gpsZoneInfo!!
    } else {
        systemZoneInfo
    }
    val localZoneId = activeZoneInfo.zoneId

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isLiveClock by remember { mutableStateOf(true) }
    var hourOffsetSlider by remember { mutableFloatStateOf(0f) }
    var searchQuery by remember { mutableStateOf("") }
    var is24HourFormat by remember { mutableStateOf(false) }

    LaunchedEffect(isLiveClock) {
        while (isLiveClock) {
            currentTimeMillis = System.currentTimeMillis()
            delay(1000)
        }
    }

    val simulatedMillis = if (isLiveClock) {
        currentTimeMillis
    } else {
        currentTimeMillis + (hourOffsetSlider * 3600 * 1000).toLong()
    }

    val currentInstant = Instant.ofEpochMilli(simulatedMillis)
    val localZoned = currentInstant.atZone(localZoneId)

    val timeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm:ss" else "hh:mm:ss a", Locale.ENGLISH)
    }
    val shortTimeFormatter = remember(is24HourFormat) {
        DateTimeFormatter.ofPattern(if (is24HourFormat) "HH:mm" else "hh:mm a", Locale.ENGLISH)
    }
    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH)
    }

    val localOffsetSeconds = localZoned.offset.totalSeconds
    val normalizedLocalZone = remember(localZoneId) {
        if (localZoneId.id == "Asia/Calcutta") "Asia/Kolkata" else localZoneId.id
    }

    val filteredZones = remember(searchQuery, normalizedLocalZone, localOffsetSeconds, currentInstant) {
        val others = MajorTenCountryZones.filter { item ->
            val itemZone = runCatching { ZoneId.of(item.zoneIdString) }.getOrNull() ?: return@filter true
            val normItem = if (itemZone.id == "Asia/Calcutta") "Asia/Kolkata" else itemZone.id
            val itemOffset = currentInstant.atZone(itemZone).offset.totalSeconds
            // Hide if timezone matches detected local timezone ID or exact current offset
            normItem != normalizedLocalZone && itemOffset != localOffsetSeconds
        }
        if (searchQuery.isBlank()) {
            others
        } else {
            others.filter {
                it.country.contains(searchQuery, ignoreCase = true) ||
                    it.primaryCity.contains(searchQuery, ignoreCase = true) ||
                    it.abbreviation.contains(searchQuery, ignoreCase = true) ||
                    it.region.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))

        // Main Local Time Card styled in Obsidian Globe / Aurora Frost liquid glass
        val glassShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(glassShape)
                .background(
                    Brush.verticalGradient(
                        colors = if (isLight) {
                            listOf(
                                Color.White.copy(alpha = 0.84f),
                                Color(0xFFEEF2FA).copy(alpha = 0.72f)
                            )
                        } else {
                            listOf(
                                Color(0xFF1A2232).copy(alpha = 0.88f),
                                Color(0xFF0E131D).copy(alpha = 0.94f)
                            )
                        }
                    )
                )
                .border(
                    width = 0.85.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isLight) 0.92f else 0.30f),
                            Color.White.copy(alpha = if (isLight) 0.28f else 0.08f)
                        )
                    ),
                    shape = glassShape
                )
                .testTag("local_time_banner")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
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
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (activeZoneInfo.isFromGps) Icons.Outlined.MyLocation else Icons.Outlined.Public,
                                    contentDescription = "Local Time Zone",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (activeZoneInfo.isFromGps) "GPS DETECTED TIME ZONE" else "DEVICE CLOCK TIME ZONE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.9.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${activeZoneInfo.label} · ${localZoneId.id}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // 12H/24H Toggle with accessible 48.dp touch target
                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(percent = 50))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(bounded = true, color = MaterialTheme.colorScheme.primary)
                            ) { is24HourFormat = !is24HourFormat }
                    ) {
                        Text(
                            text = if (is24HourFormat) "24H" else "12H",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Clock readout + yellow timezone badge matching Image 1
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = localZoned.format(timeFormatter),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.4.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = localZoned.format(dateFormatter),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 50))
                            .background(Color(0xFFFACC15))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${activeZoneInfo.shortBadge} · UTC${localZoned.offset}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = Color(0xFF12161E)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Source Switcher / Detect GPS row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!hasLocationPermission) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable {
                                    permissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                                .testTag("detect_timezone_gps_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.GpsFixed,
                                    contentDescription = "Detect GPS timezone",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Auto-detect via GPS",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    } else if (gpsZoneInfo != null) {
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (preferGpsZone) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { preferGpsZone = true }
                        ) {
                            Text(
                                text = "GPS: ${gpsZoneInfo?.label}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (preferGpsZone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(percent = 50),
                            color = if (!preferGpsZone) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(percent = 50))
                                .clickable { preferGpsZone = false }
                        ) {
                            Text(
                                text = "Device: ${systemZoneInfo.shortBadge}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (!preferGpsZone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        Text(
                            text = "Waiting for GPS fix · Showing device clock (${systemZoneInfo.label})",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Time Converter Scrubber Controls
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isLight) Color.White.copy(alpha = 0.58f) else Color(0xFF0A0D14).copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isLiveClock) "Live Clock Active" else "Scrubbed: ${if (hourOffsetSlider >= 0) "+" else ""}${hourOffsetSlider.toInt()}h",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isLiveClock) MaterialTheme.colorScheme.primary else Color(0xFFFACC15)
                            )
                            if (!isLiveClock) {
                                Button(
                                    onClick = {
                                        isLiveClock = true
                                        hourOffsetSlider = 0f
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text("Reset", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        Slider(
                            value = hourOffsetSlider,
                            onValueChange = {
                                isLiveClock = false
                                hourOffsetSlider = it
                            },
                            valueRange = -12f..12f,
                            steps = 23,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("time_offset_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("-12 hrs", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Now", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("+12 hrs", style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search country, city or timezone…") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = "Search",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(percent = 50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = Color.White.copy(alpha = if (isLight) 0.72f else 0.22f),
                focusedContainerColor = if (isLight) Color.White.copy(alpha = 0.85f) else Color(0xFF141923).copy(alpha = 0.88f),
                unfocusedContainerColor = if (isLight) Color.White.copy(alpha = 0.65f) else Color(0xFF11151E).copy(alpha = 0.74f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("time_search_input")
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Other Countries (${filteredZones.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Local zone hidden",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        PullToRefreshBox(
            isRefreshing = isPullRefreshing,
            onRefresh = {
                scope.launch {
                    isPullRefreshing = true
                    currentTimeMillis = System.currentTimeMillis()
                    systemZoneInfo = LocationTimeZoneResolver.fromSystemDefault()
                    if (hasLocationPermission) {
                        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                        try {
                            val best = lm?.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                ?: lm?.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                                ?: lm?.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                            if (best != null) {
                                resolveFromLocation(best.latitude, best.longitude)
                            }
                        } catch (_: SecurityException) {
                        }
                    }
                    delay(450)
                    isPullRefreshing = false
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 104.dp)
            ) {
                items(filteredZones) { zone ->
                    CountryZoneCard(
                        zone = zone,
                        currentInstant = currentInstant,
                        localZoneId = localZoneId,
                        timeFormatter = shortTimeFormatter,
                        dateFormatter = dateFormatter,
                        isLight = isLight
                    )
                }
            }
        }
    }
}

@Composable
fun CountryZoneCard(
    zone: CountryZone,
    currentInstant: Instant,
    localZoneId: ZoneId,
    timeFormatter: DateTimeFormatter,
    dateFormatter: DateTimeFormatter,
    isLight: Boolean = false
) {
    val targetZoned = remember(zone.zoneIdString, currentInstant) {
        try {
            currentInstant.atZone(ZoneId.of(zone.zoneIdString))
        } catch (_: Exception) {
            currentInstant.atZone(ZoneId.of("UTC"))
        }
    }

    val localZoned = remember(localZoneId, currentInstant) {
        currentInstant.atZone(localZoneId)
    }

    val diffMinutes = remember(targetZoned, localZoned) {
        (targetZoned.offset.totalSeconds - localZoned.offset.totalSeconds) / 60
    }

    val diffText = remember(diffMinutes) {
        if (diffMinutes == 0) {
            "Same time"
        } else {
            val isAhead = diffMinutes > 0
            val abs = kotlin.math.abs(diffMinutes)
            val hours = abs / 60
            val mins = abs % 60
            val sign = if (isAhead) "+" else "-"
            val direction = if (isAhead) "ahead" else "behind"
            if (mins == 0) "$sign${hours}h $direction" else "$sign${hours}h ${mins}m $direction"
        }
    }

    val targetHour = targetZoned.hour
    val isDaytime = targetHour in 6..18
    val isBusinessHour = targetHour in 9..17

    val dayDiffText = remember(targetZoned, localZoned) {
        val diffDays = targetZoned.toLocalDate().toEpochDay() - localZoned.toLocalDate().toEpochDay()
        when {
            diffDays > 0L -> "Tomorrow"
            diffDays < 0L -> "Yesterday"
            else -> "Today"
        }
    }

    val cardShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                Brush.verticalGradient(
                    colors = if (isLight) {
                        listOf(
                            Color.White.copy(alpha = 0.84f),
                            Color(0xFFEEF2FA).copy(alpha = 0.72f)
                        )
                    } else {
                        listOf(
                            Color(0xFF181E2B).copy(alpha = 0.88f),
                            Color(0xFF10141D).copy(alpha = 0.92f)
                        )
                    }
                )
            )
            .border(
                width = 0.75.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (isLight) 0.90f else 0.22f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = cardShape
            )
            .testTag("zone_card_${zone.country.replace(" ", "_")}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = zone.flag,
                    fontSize = 28.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = zone.country,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = zone.abbreviation,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "${zone.primaryCity} · $diffText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isBusinessHour) Color(0xFF34C759) else Color(0xFF8E8E93),
                            modifier = Modifier.size(6.dp)
                        ) {}
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isBusinessHour) "Business Hours" else "Closed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.5.sp,
                                color = if (isBusinessHour) Color(0xFF34C759) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "· $dayDiffText",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isDaytime) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (isDaytime) "Daytime" else "Nighttime",
                        tint = if (isDaytime) Color(0xFFF59E0B) else Color(0xFF8EA8FF),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = targetZoned.format(timeFormatter),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = targetZoned.format(dateFormatter),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
