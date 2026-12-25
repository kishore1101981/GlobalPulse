package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.RemoteViews
import com.example.R

private fun buildTabPendingIntent(context: Context, modeKey: String, requestCode: Int): PendingIntent {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("quickpocket://mode/$modeKey")).apply {
        setPackage(context.packageName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }
    return PendingIntent.getActivity(
        context,
        requestCode,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}

class FlightWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, manager, id) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val snap = WidgetDataBridge.readFlightSnapshot(context)
            val views = RemoteViews(context.packageName, R.layout.widget_flight).apply {
                setTextViewText(R.id.widget_flight_title, snap.title)
                setTextViewText(R.id.widget_flight_subtitle, snap.subtitle)
                setTextViewText(R.id.widget_flight_badge, snap.badge)
                val serviceIntent = Intent(context, RecentFlightWidgetService::class.java).apply {
                    putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                    data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
                }
                setRemoteAdapter(R.id.widget_recent_flights, serviceIntent)
                setEmptyView(R.id.widget_recent_flights, R.id.widget_flight_title)
                setViewVisibility(
                    R.id.widget_flight_subtitle,
                    if (WidgetDataBridge.readRecentFlights(context).isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
                )
                setOnClickPendingIntent(
                    R.id.widget_flight_root,
                    buildTabPendingIntent(context, "flights", 3101)
                )
            }
            manager.updateAppWidget(widgetId, views)
            @Suppress("DEPRECATION")
            manager.notifyAppWidgetViewDataChanged(widgetId, R.id.widget_recent_flights)
        }
    }
}

class CurrencyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, manager, id) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val snap = WidgetDataBridge.readCurrencySnapshot(context)
            val views = RemoteViews(context.packageName, R.layout.widget_currency).apply {
                setTextViewText(R.id.widget_currency_pair, "${snap.foreignCode} → ${snap.homeCode}")
                setTextViewText(R.id.widget_currency_rate, snap.rateText)
                setTextViewText(R.id.widget_currency_updated, snap.subtitle)
                setOnClickPendingIntent(
                    R.id.widget_currency_root,
                    buildTabPendingIntent(context, "convert", 3102)
                )
            }
            manager.updateAppWidget(widgetId, views)
        }
    }
}

class WorldTimeWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, manager, id) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_time).apply {
                setOnClickPendingIntent(
                    R.id.widget_time_root,
                    buildTabPendingIntent(context, "time", 3103)
                )
            }
            manager.updateAppWidget(widgetId, views)
        }
    }
}

object WorldPulseWidgetHelper {
    /**
     * Requests the launcher to pin the selected WorldPulse home-screen widget (API 26+).
     * Returns true if the system pin dialog was launched, false if the launcher does not support pinning.
     */
    fun requestPinWidget(context: Context, providerClass: Class<out AppWidgetProvider>): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
        val manager = AppWidgetManager.getInstance(context) ?: return false
        if (!manager.isRequestPinAppWidgetSupported) return false
        val component = ComponentName(context, providerClass)
        return runCatching {
            manager.requestPinAppWidget(component, null, null)
        }.getOrDefault(false)
    }

    /**
     * Opens the device's OEM Stock Theme Hub if installed (Samsung Galaxy Themes,
     * Xiaomi Themes, Oppo/ColorOS Theme Store, Vivo Themes), falling back to Display Settings.
     */
    fun openOemThemeHub(context: Context): String {
        val candidates = listOf(
            "com.samsung.android.themestore" to "Samsung Themes",
            "com.android.thememanager" to "Xiaomi Themes",
            "com.heytap.themestore" to "ColorOS Theme Store",
            "com.nearme.themespace" to "OPPO Theme Store",
            "com.bbk.theme" to "Vivo Themes",
            "com.huawei.android.thememanager" to "Huawei Themes"
        )
        val pm = context.packageManager
        for ((pkg, label) in candidates) {
            val launch = pm.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                runCatching {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launch)
                    return "Opening $label"
                }
            }
        }
        runCatching {
            context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
        return "Opened phone Display Settings"
    }
}
