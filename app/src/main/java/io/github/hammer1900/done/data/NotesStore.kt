// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

import java.io.File
import java.io.FileOutputStream
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

data class NoteItem(
    val id: String,
    val text: String,
    val done: Boolean = false,
)

/** Stored newest-first; displayed oldest-first within active, then done notes. */
fun orderedNotes(notes: List<NoteItem>): List<NoteItem> =
    notes.filter { !it.done }.asReversed() + notes.filter { it.done }.asReversed()

sealed interface NotesLoadResult {
    data class Success(val notes: List<NoteItem>) : NotesLoadResult
    data object Corrupt : NotesLoadResult
}

object NotesCodec {
    const val MAX_NOTES = 500
    const val MAX_NOTE_CODE_POINTS = 2_000
    private const val VERSION = 1

    fun codePointLength(text: String): Int = text.codePointCount(0, text.length)

    fun isValid(notes: List<NoteItem>): Boolean {
        if (notes.size > MAX_NOTES) return false
        val ids = HashSet<String>()
        return notes.all { note ->
            note.id.isNotBlank() &&
                ids.add(note.id) &&
                codePointLength(note.text) <= MAX_NOTE_CODE_POINTS
        }
    }

    fun encode(notes: List<NoteItem>): String {
        val items = notes.joinToString(separator = ",") { note ->
            "{\"id\":${MiniJson.quote(note.id)},\"text\":${MiniJson.quote(note.text)},\"done\":${note.done}}"
        }
        return "{\"version\":$VERSION,\"notes\":[$items]}"
    }

    fun decode(raw: String): List<NoteItem>? {
        if (raw.isBlank()) return null
        return try {
            val root = MiniJson.parse(raw.trim()) as? Map<*, *> ?: return null
            val version = root["version"] as? Double ?: return null
            if (version != VERSION.toDouble()) return null
            val array = root["notes"] as? List<*> ?: return null
            if (array.size > MAX_NOTES) return null
            val ids = HashSet<String>()
            val notes = ArrayList<NoteItem>(array.size)
            for (item in array) {
                val obj = item as? Map<*, *> ?: return null
                val id = obj["id"] as? String ?: return null
                val text = obj["text"] as? String ?: return null
                val done = obj["done"] as? Boolean ?: return null
                if (id.isBlank() || !ids.add(id)) return null
                if (codePointLength(text) > MAX_NOTE_CODE_POINTS) return null
                notes += NoteItem(id = id, text = text, done = done)
            }
            notes
        } catch (_: Exception) {
            null
        }
    }
}

/**
 * Separate app-private notes file store. Never touches settings DataStore.
 * All mutations are serialized through this instance; writes use a temp file
 * in the same directory, fsync, then an atomic rename.
 */
class NotesStore(
    private val file: File,
    private val tempFile: File = File(file.parentFile, file.name + ".tmp"),
) {
    @Synchronized
    fun load(): NotesLoadResult {
        if (!file.exists()) return NotesLoadResult.Success(emptyList())
        return try {
            val raw = file.readText(Charsets.UTF_8)
            val notes = NotesCodec.decode(raw) ?: return NotesLoadResult.Corrupt
            NotesLoadResult.Success(notes)
        } catch (_: Exception) {
            NotesLoadResult.Corrupt
        }
    }

    @Synchronized
    fun save(notes: List<NoteItem>): Boolean {
        if (!NotesCodec.isValid(notes)) return false
        return try {
            file.parentFile?.mkdirs()
            val bytes = NotesCodec.encode(notes).toByteArray(Charsets.UTF_8)
            FileOutputStream(tempFile).use { out ->
                out.write(bytes)
                out.fd.sync()
            }
            try {
                Files.move(
                    tempFile.toPath(),
                    file.toPath(),
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING,
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(
                    tempFile.toPath(),
                    file.toPath(),
                    StandardCopyOption.REPLACE_EXISTING,
                )
            }
            if (tempFile.exists()) tempFile.delete()
            true
        } catch (_: Exception) {
            // Leave the original file untouched on any failure.
            false
        }
    }
}
