// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Void = Color.Black
val Ink = Color.White
val Muted = Color.White.copy(alpha = 0.68f)
val Hairline = Color.White.copy(alpha = 0.18f)

/** 05 · Orion Settings surfaces (tonal separation on black, no hairlines). */
val OrionContainer = Color(0xFF111111)
val OrionSearch = Color(0xFF141414)

/** Shared shape-token surfaces (2026-12-21 consistency pass). */
val LiftedRow = Color(0xFF1E1E1E)
val TonalButton = Color(0x1AFFFFFF)
val FieldOutline = Color(0x2EFFFFFF)

@Composable
fun StillTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Ink,
            onPrimary = Void,
            background = Void,
            onBackground = Ink,
            surface = Void,
            onSurface = Ink,
        ),
        content = content,
    )
}
