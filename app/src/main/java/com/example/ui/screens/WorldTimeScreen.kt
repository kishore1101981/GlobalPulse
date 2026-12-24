package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Brightness4
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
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
    CountryZone("India", "🇮🇳", "New Delhi / Mumbai", "Asia/Kolkata", "IST", "Asia"),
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

@Composable
fun WorldTimeScreen(
    modifier: Modifier = Modifier
) {
    // Current system time zone
    val localZoneId = remember {
        try {
            ZoneId.systemDefault()
        } catch (e: Exception) {
            ZoneId.of("Asia/Kolkata")
        }
    }

    var currentTimeMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var isLiveClock by remember { mutableStateOf(true) }
    var hourOffsetSlider by remember { mutableFloatStateOf(0f) }
    var searchQuery by remember { mutableStateOf("") }
    var is24HourFormat by remember { mutableStateOf(false) }

    // Ticking clock effect when in live mode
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
        if (is24HourFormat) {
            DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ENGLISH)
        } else {
            DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH)
        }
    }

    val shortTimeFormatter = remember(is24HourFormat) {
        if (is24HourFormat) {
            DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH)
        } else {
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH)
        }
    }

    val dateFormatter = remember {
        DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.ENGLISH)
    }

    val filteredZones = remember(searchQuery) {
        if (searchQuery.isBlank()) {
            MajorTenCountryZones
        } else {
            MajorTenCountryZones.filter {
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
        Spacer(modifier = Modifier.height(8.dp))

        // Main Local Device Time Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("local_time_banner"),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
            ),
            shape = RoundedCornerShape(18.dp)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.20f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Public,
                                    contentDescription = "Local Time Zone",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "CURRENT LOCAL TIME ZONE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = localZoneId.id,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(percent = 50),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        modifier = Modifier.clickable { is24HourFormat = !is24HourFormat }
                    ) {
                        Text(
                            text = if (is24HourFormat) "24H" else "12H",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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
                                letterSpacing = 0.5.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = localZoned.format(dateFormatter),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val offset = localZoned.offset
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.70f)
                    ) {
                        Text(
                            text = "UTC $offset",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Time Converter Scrubber Controls
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f),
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
                                color = if (isLiveClock) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                            )

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (!isLiveClock) {
                                    Button(
                                        onClick = {
                                            isLiveClock = true
                                            hourOffsetSlider = 0f
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        Text("Reset to Now", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp))
                                    }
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

        // Search Bar for Countries / Timezones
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
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("time_search_input")
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Country List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            items(filteredZones) { zone ->
                CountryZoneCard(
                    zone = zone,
                    currentInstant = currentInstant,
                    localZoneId = localZoneId,
                    timeFormatter = shortTimeFormatter,
                    dateFormatter = dateFormatter
                )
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
    dateFormatter: DateTimeFormatter
) {
    val targetZoned = remember(zone.zoneIdString, currentInstant) {
        try {
            currentInstant.atZone(ZoneId.of(zone.zoneIdString))
        } catch (e: Exception) {
            currentInstant.atZone(ZoneId.of("UTC"))
        }
    }

    val localZoned = remember(localZoneId, currentInstant) {
        currentInstant.atZone(localZoneId)
    }

    // Relative difference in minutes
    val diffMinutes = remember(targetZoned, localZoned) {
        val targetSeconds = targetZoned.offset.totalSeconds
        val localSeconds = localZoned.offset.totalSeconds
        (targetSeconds - localSeconds) / 60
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
        val targetDay = targetZoned.dayOfYear
        val localDay = localZoned.dayOfYear
        when (targetDay - localDay) {
            1 -> "Tomorrow"
            -1 -> "Yesterday"
            else -> "Today"
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("zone_card_${zone.country.replace(" ", "_")}"),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f)
        ),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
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
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                text = zone.abbreviation,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = "${zone.primaryCity} • $diffText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isBusinessHour) Color(0xFF2E7D32) else Color(0xFF757575),
                            modifier = Modifier.size(6.dp)
                        ) {}
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isBusinessHour) "Business Hours" else "Closed",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                color = if (isBusinessHour) Color(0xFF2E7D32) else Color(0xFF757575)
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• $dayDiffText",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Right side: formatted time and Day/Night Icon
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isDaytime) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = if (isDaytime) "Daytime" else "Nighttime",
                        tint = if (isDaytime) Color(0xFFF57C00) else Color(0xFF5C6BC0),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = targetZoned.format(timeFormatter),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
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
