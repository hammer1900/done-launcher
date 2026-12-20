// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.AppCategory

@Composable
fun categoryLabel(category: AppCategory): String = when (category) {
    AppCategory.GAMES -> stringResource(R.string.category_games)
    AppCategory.SOCIAL -> stringResource(R.string.category_social)
    AppCategory.PRODUCTIVITY -> stringResource(R.string.category_productivity)
    AppCategory.MEDIA -> stringResource(R.string.category_media)
    AppCategory.OTHER -> stringResource(R.string.category_other)
}
