// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.LauncherApp

@Composable
fun AppActionSheetDialog(
    appLabel: String,
    onRename: () -> Unit,
    onHide: () -> Unit,
    onChangeCategory: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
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
                    text = appLabel,
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
                Spacer(Modifier.height(8.dp))
                ActionRow(stringResource(R.string.rename), onRename)
                ActionRow(stringResource(R.string.hide_app), onHide)
                ActionRow(stringResource(R.string.change_category), onChangeCategory)
                ActionRow(stringResource(R.string.uninstall), onUninstall)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.cancel),
                    color = Muted,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .quietClickable { onDismiss() }
                        .semantics { role = Role.Button }
                        .padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun ActionRow(label: String, onClick: () -> Unit) {
    Text(
        text = label,
        color = Ink,
        fontSize = 17.sp,
        modifier = Modifier
            .fillMaxWidth()
            .quietClickable { onClick() }
            .semantics { role = Role.Button }
            .padding(vertical = 12.dp),
    )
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
