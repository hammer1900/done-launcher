// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.ResolvedShortcut
import io.github.hammer1900.still.data.ShortcutIcon

/** Single token -> drawable/label table for the closed shortcut icon picker set. */
@StringRes
fun ShortcutIcon.labelRes(): Int = when (this) {
    ShortcutIcon.CAMERA -> R.string.icon_camera
    ShortcutIcon.PHONE -> R.string.icon_phone
    ShortcutIcon.MESSAGES -> R.string.icon_messages
    ShortcutIcon.BROWSER -> R.string.icon_browser
    ShortcutIcon.MUSIC -> R.string.icon_music
    ShortcutIcon.IMAGE -> R.string.icon_image
    ShortcutIcon.VIDEO -> R.string.icon_video
    ShortcutIcon.GAMES -> R.string.icon_games
    ShortcutIcon.CALENDAR -> R.string.icon_calendar
    ShortcutIcon.CLOCK -> R.string.icon_clock
    ShortcutIcon.WEATHER -> R.string.icon_weather
    ShortcutIcon.MAPS -> R.string.icon_maps
    ShortcutIcon.MAIL -> R.string.icon_mail
    ShortcutIcon.NOTES -> R.string.icon_notes
    ShortcutIcon.FILES -> R.string.icon_files
    ShortcutIcon.SETTINGS -> R.string.icon_settings
}

@DrawableRes
fun ShortcutIcon.drawableRes(): Int = when (this) {
    ShortcutIcon.CAMERA -> R.drawable.ic_icon_camera
    ShortcutIcon.PHONE -> R.drawable.ic_icon_phone
    ShortcutIcon.MESSAGES -> R.drawable.ic_icon_messages
    ShortcutIcon.BROWSER -> R.drawable.ic_icon_browser
    ShortcutIcon.MUSIC -> R.drawable.ic_icon_music
    ShortcutIcon.IMAGE -> R.drawable.ic_icon_image
    ShortcutIcon.VIDEO -> R.drawable.ic_icon_video
    ShortcutIcon.GAMES -> R.drawable.ic_icon_games
    ShortcutIcon.CALENDAR -> R.drawable.ic_icon_calendar
    ShortcutIcon.CLOCK -> R.drawable.ic_icon_clock
    ShortcutIcon.WEATHER -> R.drawable.ic_icon_weather
    ShortcutIcon.MAPS -> R.drawable.ic_icon_maps
    ShortcutIcon.MAIL -> R.drawable.ic_icon_mail
    ShortcutIcon.NOTES -> R.drawable.ic_icon_notes
    ShortcutIcon.FILES -> R.drawable.ic_icon_files
    ShortcutIcon.SETTINGS -> R.drawable.ic_icon_settings
}

@DrawableRes
fun defaultShortcutIconDrawableRes(): Int = R.drawable.ic_icon_default

@StringRes
fun defaultShortcutIconLabelRes(): Int = R.string.icon_default

/** Resolved shortcut icon: a valid override wins; unknown/blank/absent uses kind's glyph. */
@Composable
fun ShortcutGlyph(
    shortcut: ResolvedShortcut,
    modifier: Modifier = Modifier,
    iconSize: Dp = 26.dp,
) {
    val icon = ShortcutIcon.fromToken(shortcut.icon)
    if (icon != null) {
        Icon(
            painter = painterResource(icon.drawableRes()),
            contentDescription = null,
            tint = Ink,
            modifier = modifier.size(iconSize),
        )
    } else {
        ShortcutGlyph(kind = shortcut.kind, modifier = modifier, iconSize = iconSize)
    }
}
