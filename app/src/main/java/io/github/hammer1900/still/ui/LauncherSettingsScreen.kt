// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.Manifest
import android.app.role.RoleManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.FontFamilyOption
import io.github.hammer1900.still.data.FontSizeOption
import io.github.hammer1900.still.data.HomeAlignment

private enum class SettingsDialog { FONT_FAMILY, FONT_SIZE }

@Composable
fun LauncherSettingsScreen(controller: LauncherController) {
    BackHandler { controller.closeLauncherSettings() }
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    var activeDialog by remember { mutableStateOf<SettingsDialog?>(null) }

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
    val versionName = remember(context) {
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: ""
        } catch (_: Exception) {
            ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.launcher_settings),
            onBack = { controller.closeLauncherSettings() },
        )

        SettingsSection(stringResource(R.string.group_layout))
        SettingsRow(
            title = stringResource(R.string.home_alignment),
            value = alignmentLabel,
            onClick = { controller.openAlignment() },
        )
        SettingsDivider()

        SettingsSection(stringResource(R.string.group_appearance))
        SettingsRow(
            title = stringResource(R.string.font_family),
            value = familyLabel,
            onClick = { activeDialog = SettingsDialog.FONT_FAMILY },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(R.string.font_size),
            value = sizeLabel,
            onClick = { activeDialog = SettingsDialog.FONT_SIZE },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(R.string.wallpaper),
            onClick = { controller.openWallpaper() },
        )
        SettingsDivider()
        StatusBarToggleRow(controller)

        SettingsSection(stringResource(R.string.group_gestures))
        SettingsRow(
            title = stringResource(R.string.double_tap_lock),
            value = lockStatus,
            explanation = stringResource(R.string.lock_service_explanation),
            actionLabel = stringResource(R.string.action_open_accessibility_settings),
            onAction = { controller.openLockSettings() },
        )
        SettingsDivider()

        SettingsSection(stringResource(R.string.group_apps))
        SettingsRow(
            title = stringResource(R.string.home_apps),
            value = homeAppsSummary,
            actionLabel = stringResource(R.string.action_choose_apps),
            onAction = { controller.openPicker() },
        )
        SettingsDivider()
        SettingsRow(
            title = stringResource(R.string.hidden_apps),
            value = if (controller.hiddenApps.isEmpty()) {
                stringResource(R.string.hidden_apps_none)
            } else {
                pluralStringResource(
                    R.plurals.hidden_apps_count,
                    controller.hiddenApps.size,
                    controller.hiddenApps.size,
                )
            },
            onClick = { controller.openHiddenApps() },
        )
        SettingsDivider()

        SettingsSection(stringResource(R.string.group_permissions_setup))
        SettingsRow(
            title = stringResource(R.string.default_launcher),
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
        SettingsDivider()
        SettingsRow(
            title = stringResource(R.string.usage_access),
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
        SettingsDivider()
        SettingsRow(
            title = stringResource(R.string.weather_location),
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
        SettingsDivider()

        SettingsSection(stringResource(R.string.privacy_credits))
        Text(
            text = stringResource(R.string.privacy_text),
            color = Muted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.weather_attribution),
            color = Ink,
            fontSize = 13.sp,
            modifier = Modifier
                .quietClickable { uriHandler.openUri("https://open-meteo.com/") }
                .semantics { role = Role.Button }
                .padding(vertical = 4.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.font_notice),
            color = Muted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Text(
            text = stringResource(R.string.read_font_licence),
            color = Ink,
            fontSize = 14.sp,
            modifier = Modifier
                .quietClickable { controller.openFontLicence() }
                .semantics { role = Role.Button }
                .padding(vertical = 6.dp),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.still_licence),
            color = Muted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.still_version, versionName),
            color = Muted,
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(24.dp))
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
            onSelect = { key ->
                controller.updateFontSize(FontSizeOption.valueOf(key))
                activeDialog = null
            },
            onDismiss = { activeDialog = null },
        )
        null -> Unit
    }
}

@Composable
private fun StatusBarToggleRow(controller: LauncherController) {
    val checked = !controller.statusBarHidden
    val switchDescription = stringResource(R.string.status_bar_switch_desc)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = { show -> controller.updateStatusBarHidden(!show) },
            )
            .semantics { contentDescription = switchDescription }
            .padding(vertical = 12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                text = stringResource(R.string.status_bar),
                color = Ink,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (checked) {
                    stringResource(R.string.status_bar_shown)
                } else {
                    stringResource(R.string.status_bar_hidden)
                },
                color = Muted,
                fontSize = 15.sp,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.status_bar_explanation),
            color = Muted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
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
