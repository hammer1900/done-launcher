// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R

@Composable
fun SettingsHubScreen(controller: LauncherController) {
    BackHandler { controller.closeHub() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.hub_title),
            onBack = { controller.closeHub() },
        )
        Text(
            text = stringResource(R.string.shortcut_settings_title),
            color = Ink,
            fontSize = 20.sp,
            modifier = Modifier
                .fillMaxWidth()
                .quietClickable { controller.openShortcutSettings() }
                .semantics { role = Role.Button }
                .padding(vertical = 20.dp),
        )
        SettingsDivider()
        Text(
            text = stringResource(R.string.launcher_settings),
            color = Ink,
            fontSize = 20.sp,
            modifier = Modifier
                .fillMaxWidth()
                .quietClickable { controller.openLauncherSettings(fromHub = true) }
                .semantics { role = Role.Button }
                .padding(vertical = 20.dp),
        )
        SettingsDivider()
    }
}
