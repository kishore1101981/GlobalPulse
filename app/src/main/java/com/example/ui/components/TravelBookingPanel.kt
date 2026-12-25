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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.Hotel
import androidx.compose.material.icons.outlined.LocalTaxi
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Restaurant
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
import com.example.data.model.BookingAppOption
import com.example.data.model.BookingCategory
import com.example.data.model.TravelBookingDirectory
import com.example.ui.theme.LocalTravelThemeTokens

/**
 * Dynamic location-aware Hotel, Cab, and Food bookings panel displayed inside
 * the Flight tab. Updates recommended booking apps automatically whenever the
 * phone's GPS country / city changes.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TravelBookingPanel(
    countryCode: String,
    cityHint: String?,
    isLight: Boolean,
    flowPhase: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tokens = LocalTravelThemeTokens.current
    val bookingSet = remember(countryCode, cityHint) {
        TravelBookingDirectory.forCountry(countryCode = countryCode, cityHint = cityHint)
    }
    var selectedCategory by remember { mutableStateOf(BookingCategory.HOTEL) }

    val cardShape = RoundedCornerShape(26.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .livingFluidGlass(
                shape = cardShape,
                isLight = isLight,
                accent = MaterialTheme.colorScheme.primary,
                interiorAlpha = if (isLight) 0.58f else 0.36f,
                shimmerPhase = flowPhase
            )
            .padding(14.dp)
            .testTag("travel_booking_panel"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header + live location badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Quick Bookings",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Apps adjust automatically to your phone location",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    .border(
                        0.75.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                        RoundedCornerShape(percent = 50)
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp)
                    .testTag("booking_region_badge")
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = "Detected booking region",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = bookingSet.regionLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // 3 primary category buttons: Hotel, Cab, Food
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BookingCategoryButton(
                category = BookingCategory.HOTEL,
                icon = Icons.Outlined.Hotel,
                count = bookingSet.hotels.size,
                selected = selectedCategory == BookingCategory.HOTEL,
                accent = Color(0xFF38BDF8),
                isLight = isLight,
                onClick = { selectedCategory = BookingCategory.HOTEL },
                modifier = Modifier.weight(1f)
            )
            BookingCategoryButton(
                category = BookingCategory.CAB,
                icon = Icons.Outlined.LocalTaxi,
                count = bookingSet.cabs.size,
                selected = selectedCategory == BookingCategory.CAB,
                accent = Color(0xFF22C55E),
                isLight = isLight,
                onClick = { selectedCategory = BookingCategory.CAB },
                modifier = Modifier.weight(1f)
            )
            BookingCategoryButton(
                category = BookingCategory.FOOD,
                icon = Icons.Outlined.Restaurant,
                count = bookingSet.foods.size,
                selected = selectedCategory == BookingCategory.FOOD,
                accent = Color(0xFFF97316),
                isLight = isLight,
                onClick = { selectedCategory = BookingCategory.FOOD },
                modifier = Modifier.weight(1f)
            )
        }

        // Dynamic app buttons for selected category & current region
        AnimatedContent(
            targetState = selectedCategory to bookingSet.countryCode,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
            label = "booking_apps_region_switch"
        ) { (cat, _) ->
            val apps = bookingSet.appsFor(cat)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    apps.forEach { option ->
                        val isInstalled = remember(option.packageName) {
                            TravelBookingDirectory.isAppInstalled(context, option)
                        }
                        BookingAppLinkPill(
                            option = option,
                            isInstalled = isInstalled,
                            isLight = isLight,
                            onClick = { TravelBookingDirectory.openBookingApp(context, option) }
                        )
                    }
                }
                Text(
                    text = "Showing ${apps.size} ${cat.label.lowercase()} apps for ${bookingSet.regionLabel} · Direct links open your installed app or browser — no extra booking apps needed, saving phone storage.",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun BookingCategoryButton(
    category: BookingCategory,
    icon: ImageVector,
    count: Int,
    selected: Boolean,
    accent: Color,
    isLight: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(
                if (selected) accent.copy(alpha = if (isLight) 0.22f else 0.26f)
                else MaterialTheme.colorScheme.surface.copy(alpha = if (isLight) 0.65f else 0.35f)
            )
            .border(
                width = if (selected) 1.2.dp else 0.75.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 8.dp)
            .testTag("booking_category_${category.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "${category.label} bookings",
            tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${category.label} ($count)",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = 11.5.sp
            ),
            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
private fun BookingAppLinkPill(
    option: BookingAppOption,
    isInstalled: Boolean,
    isLight: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Surface(
        shape = shape,
        color = if (isLight) Color.White.copy(alpha = 0.88f) else Color(0xFF141B29).copy(alpha = 0.88f),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(shape)
            .border(
                width = 0.85.dp,
                color = option.brandColor.copy(alpha = if (isLight) 0.45f else 0.65f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("booking_app_${option.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(option.brandColor)
            )
            Column {
                Text(
                    text = option.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = if (isInstalled) "${option.badge} · App" else "${option.badge} · Web",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                    color = if (isInstalled) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                contentDescription = if (isInstalled) "Open ${option.name} app" else "Open ${option.name} in browser",
                tint = if (isInstalled) Color(0xFF16A34A) else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
