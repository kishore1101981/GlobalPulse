package com.example.ui.theme

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.util.Log

/**
 * Safely switches the home-screen launcher icon and short themed label using
 * <activity-alias> entries declared in AndroidManifest.xml.
 *
 * Always called from MainActivity.onStop() (when !isChangingConfigurations) so
 * changing themes inside the app is instantaneous and never terminates the UI.
 */
object ThemeLauncherIconManager {

    private const val TAG = "ThemeLauncherIcon"

    private val aliasForTheme: Map<AppThemeOption, String> = mapOf(
        AppThemeOption.SAPPHIRE to "com.example.LauncherSapphire",
        AppThemeOption.AQUA to "com.example.LauncherAqua",
        AppThemeOption.VIOLET to "com.example.LauncherViolet",
        AppThemeOption.SMC to "com.example.LauncherSmc",
        AppThemeOption.CANIS_MAJOR to "com.example.LauncherCanisMajor",
        AppThemeOption.SUNSET to "com.example.LauncherSunset",
        AppThemeOption.URSA_MINOR to "com.example.LauncherUrsaMinor",
        AppThemeOption.DRACO to "com.example.LauncherDraco",
        AppThemeOption.SCULPTOR to "com.example.LauncherSculptor",
        AppThemeOption.CARINA to "com.example.LauncherCarina",
        AppThemeOption.FORNAX to "com.example.LauncherFornax",
        AppThemeOption.BARNARDS to "com.example.LauncherBarnards",
        AppThemeOption.SOMBRERO to "com.example.LauncherSombrero",
        AppThemeOption.DAYLIGHT to "com.example.LauncherDaylight",
        AppThemeOption.DYNAMIC to "com.example.LauncherDynamic",
        AppThemeOption.MACHA_GOLD to "com.example.LauncherMachaGold"
    )

    fun applyIfNeeded(context: Context, themeOption: AppThemeOption) {
        val pm = context.packageManager
        val targetClass = aliasForTheme[themeOption] ?: return
        val targetComponent = ComponentName(context.packageName, targetClass)

        val currentTargetState = runCatching {
            pm.getComponentEnabledSetting(targetComponent)
        }.getOrElse {
            Log.w(TAG, "Unable to read component state for $targetClass", it)
            return
        }

        val otherAliases = aliasForTheme.values.filter { it != targetClass }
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

        // 1. Enable the new alias first so the app always has an active launcher entry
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

        // 2. Disable all other aliases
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
