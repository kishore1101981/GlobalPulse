package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.DirectionsTransit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.LocalCafe
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Weekend
import androidx.compose.material.icons.outlined.Wifi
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.remote.AirportAmenity
import com.example.data.remote.AirportDetailsInfo
import com.example.data.remote.AirportDirectory
import com.example.data.remote.AirportMeta
import com.example.data.remote.AmenityCategory
import com.example.data.remote.LiveAircraftFlight
import com.example.ui.components.livingFluidGlass
import com.example.ui.theme.LocalTravelThemeTokens

@Composable
fun AirportDetailsAndAmenitiesCard(
    nearestAirport: AirportMeta,
    featuredFlight: LiveAircraftFlight?,
    isLight: Boolean,
    flowPhase: Float,
    modifier: Modifier = Modifier,
    expanded: Boolean? = null,
    onToggleExpand: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val tokens = LocalTravelThemeTokens.current
    val route = featuredFlight?.route
    val airportTabs = remember(nearestAirport.iata, route?.originIata, route?.destinationIata) {
        val list = mutableListOf<AirportDetailsInfo>()
        list.add(AirportDirectory.detailsFor(nearestAirport))
        if (route != null) {
            if (!route.originIata.equals(nearestAirport.iata, ignoreCase = true)) {
                list.add(
                    AirportDirectory.detailsForRouteCode(
                        iata = route.originIata,
                        cityFallback = route.originCity,
                        nameFallback = route.originName,
                        countryFallback = route.originCountry.orEmpty()
                    )
                )
            }
            if (!route.destinationIata.equals(nearestAirport.iata, ignoreCase = true) &&
                !route.destinationIata.equals(route.originIata, ignoreCase = true)
            ) {
                list.add(
                    AirportDirectory.detailsForRouteCode(
                        iata = route.destinationIata,
                        cityFallback = route.destinationCity,
                        nameFallback = route.destinationName,
                        countryFallback = route.destinationCountry.orEmpty()
                    )
                )
            }
        }
        list
    }

    var selectedIata by remember(nearestAirport.iata) { mutableStateOf(nearestAirport.iata) }
    val activeInfo = airportTabs.firstOrNull { it.iata == selectedIata } ?: airportTabs.first()
    var selectedCategory by remember { mutableStateOf<AmenityCategory?>(null) }
    var localExpanded by remember { mutableStateOf(true) }
    val isExpanded = expanded ?: localExpanded

    val visibleAmenities = remember(activeInfo, selectedCategory) {
        if (selectedCategory == null) activeInfo.amenities
        else activeInfo.amenities.filter { it.category == selectedCategory }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = tokens.cardShape,
                isLight = isLight,
                accent = tokens.flightAccent,
                interiorAlpha = if (isLight) 0.56f else 0.36f,
                shimmerPhase = flowPhase
            )
            .padding(14.dp)
            .testTag("airport_details_amenities_card"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header row with expand toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
                .clickable {
                    if (onToggleExpand != null) onToggleExpand() else localExpanded = !localExpanded
                },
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
                    color = tokens.flightAccent.copy(alpha = 0.18f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Restaurant,
                            contentDescription = "Airport details and food locations",
                            tint = tokens.flightAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = "${activeInfo.iata} · Airport Details & Food Guide",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activeInfo.name} · ${activeInfo.city}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = if (isExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = if (isExpanded) "Collapse airport details" else "Expand airport details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Airport Switcher pills when a featured route has origin/destination
                if (airportTabs.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        airportTabs.forEach { tab ->
                            val selected = tab.iata == activeInfo.iata
                            Surface(
                                shape = tokens.chipShape,
                                color = if (selected) tokens.flightAccent else MaterialTheme.colorScheme.surface.copy(alpha = 0.52f),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(tokens.chipShape)
                                    .border(
                                        0.8.dp,
                                        if (selected) tokens.flightAccent else MaterialTheme.colorScheme.outlineVariant,
                                        tokens.chipShape
                                    )
                                    .clickable { selectedIata = tab.iata }
                                    .testTag("airport_tab_${tab.iata}")
                            ) {
                                Text(
                                    text = "${tab.iata} · ${tab.city}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Terminal / Wi-Fi / Ground Transit Quick Info Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = if (isLight) 0.72f else 0.45f))
                        .border(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickAirportMetaRow(
                        icon = Icons.Outlined.LocationOn,
                        label = "Terminals",
                        value = activeInfo.terminalsSummary,
                        tint = tokens.flightAccent
                    )
                    QuickAirportMetaRow(
                        icon = Icons.Outlined.Wifi,
                        label = "Wi-Fi",
                        value = activeInfo.wifiInfo,
                        tint = tokens.currencyAccent
                    )
                    QuickAirportMetaRow(
                        icon = Icons.Outlined.DirectionsTransit,
                        label = "Transit",
                        value = activeInfo.transitSummary,
                        tint = tokens.timeAccent
                    )
                }

                // Category filter chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryChip(
                        label = "All (${activeInfo.amenities.size})",
                        selected = selectedCategory == null,
                        accent = tokens.flightAccent,
                        onClick = { selectedCategory = null }
                    )
                    AmenityCategory.entries.forEach { cat ->
                        val count = activeInfo.amenities.count { it.category == cat }
                        if (count > 0) {
                            CategoryChip(
                                label = "${cat.label} ($count)",
                                selected = selectedCategory == cat,
                                accent = tokens.flightAccent,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }

                // Food, Lounge, Transit & Service locations list
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleAmenities.forEachIndexed { idx, amenity ->
                        AmenityLocationRow(
                            amenity = amenity,
                            airportName = activeInfo.name,
                            airportCity = activeInfo.city,
                            isLight = isLight,
                            onOpenMaps = {
                                val query = Uri.encode("${amenity.name}, ${activeInfo.name}, ${activeInfo.city}")
                                val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query")).apply {
                                    setPackage("com.google.android.apps.maps")
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                val fallbackIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
                                ).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching {
                                    context.startActivity(geoIntent)
                                }.onFailure {
                                    runCatching { context.startActivity(fallbackIntent) }
                                }
                            }
                        )
                        if (idx < visibleAmenities.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAirportMetaRow(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier
                .padding(top = 1.dp)
                .size(15.dp)
        )
        Column {
            Text(
                text = "$label: $value",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(percent = 50)
    Surface(
        shape = shape,
        color = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .border(
                0.8.dp,
                if (selected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                shape
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.5.sp
            ),
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun AmenityLocationRow(
    amenity: AirportAmenity,
    airportName: String,
    airportCity: String,
    isLight: Boolean,
    onOpenMaps: () -> Unit
) {
    val (icon, tint) = when (amenity.category) {
        AmenityCategory.FOOD -> Icons.Outlined.LocalCafe to Color(0xFFF59E0B)
        AmenityCategory.LOUNGE -> Icons.Outlined.Weekend to Color(0xFF38BDF8)
        AmenityCategory.TRANSIT -> Icons.Outlined.DirectionsTransit to Color(0xFF34C759)
        AmenityCategory.SERVICES -> Icons.Outlined.LocalMall to Color(0xFFA78BFA)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onOpenMaps)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag("amenity_map_link_${amenity.name.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = tint.copy(alpha = if (isLight) 0.16f else 0.20f),
            modifier = Modifier.size(34.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = amenity.category.label,
                    tint = tint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = amenity.name,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = amenity.hours,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = tint
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Directions,
                    contentDescription = "Open ${amenity.name} in Google Maps",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "${amenity.location} · Open in Maps",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                    modifier = Modifier.size(11.dp)
                )
            }
            Text(
                text = amenity.highlight,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
