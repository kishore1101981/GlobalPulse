package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CurrencyMeta
import com.example.data.model.RateSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.quickPocketDataStore by preferencesDataStore(name = "quickpocket_prefs")

/**
 * DataStore Preferences wrapper caching real-time exchange rates, currency choices (default INR),
 * active expense tracker group, translation language pairs, and group defaults.
 */
class CurrencyPreferences(private val context: Context) {

    private object Keys {
        val RATES_JSON = stringPreferencesKey("rates_json_from_usd")
        val RATES_UPDATED_AT = longPreferencesKey("rates_updated_at")
        val RATES_IS_LIVE = booleanPreferencesKey("rates_is_live")
        val RATES_SOURCE = stringPreferencesKey("rates_source")
        val HOME_CURRENCY = stringPreferencesKey("home_currency")
        val FOREIGN_CURRENCY = stringPreferencesKey("foreign_currency")
        val SOURCE_LANG = stringPreferencesKey("source_lang")
        val TARGET_LANG = stringPreferencesKey("target_lang")
        val ACTIVE_GROUP_ID = longPreferencesKey("active_group_id")
        val GROUP_MEMBERS = stringPreferencesKey("group_members_csv")
        val APP_THEME = stringPreferencesKey("app_theme_id")
        val APPEARANCE_MODE = stringPreferencesKey("appearance_mode_id")
        val SECRET_UNLOCKED = booleanPreferencesKey("secret_theme_unlocked")
        val MONTH_END_AUTO_ENABLED = booleanPreferencesKey("month_end_auto_enabled")
    }

    val rateSnapshotFlow: Flow<RateSnapshot> = context.quickPocketDataStore.data.map { prefs ->
        decodeRateSnapshot(prefs)
    }

    val homeCurrencyFlow: Flow<String> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.HOME_CURRENCY] ?: CurrencyMeta.DEFAULT_HOME_CURRENCY
    }

    val foreignCurrencyFlow: Flow<String> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.FOREIGN_CURRENCY] ?: CurrencyMeta.DEFAULT_FOREIGN_CURRENCY
    }

    val sourceLangFlow: Flow<String> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.SOURCE_LANG] ?: "hi"
    }

    val targetLangFlow: Flow<String> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.TARGET_LANG] ?: "en"
    }

    val activeGroupIdFlow: Flow<Long> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_GROUP_ID] ?: 0L
    }

    val groupMembersFlow: Flow<List<String>> = context.quickPocketDataStore.data.map { prefs ->
        val raw = prefs[Keys.GROUP_MEMBERS] ?: DEFAULT_MEMBERS.joinToString(",")
        raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { DEFAULT_MEMBERS }
    }

    val appThemeFlow: Flow<String> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.APP_THEME] ?: "minimalist_mono"
    }

    val appearanceModeFlow: Flow<String> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.APPEARANCE_MODE] ?: "system"
    }

    val secretUnlockedFlow: Flow<Boolean> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.SECRET_UNLOCKED] ?: false
    }

    val monthEndAutoEnabledFlow: Flow<Boolean> = context.quickPocketDataStore.data.map { prefs ->
        prefs[Keys.MONTH_END_AUTO_ENABLED] ?: true
    }

    suspend fun saveRates(ratesFromUsd: Map<String, Double>, sourceLabel: String) {
        val json = JSONObject()
        ratesFromUsd.forEach { (code, value) -> json.put(code.uppercase(), value) }
        context.quickPocketDataStore.edit { prefs ->
            prefs[Keys.RATES_JSON] = json.toString()
            prefs[Keys.RATES_UPDATED_AT] = System.currentTimeMillis()
            prefs[Keys.RATES_IS_LIVE] = true
            prefs[Keys.RATES_SOURCE] = sourceLabel
        }
    }

    suspend fun setHomeCurrency(code: String) {
        context.quickPocketDataStore.edit { it[Keys.HOME_CURRENCY] = code.uppercase() }
    }

    suspend fun setForeignCurrency(code: String) {
        context.quickPocketDataStore.edit { it[Keys.FOREIGN_CURRENCY] = code.uppercase() }
    }

    suspend fun setLanguages(sourceCode: String, targetCode: String) {
        context.quickPocketDataStore.edit {
            it[Keys.SOURCE_LANG] = sourceCode.lowercase()
            it[Keys.TARGET_LANG] = targetCode.lowercase()
        }
    }

    suspend fun setActiveGroupId(groupId: Long) {
        context.quickPocketDataStore.edit { it[Keys.ACTIVE_GROUP_ID] = groupId }
    }

    suspend fun setGroupMembers(members: List<String>) {
        val clean = members.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        context.quickPocketDataStore.edit {
            it[Keys.GROUP_MEMBERS] = (if (clean.isEmpty()) DEFAULT_MEMBERS else clean).joinToString(",")
        }
    }

    suspend fun setAppTheme(themeId: String) {
        context.quickPocketDataStore.edit { it[Keys.APP_THEME] = themeId }
    }

    suspend fun setAppearanceMode(modeId: String) {
        context.quickPocketDataStore.edit { it[Keys.APPEARANCE_MODE] = modeId }
    }

    suspend fun unlockSecretTheme() {
        context.quickPocketDataStore.edit { it[Keys.SECRET_UNLOCKED] = true }
    }

    suspend fun setMonthEndAutoEnabled(enabled: Boolean) {
        context.quickPocketDataStore.edit { it[Keys.MONTH_END_AUTO_ENABLED] = enabled }
    }

    private fun decodeRateSnapshot(prefs: Preferences): RateSnapshot {
        val raw = prefs[Keys.RATES_JSON]
        val parsed = CurrencyMeta.defaultRatesFromUsd.toMutableMap()
        if (!raw.isNullOrBlank()) {
            runCatching {
                val obj = JSONObject(raw)
                val keys = obj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val rate = obj.optDouble(key, -1.0)
                    if (rate > 0.0) parsed[key.uppercase()] = rate
                }
            }
        }
        return RateSnapshot(
            ratesFromUsd = parsed,
            updatedAtMillis = prefs[Keys.RATES_UPDATED_AT] ?: 0L,
            isLive = prefs[Keys.RATES_IS_LIVE] ?: false,
            sourceLabel = prefs[Keys.RATES_SOURCE] ?: "Offline fallback"
        )
    }

    companion object {
        val DEFAULT_MEMBERS = listOf("You", "Aarav", "Priya")
    }
}
