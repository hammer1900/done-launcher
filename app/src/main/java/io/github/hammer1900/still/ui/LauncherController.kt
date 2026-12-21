// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import androidx.core.net.toUri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.AppCategory
import io.github.hammer1900.still.data.FontFamilyOption
import io.github.hammer1900.still.data.FontSizeOption
import io.github.hammer1900.still.data.GestureTarget
import io.github.hammer1900.still.data.HidePlacement
import io.github.hammer1900.still.data.HomeAlignment
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.NoteItem
import io.github.hammer1900.still.data.NotesLoadResult
import io.github.hammer1900.still.data.NotesStore
import io.github.hammer1900.still.data.ResolvedShortcut
import io.github.hammer1900.still.data.SettingsStore
import io.github.hammer1900.still.data.ShortcutKind
import io.github.hammer1900.still.data.StoredShortcut
import io.github.hammer1900.still.data.WeatherReading
import io.github.hammer1900.still.data.batteryPercent
import io.github.hammer1900.still.data.isBatteryCharging
import io.github.hammer1900.still.system.LocationProvider
import io.github.hammer1900.still.system.PackageResolver
import io.github.hammer1900.still.system.ScreenLockService
import io.github.hammer1900.still.system.UsageStatsReader
import io.github.hammer1900.still.system.WallpaperApplyResult
import io.github.hammer1900.still.system.WallpaperHelper
import io.github.hammer1900.still.system.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.Collator
import java.util.Locale
import java.util.UUID

enum class StillScreen {
    HOME,
    DRAWER,
    SETUP,
    HOME_APPS_PICKER,
    SHORTCUT_SETTINGS,
    SHORTCUT_PICKER,
    LAUNCHER_SETTINGS,
    SWIPE_PICKER,
    HOME_ALIGNMENT,
    WALLPAPER,
    WALLPAPER_FIRST_RUN,
    FONT_LICENCE,
    HIDDEN_APPS,
    NOTES,
}

class LauncherController(
    private val context: Context,
    private val scope: CoroutineScope,
) {
    private val appContext = context.applicationContext
    private val settingsStore = SettingsStore(appContext)
    private val notesStore = NotesStore(File(appContext.filesDir, "notes.json"))
    private val weatherRepository = WeatherRepository()

    var initialized by mutableStateOf(false)
        private set
    var launcherApps by mutableStateOf<List<LauncherApp>>(emptyList())
        private set
    var selectedHomeComponents by mutableStateOf<List<String>>(emptyList())
        private set
    var shortcuts by mutableStateOf<List<ResolvedShortcut>>(emptyList())
        private set
    var weather by mutableStateOf<WeatherReading?>(null)
        private set
    var locationOk by mutableStateOf(false)
        private set
    var hasLocationPermission by mutableStateOf(false)
        private set
    var locationServicesOn by mutableStateOf(true)
        private set
    var hasUsageAccess by mutableStateOf(false)
        private set
    var lockEnabled by mutableStateOf(false)
        private set
    var isDefaultLauncher by mutableStateOf(false)
        private set
    var screenTimeMs by mutableStateOf<Long?>(null)
        private set
    var screen by mutableStateOf(StillScreen.HOME)
        private set
    var roleHintDismissed by mutableStateOf(false)
        private set
    var usageSettingsFallback by mutableStateOf(false)
        private set
    var nowMillis by mutableLongStateOf(System.currentTimeMillis())
        private set
    var batteryPercent by mutableStateOf<Int?>(null)
        private set
    var batteryCharging by mutableStateOf(false)
        private set
    var fontFamily by mutableStateOf(FontFamilyOption.SYSTEM)
        private set
    var fontSize by mutableStateOf(FontSizeOption.DEFAULT)
        private set
    var homeAlignment by mutableStateOf(HomeAlignment.DEFAULT)
        private set
    var statusBarHidden by mutableStateOf(true)
        private set
    var hiddenApps by mutableStateOf<List<LauncherApp>>(emptyList())
        private set
    var swipeLeft by mutableStateOf<GestureTarget>(GestureTarget.Off)
        private set
    var swipeRight by mutableStateOf<GestureTarget>(GestureTarget.Off)
        private set
    var drawerAutoLaunch by mutableStateOf(true)
        private set
    var swipePickerLeft by mutableStateOf(true)
        private set
    var notes by mutableStateOf<List<NoteItem>>(emptyList())
        private set
    var notesLoadError by mutableStateOf(false)
        private set

    private var rawLauncherApps: List<LauncherApp> = emptyList()
    private var customLabels by mutableStateOf<Map<String, String>>(emptyMap())
    private var hiddenComponents by mutableStateOf<Set<String>>(emptySet())
    private var categoryOverrides by mutableStateOf<Map<String, AppCategory>>(emptyMap())

    private var setupSeen = false
    private var lockHintShown = false
    private var shortcutsCustom: List<StoredShortcut>? = null
    private var wallpaperFlowDone = false
    private var pickerParent = StillScreen.SETUP
    private var notesLoaded = false

    val homeApps: List<LauncherApp>
        get() {
            val byComponent = launcherApps.associateBy { it.component }
            return selectedHomeComponents.mapNotNull { byComponent[it] }
        }

    val displayWeather: WeatherReading?
        get() = if (hasLocationPermission && locationOk) weather else null

    // Hidden on every Still screen when the setting is on. Other apps control
    // their own status bar, so it reappears as soon as the user leaves Still.
    val hideStatusBar: Boolean
        get() = statusBarHidden

    suspend fun initialize() {
        val snapshot = settingsStore.load()
        setupSeen = snapshot.setupSeen
        lockHintShown = snapshot.lockHintShown
        weather = snapshot.weather
        shortcutsCustom = snapshot.shortcuts
        fontFamily = snapshot.fontFamily
        fontSize = snapshot.fontSize
        homeAlignment = snapshot.homeAlignment
        statusBarHidden = snapshot.statusBarHidden
        wallpaperFlowDone = snapshot.wallpaperFlowDone
        customLabels = snapshot.customLabels
        hiddenComponents = snapshot.hiddenComponents
        categoryOverrides = snapshot.categoryOverrides
        swipeLeft = snapshot.swipeLeft
        swipeRight = snapshot.swipeRight
        drawerAutoLaunch = snapshot.drawerAutoLaunch

        refreshPermissions()
        refreshBattery()
        refreshPackagesInternal()

        var selected = snapshot.homeApps
        if (selected == null) {
            selected = PackageResolver.resolveSeedHomeApps(appContext, launcherApps)
            settingsStore.setHomeApps(selected)
        }
        val valid = selected.distinct().filter { component ->
            launcherApps.any { it.component == component }
        }.take(MAX_HOME_APPS)
        selectedHomeComponents = valid
        if (valid != selected) settingsStore.setHomeApps(valid)

        loadNotesInternal()
        screen = if (!setupSeen) StillScreen.SETUP else StillScreen.HOME
        initialized = true
        onResume()
    }

    fun onResume() {
        if (!initialized) return
        refreshPermissions()
        refreshBattery()
        refreshClock()
        refreshScreenTime()
        scope.launch {
            refreshPackagesInternal()
            refreshWeatherInternal()
        }
    }

    fun tick() {
        refreshClock()
    }

    fun refreshClock() {
        nowMillis = System.currentTimeMillis()
        refreshBattery()
    }

    fun refreshBattery() {
        try {
            val intent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val status = intent?.getIntExtra(
                BatteryManager.EXTRA_STATUS,
                BatteryManager.BATTERY_STATUS_UNKNOWN,
            ) ?: BatteryManager.BATTERY_STATUS_UNKNOWN
            val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
            val percent = batteryPercent(level, scale)
            batteryPercent = percent
            batteryCharging = isBatteryCharging(percent, status, plugged)
        } catch (_: Exception) {
            batteryPercent = null
            batteryCharging = false
        }
    }

    fun refreshPermissions() {
        hasLocationPermission = LocationProvider.hasCoarsePermission(appContext)
        locationServicesOn = LocationProvider.isLocationEnabled(appContext)
        hasUsageAccess = UsageStatsReader.hasAccess(appContext)
        lockEnabled = ScreenLockService.isEnabled(appContext)
        isDefaultLauncher = PackageResolver.isDefaultHome(appContext)
        if (isDefaultLauncher) roleHintDismissed = false
    }

    private suspend fun refreshPackagesInternal() {
        val loaded = withContext(Dispatchers.IO) {
            PackageResolver.loadLauncherApps(appContext)
        }
        val rawComponents = loaded.map { it.component }.toSet()
        val prunedLabels = customLabels.filterKeys { it in rawComponents }
        val prunedHidden = hiddenComponents.filter { it in rawComponents }.toSet()
        val prunedOverrides = categoryOverrides.filterKeys { it in rawComponents }
        val prunedLeft = pruneGestureTarget(swipeLeft, rawComponents, prunedHidden)
        val prunedRight = pruneGestureTarget(swipeRight, rawComponents, prunedHidden)
        if (prunedLabels != customLabels ||
            prunedHidden != hiddenComponents ||
            prunedOverrides != categoryOverrides ||
            prunedLeft != swipeLeft ||
            prunedRight != swipeRight
        ) {
            customLabels = prunedLabels
            hiddenComponents = prunedHidden
            categoryOverrides = prunedOverrides
            swipeLeft = prunedLeft
            swipeRight = prunedRight
            settingsStore.applyPackageCleanup(
                labels = prunedLabels,
                hidden = prunedHidden,
                overrides = prunedOverrides,
                swipeLeft = prunedLeft,
                swipeRight = prunedRight,
            )
        }
        rawLauncherApps = loaded
        applyDerived()
    }

    private fun buildDisplayApps(
        apps: List<LauncherApp>,
        labels: Map<String, String>,
        hidden: Set<String>,
    ): List<LauncherApp> {
        val collator = Collator.getInstance(Locale.getDefault())
        return apps.asSequence()
            .filter { it.component !in hidden }
            .map { app ->
                val custom = labels[app.component]
                app.copy(
                    label = custom ?: app.label,
                    originalLabel = app.label,
                )
            }
            .sortedWith { a, b ->
                val compared = collator.compare(a.label, b.label)
                if (compared != 0) compared else a.label.compareTo(b.label, ignoreCase = true)
            }
            .toList()
    }

    private fun pruneGestureTarget(
        target: GestureTarget,
        rawComponents: Set<String>,
        hidden: Set<String>,
    ): GestureTarget {
        if (target is GestureTarget.App) {
            if (target.component !in rawComponents || target.component in hidden) {
                return GestureTarget.Off
            }
        }
        return target
    }

    /**
     * Rebuilds visible launcher apps, hidden apps list and shortcuts from raw
     * package data + stored component customizations; prunes references to
     * hidden/uninstalled apps.
     */
    private fun applyDerived() {
        val visible = buildDisplayApps(rawLauncherApps, customLabels, hiddenComponents)
        launcherApps = visible
        hiddenApps = buildDisplayApps(rawLauncherApps, customLabels, emptySet())
            .filter { it.component in hiddenComponents }

        val validHome = selectedHomeComponents.filter { component ->
            visible.any { it.component == component }
        }
        if (validHome != selectedHomeComponents) {
            selectedHomeComponents = validHome
            scope.launch { settingsStore.setHomeApps(validHome) }
        }

        val visibleByComponent = visible.associateBy { it.component }
        val custom = shortcutsCustom
        val resolved = if (custom == null) {
            PackageResolver.resolveDefaultShortcuts(appContext)
                .filter { it.component !in hiddenComponents }
                .map { shortcut ->
                    shortcut.copy(label = visibleByComponent[shortcut.component]?.label)
                }
        } else {
            PackageResolver.resolveStoredShortcuts(appContext, custom, visible)
                .filter { it.component !in hiddenComponents }
        }
        shortcuts = resolved
        if (custom != null) {
            val validComponents = resolved.map { it.component }.toSet()
            val pruned = custom.filter { it.component in validComponents }
            if (pruned != custom) {
                shortcutsCustom = pruned
                scope.launch { settingsStore.setShortcuts(pruned) }
            }
        }
    }

    fun refreshWeather() {
        if (!initialized) return
        scope.launch { refreshWeatherInternal() }
    }

    private suspend fun refreshWeatherInternal() {
        hasLocationPermission = LocationProvider.hasCoarsePermission(appContext)
        locationServicesOn = LocationProvider.isLocationEnabled(appContext)
        if (!hasLocationPermission || !locationServicesOn) {
            locationOk = false
            return
        }
        val location = withContext(Dispatchers.Main) {
            LocationProvider.currentLocation(appContext)
        }
        if (location == null) {
            locationOk = false
            return
        }
        locationOk = true
        val reading = weatherRepository.fetch(location.latitude, location.longitude)
        if (reading != null) {
            weather = reading
            settingsStore.saveWeather(reading)
        }
    }

    fun refreshScreenTime() {
        if (!initialized) return
        scope.launch {
            val hasAccess = withContext(Dispatchers.IO) { UsageStatsReader.hasAccess(appContext) }
            hasUsageAccess = hasAccess
            screenTimeMs = if (hasAccess) {
                withContext(Dispatchers.IO) { UsageStatsReader.todayForegroundMillis(appContext) }
            } else {
                null
            }
        }
    }

    fun onLocationPermissionResult(granted: Boolean) {
        hasLocationPermission = LocationProvider.hasCoarsePermission(appContext) || granted
        refreshWeather()
    }

    // Navigation -----------------------------------------------------------------

    fun goHome() {
        screen = StillScreen.HOME
    }

    fun openSettings() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun closeSettings() {
        screen = StillScreen.HOME
    }

    fun openShortcutSettings() {
        screen = StillScreen.SHORTCUT_SETTINGS
    }

    fun closeShortcutSettings() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openShortcutPicker() {
        if (shortcuts.size < MAX_SHORTCUTS) screen = StillScreen.SHORTCUT_PICKER
    }

    fun closeShortcutPicker() {
        screen = StillScreen.SHORTCUT_SETTINGS
    }

    fun openSwipePicker(left: Boolean) {
        swipePickerLeft = left
        screen = StillScreen.SWIPE_PICKER
    }

    fun closeSwipePicker() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun setSwipeTarget(left: Boolean, target: GestureTarget) {
        if (left) {
            swipeLeft = target
            scope.launch { settingsStore.setSwipeLeft(target) }
        } else {
            swipeRight = target
            scope.launch { settingsStore.setSwipeRight(target) }
        }
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openAlignment() {
        screen = StillScreen.HOME_ALIGNMENT
    }

    fun closeAlignment() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openWallpaper() {
        screen = StillScreen.WALLPAPER
    }

    fun closeWallpaper() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openFontLicence() {
        screen = StillScreen.FONT_LICENCE
    }

    fun closeFontLicence() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openHiddenApps() {
        screen = StillScreen.HIDDEN_APPS
    }

    fun closeHiddenApps() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openDrawer() {
        screen = StillScreen.DRAWER
    }

    fun closeDrawer() {
        screen = StillScreen.HOME
    }

    fun openPicker() {
        pickerParent = screen
        screen = StillScreen.HOME_APPS_PICKER
    }

    fun closePicker() {
        screen = pickerParent
    }

    fun finishSetup(showWallpaperStep: Boolean = true) {
        setupSeen = true
        scope.launch { settingsStore.setSetupSeen(true) }
        screen = if (showWallpaperStep && !wallpaperFlowDone) {
            StillScreen.WALLPAPER_FIRST_RUN
        } else {
            StillScreen.HOME
        }
    }

    fun finishWallpaperFirstRun() {
        wallpaperFlowDone = true
        scope.launch { settingsStore.setWallpaperFlowDone(true) }
        screen = StillScreen.HOME
    }

    fun finishWallpaperSettings() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    // Settings actions -----------------------------------------------------------

    fun updateFontFamily(option: FontFamilyOption) {
        fontFamily = option
        scope.launch { settingsStore.setFontFamily(option) }
    }

    fun updateFontSize(option: FontSizeOption) {
        fontSize = option
        scope.launch { settingsStore.setFontSize(option) }
    }

    fun updateHomeAlignment(alignment: HomeAlignment) {
        homeAlignment = alignment
        scope.launch { settingsStore.setHomeAlignment(alignment) }
    }

    fun updateStatusBarHidden(hidden: Boolean) {
        statusBarHidden = hidden
        scope.launch { settingsStore.setStatusBarHidden(hidden) }
    }

    fun updateDrawerAutoLaunch(enabled: Boolean) {
        drawerAutoLaunch = enabled
        scope.launch { settingsStore.setDrawerAutoLaunch(enabled) }
    }

    fun saveShortcuts(entries: List<StoredShortcut>) {
        val cleaned = entries
            .distinctBy { it.component }
            .take(MAX_SHORTCUTS)
        shortcutsCustom = cleaned
        shortcuts = PackageResolver.resolveStoredShortcuts(appContext, cleaned, launcherApps)
        scope.launch { settingsStore.setShortcuts(cleaned) }
    }

    fun shortcutsAsStored(): List<StoredShortcut> =
        shortcuts.map { StoredShortcut(component = it.component, action = it.action, kind = it.kind) }

    fun addShortcut(app: LauncherApp) {
        val current = shortcutsAsStored()
        if (current.size >= MAX_SHORTCUTS || current.any { it.component == app.component }) return
        saveShortcuts(current + StoredShortcut(component = app.component, action = null, kind = ShortcutKind.APP))
        screen = StillScreen.SHORTCUT_SETTINGS
    }

    fun moveShortcut(index: Int, delta: Int) {
        val current = shortcutsAsStored().toMutableList()
        val target = index + delta
        if (index !in current.indices || target !in current.indices) return
        val item = current.removeAt(index)
        current.add(target, item)
        saveShortcuts(current)
    }

    fun removeShortcut(component: String) {
        saveShortcuts(shortcutsAsStored().filterNot { it.component == component })
    }

    fun customLabelFor(component: String): String? = customLabels[component]

    fun originalLabelFor(component: String): String? =
        rawLauncherApps.firstOrNull { it.component == component }?.label

    fun categoryOverrideFor(component: String): AppCategory? = categoryOverrides[component]

    fun categoryFor(component: String): AppCategory =
        categoryOverrides[component]
            ?: rawLauncherApps.firstOrNull { it.component == component }?.autoCategory
            ?: AppCategory.OTHER

    fun setCustomLabel(component: String, rawLabel: String?) {
        val original = rawLauncherApps.firstOrNull { it.component == component }?.label ?: return
        val trimmed = rawLabel?.trim().orEmpty()
        if (trimmed.length > MAX_LABEL_LENGTH) return
        val updated = customLabels.toMutableMap()
        if (trimmed.isEmpty() || trimmed == original) {
            updated.remove(component)
        } else {
            updated[component] = trimmed
        }
        if (updated == customLabels) return
        customLabels = updated
        applyDerived()
        scope.launch { settingsStore.setCustomLabels(updated) }
    }

    fun setCategoryOverride(component: String, category: AppCategory?) {
        val updated = categoryOverrides.toMutableMap()
        if (category == null) {
            updated.remove(component)
        } else {
            updated[component] = category
        }
        if (updated == categoryOverrides) return
        categoryOverrides = updated
        scope.launch { settingsStore.setCategoryOverrides(updated) }
    }

    fun hidePlacements(component: String): List<HidePlacement> {
        val placements = ArrayList<HidePlacement>()
        if (swipeLeft == GestureTarget.App(component)) placements += HidePlacement.SWIPE_LEFT
        if (swipeRight == GestureTarget.App(component)) placements += HidePlacement.SWIPE_RIGHT
        if (selectedHomeComponents.contains(component)) placements += HidePlacement.HOME_APPS
        if (shortcuts.any { it.component == component }) placements += HidePlacement.RIGHT_SHORTCUTS
        return placements
    }

    fun hideApp(component: String) {
        if (rawLauncherApps.none { it.component == component }) return
        if (component in hiddenComponents) return
        val updatedHidden = hiddenComponents + component
        val updatedLeft = io.github.hammer1900.still.data.GestureCodec.clearApp(swipeLeft, component)
        val updatedRight = io.github.hammer1900.still.data.GestureCodec.clearApp(swipeRight, component)
        hiddenComponents = updatedHidden
        swipeLeft = updatedLeft
        swipeRight = updatedRight

        val visible = buildDisplayApps(rawLauncherApps, customLabels, updatedHidden)
        val visibleComponents = visible.map { it.component }.toSet()
        val updatedHome = selectedHomeComponents.filter { it in visibleComponents }
        selectedHomeComponents = updatedHome
        val updatedCustomShortcuts = shortcutsCustom?.let { stored ->
            stored.filterNot { it.component == component }
        }
        if (shortcutsCustom != null) shortcutsCustom = updatedCustomShortcuts

        applyDerived()
        scope.launch {
            settingsStore.applyHide(
                hidden = updatedHidden,
                swipeLeft = updatedLeft,
                swipeRight = updatedRight,
                homeApps = updatedHome,
                shortcuts = updatedCustomShortcuts,
            )
        }
    }

    fun restoreApp(component: String) {
        if (component !in hiddenComponents) return
        val updated = hiddenComponents - component
        hiddenComponents = updated
        applyDerived()
        scope.launch { settingsStore.setHiddenApps(updated) }
    }

    fun canUninstall(app: LauncherApp): Boolean =
        PackageResolver.canUninstall(appContext, app.packageName)

    fun openUninstall(app: LauncherApp): Boolean {
        if (!canUninstall(app)) return false
        val intent = Intent(Intent.ACTION_DELETE, "package:${app.packageName}".toUri()).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            appContext.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    suspend fun applyBlackWallpaper(): WallpaperApplyResult = WallpaperHelper.setBlack(appContext)

    suspend fun applyWallpaperFromUri(uri: Uri): WallpaperApplyResult =
        WallpaperHelper.setFromUri(appContext, uri)

    fun saveHomeApps(components: List<String>) {
        val cleaned = components.distinct().filter { component ->
            launcherApps.any { it.component == component }
        }.take(MAX_HOME_APPS)
        selectedHomeComponents = cleaned
        screen = pickerParent
        scope.launch { settingsStore.setHomeApps(cleaned) }
    }

    fun openLockSettings() {
        ScreenLockService.openSettings(appContext)
    }

    fun openUsageSettings() {
        usageSettingsFallback = !UsageStatsReader.openSettings(appContext)
    }

    fun triggerSwipe(left: Boolean) {
        if (screen != StillScreen.HOME) return
        when (val target = if (left) swipeLeft else swipeRight) {
            GestureTarget.Off -> Unit
            GestureTarget.Notes -> openNotes()
            is GestureTarget.App -> launchHomeApp(target.component)
        }
    }

    fun openNotes() {
        if (!notesLoaded) {
            scope.launch { loadNotesInternal() }
        }
        screen = StillScreen.NOTES
    }

    fun closeNotes() {
        screen = StillScreen.HOME
    }

    private suspend fun loadNotesInternal() {
        when (val result = withContext(Dispatchers.IO) { notesStore.load() }) {
            is NotesLoadResult.Success -> {
                notes = result.notes
                notesLoadError = false
            }
            NotesLoadResult.Corrupt -> {
                notes = emptyList()
                notesLoadError = true
            }
        }
        notesLoaded = true
    }

    fun retryLoadNotes() {
        scope.launch { loadNotesInternal() }
    }

    private fun persistNotes(updated: List<NoteItem>, onResult: (Boolean) -> Unit = {}) {
        if (!notesLoaded || notesLoadError || updated.size > MAX_NOTES ||
            updated.any { it.text.codePointCount(0, it.text.length) > MAX_NOTE_LENGTH }
        ) {
            onResult(false)
            return
        }
        scope.launch {
            val ok = withContext(Dispatchers.IO) { notesStore.save(updated) }
            if (ok) notes = updated
            onResult(ok)
        }
    }

    fun addNote(text: String, onResult: (Boolean) -> Unit = {}) {
        if (text.isBlank() || notes.size >= MAX_NOTES) {
            onResult(false)
            return
        }
        val updated = listOf(NoteItem(UUID.randomUUID().toString(), text, false)) + notes
        persistNotes(updated, onResult)
    }

    fun updateNote(id: String, text: String, onResult: (Boolean) -> Unit = {}) {
        val index = notes.indexOfFirst { it.id == id }
        if (index < 0 || text.isBlank()) {
            onResult(false)
            return
        }
        val updated = notes.toMutableList()
        updated[index] = updated[index].copy(text = text)
        persistNotes(updated, onResult)
    }

    fun toggleNoteDone(id: String, onResult: (Boolean) -> Unit = {}) {
        val index = notes.indexOfFirst { it.id == id }
        if (index < 0) {
            onResult(false)
            return
        }
        val updated = notes.toMutableList()
        updated[index] = updated[index].copy(done = !updated[index].done)
        persistNotes(updated, onResult)
    }

    fun deleteNotes(ids: Set<String>, onResult: (Boolean) -> Unit = {}) {
        val updated = notes.filterNot { it.id in ids }
        if (updated.size == notes.size) {
            onResult(true)
            return
        }
        persistNotes(updated, onResult)
    }

    fun openClockApp() {
        PackageResolver.launchClock(appContext)
    }

    fun openCalendarApp() {
        PackageResolver.launchCalendar(appContext, System.currentTimeMillis())
    }

    fun openWeatherApp() {
        PackageResolver.launchWeather(appContext)
    }

    fun launchHomeApp(component: String) {
        if (!PackageResolver.launchComponent(appContext, component)) {
            scope.launch { refreshPackagesInternal() }
        }
    }

    fun launchShortcut(shortcut: ResolvedShortcut) {
        if (!PackageResolver.launchComponent(appContext, shortcut.component, shortcut.action)) {
            scope.launch { refreshPackagesInternal() }
        }
    }

    fun launchApp(app: LauncherApp) {
        if (!PackageResolver.launchComponent(appContext, app.component)) {
            scope.launch { refreshPackagesInternal() }
        }
    }

    fun onDoubleTapLock() {
        lockEnabled = ScreenLockService.isEnabled(appContext)
        if (ScreenLockService.lockNow()) return
        if (!lockHintShown) {
            lockHintShown = true
            scope.launch { settingsStore.setLockHintShown(true) }
            Toast.makeText(appContext, R.string.lock_unavailable_hint, Toast.LENGTH_SHORT).show()
        }
        openSettings()
    }

    fun dismissRoleHint() {
        roleHintDismissed = true
    }

    fun handleHomeIntent() {
        screen = StillScreen.HOME
        refreshPermissions()
        refreshClock()
    }

    companion object {
        const val MAX_HOME_APPS = 5
        const val MAX_SHORTCUTS = 3
        const val MAX_LABEL_LENGTH = 40
        const val MAX_NOTES = 500
        const val MAX_NOTE_LENGTH = 2_000
    }
}
