package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import java.util.Locale

/**
 * Lightweight SharedPreferences bridge syncing live FX rates and pinned flight info
 * into the Flight, Currency Converter, and World Time home-screen AppWidgets.
 */
object WidgetDataBridge {
    private const val PREFS_NAME = "worldpulse_widget_bridge"
    private const val KEY_HOME_CURRENCY = "home_currency"
    private const val KEY_FOREIGN_CURRENCY = "foreign_currency"
    private const val KEY_UNIT_RATE = "unit_rate"
    private const val KEY_RATE_SOURCE = "rate_source"
    private const val KEY_FLIGHT_TITLE = "flight_title"
    private const val KEY_FLIGHT_SUBTITLE = "flight_subtitle"
    private const val KEY_FLIGHT_BADGE = "flight_badge"

    data class CurrencyWidgetSnapshot(
        val foreignCode: String,
        val homeCode: String,
        val rateText: String,
        val subtitle: String
    )

    data class FlightWidgetSnapshot(
        val title: String,
        val subtitle: String,
        val badge: String
    )

    fun saveCurrencyRate(
        context: Context,
        foreignCode: String,
        homeCode: String,
        unitRate: Double,
        sourceLabel: String
    ) {
        if (unitRate <= 0.0 || !unitRate.isFinite()) return
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FOREIGN_CURRENCY, foreignCode.uppercase(Locale.US))
            .putString(KEY_HOME_CURRENCY, homeCode.uppercase(Locale.US))
            .putFloat(KEY_UNIT_RATE, unitRate.toFloat())
            .putString(KEY_RATE_SOURCE, sourceLabel)
            .apply()
        refreshWidget(context, CurrencyWidgetProvider::class.java)
    }

    fun readCurrencySnapshot(context: Context): CurrencyWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val foreign = prefs.getString(KEY_FOREIGN_CURRENCY, "USD") ?: "USD"
        val home = prefs.getString(KEY_HOME_CURRENCY, "INR") ?: "INR"
        val rate = prefs.getFloat(KEY_UNIT_RATE, 0f).toDouble()
        val source = prefs.getString(KEY_RATE_SOURCE, "").orEmpty()
        return if (rate > 0.0) {
            val formatted = if (rate >= 100.0) {
                String.format(Locale.US, "%.2f", rate)
            } else {
                String.format(Locale.US, "%.4f", rate)
            }
            CurrencyWidgetSnapshot(
                foreignCode = foreign,
                homeCode = home,
                rateText = "1 $foreign = $formatted $home",
                subtitle = if (source.isNotBlank()) "Synced · $source · Tap to convert" else "Tap to open converter"
            )
        } else {
            CurrencyWidgetSnapshot(
                foreignCode = foreign,
                homeCode = home,
                rateText = "Open Currency Converter",
                subtitle = "Tap to sync live exchange rates"
            )
        }
    }

    fun saveFlightSnapshot(
        context: Context,
        title: String,
        subtitle: String,
        badge: String = "LIVE"
    ) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val previous = runCatching {
            val array = org.json.JSONArray(prefs.getString("recent_flights", "[]"))
            (0 until array.length()).mapNotNull { array.optJSONObject(it) }
        }.getOrDefault(emptyList())
        val recent = org.json.JSONArray()
        recent.put(org.json.JSONObject().put("title", title).put("subtitle", subtitle).put("badge", badge))
        previous.filter { it.optString("title") != title }.take(9).forEach { recent.put(it) }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("recent_flights", recent.toString())
            .putString(KEY_FLIGHT_TITLE, title)
            .putString(KEY_FLIGHT_SUBTITLE, subtitle)
            .putString(KEY_FLIGHT_BADGE, badge)
            .apply()
        refreshWidget(context, FlightWidgetProvider::class.java)
    }

    fun readRecentFlights(context: Context): List<FlightWidgetSnapshot> = runCatching {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val array = org.json.JSONArray(prefs.getString("recent_flights", "[]"))
        (0 until array.length()).mapNotNull { index ->
            array.optJSONObject(index)?.let {
                FlightWidgetSnapshot(it.optString("title"), it.optString("subtitle"), it.optString("badge"))
            }
        }
    }.getOrDefault(emptyList())

    fun readFlightSnapshot(context: Context): FlightWidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return FlightWidgetSnapshot(
            title = prefs.getString(KEY_FLIGHT_TITLE, "Live Flight Radar") ?: "Live Flight Radar",
            subtitle = prefs.getString(KEY_FLIGHT_SUBTITLE, "Tap to view arrivals & departures")
                ?: "Tap to view arrivals & departures",
            badge = prefs.getString(KEY_FLIGHT_BADGE, "RADAR") ?: "RADAR"
        )
    }

    private fun refreshWidget(context: Context, providerClass: Class<*>) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        val ids = manager.getAppWidgetIds(ComponentName(appContext, providerClass))
        if (ids.isEmpty()) return
        when (providerClass) {
            CurrencyWidgetProvider::class.java -> ids.forEach { CurrencyWidgetProvider.updateWidget(appContext, manager, it) }
            FlightWidgetProvider::class.java -> ids.forEach { FlightWidgetProvider.updateWidget(appContext, manager, it) }
        }
    }
}
