// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.LauncherApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AppActionSheetDialog(
    appLabel: String,
    onRename: () -> Unit,
    onHide: () -> Unit,
    onChangeCategory: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var visible by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    fun dismissThen(action: () -> Unit) {
        if (closing) return
        closing = true
        visible = false
        scope.launch {
            delay(StillMotion.ExitMs.toLong())
            action()
        }
    }

    val renameDescription = stringResource(R.string.rename)
    Dialog(
        onDismissRequest = { dismissThen(onDismiss) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(StillMotion.fast()) +
                scaleIn(StillMotion.standard(), initialScale = 0.94f),
            exit = fadeOut(StillMotion.exit()) +
                scaleOut(StillMotion.exit(), targetScale = 0.97f),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.72f))
                    .padding(horizontal = StillTokens.DialogOuterInset, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = maxHeight)
                        .background(Void)
                        .border(1.dp, Hairline)
                        .verticalScroll(rememberScrollState())
                        .padding(
                            start = StillTokens.DialogInnerInset,
                            end = StillTokens.DialogInnerInset,
                            top = 12.dp,
                            bottom = 8.dp,
                        ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = appLabel,
                            color = Ink,
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        val pencilInteraction = remember { MutableInteractionSource() }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(
                                    interactionSource = pencilInteraction,
                                    indication = LocalIndication.current,
                                    onClick = { dismissThen(onRename) },
                                )
                                .semantics {
                                    role = Role.Button
                                    contentDescription = renameDescription
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            PencilGlyph(iconSize = 22.dp)
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                    Spacer(Modifier.height(4.dp))
                    ActionRow(label = stringResource(R.string.hide_app), onClick = { dismissThen(onHide) })
                    ActionRow(label = stringResource(R.string.change_category), onClick = { dismissThen(onChangeCategory) })
                    ActionRow(label = stringResource(R.string.uninstall), onClick = { dismissThen(onUninstall) })
                    Spacer(Modifier.height(6.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
                    Spacer(Modifier.height(2.dp))
                    ActionRow(
                        label = stringResource(R.string.cancel),
                        onClick = { dismissThen(onDismiss) },
                        muted = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionRow(
    label: String,
    onClick: () -> Unit,
    muted: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = StillTokens.DialogActionMinHeight)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .semantics { role = Role.Button }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = label,
            color = if (muted) Muted else Ink,
            fontSize = if (muted) 16.sp else 18.sp,
            lineHeight = if (muted) 22.sp else 24.sp,
        )
    }
}

@Composable
fun RenameAppDialog(
    app: LauncherApp,
    controller: LauncherController,
    onDismiss: () -> Unit,
) {
    val originalName = remember(app.component) {
        controller.originalLabelFor(app.component) ?: app.originalLabel ?: app.label
    }
    val hasCustom = controller.customLabelFor(app.component) != null
    var value by remember(app.component) { mutableStateOf(app.label) }
    var error by remember(app.component) { mutableStateOf<String?>(null) }
    val lengthError = stringResource(R.string.rename_length_error)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Void)
                    .border(1.dp, Hairline)
                    .padding(20.dp),
            ) {
                Text(
                    text = stringResource(R.string.rename_app),
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(12.dp))
                Text(text = stringResource(R.string.rename_app_name), color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                BasicTextField(
                    value = value,
                    onValueChange = {
                        value = it
                        error = null
                    },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 18.sp),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Hairline)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.rename_helper),
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.original_name_hint, originalName),
                    color = Muted,
                    fontSize = 13.sp,
                )
                if (error != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(text = error ?: "", color = Ink, fontSize = 13.sp)
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (hasCustom) {
                        Text(
                            text = stringResource(R.string.reset_name),
                            color = Muted,
                            fontSize = 15.sp,
                            modifier = Modifier
                                .quietClickable {
                                    controller.setCustomLabel(app.component, null)
                                    onDismiss()
                                }
                                .semantics { role = Role.Button }
                                .padding(vertical = 8.dp),
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = stringResource(R.string.cancel),
                        color = Muted,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .quietClickable { onDismiss() }
                            .semantics { role = Role.Button }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                    Text(
                        text = stringResource(R.string.save),
                        color = Ink,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .quietClickable {
                                val trimmed = value.trim()
                                if (trimmed.length > LauncherController.MAX_LABEL_LENGTH) {
                                    error = lengthError
                                } else {
                                    controller.setCustomLabel(app.component, trimmed)
                                    onDismiss()
                                }
                            }
                            .semantics { role = Role.Button }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
