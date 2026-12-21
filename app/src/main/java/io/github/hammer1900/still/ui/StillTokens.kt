// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Interim Still visual tokens for the polish pass (pending Atlas ownership).
 * Sizes are minimums; text-driven heights grow with the user's font scale.
 */
object StillTokens {
    val AppRowMinHeight = 56.dp
    val AppRowVerticalPadding = 12.dp
    val AppLabelSize = 22.sp
    val AppLabelLineHeight = 28.sp

    val ClockSize = 56.sp
    val ClockLineHeight = 58.sp
    val SecondaryLineSize = 18.sp
    val SecondaryLineHeight = 24.sp

    val DialogOuterInset = 24.dp
    val DialogInnerInset = 20.dp
    val DialogActionMinHeight = 56.dp
    val MinimumTouchTarget = 48.dp
}

object StillShapes {
    val Card = 28.dp
    val Group = 24.dp
    val Field = 16.dp
    val Checkbox = 5.dp
    const val PillPercent = 50
}
