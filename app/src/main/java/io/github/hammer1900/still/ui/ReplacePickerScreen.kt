// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.appMatchesSearch

@Composable
fun ReplacePickerScreen(controller: LauncherController) {
    BackHandler { controller.closeReplacePicker() }
    val target = controller.replaceTarget
    if (target == null) {
        LaunchedEffect(Unit) { controller.closeReplacePicker() }
        return
    }
    var query by remember { mutableStateOf("") }
    val filtered = controller.replaceCandidates.filter { appMatchesSearch(it, query) }
    val title = when (target) {
        is ReplaceTarget.HomeApp -> stringResource(R.string.replace_app)
        is ReplaceTarget.Shortcut -> stringResource(R.string.replace_shortcut)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = title,
            onBack = { controller.closeReplacePicker() },
        )
        Text(
            text = stringResource(R.string.replace_picker_helper, target.label),
            color = Muted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(10.dp))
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
        SettingsDivider()
        Spacer(Modifier.height(8.dp))
        if (filtered.isEmpty()) {
            Text(
                text = stringResource(R.string.no_apps),
                color = Muted,
                fontSize = 17.sp,
                modifier = Modifier.padding(vertical = 20.dp),
            )
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filtered, key = { it.component }) { app ->
                    Text(
                        text = app.label,
                        color = Ink,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .quietClickable { controller.replaceWith(app.component) }
                            .semantics { role = Role.Button }
                            .padding(vertical = 14.dp),
                    )
                }
            }
        }
    }
}
