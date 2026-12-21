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
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R

@Composable
fun SetupScreen(controller: LauncherController) {
    BackHandler { controller.finishSetup(showWallpaperStep = false) }
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.setup_title),
                color = Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.done),
                color = Ink,
                fontSize = 18.sp,
                modifier = Modifier
                    .quietClickable { controller.finishSetup(showWallpaperStep = true) }
                    .semantics { role = Role.Button }
                    .padding(8.dp),
            )
        }
        Spacer(Modifier.height(12.dp))

        SetupRow(
            title = stringResource(R.string.default_launcher),
            status = defaultStatus,
            actionLabel = if (!controller.isDefaultLauncher) stringResource(R.string.action_set_as_default) else null,
            onAction = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val roleManager = context.getSystemService(RoleManager::class.java)
                    if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                        roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                    } else {
                        openHomeSettings(context)
                    }
                } else {
                    openHomeSettings(context)
                }
            },
        )

        SetupRow(
            title = stringResource(R.string.double_tap_lock),
            status = lockStatus,
            explanation = stringResource(R.string.lock_service_explanation),
            actionLabel = stringResource(R.string.action_open_accessibility_settings),
            onAction = { controller.openLockSettings() },
        )

        SetupRow(
            title = stringResource(R.string.usage_access),
            status = usageStatus,
            explanation = stringResource(R.string.usage_access_explanation),
            actionLabel = stringResource(R.string.action_open_usage_access),
            onAction = { controller.openUsageSettings() },
            secondary = if (controller.usageSettingsFallback) {
                stringResource(R.string.usage_access_manual_fallback)
            } else {
                null
            },
        )

        SetupRow(
            title = stringResource(R.string.weather_location),
            status = weatherStatus,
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

        SetupRow(
            title = stringResource(R.string.home_apps),
            status = homeAppsSummary,
            actionLabel = stringResource(R.string.action_choose_apps),
            onAction = { controller.openPicker() },
        )

        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.privacy_credits),
            color = Ink,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(6.dp))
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
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.still_licence),
            color = Muted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun SetupRow(
    title: String,
    status: String,
    explanation: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondary: String? = null,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = title,
                color = Ink,
                fontSize = 18.sp,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = status,
                color = Muted,
                fontSize = 15.sp,
            )
        }
        if (explanation != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = explanation,
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
        if (secondary != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = secondary,
                color = Ink,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = actionLabel,
                color = Ink,
                fontSize = 15.sp,
                modifier = Modifier
                    .quietClickable { onAction() }
                    .semantics { role = Role.Button }
                    .padding(vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Spacer(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
    }
}

private fun openHomeSettings(context: Context) {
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
            // No settings activity available; Setup remains usable.
        }
    } catch (_: Exception) {
        // Ignore and leave Setup open.
    }
}
