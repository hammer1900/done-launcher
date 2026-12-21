// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.ShortcutIcon
import io.github.hammer1900.still.data.matchesSearch

private data class ShortcutIconEntry(
    val icon: ShortcutIcon?,
    val labelRes: Int,
    val drawableRes: Int,
)

private val shortcutIconEntries: List<ShortcutIconEntry> =
    listOf(
        ShortcutIconEntry(
            icon = null,
            labelRes = defaultShortcutIconLabelRes(),
            drawableRes = defaultShortcutIconDrawableRes(),
        ),
    ) + ShortcutIcon.entries.map { icon ->
        ShortcutIconEntry(icon = icon, labelRes = icon.labelRes(), drawableRes = icon.drawableRes())
    }

@Composable
fun ShortcutIconPickerScreen(controller: LauncherController) {
    BackHandler { controller.closeShortcutIconPicker() }
    val targetComponent = controller.iconPickerComponent
    val shortcut = targetComponent?.let { component ->
        controller.shortcuts.firstOrNull { it.component == component }
    }
    if (targetComponent == null || shortcut == null) {
        LaunchedEffect(targetComponent) { controller.closeShortcutIconPicker() }
        return
    }
    val contextLabel = shortcutDisplayLabel(shortcut).ifBlank { shortcut.component }
    val selectedToken = ShortcutIcon.fromToken(shortcut.icon)?.token
    var query by rememberSaveable { mutableStateOf("") }
    val resources = LocalResources.current
    val filtered = shortcutIconEntries.filter { entry ->
        matchesSearch(resources.getString(entry.labelRes), query)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        val useList = LocalDensity.current.fontScale >= 1.5f || maxWidth < 340.dp
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenHeader(
                title = stringResource(R.string.choose_icon),
                onBack = { controller.closeShortcutIconPicker() },
            )
            Text(
                text = contextLabel,
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.choose_icon_helper),
                color = Muted,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
            )
            Spacer(Modifier.height(4.dp))
            IconSearchField(query = query, onQueryChange = { query = it })
            SettingsDivider()
            Spacer(Modifier.height(8.dp))
            if (filtered.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_icons_found),
                    color = Muted,
                    fontSize = 17.sp,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            } else if (useList) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                ) {
                    items(filtered.size, key = { index -> filtered[index].icon?.token ?: "default" }) { index ->
                        val entry = filtered[index]
                        IconListRow(
                            entry = entry,
                            selected = entry.icon?.token == selectedToken,
                            appLabel = contextLabel,
                            onPick = { controller.applyShortcutIcon(entry.icon?.token) },
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxWidth().weight(1f),
                ) {
                    items(filtered.size, key = { index -> filtered[index].icon?.token ?: "default" }) { index ->
                        val entry = filtered[index]
                        IconGridCell(
                            entry = entry,
                            selected = entry.icon?.token == selectedToken,
                            appLabel = contextLabel,
                            onPick = { controller.applyShortcutIcon(entry.icon?.token) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    val placeholder = stringResource(R.string.search_icons)
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 18.sp),
        cursorBrush = SolidColor(Ink),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .semantics { contentDescription = placeholder },
        decorationBox = { inner ->
            Box {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = Muted,
                        fontSize = 18.sp,
                    )
                }
                inner()
            }
        },
    )
}

@Composable
private fun IconGridCell(
    entry: ShortcutIconEntry,
    selected: Boolean,
    appLabel: String,
    onPick: () -> Unit,
) {
    val label = stringResource(entry.labelRes)
    val description = stringResource(R.string.icon_item_description, label, appLabel)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 84.dp)
            .quietClickable { onPick() }
            .semantics {
                role = Role.Button
                contentDescription = description
                this.selected = selected
            }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (selected) Ink else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(entry.drawableRes),
                contentDescription = null,
                tint = if (selected) Void else Ink,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = if (selected) Ink else Muted,
            fontSize = 11.5.sp,
            lineHeight = 15.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun IconListRow(
    entry: ShortcutIconEntry,
    selected: Boolean,
    appLabel: String,
    onPick: () -> Unit,
) {
    val label = stringResource(entry.labelRes)
    val description = stringResource(R.string.icon_item_description, label, appLabel)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .quietClickable { onPick() }
            .semantics {
                role = Role.Button
                contentDescription = description
                this.selected = selected
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (selected) Ink else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(entry.drawableRes),
                contentDescription = null,
                tint = if (selected) Void else Ink,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = label,
            color = Ink,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}
