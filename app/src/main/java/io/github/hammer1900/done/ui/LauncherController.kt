// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import androidx.core.net.toUri
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.AppCategory
import io.github.hammer1900.done.data.AppReviewLogic
import io.github.hammer1900.done.data.ReviewApp
import io.github.hammer1900.done.data.ReviewRecord
import io.github.hammer1900.done.data.AppCategoryDef
import io.github.hammer1900.done.data.CategoryIds
import io.github.hammer1900.done.data.CategoryLogic
import io.github.hammer1900.done.data.CategoryNameError
import io.github.hammer1900.done.data.CategoryView
import io.github.hammer1900.done.data.FontFamilyOption
import io.github.hammer1900.done.data.FontSizeOption
import io.github.hammer1900.done.data.GestureTarget
import io.github.hammer1900.done.data.HidePlacement
import io.github.hammer1900.done.data.HomeAlignment
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.NewAppLogic
import io.github.hammer1900.done.data.NoteItem
import io.github.hammer1900.done.data.NotesLoadResult
import io.github.hammer1900.done.data.NotesStore
import io.github.hammer1900.done.data.ResolvedShortcut
import io.github.hammer1900.done.data.SettingsStore
import io.github.hammer1900.done.data.StarPromptLogic
import io.github.hammer1900.done.data.ShortcutIcon
import io.github.hammer1900.done.data.ShortcutKind
import io.github.hammer1900.done.data.StoredShortcut
import io.github.hammer1900.done.data.WeatherReading
import io.github.hammer1900.done.data.batteryPercent
import io.github.hammer1900.done.data.MAX_APP_LABEL_LENGTH
import io.github.hammer1900.done.data.appLabelOverride
import io.github.hammer1900.done.data.normalizedAppLabelInput
import io.github.hammer1900.done.data.validateCategoryName
import io.github.hammer1900.done.system.LastUsedSample
import io.github.hammer1900.done.system.LocationProvider
import io.github.hammer1900.done.system.PackageResolver
import io.github.hammer1900.done.system.ScreenLockService
import io.github.hammer1900.done.system.UsageStatsReader
import io.github.hammer1900.done.system.WallpaperApplyResult
import io.github.hammer1900.done.system.WallpaperHelper
import io.github.hammer1900.done.system.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.Collator
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class StillScreen {
    HOME,
    DRAWER,
    SETUP,
    HOME_APPS_PICKER,
    SHORTCUT_SETTINGS,
    SHORTCUT_PICKER,
    SHORTCUT_ICON_PICKER,
    LAUNCHER_SETTINGS,
    SWIPE_PICKER,
    HOME_ALIGNMENT,
    WALLPAPER,
    WALLPAPER_FIRST_RUN,
    FONT_LICENCE,
    HIDDEN_APPS,
    NOTES,
    CATEGORIES,
    CATEGORY_APPS,
    REPLACE_PICKER,
    REVIEW_APPS,
    FAQ,
}

sealed interface ReplaceTarget {
    val index: Int
    val label: String

    data class HomeApp(override val index: Int, override val label: String) : ReplaceTarget
    data class Shortcut(override val index: Int, override val label: String) : ReplaceTarget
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
    var iconPickerComponent by mutableStateOf<String?>(null)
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
    var drawerCategoryView by mutableStateOf(CategoryView.DEFAULT)
        private set
    var drawerAutoKeyboard by mutableStateOf(true)
    var drawerAlphabetIndex by mutableStateOf(true)
        private set
    var starPromptDone by mutableStateOf(false)
        private set
    var starPromptNextAt by mutableLongStateOf(0L)
        private set
    var categories by mutableStateOf<List<AppCategoryDef>>(emptyList())
        private set
    var categoryAppOrders by mutableStateOf<Map<String, List<String>>>(emptyMap())
        private set
    var drawerSession by mutableIntStateOf(0)
        private set
    var replaceTarget by mutableStateOf<ReplaceTarget?>(null)
        private set
    var categoriesParent by mutableStateOf(StillScreen.LAUNCHER_SETTINGS)
        private set
    var editedCategoryId by mutableStateOf<String?>(null)
        private set
    var editedCategoryPending by mutableStateOf(false)
        private set
    var swipePickerLeft by mutableStateOf(true)
        private set
    var notes by mutableStateOf<List<NoteItem>>(emptyList())
        private set
    var notesLoadError by mutableStateOf(false)
        private set
    var reviewEnabled by mutableStateOf(false)
    var reviewThresholdDays by mutableIntStateOf(AppReviewLogic.DEFAULT_THRESHOLD_DAYS)
        private set
    var newWindowHours by mutableIntStateOf(NewAppLogic.DEFAULT_WINDOW_HOURS)
        private set
    var reviewView by mutableStateOf(AppReviewLogic.ReviewView(warmingUp = false, items = emptyList()))
        private set

    val reviewItems: List<AppReviewLogic.ReviewItem>
        get() = reviewView.items
    val reviewWarmingUp: Boolean
        get() = reviewView.warmingUp

    private var rawLauncherApps: List<LauncherApp> = emptyList()
    private var customLabels by mutableStateOf<Map<String, String>>(emptyMap())
    private var hiddenComponents by mutableStateOf<Set<String>>(emptySet())
    private var categoryOverrides by mutableStateOf<Map<String, String>>(emptyMap())

    private var setupSeen = false
    private var lockHintShown = false
    private var shortcutsCustom: List<StoredShortcut>? = null
    private var wallpaperFlowDone = false
    private var pickerParent = StillScreen.SETUP
    private var iconPickerParent = StillScreen.HOME
    private var notesLoaded = false
    private var reviewEnabledAt = 0L
    private var reviewTrackingSince = 0L
    private var reviewLastSampleAt = 0L
    private var reviewRecords: Map<String, ReviewRecord> = emptyMap()
    private var reviewAccessLost = false
    private var reviewSampling = false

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

    val starPromptDue: Boolean
        get() = initialized && setupSeen && screen == StillScreen.HOME &&
            StarPromptLogic.isDue(starPromptDone, starPromptNextAt, nowMillis)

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
        val loadedCategories = snapshot.categories ?: defaultCategoriesFromResources()
        categories = loadedCategories.filterNot { it.id == CategoryIds.OTHER } +
            loadedCategories.filter { it.id == CategoryIds.OTHER }
        if (snapshot.categories != null && categories != snapshot.categories) {
            scope.launch { settingsStore.setCategories(categories) }
        }
        categoryAppOrders = snapshot.categoryAppOrders
        val validCategoryIds = categories.map { it.id }.toSet()
        val filteredOverrides = snapshot.categoryOverrides.filterValues { it in validCategoryIds }
        categoryOverrides = filteredOverrides
        if (filteredOverrides != snapshot.categoryOverrides) {
            scope.launch { settingsStore.setCategoryOverrides(filteredOverrides) }
        }
        swipeLeft = snapshot.swipeLeft
        swipeRight = snapshot.swipeRight
        drawerAutoLaunch = snapshot.drawerAutoLaunch
        drawerCategoryView = snapshot.drawerCategoryView
        drawerAutoKeyboard = snapshot.drawerAutoKeyboard
        drawerAlphabetIndex = snapshot.drawerAlphabetIndex
        starPromptDone = snapshot.starPromptDone
        starPromptNextAt = snapshot.starPromptNextAt
        reviewEnabled = snapshot.reviewEnabled
        reviewEnabledAt = snapshot.reviewEnabledAt
        reviewTrackingSince = snapshot.reviewTrackingSince
        reviewLastSampleAt = snapshot.reviewLastSampleAt
        reviewRecords = snapshot.reviewRecords
        reviewThresholdDays = snapshot.reviewThresholdDays
        newWindowHours = snapshot.newWindowHours
        reviewAccessLost = false
        reviewSampling = false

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

    fun snoozeStarPrompt() {
        val next = StarPromptLogic.snoozeNextAt(System.currentTimeMillis())
        starPromptNextAt = next
        scope.launch { settingsStore.setStarPromptNextAt(next) }
    }

    fun markStarPromptStarred() {
        starPromptDone = true
        scope.launch { settingsStore.setStarPromptDone(true) }
    }

    fun refreshClock() {
        nowMillis = System.currentTimeMillis()
        refreshBattery()
        if (reviewEnabled) refreshReviewDerived()
    }

    fun refreshBattery() {
        try {
            val intent = appContext.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            batteryPercent = batteryPercent(level, scale)
        } catch (_: Exception) {
            batteryPercent = null
        }
    }

    fun refreshPermissions() {
        hasLocationPermission = LocationProvider.hasCoarsePermission(appContext)
        locationServicesOn = LocationProvider.isLocationEnabled(appContext)
        val hadUsageAccess = hasUsageAccess
        hasUsageAccess = UsageStatsReader.hasAccess(appContext)
        if (initialized && reviewEnabled) {
            when {
                hadUsageAccess && !hasUsageAccess -> {
                    reviewAccessLost = true
                }
                !hadUsageAccess && hasUsageAccess -> {
                    // First grant or re-grant: re-baseline from now, never age a gap.
                    reviewTrackingSince = System.currentTimeMillis()
                    reviewLastSampleAt = 0L
                    reviewAccessLost = true
                    refreshReviewDerived()
                }
            }
        }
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
        val validCategoryIds = categories.map { it.id }.toSet()
        val prunedOverrides = categoryOverrides
            .filterKeys { it in rawComponents }
            .filterValues { it in validCategoryIds }
        val prunedOrders = CategoryLogic.pruneOrders(
            orders = categoryAppOrders,
            categories = categories,
            apps = loaded,
            overrides = prunedOverrides,
        )
        val prunedLeft = pruneGestureTarget(swipeLeft, rawComponents, prunedHidden)
        val prunedRight = pruneGestureTarget(swipeRight, rawComponents, prunedHidden)
        val prunedReview = AppReviewLogic.pruneRecords(reviewRecords, rawComponents)
        if (prunedLabels != customLabels ||
            prunedHidden != hiddenComponents ||
            prunedOverrides != categoryOverrides ||
            prunedOrders != categoryAppOrders ||
            prunedLeft != swipeLeft ||
            prunedRight != swipeRight ||
            prunedReview != reviewRecords
        ) {
            customLabels = prunedLabels
            hiddenComponents = prunedHidden
            categoryOverrides = prunedOverrides
            categoryAppOrders = prunedOrders
            swipeLeft = prunedLeft
            swipeRight = prunedRight
            reviewRecords = prunedReview
            settingsStore.applyPackageCleanup(
                labels = prunedLabels,
                hidden = prunedHidden,
                overrides = prunedOverrides,
                orders = prunedOrders,
                swipeLeft = prunedLeft,
                swipeRight = prunedRight,
                reviewRecords = prunedReview,
            )
        }
        rawLauncherApps = loaded
        applyDerived()
        refreshReviewDerived()
        maybeSampleReview()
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
        refreshReviewDerived()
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

    fun openShortcutIconPicker(component: String) {
        if (shortcuts.none { it.component == component }) return
        iconPickerComponent = component
        iconPickerParent = if (screen == StillScreen.SHORTCUT_SETTINGS) {
            StillScreen.SHORTCUT_SETTINGS
        } else {
            StillScreen.HOME
        }
        screen = StillScreen.SHORTCUT_ICON_PICKER
    }

    fun closeShortcutIconPicker() {
        iconPickerComponent = null
        screen = iconPickerParent
    }

    /** Applies a validated icon token (or null for Default) to the open picker slot, then pops. */
    fun applyShortcutIcon(token: String?) {
        if (screen != StillScreen.SHORTCUT_ICON_PICKER) return
        val target = iconPickerComponent ?: return
        val validated = token?.let { ShortcutIcon.fromToken(it)?.token }
        if (token != null && validated == null) return
        val current = shortcutsAsStored()
        val index = current.indexOfFirst { it.component == target }
        if (index < 0) {
            closeShortcutIconPicker()
            return
        }
        val updated = current.toMutableList()
        updated[index] = updated[index].copy(icon = validated)
        if (updated != current) saveShortcuts(updated)
        iconPickerComponent = null
        screen = iconPickerParent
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

    fun openFaq() {
        screen = StillScreen.FAQ
    }

    fun closeFaq() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openHiddenApps() {
        screen = StillScreen.HIDDEN_APPS
    }

    fun closeHiddenApps() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openReviewApps() {
        screen = StillScreen.REVIEW_APPS
    }

    fun closeReviewApps() {
        screen = StillScreen.LAUNCHER_SETTINGS
    }

    fun openDrawer() {
        drawerSession += 1
        screen = StillScreen.DRAWER
    }

    fun closeDrawer() {
        screen = StillScreen.HOME
    }

    fun openCategories(fromSettings: Boolean) {
        categoriesParent = if (fromSettings) StillScreen.LAUNCHER_SETTINGS else StillScreen.DRAWER
        screen = StillScreen.CATEGORIES
    }

    fun closeCategories() {
        screen = categoriesParent
    }

    fun openCategoryApps(categoryId: String, pending: Boolean = false) {
        editedCategoryId = categoryId
        editedCategoryPending = pending
        screen = StillScreen.CATEGORY_APPS
    }

    fun openNewCategoryDraft() {
        editedCategoryId = CategoryIds.newCustomId()
        editedCategoryPending = true
        screen = StillScreen.CATEGORY_APPS
    }

    fun closeCategoryApps() {
        editedCategoryId = null
        editedCategoryPending = false
        screen = StillScreen.CATEGORIES
    }

    fun openPicker() {
        pickerParent = screen
        screen = StillScreen.HOME_APPS_PICKER
    }

    fun closePicker() {
        screen = pickerParent
    }

    fun openReplacePickerForHomeApp(index: Int, label: String) {
        if (index !in selectedHomeComponents.indices) return
        replaceTarget = ReplaceTarget.HomeApp(index, label)
        screen = StillScreen.REPLACE_PICKER
    }

    fun openReplacePickerForShortcut(index: Int, label: String) {
        if (index !in shortcuts.indices) return
        replaceTarget = ReplaceTarget.Shortcut(index, label)
        screen = StillScreen.REPLACE_PICKER
    }

    fun closeReplacePicker() {
        replaceTarget = null
        screen = StillScreen.HOME
    }

    val replaceCandidates: List<LauncherApp>
        get() = when (val target = replaceTarget) {
            is ReplaceTarget.HomeApp -> {
                val excluded = selectedHomeComponents.toSet()
                launcherApps.filter { it.component !in excluded }
            }
            is ReplaceTarget.Shortcut -> {
                val excluded = shortcuts.map { it.component }.toSet()
                launcherApps.filter { it.component !in excluded }
            }
            null -> emptyList()
        }

    fun replaceWith(component: String): Boolean {
        val target = replaceTarget ?: return false
        val replaced = when (target) {
            is ReplaceTarget.HomeApp -> replaceHomeApp(target.index, component)
            is ReplaceTarget.Shortcut -> replaceShortcut(target.index, component)
        }
        if (replaced) {
            replaceTarget = null
            screen = StillScreen.HOME
        }
        return replaced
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

    fun updateDrawerCategoryView(view: CategoryView) {
        val effective = if (view == CategoryView.NONE) CategoryView.NONE else CategoryView.CHIPS
        drawerCategoryView = effective
        scope.launch { settingsStore.setDrawerCategoryView(effective) }
    }

    fun updateDrawerAutoKeyboard(enabled: Boolean) {
        drawerAutoKeyboard = enabled
        scope.launch { settingsStore.setDrawerAutoKeyboard(enabled) }
    }

    fun updateDrawerAlphabetIndex(enabled: Boolean) {
        drawerAlphabetIndex = enabled
        scope.launch { settingsStore.setDrawerAlphabetIndex(enabled) }
    }

    /** Re-evaluates stored review data only; never samples or changes timers. */
    fun updateReviewThresholdDays(days: Int) {
        val normalized = AppReviewLogic.normalizeThresholdDays(days)
        if (normalized == reviewThresholdDays) return
        reviewThresholdDays = normalized
        refreshReviewDerived()
        scope.launch { settingsStore.setReviewThresholdDays(normalized) }
    }

    fun updateNewWindowHours(hours: Int) {
        val normalized = NewAppLogic.normalizeWindowHours(hours)
        if (normalized == newWindowHours) return
        newWindowHours = normalized
        scope.launch { settingsStore.setNewWindowHours(normalized) }
    }

    fun addHomeApp(app: LauncherApp): Boolean {
        if (selectedHomeComponents.size >= MAX_HOME_APPS) return false
        if (app.component in selectedHomeComponents) return false
        if (launcherApps.none { it.component == app.component }) return false
        persistHomeApps(selectedHomeComponents + app.component)
        return true
    }

    private fun defaultCategoriesFromResources(): List<AppCategoryDef> = listOf(
        AppCategoryDef(CategoryIds.GAMES, appContext.getString(R.string.category_games)),
        AppCategoryDef(CategoryIds.SOCIAL, appContext.getString(R.string.category_social)),
        AppCategoryDef(CategoryIds.PRODUCTIVITY, appContext.getString(R.string.category_productivity)),
        AppCategoryDef(CategoryIds.MEDIA, appContext.getString(R.string.category_media)),
        AppCategoryDef(CategoryIds.OTHER, appContext.getString(R.string.category_other)),
    )

    fun saveShortcuts(entries: List<StoredShortcut>) {
        val cleaned = entries
            .distinctBy { it.component }
            .take(MAX_SHORTCUTS)
        shortcutsCustom = cleaned
        shortcuts = PackageResolver.resolveStoredShortcuts(appContext, cleaned, launcherApps)
        scope.launch { settingsStore.setShortcuts(cleaned) }
    }

    fun shortcutsAsStored(): List<StoredShortcut> =
        shortcuts.map { StoredShortcut(component = it.component, action = it.action, kind = it.kind, icon = it.icon) }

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

    fun reorderShortcuts(orderedComponents: List<String>) {
        val current = shortcutsAsStored()
        if (current.size < 2) return
        val byComponent = current.associateBy { it.component }
        val ids = orderedComponents.distinct().filter { it in byComponent } +
            current.map { it.component }.filterNot { it in orderedComponents }
        val updated = ids.mapNotNull { byComponent[it] }
        if (updated == current) return
        saveShortcuts(updated)
    }

    fun replaceShortcut(index: Int, component: String): Boolean {
        val current = shortcutsAsStored()
        if (index !in current.indices) return false
        if (launcherApps.none { it.component == component }) return false
        if (current.withIndex().any { it.index != index && it.value.component == component }) return false
        val replacement = StoredShortcut(
            component = component,
            action = null,
            kind = ShortcutKind.APP,
            icon = null,
        )
        if (current[index] == replacement) return true
        val updated = current.toMutableList()
        updated[index] = replacement
        saveShortcuts(updated)
        return true
    }

    fun removeShortcut(component: String) {
        saveShortcuts(shortcutsAsStored().filterNot { it.component == component })
    }

    fun customLabelFor(component: String): String? = customLabels[component]

    fun originalLabelFor(component: String): String? =
        rawLauncherApps.firstOrNull { it.component == component }?.label

    fun categoryById(id: String): AppCategoryDef? = categories.firstOrNull { it.id == id }

    fun categoryNameFor(id: String): String =
        categories.firstOrNull { it.id == id }?.name
            ?: categories.firstOrNull { it.id == CategoryIds.OTHER }?.name
            ?: appContext.getString(R.string.category_other)

    fun categoryOverrideIdFor(component: String): String? =
        categoryOverrides[component]?.takeIf { id -> categories.any { it.id == id } }

    /** Any explicit override entry, including an explicit Other override. */
    fun hasCategoryOverride(component: String): Boolean =
        categoryOverrides.containsKey(component)

    fun categoryIdFor(component: String): String {
        val overrideId = categoryOverrideIdFor(component)
        val auto = rawLauncherApps.firstOrNull { it.component == component }?.autoCategory
            ?: AppCategory.OTHER
        return CategoryLogic.effectiveCategoryId(overrideId, auto, categories)
    }

    fun categoryAppCount(categoryId: String): Int =
        launcherApps.count { categoryIdFor(it.component) == categoryId }

    private fun autoCategoryFor(component: String): AppCategory =
        rawLauncherApps.firstOrNull { it.component == component }?.autoCategory ?: AppCategory.OTHER

    private fun autoCategoryIdFor(component: String): String =
        CategoryLogic.effectiveCategoryId(null, autoCategoryFor(component), categories)

    fun orderedCategoryApps(
        categoryId: String,
        apps: List<LauncherApp> = launcherApps,
    ): List<LauncherApp> {
        val members = apps.filter { categoryIdFor(it.component) == categoryId }
        val byComponent = members.associateBy { it.component }
        val ordered = CategoryLogic.orderedComponents(
            storedOrder = categoryAppOrders[categoryId],
            allMemberComponents = members.map { it.component },
        )
        return ordered.mapNotNull { byComponent[it] }
    }

    fun reorderCategoryApps(categoryId: String, visibleOrderedComponents: List<String>) {
        if (categories.none { it.id == categoryId }) return
        val visibleMembers = launcherApps
            .filter { categoryIdFor(it.component) == categoryId }
            .map { it.component }
        val visibleSet = visibleMembers.toSet()
        val requested = visibleOrderedComponents.distinct().filter { it in visibleSet }
        val normalizedVisible = requested + visibleMembers.filterNot { it in requested }
        val allMembers = buildDisplayApps(rawLauncherApps, customLabels, emptySet())
            .filter { categoryIdFor(it.component) == categoryId }
            .map { it.component }
        val newOrder = CategoryLogic.reorderMembers(
            storedOrder = categoryAppOrders[categoryId],
            allMemberComponents = allMembers,
            visibleOrderedComponents = normalizedVisible,
        )
        val updated = categoryAppOrders.toMutableMap()
        if (newOrder.isEmpty()) updated.remove(categoryId) else updated[categoryId] = newOrder
        if (updated == categoryAppOrders) return
        categoryAppOrders = updated
        scope.launch { settingsStore.setCategoryAppOrders(updated) }
    }

    fun setCategoryOverride(component: String, categoryId: String?) {
        if (categoryId != null && categories.none { it.id == categoryId }) return
        val oldEffective = categoryIdFor(component)
        val updated = categoryOverrides.toMutableMap()
        if (categoryId == null) {
            updated.remove(component)
        } else {
            updated[component] = categoryId
        }
        if (updated == categoryOverrides) return
        val newEffective = CategoryLogic.effectiveCategoryId(
            categoryId,
            autoCategoryFor(component),
            categories,
        )
        val updatedOrders = CategoryLogic.updateOrdersForOverrideChange(
            orders = categoryAppOrders,
            component = component,
            oldCategoryId = oldEffective,
            newCategoryId = newEffective,
        )
        categoryOverrides = updated
        categoryAppOrders = updatedOrders
        scope.launch { settingsStore.applyCategoryMembership(updated, updatedOrders) }
    }

    fun toggleCategoryMembership(component: String, categoryId: String) {
        if (categories.none { it.id == categoryId }) return
        val override = categoryOverrideIdFor(component)
        val effective = categoryIdFor(component)
        val autoId = autoCategoryIdFor(component)
        val target = CategoryLogic.toggleMembershipOverride(override, effective, autoId, categoryId)
        if (target == override) return
        val newEffective = CategoryLogic.effectiveCategoryId(target, autoCategoryFor(component), categories)
        if (newEffective == effective) return
        setCategoryOverride(component, target)
    }

    fun reorderCategories(orderedIds: List<String>) {
        val byId = categories.associateBy { it.id }
        val ids = orderedIds.distinct().filter { it in byId } +
            categories.map { it.id }.filterNot { it in orderedIds }
        val nonOther = ids.filterNot { it == CategoryIds.OTHER }
        val updated = nonOther.mapNotNull { byId[it] } + listOfNotNull(byId[CategoryIds.OTHER])
        if (updated == categories) return
        categories = updated
        scope.launch { settingsStore.setCategories(updated) }
    }

    fun addCategory(id: String, rawName: String): CategoryNameError? {
        val error = validateCategoryName(rawName, categories, ignoreId = null)
        if (error != null) return error
        if (categories.any { it.id == id }) return null
        val trimmed = rawName.trim()
        val updated = categories.toMutableList()
        val otherIndex = updated.indexOfFirst { it.id == CategoryIds.OTHER }
        val entry = AppCategoryDef(id, trimmed)
        if (otherIndex >= 0) updated.add(otherIndex, entry) else updated.add(entry)
        categories = updated
        editedCategoryPending = false
        scope.launch { settingsStore.setCategories(updated) }
        return null
    }

    fun renameCategory(id: String, rawName: String): CategoryNameError? {
        if (id == CategoryIds.OTHER) return null
        val error = validateCategoryName(rawName, categories, ignoreId = id)
        if (error != null) return error
        val trimmed = rawName.trim()
        val updated = categories.map { category ->
            if (category.id == id) category.copy(name = trimmed) else category
        }
        if (updated == categories) return null
        categories = updated
        scope.launch { settingsStore.setCategories(updated) }
        return null
    }

    fun deleteCategory(id: String) {
        val result = CategoryLogic.deleteCategory(categories, categoryOverrides, id) ?: return
        val updatedOrders = categoryAppOrders - id
        categories = result.categories
        categoryOverrides = result.overrides
        categoryAppOrders = updatedOrders
        if (editedCategoryId == id) {
            editedCategoryId = null
            editedCategoryPending = false
        }
        scope.launch {
            settingsStore.applyCategoryDelete(result.categories, result.overrides, updatedOrders)
        }
    }

    fun setCustomLabel(component: String, rawLabel: String?) {
        val original = rawLauncherApps.firstOrNull { it.component == component }?.label ?: return
        val trimmed = normalizedAppLabelInput(rawLabel.orEmpty())
        if (trimmed.length > MAX_APP_LABEL_LENGTH) return
        val updated = customLabels.toMutableMap()
        val override = appLabelOverride(rawLabel, original)
        if (override == null) {
            updated.remove(component)
        } else {
            updated[component] = override
        }
        if (updated == customLabels) return
        customLabels = updated
        applyDerived()
        scope.launch { settingsStore.setCustomLabels(updated) }
    }

    fun hidePlacements(component: String): List<HidePlacement> {
        val placements = ArrayList<HidePlacement>()
        if (swipeLeft == GestureTarget.App(component)) placements += HidePlacement.SWIPE_LEFT
        if (swipeRight == GestureTarget.App(component)) placements += HidePlacement.SWIPE_RIGHT
        if (selectedHomeComponents.contains(component)) placements += HidePlacement.HOME_APPS
        if (shortcuts.any { it.component == component }) placements += HidePlacement.RIGHT_SHORTCUTS
        return placements
    }

    fun refreshReviewDerived() {
        if (!reviewEnabled) {
            reviewView = AppReviewLogic.ReviewView(warmingUp = false, items = emptyList())
            return
        }
        val now = if (nowMillis > 0L) nowMillis else System.currentTimeMillis()
        val apps = rawLauncherApps.map { app ->
            ReviewApp(
                component = app.component,
                packageName = app.packageName,
                label = customLabels[app.component] ?: app.label,
                firstInstallTime = app.firstInstallTime,
            )
        }
        reviewView = AppReviewLogic.evaluate(
            apps = apps,
            hidden = hiddenComponents,
            enabledAt = reviewEnabledAt,
            trackingSince = reviewTrackingSince,
            records = reviewRecords,
            now = now,
            zone = TimeZone.getDefault(),
            thresholdDays = reviewThresholdDays,
        )
    }

    fun appForComponent(component: String): LauncherApp? {
        val app = rawLauncherApps.firstOrNull { it.component == component } ?: return null
        return app.copy(
            label = customLabels[app.component] ?: app.label,
            originalLabel = app.label,
        )
    }

    private fun validReviewRecords(records: Map<String, ReviewRecord>): Map<String, ReviewRecord> =
        AppReviewLogic.pruneRecords(records, rawLauncherApps.map { it.component }.toSet())

    private fun updateReviewRecords(updated: Map<String, ReviewRecord>) {
        val pruned = validReviewRecords(updated)
        if (pruned == reviewRecords) return
        reviewRecords = pruned
        refreshReviewDerived()
        scope.launch { settingsStore.setReviewRecords(pruned) }
    }

    fun enableReview() {
        if (reviewEnabled) return
        val now = System.currentTimeMillis()
        reviewEnabled = true
        reviewEnabledAt = now
        reviewTrackingSince = now
        reviewLastSampleAt = 0L
        reviewRecords = emptyMap()
        reviewAccessLost = false
        refreshPermissions()
        refreshReviewDerived()
        scope.launch {
            settingsStore.setReviewEnabled(true, now)
            maybeSampleReview()
        }
    }

    fun disableReview() {
        if (!reviewEnabled) return
        val now = System.currentTimeMillis()
        reviewEnabled = false
        reviewEnabledAt = 0L
        reviewTrackingSince = 0L
        reviewLastSampleAt = 0L
        reviewRecords = emptyMap()
        reviewAccessLost = false
        reviewSampling = false
        refreshReviewDerived()
        scope.launch { settingsStore.setReviewEnabled(false, now) }
    }

    fun snoozeReview(component: String) {
        if (!reviewEnabled) return
        if (rawLauncherApps.none { it.component == component }) return
        val now = System.currentTimeMillis()
        val existing = reviewRecords[component] ?: ReviewRecord()
        updateReviewRecords(
            reviewRecords + (component to existing.copy(snoozeUntil = now + AppReviewLogic.SNOOZE_MS)),
        )
    }

    private fun maybeSampleReview() {
        if (!initialized || !reviewEnabled || reviewSampling || !hasUsageAccess) return
        val now = System.currentTimeMillis()
        if (!reviewAccessLost && AppReviewLogic.isThrottled(reviewLastSampleAt, now)) return
        val trackingReset = reviewAccessLost ||
            reviewLastSampleAt == 0L ||
            AppReviewLogic.needsTrackingReset(reviewLastSampleAt, now)
        val trackingSince = if (trackingReset) now else maxOf(reviewTrackingSince, reviewEnabledAt)
        reviewSampling = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                UsageStatsReader.sampleLastUsed(appContext, sinceMillis = trackingSince)
            }
            reviewSampling = false
            if (!reviewEnabled) return@launch
            when (result) {
                LastUsedSample.Unavailable -> {
                    reviewAccessLost = true
                    refreshPermissions()
                    refreshReviewDerived()
                }
                is LastUsedSample.Available -> {
                    val sampleNow = System.currentTimeMillis()
                    val apps = rawLauncherApps.map { app ->
                        ReviewApp(
                            component = app.component,
                            packageName = app.packageName,
                            label = customLabels[app.component] ?: app.label,
                            firstInstallTime = app.firstInstallTime,
                        )
                    }
                    val merged = AppReviewLogic.mergeObserved(
                        apps = apps,
                        records = reviewRecords,
                        observedByPackage = result.lastUsedByPackage,
                        trackingSince = trackingSince,
                        now = now,
                    )
                    val pruned = validReviewRecords(merged)
                    reviewTrackingSince = trackingSince
                    reviewLastSampleAt = sampleNow
                    reviewRecords = pruned
                    reviewAccessLost = false
                    refreshReviewDerived()
                    settingsStore.applyReviewSample(trackingSince, sampleNow, pruned)
                }
            }
        }
    }

    fun hideApp(component: String) {
        hideAppInternal(component, fromReview = false)
    }

    fun hideReviewApp(component: String) {
        if (!reviewEnabled) return
        hideAppInternal(component, fromReview = true)
    }

    private fun hideAppInternal(component: String, fromReview: Boolean) {
        if (rawLauncherApps.none { it.component == component }) return
        if (component in hiddenComponents) return
        val now = System.currentTimeMillis()
        val updatedHidden = hiddenComponents + component
        val updatedLeft = io.github.hammer1900.done.data.GestureCodec.clearApp(swipeLeft, component)
        val updatedRight = io.github.hammer1900.done.data.GestureCodec.clearApp(swipeRight, component)
        hiddenComponents = updatedHidden
        swipeLeft = updatedLeft
        swipeRight = updatedRight
        val updatedReview = if (fromReview) {
            val existing = reviewRecords[component] ?: ReviewRecord()
            validReviewRecords(
                reviewRecords + (component to existing.copy(
                    hiddenAt = now,
                    snoozeUntil = now + AppReviewLogic.SNOOZE_MS,
                )),
            )
        } else {
            reviewRecords
        }
        reviewRecords = updatedReview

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
                reviewRecords = if (fromReview) updatedReview else null,
            )
        }
    }

    fun restoreApp(component: String) {
        if (component !in hiddenComponents) return
        val updated = hiddenComponents - component
        val updatedReview = reviewRecords - component
        hiddenComponents = updated
        reviewRecords = updatedReview
        applyDerived()
        scope.launch { settingsStore.setHiddenApps(updated, reviewRecords = updatedReview) }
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

    private fun persistHomeApps(components: List<String>) {
        val cleaned = components.distinct().filter { component ->
            launcherApps.any { it.component == component }
        }.take(MAX_HOME_APPS)
        if (cleaned == selectedHomeComponents) return
        selectedHomeComponents = cleaned
        scope.launch { settingsStore.setHomeApps(cleaned) }
    }

    fun saveHomeApps(components: List<String>) {
        persistHomeApps(components)
        screen = pickerParent
    }

    fun removeHomeApp(component: String) {
        persistHomeApps(selectedHomeComponents.filterNot { it == component })
    }

    fun replaceHomeApp(index: Int, component: String): Boolean {
        if (index !in selectedHomeComponents.indices) return false
        if (launcherApps.none { it.component == component }) return false
        if (selectedHomeComponents.withIndex().any { it.index != index && it.value == component }) return false
        if (selectedHomeComponents[index] == component) return true
        val updated = selectedHomeComponents.toMutableList()
        updated[index] = component
        persistHomeApps(updated)
        return true
    }

    fun reorderHomeApps(orderedComponents: List<String>) {
        val current = selectedHomeComponents
        if (current.size < 2) return
        val requested = orderedComponents.distinct().filter { it in current }
        val updated = requested + current.filterNot { it in requested }
        if (updated == current) return
        persistHomeApps(updated)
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
        const val MAX_SHORTCUTS = 4
        const val MAX_LABEL_LENGTH = MAX_APP_LABEL_LENGTH
        const val MAX_NOTES = 500
        const val MAX_NOTE_LENGTH = 2_000
    }
}
