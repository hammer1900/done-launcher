// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.AppCategory
import io.github.hammer1900.still.data.HidePlacement
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.appMatchesSearch
import io.github.hammer1900.still.data.findUniqueExactAppMatch
import io.github.hammer1900.still.data.findUniqueSearchMatch
import io.github.hammer1900.still.data.joinNatural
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
    var hideConfirmApp by remember { mutableStateOf<LauncherApp?>(null) }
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

    val autoLaunchMatch = if (controller.drawerAutoLaunch && searching) {
        findUniqueSearchMatch(visibleApps, query)
    } else {
        null
    }

    LaunchedEffect(query, autoLaunchMatch?.component, controller.drawerAutoLaunch) {
        val app = autoLaunchMatch ?: return@LaunchedEffect
        delay(350L)
        if (actionApp != null || renameApp != null || categoryApp != null || hideConfirmApp != null) {
            return@LaunchedEffect
        }
        query = ""
        controller.closeDrawer()
        controller.launchApp(app)
    }

    LaunchedEffect(Unit) {
        delay(190L)
        focusRequester.requestFocus()
        keyboard?.show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(start = 20.dp, end = 20.dp, top = 40.dp, bottom = 16.dp),
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = StillTokens.MinimumTouchTarget),
            contentAlignment = Alignment.CenterStart,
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
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
        Spacer(Modifier.height(8.dp))
        CategoryChips(
            categories = availableCategories,
            selected = selectedCategory,
            onSelect = { selectedCategory = it },
        )
        Spacer(Modifier.height(8.dp))
        if (apps.isEmpty()) {
            Text(
                text = stringResource(R.string.no_apps),
                color = Muted,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 24.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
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
                if (controller.hidePlacements(app.component).isEmpty()) {
                    val label = app.label
                    controller.hideApp(app.component)
                    Toast.makeText(
                        context,
                        resources.getString(R.string.hide_outcome, label),
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    hideConfirmApp = app
                }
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

    hideConfirmApp?.let { app ->
        val placements = controller.hidePlacements(app.component)
        val placementNames = placements.map { placement ->
            when (placement) {
                HidePlacement.SWIPE_LEFT -> stringResource(R.string.swipe_left)
                HidePlacement.SWIPE_RIGHT -> stringResource(R.string.swipe_right)
                HidePlacement.HOME_APPS -> stringResource(R.string.home_apps)
                HidePlacement.RIGHT_SHORTCUTS -> stringResource(R.string.shortcut_settings_title)
            }
        }
        val body = stringResource(
            R.string.hide_confirm_body_removes,
            app.label,
            joinNatural(placementNames),
        ) + if (placements.any { it == HidePlacement.SWIPE_LEFT || it == HidePlacement.SWIPE_RIGHT }) {
            "\n" + stringResource(R.string.hide_confirm_swipes_off)
        } else {
            ""
        }
        ConfirmDialog(
            title = stringResource(R.string.hide_confirm_title, app.label),
            body = body,
            confirmLabel = stringResource(R.string.hide_app),
            onConfirm = {
                val label = app.label
                hideConfirmApp = null
                controller.hideApp(app.component)
                Toast.makeText(
                    context,
                    resources.getString(R.string.hide_outcome, label),
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onDismiss = { hideConfirmApp = null },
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
    val interaction = remember { MutableInteractionSource() }
    val background by animateColorAsState(
        targetValue = if (isSelected) Ink else Color.Transparent,
        animationSpec = StillMotion.fast(),
        label = "chip-bg",
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Void else Muted,
        animationSpec = StillMotion.fast(),
        label = "chip-text",
    )
    Box(
        modifier = Modifier
            .heightIn(min = StillTokens.MinimumTouchTarget)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .semantics {
                role = Role.Tab
                selected = isSelected
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .clip(RoundedCornerShape(50))
                .background(background)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 16.sp,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
            )
        }
    }
}

@Composable
private fun DrawerRow(
    app: LauncherApp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    AppListRow(
        label = app.label,
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = Modifier.fillMaxWidth(),
    )
}
