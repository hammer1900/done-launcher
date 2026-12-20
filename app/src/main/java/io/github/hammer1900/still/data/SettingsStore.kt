// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.stillDataStore by preferencesDataStore(
    name = "still_settings",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

data class SettingsSnapshot(
    val homeApps: List<String>?,
    val setupSeen: Boolean,
    val weather: WeatherReading?,
    val lockHintShown: Boolean,
    val shortcuts: List<StoredShortcut>? = null,
    val fontFamily: FontFamilyOption = FontFamilyOption.SYSTEM,
    val fontSize: FontSizeOption = FontSizeOption.DEFAULT,
    val homeAlignment: HomeAlignment = HomeAlignment.DEFAULT,
    val statusBarHidden: Boolean = true,
    val wallpaperFlowDone: Boolean = false,
    val customLabels: Map<String, String> = emptyMap(),
    val hiddenComponents: Set<String> = emptySet(),
    val categoryOverrides: Map<String, AppCategory> = emptyMap(),
)

class SettingsStore(private val context: Context) {
    private object Keys {
        val SCHEMA = intPreferencesKey("schema_version")
        val HOME_APPS = stringPreferencesKey("home_apps")
        val SETUP_SEEN = booleanPreferencesKey("setup_seen")
        val WEATHER_TEMP = intPreferencesKey("weather_temp_c")
        val WEATHER_CODE = intPreferencesKey("weather_code")
        val WEATHER_FETCHED_AT = longPreferencesKey("weather_fetched_at")
        val LOCK_HINT_SHOWN = booleanPreferencesKey("lock_hint_shown")

        // Schema v2 additions (see docs/v2-persistence.md).
        val SHORTCUTS = stringPreferencesKey("shortcuts")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val HOME_ALIGNMENT = stringPreferencesKey("home_alignment")
        val STATUS_BAR_HIDDEN = booleanPreferencesKey("status_bar_hidden")
        val WALLPAPER_FLOW_DONE = booleanPreferencesKey("wallpaper_flow_done")

        // Schema v2 additions used by v0.3 (component-keyed app customizations).
        val CUSTOM_LABELS = stringPreferencesKey("custom_labels")
        val HIDDEN_APPS = stringPreferencesKey("hidden_apps")
        val CATEGORY_OVERRIDES = stringPreferencesKey("category_overrides")
    }

    suspend fun load(): SettingsSnapshot {
        migrateIfNeeded()
        val prefs = context.stillDataStore.data.first()
        val weather = if (prefs.contains(Keys.WEATHER_FETCHED_AT)) {
            val temp = prefs[Keys.WEATHER_TEMP]
            val code = prefs[Keys.WEATHER_CODE]
            val fetchedAt = prefs[Keys.WEATHER_FETCHED_AT]
            if (temp != null && code != null && fetchedAt != null) {
                WeatherReading(temp, code, fetchedAt)
            } else {
                null
            }
        } else {
            null
        }
        return SettingsSnapshot(
            homeApps = prefs[Keys.HOME_APPS]?.let(::decodeList),
            setupSeen = prefs[Keys.SETUP_SEEN] ?: false,
            weather = weather,
            lockHintShown = prefs[Keys.LOCK_HINT_SHOWN] ?: false,
            shortcuts = ShortcutCodec.decode(prefs[Keys.SHORTCUTS]),
            fontFamily = FontFamilyOption.fromStorage(prefs[Keys.FONT_FAMILY]),
            fontSize = FontSizeOption.fromStorage(prefs[Keys.FONT_SIZE]),
            homeAlignment = HomeAlignment.fromStorage(prefs[Keys.HOME_ALIGNMENT]),
            statusBarHidden = prefs[Keys.STATUS_BAR_HIDDEN] ?: true,
            wallpaperFlowDone = prefs[Keys.WALLPAPER_FLOW_DONE] ?: false,
            customLabels = AppPrefsCodec.decodeLabels(prefs[Keys.CUSTOM_LABELS]),
            hiddenComponents = AppPrefsCodec.decodeHidden(prefs[Keys.HIDDEN_APPS]),
            categoryOverrides = AppPrefsCodec.decodeCategories(prefs[Keys.CATEGORY_OVERRIDES]),
        )
    }

    private suspend fun migrateIfNeeded() {
        val prefs = context.stillDataStore.data.first()
        val schema = prefs[Keys.SCHEMA]
        val hasLegacyData = prefs.contains(Keys.HOME_APPS) ||
            prefs.contains(Keys.SETUP_SEEN) ||
            prefs.contains(Keys.WEATHER_FETCHED_AT) ||
            prefs.contains(Keys.LOCK_HINT_SHOWN)
        when {
            schema == null -> {
                context.stillDataStore.edit { updated ->
                    updated[Keys.SCHEMA] = SCHEMA_VERSION
                    if (hasLegacyData) {
                        // Existing v0.1.0 data: do not prompt existing installs with the
                        // new first-run wallpaper step (no upgrade prompt).
                        updated[Keys.WALLPAPER_FLOW_DONE] = true
                    }
                }
            }
            schema < SCHEMA_VERSION -> {
                context.stillDataStore.edit { updated ->
                    updated[Keys.SCHEMA] = SCHEMA_VERSION
                    if (schema < 2 && !updated.contains(Keys.WALLPAPER_FLOW_DONE)) {
                        updated[Keys.WALLPAPER_FLOW_DONE] = true
                    }
                }
            }
            // Unknown newer schema: tolerate by reading known keys only.
        }
    }

    suspend fun setHomeApps(components: List<String>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.HOME_APPS] = encodeList(components)
        }
    }

    suspend fun setSetupSeen(seen: Boolean) {
        context.stillDataStore.edit { prefs -> prefs[Keys.SETUP_SEEN] = seen }
    }

    suspend fun saveWeather(reading: WeatherReading) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.WEATHER_TEMP] = reading.tempC
            prefs[Keys.WEATHER_CODE] = reading.code
            prefs[Keys.WEATHER_FETCHED_AT] = reading.fetchedAt
        }
    }

    suspend fun setLockHintShown(shown: Boolean) {
        context.stillDataStore.edit { prefs -> prefs[Keys.LOCK_HINT_SHOWN] = shown }
    }

    suspend fun setShortcuts(shortcuts: List<StoredShortcut>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.SHORTCUTS] = ShortcutCodec.encode(shortcuts)
        }
    }

    suspend fun setFontFamily(option: FontFamilyOption) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.FONT_FAMILY] = option.storageValue
        }
    }

    suspend fun setFontSize(option: FontSizeOption) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.FONT_SIZE] = option.storageValue
        }
    }

    suspend fun setHomeAlignment(alignment: HomeAlignment) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.HOME_ALIGNMENT] = alignment.storageValue
        }
    }

    suspend fun setStatusBarHidden(hidden: Boolean) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.STATUS_BAR_HIDDEN] = hidden
        }
    }

    suspend fun setWallpaperFlowDone(done: Boolean) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.WALLPAPER_FLOW_DONE] = done
        }
    }

    suspend fun setCustomLabels(labels: Map<String, String>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (labels.isEmpty()) {
                prefs.remove(Keys.CUSTOM_LABELS)
            } else {
                prefs[Keys.CUSTOM_LABELS] = AppPrefsCodec.encodeLabels(labels)
            }
        }
    }

    suspend fun setHiddenApps(hidden: Set<String>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (hidden.isEmpty()) {
                prefs.remove(Keys.HIDDEN_APPS)
            } else {
                prefs[Keys.HIDDEN_APPS] = AppPrefsCodec.encodeHidden(hidden)
            }
        }
    }

    suspend fun setCategoryOverrides(overrides: Map<String, AppCategory>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (overrides.isEmpty()) {
                prefs.remove(Keys.CATEGORY_OVERRIDES)
            } else {
                prefs[Keys.CATEGORY_OVERRIDES] = AppPrefsCodec.encodeCategories(overrides)
            }
        }
    }

    companion object {
        const val SCHEMA_VERSION = 2
        private const val SEPARATOR = "\n"

        fun encodeList(values: List<String>): String = values.joinToString(SEPARATOR)
        fun decodeList(value: String): List<String> =
            value.split(SEPARATOR).filter { it.isNotBlank() }
    }
}
