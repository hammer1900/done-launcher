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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.hammer1900.still.R

@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            val backDescription = stringResource(R.string.back)
            Text(
                text = "←",
                color = Ink,
                fontSize = 24.sp,
                modifier = Modifier
                    .quietClickable { onBack() }
                    .semantics {
                        role = Role.Button
                        contentDescription = backDescription
                    }
                    .padding(end = 14.dp, top = 4.dp, bottom = 4.dp),
            )
        }
        Text(
            text = title,
            color = Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun SettingsSection(title: String) {
    Text(
        text = title,
        color = Ink,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(top = 18.dp, bottom = 4.dp),
    )
}

@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    explanation: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    secondary: String? = null,
    titleContentDescription: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .quietClickable { onClick() }
                        .semantics { role = Role.Button }
                } else {
                    Modifier
                },
            )
            .padding(vertical = 12.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Text(
                text = title,
                color = Ink,
                fontSize = 18.sp,
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (titleContentDescription != null) {
                            Modifier.semantics { contentDescription = titleContentDescription }
                        } else {
                            Modifier
                        },
                    ),
            )
            if (value != null) {
                Spacer(Modifier.padding(horizontal = 6.dp))
                Text(
                    text = value,
                    color = Muted,
                    fontSize = 15.sp,
                )
            }
        }
        if (explanation != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = explanation,
                color = Muted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
        if (secondary != null) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = secondary,
                color = Ink,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = actionLabel,
                color = Ink,
                fontSize = 15.sp,
                modifier = Modifier
                    .quietClickable { onAction() }
                    .semantics { role = Role.Button }
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
fun SettingsDivider() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Hairline))
}

data class ChoiceOption(
    val key: String,
    val label: String,
    val selected: Boolean,
    val description: String? = null,
)

@Composable
fun ChoiceDialog(
    title: String,
    options: List<ChoiceOption>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    helper: String? = null,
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
                Text(text = title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                if (helper != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(text = helper, color = Muted, fontSize = 13.sp, lineHeight = 18.sp)
                }
                Spacer(Modifier.height(8.dp))
                options.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .quietClickable { onSelect(option.key) }
                            .semantics {
                                role = Role.Button
                                option.description?.let { contentDescription = it }
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = option.label,
                            color = Ink,
                            fontSize = 17.sp,
                            modifier = Modifier.weight(1f),
                        )
                        if (option.selected) {
                            Text(text = "✓", color = Ink, fontSize = 15.sp)
                        }
                    }
                }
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
fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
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
                Text(text = title, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Text(text = body, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = Muted,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .quietClickable { onDismiss() }
                            .semantics { role = Role.Button }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                    Text(
                        text = confirmLabel,
                        color = Ink,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .quietClickable { onConfirm() }
                            .semantics { role = Role.Button }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
