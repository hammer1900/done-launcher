// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import io.github.hammer1900.done.data.HomeAlignment
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.ResolvedShortcut
import kotlin.math.abs

@Composable
fun HomeScreen(controller: LauncherController) {
    val density = LocalDensity.current
    val header = rememberHomeHeaderData(controller)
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

    val alignment = controller.homeAlignment
    val compactHeight = with(density) {
        LocalWindowInfo.current.containerSize.height.toDp()
    } < 500.dp
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
    val displayCutoutPadding = WindowInsets.displayCutout.asPaddingValues()
    val navigationBarPadding = WindowInsets.navigationBars.asPaddingValues()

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
                        if (axis == 0 && (abs(totalX) > slop || abs(totalY) > slop)) {
                            axis = if (abs(totalX) > abs(totalY)) 1 else 2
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
        HomeContent(
            alignment = alignment,
            header = header,
            apps = controller.homeApps,
            shortcuts = controller.shortcuts,
            compactHeight = compactHeight,
            statusBarPadding = statusBarPadding,
            displayCutoutPadding = displayCutoutPadding,
            navigationBarPadding = navigationBarPadding,
            interactive = true,
            showRoleHint = !controller.isDefaultLauncher && !controller.roleHintDismissed,
            onClockClick = { controller.openClockApp() },
            onCalendarClick = { controller.openCalendarApp() },
            onWeatherClick = {
                if (controller.displayWeather == null) {
                    controller.openSettings()
                } else {
                    controller.openWeatherApp()
                }
            },
            onScreenTimeClick = if (!controller.hasUsageAccess) {
                { controller.openUsageSettings() }
            } else {
                null
            },
            onAppClick = { controller.launchHomeApp(it.component) },
            onAppLongClick = { actionHomeApp = it },
            onShortcutClick = { controller.launchShortcut(it) },
            onShortcutLongClick = { actionShortcut = it },
            onMenuClick = { controller.openSettings() },
            onRoleHintLearnMore = { controller.openSettings() },
            onRoleHintDismiss = { controller.dismissRoleHint() },
        )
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
