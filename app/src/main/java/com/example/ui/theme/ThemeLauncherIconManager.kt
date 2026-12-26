package com.example.ui.theme

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

/**
 * Safely switches the home-screen launcher icon using <activity-alias> entries
 * declared in AndroidManifest.xml.
 */
object ThemeLauncherIconManager {

    private const val TAG = "ThemeLauncherIcon"

    private val allManifestAliases = listOf(
        "com.example.LauncherSapphire",
        "com.example.LauncherAqua",
        "com.example.LauncherViolet",
        "com.example.LauncherSmc",
        "com.example.LauncherCanisMajor",
        "com.example.LauncherSunset",
        "com.example.LauncherUrsaMinor",
        "com.example.LauncherDraco",
        "com.example.LauncherSculptor",
        "com.example.LauncherCarina",
        "com.example.LauncherFornax",
        "com.example.LauncherBarnards",
        "com.example.LauncherSombrero",
        "com.example.LauncherDaylight",
        "com.example.LauncherDynamic",
        "com.example.LauncherMachaGold"
    )

    private fun aliasFor(themeOption: AppTheme): String = when (themeOption) {
        AppTheme.MINIMAL_VIBRANT,
        AppTheme.EDITORIAL_IOS,
        AppTheme.APPLE_IOS,
        AppTheme.SAMSUNG_ONE_UI -> "com.example.LauncherDaylight"

        AppTheme.AMOLED_NEON,
        AppTheme.NEOMORPHIC_GLASS,
        AppTheme.SONY_XPERIA,
        AppTheme.VIVO_FUNTOUCH -> "com.example.LauncherAqua"

        AppTheme.PASTEL_DOVE,
        AppTheme.RETRO_NEON_80S -> "com.example.LauncherViolet"

        AppTheme.MINIMALIST_MONO,
        AppTheme.NOTHING_OS,
        AppTheme.HUAWEI_HARMONYOS -> "com.example.LauncherSapphire"

        AppTheme.NATURE_SEASONAL,
        AppTheme.OPPO_COLOROS -> "com.example.LauncherCanisMajor"

        AppTheme.INTERACTIVE_3D,
        AppTheme.XIAOMI_HYPEROS,
        AppTheme.ONEPLUS_OXYGENOS -> "com.example.LauncherSunset"

        AppTheme.OEM_STOCK_HUB,
        AppTheme.GOOGLE_PIXEL -> "com.example.LauncherDynamic"
    }

    fun applyIfNeeded(context: Context, themeOption: AppThemeOption) {
        val pm = context.packageManager
        val targetClass = aliasFor(themeOption)
        val targetComponent = ComponentName(context.packageName, targetClass)

        val currentTargetState = runCatching {
            pm.getComponentEnabledSetting(targetComponent)
        }.getOrElse {
            Log.w(TAG, "Unable to read component state for $targetClass", it)
            return
        }

        val otherAliases = allManifestAliases.filter { it != targetClass }
        val othersAlreadyDisabled = otherAliases.all { alias ->
            val state = runCatching {
                pm.getComponentEnabledSetting(ComponentName(context.packageName, alias))
            }.getOrDefault(PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
            state == PackageManager.COMPONENT_ENABLED_STATE_DISABLED ||
                (alias != "com.example.LauncherSapphire" && state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)
        }

        val targetAlreadyEnabled = currentTargetState == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ||
            (targetClass == "com.example.LauncherSapphire" && currentTargetState == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT)

        if (targetAlreadyEnabled && othersAlreadyDisabled) return

        runCatching {
            pm.setComponentEnabledSetting(
                targetComponent,
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP
            )
        }.onFailure {
            Log.w(TAG, "Failed to enable launcher alias $targetClass", it)
            return
        }

        otherAliases.forEach { alias ->
            runCatching {
                pm.setComponentEnabledSetting(
                    ComponentName(context.packageName, alias),
                    PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP
                )
            }.onFailure {
                Log.w(TAG, "Failed to disable launcher alias $alias", it)
            }
        }
    }
}
