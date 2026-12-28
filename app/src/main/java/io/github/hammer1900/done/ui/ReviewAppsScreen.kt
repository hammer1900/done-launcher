// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hammer1900.done.R
import io.github.hammer1900.done.data.AppReviewLogic
import io.github.hammer1900.done.data.HidePlacement
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.joinNatural

@Composable
fun ReviewAppsScreen(controller: LauncherController) {
    BackHandler { controller.closeReviewApps() }
    val context = LocalContext.current
    val resources = LocalResources.current
    var selected by remember { mutableStateOf<AppReviewLogic.ReviewItem?>(null) }
    var hideConfirm by remember { mutableStateOf<Pair<AppReviewLogic.ReviewItem, LauncherApp>?>(null) }
    var thresholdDialogOpen by rememberSaveable { mutableStateOf(false) }
    var customThresholdOpen by rememberSaveable { mutableStateOf(false) }
    var turnOffConfirm by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(controller.reviewItems) {
        val current = selected ?: return@LaunchedEffect
        if (controller.reviewItems.none { it.component == current.component }) selected = null
    }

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
            title = stringResource(R.string.review_apps),
            onBack = { controller.closeReviewApps() },
        )
        when {
            !controller.reviewEnabled -> {
                ReviewOffContent(onTurnOn = { controller.enableReview() })
            }
            !controller.hasUsageAccess -> {
                ReviewUsageOffContent(controller, onTurnOff = { turnOffConfirm = true })
            }
            controller.reviewWarmingUp -> {
                ReviewMessage(
                    heading = stringResource(R.string.review_warmup_heading),
                    body = stringResource(R.string.review_warmup_body),
                    onTurnOff = { turnOffConfirm = true },
                    thresholdRow = {
                        ReviewThresholdRow(controller) { thresholdDialogOpen = true }
                    },
                )
            }
            controller.reviewItems.isEmpty() -> {
                ReviewMessage(
                    heading = stringResource(R.string.review_empty_heading),
                    body = stringResource(R.string.review_empty_body),
                    onTurnOff = { turnOffConfirm = true },
                    thresholdRow = {
                        ReviewThresholdRow(controller) { thresholdDialogOpen = true }
                    },
                )
            }
            else -> {
                Text(
                    text = stringResource(R.string.review_helper),
                    color = Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(top = 8.dp, bottom = 12.dp),
                )
                controller.reviewItems.forEach { item ->
                    val app = controller.appForComponent(item.component) ?: return@forEach
                    val meta = reviewMetaText(item)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .quietClickable { selected = item }
                            .semantics { role = Role.Button }
                            .padding(vertical = 14.dp),
                    ) {
                        Text(
                            text = app.label,
                            color = Ink,
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = meta,
                            color = Muted,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.review_list_footnote),
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.padding(top = 16.dp),
                )
                Spacer(Modifier.height(12.dp))
                ReviewThresholdRow(controller) { thresholdDialogOpen = true }
                ReviewTurnOffAction(onClick = { turnOffConfirm = true })
            }
        }
        Spacer(Modifier.height(24.dp))
    }

    if (thresholdDialogOpen) {
        ChoiceDialog(
            title = stringResource(R.string.review_threshold_title),
            helper = stringResource(R.string.review_threshold_helper),
            options = AppReviewLogic.THRESHOLD_DAYS_OPTIONS.map { days ->
                ChoiceOption(
                    key = days.toString(),
                    label = pluralStringResource(R.plurals.review_threshold_days, days, days),
                    selected = controller.reviewThresholdDays == days,
                )
            } + ChoiceOption(
                key = "custom",
                label = stringResource(R.string.review_threshold_custom),
                selected = controller.reviewThresholdDays !in AppReviewLogic.THRESHOLD_DAYS_OPTIONS,
            ),
            onSelect = { key ->
                if (key == "custom") {
                    thresholdDialogOpen = false
                    customThresholdOpen = true
                } else {
                    key.toIntOrNull()?.let { controller.updateReviewThresholdDays(it) }
                    thresholdDialogOpen = false
                }
            },
            onDismiss = { thresholdDialogOpen = false },
            hideStatusBar = controller.hideStatusBar,
        )
    }

    if (customThresholdOpen) {
        NumberInputDialog(
            title = stringResource(R.string.review_threshold_title),
            helper = stringResource(R.string.review_threshold_helper),
            fieldLabel = stringResource(R.string.review_threshold_field),
            initialValue = controller.reviewThresholdDays.toString(),
            errorMessage = stringResource(R.string.review_threshold_custom_error),
            min = AppReviewLogic.MIN_THRESHOLD_DAYS,
            max = AppReviewLogic.MAX_THRESHOLD_DAYS,
            hideStatusBar = controller.hideStatusBar,
            onConfirm = { days ->
                controller.updateReviewThresholdDays(days)
                customThresholdOpen = false
            },
            onDismiss = { customThresholdOpen = false },
        )
    }

    if (turnOffConfirm) {
        ConfirmDialog(
            title = stringResource(R.string.review_turn_off_confirm_title),
            body = stringResource(R.string.review_turn_off_confirm_body),
            confirmLabel = stringResource(R.string.review_turn_off),
            onConfirm = {
                turnOffConfirm = false
                controller.disableReview()
            },
            onDismiss = { turnOffConfirm = false },
            hideStatusBar = controller.hideStatusBar,
        )
    }

    selected?.let { item ->
        val app = controller.appForComponent(item.component)
        if (app != null) {
            ReviewActionCardDialog(
                item = item,
                app = app,
                hideStatusBar = controller.hideStatusBar,
                canUninstall = controller.canUninstall(app),
                onNotNow = {
                    controller.snoozeReview(item.component)
                    selected = null
                },
                onHide = {
                    selected = null
                    if (controller.hidePlacements(app.component).isEmpty()) {
                        val label = app.label
                        controller.hideReviewApp(app.component)
                        Toast.makeText(
                            context,
                            resources.getString(R.string.hide_outcome, label),
                            Toast.LENGTH_SHORT,
                        ).show()
                    } else {
                        hideConfirm = item to app
                    }
                },
                onUninstall = {
                    selected = null
                    if (!controller.openUninstall(app)) {
                        Toast.makeText(context, R.string.uninstall_open_failed, Toast.LENGTH_SHORT).show()
                    }
                },
                onKeepHidden = {
                    controller.snoozeReview(item.component)
                    selected = null
                },
                onShowApp = {
                    controller.restoreApp(item.component)
                    selected = null
                },
                onDismiss = { selected = null },
            )
        }
    }

    hideConfirm?.let { (item, app) ->
        val placements = controller.hidePlacements(app.component)
        val placementNames = placements.map { placement ->
            when (placement) {
                HidePlacement.SWIPE_LEFT -> stringResource(R.string.swipe_left)
                HidePlacement.SWIPE_RIGHT -> stringResource(R.string.swipe_right)
                HidePlacement.HOME_APPS -> stringResource(R.string.home_apps)
                HidePlacement.RIGHT_SHORTCUTS -> stringResource(R.string.shortcut_settings_title)
            }
        }
        val body = stringResource(
            R.string.hide_confirm_body_removes,
            app.label,
            joinNatural(placementNames),
        ) + if (placements.any { it == HidePlacement.SWIPE_LEFT || it == HidePlacement.SWIPE_RIGHT }) {
            "\n" + stringResource(R.string.hide_confirm_swipes_off)
        } else {
            ""
        }
        ConfirmDialog(
            title = stringResource(R.string.hide_confirm_title, app.label),
            body = body,
            confirmLabel = stringResource(R.string.hide_app),
            hideStatusBar = controller.hideStatusBar,
            onConfirm = {
                val label = app.label
                hideConfirm = null
                controller.hideReviewApp(item.component)
                Toast.makeText(
                    context,
                    resources.getString(R.string.hide_outcome, label),
                    Toast.LENGTH_SHORT,
                ).show()
            },
            onDismiss = { hideConfirm = null },
        )
    }
}

@Composable
private fun ReviewOffContent(onTurnOn: () -> Unit) {
    Spacer(Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.review_off_explainer),
        color = Ink.copy(alpha = 0.84f),
        fontSize = 16.sp,
        lineHeight = 25.sp,
    )
    Spacer(Modifier.height(24.dp))
    Text(
        text = stringResource(R.string.review_off_reassurance),
        color = Ink.copy(alpha = 0.84f),
        fontSize = 16.sp,
        lineHeight = 25.sp,
    )
    Spacer(Modifier.height(32.dp))
    FloatingCardPrimaryPill(
        label = stringResource(R.string.review_turn_on),
        onClick = onTurnOn,
    )
    Spacer(Modifier.height(16.dp))
    Text(
        text = stringResource(R.string.review_turn_off_note),
        color = Muted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
}

@Composable
private fun ReviewUsageOffContent(
    controller: LauncherController,
    onTurnOff: () -> Unit,
) {
    Spacer(Modifier.height(8.dp))
    Text(
        text = stringResource(R.string.review_usage_off_heading),
        color = Ink,
        fontSize = 22.sp,
        lineHeight = 30.sp,
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = stringResource(R.string.review_usage_off_body),
        color = Ink.copy(alpha = 0.77f),
        fontSize = 15.sp,
        lineHeight = 24.sp,
    )
    Spacer(Modifier.height(24.dp))
    FloatingCardPrimaryPill(
        label = stringResource(R.string.action_open_usage_access),
        onClick = { controller.openUsageSettings() },
    )
    if (controller.usageSettingsFallback) {
        Spacer(Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.usage_access_manual_fallback),
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    }
    ReviewTurnOffAction(onClick = onTurnOff)
}

@Composable
private fun ReviewMessage(
    heading: String,
    body: String,
    onTurnOff: () -> Unit,
    thresholdRow: (@Composable () -> Unit)? = null,
) {
    Spacer(Modifier.height(8.dp))
    Text(
        text = heading,
        color = Ink,
        fontSize = 22.sp,
        lineHeight = 30.sp,
    )
    Spacer(Modifier.height(12.dp))
    Text(
        text = body,
        color = Muted,
        fontSize = 15.sp,
        lineHeight = 24.sp,
    )
    if (thresholdRow != null) {
        Spacer(Modifier.height(18.dp))
        thresholdRow()
    }
    ReviewTurnOffAction(onClick = onTurnOff)
}

@Composable
private fun ReviewThresholdRow(
    controller: LauncherController,
    onOpen: () -> Unit,
) {
    val value = pluralStringResource(
        R.plurals.review_threshold_days,
        controller.reviewThresholdDays,
        controller.reviewThresholdDays,
    )
    val description = stringResource(R.string.review_threshold_desc, value)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .quietClickable { onOpen() }
            .semantics {
                role = Role.Button
                contentDescription = description
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.review_threshold_title),
            color = Ink,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            color = Muted,
            fontSize = 15.sp,
            lineHeight = 21.sp,
        )
    }
}

@Composable
private fun ReviewTurnOffAction(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(top = 18.dp)
            .heightIn(min = 48.dp)
            .quietClickable { onClick() }
            .semantics { role = Role.Button }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(R.string.review_turn_off),
            color = Muted,
            fontSize = 15.sp,
            lineHeight = 22.sp,
        )
    }
}

@Composable
private fun ReviewActionCardDialog(
    item: AppReviewLogic.ReviewItem,
    app: LauncherApp,
    hideStatusBar: Boolean,
    canUninstall: Boolean,
    onNotNow: () -> Unit,
    onHide: () -> Unit,
    onUninstall: () -> Unit,
    onKeepHidden: () -> Unit,
    onShowApp: () -> Unit,
    onDismiss: () -> Unit,
) {
    val meta = reviewMetaText(item)
    val notNowDesc = stringResource(R.string.review_action_not_now_desc, app.label)
    val hideDesc = stringResource(R.string.review_action_hide_desc, app.label)
    val uninstallDesc = stringResource(R.string.review_action_uninstall_desc, app.label)
    val keepHiddenDesc = stringResource(R.string.review_action_keep_hidden_desc, app.label)
    val showDesc = stringResource(R.string.review_action_show_desc, app.label)
    FloatingCardDialog(
        onDismiss = onDismiss,
        hideStatusBar = hideStatusBar,
    ) { dismiss, dismissThen ->
        Text(
            text = app.label,
            color = Ink,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = meta,
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
        Spacer(Modifier.height(10.dp))
        if (item.stillHidden) {
            FloatingCardActionRow(
                label = stringResource(R.string.review_action_keep_hidden),
                contentDescription = keepHiddenDesc,
                onClick = { dismissThen(onKeepHidden) },
            )
            FloatingCardActionRow(
                label = stringResource(R.string.show_app),
                contentDescription = showDesc,
                onClick = { dismissThen(onShowApp) },
            )
            if (canUninstall) {
                FloatingCardActionRow(
                    label = stringResource(R.string.uninstall),
                    contentDescription = uninstallDesc,
                    onClick = { dismissThen(onUninstall) },
                )
            } else {
                ReviewUninstallUnavailableNote()
            }
        } else {
            FloatingCardActionRow(
                label = stringResource(R.string.review_action_not_now),
                contentDescription = notNowDesc,
                onClick = { dismissThen(onNotNow) },
            )
            FloatingCardActionRow(
                label = stringResource(R.string.hide_app),
                contentDescription = hideDesc,
                onClick = { dismissThen(onHide) },
            )
            if (canUninstall) {
                FloatingCardActionRow(
                    label = stringResource(R.string.uninstall),
                    contentDescription = uninstallDesc,
                    onClick = { dismissThen(onUninstall) },
                )
            } else {
                ReviewUninstallUnavailableNote()
            }
        }
        Spacer(Modifier.height(8.dp))
        FloatingCardActionRow(
            label = stringResource(R.string.cancel),
            onClick = dismiss,
            muted = true,
        )
    }
}

@Composable
private fun ReviewUninstallUnavailableNote() {
    Text(
        text = stringResource(R.string.uninstall_unavailable),
        color = Muted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        modifier = Modifier.padding(vertical = 10.dp),
    )
}

@Composable
private fun reviewMetaText(item: AppReviewLogic.ReviewItem): String {
    val base = when (item.kind) {
        AppReviewLogic.MetaKind.LAST_USED -> pluralStringResource(
            R.plurals.review_meta_last_used,
            item.days,
            item.days,
        )
        AppReviewLogic.MetaKind.SINCE_INSTALL -> pluralStringResource(
            R.plurals.review_meta_since_install,
            item.days,
            item.days,
        )
        AppReviewLogic.MetaKind.NO_OPENS_SEEN -> pluralStringResource(
            R.plurals.review_meta_no_opens_seen,
            item.days,
            item.days,
        )
    }
    return if (item.stillHidden) {
        stringResource(R.string.review_meta_still_hidden, base)
    } else {
        base
    }
}
