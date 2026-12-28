// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.CategoryView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppActionCardDialog(
    appLabel: String,
    originalName: String,
    hasCustomName: Boolean,
    hideStatusBar: Boolean,
    onSaveName: (String) -> Unit,
    onResetName: () -> Unit,
    onHide: () -> Unit,
    onChangeCategory: () -> Unit,
    onUninstall: () -> Unit,
    isOnHome: Boolean,
    homeFull: Boolean,
    onAddToHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    var renaming by remember { mutableStateOf(false) }
    FloatingCardDialog(
        onDismiss = onDismiss,
        hideStatusBar = hideStatusBar,
        imeAware = renaming,
    ) { dismiss, dismissThen ->
        if (renaming) {
            InlineRenameContent(
                appLabel = appLabel,
                originalName = originalName,
                hasCustomName = hasCustomName,
                onCancel = { renaming = false },
                onSave = { trimmed ->
                    onSaveName(trimmed)
                    dismiss()
                },
                onReset = {
                    onResetName()
                    dismiss()
                },
            )
        } else {
            val renameDescription = stringResource(R.string.rename)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = appLabel,
                    color = Ink,
                    fontSize = 20.sp,
                    lineHeight = 26.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(StillTokens.MinimumTouchTarget)
                        .clip(CircleShape)
                        .background(TonalButton)
                        .quietClickable {
                            renaming = true
                        }
                        .semantics {
                            role = Role.Button
                            contentDescription = renameDescription
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    PencilGlyph(iconSize = 20.dp)
                }
            }
            Spacer(Modifier.height(8.dp))
            if (isOnHome) {
                FloatingCardActionRow(
                    label = stringResource(R.string.on_home),
                    onClick = {},
                    muted = true,
                    enabled = false,
                    contentDescription = stringResource(R.string.on_home_desc, appLabel),
                )
            } else {
                FloatingCardActionRow(
                    label = stringResource(R.string.add_to_home),
                    onClick = { dismissThen(onAddToHome) },
                    enabled = !homeFull,
                )
                if (homeFull) {
                    Text(
                        text = stringResource(R.string.home_full_helper),
                        color = Muted,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
            }
            FloatingCardActionRow(
                label = stringResource(R.string.hide_app),
                onClick = { dismissThen(onHide) },
            )
            FloatingCardActionRow(
                label = stringResource(R.string.change_category),
                onClick = { dismissThen(onChangeCategory) },
            )
            FloatingCardActionRow(
                label = stringResource(R.string.uninstall),
                onClick = { dismissThen(onUninstall) },
            )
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
private fun InlineRenameContent(
    appLabel: String,
    originalName: String,
    hasCustomName: Boolean,
    onCancel: () -> Unit,
    onSave: (String) -> Unit,
    onReset: () -> Unit,
) {
    var value by remember(appLabel) { mutableStateOf(appLabel) }
    var error by remember { mutableStateOf<String?>(null) }
    val lengthError = stringResource(R.string.rename_length_error)
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    LaunchedEffect(Unit) {
        delay(220L)
        focusRequester.requestFocus()
        delay(80L)
        keyboard?.show()
    }

    val label = stringResource(R.string.rename_app_name).uppercase()
    Text(
        text = label,
        color = Muted,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp,
    )
    Spacer(Modifier.height(10.dp))
    BasicTextField(
        value = value,
        onValueChange = {
            value = it
            error = null
        },
        singleLine = true,
        textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 18.sp, lineHeight = 24.sp),
        cursorBrush = SolidColor(Ink),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .clip(RoundedCornerShape(StillShapes.Field))
            .background(LiftedRow)
            .border(1.dp, FieldOutline, RoundedCornerShape(StillShapes.Field))
            .padding(horizontal = 16.dp, vertical = 14.dp),
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = stringResource(R.string.rename_helper),
        color = Muted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = stringResource(R.string.original_name_hint, originalName),
        color = Muted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    if (error != null) {
        Spacer(Modifier.height(6.dp))
        Text(text = error ?: "", color = Ink, fontSize = 13.sp, lineHeight = 18.sp)
    }
    Spacer(Modifier.height(16.dp))
    val largeFont = LocalDensity.current.fontScale >= 1.5f
    if (hasCustomName && largeFont) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FloatingCardTextAction(
                label = stringResource(R.string.reset_name),
                color = Muted,
                onClick = onReset,
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Spacer(Modifier.weight(1f))
            FloatingCardTextAction(
                label = stringResource(R.string.cancel),
                color = Muted,
                onClick = {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    onCancel()
                },
            )
            Spacer(Modifier.width(8.dp))
            FloatingCardPrimaryPill(label = stringResource(R.string.save), onClick = {
                val trimmed = value.trim()
                if (trimmed.length > LauncherController.MAX_LABEL_LENGTH) {
                    error = lengthError
                } else {
                    onSave(trimmed)
                }
            })
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (hasCustomName) {
                FloatingCardTextAction(
                    label = stringResource(R.string.reset_name),
                    color = Muted,
                    onClick = onReset,
                )
            }
            Spacer(Modifier.weight(1f))
            FloatingCardTextAction(
                label = stringResource(R.string.cancel),
                color = Muted,
                onClick = {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    onCancel()
                },
            )
            Spacer(Modifier.width(8.dp))
            FloatingCardPrimaryPill(label = stringResource(R.string.save), onClick = {
                val trimmed = value.trim()
                if (trimmed.length > LauncherController.MAX_LABEL_LENGTH) {
                    error = lengthError
                } else {
                    onSave(trimmed)
                }
            })
        }
    }
}

@Composable
fun DrawerSettingsCardDialog(
    categoryView: CategoryView,
    categoryCount: Int,
    autoKeyboard: Boolean,
    alphabetIndex: Boolean,
    hideStatusBar: Boolean,
    onCategoryViewChange: (CategoryView) -> Unit,
    onEditCategories: () -> Unit,
    onAutoKeyboardChange: (Boolean) -> Unit,
    onAlphabetIndexChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    FloatingCardDialog(
        onDismiss = onDismiss,
        hideStatusBar = hideStatusBar,
        imeAware = false,
    ) { dismiss, dismissThen ->
        Text(
            text = stringResource(R.string.drawer),
            color = Ink,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.category_view),
            color = Ink,
            fontSize = 17.sp,
            lineHeight = 22.sp,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        ) {
            CategoryViewPill(
                label = stringResource(R.string.category_view_chips),
                selected = categoryView != CategoryView.NONE,
                modifier = Modifier.weight(1f),
                onClick = {
                    if (categoryView != CategoryView.CHIPS) onCategoryViewChange(CategoryView.CHIPS)
                    dismiss()
                },
            )
            CategoryViewPill(
                label = stringResource(R.string.category_view_none),
                selected = categoryView == CategoryView.NONE,
                modifier = Modifier.weight(1f),
                onClick = {
                    if (categoryView != CategoryView.NONE) onCategoryViewChange(CategoryView.NONE)
                    dismiss()
                },
            )
        }
        Spacer(Modifier.height(16.dp))
        val largeFont = LocalDensity.current.fontScale >= 1.5f
        val editCategoriesRow: @Composable () -> Unit = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = StillTokens.DialogActionMinHeight)
                    .quietClickable { dismissThen(onEditCategories) }
                    .semantics { role = Role.Button },
                contentAlignment = Alignment.CenterStart,
            ) {
                val editLabel = stringResource(R.string.edit_categories)
                val countLabel = androidx.compose.ui.res.pluralStringResource(
                    R.plurals.categories_count,
                    categoryCount,
                    categoryCount,
                )
                if (largeFont) {
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(
                            text = editLabel,
                            color = Ink,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = countLabel,
                            color = Muted,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = editLabel,
                            color = Ink,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = countLabel,
                            color = Muted,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                        )
                    }
                }
            }
        }
        editCategoriesRow()
        Spacer(Modifier.height(4.dp))
        val autoKeyboardDescription = stringResource(R.string.auto_keyboard)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = autoKeyboard,
                    role = Role.Switch,
                    onValueChange = onAutoKeyboardChange,
                )
                .semantics { contentDescription = autoKeyboardDescription }
                .padding(vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.auto_keyboard),
                    color = Ink,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                StillPillSwitch(
                    checked = autoKeyboard,
                    animationLabel = "drawer-auto-keyboard-switch",
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.auto_keyboard_explanation),
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
        val alphabetIndexDescription = stringResource(R.string.alphabet_index)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = alphabetIndex,
                    role = Role.Switch,
                    onValueChange = onAlphabetIndexChange,
                )
                .semantics { contentDescription = alphabetIndexDescription }
                .padding(vertical = 8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.alphabet_index),
                    color = Ink,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                StillPillSwitch(
                    checked = alphabetIndex,
                    animationLabel = "drawer-alphabet-index-switch",
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = stringResource(R.string.alphabet_index_explanation),
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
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

@Composable
private fun CategoryViewPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .heightIn(min = StillTokens.MinimumTouchTarget)
            .clip(RoundedCornerShape(50))
            .background(if (selected) Ink else TonalButton)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .semantics {
                role = Role.Button
                this.selected = selected
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) Void else Muted,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
    }
}
