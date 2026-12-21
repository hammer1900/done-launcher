// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.system.WallpaperApplyResult
import kotlinx.coroutines.launch

private enum class WallpaperChoice { BLACK, PICK }

@Composable
fun WallpaperScreen(
    controller: LauncherController,
    firstRun: Boolean,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    BackHandler {
        if (firstRun) controller.finishWallpaperFirstRun() else controller.finishWallpaperSettings()
    }

    var pendingChoice by remember { mutableStateOf<WallpaperChoice?>(null) }
    var busy by remember { mutableStateOf(false) }

    val updatedMessage = stringResource(R.string.wallpaper_updated)
    val pickerFailedMessage = stringResource(R.string.wallpaper_picker_open_failed)
    val failedMessage = stringResource(R.string.wallpaper_failed)
    val partialMessage = stringResource(R.string.wallpaper_partial)

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    val handleResult: (WallpaperApplyResult) -> Unit = { result ->
        busy = false
        when (result) {
            WallpaperApplyResult.Success -> {
                toast(updatedMessage)
                if (firstRun) controller.finishWallpaperFirstRun()
            }
            WallpaperApplyResult.PartialLockFailed -> {
                toast(partialMessage)
                if (firstRun) controller.finishWallpaperFirstRun()
            }
            WallpaperApplyResult.Failed -> {
                toast(failedMessage)
            }
        }
    }

    val applyUri: (Uri) -> Unit = { uri ->
        busy = true
        scope.launch {
            val result = controller.applyWallpaperFromUri(uri)
            handleResult(result)
        }
    }

    val pickVisualMedia = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) applyUri(uri) }

    val openDocument = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri -> if (uri != null) applyUri(uri) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .statusBarsPadding().displayCutoutPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        ScreenHeader(
            title = stringResource(R.string.wallpaper),
            onBack = {
                if (firstRun) controller.finishWallpaperFirstRun() else controller.finishWallpaperSettings()
            },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.wallpaper_intro),
            color = Muted,
            fontSize = 15.sp,
            lineHeight = 21.sp,
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.use_black),
            color = Ink,
            fontSize = 19.sp,
            modifier = Modifier
                .fillMaxWidth()
                .quietClickable(enabled = !busy) { pendingChoice = WallpaperChoice.BLACK }
                .semantics { role = Role.Button }
                .padding(vertical = 14.dp),
        )
        SettingsDivider()
        Text(
            text = stringResource(R.string.choose_wallpaper),
            color = Ink,
            fontSize = 19.sp,
            modifier = Modifier
                .fillMaxWidth()
                .quietClickable(enabled = !busy) { pendingChoice = WallpaperChoice.PICK }
                .semantics { role = Role.Button }
                .padding(vertical = 14.dp),
        )
        SettingsDivider()
        if (firstRun) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.not_now),
                color = Muted,
                fontSize = 16.sp,
                modifier = Modifier
                    .quietClickable(enabled = !busy) { controller.finishWallpaperFirstRun() }
                    .semantics { role = Role.Button }
                    .padding(vertical = 12.dp),
            )
        }
    }

    pendingChoice?.let { choice ->
        ConfirmDialog(
            title = stringResource(R.string.replace_wallpaper_title),
            body = stringResource(R.string.replace_wallpaper_body),
            confirmLabel = stringResource(R.string.replace_wallpaper),
            hideStatusBar = controller.hideStatusBar,
            onConfirm = {
                pendingChoice = null
                if (choice == WallpaperChoice.BLACK) {
                    busy = true
                    scope.launch {
                        val result = controller.applyBlackWallpaper()
                        handleResult(result)
                    }
                } else {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            pickVisualMedia.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        } else {
                            openDocument.launch(arrayOf("image/*"))
                        }
                    } catch (_: Exception) {
                        toast(pickerFailedMessage)
                    }
                }
            },
            onDismiss = { pendingChoice = null },
        )
    }
}
