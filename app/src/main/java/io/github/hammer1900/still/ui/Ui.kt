// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

@Composable
fun Modifier.quietClickable(
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return clickable(
        enabled = enabled,
        interactionSource = interaction,
        indication = LocalIndication.current,
        onClick = onClick,
    )
}

@Composable
fun Modifier.quietCombinedClickable(
    enabled: Boolean = true,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
): Modifier {
    val interaction = remember { MutableInteractionSource() }
    return combinedClickable(
        enabled = enabled,
        interactionSource = interaction,
        indication = LocalIndication.current,
        onClick = onClick,
        onLongClick = onLongClick,
    )
}
