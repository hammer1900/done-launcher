// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R

@Composable
fun HiddenAppsScreen(controller: LauncherController) {
    BackHandler { controller.closeHiddenApps() }
    val hidden = controller.hiddenApps
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.hidden_apps),
            onBack = { controller.closeHiddenApps() },
        )
        Text(
            text = stringResource(R.string.hidden_apps_explanation),
            color = Muted,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        )
        Spacer(Modifier.height(12.dp))
        if (hidden.isEmpty()) {
            Text(
                text = stringResource(R.string.hidden_apps_empty),
                color = Muted,
                fontSize = 17.sp,
                modifier = Modifier.padding(vertical = 20.dp),
            )
        } else {
            hidden.forEach { app ->
                val showDescription = stringResource(R.string.show_app_desc, app.label)
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = app.label,
                        color = Ink,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.show_app),
                        color = Ink,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .quietClickable { controller.restoreApp(app.component) }
                            .semantics {
                                role = Role.Button
                                contentDescription = showDescription
                            }
                            .padding(start = 12.dp, top = 6.dp, bottom = 6.dp),
                    )
                }
                SettingsDivider()
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
