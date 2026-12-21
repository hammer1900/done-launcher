// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.ResolvedShortcut

@Composable
fun HomeAppActionCardDialog(
    app: LauncherApp,
    apps: List<LauncherApp>,
    hideStatusBar: Boolean,
    onRemove: () -> Unit,
    onReplace: () -> Unit,
    onReorder: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var reorderMode by remember(app.component) { mutableStateOf(false) }
    FloatingCardDialog(
        onDismiss = onDismiss,
        hideStatusBar = hideStatusBar,
        imeAware = false,
    ) { dismiss, dismissThen ->
        if (reorderMode) {
            val reorderState = rememberReorderState()
            Text(
                text = stringResource(R.string.change_order),
                color = Ink,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.change_order_helper),
                color = Muted,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth().reorderViewport(reorderState),
            ) {
                apps.forEachIndexed { index, item ->
                    key(item.component) {
                        var rowHeightPx by remember { mutableIntStateOf(0) }
                        val dragging = reorderState.isDragging(item.component)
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
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = item.label,
                                color = Ink,
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            ReorderGrip(
                                state = reorderState,
                                itemKey = item.component,
                                label = item.label,
                                index = index,
                                itemCount = apps.size,
                                itemHeightPx = rowHeightPx,
                                onMove = { from, to ->
                                    val updated = apps.toMutableList()
                                    if (from in updated.indices && to in updated.indices) {
                                        val moved = updated.removeAt(from)
                                        updated.add(to, moved)
                                        onReorder(updated.map { it.component })
                                    }
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                FloatingCardPrimaryPill(
                    label = stringResource(R.string.done),
                    onClick = dismiss,
                )
            }
        } else {
            Text(
                text = app.label,
                color = Ink,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            FloatingCardActionRow(
                label = stringResource(R.string.remove_from_home),
                onClick = { dismissThen(onRemove) },
            )
            FloatingCardActionRow(
                label = stringResource(R.string.replace_app),
                onClick = { dismissThen(onReplace) },
            )
            if (apps.size > 1) {
                FloatingCardActionRow(
                    label = stringResource(R.string.change_order),
                    onClick = { reorderMode = true },
                )
            }
            Spacer(Modifier.height(8.dp))
            FloatingCardActionRow(
                label = stringResource(R.string.cancel),
                onClick = dismiss,
                muted = true,
            )
        }
    }
}

@Composable
fun ShortcutActionCardDialog(
    shortcut: ResolvedShortcut,
    title: String,
    shortcuts: List<ResolvedShortcut>,
    hideStatusBar: Boolean,
    onRemove: () -> Unit,
    onReplace: () -> Unit,
    onChooseIcon: () -> Unit,
    onReorder: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    var reorderMode by remember(shortcut.component) { mutableStateOf(false) }
    FloatingCardDialog(
        onDismiss = onDismiss,
        hideStatusBar = hideStatusBar,
        imeAware = false,
    ) { dismiss, dismissThen ->
        if (reorderMode) {
            val reorderState = rememberReorderState()
            Text(
                text = stringResource(R.string.change_order),
                color = Ink,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.change_order_helper),
                color = Muted,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth().reorderViewport(reorderState),
            ) {
                shortcuts.forEachIndexed { index, item ->
                    key(item.component) {
                        val itemLabel = shortcutDisplayLabel(item)
                        var rowHeightPx by remember { mutableIntStateOf(0) }
                        val dragging = reorderState.isDragging(item.component)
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
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ShortcutGlyph(shortcut = item, iconSize = 20.dp)
                            Spacer(Modifier.padding(horizontal = 6.dp))
                            Text(
                                text = itemLabel,
                                color = Ink,
                                fontSize = 18.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f).padding(start = 6.dp),
                            )
                            ReorderGrip(
                                state = reorderState,
                                itemKey = item.component,
                                label = itemLabel,
                                index = index,
                                itemCount = shortcuts.size,
                                itemHeightPx = rowHeightPx,
                                onMove = { from, to ->
                                    val updated = shortcuts.toMutableList()
                                    if (from in updated.indices && to in updated.indices) {
                                        val moved = updated.removeAt(from)
                                        updated.add(to, moved)
                                        onReorder(updated.map { it.component })
                                    }
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                FloatingCardPrimaryPill(
                    label = stringResource(R.string.done),
                    onClick = dismiss,
                )
            }
        } else {
            Text(
                text = title,
                color = Ink,
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(8.dp))
            FloatingCardActionRow(
                label = stringResource(R.string.remove_shortcut),
                onClick = { dismissThen(onRemove) },
            )
            FloatingCardActionRow(
                label = stringResource(R.string.replace_shortcut),
                onClick = { dismissThen(onReplace) },
            )
            FloatingCardActionRow(
                label = stringResource(R.string.choose_icon),
                onClick = { dismissThen(onChooseIcon) },
            )
            if (shortcuts.size > 1) {
                FloatingCardActionRow(
                    label = stringResource(R.string.change_order),
                    onClick = { reorderMode = true },
                )
            }
            Spacer(Modifier.height(8.dp))
            FloatingCardActionRow(
                label = stringResource(R.string.cancel),
                onClick = dismiss,
                muted = true,
            )
        }
    }
}
