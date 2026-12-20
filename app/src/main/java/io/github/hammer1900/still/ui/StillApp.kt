// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.FontFamilyOption
import kotlinx.coroutines.delay

val StillPoppinsFontFamily = FontFamily(
    Font(R.font.poppins_regular, FontWeight.Normal),
)

@Composable
fun StillApp(homeIntentEvents: kotlinx.coroutines.flow.StateFlow<Int>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = remember { LauncherController(context, scope) }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        controller.initialize()
    }

    LaunchedEffect(homeIntentEvents) {
        homeIntentEvents.collect {
            controller.handleHomeIntent()
        }
    }

    val hiddenState = rememberUpdatedState(controller.hideStatusBarOnHome)
    LaunchedEffect(controller.hideStatusBarOnHome) {
        applyStatusBarVisibility(context, controller.hideStatusBarOnHome)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                controller.onResume()
                applyStatusBarVisibility(context, hiddenState.value)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1_000L)
            controller.tick()
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                controller.refreshScreenTime()
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(30 * 60_000L)
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                controller.refreshWeather()
            }
        }
    }

    StillTheme {
        val baseDensity = LocalDensity.current
        val scaledDensity = remember(baseDensity, controller.fontSize) {
            Density(baseDensity.density, baseDensity.fontScale * controller.fontSize.multiplier)
        }
        val family = when (controller.fontFamily) {
            FontFamilyOption.SYSTEM -> FontFamily.Default
            FontFamilyOption.POPPINS -> StillPoppinsFontFamily
        }
        CompositionLocalProvider(
            LocalDensity provides scaledDensity,
            LocalTextStyle provides TextStyle(fontFamily = family),
        ) {
            Box(modifier = Modifier.fillMaxSize().background(Void)) {
                if (controller.initialized) {
                    when (controller.screen) {
                        StillScreen.DRAWER -> DrawerScreen(controller)
                        StillScreen.HOME_APPS_PICKER -> HomeAppsPicker(controller)
                        StillScreen.SETUP -> SetupScreen(controller)
                        StillScreen.HUB -> SettingsHubScreen(controller)
                        StillScreen.SHORTCUT_SETTINGS -> ShortcutSettingsScreen(controller)
                        StillScreen.SHORTCUT_PICKER -> ShortcutPickerScreen(controller)
                        StillScreen.LAUNCHER_SETTINGS -> LauncherSettingsScreen(controller)
                        StillScreen.HOME_ALIGNMENT -> HomeAlignmentScreen(controller)
                        StillScreen.WALLPAPER -> WallpaperScreen(controller, firstRun = false)
                        StillScreen.WALLPAPER_FIRST_RUN -> WallpaperScreen(controller, firstRun = true)
                        StillScreen.FONT_LICENCE -> FontLicenceScreen(controller)
                        StillScreen.HIDDEN_APPS -> HiddenAppsScreen(controller)
                        StillScreen.HOME -> HomeScreen(controller)
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun applyStatusBarVisibility(context: Context, hidden: Boolean) {
    val window = context.findActivity()?.window ?: return
    val controller = WindowCompat.getInsetsController(window, window.decorView)
    controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    if (hidden) {
        controller.hide(WindowInsetsCompat.Type.statusBars())
    } else {
        controller.show(WindowInsetsCompat.Type.statusBars())
    }
}
