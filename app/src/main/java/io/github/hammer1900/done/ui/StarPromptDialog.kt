// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.done.R

/** Honor-based reminder to star the repo; shown from Home when due. */
@Composable
fun StarPromptDialog(
    hideStatusBar: Boolean,
    onStar: () -> Unit,
    onLater: () -> Unit,
) {
    FloatingCardDialog(onDismiss = onLater, hideStatusBar = hideStatusBar) { _, dismissThen ->
        Text(
            text = stringResource(R.string.star_prompt_title),
            color = Ink,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            fontWeight = FontWeight.Medium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.star_prompt_body),
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End,
        ) {
            FloatingCardTextAction(
                label = stringResource(R.string.star_prompt_later),
                color = Muted,
                onClick = { dismissThen(onLater) },
            )
            Spacer(Modifier.width(8.dp))
            FloatingCardPrimaryPill(
                label = stringResource(R.string.star_prompt_star),
                onClick = { dismissThen(onStar) },
            )
        }
    }
}
