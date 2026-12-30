// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.FontFamilyOption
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
    var settingsQuery by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        controller.initialize()
    }

    LaunchedEffect(homeIntentEvents) {
        homeIntentEvents.collect {
            controller.handleHomeIntent()
        }
    }

    val hiddenState = rememberUpdatedState(controller.hideStatusBar)
    LaunchedEffect(controller.hideStatusBar) {
        applyStatusBarVisibility(context, controller.hideStatusBar)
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
                    AnimatedContent(
                        targetState = controller.screen,
                        transitionSpec = { stillScreenTransition(initialState, targetState) },
                        label = "still-screen",
                    ) { screen ->
                        when (screen) {
                            StillScreen.DRAWER -> DrawerScreen(controller)
                            StillScreen.HOME_APPS_PICKER -> HomeAppsPicker(controller)
                            StillScreen.SETUP -> SetupScreen(controller)
                            StillScreen.SHORTCUT_SETTINGS -> ShortcutSettingsScreen(controller)
                            StillScreen.SHORTCUT_PICKER -> ShortcutPickerScreen(controller)
                            StillScreen.SHORTCUT_ICON_PICKER -> ShortcutIconPickerScreen(controller)
                            StillScreen.LAUNCHER_SETTINGS -> LauncherSettingsScreen(
                                controller = controller,
                                query = settingsQuery,
                                onQueryChange = { settingsQuery = it },
                            )
                            StillScreen.SWIPE_PICKER -> SwipePickerScreen(controller)
                            StillScreen.HOME_ALIGNMENT -> HomeAlignmentScreen(controller)
                            StillScreen.WALLPAPER -> WallpaperScreen(controller, firstRun = false)
                            StillScreen.WALLPAPER_FIRST_RUN -> WallpaperScreen(controller, firstRun = true)
                            StillScreen.FONT_LICENCE -> FontLicenceScreen(controller)
                            StillScreen.FAQ -> FaqScreen(controller)
                            StillScreen.HIDDEN_APPS -> HiddenAppsScreen(controller)
                            StillScreen.REVIEW_APPS -> ReviewAppsScreen(controller)
                            StillScreen.NOTES -> NotesScreen(controller)
                            StillScreen.CATEGORIES -> CategoriesScreen(controller)
                            StillScreen.CATEGORY_APPS -> CategoryAppsScreen(controller)
                            StillScreen.REPLACE_PICKER -> ReplacePickerScreen(controller)
                            StillScreen.HOME -> HomeScreen(controller)
                        }
                    }
                    if (controller.initialized &&
                        controller.screen == StillScreen.HOME &&
                        controller.starPromptDue
                    ) {
                        StarPromptDialog(
                            hideStatusBar = controller.hideStatusBar,
                            onStar = {
                                if (openHttpsLink(context, STILL_REPO_URL)) {
                                    controller.markStarPromptStarred()
                                } else {
                                    Toast.makeText(
                                        context,
                                        R.string.link_open_failed,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                    controller.snoozeStarPrompt()
                                }
                            },
                            onLater = { controller.snoozeStarPrompt() },
                        )
                    }
                }
            }
        }
    }
}

private fun screenDepth(screen: StillScreen): Int = when (screen) {
    StillScreen.HOME, StillScreen.SETUP, StillScreen.WALLPAPER_FIRST_RUN, StillScreen.NOTES -> 0
    StillScreen.DRAWER -> 1
    StillScreen.LAUNCHER_SETTINGS -> 1
    StillScreen.REPLACE_PICKER -> 1
    StillScreen.SHORTCUT_SETTINGS,
    StillScreen.SWIPE_PICKER,
    StillScreen.HOME_ALIGNMENT,
    StillScreen.WALLPAPER,
    StillScreen.FONT_LICENCE,
    StillScreen.FAQ,
    StillScreen.HIDDEN_APPS,
    StillScreen.REVIEW_APPS,
    StillScreen.HOME_APPS_PICKER,
    StillScreen.CATEGORIES,
    -> 2
    StillScreen.SHORTCUT_PICKER,
    StillScreen.SHORTCUT_ICON_PICKER,
    StillScreen.CATEGORY_APPS,
    -> 3
}

@OptIn(androidx.compose.animation.ExperimentalAnimationApi::class)
private fun stillScreenTransition(
    initial: StillScreen,
    target: StillScreen,
): androidx.compose.animation.ContentTransform {
    val enterFast = fadeIn(StillMotion.fast())
    val exitFast = fadeOut(StillMotion.exit())
    return when {
        target == StillScreen.DRAWER -> {
            (slideInVertically(StillMotion.drawer()) { it } + fadeIn(StillMotion.fast())) togetherWith
                (fadeOut(StillMotion.exit()) + scaleOut(StillMotion.standard(), targetScale = 0.97f))
        }
        initial == StillScreen.DRAWER -> {
            (fadeIn(StillMotion.standard()) + scaleIn(StillMotion.standard(), initialScale = 0.97f)) togetherWith
                (slideOutVertically(StillMotion.standard()) { it } + fadeOut(StillMotion.exit()))
        }
        initial == StillScreen.HOME && target == StillScreen.LAUNCHER_SETTINGS -> {
            (slideInVertically(StillMotion.standard()) { it / 8 } + fadeIn(StillMotion.standard())) togetherWith
                (fadeOut(StillMotion.exit()) + scaleOut(StillMotion.exit(), targetScale = 0.98f))
        }
        target == StillScreen.HOME && initial == StillScreen.LAUNCHER_SETTINGS -> {
            (fadeIn(StillMotion.standard()) + scaleIn(StillMotion.standard(), initialScale = 0.98f)) togetherWith
                (slideOutVertically(StillMotion.exit()) { it / 10 } + fadeOut(StillMotion.exit()))
        }
        target == StillScreen.NOTES -> {
            (slideInVertically(StillMotion.standard()) { it / 10 } + fadeIn(StillMotion.standard())) togetherWith exitFast
        }
        initial == StillScreen.NOTES -> {
            enterFast togetherWith (slideOutVertically(StillMotion.exit()) { it / 10 } + fadeOut(StillMotion.exit()))
        }
        screenDepth(target) > screenDepth(initial) -> {
            (slideInHorizontally(StillMotion.standard()) { it / 4 } + fadeIn(StillMotion.standard())) togetherWith
                (slideOutHorizontally(StillMotion.exit()) { -it / 12 } + fadeOut(StillMotion.exit()))
        }
        screenDepth(target) < screenDepth(initial) -> {
            (slideInHorizontally(StillMotion.standard()) { -it / 4 } + fadeIn(StillMotion.standard())) togetherWith
                (slideOutHorizontally(StillMotion.exit()) { it / 4 } + fadeOut(StillMotion.exit()))
        }
        else -> {
            (fadeIn(StillMotion.standard()) + slideInVertically(StillMotion.standard()) { it / 16 }) togetherWith
                (fadeOut(StillMotion.exit()) + slideOutVertically(StillMotion.exit()) { -it / 16 })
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
