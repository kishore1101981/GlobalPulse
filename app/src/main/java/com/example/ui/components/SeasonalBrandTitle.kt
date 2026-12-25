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

object SeasonalCalendar {
    fun currentEvent(calendar: Calendar = Calendar.getInstance()): SeasonalEventInfo =
        GlobalSeasonalCalendar.currentEvent(calendar)

    fun currentOrnament(calendar: Calendar = Calendar.getInstance()): SeasonalOrnament =
        GlobalSeasonalCalendar.currentEvent(calendar).ornament

    fun descriptionFor(ornament: SeasonalOrnament): String = when (ornament) {
        SeasonalOrnament.CHRISTMAS_BEANIE -> "Christmas Santa beanie hat"
        SeasonalOrnament.NEW_YEAR_PARTY_HAT -> "New Year party hat"
        SeasonalOrnament.VALENTINE_HEART -> "Valentine heart"
        SeasonalOrnament.CHINESE_LANTERN -> "Chinese red lantern"
        SeasonalOrnament.PONGAL_KITE -> "Festival kite"
        SeasonalOrnament.INDIA_TRICOLOR -> "Indian tricolor emblem"
        SeasonalOrnament.HOLI_SPLASH -> "Holi color splash"
        SeasonalOrnament.SHAMROCK -> "Lucky shamrock"
        SeasonalOrnament.SAKURA_BLOSSOM -> "Japanese sakura cherry blossom"
        SeasonalOrnament.SONGKRAN_DROP -> "Songkran water droplet"
        SeasonalOrnament.EARTH_LEAF -> "Earth Day green leaf"
        SeasonalOrnament.DRAGON_WAVE -> "Dragon Boat festival wave"
        SeasonalOrnament.TANABATA_STAR -> "Tanabata wish star"
        SeasonalOrnament.SUMMER_SUN -> "Summer sun"
        SeasonalOrnament.MONSOON_DROP -> "Monsoon raindrop"
        SeasonalOrnament.MID_AUTUMN_MOON -> "Mid-Autumn full moon"
        SeasonalOrnament.EID_CRESCENT -> "Eid crescent moon and star"
        SeasonalOrnament.COMPASS_STAR -> "World Tourism compass star"
        SeasonalOrnament.HALLOWEEN_HAT -> "Halloween witch hat"
        SeasonalOrnament.DIWALI_DIYA -> "Diwali glowing diya lamp"
        SeasonalOrnament.MAPLE_LEAF -> "Japanese momiji maple leaf"
        SeasonalOrnament.WINTER_SNOWFLAKE -> "Winter snowflake"
        SeasonalOrnament.SPRING_BLOSSOM -> "Spring blossom"
        SeasonalOrnament.AUTUMN_LEAF -> "Autumn leaf"
    }
}

/**
 * Renders the "WorldPulse" title with a zero-asset seasonal/cultural ornament
 * perched on top of the first letter ("W") matching [GlobalSeasonalCalendar].
 */
@Composable
fun SeasonalBrandTitle(
    text: String = "WorldPulse",
    style: TextStyle,
    color: Color,
    event: SeasonalEventInfo = remember { GlobalSeasonalCalendar.currentEvent() },
    ornamentSize: Dp = 20.dp,
    offsetX: Dp = (-6).dp,
    offsetY: Dp = (-7).dp,
    textAlign: TextAlign = TextAlign.Start,
    textTestTag: String = "brand_title_worldpulse",
    modifier: Modifier = Modifier
) {
    val ornament = event.ornament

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
                SeasonalOrnament.CHINESE_LANTERN -> drawChineseLantern()
                SeasonalOrnament.PONGAL_KITE -> drawFestivalKite()
                SeasonalOrnament.INDIA_TRICOLOR -> drawIndiaTricolor()
                SeasonalOrnament.HOLI_SPLASH -> drawHoliSplash()
                SeasonalOrnament.SHAMROCK -> drawShamrock()
                SeasonalOrnament.SAKURA_BLOSSOM -> drawBlossom(Color(0xFFF9A8D4), Color(0xFFFDE047))
                SeasonalOrnament.SPRING_BLOSSOM -> drawBlossom(Color(0xFFF472B6), Color(0xFFFDE047))
                SeasonalOrnament.SONGKRAN_DROP -> drawWaterDrop(Color(0xFF38BDF8), Color(0xFFE0F2FE))
                SeasonalOrnament.MONSOON_DROP -> drawWaterDrop(Color(0xFF0EA5E9), Color(0xFFBAE6FD))
                SeasonalOrnament.EARTH_LEAF -> drawGreenLeaf()
                SeasonalOrnament.DRAGON_WAVE -> drawDragonWave()
                SeasonalOrnament.TANABATA_STAR -> drawFestivalStar(Color(0xFF38BDF8), Color(0xFFFDE047))
                SeasonalOrnament.SUMMER_SUN -> drawSun()
                SeasonalOrnament.MID_AUTUMN_MOON -> drawFullMoon()
                SeasonalOrnament.EID_CRESCENT -> drawEidCrescent()
                SeasonalOrnament.COMPASS_STAR -> drawFestivalStar(Color(0xFF0EA5E9), Color(0xFFFFFFFF))
                SeasonalOrnament.HALLOWEEN_HAT -> drawWitchHat()
                SeasonalOrnament.DIWALI_DIYA -> drawDiwaliDiya()
                SeasonalOrnament.MAPLE_LEAF -> drawAutumnLeaf(Color(0xFFDC2626), Color(0xFFFCA5A5))
                SeasonalOrnament.AUTUMN_LEAF -> drawAutumnLeaf(Color(0xFFEA580C), Color(0xFFFDBA74))
                SeasonalOrnament.WINTER_SNOWFLAKE -> drawSnowflake()
            }
        }
    }
}

private fun DrawScope.drawSantaBeanieHat() {
    val w = size.width
    val h = size.height
    rotate(degrees = -18f, pivot = Offset(w * 0.48f, h * 0.72f)) {
        val hatBody = Path().apply {
            moveTo(w * 0.14f, h * 0.72f)
            cubicTo(w * 0.18f, h * 0.22f, w * 0.56f, h * 0.10f, w * 0.88f, h * 0.42f)
            cubicTo(w * 0.76f, h * 0.44f, w * 0.68f, h * 0.56f, w * 0.74f, h * 0.72f)
            close()
        }
        drawPath(path = hatBody, color = Color(0xFFDC2626))
        val highlight = Path().apply {
            moveTo(w * 0.28f, h * 0.62f)
            quadraticTo(w * 0.42f, h * 0.28f, w * 0.68f, h * 0.34f)
        }
        drawPath(
            path = highlight,
            color = Color(0xFFF87171).copy(alpha = 0.65f),
            style = Stroke(width = w * 0.08f, cap = StrokeCap.Round)
        )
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
        drawCircle(
            color = Color.White,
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

private fun DrawScope.drawChineseLantern() {
    val w = size.width
    val h = size.height
    drawLine(Color(0xFFFACC15), Offset(w * 0.5f, h * 0.06f), Offset(w * 0.5f, h * 0.22f), strokeWidth = w * 0.07f)
    drawOval(Color(0xFFDC2626), topLeft = Offset(w * 0.18f, h * 0.22f), size = Size(w * 0.64f, h * 0.52f))
    drawOval(Color(0xFFFACC15), topLeft = Offset(w * 0.32f, h * 0.22f), size = Size(w * 0.36f, h * 0.52f), style = Stroke(width = w * 0.05f))
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.34f, h * 0.18f), Size(w * 0.32f, h * 0.08f), CornerRadius(2f, 2f))
    drawRoundRect(Color(0xFFFACC15), Offset(w * 0.34f, h * 0.71f), Size(w * 0.32f, h * 0.08f), CornerRadius(2f, 2f))
    drawLine(Color(0xFFFACC15), Offset(w * 0.5f, h * 0.79f), Offset(w * 0.5f, h * 0.94f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
}

private fun DrawScope.drawFestivalKite() {
    val w = size.width
    val h = size.height
    rotate(degrees = -14f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        val kite = Path().apply {
            moveTo(w * 0.5f, h * 0.10f)
            lineTo(w * 0.84f, h * 0.44f)
            lineTo(w * 0.5f, h * 0.78f)
            lineTo(w * 0.16f, h * 0.44f)
            close()
        }
        drawPath(kite, Color(0xFFF59E0B))
        drawLine(Color.White, Offset(w * 0.5f, h * 0.10f), Offset(w * 0.5f, h * 0.78f), strokeWidth = w * 0.05f)
        drawLine(Color.White, Offset(w * 0.16f, h * 0.44f), Offset(w * 0.84f, h * 0.44f), strokeWidth = w * 0.05f)
        drawLine(Color(0xFFEF4444), Offset(w * 0.5f, h * 0.78f), Offset(w * 0.38f, h * 0.94f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawIndiaTricolor() {
    val w = size.width
    val h = size.height
    rotate(degrees = -10f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        drawRoundRect(Color(0xFFFF9933), Offset(w * 0.12f, h * 0.22f), Size(w * 0.76f, h * 0.19f), CornerRadius(3f, 3f))
        drawRect(Color.White, Offset(w * 0.12f, h * 0.41f), Size(w * 0.76f, h * 0.18f))
        drawRoundRect(Color(0xFF138808), Offset(w * 0.12f, h * 0.59f), Size(w * 0.76f, h * 0.19f), CornerRadius(3f, 3f))
        drawCircle(Color(0xFF1D4ED8), radius = h * 0.07f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = 1.2.dp.toPx()))
    }
}

private fun DrawScope.drawHoliSplash() {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    val r = size.minDimension
    drawCircle(Color(0xFFEC4899), radius = r * 0.24f, center = Offset(c.x - r * 0.18f, c.y - r * 0.14f))
    drawCircle(Color(0xFFFACC15), radius = r * 0.21f, center = Offset(c.x + r * 0.20f, c.y - r * 0.10f))
    drawCircle(Color(0xFF22D3EE), radius = r * 0.22f, center = Offset(c.x - r * 0.10f, c.y + r * 0.20f))
    drawCircle(Color(0xFF4ADE80), radius = r * 0.17f, center = Offset(c.x + r * 0.22f, c.y + r * 0.18f))
}

private fun DrawScope.drawShamrock() {
    val c = Offset(size.width * 0.5f, size.height * 0.48f)
    val lr = size.minDimension * 0.20f
    drawCircle(Color(0xFF16A34A), lr, Offset(c.x, c.y - lr * 0.85f))
    drawCircle(Color(0xFF16A34A), lr, Offset(c.x - lr * 0.85f, c.y + lr * 0.20f))
    drawCircle(Color(0xFF16A34A), lr, Offset(c.x + lr * 0.85f, c.y + lr * 0.20f))
    drawLine(Color(0xFF15803D), Offset(c.x, c.y + lr * 0.3f), Offset(c.x + lr * 0.35f, size.height * 0.90f), strokeWidth = lr * 0.42f, cap = StrokeCap.Round)
}

private fun DrawScope.drawWaterDrop(bodyColor: Color, shineColor: Color) {
    val w = size.width
    val h = size.height
    val path = Path().apply {
        moveTo(w * 0.5f, h * 0.12f)
        cubicTo(w * 0.86f, h * 0.52f, w * 0.82f, h * 0.88f, w * 0.5f, h * 0.88f)
        cubicTo(w * 0.18f, h * 0.88f, w * 0.14f, h * 0.52f, w * 0.5f, h * 0.12f)
        close()
    }
    drawPath(path, bodyColor)
    drawCircle(shineColor.copy(alpha = 0.85f), radius = w * 0.10f, center = Offset(w * 0.40f, h * 0.56f))
}

private fun DrawScope.drawGreenLeaf() {
    val w = size.width
    val h = size.height
    rotate(degrees = -22f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            quadraticTo(w * 0.92f, h * 0.45f, w * 0.5f, h * 0.88f)
            quadraticTo(w * 0.08f, h * 0.45f, w * 0.5f, h * 0.12f)
            close()
        }
        drawPath(path, Color(0xFF22C55E))
        drawLine(Color(0xFFDCFCE7), Offset(w * 0.5f, h * 0.28f), Offset(w * 0.5f, h * 0.86f), strokeWidth = w * 0.06f)
    }
}

private fun DrawScope.drawDragonWave() {
    val w = size.width
    val h = size.height
    val wave = Path().apply {
        moveTo(w * 0.10f, h * 0.62f)
        quadraticTo(w * 0.30f, h * 0.26f, w * 0.52f, h * 0.58f)
        quadraticTo(w * 0.72f, h * 0.84f, w * 0.90f, h * 0.46f)
    }
    drawPath(wave, Color(0xFF14B8A6), style = Stroke(width = h * 0.18f, cap = StrokeCap.Round))
    drawCircle(Color(0xFFFACC15), radius = w * 0.11f, center = Offset(w * 0.72f, h * 0.30f))
}

private fun DrawScope.drawFullMoon() {
    val c = Offset(size.width * 0.5f, size.height * 0.5f)
    val r = size.minDimension * 0.38f
    drawCircle(Color(0xFFFDE68A).copy(alpha = 0.35f), radius = r * 1.25f, center = c)
    drawCircle(Color(0xFFFBBF24), radius = r, center = c)
    drawCircle(Color(0xFFF59E0B).copy(alpha = 0.35f), radius = r * 0.22f, center = Offset(c.x - r * 0.3f, c.y - r * 0.2f))
    drawCircle(Color(0xFFF59E0B).copy(alpha = 0.30f), radius = r * 0.16f, center = Offset(c.x + r * 0.25f, c.y + r * 0.22f))
}

private fun DrawScope.drawEidCrescent() {
    val c = Offset(size.width * 0.48f, size.height * 0.52f)
    val r = size.minDimension * 0.36f
    drawCircle(Color(0xFF10B981), radius = r, center = c)
    drawCircle(Color(0xFF0F172A), radius = r * 0.76f, center = Offset(c.x + r * 0.36f, c.y - r * 0.16f))
    drawCircle(Color(0xFFFDE047), radius = r * 0.22f, center = Offset(size.width * 0.76f, size.height * 0.28f))
}

private fun DrawScope.drawDiwaliDiya() {
    val w = size.width
    val h = size.height
    // Flame
    val flame = Path().apply {
        moveTo(w * 0.5f, h * 0.12f)
        quadraticTo(w * 0.70f, h * 0.36f, w * 0.5f, h * 0.54f)
        quadraticTo(w * 0.30f, h * 0.36f, w * 0.5f, h * 0.12f)
        close()
    }
    drawPath(flame, Color(0xFFFDE047))
    drawCircle(Color(0xFFF97316), radius = w * 0.09f, center = Offset(w * 0.5f, h * 0.40f))
    // Clay bowl
    val bowl = Path().apply {
        moveTo(w * 0.14f, h * 0.56f)
        quadraticTo(w * 0.5f, h * 0.96f, w * 0.86f, h * 0.56f)
        close()
    }
    drawPath(bowl, Color(0xFFEA580C))
    drawLine(Color(0xFFFBBF24), Offset(w * 0.18f, h * 0.58f), Offset(w * 0.82f, h * 0.58f), strokeWidth = h * 0.07f, cap = StrokeCap.Round)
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

private fun DrawScope.drawBlossom(petalColor: Color, centerColor: Color) {
    val c = Offset(size.width / 2f, size.height / 2f)
    val r = size.minDimension * 0.26f
    for (i in 0 until 5) {
        val angle = i * (2.0 * PI / 5.0)
        val p = Offset(c.x + (cos(angle) * r).toFloat(), c.y + (sin(angle) * r).toFloat())
        drawCircle(petalColor, radius = size.minDimension * 0.18f, center = p)
    }
    drawCircle(centerColor, radius = size.minDimension * 0.13f, center = c)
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

private fun DrawScope.drawAutumnLeaf(bodyColor: Color, veinColor: Color) {
    val w = size.width
    val h = size.height
    rotate(degrees = -18f, pivot = Offset(w * 0.5f, h * 0.5f)) {
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.10f)
            quadraticTo(w * 0.90f, h * 0.42f, w * 0.5f, h * 0.88f)
            quadraticTo(w * 0.10f, h * 0.42f, w * 0.5f, h * 0.10f)
            close()
        }
        drawPath(path, bodyColor)
        drawLine(veinColor, Offset(w * 0.5f, h * 0.26f), Offset(w * 0.5f, h * 0.90f), strokeWidth = w * 0.06f)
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

private fun DrawScope.drawFestivalStar(outerColor: Color, centerColor: Color) {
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
    drawPath(path, outerColor)
    drawCircle(centerColor, radius = size.minDimension * 0.10f, center = c)
}
