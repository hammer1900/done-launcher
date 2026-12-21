// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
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
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.HomeAlignment
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.ResolvedShortcut
import io.github.hammer1900.still.data.WeatherFamily
import io.github.hammer1900.still.data.formatClock
import io.github.hammer1900.still.data.formatDateBattery
import io.github.hammer1900.still.data.formatScreenTime
import io.github.hammer1900.still.data.weatherFamily
import java.util.TimeZone

@Composable
fun HomeAlignmentScreen(controller: LauncherController) {
    BackHandler { controller.closeAlignment() }
    val context = LocalContext.current
    val zone = TimeZone.getDefault()
    val clock = formatClock(controller.nowMillis, zone, DateFormat.is24HourFormat(context))
    val dateBattery = formatDateBattery(controller.nowMillis, zone, controller.batteryPercent)
    val weather = controller.displayWeather
    val weatherTemp = weather?.let { "${it.tempC}°" } ?: stringResource(R.string.weather_placeholder)
    val screenText = if (controller.hasUsageAccess && controller.screenTimeMs != null) {
        formatScreenTime(controller.screenTimeMs ?: 0L)
    } else {
        stringResource(R.string.screen_time_placeholder)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.home_alignment),
            onBack = { controller.closeAlignment() },
        )
        HomeAlignment.entries.forEach { alignment ->
            AlignmentOption(
                controller = controller,
                alignment = alignment,
                selected = controller.homeAlignment == alignment,
                clock = clock,
                dateBattery = dateBattery,
                weatherTemp = weatherTemp,
                weatherCode = weather?.code,
                screenText = screenText,
                apps = controller.homeApps,
                shortcuts = controller.shortcuts,
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AlignmentOption(
    controller: LauncherController,
    alignment: HomeAlignment,
    selected: Boolean,
    clock: String,
    dateBattery: String,
    weatherTemp: String,
    weatherCode: Int?,
    screenText: String,
    apps: List<LauncherApp>,
    shortcuts: List<ResolvedShortcut>,
) {
    val label = when (alignment) {
        HomeAlignment.LEFT -> stringResource(R.string.alignment_left)
        HomeAlignment.CENTER -> stringResource(R.string.alignment_center)
        HomeAlignment.RIGHT -> stringResource(R.string.alignment_right)
    }
    val optionDescription = when (alignment) {
        HomeAlignment.LEFT -> stringResource(R.string.alignment_left_desc)
        HomeAlignment.CENTER -> stringResource(R.string.alignment_center_desc)
        HomeAlignment.RIGHT -> stringResource(R.string.alignment_right_desc)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .quietClickable { controller.updateHomeAlignment(alignment) }
            .semantics {
                role = Role.Button
                contentDescription = optionDescription
            },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = Ink,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Text(text = "✓", color = Ink, fontSize = 15.sp)
            }
        }
        val previewDescription = stringResource(R.string.alignment_preview_desc)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(StillShapes.Group))
                .background(OrionContainer)
                .then(
                    if (selected) {
                        Modifier.background(Color.White.copy(alpha = 0.06f))
                    } else {
                        Modifier
                    },
                )
                .semantics { contentDescription = previewDescription }
                .padding(12.dp),
        ) {
            when (alignment) {
                HomeAlignment.LEFT, HomeAlignment.RIGHT -> PreviewLeftRight(
                    alignment = alignment,
                    clock = clock,
                    dateBattery = dateBattery,
                    weatherTemp = weatherTemp,
                    weatherCode = weatherCode,
                    screenText = screenText,
                    apps = apps,
                    shortcuts = shortcuts,
                )
                HomeAlignment.CENTER -> PreviewCenter(
                    clock = clock,
                    dateBattery = dateBattery,
                    weatherTemp = weatherTemp,
                    weatherCode = weatherCode,
                    screenText = screenText,
                    apps = apps,
                    shortcuts = shortcuts,
                )
            }
        }
    }
}

@Composable
private fun PreviewLeftRight(
    alignment: HomeAlignment,
    clock: String,
    dateBattery: String,
    weatherTemp: String,
    weatherCode: Int?,
    screenText: String,
    apps: List<LauncherApp>,
    shortcuts: List<ResolvedShortcut>,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = clock, color = Ink, fontSize = 22.sp, lineHeight = 23.sp, maxLines = 1)
                Text(
                    text = dateBattery,
                    color = Ink,
                    fontSize = 8.sp,
                    lineHeight = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    WeatherGlyph(
                        family = weatherCode?.let { weatherFamily(it) } ?: WeatherFamily.CLOUD,
                        iconSize = 11.dp,
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(text = weatherTemp, color = Ink, fontSize = 10.sp, lineHeight = 12.sp)
                }
                Text(text = screenText, color = Ink, fontSize = 9.sp, lineHeight = 11.sp)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            if (alignment == HomeAlignment.LEFT) {
                PreviewApps(apps = apps, alignment = Alignment.Start, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                PreviewRail(shortcuts = shortcuts)
            } else {
                PreviewRail(shortcuts = shortcuts)
                Spacer(Modifier.width(8.dp))
                PreviewApps(apps = apps, alignment = Alignment.End, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PreviewCenter(
    clock: String,
    dateBattery: String,
    weatherTemp: String,
    weatherCode: Int?,
    screenText: String,
    apps: List<LauncherApp>,
    shortcuts: List<ResolvedShortcut>,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = clock, color = Ink, fontSize = 22.sp, lineHeight = 23.sp, maxLines = 1)
        Text(text = dateBattery, color = Ink, fontSize = 8.sp, lineHeight = 10.sp, maxLines = 1)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            WeatherGlyph(
                family = weatherCode?.let { weatherFamily(it) } ?: WeatherFamily.CLOUD,
                iconSize = 11.dp,
            )
            Spacer(Modifier.width(3.dp))
            Text(text = weatherTemp, color = Ink, fontSize = 10.sp, lineHeight = 12.sp)
        }
        Text(text = screenText, color = Ink, fontSize = 9.sp, lineHeight = 11.sp)
        Spacer(Modifier.weight(1f))
        if (apps.isNotEmpty()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                apps.forEach { app ->
                    Text(
                        text = app.label,
                        color = Ink,
                        fontSize = 10.sp,
                        lineHeight = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            shortcuts.forEach { shortcut ->
                ShortcutGlyph(shortcut = shortcut, iconSize = 14.dp)
            }
            DrawerDotGlyph(iconSize = 14.dp)
        }
    }
}

@Composable
private fun PreviewApps(
    apps: List<LauncherApp>,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        apps.forEach { app ->
            Text(
                text = app.label,
                color = Ink,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = if (alignment == Alignment.End) TextAlign.End else TextAlign.Start,
            )
        }
    }
}

@Composable
private fun PreviewRail(shortcuts: List<ResolvedShortcut>) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        shortcuts.forEach { shortcut ->
            ShortcutGlyph(shortcut = shortcut, iconSize = 14.dp)
        }
        DrawerDotGlyph(iconSize = 14.dp)
    }
}
