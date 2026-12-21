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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.AppCategoryDef
import io.github.hammer1900.still.data.CategoryView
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
    var selectedCategoryId by remember(controller.drawerSession) { mutableStateOf<String?>(null) }
    var actionApp by remember { mutableStateOf<LauncherApp?>(null) }
    var categoryApp by remember { mutableStateOf<LauncherApp?>(null) }
    var hideConfirmApp by remember { mutableStateOf<LauncherApp?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    var autoLaunchBlocked by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val visibleApps = controller.launcherApps
    val searching = query.isNotEmpty()
    val chipsVisible = controller.drawerCategoryView != CategoryView.NONE
    val availableCategories = controller.categories.filter { category ->
        visibleApps.any { controller.categoryIdFor(it.component) == category.id }
    }

    LaunchedEffect(availableCategories.map { it.id }, selectedCategoryId) {
        if (selectedCategoryId != null && availableCategories.none { it.id == selectedCategoryId }) {
            selectedCategoryId = null
        }
    }

    val apps = when {
        searching -> visibleApps.filter { appMatchesSearch(it, query) }
        selectedCategoryId != null -> controller.orderedCategoryApps(selectedCategoryId!!)
        else -> visibleApps
    }

    val autoLaunchMatch = if (controller.drawerAutoLaunch && searching && !autoLaunchBlocked) {
        findUniqueSearchMatch(visibleApps, query)
    } else {
        null
    }

    LaunchedEffect(query, autoLaunchMatch?.component, controller.drawerAutoLaunch, autoLaunchBlocked) {
        val app = autoLaunchMatch ?: return@LaunchedEffect
        if (autoLaunchBlocked) return@LaunchedEffect
        delay(350L)
        if (actionApp != null || categoryApp != null || hideConfirmApp != null || settingsOpen) {
            return@LaunchedEffect
        }
        query = ""
        controller.closeDrawer()
        controller.launchApp(app)
    }

    LaunchedEffect(Unit) {
        if (controller.drawerAutoKeyboard) {
            delay(190L)
            focusRequester.requestFocus()
            keyboard?.show()
        }
    }

    val openCard: (LauncherApp) -> Unit = { app ->
        focusManager.clearFocus()
        keyboard?.hide()
        autoLaunchBlocked = true
        actionApp = app
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 40.dp, bottom = 16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = StillTokens.MinimumTouchTarget)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = query,
                onValueChange = {
                    query = it
                    autoLaunchBlocked = false
                },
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
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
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
            Spacer(Modifier.width(8.dp))
            val drawerSettingsDescription = stringResource(R.string.drawer_settings)
            Box(
                modifier = Modifier
                    .size(StillTokens.MinimumTouchTarget)
                    .quietClickable {
                        focusManager.clearFocus()
                        keyboard?.hide()
                        autoLaunchBlocked = true
                        settingsOpen = true
                    }
                    .semantics {
                        role = Role.Button
                        contentDescription = drawerSettingsDescription
                    },
                contentAlignment = Alignment.Center,
            ) {
                MoreVerticalGlyph(iconSize = 24.dp)
            }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(1.dp).background(Hairline))
        if (chipsVisible) {
            Spacer(Modifier.height(4.dp))
            CategoryChips(
                categories = availableCategories,
                selectedCategoryId = selectedCategoryId,
                onSelect = { id ->
                    selectedCategoryId = id
                    if (query.isNotEmpty()) query = ""
                    autoLaunchBlocked = false
                },
            )
            Spacer(Modifier.height(4.dp))
        } else {
            Spacer(Modifier.height(8.dp))
        }
        if (apps.isEmpty()) {
            Text(
                text = stringResource(R.string.no_apps),
                color = Muted,
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp),
            ) {
                items(apps, key = { it.component }) { app ->
                    DrawerRow(
                        app = app,
                        onClick = {
                            controller.closeDrawer()
                            controller.launchApp(app)
                        },
                        onLongClick = { openCard(app) },
                    )
                }
            }
        }
    }

    if (settingsOpen) {
        DrawerSettingsCardDialog(
            categoryView = controller.drawerCategoryView,
            categoryCount = controller.categories.size,
            autoKeyboard = controller.drawerAutoKeyboard,
            hideStatusBar = controller.hideStatusBar,
            onCategoryViewChange = { controller.updateDrawerCategoryView(it) },
            onEditCategories = {
                settingsOpen = false
                controller.openCategories(fromSettings = false)
            },
            onAutoKeyboardChange = { controller.updateDrawerAutoKeyboard(it) },
            onDismiss = { settingsOpen = false },
        )
    }

    actionApp?.let { app ->
        AppActionCardDialog(
            appLabel = app.label,
            originalName = controller.originalLabelFor(app.component)
                ?: app.originalLabel
                ?: app.label,
            hasCustomName = controller.customLabelFor(app.component) != null,
            hideStatusBar = controller.hideStatusBar,
            onSaveName = { label -> controller.setCustomLabel(app.component, label) },
            onResetName = { controller.setCustomLabel(app.component, null) },
            onHide = {
                if (controller.hidePlacements(app.component).isEmpty()) {
                    val label = app.label
                    controller.hideApp(app.component)
                    actionApp = null
                    Toast.makeText(
                        context,
                        resources.getString(R.string.hide_outcome, label),
                        Toast.LENGTH_SHORT,
                    ).show()
                } else {
                    actionApp = null
                    hideConfirmApp = app
                }
            },
            onChangeCategory = {
                actionApp = null
                categoryApp = app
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

    categoryApp?.let { app ->
        val currentOverride = controller.categoryOverrideIdFor(app.component)
        val options = buildList {
            add(
                ChoiceOption(
                    key = "auto",
                    label = stringResource(R.string.category_automatic),
                    selected = currentOverride == null,
                ),
            )
            controller.categories.forEach { category ->
                add(
                    ChoiceOption(
                        key = category.id,
                        label = category.name,
                        selected = currentOverride == category.id,
                    ),
                )
            }
        }
        ChoiceDialog(
            title = stringResource(R.string.change_category),
            options = options,
            helper = stringResource(R.string.category_helper),
            hideStatusBar = controller.hideStatusBar,
            onSelect = { key ->
                controller.setCategoryOverride(
                    app.component,
                    if (key == "auto") null else key,
                )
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
            hideStatusBar = controller.hideStatusBar,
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
    categories: List<AppCategoryDef>,
    selectedCategoryId: String?,
    onSelect: (String?) -> Unit,
) {
    val rowDescription = stringResource(R.string.app_categories)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp)
            .semantics { contentDescription = rowDescription },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryChip(
            label = stringResource(R.string.category_all_apps),
            isSelected = selectedCategoryId == null,
            onClick = { onSelect(null) },
        )
        categories.forEach { category ->
            CategoryChip(
                label = category.name,
                isSelected = selectedCategoryId == category.id,
                onClick = { onSelect(category.id) },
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
        targetValue = if (isSelected) Ink else LiftedRow,
        animationSpec = StillMotion.fast(),
        label = "chip-bg",
    )
    val textColor by animateColorAsState(
        targetValue = if (isSelected) Void else Ink,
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
                contentDescription = label
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 36.dp)
                .widthIn(max = 132.dp)
                .clip(RoundedCornerShape(StillShapes.PillPercent))
                .background(background)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                color = textColor,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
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
