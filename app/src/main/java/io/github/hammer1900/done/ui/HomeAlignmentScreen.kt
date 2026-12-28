// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.HomeAlignment
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.ResolvedShortcut

@Composable
fun HomeAlignmentScreen(controller: LauncherController) {
    BackHandler { controller.closeAlignment() }
    val density = LocalDensity.current
    val container = LocalWindowInfo.current.containerSize
    val windowWidth = with(density) { container.width.toDp() }
    val windowHeight = with(density) { container.height.toDp() }
    val windowAspect = if (windowWidth.value > 0f && windowHeight.value > 0f) {
        windowWidth.value / windowHeight.value
    } else {
        0.45f
    }
    val maxCanvasHeight = (windowHeight * 0.62f).coerceIn(200.dp, 520.dp)
    val compactHeight = windowHeight < 500.dp

    val header = rememberHomeHeaderData(controller)
    val apps = controller.homeApps
    val shortcuts = controller.shortcuts
    val statusBarPadding = WindowInsets.statusBars.asPaddingValues()
    val displayCutoutPadding = WindowInsets.displayCutout.asPaddingValues()
    val navigationBarPadding = WindowInsets.navigationBars.asPaddingValues()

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
                alignment = alignment,
                selected = controller.homeAlignment == alignment,
                header = header,
                apps = apps,
                shortcuts = shortcuts,
                compactHeight = compactHeight,
                windowWidth = windowWidth,
                windowAspect = windowAspect,
                maxCanvasHeight = maxCanvasHeight,
                statusBarPadding = statusBarPadding,
                displayCutoutPadding = displayCutoutPadding,
                navigationBarPadding = navigationBarPadding,
                onSelect = { controller.updateHomeAlignment(alignment) },
            )
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun AlignmentOption(
    alignment: HomeAlignment,
    selected: Boolean,
    header: HomeHeaderData,
    apps: List<LauncherApp>,
    shortcuts: List<ResolvedShortcut>,
    compactHeight: Boolean,
    windowWidth: androidx.compose.ui.unit.Dp,
    windowAspect: Float,
    maxCanvasHeight: androidx.compose.ui.unit.Dp,
    statusBarPadding: androidx.compose.foundation.layout.PaddingValues,
    displayCutoutPadding: androidx.compose.foundation.layout.PaddingValues,
    navigationBarPadding: androidx.compose.foundation.layout.PaddingValues,
    onSelect: () -> Unit,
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
    val baseDensity = LocalDensity.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .quietClickable { onSelect() }
            .clearAndSetSemantics {
                role = Role.Button
                contentDescription = optionDescription
                this.selected = selected
                onClick {
                    onSelect()
                    true
                }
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
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(StillShapes.Group))
                .background(OrionContainer)
                .then(
                    if (selected) {
                        Modifier.background(Color.White.copy(alpha = 0.06f))
                    } else {
                        Modifier
                    },
                ),
        ) {
            val availableWidth = (maxWidth - 24.dp).coerceAtLeast(1.dp)
            val canvasWidth = minOf(availableWidth, maxCanvasHeight * windowAspect)
            val canvasHeight = canvasWidth / windowAspect
            Box(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .width(canvasWidth)
                        .height(canvasHeight)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Void)
                        .clearAndSetSemantics { },
                ) {
                    val scale = if (windowWidth.value > 0f) {
                        (canvasWidth.value / windowWidth.value).coerceIn(0.05f, 1f)
                    } else {
                        0.3f
                    }
                    CompositionLocalProvider(
                        LocalDensity provides Density(
                            density = baseDensity.density * scale,
                            fontScale = baseDensity.fontScale,
                        ),
                    ) {
                        HomeContent(
                            alignment = alignment,
                            header = header,
                            apps = apps,
                            shortcuts = shortcuts,
                            compactHeight = compactHeight,
                            statusBarPadding = statusBarPadding,
                            displayCutoutPadding = displayCutoutPadding,
                            navigationBarPadding = navigationBarPadding,
                            interactive = false,
                        )
                    }
                }
            }
        }
    }
}
