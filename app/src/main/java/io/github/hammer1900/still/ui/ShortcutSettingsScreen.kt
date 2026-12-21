// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.appMatchesSearch

@Composable
fun ShortcutSettingsScreen(controller: LauncherController) {
    BackHandler { controller.closeShortcutSettings() }
    val shortcuts = controller.shortcuts
    val removeDescription = stringResource(R.string.remove_shortcut)
    val reorderState = rememberReorderState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.shortcut_settings_title),
            onBack = { controller.closeShortcutSettings() },
        )
        Text(
            text = if (shortcuts.size >= LauncherController.MAX_SHORTCUTS) {
                stringResource(R.string.shortcut_limit)
            } else {
                stringResource(R.string.shortcut_settings_helper)
            },
            color = Muted,
            fontSize = 13.sp,
        )
        Spacer(Modifier.height(10.dp))

        if (shortcuts.isEmpty()) {
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.shortcut_settings_empty),
                color = Ink,
                fontSize = 18.sp,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.shortcut_settings_empty_hint),
                color = Muted,
                fontSize = 14.sp,
            )
            Spacer(Modifier.height(18.dp))
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .reorderViewport(reorderState)
                    .padding(bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                shortcuts.forEachIndexed { index, shortcut ->
                    key(shortcut.component) {
                        val label = shortcutDisplayLabel(shortcut)
                        val chooseIconForDescription = stringResource(R.string.choose_icon_for, label)
                        var rowHeightPx by remember { mutableIntStateOf(0) }
                        val dragging = reorderState.isDragging(shortcut.component)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .onSizeChanged { rowHeightPx = it.height }
                                .then(
                                    if (dragging) {
                                        Modifier
                                            .clip(RoundedCornerShape(StillShapes.Field))
                                            .background(LiftedRow)
                                            .padding(horizontal = 8.dp)
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(StillTokens.MinimumTouchTarget)
                                    .quietClickable { controller.openShortcutIconPicker(shortcut.component) }
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = chooseIconForDescription
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                ShortcutGlyph(shortcut = shortcut, iconSize = 20.dp)
                            }
                            Text(
                                text = label,
                                color = Ink,
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(start = 6.dp),
                            )
                            Box(
                                modifier = Modifier
                                    .size(StillTokens.MinimumTouchTarget)
                                    .quietClickable { controller.removeShortcut(shortcut.component) }
                                    .semantics {
                                        role = Role.Button
                                        contentDescription = removeDescription
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = "×", color = Muted, fontSize = 20.sp)
                            }
                            ReorderGrip(
                                state = reorderState,
                                itemKey = shortcut.component,
                                label = label,
                                index = index,
                                itemCount = shortcuts.size,
                                itemHeightPx = rowHeightPx,
                                onMove = { from, to ->
                                    val updated = shortcuts.toMutableList()
                                    if (from in updated.indices && to in updated.indices) {
                                        val moved = updated.removeAt(from)
                                        updated.add(to, moved)
                                        controller.reorderShortcuts(updated.map { it.component })
                                    }
                                },
                            )
                        }
                    }
                }
            }
            SettingsDivider()
        }

        if (shortcuts.size < LauncherController.MAX_SHORTCUTS) {
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.add_shortcut),
                color = Ink,
                fontSize = 18.sp,
                modifier = Modifier
                    .quietClickable { controller.openShortcutPicker() }
                    .semantics { role = Role.Button }
                    .padding(vertical = 10.dp),
            )
        }
    }
}

@Composable
fun ShortcutPickerScreen(controller: LauncherController) {
    BackHandler { controller.closeShortcutPicker() }
    var query by remember { mutableStateOf("") }
    val existing = controller.shortcuts.map { it.component }.toSet()
    val filtered = controller.launcherApps.filter { app ->
        app.component !in existing && appMatchesSearch(app, query)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.add_shortcut),
            onBack = { controller.closeShortcutPicker() },
        )
        BasicSearchField(query = query, onQueryChange = { query = it })
        SettingsDivider()
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Text(
                text = stringResource(R.string.no_apps),
                color = Muted,
                fontSize = 17.sp,
                modifier = Modifier.padding(vertical = 20.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filtered.size, key = { filtered[it].component }) { index ->
                    val app = filtered[index]
                    Text(
                        text = app.label,
                        color = Ink,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .quietClickable { controller.addShortcut(app) }
                            .semantics { role = Role.Button }
                            .padding(vertical = 14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun BasicSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 18.sp),
        cursorBrush = SolidColor(Ink),
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        decorationBox = { inner ->
            Box {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.drawer_search_placeholder),
                        color = Muted,
                        fontSize = 18.sp,
                    )
                }
                inner()
            }
        },
    )
}
