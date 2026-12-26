// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.pluralStringResource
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
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.AppCategoryDef
import io.github.hammer1900.done.data.CategoryIds
import io.github.hammer1900.done.data.CategoryNameError
import io.github.hammer1900.done.data.appMatchesSearch
import io.github.hammer1900.done.data.validateCategoryName
import kotlinx.coroutines.delay

private enum class CategoryAppsTab { IN_CATEGORY, ALL_APPS }

@Composable
fun CategoriesScreen(controller: LauncherController) {
    BackHandler { controller.closeCategories() }
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    val backDescription = stringResource(R.string.back)
    val title = stringResource(R.string.categories_title)
    val reorderState = rememberReorderState()
    val scrollState = rememberScrollState()
    val categories = controller.categories
    val movableCount = categories.count { it.id != CategoryIds.OTHER }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .reorderViewport(reorderState)
            .verticalScroll(scrollState)
            .padding(horizontal = 24.dp),
    ) {
        if (largeFont) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(StillTokens.MinimumTouchTarget)
                        .quietClickable { controller.closeCategories() }
                        .semantics {
                            role = Role.Button
                            contentDescription = backDescription
                        },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BackGlyph(iconSize = 24.dp)
                }
                Spacer(Modifier.weight(1f))
                NewCategoryButton(onClick = { controller.openNewCategoryDraft() })
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = title,
                color = Ink,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Normal,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(StillTokens.MinimumTouchTarget)
                        .quietClickable { controller.closeCategories() }
                        .semantics {
                            role = Role.Button
                            contentDescription = backDescription
                        },
                    contentAlignment = Alignment.CenterStart,
                ) {
                    BackGlyph(iconSize = 24.dp)
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    color = Ink,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )
                NewCategoryButton(onClick = { controller.openNewCategoryDraft() })
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.categories_helper),
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(16.dp))
        categories.forEachIndexed { index, category ->
            key(category.id) {
                val isOther = category.id == CategoryIds.OTHER
                var rowHeightPx by remember { mutableIntStateOf(0) }
                val dragging = reorderState.isDragging(category.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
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
                    CategoryListContent(
                        category = category,
                        count = controller.categoryAppCount(category.id),
                        onClick = { controller.openCategoryApps(category.id) },
                        modifier = Modifier.weight(1f),
                    )
                    if (!isOther) {
                        ReorderGrip(
                            state = reorderState,
                            itemKey = category.id,
                            label = category.name,
                            index = index,
                            itemCount = movableCount,
                            itemHeightPx = rowHeightPx,
                            onMove = { from, to ->
                                val updated = categories.toMutableList()
                                if (from in updated.indices && to in updated.indices) {
                                    val moved = updated.removeAt(from)
                                    updated.add(to, moved)
                                    controller.reorderCategories(updated.map { it.id })
                                }
                            },
                            scrollBy = { delta -> scrollState.scrollBy(delta) },
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .quietClickable { controller.openNewCategoryDraft() }
                .semantics { role = Role.Button },
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = stringResource(R.string.new_category_row),
                color = Ink,
                fontSize = 20.sp,
                lineHeight = 26.sp,
            )
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun CategoryListContent(
    category: AppCategoryDef,
    count: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val countText = pluralStringResource(R.plurals.category_apps_count, count, count)
    val subtitle = if (category.id == CategoryIds.OTHER) {
        stringResource(R.string.category_other_count, countText)
    } else {
        countText
    }
    Column(
        modifier = modifier
            .quietClickable { onClick() }
            .semantics { role = Role.Button }
            .padding(vertical = 12.dp),
    ) {
        Text(
            text = category.name,
            color = Ink,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 18.sp,
        )
    }
}

@Composable
private fun NewCategoryButton(onClick: () -> Unit) {
    val newCategoryDescription = stringResource(R.string.new_category)
    Box(
        modifier = Modifier
            .size(StillTokens.MinimumTouchTarget)
            .clip(CircleShape)
            .background(TonalButton)
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = newCategoryDescription
            },
        contentAlignment = Alignment.Center,
    ) {
        PlusGlyph(iconSize = 20.dp)
    }
}

@Composable
fun CategoryAppsScreen(controller: LauncherController) {
    val categoryId = controller.editedCategoryId
    if (categoryId == null) {
        LaunchedEffect(Unit) { controller.closeCategoryApps() }
        return
    }
    val pending = controller.editedCategoryPending
    val category = controller.categoryById(categoryId)
    if (!pending && category == null) {
        LaunchedEffect(Unit) { controller.closeCategoryApps() }
        return
    }
    val isOther = categoryId == CategoryIds.OTHER
    var renaming by remember(categoryId) { mutableStateOf(pending) }
    var draft by remember(categoryId) { mutableStateOf(category?.name.orEmpty()) }
    var error by remember(categoryId) { mutableStateOf<CategoryNameError?>(null) }
    var query by remember(categoryId) { mutableStateOf("") }
    var deleteConfirm by remember { mutableStateOf(false) }
    val appCount = if (pending) 0 else controller.categoryAppCount(categoryId)
    var tab by remember(categoryId) {
        mutableStateOf(if (appCount > 0) CategoryAppsTab.IN_CATEGORY else CategoryAppsTab.ALL_APPS)
    }
    LaunchedEffect(appCount) {
        if (appCount == 0 && tab == CategoryAppsTab.IN_CATEGORY) {
            tab = CategoryAppsTab.ALL_APPS
        }
    }
    val fieldFocus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val reorderState = rememberReorderState()
    val memberScrollState = rememberScrollState()

    val searching = query.isNotEmpty()
    val allApps = controller.launcherApps.filter { appMatchesSearch(it, query) }
    val members = if (pending) emptyList() else controller.orderedCategoryApps(categoryId)
    val filteredMembers = members.filter { appMatchesSearch(it, query) }

    val handleBack: () -> Unit = {
        if (renaming) {
            if (pending) {
                controller.closeCategoryApps()
            } else {
                renaming = false
                error = null
                draft = category?.name.orEmpty()
            }
        } else {
            controller.closeCategoryApps()
        }
    }
    BackHandler { handleBack() }

    LaunchedEffect(renaming) {
        if (renaming) {
            delay(60L)
            fieldFocus.requestFocus()
            keyboard?.show()
        }
    }

    fun saveRename() {
        val result = validateCategoryName(
            draft,
            controller.categories,
            ignoreId = if (pending) null else categoryId,
        )
        if (result != null) {
            error = result
            return
        }
        if (pending) {
            val added = controller.addCategory(categoryId, draft)
            if (added != null) {
                error = added
            } else {
                error = null
                draft = draft.trim()
                renaming = false
            }
        } else {
            val renamed = controller.renameCategory(categoryId, draft)
            if (renamed != null) {
                error = renamed
            } else {
                error = null
                draft = draft.trim()
                renaming = false
            }
        }
    }

    val errorText = when (error) {
        CategoryNameError.BLANK -> stringResource(R.string.category_name_blank_error)
        CategoryNameError.TOO_LONG -> stringResource(R.string.category_name_length_error)
        CategoryNameError.RESERVED -> stringResource(R.string.category_name_reserved_error)
        CategoryNameError.DUPLICATE -> stringResource(R.string.category_name_duplicate_error)
        null -> null
    }
    val title = category?.name ?: controller.categoryNameFor(categoryId)
    val backDescription = stringResource(R.string.back)
    val renameDescription = stringResource(R.string.rename_category)
    val largeFont = LocalDensity.current.fontScale >= 1.5f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        if (largeFont) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(description = backDescription, onClick = handleBack)
                Spacer(Modifier.weight(1f))
                if (!renaming && !isOther) {
                    RenameCategoryButton(onClick = {
                        draft = title
                        error = null
                        renaming = true
                    }, description = renameDescription)
                }
            }
            Spacer(Modifier.height(4.dp))
            if (renaming) {
                CategoryNameField(
                    value = draft,
                    onValueChange = {
                        draft = it
                        error = null
                    },
                    focusRequester = fieldFocus,
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    text = title,
                    color = Ink,
                    fontSize = 30.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Normal,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(description = backDescription, onClick = handleBack)
                Spacer(Modifier.width(6.dp))
                if (renaming) {
                    CategoryNameField(
                        value = draft,
                        onValueChange = {
                            draft = it
                            error = null
                        },
                        focusRequester = fieldFocus,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Text(
                        text = title,
                        color = Ink,
                        fontSize = 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Normal,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!isOther) {
                        RenameCategoryButton(onClick = {
                            draft = title
                            error = null
                            renaming = true
                        }, description = renameDescription)
                    }
                }
            }
        }
        if (renaming) {
            val deleteAction: (@Composable () -> Unit) = {
                if (!pending && !isOther) {
                    CategoryHeaderAction(
                        label = stringResource(R.string.delete),
                        color = Muted,
                        onClick = {
                            if (controller.categoryAppCount(categoryId) == 0) {
                                controller.deleteCategory(categoryId)
                                controller.closeCategoryApps()
                            } else {
                                deleteConfirm = true
                            }
                        },
                    )
                }
            }
            val cancelAction: (@Composable () -> Unit) = {
                CategoryHeaderAction(
                    label = stringResource(R.string.cancel),
                    color = Muted,
                    onClick = handleBack,
                )
            }
            val saveAction: (@Composable () -> Unit) = {
                CategorySavePill(onClick = { saveRename() })
            }
            if (largeFont) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    deleteAction()
                    Spacer(Modifier.weight(1f))
                    cancelAction()
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    saveAction()
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    deleteAction()
                    Spacer(Modifier.weight(1f))
                    cancelAction()
                    Spacer(Modifier.width(8.dp))
                    saveAction()
                }
            }
            if (errorText != null) {
                Text(
                    text = errorText,
                    color = Ink,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (isOther) {
                stringResource(
                    R.string.category_other_count,
                    pluralStringResource(R.plurals.category_apps_count, appCount, appCount),
                )
            } else {
                pluralStringResource(
                    R.plurals.category_apps_count_tap,
                    appCount,
                    appCount,
                )
            },
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 18.sp,
        )
        if (!renaming) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = stringResource(
                    if (isOther) R.string.category_other_helper else R.string.category_removal_helper,
                ),
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .alpha(if (renaming) 0.35f else 1f),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CategoryAppsTabPill(
                    label = stringResource(R.string.category_apps_tab_in, title, appCount),
                    selected = tab == CategoryAppsTab.IN_CATEGORY,
                    enabled = !renaming && appCount > 0,
                    modifier = Modifier.weight(1f),
                    onClick = { tab = CategoryAppsTab.IN_CATEGORY },
                )
                CategoryAppsTabPill(
                    label = stringResource(R.string.category_apps_tab_all, controller.launcherApps.size),
                    selected = tab == CategoryAppsTab.ALL_APPS,
                    enabled = !renaming,
                    modifier = Modifier.weight(1f),
                    onClick = { tab = CategoryAppsTab.ALL_APPS },
                )
            }
            Spacer(Modifier.height(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                enabled = !renaming,
                textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 20.sp),
                cursorBrush = SolidColor(Ink),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                decorationBox = { inner ->
                    Box {
                        if (query.isEmpty()) {
                            Text(
                                text = stringResource(R.string.drawer_search_placeholder),
                                color = Muted,
                                fontSize = 20.sp,
                            )
                        }
                        inner()
                    }
                },
            )
            Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
            Spacer(Modifier.height(8.dp))
            if (tab == CategoryAppsTab.IN_CATEGORY) {
                if (filteredMembers.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_apps),
                        color = Muted,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .reorderViewport(reorderState)
                            .verticalScroll(memberScrollState),
                    ) {
                        filteredMembers.forEachIndexed { index, app ->
                            key(app.component) {
                                var rowHeightPx by remember { mutableIntStateOf(0) }
                                val dragging = reorderState.isDragging(app.component)
                                val rowModifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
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
                                if (isOther) {
                                    Row(
                                        modifier = rowModifier,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = app.label,
                                            color = Ink,
                                            fontSize = 18.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f).padding(vertical = 10.dp),
                                        )
                                        if (!searching && !renaming) {
                                            ReorderGrip(
                                                state = reorderState,
                                                itemKey = app.component,
                                                label = app.label,
                                                index = index,
                                                itemCount = filteredMembers.size,
                                                itemHeightPx = rowHeightPx,
                                                onMove = { from, to ->
                                                    val updated = filteredMembers.toMutableList()
                                                    if (from in updated.indices && to in updated.indices) {
                                                        val moved = updated.removeAt(from)
                                                        updated.add(to, moved)
                                                        controller.reorderCategoryApps(
                                                            categoryId,
                                                            updated.map { it.component },
                                                        )
                                                    }
                                                },
                                                scrollBy = { delta -> memberScrollState.scrollBy(delta) },
                                            )
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = rowModifier,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .quietClickable(enabled = !renaming) {
                                                    controller.toggleCategoryMembership(app.component, categoryId)
                                                }
                                                .semantics { role = Role.Button }
                                                .padding(vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            StillCheckbox(checked = true)
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                text = app.label,
                                                color = Ink,
                                                fontSize = 18.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (!searching && !renaming) {
                                            ReorderGrip(
                                                state = reorderState,
                                                itemKey = app.component,
                                                label = app.label,
                                                index = index,
                                                itemCount = filteredMembers.size,
                                                itemHeightPx = rowHeightPx,
                                                onMove = { from, to ->
                                                    val updated = filteredMembers.toMutableList()
                                                    if (from in updated.indices && to in updated.indices) {
                                                        val moved = updated.removeAt(from)
                                                        updated.add(to, moved)
                                                        controller.reorderCategoryApps(
                                                            categoryId,
                                                            updated.map { it.component },
                                                        )
                                                    }
                                                },
                                                scrollBy = { delta -> memberScrollState.scrollBy(delta) },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (allApps.isEmpty()) {
                    Text(
                        text = stringResource(R.string.no_apps),
                        color = Muted,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(allApps, key = { it.component }) { app ->
                            val member = controller.categoryIdFor(app.component) == categoryId
                            val currentName = controller.categoryNameFor(
                                controller.categoryIdFor(app.component),
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .quietClickable(enabled = !renaming) {
                                        controller.toggleCategoryMembership(app.component, categoryId)
                                    }
                                    .semantics { role = Role.Button }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StillCheckbox(checked = member)
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    color = Ink,
                                    fontSize = 18.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                if (!member) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = currentName,
                                        color = Muted,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (deleteConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.delete_category_title, title),
            body = stringResource(R.string.delete_category_body, title),
            confirmLabel = stringResource(R.string.delete),
            hideStatusBar = controller.hideStatusBar,
            onConfirm = {
                deleteConfirm = false
                controller.deleteCategory(categoryId)
                controller.closeCategoryApps()
            },
            onDismiss = { deleteConfirm = false },
        )
    }
}

@Composable
private fun CategoryAppsTabPill(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(StillShapes.PillPercent))
            .background(if (selected) Ink else TonalButton)
            .quietClickable(enabled = enabled) { onClick() }
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Void else Muted,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun BackButton(
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(StillTokens.MinimumTouchTarget)
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = description
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        BackGlyph(iconSize = 24.dp)
    }
}

@Composable
private fun RenameCategoryButton(
    onClick: () -> Unit,
    description: String,
) {
    Box(
        modifier = Modifier
            .size(StillTokens.MinimumTouchTarget)
            .clip(CircleShape)
            .background(TonalButton)
            .quietClickable { onClick() }
            .semantics {
                role = Role.Button
                contentDescription = description
            },
        contentAlignment = Alignment.Center,
    ) {
        PencilGlyph(iconSize = 20.dp)
    }
}

@Composable
private fun CategoryNameField(
    value: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(
            color = Ink,
            fontSize = 22.sp,
            lineHeight = 28.sp,
        ),
        cursorBrush = SolidColor(Ink),
        modifier = modifier
            .focusRequester(focusRequester)
            .clip(RoundedCornerShape(StillShapes.Field))
            .background(LiftedRow)
            .border(1.dp, FieldOutline, RoundedCornerShape(StillShapes.Field))
            .padding(horizontal = 14.dp, vertical = 10.dp),
    )
}

@Composable
private fun CategorySavePill(onClick: () -> Unit) {
    FloatingCardPrimaryPill(
        label = stringResource(R.string.save),
        onClick = onClick,
    )
}

@Composable
private fun CategoryHeaderAction(
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .heightIn(min = StillTokens.MinimumTouchTarget)
            .quietClickable { onClick() }
            .semantics { role = Role.Button }
            .padding(horizontal = 8.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = color,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
    }
}
