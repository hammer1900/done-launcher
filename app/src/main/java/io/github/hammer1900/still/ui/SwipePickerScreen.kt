// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.GestureTarget

@Composable
fun gestureValueLabel(controller: LauncherController, target: GestureTarget): String = when (target) {
    GestureTarget.Off -> stringResource(R.string.gesture_off)
    GestureTarget.Notes -> stringResource(R.string.notes_title)
    is GestureTarget.App -> controller.launcherApps
        .firstOrNull { it.component == target.component }
        ?.label
        ?: stringResource(R.string.gesture_off)
}

@Composable
fun SwipePickerScreen(controller: LauncherController) {
    BackHandler { controller.closeSwipePicker() }
    val isLeft = controller.swipePickerLeft
    val title = stringResource(if (isLeft) R.string.swipe_left else R.string.swipe_right)
    val current = if (isLeft) controller.swipeLeft else controller.swipeRight
    val offLabel = stringResource(R.string.gesture_off)
    val notesLabel = stringResource(R.string.notes_title)
    val appsLabel = stringResource(R.string.group_apps)
    val apps = controller.launcherApps

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = title,
            onBack = { controller.closeSwipePicker() },
        )
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                SwipePickerRow(
                    label = offLabel,
                    selected = current == GestureTarget.Off,
                    onClick = { controller.setSwipeTarget(isLeft, GestureTarget.Off) },
                )
            }
            item {
                SwipePickerRow(
                    label = notesLabel,
                    selected = current == GestureTarget.Notes,
                    onClick = { controller.setSwipeTarget(isLeft, GestureTarget.Notes) },
                )
            }
            item {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = appsLabel,
                    color = Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
            if (apps.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.no_apps),
                        color = Muted,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )
                }
            } else {
                items(apps, key = { it.component }) { app ->
                    SwipePickerRow(
                        label = app.label,
                        selected = current is GestureTarget.App && current.component == app.component,
                        onClick = {
                            controller.setSwipeTarget(isLeft, GestureTarget.App(app.component))
                        },
                    )
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

@Composable
private fun SwipePickerRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                this.selected = selected
            }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = Ink,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Text(text = "✓", color = Ink, fontSize = 15.sp)
        }
    }
}
