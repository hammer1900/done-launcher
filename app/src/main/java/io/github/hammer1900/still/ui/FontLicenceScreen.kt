// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun FontLicenceScreen(controller: LauncherController) {
    BackHandler { controller.closeFontLicence() }
    val context = LocalContext.current
    var licence by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        licence = withContext(Dispatchers.IO) {
            try {
                context.assets.open("licenses/Poppins-OFL.txt").bufferedReader().use { it.readText() }
            } catch (_: Exception) {
                ""
            }
        }
    }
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
            title = stringResource(R.string.read_font_licence),
            onBack = { controller.closeFontLicence() },
        )
        Text(
            text = licence,
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            modifier = Modifier.padding(bottom = 24.dp),
        )
    }
}
