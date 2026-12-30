// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.CategoryView
import io.github.hammer1900.done.data.FontFamilyOption
import io.github.hammer1900.done.data.FontSizeOption
import io.github.hammer1900.done.data.HomeAlignment
import io.github.hammer1900.done.data.NewAppLogic
import io.github.hammer1900.done.data.SettingsSearchItem
import io.github.hammer1900.done.data.filterSettingsItems

private enum class SettingsDialog {
    FONT_FAMILY,
    FONT_SIZE,
    CATEGORY_VIEW,
    NEW_APPS_WINDOW,
    NEW_APPS_WINDOW_CUSTOM,
}

@Composable
fun LauncherSettingsScreen(
    controller: LauncherController,
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val searching = query.isNotBlank()
    val handleBack: () -> Unit = {
        if (query.isNotEmpty()) onQueryChange("") else controller.closeSettings()
    }
    BackHandler { handleBack() }
    val context = LocalContext.current
    var activeDialog by remember { mutableStateOf<SettingsDialog?>(null) }
    val openExternal: (String) -> Unit = { url ->
        if (!openHttpsLink(context, url)) {
            Toast.makeText(context, R.string.link_open_failed, Toast.LENGTH_SHORT).show()
        }
    }

    val roleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { controller.refreshPermissions() }
    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> controller.onLocationPermissionResult(granted) }

    val defaultStatus = if (controller.isDefaultLauncher) {
        stringResource(R.string.status_set)
    } else {
        stringResource(R.string.status_not_set)
    }
    val lockStatus = if (controller.lockEnabled) {
        stringResource(R.string.status_ready)
    } else {
        stringResource(R.string.status_not_enabled)
    }
    val usageStatus = if (controller.hasUsageAccess) {
        stringResource(R.string.status_granted)
    } else {
        stringResource(R.string.status_not_granted)
    }
    val weatherStatus = when {
        controller.hasLocationPermission && controller.locationServicesOn -> stringResource(R.string.status_granted)
        controller.hasLocationPermission -> stringResource(R.string.status_unavailable)
        else -> stringResource(R.string.status_not_granted)
    }
    val homeAppsSummary = if (controller.homeApps.isEmpty()) {
        stringResource(R.string.home_apps_none)
    } else {
        stringResource(R.string.home_apps_selected, controller.homeApps.size)
    }
    val shortcutsSummary = if (controller.shortcuts.isEmpty()) {
        stringResource(R.string.home_apps_none)
    } else {
        stringResource(R.string.home_apps_selected, controller.shortcuts.size)
    }
    val hiddenAppsSummary = if (controller.hiddenApps.isEmpty()) {
        stringResource(R.string.hidden_apps_none)
    } else {
        pluralStringResource(
            R.plurals.hidden_apps_count,
            controller.hiddenApps.size,
            controller.hiddenApps.size,
        )
    }
    val reviewAppsSummary = when {
        !controller.reviewEnabled -> stringResource(R.string.review_apps_off)
        !controller.hasUsageAccess -> stringResource(R.string.review_apps_usage_off)
        controller.reviewItems.isEmpty() -> stringResource(R.string.review_apps_none)
        else -> {
            val count = controller.reviewItems.size
            pluralStringResource(R.plurals.review_apps_count, count, count)
        }
    }
    val alignmentLabel = when (controller.homeAlignment) {
        HomeAlignment.LEFT -> stringResource(R.string.alignment_left)
        HomeAlignment.CENTER -> stringResource(R.string.alignment_center)
        HomeAlignment.RIGHT -> stringResource(R.string.alignment_right)
    }
    val familyLabel = when (controller.fontFamily) {
        FontFamilyOption.SYSTEM -> stringResource(R.string.font_system_default)
        FontFamilyOption.POPPINS -> stringResource(R.string.font_poppins)
    }
    val sizeLabel = stringResource(R.string.font_size_value, controller.fontSize.multiplier)
    val statusBarLabel = if (controller.statusBarHidden) {
        stringResource(R.string.status_bar_hidden)
    } else {
        stringResource(R.string.status_bar_shown)
    }
    val swipeLeftLabel = gestureValueLabel(controller, controller.swipeLeft)
    val swipeRightLabel = gestureValueLabel(controller, controller.swipeRight)
    val versionName = remember(context) {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    val groupLayout = stringResource(R.string.group_layout)
    val groupAppearance = stringResource(R.string.group_appearance)
    val groupGestures = stringResource(R.string.group_gestures)
    val groupApps = stringResource(R.string.group_apps)
    val groupPermissions = stringResource(R.string.group_permissions_setup)
    val groupPrivacy = stringResource(R.string.privacy_credits)
    val rightShortcutsLabel = stringResource(R.string.shortcut_settings_title)
    val homeAlignmentLabel = stringResource(R.string.home_alignment)
    val fontFamilyLabel = stringResource(R.string.font_family)
    val fontSizeLabel = stringResource(R.string.font_size)
    val wallpaperLabel = stringResource(R.string.wallpaper)
    val statusBarTitle = stringResource(R.string.status_bar)
    val swipeLeftTitle = stringResource(R.string.swipe_left)
    val swipeRightTitle = stringResource(R.string.swipe_right)
    val doubleTapLockLabel = stringResource(R.string.double_tap_lock)
    val homeAppsLabel = stringResource(R.string.home_apps)
    val hiddenAppsLabel = stringResource(R.string.hidden_apps)
    val reviewAppsLabel = stringResource(R.string.review_apps)
    val newAppsWindowLabel = stringResource(R.string.new_apps_window)
    val newAppsWindowValue = hoursDurationLabel(controller.newWindowHours)
    val categoryViewLabel = stringResource(R.string.category_view)
    val categoryViewValue = if (controller.drawerCategoryView == CategoryView.NONE) {
        stringResource(R.string.category_view_none)
    } else {
        stringResource(R.string.category_view_chips)
    }
    val editCategoriesLabel = stringResource(R.string.edit_categories)
    val editCategoriesValue = pluralStringResource(
        R.plurals.categories_count,
        controller.categories.size,
        controller.categories.size,
    )
    val autoKeyboardLabel = stringResource(R.string.auto_keyboard)
    val autoKeyboardValue = if (controller.drawerAutoKeyboard) {
        stringResource(R.string.drawer_auto_launch_on)
    } else {
        stringResource(R.string.drawer_auto_launch_off)
    }
    val alphabetIndexLabel = stringResource(R.string.alphabet_index)
    val alphabetIndexValue = if (controller.drawerAlphabetIndex) {
        stringResource(R.string.drawer_auto_launch_on)
    } else {
        stringResource(R.string.drawer_auto_launch_off)
    }
    val drawerAutoLaunchLabel = stringResource(R.string.drawer_auto_launch)
    val drawerAutoLaunchValue = if (controller.drawerAutoLaunch) {
        stringResource(R.string.drawer_auto_launch_on)
    } else {
        stringResource(R.string.drawer_auto_launch_off)
    }
    val defaultLauncherLabel = stringResource(R.string.default_launcher)
    val usageAccessLabel = stringResource(R.string.usage_access)
    val weatherLocationLabel = stringResource(R.string.weather_location)
    val readFontLicenceLabel = stringResource(R.string.read_font_licence)
    val faqLabel = stringResource(R.string.faq_title)

    val entries = listOf(
        SettingsSearchItem(
            id = "right_shortcuts",
            group = groupLayout,
            label = rightShortcutsLabel,
            value = shortcutsSummary,
            keywords = listOf("shortcut", "shortcuts", "right", "rail", "icons"),
        ),
        SettingsSearchItem(
            id = "home_alignment",
            group = groupLayout,
            label = homeAlignmentLabel,
            value = alignmentLabel,
            keywords = listOf("layout", "align", "left", "center", "right", "home"),
        ),
        SettingsSearchItem(
            id = "font_family",
            group = groupAppearance,
            label = fontFamilyLabel,
            value = familyLabel,
            keywords = listOf("font", "typeface", "poppins", "system", "text"),
        ),
        SettingsSearchItem(
            id = "font_size",
            group = groupAppearance,
            label = fontSizeLabel,
            value = sizeLabel,
            keywords = listOf("font", "size", "scale", "text", "small", "large"),
        ),
        SettingsSearchItem(
            id = "wallpaper",
            group = groupAppearance,
            label = wallpaperLabel,
            value = "",
            keywords = listOf("wallpaper", "background", "black", "photo", "lock screen"),
        ),
        SettingsSearchItem(
            id = "status_bar",
            group = groupAppearance,
            label = statusBarTitle,
            value = statusBarLabel,
            keywords = listOf("status bar", "hidden", "shown", "home", "drawer"),
        ),
        SettingsSearchItem(
            id = "swipe_left",
            group = groupGestures,
            label = swipeLeftTitle,
            value = swipeLeftLabel,
            keywords = listOf("gesture", "swipe", "left", "notes", "app"),
        ),
        SettingsSearchItem(
            id = "swipe_right",
            group = groupGestures,
            label = swipeRightTitle,
            value = swipeRightLabel,
            keywords = listOf("gesture", "swipe", "right", "notes", "app"),
        ),
        SettingsSearchItem(
            id = "double_tap_lock",
            group = groupGestures,
            label = doubleTapLockLabel,
            value = lockStatus,
            keywords = listOf("lock", "double tap", "screen off", "accessibility"),
        ),
        SettingsSearchItem(
            id = "home_apps",
            group = groupApps,
            label = homeAppsLabel,
            value = homeAppsSummary,
            keywords = listOf("home", "apps", "labels", "choose", "selected"),
        ),
        SettingsSearchItem(
            id = "hidden_apps",
            group = groupApps,
            label = hiddenAppsLabel,
            value = hiddenAppsSummary,
            keywords = listOf("hidden", "hide", "restore", "show app", "apps"),
        ),
        SettingsSearchItem(
            id = "new_apps_window",
            group = groupApps,
            label = newAppsWindowLabel,
            value = newAppsWindowValue,
            keywords = listOf("new", "recent", "installed", "window", "chip", "hours", "days"),
        ),
        SettingsSearchItem(
            id = "review_apps",
            group = groupApps,
            label = reviewAppsLabel,
            value = "",
            keywords = listOf(
                "review", "unused", "unopened", "opened", "last used", "cleanup", "snooze",
                "threshold", "days", "custom", "interval",
            ),
        ),
        SettingsSearchItem(
            id = "category_view",
            group = groupApps,
            label = categoryViewLabel,
            value = categoryViewValue,
            keywords = listOf("drawer", "category", "categories", "view", "none", "chips", "chips row", "filter"),
        ),
        SettingsSearchItem(
            id = "edit_categories",
            group = groupApps,
            label = editCategoriesLabel,
            value = editCategoriesValue,
            keywords = listOf("drawer", "category", "categories", "edit", "custom", "rename", "delete", "apps"),
        ),
        SettingsSearchItem(
            id = "drawer_auto_keyboard",
            group = groupApps,
            label = autoKeyboardLabel,
            value = autoKeyboardValue,
            keywords = listOf("drawer", "keyboard", "search", "focus", "auto", "open"),
        ),
        SettingsSearchItem(
            id = "drawer_alphabet_index",
            group = groupApps,
            label = alphabetIndexLabel,
            value = alphabetIndexValue,
            keywords = listOf("drawer", "alphabet", "index", "a-z", "letters", "rail"),
        ),
        SettingsSearchItem(
            id = "drawer_auto_launch",
            group = groupApps,
            label = drawerAutoLaunchLabel,
            value = drawerAutoLaunchValue,
            keywords = listOf("drawer", "auto", "launch", "search", "automatic", "single", "match", "open app"),
        ),
        SettingsSearchItem(
            id = "default_launcher",
            group = groupPermissions,
            label = defaultLauncherLabel,
            value = defaultStatus,
            keywords = listOf("launcher", "home", "default"),
        ),
        SettingsSearchItem(
            id = "usage_access",
            group = groupPermissions,
            label = usageAccessLabel,
            value = usageStatus,
            keywords = listOf("usage", "screen time", "permission", "access"),
        ),
        SettingsSearchItem(
            id = "weather_location",
            group = groupPermissions,
            label = weatherLocationLabel,
            value = weatherStatus,
            keywords = listOf("weather", "location", "forecast", "permission"),
        ),
        SettingsSearchItem(
            id = "read_font_licence",
            group = groupPrivacy,
            label = readFontLicenceLabel,
            value = "",
            keywords = listOf("font", "licence", "license", "poppins", "sil", "ofl"),
        ),
        SettingsSearchItem(
            id = "faq",
            group = groupPrivacy,
            label = faqLabel,
            value = "",
            keywords = listOf(
                "faq", "questions", "help", "new chip", "review apps", "notes", "lock",
                "hide app", "permissions", "usage access", "location",
            ),
        ),
    )
    val visibleIds = filterSettingsItems(entries, query).map { it.id }.toSet()
    fun show(id: String): Boolean = !searching || id in visibleIds
    fun showGroup(vararg ids: String): Boolean = !searching || ids.any { it in visibleIds }

    val groupShown = listOf(
        showGroup("right_shortcuts", "home_alignment"),
        showGroup("font_family", "font_size", "wallpaper", "status_bar"),
        showGroup("swipe_left", "swipe_right", "double_tap_lock"),
        showGroup(
            "home_apps",
            "hidden_apps",
            "new_apps_window",
            "review_apps",
            "category_view",
            "edit_categories",
            "drawer_auto_keyboard",
            "drawer_alphabet_index",
            "drawer_auto_launch",
        ),
        showGroup("default_launcher", "usage_access", "weather_location"),
        showGroup("read_font_licence", "faq"),
    )
    val feedbackSubject = stringResource(R.string.feedback_subject)
    val openMail: (String) -> Unit = { subject ->
        if (!openFeedbackMail(context, subject)) {
            Toast.makeText(context, R.string.no_email_app, Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
    ) {
        AtlasSettingsHeader(
            title = stringResource(R.string.launcher_settings),
            onBack = handleBack,
        )
        AtlasSearchField(query = query, onQueryChange = onQueryChange)

        if (searching && visibleIds.isEmpty()) {
            Text(
                text = stringResource(R.string.no_settings_found),
                color = Muted,
                fontSize = 17.sp,
                modifier = Modifier.padding(vertical = 24.dp),
            )
        }

        if (groupShown[0]) {
            AtlasGroup(title = groupLayout) {
                if (show("right_shortcuts")) {
                    AtlasRow(
                        title = rightShortcutsLabel,
                        value = shortcutsSummary,
                        onClick = { controller.openShortcutSettings() },
                    )
                }
                if (show("home_alignment")) {
                    AtlasRow(
                        title = homeAlignmentLabel,
                        value = alignmentLabel,
                        onClick = { controller.openAlignment() },
                    )
                }
            }
        }

        if (groupShown[1]) {
            AtlasGroup(title = groupAppearance) {
                if (show("font_family")) {
                    AtlasRow(
                        title = fontFamilyLabel,
                        value = familyLabel,
                        onClick = { activeDialog = SettingsDialog.FONT_FAMILY },
                    )
                }
                if (show("font_size")) {
                    AtlasRow(
                        title = fontSizeLabel,
                        value = sizeLabel,
                        onClick = { activeDialog = SettingsDialog.FONT_SIZE },
                    )
                }
                if (show("wallpaper")) {
                    AtlasRow(
                        title = wallpaperLabel,
                        onClick = { controller.openWallpaper() },
                    )
                }
                if (show("status_bar")) {
                    AtlasStatusBarRow(controller)
                }
            }
        }

        if (groupShown[2]) {
            AtlasGroup(title = groupGestures) {
                Text(
                    text = stringResource(R.string.swipe_gestures_helper),
                    color = Muted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                )
                val neitherNotes = controller.swipeLeft != io.github.hammer1900.done.data.GestureTarget.Notes &&
                    controller.swipeRight != io.github.hammer1900.done.data.GestureTarget.Notes
                if (neitherNotes) {
                    Text(
                        text = stringResource(R.string.notes_gesture_helper),
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                if (show("swipe_left")) {
                    AtlasRow(
                        title = swipeLeftTitle,
                        value = swipeLeftLabel,
                        titleContentDescription = stringResource(R.string.swipe_left_desc, swipeLeftLabel),
                        onClick = { controller.openSwipePicker(left = true) },
                    )
                }
                if (show("swipe_right")) {
                    AtlasRow(
                        title = swipeRightTitle,
                        value = swipeRightLabel,
                        titleContentDescription = stringResource(R.string.swipe_right_desc, swipeRightLabel),
                        onClick = { controller.openSwipePicker(left = false) },
                    )
                }
                if (show("double_tap_lock")) {
                    AtlasRow(
                        title = doubleTapLockLabel,
                        value = lockStatus,
                        explanation = stringResource(R.string.lock_service_explanation),
                        actionLabel = stringResource(R.string.action_open_accessibility_settings),
                        onAction = { controller.openLockSettings() },
                    )
                }
            }
        }

        if (groupShown[3]) {
            AtlasGroup(title = groupApps) {
                if (show("home_apps")) {
                    AtlasRow(
                        title = homeAppsLabel,
                        value = homeAppsSummary,
                        actionLabel = stringResource(R.string.action_choose_apps),
                        onAction = { controller.openPicker() },
                    )
                }
                if (show("hidden_apps")) {
                    AtlasRow(
                        title = hiddenAppsLabel,
                        value = hiddenAppsSummary,
                        onClick = { controller.openHiddenApps() },
                    )
                }
                if (show("new_apps_window")) {
                    AtlasRow(
                        title = newAppsWindowLabel,
                        value = newAppsWindowValue,
                        titleContentDescription = stringResource(
                            R.string.new_apps_window_desc,
                            newAppsWindowValue,
                        ),
                        onClick = { activeDialog = SettingsDialog.NEW_APPS_WINDOW },
                    )
                }
                if (show("review_apps")) {
                    AtlasRow(
                        title = reviewAppsLabel,
                        value = reviewAppsSummary,
                        onClick = { controller.openReviewApps() },
                    )
                }
                if (show("category_view")) {
                    AtlasRow(
                        title = categoryViewLabel,
                        value = categoryViewValue,
                        onClick = { activeDialog = SettingsDialog.CATEGORY_VIEW },
                    )
                }
                if (show("edit_categories")) {
                    AtlasRow(
                        title = editCategoriesLabel,
                        value = editCategoriesValue,
                        onClick = { controller.openCategories(fromSettings = true) },
                    )
                }
                if (show("drawer_auto_keyboard")) {
                    AtlasDrawerAutoKeyboardRow(controller)
                }
                if (show("drawer_alphabet_index")) {
                    AtlasDrawerAlphabetIndexRow(controller)
                }
                if (show("drawer_auto_launch")) {
                    AtlasDrawerAutoLaunchRow(controller)
                }
            }
        }

        if (groupShown[4]) {
            AtlasGroup(title = groupPermissions) {
                if (show("default_launcher")) {
                    AtlasRow(
                        title = defaultLauncherLabel,
                        value = defaultStatus,
                        actionLabel = if (!controller.isDefaultLauncher) stringResource(R.string.action_set_as_default) else null,
                        onAction = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                val roleManager = context.getSystemService(RoleManager::class.java)
                                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                                    roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                                } else {
                                    openHomeSettingsFromSettings(context)
                                }
                            } else {
                                openHomeSettingsFromSettings(context)
                            }
                        },
                    )
                }
                if (show("usage_access")) {
                    AtlasRow(
                        title = usageAccessLabel,
                        value = usageStatus,
                        explanation = stringResource(R.string.usage_access_explanation),
                        actionLabel = stringResource(R.string.action_open_usage_access),
                        onAction = { controller.openUsageSettings() },
                        secondary = if (controller.usageSettingsFallback) {
                            stringResource(R.string.usage_access_manual_fallback)
                        } else {
                            null
                        },
                    )
                }
                if (show("weather_location")) {
                    AtlasRow(
                        title = weatherLocationLabel,
                        value = weatherStatus,
                        explanation = when {
                            controller.hasLocationPermission && !controller.locationServicesOn ->
                                stringResource(R.string.location_services_off) + "\n" +
                                    stringResource(R.string.weather_location_explanation)
                            !controller.hasLocationPermission ->
                                stringResource(R.string.weather_location_explanation) + "\n" +
                                    stringResource(R.string.location_rationale)
                            else -> stringResource(R.string.weather_location_explanation)
                        },
                        actionLabel = if (!controller.hasLocationPermission) {
                            stringResource(R.string.action_allow_approximate_location)
                        } else {
                            null
                        },
                        onAction = {
                            locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                        },
                    )
                }
            }
        }

        if (groupShown[5]) {
            AtlasGroup(title = groupPrivacy) {
                if (!searching) {
                    Text(
                        text = stringResource(R.string.privacy_text),
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.privacy_links_notice),
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    Spacer(Modifier.height(4.dp))
                    AtlasLinkRow(
                        label = stringResource(R.string.weather_attribution),
                        onClick = { openExternal(OPEN_METEO_URL) },
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.font_notice),
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    Spacer(Modifier.height(2.dp))
                }
                if (show("faq")) {
                    AtlasLinkRow(
                        label = faqLabel,
                        onClick = { controller.openFaq() },
                    )
                }
                if (show("read_font_licence")) {
                    AtlasLinkRow(
                        label = readFontLicenceLabel,
                        onClick = { controller.openFontLicence() },
                    )
                }
                if (!searching) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.still_licence),
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                    AtlasLinkRow(
                        label = stringResource(R.string.join_discord),
                        onClick = { openExternal(DISCORD_URL) },
                    )
                    AtlasLinkRow(
                        label = stringResource(R.string.star_repo),
                        onClick = { openExternal(STILL_REPO_URL) },
                        highlighted = true,
                    )
                    AtlasLinkRow(
                        label = stringResource(R.string.send_feedback),
                        onClick = { openMail(feedbackSubject) },
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.still_version, versionName),
                        color = Muted,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }

    when (activeDialog) {
        SettingsDialog.FONT_FAMILY -> ChoiceDialog(
            title = stringResource(R.string.font_family),
            options = FontFamilyOption.entries.map { option ->
                ChoiceOption(
                    key = option.name,
                    label = when (option) {
                        FontFamilyOption.SYSTEM -> stringResource(R.string.font_system_default)
                        FontFamilyOption.POPPINS -> stringResource(R.string.font_poppins)
                    },
                    selected = controller.fontFamily == option,
                )
            },
            hideStatusBar = controller.hideStatusBar,
            onSelect = { key ->
                controller.updateFontFamily(FontFamilyOption.valueOf(key))
                activeDialog = null
            },
            onDismiss = { activeDialog = null },
        )
        SettingsDialog.FONT_SIZE -> ChoiceDialog(
            title = stringResource(R.string.font_size),
            options = FontSizeOption.entries.map { option ->
                ChoiceOption(
                    key = option.name,
                    label = stringResource(R.string.font_size_value, option.multiplier),
                    selected = controller.fontSize == option,
                )
            },
            hideStatusBar = controller.hideStatusBar,
            onSelect = { key ->
                controller.updateFontSize(FontSizeOption.valueOf(key))
                activeDialog = null
            },
            onDismiss = { activeDialog = null },
        )
        SettingsDialog.CATEGORY_VIEW -> ChoiceDialog(
            title = stringResource(R.string.category_view),
            options = listOf(
                ChoiceOption(
                    key = CategoryView.CHIPS.name,
                    label = stringResource(R.string.category_view_chips),
                    selected = controller.drawerCategoryView != CategoryView.NONE,
                ),
                ChoiceOption(
                    key = CategoryView.NONE.name,
                    label = stringResource(R.string.category_view_none),
                    selected = controller.drawerCategoryView == CategoryView.NONE,
                ),
            ),
            hideStatusBar = controller.hideStatusBar,
            onSelect = { key ->
                controller.updateDrawerCategoryView(CategoryView.valueOf(key))
                activeDialog = null
            },
            onDismiss = { activeDialog = null },
        )
        SettingsDialog.NEW_APPS_WINDOW -> ChoiceDialog(
            title = stringResource(R.string.new_apps_window),
            helper = stringResource(R.string.new_apps_window_helper),
            options = NewAppLogic.PRESET_WINDOW_HOURS.map { hours ->
                ChoiceOption(
                    key = hours.toString(),
                    label = hoursDurationLabel(hours),
                    selected = controller.newWindowHours == hours,
                )
            } + ChoiceOption(
                key = "custom",
                label = stringResource(R.string.new_apps_window_custom),
                selected = controller.newWindowHours !in NewAppLogic.PRESET_WINDOW_HOURS,
            ),
            hideStatusBar = controller.hideStatusBar,
            onSelect = { key ->
                if (key == "custom") {
                    activeDialog = SettingsDialog.NEW_APPS_WINDOW_CUSTOM
                } else {
                    key.toIntOrNull()?.let { controller.updateNewWindowHours(it) }
                    activeDialog = null
                }
            },
            onDismiss = { activeDialog = null },
        )
        SettingsDialog.NEW_APPS_WINDOW_CUSTOM -> NumberInputDialog(
            title = stringResource(R.string.new_apps_window),
            helper = stringResource(R.string.new_apps_window_helper),
            fieldLabel = stringResource(R.string.new_apps_window_field),
            initialValue = controller.newWindowHours.toString(),
            errorMessage = stringResource(R.string.new_apps_window_custom_error),
            min = NewAppLogic.MIN_WINDOW_HOURS,
            max = NewAppLogic.MAX_WINDOW_HOURS,
            hideStatusBar = controller.hideStatusBar,
            onConfirm = { hours ->
                controller.updateNewWindowHours(hours)
                activeDialog = null
            },
            onDismiss = { activeDialog = null },
        )
        null -> Unit
    }
}

@Composable
private fun AtlasSettingsHeader(
    title: String,
    onBack: () -> Unit,
) {
    val backDescription = stringResource(R.string.back)
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .quietClickable { onBack() }
                .semantics {
                    role = Role.Button
                    contentDescription = backDescription
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            BackGlyph(iconSize = 24.dp)
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = title,
            color = Ink,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun AtlasSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val searchDescription = stringResource(R.string.search_settings)
    val clearDescription = stringResource(R.string.clear_search)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(OrionSearch)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SearchGlyph(iconSize = 22.dp)
        Spacer(Modifier.width(12.dp))
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 18.sp),
            cursorBrush = SolidColor(Ink),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = searchDescription },
            decorationBox = { inner ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = searchDescription,
                            color = Muted,
                            fontSize = 18.sp,
                        )
                    }
                    inner()
                }
            },
        )
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .quietClickable { onQueryChange("") }
                    .semantics {
                        role = Role.Button
                        contentDescription = clearDescription
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "×", color = Muted, fontSize = 22.sp)
            }
        }
    }
}

@Composable
private fun AtlasGroup(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 28.dp),
    ) {
        Text(
            text = title,
            color = Ink,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(OrionContainer)
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun AtlasRow(
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    explanation: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondary: String? = null,
    titleContentDescription: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .quietClickable { onClick() }
                        .semantics { role = Role.Button }
                } else {
                    Modifier
                },
            )
            .padding(vertical = 12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                text = title,
                color = Ink,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (titleContentDescription != null) {
                            Modifier.semantics { contentDescription = titleContentDescription }
                        } else {
                            Modifier
                        },
                    ),
            )
            if (value != null) {
                Spacer(Modifier.width(12.dp))
                Text(
                    text = value,
                    color = Muted,
                    fontSize = 15.sp,
                    lineHeight = 24.sp,
                )
            }
        }
        if (explanation != null) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = explanation,
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
        if (secondary != null) {
            Spacer(Modifier.height(3.dp))
            Text(
                text = secondary,
                color = Ink,
                fontSize = 12.sp,
                lineHeight = 17.sp,
            )
        }
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Ink)
                    .quietClickable { onAction() }
                    .semantics { role = Role.Button }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = actionLabel,
                    color = Void,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun AtlasLinkRow(
    label: String,
    onClick: () -> Unit,
    highlighted: Boolean = false,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .quietClickable { onClick() }
            .semantics { role = Role.Button },
        contentAlignment = Alignment.CenterStart,
    ) {
        if (highlighted) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(StillShapes.PillPercent))
                    .background(Ink)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = Void,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            Text(
                text = label,
                color = Ink,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun AtlasStatusBarRow(controller: LauncherController) {
    AtlasSwitchRow(
        title = stringResource(R.string.status_bar),
        checked = !controller.statusBarHidden,
        onCheckedChange = { show -> controller.updateStatusBarHidden(!show) },
        explanation = stringResource(R.string.status_bar_explanation),
        switchContentDescription = stringResource(R.string.status_bar_switch_desc),
        animationLabel = "status-switch",
    )
}

@Composable
private fun AtlasDrawerAutoKeyboardRow(controller: LauncherController) {
    AtlasSwitchRow(
        title = stringResource(R.string.auto_keyboard),
        checked = controller.drawerAutoKeyboard,
        onCheckedChange = { controller.updateDrawerAutoKeyboard(it) },
        explanation = stringResource(R.string.auto_keyboard_explanation),
        switchContentDescription = stringResource(R.string.auto_keyboard),
        animationLabel = "drawer-auto-keyboard-switch",
    )
}

@Composable
private fun AtlasDrawerAlphabetIndexRow(controller: LauncherController) {
    AtlasSwitchRow(
        title = stringResource(R.string.alphabet_index),
        checked = controller.drawerAlphabetIndex,
        onCheckedChange = { controller.updateDrawerAlphabetIndex(it) },
        explanation = stringResource(R.string.alphabet_index_explanation),
        switchContentDescription = stringResource(R.string.alphabet_index),
        animationLabel = "drawer-alphabet-index-switch",
    )
}

@Composable
private fun AtlasDrawerAutoLaunchRow(controller: LauncherController) {
    AtlasSwitchRow(
        title = stringResource(R.string.drawer_auto_launch),
        checked = controller.drawerAutoLaunch,
        onCheckedChange = { controller.updateDrawerAutoLaunch(it) },
        explanation = stringResource(R.string.drawer_auto_launch_explanation),
        switchContentDescription = stringResource(R.string.drawer_auto_launch_switch_desc),
        animationLabel = "drawer-auto-launch-switch",
    )
}

@Composable
private fun AtlasSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    explanation: String,
    switchContentDescription: String,
    animationLabel: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .semantics { contentDescription = switchContentDescription }
            .padding(vertical = 12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                color = Ink,
                fontSize = 17.sp,
                lineHeight = 24.sp,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            val thumbOffset by animateFloatAsState(
                targetValue = if (checked) 1f else 0f,
                animationSpec = StillMotion.switchSpring(),
                label = animationLabel,
            )
            Box(
                modifier = Modifier
                    .size(width = 48.dp, height = 30.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (checked) Ink else Color.White.copy(alpha = 0.22f)),
                contentAlignment = Alignment.CenterStart,
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .offset { IntOffset((18.dp * thumbOffset).roundToPx(), 0) }
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (checked) Void else Ink),
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = explanation,
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    }
}

private fun openHomeSettingsFromSettings(context: Context) {
    try {
        context.startActivity(
            Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(
                Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        } catch (_: Exception) {
            // Leave settings open if no system settings activity is available.
        }
    } catch (_: Exception) {
        // Ignore.
    }
}


@Composable
private fun hoursDurationLabel(hours: Int): String =
    if (hours >= 24 && hours % 24 == 0) {
        val days = hours / 24
        pluralStringResource(R.plurals.new_app_window_days, days, days)
    } else {
        pluralStringResource(R.plurals.new_app_window_hours, hours, hours)
    }
