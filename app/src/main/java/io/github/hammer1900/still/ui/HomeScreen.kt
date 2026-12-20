// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.HomeAlignment
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.WeatherFamily
import io.github.hammer1900.still.data.WeatherReading
import io.github.hammer1900.still.data.formatClock
import io.github.hammer1900.still.data.formatDateBattery
import io.github.hammer1900.still.data.formatScreenTime
import io.github.hammer1900.still.data.weatherFamily
import java.util.TimeZone

@Composable
fun HomeScreen(controller: LauncherController) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val now = controller.nowMillis
    val zone = TimeZone.getDefault()
    val clock = formatClock(now, zone, DateFormat.is24HourFormat(context))
    val dateBattery = formatDateBattery(now, zone, controller.batteryPercent)
    val swipeThreshold = with(density) { 48.dp.toPx() }
    var dragTotal by remember { mutableFloatStateOf(0f) }

    val weather = controller.displayWeather
    val weatherTemp = weather?.let { "${it.tempC}°" } ?: stringResource(R.string.weather_placeholder)
    val weatherDescription = if (weather != null) {
        stringResource(R.string.weather_content_description_value, weather.tempC)
    } else {
        stringResource(R.string.weather_content_description)
    }
    val screenText = if (controller.hasUsageAccess && controller.screenTimeMs != null) {
        formatScreenTime(controller.screenTimeMs ?: 0L)
    } else {
        stringResource(R.string.screen_time_placeholder)
    }
    val alignment = controller.homeAlignment

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { controller.onDoubleTapLock() },
                    onLongPress = { controller.openLauncherSettings() },
                )
            }
            .pointerInput(swipeThreshold) {
                detectVerticalDragGestures(
                    onDragStart = { dragTotal = 0f },
                    onVerticalDrag = { _, dragAmount -> dragTotal += dragAmount },
                    onDragEnd = {
                        if (dragTotal < -swipeThreshold) controller.openDrawer()
                        dragTotal = 0f
                    },
                    onDragCancel = { dragTotal = 0f },
                )
            },
    ) {
        val startPadding = when (alignment) {
            HomeAlignment.LEFT -> 20.dp
            HomeAlignment.CENTER -> 24.dp
            HomeAlignment.RIGHT -> 30.dp
        }
        val endPadding = when (alignment) {
            HomeAlignment.LEFT -> 30.dp
            HomeAlignment.CENTER -> 24.dp
            HomeAlignment.RIGHT -> 20.dp
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .displayCutoutPadding()
                .navigationBarsPadding()
                .padding(start = startPadding, end = endPadding, top = 30.dp, bottom = 48.dp),
        ) {
            when (alignment) {
                HomeAlignment.LEFT, HomeAlignment.RIGHT -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        ClockDateBlock(
                            clock = clock,
                            dateBattery = dateBattery,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(12.dp))
                        WeatherScreenTimeBlock(
                            controller = controller,
                            weatherTemp = weatherTemp,
                            weatherDescription = weatherDescription,
                            screenText = screenText,
                            alignment = Alignment.End,
                        )
                    }
                }
                HomeAlignment.CENTER -> {
                    CenterTopBlock(
                        controller = controller,
                        clock = clock,
                        dateBattery = dateBattery,
                        weatherTemp = weatherTemp,
                        weatherDescription = weatherDescription,
                        screenText = screenText,
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            if (!controller.isDefaultLauncher && !controller.roleHintDismissed) {
                RoleHint(controller)
            }

            when (alignment) {
                HomeAlignment.LEFT -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        HomeAppsColumn(
                            controller = controller,
                            apps = controller.homeApps,
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(16.dp))
                        ShortcutRailColumn(controller)
                    }
                }
                HomeAlignment.RIGHT -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        ShortcutRailColumn(controller)
                        Spacer(Modifier.width(16.dp))
                        HomeAppsColumn(
                            controller = controller,
                            apps = controller.homeApps,
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                HomeAlignment.CENTER -> {
                    HomeAppsColumn(
                        controller = controller,
                        apps = controller.homeApps,
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (controller.homeApps.isNotEmpty()) Spacer(Modifier.height(24.dp))
                    ShortcutRailRow(controller)
                }
            }
        }
    }
}

@Composable
private fun ClockDateBlock(
    clock: String,
    dateBattery: String,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Text(
            text = clock,
            color = Ink,
            fontSize = 54.sp,
            lineHeight = 56.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = dateBattery,
            color = Ink,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
        )
    }
}

@Composable
private fun CenterTopBlock(
    controller: LauncherController,
    clock: String,
    dateBattery: String,
    weatherTemp: String,
    weatherDescription: String,
    screenText: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ClockDateBlock(clock = clock, dateBattery = dateBattery, centered = true)
        Spacer(Modifier.height(14.dp))
        WeatherScreenTimeBlock(
            controller = controller,
            weatherTemp = weatherTemp,
            weatherDescription = weatherDescription,
            screenText = screenText,
            alignment = Alignment.CenterHorizontally,
        )
    }
}

@Composable
private fun WeatherScreenTimeBlock(
    controller: LauncherController,
    weatherTemp: String,
    weatherDescription: String,
    screenText: String,
    alignment: Alignment.Horizontal,
) {
    val weather = controller.displayWeather
    val screenTimeDescription = stringResource(R.string.screen_time_content_description)
    Column(horizontalAlignment = alignment) {
        Box(
            modifier = Modifier.height(56.dp),
            contentAlignment = when (alignment) {
                Alignment.End -> Alignment.CenterEnd
                Alignment.Start -> Alignment.CenterStart
                else -> Alignment.Center
            },
        ) {
            val weatherModifier = if (weather == null) {
                Modifier
                    .quietClickable { controller.openLauncherSettings() }
                    .semantics {
                        role = Role.Button
                        contentDescription = weatherDescription
                    }
            } else {
                Modifier.semantics { contentDescription = weatherDescription }
            }
            Row(
                modifier = weatherModifier,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WeatherGlyph(
                    family = weather?.let { weatherFamily(it.code) } ?: WeatherFamily.CLOUD,
                    iconSize = 24.dp,
                )
                Spacer(Modifier.width(7.dp))
                Text(text = weatherTemp, color = Ink, fontSize = 21.sp)
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier.height(22.dp),
            contentAlignment = when (alignment) {
                Alignment.End -> Alignment.CenterEnd
                Alignment.Start -> Alignment.CenterStart
                else -> Alignment.Center
            },
        ) {
            val screenModifier = if (!controller.hasUsageAccess) {
                Modifier
                    .quietClickable { controller.openUsageSettings() }
                    .semantics {
                        role = Role.Button
                        contentDescription = screenTimeDescription
                    }
            } else {
                Modifier.semantics { contentDescription = screenTimeDescription }
            }
            Text(
                text = screenText,
                color = Ink,
                fontSize = 19.sp,
                modifier = screenModifier,
            )
        }
    }
}

@Composable
private fun RoleHint(controller: LauncherController) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.role_lost_hint),
            color = Muted,
            fontSize = 13.sp,
            modifier = Modifier
                .weight(1f)
                .quietClickable { controller.openLauncherSettings() }
                .padding(end = 12.dp),
        )
        Text(
            text = stringResource(R.string.dismiss),
            color = Ink,
            fontSize = 13.sp,
            modifier = Modifier.quietClickable { controller.dismissRoleHint() },
        )
    }
}

@Composable
private fun HomeAppsColumn(
    controller: LauncherController,
    apps: List<LauncherApp>,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        apps.forEach { app ->
            Text(
                text = app.label,
                color = Ink,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = when (horizontalAlignment) {
                    Alignment.CenterHorizontally -> TextAlign.Center
                    Alignment.End -> TextAlign.End
                    else -> TextAlign.Start
                },
                modifier = Modifier
                    .quietClickable { controller.launchHomeApp(app.component) }
                    .semantics { role = Role.Button }
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun ShortcutRailColumn(controller: LauncherController) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        controller.shortcuts.forEach { shortcut ->
            ShortcutButton(controller, shortcut)
        }
        MenuButton(controller)
    }
}

@Composable
private fun ShortcutRailRow(controller: LauncherController) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        controller.shortcuts.forEach { shortcut ->
            ShortcutButton(controller, shortcut)
        }
        MenuButton(controller)
    }
}

@Composable
private fun ShortcutButton(controller: LauncherController, shortcut: io.github.hammer1900.still.data.ResolvedShortcut) {
    val label = shortcutDisplayLabel(shortcut)
    Box(
        modifier = Modifier
            .quietClickable { controller.launchShortcut(shortcut) }
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .padding(4.dp),
    ) {
        ShortcutGlyph(kind = shortcut.kind, iconSize = 24.dp)
    }
}

@Composable
private fun MenuButton(controller: LauncherController) {
    val drawerDescription = stringResource(R.string.open_menu)
    Box(
        modifier = Modifier
            .quietClickable { controller.openHub() }
            .semantics {
                role = Role.Button
                contentDescription = drawerDescription
            }
            .padding(4.dp),
    ) {
        DrawerDotGlyph(iconSize = 24.dp)
    }
}
