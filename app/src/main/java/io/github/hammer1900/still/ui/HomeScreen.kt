// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.text.format.DateFormat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.HomeAlignment
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.ResolvedShortcut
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
    val charging = controller.batteryCharging
    val swipeThreshold = with(density) { 48.dp.toPx() }
    val drawerThreshold = with(density) { 56.dp.toPx() }
    var tearing by remember { mutableStateOf(false) }
    var pullFraction by remember { mutableFloatStateOf(0f) }
    var actionHomeApp by remember { mutableStateOf<LauncherApp?>(null) }
    var actionShortcut by remember { mutableStateOf<ResolvedShortcut?>(null) }
    val settle by animateFloatAsState(
        targetValue = if (tearing) pullFraction else 0f,
        animationSpec = StillMotion.fast(),
        label = "home-pull",
    )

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
    val compactHeight = with(density) {
        LocalWindowInfo.current.containerSize.height.toDp()
    } < 500.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .graphicsLayer {
                translationY = settle * 28.dp.toPx()
                alpha = (1f + settle * 0.16f).coerceIn(0.84f, 1f)
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = { controller.onDoubleTapLock() },
                    onLongPress = { controller.openSettings() },
                )
            }
            .pointerInput(drawerThreshold, compactHeight) {
                if (compactHeight) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var totalY = 0f
                    var dragging = false
                    var opened = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                if (dragging && totalY <= -drawerThreshold) {
                                    opened = true
                                    tearing = false
                                    pullFraction = 0f
                                    controller.openDrawer()
                                }
                                break
                            }
                            val dy = change.position.y - change.previousPosition.y
                            totalY += dy
                            if (!dragging && totalY <= -viewConfiguration.touchSlop) {
                                dragging = true
                            }
                            if (dragging) {
                                change.consume()
                                tearing = true
                                pullFraction = (totalY / drawerThreshold).coerceIn(-1f, 0f)
                            }
                        }
                    } finally {
                        if (!opened) {
                            tearing = false
                            pullFraction = 0f
                        }
                    }
                }
            }
            .pointerInput(swipeThreshold, drawerThreshold) {
                var totalX = 0f
                var totalY = 0f
                var axis = 0
                val slop = viewConfiguration.touchSlop
                detectDragGestures(
                    onDragStart = {
                        totalX = 0f
                        totalY = 0f
                        axis = 0
                        tearing = false
                        pullFraction = 0f
                    },
                    onDrag = { change, dragAmount ->
                        totalX += dragAmount.x
                        totalY += dragAmount.y
                        if (axis == 0 && (kotlin.math.abs(totalX) > slop || kotlin.math.abs(totalY) > slop)) {
                            axis = if (kotlin.math.abs(totalX) > kotlin.math.abs(totalY)) 1 else 2
                        }
                        if (axis == 2 && totalY < 0f) {
                            tearing = true
                            pullFraction = (totalY / drawerThreshold).coerceIn(-1f, 0f)
                        }
                        change.consume()
                    },
                    onDragEnd = {
                        when (axis) {
                            2 -> if (totalY <= -drawerThreshold) controller.openDrawer()
                            1 -> when {
                                totalX <= -swipeThreshold -> controller.triggerSwipe(left = true)
                                totalX >= swipeThreshold -> controller.triggerSwipe(left = false)
                            }
                        }
                        axis = 0
                        totalX = 0f
                        totalY = 0f
                        tearing = false
                        pullFraction = 0f
                    },
                    onDragCancel = {
                        axis = 0
                        totalX = 0f
                        totalY = 0f
                        tearing = false
                        pullFraction = 0f
                    },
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
                .padding(
                    start = startPadding,
                    end = endPadding,
                    top = 22.dp,
                    bottom = if (compactHeight) 12.dp else 48.dp,
                ),
        ) {
            when (alignment) {
                HomeAlignment.LEFT, HomeAlignment.RIGHT -> {
                    SideTopBlock(
                        controller = controller,
                        clock = clock,
                        dateBattery = dateBattery,
                        charging = charging,
                        weatherTemp = weatherTemp,
                        weatherDescription = weatherDescription,
                        screenText = screenText,
                    )
                }
                HomeAlignment.CENTER -> {
                    CenterTopBlock(
                        controller = controller,
                        clock = clock,
                        dateBattery = dateBattery,
                        charging = charging,
                        weatherTemp = weatherTemp,
                        weatherDescription = weatherDescription,
                        screenText = screenText,
                    )
                }
            }

            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.BottomStart,
            ) {
                Column(Modifier.fillMaxWidth()) {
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
                                    onLongPress = { actionHomeApp = it },
                                    horizontalAlignment = Alignment.Start,
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (compactHeight) {
                                                Modifier.verticalScroll(rememberScrollState())
                                            } else {
                                                Modifier
                                            },
                                        ),
                                )
                                Spacer(Modifier.width(16.dp))
                                ShortcutRailColumn(controller, onLongPress = { actionShortcut = it })
                            }
                        }
                        HomeAlignment.RIGHT -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                ShortcutRailColumn(controller, onLongPress = { actionShortcut = it })
                                Spacer(Modifier.width(16.dp))
                                HomeAppsColumn(
                                    controller = controller,
                                    apps = controller.homeApps,
                                    onLongPress = { actionHomeApp = it },
                                    horizontalAlignment = Alignment.End,
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (compactHeight) {
                                                Modifier.verticalScroll(rememberScrollState())
                                            } else {
                                                Modifier
                                            },
                                        ),
                                )
                            }
                        }
                        HomeAlignment.CENTER -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                HomeAppsColumn(
                                    controller = controller,
                                    apps = controller.homeApps,
                                    onLongPress = { actionHomeApp = it },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                if (controller.homeApps.isNotEmpty()) Spacer(Modifier.height(24.dp))
                                ShortcutRailRow(controller, onLongPress = { actionShortcut = it })
                            }
                        }
                    }
                }
            }
        }
    }
    actionHomeApp?.let { app ->
        HomeAppActionCardDialog(
            app = app,
            apps = controller.homeApps,
            hideStatusBar = controller.hideStatusBar,
            onRemove = {
                controller.removeHomeApp(app.component)
                actionHomeApp = null
            },
            onReplace = {
                val index = controller.homeApps.indexOfFirst { it.component == app.component }
                actionHomeApp = null
                controller.openReplacePickerForHomeApp(index, app.label)
            },
            onReorder = { controller.reorderHomeApps(it) },
            onDismiss = { actionHomeApp = null },
        )
    }
    actionShortcut?.let { shortcut ->
        val label = shortcutDisplayLabel(shortcut)
        ShortcutActionCardDialog(
            shortcut = shortcut,
            title = label,
            shortcuts = controller.shortcuts,
            hideStatusBar = controller.hideStatusBar,
            onRemove = {
                controller.removeShortcut(shortcut.component)
                actionShortcut = null
            },
            onReplace = {
                val index = controller.shortcuts.indexOfFirst { it.component == shortcut.component }
                actionShortcut = null
                controller.openReplacePickerForShortcut(index, label)
            },
            onChooseIcon = {
                actionShortcut = null
                controller.openShortcutIconPicker(shortcut.component)
            },
            onReorder = { controller.reorderShortcuts(it) },
            onDismiss = { actionShortcut = null },
        )
    }

}

@Composable
private fun SideTopBlock(
    controller: LauncherController,
    clock: String,
    dateBattery: String,
    charging: Boolean,
    weatherTemp: String,
    weatherDescription: String,
    screenText: String,
) {
    Column(Modifier.fillMaxWidth()) {
        TopPairLayout {
            ClockText(clock = clock, onClick = { controller.openClockApp() })
            WeatherRow(
                controller = controller,
                weatherTemp = weatherTemp,
                weatherDescription = weatherDescription,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            DateBatteryText(
                dateBattery = dateBattery,
                charging = charging,
                onClick = { controller.openCalendarApp() },
                maxLines = 2,
                modifier = Modifier.weight(1f).alignByBaseline(),
            )
            Spacer(Modifier.width(12.dp))
            ScreenTimeText(
                controller = controller,
                screenText = screenText,
                modifier = Modifier.alignByBaseline(),
            )
        }
    }
}

@Composable
private fun TopPairLayout(content: @Composable () -> Unit) {
    Layout(modifier = Modifier.fillMaxWidth(), content = content) { measurables, constraints ->
        val gap = 12.dp.roundToPx()
        val verticalGap = 8.dp.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val clock = measurables[0].measure(loose)
        val weather = measurables[1].measure(loose)
        val fitsSideBySide = clock.width + gap + weather.width <= constraints.maxWidth
        if (fitsSideBySide) {
            val height = maxOf(clock.height, weather.height)
            layout(constraints.maxWidth, height) {
                clock.placeRelative(0, (height - clock.height) / 2)
                weather.placeRelative(constraints.maxWidth - weather.width, (height - weather.height) / 2)
            }
        } else {
            layout(constraints.maxWidth, clock.height + verticalGap + weather.height) {
                clock.placeRelative(0, 0)
                weather.placeRelative(constraints.maxWidth - weather.width, clock.height + verticalGap)
            }
        }
    }
}

@Composable
private fun ClockText(
    clock: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    val openClock = stringResource(R.string.open_clock)
    Text(
        text = clock,
        color = Ink,
        fontSize = StillTokens.ClockSize,
        lineHeight = StillTokens.ClockLineHeight,
        fontWeight = FontWeight.Normal,
        maxLines = 1,
        textAlign = textAlign,
        modifier = modifier
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = openClock
            },
    )
}

@Composable
private fun DateBatteryText(
    dateBattery: String,
    charging: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1,
) {
    val openCalendar = stringResource(R.string.open_calendar)
    val tapModifier = Modifier
        .quietClickable { onClick() }
        .semantics {
            role = Role.Button
            contentDescription = openCalendar
        }
    if (!charging) {
        Text(
            text = dateBattery,
            color = Ink,
            fontSize = StillTokens.SecondaryLineSize,
            lineHeight = StillTokens.SecondaryLineHeight,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            textAlign = textAlign,
            modifier = modifier.then(tapModifier),
        )
        return
    }
    val chargingLabel = stringResource(R.string.charging)
    val text = remember(dateBattery, chargingLabel) {
        buildAnnotatedString {
            append(dateBattery)
            append(" ")
            appendInlineContent("charging_bolt", chargingLabel)
        }
    }
    val inlineContent = mapOf(
        "charging_bolt" to InlineTextContent(
            Placeholder(
                width = 12.sp,
                height = 15.sp,
                placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter,
            ),
        ) {
            ChargingBoltGlyph(Modifier.fillMaxSize())
        },
    )
    Text(
        text = text,
        inlineContent = inlineContent,
        color = Ink,
        fontSize = StillTokens.SecondaryLineSize,
        lineHeight = StillTokens.SecondaryLineHeight,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        modifier = modifier.then(tapModifier),
    )
}

@Composable
private fun ScreenTimeText(
    controller: LauncherController,
    screenText: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    val screenTimeDescription = stringResource(R.string.screen_time_content_description)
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
        fontSize = StillTokens.SecondaryLineSize,
        lineHeight = StillTokens.SecondaryLineHeight,
        maxLines = 1,
        textAlign = textAlign,
        modifier = modifier.then(screenModifier),
    )
}

@Composable
private fun WeatherRow(
    controller: LauncherController,
    weatherTemp: String,
    weatherDescription: String,
    modifier: Modifier = Modifier,
) {
    val weather = controller.displayWeather
    val weatherModifier = if (weather == null) {
        Modifier
            .quietClickable { controller.openSettings() }
            .semantics {
                role = Role.Button
                contentDescription = weatherDescription
            }
    } else {
        Modifier
            .quietClickable { controller.openWeatherApp() }
            .semantics {
                role = Role.Button
                contentDescription = weatherDescription
            }
    }
    Row(
        modifier = modifier.then(weatherModifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeatherGlyph(
            family = weather?.let { weatherFamily(it.code) } ?: WeatherFamily.CLOUD,
            iconSize = 24.dp,
        )
        Spacer(Modifier.width(7.dp))
        Text(text = weatherTemp, color = Ink, fontSize = 21.sp, maxLines = 1)
    }
}

@Composable
private fun CenterTopBlock(
    controller: LauncherController,
    clock: String,
    dateBattery: String,
    charging: Boolean,
    weatherTemp: String,
    weatherDescription: String,
    screenText: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ClockText(
            clock = clock,
            onClick = { controller.openClockApp() },
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        DateBatteryText(
            dateBattery = dateBattery,
            charging = charging,
            onClick = { controller.openCalendarApp() },
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Spacer(Modifier.height(14.dp))
        WeatherRow(
            controller = controller,
            weatherTemp = weatherTemp,
            weatherDescription = weatherDescription,
        )
        Spacer(Modifier.height(10.dp))
        ScreenTimeText(
            controller = controller,
            screenText = screenText,
            textAlign = TextAlign.Center,
        )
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
                .quietClickable { controller.openSettings() }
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
    onLongPress: (LauncherApp) -> Unit,
    horizontalAlignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    val textAlign = when (horizontalAlignment) {
        Alignment.CenterHorizontally -> TextAlign.Center
        Alignment.End -> TextAlign.End
        else -> TextAlign.Start
    }
    Column(
        modifier = modifier,
        horizontalAlignment = horizontalAlignment,
    ) {
        apps.forEach { app ->
            AppListRow(
                label = app.label,
                onClick = { controller.launchHomeApp(app.component) },
                onLongClick = { onLongPress(app) },
                textAlign = textAlign,
            )
        }
    }
}

@Composable
private fun ShortcutRailColumn(
    controller: LauncherController,
    onLongPress: (ResolvedShortcut) -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        controller.shortcuts.forEach { shortcut ->
            ShortcutButton(controller, shortcut, onLongClick = { onLongPress(shortcut) })
        }
        MenuButton(controller)
    }
}

@Composable
private fun ShortcutRailRow(
    controller: LauncherController,
    onLongPress: (ResolvedShortcut) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        controller.shortcuts.forEach { shortcut ->
            ShortcutButton(controller, shortcut, onLongClick = { onLongPress(shortcut) })
        }
        MenuButton(controller)
    }
}

@Composable
private fun ShortcutButton(
    controller: LauncherController,
    shortcut: ResolvedShortcut,
    onLongClick: () -> Unit,
) {
    val label = shortcutDisplayLabel(shortcut)
    Box(
        modifier = Modifier
            .quietCombinedClickable(
                onClick = { controller.launchShortcut(shortcut) },
                onLongClick = onLongClick,
            )
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .height(StillTokens.AppRowMinHeight)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        ShortcutGlyph(shortcut = shortcut, iconSize = 24.dp)
    }
}

@Composable
private fun MenuButton(controller: LauncherController) {
    val drawerDescription = stringResource(R.string.open_menu)
    Box(
        modifier = Modifier
            .quietCombinedClickable(
                onClick = { controller.openSettings() },
                onLongClick = { },
            )
            .semantics {
                role = Role.Button
                contentDescription = drawerDescription
            }
            .height(StillTokens.AppRowMinHeight)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        DrawerDotGlyph(iconSize = 24.dp)
    }
}
