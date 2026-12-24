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
        AppTheme.GEMINI_TONAL,
        AppTheme.AERO_MINIMALIST -> "com.example.LauncherDaylight"
        AppTheme.RED_EYE_COCKPIT -> "com.example.LauncherAqua"
        AppTheme.DEPARTURE_BOARD,
        AppTheme.FIRST_CLASS_LOUNGE -> "com.example.LauncherMachaGold"
        AppTheme.PASSPORT_POSTCARD -> "com.example.LauncherSunset"
        AppTheme.MATERIAL_YOU_NATIVE -> "com.example.LauncherDynamic"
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
