// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow

/**
 * Shared app-name row for Home and the drawer. Height is a minimum so rows grow
 * with font scale while keeping one 56dp rhythm at the default size.
 */
@Composable
fun AppListRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    textAlign: TextAlign = TextAlign.Start,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val clickModifier = when {
        !enabled -> Modifier
        onLongClick != null -> Modifier.combinedClickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick,
            onLongClick = onLongClick,
        )
        else -> Modifier.clickable(
            interactionSource = interaction,
            indication = LocalIndication.current,
            onClick = onClick,
        )
    }
    Text(
        text = label,
        color = Ink,
        fontSize = StillTokens.AppLabelSize,
        lineHeight = StillTokens.AppLabelLineHeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        modifier = modifier
            .heightIn(min = StillTokens.AppRowMinHeight)
            .then(clickModifier)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
            .padding(vertical = StillTokens.AppRowVerticalPadding),
    )
}
