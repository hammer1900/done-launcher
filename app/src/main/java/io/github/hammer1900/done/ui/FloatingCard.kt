// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.view.View
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.hammer1900.done.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Suppress("DEPRECATION")
@Composable
private fun DialogWindowSetup(hideStatusBar: Boolean, imeAware: Boolean) {
    val view = LocalView.current
    val dialogWindow = remember(view) { findDialogWindow(view) }
    DisposableEffect(dialogWindow, hideStatusBar, imeAware) {
        if (dialogWindow != null) {
            WindowCompat.setDecorFitsSystemWindows(dialogWindow, false)
            dialogWindow.setSoftInputMode(
                if (imeAware) {
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                } else {
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING
                },
            )
            val controller = WindowCompat.getInsetsController(dialogWindow, dialogWindow.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (hideStatusBar) {
                controller.hide(WindowInsetsCompat.Type.statusBars())
            } else {
                controller.show(WindowInsetsCompat.Type.statusBars())
            }
            ViewCompat.requestApplyInsets(dialogWindow.decorView)
        }
        onDispose { }
    }
}

private fun findDialogWindow(view: View): android.view.Window? {
    var current: Any? = view
    while (current is View) {
        if (current is DialogWindowProvider) return current.window
        current = current.parent
    }
    return null
}

@Composable
internal fun FloatingCardDialog(
    onDismiss: () -> Unit,
    hideStatusBar: Boolean,
    imeAware: Boolean = false,
    content: @Composable (
        dismiss: () -> Unit,
        dismissThen: (() -> Unit) -> Unit,
    ) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    fun dismissThen(action: () -> Unit) {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(StillMotion.ExitMs.toLong())
            action()
        }
    }

    val dismiss: () -> Unit = { dismissThen(onDismiss) }
    Dialog(
        onDismissRequest = dismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        DialogWindowSetup(hideStatusBar = hideStatusBar, imeAware = imeAware)
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(StillMotion.fast()) +
                scaleIn(StillMotion.standard(), initialScale = 0.94f),
            exit = fadeOut(StillMotion.exit()) +
                scaleOut(StillMotion.exit(), targetScale = 0.97f),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.72f)),
            ) {
                val cardInsets = if (imeAware) {
                    WindowInsets.safeDrawing
                } else {
                    WindowInsets.systemBars.union(WindowInsets.displayCutout)
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(cardInsets)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxHeight)
                            .clip(RoundedCornerShape(StillShapes.Card))
                            .background(OrionContainer)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 24.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
                    ) {
                        content(dismiss, ::dismissThen)
                    }
                }
            }
        }
    }
}

@Composable
internal fun FloatingCardActionRow(
    label: String,
    onClick: () -> Unit,
    muted: Boolean = false,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = StillTokens.DialogActionMinHeight)
            .quietClickable(enabled = enabled) { onClick() }
            .semantics {
                role = Role.Button
                if (contentDescription != null) {
                    this.contentDescription = contentDescription
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            color = if (!enabled) Muted.copy(alpha = 0.45f) else if (muted) Muted else Ink,
            fontSize = if (muted) 16.sp else 18.sp,
            lineHeight = if (muted) 22.sp else 24.sp,
        )
    }
}

@Composable
internal fun FloatingCardTextAction(
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heightIn(min = StillTokens.MinimumTouchTarget)
            .quietClickable { onClick() }
            .semantics { role = Role.Button }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
    }
}

@Composable
internal fun FloatingCardPrimaryPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .heightIn(min = StillTokens.MinimumTouchTarget)
            .clip(RoundedCornerShape(StillShapes.PillPercent))
            .background(if (enabled) Ink else TonalButton)
            .quietClickable(enabled = enabled) { onClick() }
            .semantics { role = Role.Button }
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (enabled) Void else Muted,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
    }
}

@Composable
internal fun StillCheckbox(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(18.dp)
            .clip(RoundedCornerShape(StillShapes.Checkbox))
            .background(Void)
            .border(1.5.dp, Ink, RoundedCornerShape(StillShapes.Checkbox)),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Text(
                text = "✓",
                color = Ink,
                fontSize = 12.sp,
                lineHeight = 12.sp,
            )
        }
    }
}
