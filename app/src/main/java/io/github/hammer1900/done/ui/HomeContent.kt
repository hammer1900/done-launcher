// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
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
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.HomeAlignment
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.ResolvedShortcut
import io.github.hammer1900.done.data.WeatherFamily
import io.github.hammer1900.done.data.formatClock
import io.github.hammer1900.done.data.formatDateBattery
import io.github.hammer1900.done.data.formatScreenTime
import io.github.hammer1900.done.data.weatherFamily
import java.util.TimeZone

internal data class HomeHeaderData(
    val clock: String,
    val dateBattery: String,
    val weatherTemp: String,
    val weatherDescription: String,
    val weatherCode: Int?,
    val screenText: String,
)

@Composable
internal fun rememberHomeHeaderData(controller: LauncherController): HomeHeaderData {
    val context = LocalContext.current
    val zone = TimeZone.getDefault()
    val now = controller.nowMillis
    val clock = formatClock(now, zone, DateFormat.is24HourFormat(context))
    val dateBattery = formatDateBattery(now, zone, controller.batteryPercent)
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
    return HomeHeaderData(
        clock = clock,
        dateBattery = dateBattery,
        weatherTemp = weatherTemp,
        weatherDescription = weatherDescription,
        weatherCode = weather?.code,
        screenText = screenText,
    )
}

/**
 * One shared layout implementation for the real Home screen and the Home
 * alignment selector previews. Interactive Home passes real callbacks; the
 * preview passes interactive = false with no-op callbacks so the canvas never
 * launches apps or swallows selection taps.
 */
@Composable
internal fun HomeContent(
    alignment: HomeAlignment,
    header: HomeHeaderData,
    apps: List<LauncherApp>,
    shortcuts: List<ResolvedShortcut>,
    compactHeight: Boolean,
    statusBarPadding: PaddingValues,
    displayCutoutPadding: PaddingValues,
    navigationBarPadding: PaddingValues,
    modifier: Modifier = Modifier,
    interactive: Boolean,
    showRoleHint: Boolean = false,
    onClockClick: () -> Unit = {},
    onCalendarClick: () -> Unit = {},
    onWeatherClick: () -> Unit = {},
    onScreenTimeClick: (() -> Unit)? = null,
    onAppClick: (LauncherApp) -> Unit = {},
    onAppLongClick: (LauncherApp) -> Unit = {},
    onShortcutClick: (ResolvedShortcut) -> Unit = {},
    onShortcutLongClick: (ResolvedShortcut) -> Unit = {},
    onMenuClick: () -> Unit = {},
    onRoleHintLearnMore: () -> Unit = {},
    onRoleHintDismiss: () -> Unit = {},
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
    val sideScroll = rememberScrollState()
    val centerScroll = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(statusBarPadding)
            .padding(displayCutoutPadding)
            .padding(navigationBarPadding)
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
                    header = header,
                    interactive = interactive,
                    onClockClick = onClockClick,
                    onCalendarClick = onCalendarClick,
                    onWeatherClick = onWeatherClick,
                    onScreenTimeClick = onScreenTimeClick,
                )
            }
            HomeAlignment.CENTER -> {
                CenterTopBlock(
                    header = header,
                    interactive = interactive,
                    onClockClick = onClockClick,
                    onCalendarClick = onCalendarClick,
                    onWeatherClick = onWeatherClick,
                    onScreenTimeClick = onScreenTimeClick,
                )
            }
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.BottomStart,
        ) {
            Column(Modifier.fillMaxWidth()) {
                if (showRoleHint) {
                    RoleHint(onLearnMore = onRoleHintLearnMore, onDismiss = onRoleHintDismiss)
                }

                when (alignment) {
                    HomeAlignment.LEFT -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            HomeAppsColumn(
                                apps = apps,
                                onAppClick = onAppClick,
                                onAppLongClick = onAppLongClick,
                                interactive = interactive,
                                horizontalAlignment = Alignment.Start,
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (compactHeight && interactive) {
                                            Modifier.verticalScroll(sideScroll)
                                        } else {
                                            Modifier
                                        },
                                    ),
                            )
                            Spacer(Modifier.width(16.dp))
                            ShortcutRailColumn(
                                shortcuts = shortcuts,
                                interactive = interactive,
                                onShortcutClick = onShortcutClick,
                                onShortcutLongClick = onShortcutLongClick,
                                onMenuClick = onMenuClick,
                            )
                        }
                    }
                    HomeAlignment.RIGHT -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            ShortcutRailColumn(
                                shortcuts = shortcuts,
                                interactive = interactive,
                                onShortcutClick = onShortcutClick,
                                onShortcutLongClick = onShortcutLongClick,
                                onMenuClick = onMenuClick,
                            )
                            Spacer(Modifier.width(16.dp))
                            HomeAppsColumn(
                                apps = apps,
                                onAppClick = onAppClick,
                                onAppLongClick = onAppLongClick,
                                interactive = interactive,
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier
                                    .weight(1f)
                                    .then(
                                        if (compactHeight && interactive) {
                                            Modifier.verticalScroll(sideScroll)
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
                                .then(
                                    if (interactive) {
                                        Modifier.verticalScroll(centerScroll)
                                    } else {
                                        Modifier
                                    },
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            HomeAppsColumn(
                                apps = apps,
                                onAppClick = onAppClick,
                                onAppLongClick = onAppLongClick,
                                interactive = interactive,
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (apps.isNotEmpty()) Spacer(Modifier.height(24.dp))
                            ShortcutRailRow(
                                shortcuts = shortcuts,
                                interactive = interactive,
                                onShortcutClick = onShortcutClick,
                                onShortcutLongClick = onShortcutLongClick,
                                onMenuClick = onMenuClick,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideTopBlock(
    header: HomeHeaderData,
    interactive: Boolean,
    onClockClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onScreenTimeClick: (() -> Unit)?,
) {
    Column(Modifier.fillMaxWidth()) {
        TopPairLayout {
            ClockText(
                clock = header.clock,
                onClick = onClockClick,
                interactive = interactive,
            )
            WeatherRow(
                weatherCode = header.weatherCode,
                weatherTemp = header.weatherTemp,
                weatherDescription = header.weatherDescription,
                onClick = onWeatherClick,
                interactive = interactive,
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth()) {
            DateBatteryText(
                dateBattery = header.dateBattery,
                onClick = onCalendarClick,
                interactive = interactive,
                maxLines = 2,
                modifier = Modifier.weight(1f).alignByBaseline(),
            )
            Spacer(Modifier.width(12.dp))
            ScreenTimeText(
                screenText = header.screenText,
                onClick = onScreenTimeClick,
                interactive = interactive,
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
    interactive: Boolean,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    val openClock = stringResource(R.string.open_clock)
    val clickModifier = if (interactive) {
        Modifier
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = openClock
            }
    } else {
        Modifier
    }
    Text(
        text = clock,
        color = Ink,
        fontSize = StillTokens.ClockSize,
        lineHeight = StillTokens.ClockLineHeight,
        fontWeight = FontWeight.Normal,
        maxLines = 1,
        textAlign = textAlign,
        modifier = modifier.then(clickModifier),
    )
}

@Composable
private fun DateBatteryText(
    dateBattery: String,
    onClick: () -> Unit,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1,
) {
    val openCalendar = stringResource(R.string.open_calendar)
    val tapModifier = if (interactive) {
        Modifier
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = openCalendar
            }
    } else {
        Modifier
    }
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
}

@Composable
private fun ScreenTimeText(
    screenText: String,
    onClick: (() -> Unit)?,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
) {
    val screenTimeDescription = stringResource(R.string.screen_time_content_description)
    val screenModifier = when {
        !interactive -> Modifier
        onClick != null -> Modifier
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = screenTimeDescription
            }
        else -> Modifier.semantics { contentDescription = screenTimeDescription }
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
    weatherCode: Int?,
    weatherTemp: String,
    weatherDescription: String,
    onClick: () -> Unit,
    interactive: Boolean,
    modifier: Modifier = Modifier,
) {
    val weatherModifier = if (interactive) {
        Modifier
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = weatherDescription
            }
    } else {
        Modifier
    }
    Row(
        modifier = modifier.then(weatherModifier),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WeatherGlyph(
            family = weatherCode?.let { weatherFamily(it) } ?: WeatherFamily.CLOUD,
            iconSize = 24.dp,
        )
        Spacer(Modifier.width(7.dp))
        Text(text = weatherTemp, color = Ink, fontSize = 21.sp, maxLines = 1)
    }
}

@Composable
private fun CenterTopBlock(
    header: HomeHeaderData,
    interactive: Boolean,
    onClockClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onWeatherClick: () -> Unit,
    onScreenTimeClick: (() -> Unit)?,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ClockText(
            clock = header.clock,
            onClick = onClockClick,
            interactive = interactive,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(10.dp))
        DateBatteryText(
            dateBattery = header.dateBattery,
            onClick = onCalendarClick,
            interactive = interactive,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
        Spacer(Modifier.height(14.dp))
        WeatherRow(
            weatherCode = header.weatherCode,
            weatherTemp = header.weatherTemp,
            weatherDescription = header.weatherDescription,
            onClick = onWeatherClick,
            interactive = interactive,
        )
        Spacer(Modifier.height(10.dp))
        ScreenTimeText(
            screenText = header.screenText,
            onClick = onScreenTimeClick,
            interactive = interactive,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RoleHint(
    onLearnMore: () -> Unit,
    onDismiss: () -> Unit,
) {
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
                .quietClickable { onLearnMore() }
                .padding(end = 12.dp),
        )
        Text(
            text = stringResource(R.string.dismiss),
            color = Ink,
            fontSize = 13.sp,
            modifier = Modifier.quietClickable { onDismiss() },
        )
    }
}

@Composable
private fun HomeAppsColumn(
    apps: List<LauncherApp>,
    onAppClick: (LauncherApp) -> Unit,
    onAppLongClick: (LauncherApp) -> Unit,
    interactive: Boolean,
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
                onClick = { onAppClick(app) },
                onLongClick = { onAppLongClick(app) },
                textAlign = textAlign,
                enabled = interactive,
            )
        }
    }
}

@Composable
private fun ShortcutRailColumn(
    shortcuts: List<ResolvedShortcut>,
    interactive: Boolean,
    onShortcutClick: (ResolvedShortcut) -> Unit,
    onShortcutLongClick: (ResolvedShortcut) -> Unit,
    onMenuClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        shortcuts.forEach { shortcut ->
            ShortcutButton(
                shortcut = shortcut,
                interactive = interactive,
                onClick = { onShortcutClick(shortcut) },
                onLongClick = { onShortcutLongClick(shortcut) },
            )
        }
        MenuButton(interactive = interactive, onClick = onMenuClick)
    }
}

@Composable
private fun ShortcutRailRow(
    shortcuts: List<ResolvedShortcut>,
    interactive: Boolean,
    onShortcutClick: (ResolvedShortcut) -> Unit,
    onShortcutLongClick: (ResolvedShortcut) -> Unit,
    onMenuClick: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(22.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        shortcuts.forEach { shortcut ->
            ShortcutButton(
                shortcut = shortcut,
                interactive = interactive,
                onClick = { onShortcutClick(shortcut) },
                onLongClick = { onShortcutLongClick(shortcut) },
            )
        }
        MenuButton(interactive = interactive, onClick = onMenuClick)
    }
}

@Composable
private fun ShortcutButton(
    shortcut: ResolvedShortcut,
    interactive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val label = shortcutDisplayLabel(shortcut)
    val clickModifier = if (interactive) {
        Modifier
            .quietCombinedClickable(onClick = onClick, onLongClick = onLongClick)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .then(clickModifier)
            .height(StillTokens.AppRowMinHeight)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        ShortcutGlyph(shortcut = shortcut, iconSize = 24.dp)
    }
}

@Composable
private fun MenuButton(
    interactive: Boolean,
    onClick: () -> Unit,
) {
    val drawerDescription = stringResource(R.string.open_menu)
    val clickModifier = if (interactive) {
        Modifier
            .quietCombinedClickable(onClick = onClick, onLongClick = {})
            .semantics {
                role = Role.Button
                contentDescription = drawerDescription
            }
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .then(clickModifier)
            .height(StillTokens.AppRowMinHeight)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        DrawerDotGlyph(iconSize = 24.dp)
    }
}
