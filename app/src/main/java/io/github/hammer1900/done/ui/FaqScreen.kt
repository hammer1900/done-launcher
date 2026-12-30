// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.done.R

private data class FaqEntry(@StringRes val question: Int, @StringRes val answer: Int)

private val faqEntries = listOf(
    FaqEntry(R.string.faq_new_chip_question, R.string.faq_new_chip_answer),
    FaqEntry(R.string.faq_review_question, R.string.faq_review_answer),
    FaqEntry(R.string.faq_notes_question, R.string.faq_notes_answer),
    FaqEntry(R.string.faq_lock_question, R.string.faq_lock_answer),
    FaqEntry(R.string.faq_hide_question, R.string.faq_hide_answer),
    FaqEntry(R.string.faq_permissions_question, R.string.faq_permissions_answer),
)

@Composable
fun FaqScreen(controller: LauncherController) {
    BackHandler { controller.closeFaq() }
    var expandedIndex by remember { mutableStateOf<Int?>(null) }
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
            title = stringResource(R.string.faq_title),
            onBack = { controller.closeFaq() },
        )
        faqEntries.forEachIndexed { index, entry ->
            val question = stringResource(entry.question)
            val expanded = expandedIndex == index
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics {
                        role = Role.Button
                        contentDescription = question
                    }
                    .clickable { expandedIndex = if (expanded) null else index }
                    .padding(vertical = 14.dp),
            ) {
                Text(
                    text = question,
                    color = Ink,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Medium,
                )
                if (expanded) {
                    Text(
                        text = stringResource(entry.answer),
                        color = Muted,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
        androidx.compose.foundation.layout.Spacer(
            modifier = Modifier.padding(bottom = 24.dp),
        )
    }
}
