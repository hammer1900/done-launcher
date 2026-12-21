// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.hammer1900.still.R
import io.github.hammer1900.still.data.NoteItem
import io.github.hammer1900.still.data.orderedNotes

private sealed interface DeleteRequest {
    data class One(val note: NoteItem) : DeleteRequest
    data class Selected(val ids: Set<String>) : DeleteRequest
    data object Done : DeleteRequest
    data object All : DeleteRequest
}

@Composable
fun NotesScreen(controller: LauncherController) {
    val context = LocalContext.current
    var draft by remember { mutableStateOf("") }
    var selectionMode by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Set<String>>(emptySet()) }
    var menuOpen by remember { mutableStateOf(false) }
    var noteSheetFor by remember { mutableStateOf<NoteItem?>(null) }
    var editFor by remember { mutableStateOf<NoteItem?>(null) }
    var deleteRequest by remember { mutableStateOf<DeleteRequest?>(null) }

    val saveError = stringResource(R.string.notes_save_error)
    val copiedMessage = stringResource(R.string.copied_to_clipboard)
    val copyFailed = stringResource(R.string.copy_failed)
    val countCap = stringResource(R.string.notes_count_cap)
    val lengthCap = stringResource(R.string.notes_length_cap)
    val clipboardLabel = stringResource(R.string.app_name)

    fun toast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    fun exitSelection() {
        selectionMode = false
        selected = emptySet()
    }

    val backAction: () -> Unit = {
        if (selectionMode) exitSelection() else controller.closeNotes()
    }
    BackHandler { backAction() }

    fun copyToClipboard(text: String) {
        try {
            val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            manager.setPrimaryClip(ClipData.newPlainText(clipboardLabel, text))
            toast(copiedMessage)
        } catch (_: Exception) {
            toast(copyFailed)
        }
    }

    fun toggleSelection(id: String) {
        val updated = if (id in selected) selected - id else selected + id
        selected = updated
        if (updated.isEmpty()) selectionMode = false
    }

    val orderedNotes = orderedNotes(controller.notes)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Void)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val backDescription = stringResource(R.string.back)
            Text(
                text = "←",
                color = Ink,
                fontSize = 24.sp,
                modifier = Modifier
                    .quietClickable { backAction() }
                    .semantics {
                        role = Role.Button
                        contentDescription = backDescription
                    }
                    .padding(end = 14.dp, top = 4.dp, bottom = 4.dp),
            )
            Text(
                text = stringResource(R.string.notes_title),
                color = Ink,
                fontSize = 28.sp,
                fontWeight = FontWeight.Light,
                modifier = Modifier.weight(1f),
            )
            val moreDescription = stringResource(R.string.more_options)
            Text(
                text = "⋯",
                color = Ink,
                fontSize = 24.sp,
                modifier = Modifier
                    .quietClickable {
                        if (!controller.notesLoadError) menuOpen = true
                    }
                    .semantics {
                        role = Role.Button
                        contentDescription = moreDescription
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }

        if (selectionMode) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = pluralStringResource(R.plurals.notes_selected_count, selected.size, selected.size),
                    color = Muted,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.notes_clear_selection),
                    color = Ink,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .quietClickable { exitSelection() }
                        .semantics { role = Role.Button }
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                Text(
                    text = stringResource(R.string.notes_copy_action),
                    color = Ink,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .quietClickable {
                            val text = orderedNotes.filter { it.id in selected }
                                .joinToString("\n\n") { it.text }
                            if (text.isNotEmpty()) copyToClipboard(text)
                        }
                        .semantics { role = Role.Button }
                        .padding(vertical = 6.dp),
                )
                Text(
                    text = stringResource(R.string.notes_delete_action),
                    color = Ink,
                    fontSize = 15.sp,
                    modifier = Modifier
                        .quietClickable { deleteRequest = DeleteRequest.Selected(selected) }
                        .semantics { role = Role.Button }
                        .padding(vertical = 6.dp),
                )
            }
        }

        if (controller.notesLoadError) {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 26.dp)) {
                Text(
                    text = stringResource(R.string.notes_load_error_heading),
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.notes_load_error_body),
                    color = Muted,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = stringResource(R.string.notes_try_again),
                    color = Ink,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .quietClickable { controller.retryLoadNotes() }
                        .semantics { role = Role.Button }
                        .padding(vertical = 8.dp),
                )
            }
        } else {
            if (orderedNotes.isEmpty()) {
                Column(modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 26.dp)) {
                    Text(
                        text = stringResource(R.string.notes_empty_heading),
                        color = Ink,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.notes_empty_line1),
                        color = Muted,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    )
                    Text(
                        text = stringResource(R.string.notes_empty_line2),
                        color = Muted,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    )
                    Text(
                        text = stringResource(R.string.notes_empty_line3),
                        color = Muted,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    items(orderedNotes, key = { it.id }) { note ->
                        NoteRow(
                            note = note,
                            selectionMode = selectionMode,
                            selected = note.id in selected,
                            onToggleSelection = { toggleSelection(note.id) },
                            onLongPress = {
                                if (!selectionMode) {
                                    selectionMode = true
                                    selected = setOf(note.id)
                                }
                            },
                            onOpenSheet = { noteSheetFor = note },
                            onToggleDone = {
                                controller.toggleNoteDone(note.id) { ok ->
                                    if (!ok) toast(saveError)
                                }
                            },
                        )
                        SettingsDivider()
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                }
            }

            SettingsDivider()
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 18.sp, lineHeight = 24.sp),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp, max = 120.dp)
                        .padding(vertical = 8.dp),
                    decorationBox = { inner ->
                        Box {
                            if (draft.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.notes_write_placeholder),
                                    color = Muted,
                                    fontSize = 18.sp,
                                )
                            }
                            inner()
                        }
                    },
                )
                val addDescription = stringResource(R.string.notes_add_desc)
                Text(
                    text = stringResource(R.string.notes_add),
                    color = if (draft.isNotBlank()) Ink else Muted.copy(alpha = 0.45f),
                    fontSize = 16.sp,
                    modifier = Modifier
                        .quietClickable(enabled = draft.isNotBlank()) {
                            when {
                                controller.notes.size >= LauncherController.MAX_NOTES -> toast(countCap)
                                draft.codePointCount(0, draft.length) > LauncherController.MAX_NOTE_LENGTH ->
                                    toast(lengthCap)
                                else -> controller.addNote(draft) { ok ->
                                    if (ok) {
                                        draft = ""
                                    } else {
                                        toast(saveError)
                                    }
                                }
                            }
                        }
                        .semantics {
                            role = Role.Button
                            contentDescription = addDescription
                        }
                        .padding(start = 14.dp, top = 8.dp, bottom = 8.dp),
                )
            }
        }
    }

    if (menuOpen) {
        NotesOverflowDialog(
            canSelectAll = orderedNotes.isNotEmpty() && !(selectionMode && selected.size == orderedNotes.size),
            canCopyAll = orderedNotes.isNotEmpty(),
            canDeleteDone = orderedNotes.any { it.done },
            canDeleteAll = orderedNotes.isNotEmpty(),
            onSelectAll = {
                menuOpen = false
                selectionMode = true
                selected = orderedNotes.map { it.id }.toSet()
            },
            onCopyAll = {
                menuOpen = false
                copyToClipboard(orderedNotes.joinToString("\n\n") { it.text })
            },
            onDeleteDone = {
                menuOpen = false
                deleteRequest = DeleteRequest.Done
            },
            onDeleteAll = {
                menuOpen = false
                deleteRequest = DeleteRequest.All
            },
            onDismiss = { menuOpen = false },
        )
    }

    noteSheetFor?.let { note ->
        NoteOptionsDialog(
            onEdit = {
                noteSheetFor = null
                editFor = note
            },
            onCopy = {
                noteSheetFor = null
                copyToClipboard(note.text)
            },
            onDelete = {
                noteSheetFor = null
                deleteRequest = DeleteRequest.One(note)
            },
            onDismiss = { noteSheetFor = null },
        )
    }

    editFor?.let { note ->
        EditNoteDialog(
            note = note,
            onSave = { text ->
                if (text.codePointCount(0, text.length) > LauncherController.MAX_NOTE_LENGTH) {
                    toast(lengthCap)
                } else {
                    controller.updateNote(note.id, text) { ok ->
                        if (ok) {
                            editFor = null
                        } else {
                            toast(saveError)
                        }
                    }
                }
            },
            onDismiss = { editFor = null },
        )
    }

    deleteRequest?.let { request ->
        val title: String
        val body: String
        val confirmLabel: String
        when (request) {
            is DeleteRequest.One -> {
                title = stringResource(R.string.delete_note_title)
                body = stringResource(R.string.delete_note_body)
                confirmLabel = stringResource(R.string.notes_delete_action)
            }
            is DeleteRequest.Selected -> {
                title = stringResource(R.string.delete_selected_title)
                body = pluralStringResource(
                    R.plurals.delete_selected_body,
                    request.ids.size,
                    request.ids.size,
                )
                confirmLabel = stringResource(R.string.notes_delete_action)
            }
            DeleteRequest.Done -> {
                title = stringResource(R.string.delete_done_title)
                body = stringResource(R.string.delete_done_body)
                confirmLabel = stringResource(R.string.notes_delete_action)
            }
            DeleteRequest.All -> {
                title = stringResource(R.string.delete_all_title)
                body = stringResource(R.string.delete_all_body)
                confirmLabel = stringResource(R.string.notes_delete_all_action)
            }
        }
        ConfirmDialog(
            title = title,
            body = body,
            confirmLabel = confirmLabel,
            onConfirm = {
                deleteRequest = null
                val ids = when (request) {
                    is DeleteRequest.One -> setOf(request.note.id)
                    is DeleteRequest.Selected -> request.ids
                    DeleteRequest.Done -> controller.notes.filter { it.done }.map { it.id }.toSet()
                    DeleteRequest.All -> controller.notes.map { it.id }.toSet()
                }
                controller.deleteNotes(ids) { ok ->
                    if (ok) {
                        selected = selected - ids
                        if (selectionMode && selected.isEmpty()) selectionMode = false
                    } else {
                        toast(saveError)
                    }
                }
            },
            onDismiss = { deleteRequest = null },
        )
    }
}

@Composable
private fun NoteRow(
    note: NoteItem,
    selectionMode: Boolean,
    selected: Boolean,
    onToggleSelection: () -> Unit,
    onLongPress: () -> Unit,
    onOpenSheet: () -> Unit,
    onToggleDone: () -> Unit,
) {
    val doneDescription = stringResource(
        if (note.done) R.string.notes_done_desc else R.string.notes_not_done_desc,
    )
    val selectDescription = stringResource(R.string.notes_select_note_desc)
    val rowModifier = Modifier
        .fillMaxWidth()
        .pointerInput(note.id, selectionMode) {
            if (selectionMode) {
                detectTapGestures(
                    onTap = { onToggleSelection() },
                )
            } else {
                detectTapGestures(
                    onTap = { onOpenSheet() },
                    onDoubleTap = { onToggleDone() },
                    onLongPress = { onLongPress() },
                )
            }
        }
        .padding(vertical = 14.dp)
    Row(modifier = rowModifier, verticalAlignment = Alignment.Top) {
        if (selectionMode) {
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .border(1.dp, Ink)
                    .semantics {
                        contentDescription = selectDescription
                        this.selected = selected
                    },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Text(text = "✓", color = Ink, fontSize = 12.sp, lineHeight = 12.sp)
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = note.text,
            color = if (note.done) Muted else Ink,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            overflow = TextOverflow.Clip,
            modifier = Modifier
                .weight(1f)
                .semantics { stateDescription = doneDescription },
        )
    }
}

@Composable
private fun NoteOptionsDialog(
    onEdit: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Void)
                    .border(1.dp, Hairline)
                    .padding(20.dp),
            ) {
                Text(
                    text = stringResource(R.string.notes_sheet_title),
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(8.dp))
                DialogActionRow(stringResource(R.string.notes_edit), onEdit)
                DialogActionRow(stringResource(R.string.notes_copy), onCopy)
                DialogActionRow(stringResource(R.string.notes_delete), onDelete)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.cancel),
                    color = Muted,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .quietClickable { onDismiss() }
                        .semantics { role = Role.Button }
                        .padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun NotesOverflowDialog(
    canSelectAll: Boolean,
    canCopyAll: Boolean,
    canDeleteDone: Boolean,
    canDeleteAll: Boolean,
    onSelectAll: () -> Unit,
    onCopyAll: () -> Unit,
    onDeleteDone: () -> Unit,
    onDeleteAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Void)
                    .border(1.dp, Hairline)
                    .padding(20.dp),
            ) {
                DialogActionRow(stringResource(R.string.notes_select_all), onSelectAll, canSelectAll)
                DialogActionRow(stringResource(R.string.notes_copy_all), onCopyAll, canCopyAll)
                DialogActionRow(stringResource(R.string.notes_delete_done), onDeleteDone, canDeleteDone)
                DialogActionRow(stringResource(R.string.notes_delete_all), onDeleteAll, canDeleteAll)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.cancel),
                    color = Muted,
                    fontSize = 16.sp,
                    modifier = Modifier
                        .quietClickable { onDismiss() }
                        .semantics { role = Role.Button }
                        .padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun DialogActionRow(
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    Text(
        text = label,
        color = if (enabled) Ink else Muted.copy(alpha = 0.4f),
        fontSize = 17.sp,
        modifier = Modifier
            .fillMaxWidth()
            .quietClickable(enabled = enabled) { onClick() }
            .semantics { role = Role.Button }
            .padding(vertical = 12.dp),
    )
}

@Composable
private fun EditNoteDialog(
    note: NoteItem,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember(note.id) { mutableStateOf(note.text) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Void)
                    .border(1.dp, Hairline)
                    .padding(20.dp),
            ) {
                Text(
                    text = stringResource(R.string.notes_edit_title),
                    color = Ink,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.notes_field_label),
                    color = Muted,
                    fontSize = 13.sp,
                )
                Spacer(Modifier.height(4.dp))
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    textStyle = LocalTextStyle.current.copy(color = Ink, fontSize = 17.sp, lineHeight = 23.sp),
                    cursorBrush = SolidColor(Ink),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp, max = 220.dp)
                        .border(1.dp, Hairline)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        color = Muted,
                        fontSize = 15.sp,
                        modifier = Modifier
                            .quietClickable { onDismiss() }
                            .semantics { role = Role.Button }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                    val canSave = text.isNotBlank()
                    Text(
                        text = stringResource(R.string.save),
                        color = if (canSave) Ink else Muted.copy(alpha = 0.45f),
                        fontSize = 15.sp,
                        modifier = Modifier
                            .quietClickable(enabled = canSave) { if (canSave) onSave(text) }
                            .semantics { role = Role.Button }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}
