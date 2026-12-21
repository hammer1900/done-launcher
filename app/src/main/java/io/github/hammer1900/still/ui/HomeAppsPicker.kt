// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.appMatchesSearch

@Composable
fun HomeAppsPicker(controller: LauncherController) {
    BackHandler { controller.closePicker() }
    var selection by remember { mutableStateOf(controller.selectedHomeComponents) }
    var query by remember { mutableStateOf("") }
    val byComponent = remember(controller.launcherApps) {
        controller.launcherApps.associateBy { it.component }
    }
    val filtered = remember(query, controller.launcherApps) {
        controller.launcherApps.filter { appMatchesSearch(it, query) }
    }
    val noApps = stringResource(R.string.no_apps)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_apps_title),
                    color = Ink,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.done),
                    color = Ink,
                    fontSize = 18.sp,
                    modifier = Modifier
                        .quietClickable { controller.saveHomeApps(selection) }
                        .semantics { role = Role.Button }
                        .padding(8.dp),
                )
            }
            Text(
                text = stringResource(R.string.home_apps_selection_hint),
                color = Muted,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(10.dp))
        }

        if (selection.isNotEmpty()) {
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    selection.forEachIndexed { index, component ->
                        val app = byComponent[component] ?: return@forEachIndexed
                        val upDescription = stringResource(R.string.move_up)
                        val downDescription = stringResource(R.string.move_down)
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = app.label,
                                color = Ink,
                                fontSize = 17.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .quietClickable {
                                        selection = selection.filterNot { it == component }
                                    }
                                    .padding(vertical = 6.dp),
                            )
                            Text(
                                text = "↑",
                                color = if (index > 0) Ink else Hairline,
                                fontSize = 19.sp,
                                modifier = Modifier
                                    .quietClickable(enabled = index > 0) {
                                        val mutable = selection.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index - 1, item)
                                        selection = mutable
                                    }
                                    .semantics { contentDescription = upDescription }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                            Text(
                                text = "↓",
                                color = if (index < selection.lastIndex) Ink else Hairline,
                                fontSize = 19.sp,
                                modifier = Modifier
                                    .quietClickable(enabled = index < selection.lastIndex) {
                                        val mutable = selection.toMutableList()
                                        val item = mutable.removeAt(index)
                                        mutable.add(index + 1, item)
                                        selection = mutable
                                    }
                                    .semantics { contentDescription = downDescription }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        item {
            BasicTextField(
                value = query,
                onValueChange = { query = it },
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
            Spacer(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            Spacer(Modifier.height(8.dp))
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = noApps,
                    color = Muted,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            }
        } else {
            items(filtered, key = { it.component }) { app ->
                val selected = app.component in selection
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .quietClickable {
                            selection = if (selected) {
                                selection.filterNot { it == app.component }
                            } else if (selection.size < LauncherController.MAX_HOME_APPS) {
                                selection + app.component
                            } else {
                                selection
                            }
                        }
                        .semantics { role = Role.Button }
                        .padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(1.dp, Ink),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selected) {
                            Text(text = "✓", color = Ink, fontSize = 12.sp, lineHeight = 12.sp)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = app.label,
                        color = Ink,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
    }
}
