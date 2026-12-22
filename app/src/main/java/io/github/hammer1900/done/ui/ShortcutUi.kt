// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.ResolvedShortcut
import io.github.hammer1900.done.data.ShortcutKind

@Composable
fun shortcutDisplayLabel(shortcut: ResolvedShortcut): String {
    shortcut.label?.let { return it }
    return when (shortcut.kind) {
        ShortcutKind.CAMERA -> stringResource(R.string.shortcut_camera)
        ShortcutKind.SETTINGS -> stringResource(R.string.shortcut_settings)
        ShortcutKind.PHONE -> stringResource(R.string.shortcut_phone)
        ShortcutKind.APP -> ""
    }
}
