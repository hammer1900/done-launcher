// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.AppCategoryDef
import io.github.hammer1900.done.data.CategoryView
import io.github.hammer1900.done.data.DrawerBucket
import io.github.hammer1900.done.data.DrawerChipSelection
import io.github.hammer1900.done.data.DrawerIndexLogic
import io.github.hammer1900.done.data.HidePlacement
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.NewAppLogic
import io.github.hammer1900.done.data.appMatchesSearch
import io.github.hammer1900.done.data.findUniqueExactAppMatch
import io.github.hammer1900.done.data.findUniqueSearchMatch
import io.github.hammer1900.done.data.joinNatural
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrawerScreen(controller: LauncherController) {
    BackHandler { controller.closeDrawer() }
    val context = LocalContext.current
    val resources = LocalResources.current

    var query by remember { mutableStateOf("") }
    var selection by remember(controller.drawerSession) {
        mutableStateOf<DrawerChipSelection>(DrawerChipSelection.All)
    }
    var actionApp by remember { mutableStateOf<LauncherApp?>(null) }
    var categoryApp by remember { mutableStateOf<LauncherApp?>(null) }
    var hideConfirmApp by remember { mutableStateOf<LauncherApp?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    var autoLaunchBlocked by remember { mutableStateOf(false) }
    var autoKeyboardAttempted by remember { mutableStateOf(!controller.drawerAutoKeyboard) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val visibleApps = controller.launcherApps
    val searching = query.isNotEmpty()
    val chipsVisible = controller.drawerCategoryView != CategoryView.NONE
    val availableCategories = controller.categories.filter { category ->
        visibleApps.any { controller.categoryIdFor(it.component) == category.id }
    }
    val validCategoryIds = availableCategories.map { it.id }.toSet()
    val newWindowMs = controller.newWindowHours * NewAppLogic.HOUR_MS
    val newNow by produceState(
        initialValue = controller.nowMillis,
        controller.drawerSession,
        visibleApps,
        newWindowMs,
    ) {
        while (true) {
            val now = System.currentTimeMillis()
            value = now
            val nextExpiry = visibleApps.mapNotNull { app ->
                val installed = app.firstInstallTime
                if (installed > 0L && now - installed in 0 until newWindowMs) {
                    installed + newWindowMs
                } else {
                    null
                }
            }.minOrNull()
            val waitMs = if (nextExpiry == null) {
                60_000L
            } else {
                (nextExpiry - now).coerceIn(1_000L, 60_000L)
            }
            delay(waitMs)
        }
    }
    val newApps = NewAppLogic.newApps(visibleApps, newNow, newWindowMs) { component ->
        controller.hasCategoryOverride(component)
    }
    val effectiveSelection = NewAppLogic.effectiveSelection(
        selection = selection,
        view = controller.drawerCategoryView,
        hasNewApps = newApps.isNotEmpty(),
        validCategoryIds = validCategoryIds,
    )

    val apps = when {
        searching -> visibleApps.filter { appMatchesSearch(it, query) }
        effectiveSelection == DrawerChipSelection.New -> newApps
        effectiveSelection is DrawerChipSelection.Category ->
            controller.orderedCategoryApps(effectiveSelection.id)
        else -> visibleApps
    }
    val alphabetical = NewAppLogic.isAlphabeticalList(
        selection = effectiveSelection,
        view = controller.drawerCategoryView,
        query = query,
        hasNewApps = newApps.isNotEmpty(),
        validCategoryIds = validCategoryIds,
    )
    val buckets = remember(apps, alphabetical) {
        if (alphabetical) DrawerIndexLogic.buckets(apps.map { it.label }) else emptyList()
    }
    val canScroll by remember {
        derivedStateOf { listState.canScrollForward || listState.canScrollBackward }
    }

    LaunchedEffect(effectiveSelection) {
        if (effectiveSelection != selection) {
            selection = effectiveSelection
            listState.scrollToItem(0)
        }
    }
    LaunchedEffect(controller.drawerCategoryView) {
        if (selection != DrawerChipSelection.All) selection = DrawerChipSelection.All
        listState.scrollToItem(0)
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
        autoKeyboardAttempted = true
    }

    val openCard: (LauncherApp) -> Unit = { app ->
        focusManager.clearFocus()
        keyboard?.hide()
        autoLaunchBlocked = true
        actionApp = app
    }

    val imeVisible = WindowInsets.isImeVisible
    val anyCardOpen = actionApp != null || categoryApp != null ||
        hideConfirmApp != null || settingsOpen
    val keyboardButtonVisible = autoKeyboardAttempted && !imeVisible && !anyCardOpen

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
                selection = effectiveSelection,
                hasNewApps = newApps.isNotEmpty(),
                onSelect = { selected ->
                    selection = selected
                    if (query.isNotEmpty()) query = ""
                    autoLaunchBlocked = false
                    scope.launch { listState.scrollToItem(0) }
                },
            )
            Spacer(Modifier.height(4.dp))
        } else {
            Spacer(Modifier.height(8.dp))
        }
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth().weight(1f),
        ) {
            val railVisible = alphabetical && controller.drawerAlphabetIndex &&
                autoKeyboardAttempted && !imeVisible && !anyCardOpen &&
                buckets.size >= 2 && canScroll && maxHeight >= 96.dp
            if (apps.isEmpty()) {
                Text(
                    text = stringResource(R.string.no_apps),
                    color = Muted,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                )
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 20.dp, end = if (railVisible) 68.dp else 20.dp),
                    contentPadding = PaddingValues(bottom = 64.dp),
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
            if (railVisible) {
                DrawerRail(
                    buckets = buckets,
                    onJump = { index -> scope.launch { listState.scrollToItem(index) } },
                    reserveBottomForButton = keyboardButtonVisible,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .width(48.dp),
                )
            }
            if (keyboardButtonVisible) {
                DrawerKeyboardButton(
                    onClick = {
                        focusRequester.requestFocus()
                        keyboard?.show()
                    },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp),
                )
            }
        }
    }

    if (settingsOpen) {
        DrawerSettingsCardDialog(
            categoryView = controller.drawerCategoryView,
            categoryCount = controller.categories.size,
            autoKeyboard = controller.drawerAutoKeyboard,
            alphabetIndex = controller.drawerAlphabetIndex,
            hideStatusBar = controller.hideStatusBar,
            onCategoryViewChange = { controller.updateDrawerCategoryView(it) },
            onEditCategories = {
                settingsOpen = false
                controller.openCategories(fromSettings = false)
            },
            onAutoKeyboardChange = { controller.updateDrawerAutoKeyboard(it) },
            onAlphabetIndexChange = { controller.updateDrawerAlphabetIndex(it) },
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
            isOnHome = app.component in controller.selectedHomeComponents,
            homeFull = controller.selectedHomeComponents.size >= LauncherController.MAX_HOME_APPS,
            onAddToHome = {
                actionApp = null
                if (controller.addHomeApp(app)) {
                    Toast.makeText(
                        context,
                        resources.getString(R.string.home_add_outcome, app.label),
                        Toast.LENGTH_SHORT,
                    ).show()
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
    selection: DrawerChipSelection,
    hasNewApps: Boolean,
    onSelect: (DrawerChipSelection) -> Unit,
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
            isSelected = selection == DrawerChipSelection.All,
            onClick = { onSelect(DrawerChipSelection.All) },
        )
        if (hasNewApps) {
            CategoryChip(
                label = stringResource(R.string.category_new),
                isSelected = selection == DrawerChipSelection.New,
                onClick = { onSelect(DrawerChipSelection.New) },
            )
        }
        categories.forEach { category ->
            CategoryChip(
                label = category.name,
                isSelected = (selection as? DrawerChipSelection.Category)?.id == category.id,
                onClick = { onSelect(DrawerChipSelection.Category(category.id)) },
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
private fun DrawerKeyboardButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(R.string.open_keyboard)
    Box(
        modifier = modifier
            .size(StillTokens.MinimumTouchTarget)
            .systemGestureExclusion()
            .background(Void)
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = description
            },
        contentAlignment = Alignment.Center,
    ) {
        KeyboardGlyph(iconSize = 24.dp)
    }
}

@Composable
private fun DrawerRail(
    buckets: List<DrawerBucket>,
    onJump: (Int) -> Unit,
    reserveBottomForButton: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val letterSize = with(density) { 11.dp.toSp() }
    val letterLineHeight = with(density) { 14.dp.toSp() }
    val previewSize = with(density) { 26.dp.toSp() }
    val previewLineHeight = with(density) { 30.dp.toSp() }
    val hashDescription = stringResource(R.string.drawer_index_hash)
    var activeIndex by remember(buckets) { mutableStateOf<Int?>(null) }
    val latestBuckets by rememberUpdatedState(buckets)
    val latestOnJump by rememberUpdatedState(onJump)
    val bottomPadding = if (reserveBottomForButton) 76.dp else 16.dp
    BoxWithConstraints(
        modifier = modifier
            .systemGestureExclusion()
            .padding(top = 4.dp, bottom = bottomPadding)
            .pointerInput(Unit) {
                fun jumpTo(y: Float) {
                    val current = latestBuckets
                    if (current.isEmpty()) return
                    val maxLabels = (size.height / density.density / 16f).toInt().coerceAtLeast(1)
                    val shown = DrawerIndexLogic.railSlots(current.size, maxLabels)
                    val index = DrawerIndexLogic.bucketIndexAt(
                        y = y,
                        height = size.height.toFloat(),
                        count = current.size,
                        shownIndices = shown,
                    )
                    if (activeIndex != index) {
                        activeIndex = index
                        latestOnJump(current[index].firstIndex)
                    }
                }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    jumpTo(down.position.y)
                    try {
                        drag(down.id) { change ->
                            change.consume()
                            jumpTo(change.position.y)
                        }
                    } finally {
                        activeIndex = null
                    }
                }
            },
    ) {
        val usableHeight = maxHeight
        val count = buckets.size
        val maxLabels = (usableHeight / 16.dp).toInt().coerceAtLeast(1)
        val shownIndices = DrawerIndexLogic.railSlots(count, maxLabels)
        val slotCount = shownIndices.size
        val labelHeight = 14.dp
        val labelSpan = (usableHeight - labelHeight).coerceAtLeast(0.dp)
        val active = activeIndex
        val activeLabel = active?.let { buckets.getOrNull(it)?.label }
        val activeDescription = when {
            activeLabel == null -> null
            activeLabel == "#" -> hashDescription
            else -> activeLabel
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics {
                    if (activeDescription != null) stateDescription = activeDescription
                },
        ) {
            buckets.forEachIndexed { index, bucket ->
                val shownSlot = shownIndices.indexOf(index)
                val fraction = if (shownSlot >= 0) {
                    if (slotCount <= 1) 0f else shownSlot.toFloat() / (slotCount - 1)
                } else {
                    DrawerIndexLogic.slotFractionForBucket(index, shownIndices)
                }
                val y = labelSpan * fraction
                val label = bucket.label
                val description = if (label == "#") {
                    hashDescription
                } else {
                    stringResource(R.string.drawer_index_jump, label)
                }
                val isShown = shownSlot >= 0
                Text(
                    text = label,
                    color = when {
                        !isShown -> Color.Transparent
                        index == active -> Ink
                        else -> Ink.copy(alpha = 0.45f)
                    },
                    fontSize = letterSize,
                    lineHeight = letterLineHeight,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier
                        .offset(y = y)
                        .width(48.dp)
                        .semantics {
                            role = Role.Button
                            contentDescription = description
                            onClick {
                                latestOnJump(bucket.firstIndex)
                                true
                            }
                        },
                )
            }
            if (active != null && active in buckets.indices) {
                val label = buckets[active].label
                val fraction = DrawerIndexLogic.slotFractionForBucket(active, shownIndices)
                val center = labelHeight / 2 + labelSpan * fraction
                val badgeSize = 48.dp
                val top = (center - badgeSize / 2).coerceIn(
                    0.dp,
                    (usableHeight - badgeSize).coerceAtLeast(0.dp),
                )
                Box(
                    modifier = Modifier
                        .offset(y = top)
                        .size(badgeSize)
                        .clip(CircleShape)
                        .background(OrionContainer)
                        .clearAndSetSemantics {},
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        color = Ink,
                        fontSize = previewSize,
                        lineHeight = previewLineHeight,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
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
