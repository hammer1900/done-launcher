// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.AppCategory
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.appMatchesSearch
import io.github.hammer1900.still.data.findUniqueExactAppMatch
import kotlinx.coroutines.delay

@Composable
fun DrawerScreen(controller: LauncherController) {
    BackHandler { controller.closeDrawer() }
    val context = LocalContext.current
    val resources = LocalResources.current

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }
    var actionApp by remember { mutableStateOf<LauncherApp?>(null) }
    var renameApp by remember { mutableStateOf<LauncherApp?>(null) }
    var categoryApp by remember { mutableStateOf<LauncherApp?>(null) }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val visibleApps = controller.launcherApps
    val availableCategories = AppCategory.entries.filter { category ->
        visibleApps.any { controller.categoryFor(it.component) == category }
    }

    LaunchedEffect(availableCategories, selectedCategory) {
        if (selectedCategory != null && selectedCategory !in availableCategories) {
            selectedCategory = null
        }
    }

    val searching = query.isNotEmpty()
    val apps = visibleApps.filter { app ->
        val matchesQuery = appMatchesSearch(app, query)
        val matchesCategory = searching ||
            selectedCategory == null ||
            controller.categoryFor(app.component) == selectedCategory
        matchesQuery && matchesCategory
    }

    LaunchedEffect(Unit) {
        delay(80L)
        focusRequester.requestFocus()
        keyboard?.show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 48.dp, bottom = 16.dp),
    ) {
        BasicTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 20.sp),
            cursorBrush = SolidColor(Ink),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    val exact = findUniqueExactAppMatch(controller.launcherApps, query)
                    if (exact != null) {
                        controller.closeDrawer()
                        controller.launchApp(exact)
                    }
                },
            ),
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            decorationBox = { innerTextField ->
                Box {
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.drawer_search_placeholder),
                            color = Muted,
                            fontSize = 20.sp,
                        )
                    }
                    innerTextField()
                }
            },
        )
        Spacer(Modifier.height(14.dp))
        CategoryChips(
            categories = availableCategories,
            selected = selectedCategory,
            onSelect = { selectedCategory = it },
        )
        Spacer(Modifier.height(18.dp))
        if (apps.isEmpty()) {
            Text(
                text = stringResource(R.string.no_apps),
                color = Muted,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 24.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(apps, key = { it.component }) { app ->
                    DrawerRow(
                        app = app,
                        onClick = {
                            controller.closeDrawer()
                            controller.launchApp(app)
                        },
                        onLongClick = { actionApp = app },
                    )
                }
            }
        }
    }

    actionApp?.let { app ->
        AppActionSheetDialog(
            appLabel = app.label,
            onRename = {
                renameApp = app
                actionApp = null
            },
            onHide = {
                actionApp = null
                val label = app.label
                controller.hideApp(app.component)
                Toast.makeText(
                    context,
                    resources.getString(R.string.hide_outcome, label),
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onChangeCategory = {
                categoryApp = app
                actionApp = null
            },
            onUninstall = {
                actionApp = null
                if (!controller.canUninstall(app)) {
                    Toast.makeText(context, R.string.uninstall_unavailable, Toast.LENGTH_SHORT).show()
                } else if (!controller.openUninstall(app)) {
                    Toast.makeText(context, R.string.uninstall_open_failed, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { actionApp = null },
        )
    }

    renameApp?.let { app ->
        RenameAppDialog(
            app = app,
            controller = controller,
            onDismiss = { renameApp = null },
        )
    }

    categoryApp?.let { app ->
        val currentKey = controller.categoryOverrideFor(app.component)?.name ?: "auto"
        val options = buildList {
            add(
                ChoiceOption(
                    key = "auto",
                    label = stringResource(R.string.category_automatic),
                    selected = currentKey == "auto",
                ),
            )
            AppCategory.entries.forEach { category ->
                add(
                    ChoiceOption(
                        key = category.name,
                        label = categoryLabel(category),
                        selected = currentKey == category.name,
                    ),
                )
            }
        }
        ChoiceDialog(
            title = stringResource(R.string.change_category),
            options = options,
            helper = stringResource(R.string.category_helper),
            onSelect = { key ->
                val category = if (key == "auto") null else AppCategory.valueOf(key)
                controller.setCategoryOverride(app.component, category)
                categoryApp = null
            },
            onDismiss = { categoryApp = null },
        )
    }
}

@Composable
private fun CategoryChips(
    categories: List<AppCategory>,
    selected: AppCategory?,
    onSelect: (AppCategory?) -> Unit,
) {
    val rowDescription = stringResource(R.string.app_categories)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .semantics { contentDescription = rowDescription },
        horizontalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        CategoryChip(
            label = stringResource(R.string.category_all_apps),
            isSelected = selected == null,
            onClick = { onSelect(null) },
        )
        categories.forEach { category ->
            CategoryChip(
                label = categoryLabel(category),
                isSelected = selected == category,
                onClick = { onSelect(category) },
            )
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        color = if (isSelected) Ink else Muted,
        fontSize = 16.sp,
        modifier = Modifier
            .quietClickable { onClick() }
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
            .padding(vertical = 6.dp),
    )
}

@Composable
private fun DrawerRow(
    app: LauncherApp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Text(
        text = app.label,
        color = Ink,
        fontSize = 20.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .semantics { role = Role.Button }
            .padding(vertical = 18.dp),
    )
}
