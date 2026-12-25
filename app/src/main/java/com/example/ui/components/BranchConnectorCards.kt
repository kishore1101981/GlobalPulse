package com.example.ui.components

import androidx.compose.animation.animateContentSize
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CurrencyMeta
import com.example.data.model.LanguageOption
import com.example.ui.theme.LocalTravelThemeTokens
import java.util.Locale

data class DestinationLocalHints(
    val currencyCode: String,
    val languageCode: String,
    val greetingHint: String
)

fun resolveDestinationHints(countryName: String, cityName: String = ""): DestinationLocalHints {
    val c = countryName.trim().lowercase(Locale.ROOT)
    val city = cityName.trim().lowercase(Locale.ROOT)
    return when {
        c.contains("india") -> {
            val greeting = when {
                city.contains("chennai") || city.contains("coimbatore") ||
                    city.contains("madurai") || city.contains("tiruchirappalli") -> "Vanakkam · Hindi & Local"
                else -> "Namaste · Hindi Voice"
            }
            DestinationLocalHints("INR", "hi", greeting)
        }
        c.contains("singapore") -> DestinationLocalHints("SGD", "zh", "Ni Hao · Mandarin / EN")
        c.contains("malaysia") -> DestinationLocalHints("MYR", "en", "Selamat Datang · EN")
        c.contains("thailand") -> DestinationLocalHints("THB", "th", "Sawasdee · Thai Voice")
        c.contains("sri lanka") -> DestinationLocalHints("LKR", "en", "Ayubowan · EN")
        c == "uae" || c.contains("emirates") -> DestinationLocalHints("AED", "en", "Marhaba · Local Guide")
        c.contains("qatar") -> DestinationLocalHints("QAR", "en", "Ahlan · Doha Guide")
        c.contains("saudi") -> DestinationLocalHints("SAR", "en", "Ahlan · Riyadh Guide")
        c.contains("kuwait") -> DestinationLocalHints("KWD", "en", "Marhaba · Kuwait FX")
        c.contains("oman") -> DestinationLocalHints("OMR", "en", "Marhaba · Muscat FX")
        c.contains("bahrain") -> DestinationLocalHints("BHD", "en", "Marhaba · Manama FX")
        c.contains("united kingdom") || c == "uk" -> DestinationLocalHints("GBP", "en", "London · British EN")
        c.contains("france") -> DestinationLocalHints("EUR", "fr", "Bonjour · French")
        c.contains("germany") -> DestinationLocalHints("EUR", "de", "Hallo · German")
        c.contains("italy") -> DestinationLocalHints("EUR", "it", "Ciao · Italian")
        c.contains("spain") -> DestinationLocalHints("EUR", "es", "Hola · Spanish")
        c.contains("mexico") -> DestinationLocalHints("MXN", "es", "Hola · Spanish")
        c.contains("portugal") -> DestinationLocalHints("EUR", "pt", "Olá · Portuguese")
        c.contains("brazil") -> DestinationLocalHints("BRL", "pt", "Olá · Portuguese")
        c.contains("switzerland") -> DestinationLocalHints("CHF", "de", "Grüezi · German / FR")
        c.contains("japan") -> DestinationLocalHints("JPY", "ja", "Konnichiwa · Japanese")
        c.contains("korea") -> DestinationLocalHints("KRW", "ko", "Annyeong · Korean")
        c.contains("china") -> DestinationLocalHints("CNY", "zh", "Ni Hao · Mandarin")
        c.contains("hong kong") -> DestinationLocalHints("HKD", "zh", "Nei Hou · Chinese")
        c.contains("taiwan") -> DestinationLocalHints("TWD", "zh", "Ni Hao · Mandarin")
        c.contains("australia") -> DestinationLocalHints("AUD", "en", "G'day · Australian EN")
        c.contains("new zealand") -> DestinationLocalHints("NZD", "en", "Kia Ora · English")
        c.contains("canada") -> DestinationLocalHints("CAD", "fr", "Bonjour · EN / French")
        c.contains("usa") || c.contains("united states") -> DestinationLocalHints("USD", "es", "English & Spanish")
        c.contains("indonesia") -> DestinationLocalHints("IDR", "en", "Halo · Bali / Jakarta")
        c.contains("vietnam") -> DestinationLocalHints("VND", "en", "Xin Chào · Travel EN")
        c.contains("philippines") -> DestinationLocalHints("PHP", "en", "Mabuhay · English")
        c.contains("nepal") -> DestinationLocalHints("NPR", "hi", "Namaste · Hindi / Nepali")
        c.contains("bangladesh") -> DestinationLocalHints("BDT", "hi", "Nomoshkar · Regional")
        c.contains("turkey") -> DestinationLocalHints("TRY", "en", "Merhaba · Travel EN")
        c.contains("south africa") -> DestinationLocalHints("ZAR", "en", "Howzit · English")
        c.contains("sweden") -> DestinationLocalHints("SEK", "en", "Hej · Travel EN")
        c.contains("norway") -> DestinationLocalHints("NOK", "en", "Hei · Travel EN")
        c.contains("denmark") -> DestinationLocalHints("DKK", "en", "Hej · Travel EN")
        c.contains("poland") -> DestinationLocalHints("PLN", "de", "Cześć · Regional")
        c.contains("argentina") -> DestinationLocalHints("ARS", "es", "Hola · Spanish")
        c.contains("chile") -> DestinationLocalHints("CLP", "es", "Hola · Spanish")
        c.contains("colombia") -> DestinationLocalHints("COP", "es", "Hola · Spanish")
        c.contains("peru") -> DestinationLocalHints("PEN", "es", "Hola · Spanish")
        else -> {
            val matchedCurrency = CurrencyMeta.supported.firstOrNull {
                it.country.lowercase(Locale.ROOT).contains(c) && c.isNotBlank()
            }?.code ?: "USD"
            DestinationLocalHints(matchedCurrency, "en", "Local Currency & Voice")
        }
    }
}

/**
 * Node-to-node curved connector branching from a single query/destination node
 * smoothly into two related destination tools: "Convert Currency" and "Translate Locally".
 */
@Composable
fun DestinationBranchConnectorCard(
    queryNodeLabel: String,
    countryName: String,
    cityName: String = "",
    onConvertCurrency: (String) -> Unit,
    onTranslateLocally: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val tokens = LocalTravelThemeTokens.current
    val hints = remember(countryName, cityName) {
        resolveDestinationHints(countryName = countryName, cityName = cityName)
    }
    val currencyMeta = remember(hints.currencyCode) { CurrencyMeta.byCode(hints.currencyCode) }
    val languageMeta = remember(hints.languageCode) { LanguageOption.byCode(hints.languageCode) }

    var targetProgress by remember(queryNodeLabel) { mutableFloatStateOf(0f) }
    LaunchedEffect(queryNodeLabel) {
        targetProgress = 1f
    }
    val drawFraction by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "branch_connector_draw"
    )

    val primary = MaterialTheme.colorScheme.primary
    val currencyAccent = tokens.currencyAccent
    val translateAccent = MaterialTheme.colorScheme.tertiary
    val surface = MaterialTheme.colorScheme.surface
    val outline = MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
            .testTag("destination_branch_connector"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Parent Query Node Pill
        Surface(
            shape = RoundedCornerShape(50),
            color = primary.copy(alpha = 0.13f),
            modifier = Modifier
                .border(0.9.dp, primary.copy(alpha = 0.45f), RoundedCornerShape(50))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(primary)
                )
                Icon(
                    imageVector = Icons.Outlined.Place,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = queryNodeLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Subtle Curved Node-to-Node Connector Lines (Cubic Bézier Splines)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val leftX = w * 0.245f
            val rightX = w * 0.755f

            val leftFull = Path().apply {
                moveTo(cx, 0f)
                cubicTo(
                    cx, h * 0.54f,
                    leftX, h * 0.42f,
                    leftX, h
                )
            }
            val rightFull = Path().apply {
                moveTo(cx, 0f)
                cubicTo(
                    cx, h * 0.54f,
                    rightX, h * 0.42f,
                    rightX, h
                )
            }

            val leftTrimmed = Path()
            val rightTrimmed = Path()
            val leftMeasure = PathMeasure().apply { setPath(leftFull, false) }
            val rightMeasure = PathMeasure().apply { setPath(rightFull, false) }
            leftMeasure.getSegment(0f, leftMeasure.length * drawFraction, leftTrimmed, true)
            rightMeasure.getSegment(0f, rightMeasure.length * drawFraction, rightTrimmed, true)

            // Subtle ambient glow under the connector curves
            drawPath(
                path = leftTrimmed,
                color = currencyAccent.copy(alpha = 0.16f),
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = rightTrimmed,
                color = translateAccent.copy(alpha = 0.16f),
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )

            // Crisp curved node-to-node splines
            drawPath(
                path = leftTrimmed,
                brush = Brush.verticalGradient(
                    colors = listOf(primary.copy(alpha = 0.65f), currencyAccent.copy(alpha = 0.80f))
                ),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = rightTrimmed,
                brush = Brush.verticalGradient(
                    colors = listOf(primary.copy(alpha = 0.65f), translateAccent.copy(alpha = 0.80f))
                ),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Top origin anchor dot
            drawCircle(
                color = primary,
                radius = 3.2.dp.toPx(),
                center = Offset(cx, 2.dp.toPx())
            )
            if (drawFraction > 0.85f) {
                val dotAlpha = ((drawFraction - 0.85f) / 0.15f).coerceIn(0f, 1f)
                drawCircle(
                    color = currencyAccent.copy(alpha = dotAlpha),
                    radius = 3.2.dp.toPx(),
                    center = Offset(leftX, h - 2.dp.toPx())
                )
                drawCircle(
                    color = translateAccent.copy(alpha = dotAlpha),
                    radius = 3.2.dp.toPx(),
                    center = Offset(rightX, h - 2.dp.toPx())
                )
            }
        }

        // Branched Child Action Cards: "Convert Currency" & "Translate Locally"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BranchActionCard(
                title = "Convert Currency",
                headline = "${currencyMeta.flag} ${currencyMeta.code} (${currencyMeta.symbol})",
                subtitle = currencyMeta.name,
                accent = currencyAccent,
                surfaceColor = surface.copy(alpha = 0.88f),
                outlineColor = outline,
                icon = Icons.Outlined.CurrencyExchange,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onConvertCurrency(currencyMeta.code)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("branch_convert_currency_card")
            )

            BranchActionCard(
                title = "Translate Locally",
                headline = "${languageMeta.label} (${languageMeta.shortCode})",
                subtitle = hints.greetingHint,
                accent = translateAccent,
                surfaceColor = surface.copy(alpha = 0.88f),
                outlineColor = outline,
                icon = Icons.Outlined.Translate,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTranslateLocally(languageMeta.code)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("branch_translate_locally_card")
            )
        }
    }
}

@Composable
private fun BranchActionCard(
    title: String,
    headline: String,
    subtitle: String,
    accent: Color,
    surfaceColor: Color,
    outlineColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = surfaceColor,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.5.sp
                        ),
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Open $title",
                    tint = accent.copy(alpha = 0.8f),
                    modifier = Modifier.size(13.dp)
                )
            }

            Text(
                text = headline,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
