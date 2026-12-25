package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class SeasonalOrnament {
    CHRISTMAS_BEANIE,
    NEW_YEAR_PARTY_HAT,
    VALENTINE_HEART,
    WINTER_SNOWFLAKE,
    SPRING_BLOSSOM,
    SUMMER_SUN,
    AUTUMN_LEAF,
    HALLOWEEN_HAT,
    DIWALI_STAR
}

object SeasonalCalendar {
    fun currentOrnament(calendar: Calendar = Calendar.getInstance()): SeasonalOrnament {
        val month = calendar.get(Calendar.MONTH) + 1 // 1..12
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return when {
            (month == 12 && day in 15..26) -> SeasonalOrnament.CHRISTMAS_BEANIE
            (month == 12 && day >= 27) || (month == 1 && day <= 5) -> SeasonalOrnament.NEW_YEAR_PARTY_HAT
            (month == 2 && day in 12..16) -> SeasonalOrnament.VALENTINE_HEART
            month == 1 || month == 2 -> SeasonalOrnament.WINTER_SNOWFLAKE
            month in 3..5 -> SeasonalOrnament.SPRING_BLOSSOM
            month in 6..8 -> SeasonalOrnament.SUMMER_SUN
            month == 10 && day >= 20 -> SeasonalOrnament.HALLOWEEN_HAT
            month == 11 && day in 1..15 -> SeasonalOrnament.DIWALI_STAR
            else -> SeasonalOrnament.AUTUMN_LEAF
        }
    }

    fun descriptionFor(ornament: SeasonalOrnament): String = when (ornament) {
        SeasonalOrnament.CHRISTMAS_BEANIE -> "Christmas Santa beanie hat"
        SeasonalOrnament.NEW_YEAR_PARTY_HAT -> "New Year party hat"
        SeasonalOrnament.VALENTINE_HEART -> "Valentine heart"
        SeasonalOrnament.WINTER_SNOWFLAKE -> "Winter snowflake"
        SeasonalOrnament.SPRING_BLOSSOM -> "Spring blossom"
        SeasonalOrnament.SUMMER_SUN -> "Summer sun"
        SeasonalOrnament.AUTUMN_LEAF -> "Autumn leaf"
        SeasonalOrnament.HALLOWEEN_HAT -> "Halloween witch hat"
        SeasonalOrnament.DIWALI_STAR -> "Festival diya star"
    }
}

/**
 * Renders the "WorldPulse" title with a lightweight, zero-asset seasonal ornament
 * perched on top of the first letter ("W"). On Christmas (Dec 15–26) a red-and-white
 * Santa beanie hat with pom-pom sits directly on the "W".
 */
@Composable
fun SeasonalBrandTitle(
    text: String = "WorldPulse",
    style: TextStyle,
    color: Color,
    ornamentSize: Dp = 20.dp,
    offsetX: Dp = (-6).dp,
    offsetY: Dp = (-7).dp,
    textAlign: TextAlign = TextAlign.Start,
    textTestTag: String = "brand_title_worldpulse",
    modifier: Modifier = Modifier
) {
    val ornament = remember { SeasonalCalendar.currentOrnament() }

    Box(modifier = modifier) {
        Text(
            text = text,
            style = style,
            color = color,
            textAlign = textAlign,
            modifier = Modifier.testTag(textTestTag)
        )
        Canvas(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = offsetX, y = offsetY)
                .size(ornamentSize)
                .testTag("seasonal_title_ornament_${ornament.name.lowercase()}")
        ) {
            when (ornament) {
                SeasonalOrnament.CHRISTMAS_BEANIE -> drawSantaBeanieHat()
                SeasonalOrnament.NEW_YEAR_PARTY_HAT -> drawPartyHat()
                SeasonalOrnament.VALENTINE_HEART -> drawHeart()
                SeasonalOrnament.WINTER_SNOWFLAKE -> drawSnowflake()
                SeasonalOrnament.SPRING_BLOSSOM -> drawBlossom()
                SeasonalOrnament.SUMMER_SUN -> drawSun()
                SeasonalOrnament.AUTUMN_LEAF -> drawAutumnLeaf()
                SeasonalOrnament.HALLOWEEN_HAT -> drawWitchHat()
                SeasonalOrnament.DIWALI_STAR -> drawFestivalStar()
            }
        }
    }
}

private fun DrawScope.drawSantaBeanieHat() {
    val w = size.width
    val h = size.height
    rotate(degrees = -18f, pivot = Offset(w * 0.48f, h * 0.72f)) {
        // Red curved knit hat body
        val hatBody = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            cubicTo(w * 0.18f, h * 0.22f, w * 0.56f, h * 0.10f, w * 0.88f, h * 0.42f)
            cubicTo(w * 0.76f, h * 0.44f, w * 0.68f, h * 0.56f, w * 0.74f, h * 0.72f)
            close()
        }
        drawPath(path = hatBody, color = Color(0xFFDC2626))

        // Subtle highlight fold on the red hat
        val highlight = Path().apply {
            moveTo(w * 0.28f, h * 0.62f)
            quadraticTo(w * 0.42f, h * 0.28f, w * 0.68f, h * 0.34f)
        }
        drawPath(
            path = highlight,
            color = Color(0xFFF87171).copy(alpha = 0.65f),
            style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
        )

        // Fluffy white beanie brim
        drawRoundRect(
            color = Color(0xFFF8FAFC),
            topLeft = Offset(w * 0.08f, h * 0.66f),
            size = Size(w * 0.72f, h * 0.23f),
            cornerRadius = CornerRadius(h * 0.12f, h * 0.12f)
        )
        drawRoundRect(
            color = Color(0xFFCBD5E1).copy(alpha = 0.65f),
            topLeft = Offset(w * 0.08f, h * 0.66f),
            size = Size(w * 0.72f, h * 0.23f),
            cornerRadius = CornerRadius(h * 0.12f, h * 0.12f),
            style = Stroke(width = 0.8.dp.toPx())
        )

        // Soft white pom-pom at the drooping tip
        drawCircle(
            color = Color(0xFFFFFFFF),
            radius = w * 0.13f,
            center = Offset(w * 0.88f, h * 0.46f)
        )
        drawCircle(
            color = Color(0xFFCBD5E1).copy(alpha = 0.55f),
            radius = w * 0.13f,
            center = Offset(w * 0.88f, h * 0.46f),
            style = Stroke(width = 0.6.dp.toPx())
        )
    }
}

private fun DrawScope.drawPartyHat() {
    val w = size.width
    val h = size.height
    rotate(degrees = -16f, pivot = Offset(w * 0.5f, h * 0.8f)) {
        val cone = Path().apply {
            moveTo(w * 0.18f, h * 0.84f)
            lineTo(w * 0.50f, h * 0.14f)
            lineTo(w * 0.82f, h * 0.84f)
            close()
        }
        drawPath(cone, Color(0xFFF59E0B))
        drawLine(Color(0xFFFEF3C7), Offset(w * 0.30f, h * 0.58f), Offset(w * 0.70f, h * 0.58f), strokeWidth = w * 0.09f)
        drawCircle(Color(0xFF38BDF8), radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.14f))
    }
}

private fun DrawScope.drawHeart() {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.5f, h * 0.86f)
        cubicTo(w * 0.08f, h * 0.58f, w * 0.06f, h * 0.18f, w * 0.36f, h * 0.22f)
        cubicTo(w * 0.46f, h * 0.24f, w * 0.5f, h * 0.36f, w * 0.5f, h * 0.36f)
        cubicTo(w * 0.5f, h * 0.36f, w * 0.54f, h * 0.24f, w * 0.64f, h * 0.22f)
        cubicTo(w * 0.94f, h * 0.18f, w * 0.92f, h * 0.58f, w * 0.5f, h * 0.86f)
        close()
    }
    drawPath(path, Color(0xFFEF4444))
}

private fun DrawScope.drawSnowflake() {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.40f
    for (i in 0 until 6) {
        val angle = i * (PI / 3.0)
        val end = Offset(c.x + (cos(angle) * r).toFloat(), c.y + (sin(angle) * r).toFloat())
        drawLine(Color(0xFF7DD3FC), c, end, strokeWidth = size.minDimension * 0.09f, cap = StrokeCap.Round)
    }
    drawCircle(Color.White, radius = size.minDimension * 0.12f, center = c)
}

private fun DrawScope.drawBlossom() {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.26f
    for (i in 0 until 5) {
        val angle = i * (2.0 * PI / 5.0)
        val p = Offset(c.x + (cos(angle) * r).toFloat(), c.y + (sin(angle) * r).toFloat())
        drawCircle(Color(0xFFF472B6), radius = size.minDimension * 0.18f, center = p)
    }
    drawCircle(Color(0xFFFDE047), radius = size.minDimension * 0.13f, center = c)
}

private fun DrawScope.drawSun() {
    val c = Offset(size.width / 2f, size.height / 2f)
    val inner = size.minDimension * 0.24f
    val outer = size.minDimension * 0.44f
    for (i in 0 until 8) {
        val angle = i * (PI / 4.0)
        val p1 = Offset(c.x + (cos(angle) * inner).toFloat(), c.y + (sin(angle) * inner).toFloat())
        val p2 = Offset(c.x + (cos(angle) * outer).toFloat(), c.y + (sin(angle) * outer).toFloat())
        drawLine(Color(0xFFFBBF24), p1, p2, strokeWidth = size.minDimension * 0.09f, cap = StrokeCap.Round)
    }
    drawCircle(Color(0xFFF59E0B), radius = size.minDimension * 0.22f, center = c)
}

private fun DrawScope.drawAutumnLeaf() {
    val w = size.width
    val h = size.height
    rotate(degrees = -18f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.10f)
            quadraticTo(w * 0.90f, h * 0.42f, w * 0.5f, h * 0.88f)
            quadraticTo(w * 0.10f, h * 0.42f, w * 0.5f, h * 0.10f)
            close()
        }
        drawPath(path, Color(0xFFEA580C))
        drawLine(Color(0xFFFDBA74), Offset(w * 0.5f, h * 0.26f), Offset(w * 0.5f, h * 0.90f), strokeWidth = w * 0.06f)
    }
}

private fun DrawScope.drawWitchHat() {
    val w = size.width
    val h = size.height
    rotate(degrees = -14f, pivot = Offset(w * 0.5f, h * 0.8f)) {
        drawRoundRect(
            color = Color(0xFF312E81),
            topLeft = Offset(w * 0.06f, h * 0.72f),
            size = Size(w * 0.88f, h * 0.16f),
            cornerRadius = CornerRadius(h * 0.08f, h * 0.08f)
        )
        val cone = Path().apply {
            moveTo(w * 0.22f, h * 0.74f)
            lineTo(w * 0.52f, h * 0.10f)
            lineTo(w * 0.78f, h * 0.74f)
            close()
        }
        drawPath(cone, Color(0xFF4C1D95))
        drawLine(Color(0xFFF97316), Offset(w * 0.24f, h * 0.66f), Offset(w * 0.76f, h * 0.66f), strokeWidth = h * 0.10f)
    }
}

private fun DrawScope.drawFestivalStar() {
    val c = Offset(size.width / 2f, size.height / 2f)
    val outer = size.minDimension * 0.44f
    val inner = size.minDimension * 0.17f
    val path = Path()
    for (i in 0 until 8) {
        val r = if (i % 2 == 0) outer else inner
        val angle = i * (PI / 4.0) - PI / 2.0
        val pt = Offset(c.x + (cos(angle) * r).toFloat(), c.y + (sin(angle) * r).toFloat())
        if (i == 0) path.moveTo(pt.x, pt.y) else path.lineTo(pt.x, pt.y)
    }
    path.close()
    drawPath(path, Color(0xFFFBBF24))
    drawCircle(Color(0xFFFFFBEB), radius = size.minDimension * 0.10f, center = c)
}
