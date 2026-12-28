// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.hammer1900.done.system.PackageResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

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
    val categoryOverrides: Map<String, String> = emptyMap(),
    val swipeLeft: GestureTarget = GestureTarget.Off,
    val swipeRight: GestureTarget = GestureTarget.Off,
    val drawerAutoLaunch: Boolean = true,
    val categories: List<AppCategoryDef>? = null,
    val categoryAppOrders: Map<String, List<String>> = emptyMap(),
    val drawerCategoryView: CategoryView = CategoryView.DEFAULT,
    val drawerAutoKeyboard: Boolean = true,
    val starPromptDone: Boolean = false,
    val starPromptNextAt: Long = 0L,
    val reviewEnabled: Boolean = false,
    val reviewEnabledAt: Long = 0L,
    val reviewTrackingSince: Long = 0L,
    val reviewLastSampleAt: Long = 0L,
    val reviewRecords: Map<String, ReviewRecord> = emptyMap(),
    val reviewThresholdDays: Int = AppReviewLogic.DEFAULT_THRESHOLD_DAYS,
    val drawerAlphabetIndex: Boolean = true,
    val newWindowHours: Int = NewAppLogic.DEFAULT_WINDOW_HOURS,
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

        // Schema v3 additions (v0.4).
        val SWIPE_LEFT = stringPreferencesKey("swipe_left")
        val SWIPE_RIGHT = stringPreferencesKey("swipe_right")
        val DRAWER_AUTO_LAUNCH = booleanPreferencesKey("drawer_auto_launch")

        // Schema v4 additions (custom categories, drawer view settings).
        val CATEGORIES = stringPreferencesKey("categories")
        val CATEGORY_APP_ORDERS = stringPreferencesKey("category_app_orders")
        val DRAWER_CATEGORY_VIEW = stringPreferencesKey("drawer_category_view")
        val DRAWER_AUTO_KEYBOARD = booleanPreferencesKey("drawer_auto_keyboard")

        // Schema v6 additions (honor-based repo star reminder).
        val STAR_PROMPT_DONE = booleanPreferencesKey("star_prompt_done")
        val STAR_PROMPT_NEXT_AT = longPreferencesKey("star_prompt_next_at")

        // Schema v7 additions (opt-in app review; additive, defaults off/absent).
        val REVIEW_ENABLED = booleanPreferencesKey("review_enabled")
        val REVIEW_ENABLED_AT = longPreferencesKey("review_enabled_at")
        val REVIEW_TRACKING_SINCE = longPreferencesKey("review_tracking_since")
        val REVIEW_LAST_SAMPLE_AT = longPreferencesKey("review_last_sample_at")
        val REVIEW_STATE = stringPreferencesKey("review_state")

        // Schema v8 additions (review threshold preference + A–Z rail toggle).
        val REVIEW_THRESHOLD_DAYS = intPreferencesKey("review_threshold_days")
        val DRAWER_ALPHABET_INDEX = booleanPreferencesKey("drawer_alphabet_index")

        // Schema v9 addition (New chip window in hours; additive).
        val NEW_WINDOW_HOURS = intPreferencesKey("new_window_hours")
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
            swipeLeft = GestureCodec.decode(prefs[Keys.SWIPE_LEFT]),
            swipeRight = GestureCodec.decode(prefs[Keys.SWIPE_RIGHT]),
            drawerAutoLaunch = prefs[Keys.DRAWER_AUTO_LAUNCH] ?: true,
            categories = CategoryCodec.decode(prefs[Keys.CATEGORIES]),
            categoryAppOrders = CategoryOrderCodec.decode(prefs[Keys.CATEGORY_APP_ORDERS]),
            drawerCategoryView = CategoryView.fromStorage(prefs[Keys.DRAWER_CATEGORY_VIEW]),
            drawerAutoKeyboard = prefs[Keys.DRAWER_AUTO_KEYBOARD] ?: true,
            starPromptDone = prefs[Keys.STAR_PROMPT_DONE] ?: false,
            starPromptNextAt = prefs[Keys.STAR_PROMPT_NEXT_AT] ?: 0L,
            reviewEnabled = prefs[Keys.REVIEW_ENABLED] ?: false,
            reviewEnabledAt = prefs[Keys.REVIEW_ENABLED_AT] ?: 0L,
            reviewTrackingSince = prefs[Keys.REVIEW_TRACKING_SINCE] ?: 0L,
            reviewLastSampleAt = prefs[Keys.REVIEW_LAST_SAMPLE_AT] ?: 0L,
            reviewRecords = AppReviewCodec.decode(prefs[Keys.REVIEW_STATE]),
            reviewThresholdDays = readReviewThresholdDays(prefs),
            drawerAlphabetIndex = readDrawerAlphabetIndex(prefs),
            newWindowHours = readNewWindowHours(prefs),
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
                val rightDefault = resolveDefaultRightGesture(prefs)
                context.stillDataStore.edit { updated ->
                    updated[Keys.SCHEMA] = SCHEMA_VERSION
                    if (hasLegacyData) {
                        // Existing v0.1.0 data: do not prompt existing installs with the
                        // new first-run wallpaper step (no upgrade prompt).
                        updated[Keys.WALLPAPER_FLOW_DONE] = true
                    }
                    updated[Keys.SWIPE_LEFT] = GestureCodec.encode(GestureTarget.Notes)
                    updated[Keys.SWIPE_RIGHT] = GestureCodec.encode(rightDefault)
                    updated[Keys.DRAWER_CATEGORY_VIEW] = CategoryView.CHIPS.storageValue
                    if (!updated.contains(Keys.STAR_PROMPT_NEXT_AT)) {
                        updated[Keys.STAR_PROMPT_NEXT_AT] =
                            StarPromptLogic.initialNextAt(System.currentTimeMillis())
                    }
                }
            }
            schema < SCHEMA_VERSION -> {
                val rightDefault = if (!prefs.contains(Keys.SWIPE_RIGHT)) {
                    resolveDefaultRightGesture(prefs)
                } else {
                    GestureCodec.decode(prefs[Keys.SWIPE_RIGHT])
                }
                val migratedOverrides = if (schema < 4) {
                    AppPrefsCodec.migrateV3CategoryOverrides(
                        prefs[Keys.CATEGORY_OVERRIDES],
                    )
                } else {
                    null
                }
                context.stillDataStore.edit { updated ->
                    updated[Keys.SCHEMA] = SCHEMA_VERSION
                    if (schema < 2 && !updated.contains(Keys.WALLPAPER_FLOW_DONE)) {
                        updated[Keys.WALLPAPER_FLOW_DONE] = true
                    }
                    if (schema < 3) {
                        if (!updated.contains(Keys.SWIPE_LEFT)) {
                            updated[Keys.SWIPE_LEFT] = GestureCodec.encode(GestureTarget.Notes)
                        }
                        if (!updated.contains(Keys.SWIPE_RIGHT)) {
                            updated[Keys.SWIPE_RIGHT] = GestureCodec.encode(rightDefault)
                        }
                    }
                    if (schema < 4 && prefs.contains(Keys.CATEGORY_OVERRIDES)) {
                        val mapped = migratedOverrides.orEmpty()
                        if (mapped.isEmpty()) {
                            updated.remove(Keys.CATEGORY_OVERRIDES)
                        } else {
                            updated[Keys.CATEGORY_OVERRIDES] = AppPrefsCodec.encodeCategories(mapped)
                        }
                    }
                    if (schema < 5) {
                        updated[Keys.DRAWER_CATEGORY_VIEW] = CategoryView.migratedStorageValue(
                            prefs[Keys.DRAWER_CATEGORY_VIEW],
                        )
                    }
                    if (schema < 6 && !updated.contains(Keys.STAR_PROMPT_NEXT_AT)) {
                        updated[Keys.STAR_PROMPT_NEXT_AT] =
                            StarPromptLogic.initialNextAt(System.currentTimeMillis())
                    }
                }
            }
            // Unknown newer schema: tolerate by reading known keys only.
        }
    }

    private suspend fun resolveDefaultRightGesture(prefs: Preferences): GestureTarget {
        val hidden = AppPrefsCodec.decodeHidden(prefs[Keys.HIDDEN_APPS])
        val (camera, components) = withContext(Dispatchers.IO) {
            val apps = PackageResolver.loadLauncherApps(context)
            val camera = PackageResolver.resolveDefaultShortcuts(context)
                .firstOrNull { it.kind == ShortcutKind.CAMERA }
                ?.component
            camera to apps.map { it.component }.toSet()
        }
        return GestureCodec.resolveDefaultRight(camera, components, hidden)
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

    suspend fun setHiddenApps(
        hidden: Set<String>,
        reviewRecords: Map<String, ReviewRecord>? = null,
    ) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (hidden.isEmpty()) {
                prefs.remove(Keys.HIDDEN_APPS)
            } else {
                prefs[Keys.HIDDEN_APPS] = AppPrefsCodec.encodeHidden(hidden)
            }
            if (reviewRecords != null) writeReviewState(prefs, reviewRecords)
        }
    }

    suspend fun setCategoryOverrides(overrides: Map<String, String>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (overrides.isEmpty()) {
                prefs.remove(Keys.CATEGORY_OVERRIDES)
            } else {
                prefs[Keys.CATEGORY_OVERRIDES] = AppPrefsCodec.encodeCategories(overrides)
            }
        }
    }

    suspend fun setCategories(categories: List<AppCategoryDef>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.CATEGORIES] = CategoryCodec.encode(categories)
        }
    }

    suspend fun setCategoryAppOrders(orders: Map<String, List<String>>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (orders.isEmpty()) {
                prefs.remove(Keys.CATEGORY_APP_ORDERS)
            } else {
                prefs[Keys.CATEGORY_APP_ORDERS] = CategoryOrderCodec.encode(orders)
            }
        }
    }

    suspend fun applyCategoryMembership(
        overrides: Map<String, String>,
        orders: Map<String, List<String>>,
    ) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (overrides.isEmpty()) {
                prefs.remove(Keys.CATEGORY_OVERRIDES)
            } else {
                prefs[Keys.CATEGORY_OVERRIDES] = AppPrefsCodec.encodeCategories(overrides)
            }
            if (orders.isEmpty()) {
                prefs.remove(Keys.CATEGORY_APP_ORDERS)
            } else {
                prefs[Keys.CATEGORY_APP_ORDERS] = CategoryOrderCodec.encode(orders)
            }
        }
    }

    suspend fun applyCategoryDelete(
        categories: List<AppCategoryDef>,
        overrides: Map<String, String>,
        orders: Map<String, List<String>>,
    ) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.CATEGORIES] = CategoryCodec.encode(categories)
            if (overrides.isEmpty()) {
                prefs.remove(Keys.CATEGORY_OVERRIDES)
            } else {
                prefs[Keys.CATEGORY_OVERRIDES] = AppPrefsCodec.encodeCategories(overrides)
            }
            if (orders.isEmpty()) {
                prefs.remove(Keys.CATEGORY_APP_ORDERS)
            } else {
                prefs[Keys.CATEGORY_APP_ORDERS] = CategoryOrderCodec.encode(orders)
            }
        }
    }

    suspend fun setDrawerCategoryView(view: CategoryView) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.DRAWER_CATEGORY_VIEW] = view.storageValue
        }
    }

    suspend fun setDrawerAutoKeyboard(enabled: Boolean) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.DRAWER_AUTO_KEYBOARD] = enabled
        }
    }

    suspend fun setDrawerAlphabetIndex(enabled: Boolean) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.DRAWER_ALPHABET_INDEX] = enabled
        }
    }

    suspend fun setStarPromptDone(done: Boolean) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.STAR_PROMPT_DONE] = done
        }
    }

    suspend fun setStarPromptNextAt(nextAt: Long) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.STAR_PROMPT_NEXT_AT] = nextAt
        }
    }

    suspend fun setSwipeLeft(target: GestureTarget) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.SWIPE_LEFT] = GestureCodec.encode(target)
        }
    }

    suspend fun setDrawerAutoLaunch(enabled: Boolean) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.DRAWER_AUTO_LAUNCH] = enabled
        }
    }

    suspend fun setSwipeRight(target: GestureTarget) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.SWIPE_RIGHT] = GestureCodec.encode(target)
        }
    }

    /** Persist hide + removal from Home apps/Right shortcuts + gesture resets in one edit. */
    suspend fun applyHide(
        hidden: Set<String>,
        swipeLeft: GestureTarget,
        swipeRight: GestureTarget,
        homeApps: List<String>,
        shortcuts: List<StoredShortcut>?,
        reviewRecords: Map<String, ReviewRecord>? = null,
    ) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (hidden.isEmpty()) {
                prefs.remove(Keys.HIDDEN_APPS)
            } else {
                prefs[Keys.HIDDEN_APPS] = AppPrefsCodec.encodeHidden(hidden)
            }
            prefs[Keys.SWIPE_LEFT] = GestureCodec.encode(swipeLeft)
            prefs[Keys.SWIPE_RIGHT] = GestureCodec.encode(swipeRight)
            prefs[Keys.HOME_APPS] = encodeList(homeApps)
            if (shortcuts != null) {
                prefs[Keys.SHORTCUTS] = ShortcutCodec.encode(shortcuts)
            }
            if (reviewRecords != null) writeReviewState(prefs, reviewRecords)
        }
    }

    /** Persist package-refresh cleanup in one edit. */
    suspend fun applyPackageCleanup(
        labels: Map<String, String>,
        hidden: Set<String>,
        overrides: Map<String, String>,
        orders: Map<String, List<String>>,
        swipeLeft: GestureTarget,
        swipeRight: GestureTarget,
        reviewRecords: Map<String, ReviewRecord> = emptyMap(),
    ) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (labels.isEmpty()) {
                prefs.remove(Keys.CUSTOM_LABELS)
            } else {
                prefs[Keys.CUSTOM_LABELS] = AppPrefsCodec.encodeLabels(labels)
            }
            if (hidden.isEmpty()) {
                prefs.remove(Keys.HIDDEN_APPS)
            } else {
                prefs[Keys.HIDDEN_APPS] = AppPrefsCodec.encodeHidden(hidden)
            }
            if (overrides.isEmpty()) {
                prefs.remove(Keys.CATEGORY_OVERRIDES)
            } else {
                prefs[Keys.CATEGORY_OVERRIDES] = AppPrefsCodec.encodeCategories(overrides)
            }
            if (orders.isEmpty()) {
                prefs.remove(Keys.CATEGORY_APP_ORDERS)
            } else {
                prefs[Keys.CATEGORY_APP_ORDERS] = CategoryOrderCodec.encode(orders)
            }
            prefs[Keys.SWIPE_LEFT] = GestureCodec.encode(swipeLeft)
            prefs[Keys.SWIPE_RIGHT] = GestureCodec.encode(swipeRight)
            writeReviewState(prefs, reviewRecords)
        }
    }

    /** Opt-in/opt-out: off deletes every review record and timestamp, never touching hidden apps. */
    suspend fun setReviewEnabled(enabled: Boolean, now: Long) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            if (enabled) {
                prefs[Keys.REVIEW_ENABLED] = true
                prefs[Keys.REVIEW_ENABLED_AT] = now
                prefs[Keys.REVIEW_TRACKING_SINCE] = now
                prefs.remove(Keys.REVIEW_LAST_SAMPLE_AT)
                prefs.remove(Keys.REVIEW_STATE)
            } else {
                listOf(
                    Keys.REVIEW_ENABLED,
                    Keys.REVIEW_ENABLED_AT,
                    Keys.REVIEW_TRACKING_SINCE,
                    Keys.REVIEW_LAST_SAMPLE_AT,
                    Keys.REVIEW_STATE,
                ).forEach { prefs.remove(it) }
            }
        }
    }

    suspend fun setReviewRecords(records: Map<String, ReviewRecord>) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            writeReviewState(prefs, records)
        }
    }

    suspend fun setReviewThresholdDays(days: Int) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.REVIEW_THRESHOLD_DAYS] = AppReviewLogic.normalizeThresholdDays(days)
        }
    }

    suspend fun setNewWindowHours(hours: Int) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.NEW_WINDOW_HOURS] = NewAppLogic.normalizeWindowHours(hours)
        }
    }

    suspend fun applyReviewSample(
        trackingSince: Long,
        lastSampleAt: Long,
        records: Map<String, ReviewRecord>,
    ) {
        context.stillDataStore.edit { prefs ->
            prefs[Keys.SCHEMA] = SCHEMA_VERSION
            prefs[Keys.REVIEW_TRACKING_SINCE] = trackingSince
            prefs[Keys.REVIEW_LAST_SAMPLE_AT] = lastSampleAt
            writeReviewState(prefs, records)
        }
    }

    private fun writeReviewState(
        prefs: androidx.datastore.preferences.core.MutablePreferences,
        records: Map<String, ReviewRecord>,
    ) {
        val cleaned = records.filterValues { !it.isEmpty }
        if (cleaned.isEmpty()) {
            prefs.remove(Keys.REVIEW_STATE)
        } else {
            prefs[Keys.REVIEW_STATE] = AppReviewCodec.encode(cleaned)
        }
    }

    companion object {
        const val SCHEMA_VERSION = 9
        private const val SEPARATOR = "\n"

        fun encodeList(values: List<String>): String = values.joinToString(SEPARATOR)
        fun decodeList(value: String): List<String> =
            value.split(SEPARATOR).filter { it.isNotBlank() }

        /** Wrong-typed values under the same key name fall back to the default. */
        fun readReviewThresholdDays(prefs: Preferences): Int =
            AppReviewLogic.normalizeThresholdDays(
                try {
                    prefs[Keys.REVIEW_THRESHOLD_DAYS]
                } catch (_: ClassCastException) {
                    null
                },
            )

        fun readDrawerAlphabetIndex(prefs: Preferences): Boolean =
            try {
                prefs[Keys.DRAWER_ALPHABET_INDEX] ?: true
            } catch (_: ClassCastException) {
                true
            }

        fun readNewWindowHours(prefs: Preferences): Int =
            NewAppLogic.normalizeWindowHours(
                try {
                    prefs[Keys.NEW_WINDOW_HOURS]
                } catch (_: ClassCastException) {
                    null
                },
            )
    }
}
