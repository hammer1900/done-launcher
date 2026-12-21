// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.GestureCodec
import io.github.hammer1900.still.data.GestureTarget
import io.github.hammer1900.still.data.NoteItem
import io.github.hammer1900.still.data.NotesCodec
import io.github.hammer1900.still.data.NotesLoadResult
import io.github.hammer1900.still.data.NotesStore
import io.github.hammer1900.still.data.SettingsSearchItem
import io.github.hammer1900.still.data.filterSettingsItems
import io.github.hammer1900.still.data.joinNatural
import io.github.hammer1900.still.data.orderedNotes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class V4DataTest {

    @Test
    fun gestureCodecRoundTripsAndFallsBackToOff() {
        val app = GestureTarget.App("pkg/.Camera")
        assertEquals("off", GestureCodec.encode(GestureTarget.Off))
        assertEquals("notes", GestureCodec.encode(GestureTarget.Notes))
        assertEquals("pkg/.Camera", GestureCodec.encode(app))
        assertEquals(GestureTarget.Off, GestureCodec.decode("off"))
        assertEquals(GestureTarget.Notes, GestureCodec.decode("notes"))
        assertEquals(app, GestureCodec.decode("pkg/.Camera"))
        assertEquals(GestureTarget.Off, GestureCodec.decode(null))
        assertEquals(GestureTarget.Off, GestureCodec.decode(""))
        assertEquals(GestureTarget.Off, GestureCodec.decode("bogus"))
        assertEquals(GestureTarget.Off, GestureCodec.decode("pkg/"))
        assertEquals(GestureTarget.Off, GestureCodec.decode("/Camera"))
        assertEquals(GestureTarget.Off, GestureCodec.decode("no-slash"))
    }

    @Test
    fun gestureDefaultAndCleanupRules() {
        val camera = "cam/.Main"
        assertEquals(
            GestureTarget.App(camera),
            GestureCodec.resolveDefaultRight(camera, setOf(camera, "x/.Y"), emptySet()),
        )
        assertEquals(
            GestureTarget.Off,
            GestureCodec.resolveDefaultRight(camera, setOf(camera), setOf(camera)),
        )
        assertEquals(
            GestureTarget.Off,
            GestureCodec.resolveDefaultRight(camera, setOf("x/.Y"), emptySet()),
        )
        assertEquals(GestureTarget.Off, GestureCodec.resolveDefaultRight(null, setOf(camera), emptySet()))
        assertEquals(
            GestureTarget.Off,
            GestureCodec.clearApp(GestureTarget.App(camera), camera),
        )
        assertEquals(
            GestureTarget.Notes,
            GestureCodec.clearApp(GestureTarget.Notes, camera),
        )
        assertEquals(
            GestureTarget.App("other/.App"),
            GestureCodec.clearApp(GestureTarget.App("other/.App"), camera),
        )
    }

    @Test
    fun settingsSearchUsesClosedIndexAndNormalizes() {
        val items = listOf(
            SettingsSearchItem("font", "Appearance", "Font size", "1.0x", listOf("text", "scale")),
            SettingsSearchItem("status", "Appearance", "Status bar", "Hidden", listOf("drawer")),
            SettingsSearchItem("swipe", "Gestures", "Swipe left", "Notes", listOf("gesture")),
        )
        assertEquals(items, filterSettingsItems(items, ""))
        assertEquals(items, filterSettingsItems(items, "   "))
        assertEquals(listOf("font"), filterSettingsItems(items, "SCALE").map { it.id })
        assertEquals(listOf("font", "status"), filterSettingsItems(items, "Appearance").map { it.id })
        assertEquals(listOf("swipe"), filterSettingsItems(items, "notes").map { it.id })
        assertEquals(listOf("status"), filterSettingsItems(items, "drawer").map { it.id })
        assertEquals(listOf("font"), filterSettingsItems(items, "TEXT").map { it.id })
        assertTrue(filterSettingsItems(items, "zzz").isEmpty())
    }

    @Test
    fun naturalJoinHandlesPlacementLists() {
        assertEquals("", joinNatural(emptyList()))
        assertEquals("Swipe left", joinNatural(listOf("Swipe left")))
        assertEquals("Swipe left and Swipe right", joinNatural(listOf("Swipe left", "Swipe right")))
        assertEquals(
            "Swipe left, Swipe right and Home apps",
            joinNatural(listOf("Swipe left", "Swipe right", "Home apps")),
        )
    }

    @Test
    fun notesCodecRoundTripsAndValidatesStrictSchema() {
        val notes = listOf(
            NoteItem("id-1", "Hello\nworld"),
            NoteItem("id-2", "Done note", done = true),
            NoteItem("id-3", "Emoji 😀 café"),
        )
        assertEquals(notes, NotesCodec.decode(NotesCodec.encode(notes)))
        assertEquals(emptyList<NoteItem>(), NotesCodec.decode("{\"version\":1,\"notes\":[]}"))
        assertNull(NotesCodec.decode(""))
        assertNull(NotesCodec.decode("not json"))
        assertNull(NotesCodec.decode("{}"))
        assertNull(NotesCodec.decode("{\"version\":2,\"notes\":[]}"))
        assertNull(NotesCodec.decode("{\"version\":1}"))
        assertNull(NotesCodec.decode("{\"version\":1,\"notes\":[{\"id\":\"\",\"text\":\"x\",\"done\":false}]}"))
        assertNull(
            NotesCodec.decode(
                "{\"version\":1,\"notes\":[{\"id\":\"a\",\"text\":\"x\",\"done\":false}," +
                    "{\"id\":\"a\",\"text\":\"y\",\"done\":false}]}",
            ),
        )
        assertNull(NotesCodec.decode("{\"version\":1,\"notes\":[{\"id\":\"a\",\"text\":\"x\",\"done\":\"no\"}]}"))
    }

    @Test
    fun notesCapsCountCodePointsAndAllowBoundaryValues() {
        val emoji = "😀"
        assertEquals(1, NotesCodec.codePointLength(emoji))
        assertEquals(2, emoji.length)
        val maxText = "a".repeat(NotesCodec.MAX_NOTE_CODE_POINTS)
        assertTrue(NotesCodec.isValid(listOf(NoteItem("1", maxText))))
        assertFalse(NotesCodec.isValid(listOf(NoteItem("1", maxText + "b"))))
        val emojiLimit = emoji.repeat(NotesCodec.MAX_NOTE_CODE_POINTS)
        assertTrue(NotesCodec.isValid(listOf(NoteItem("1", emojiLimit))))
        assertFalse(NotesCodec.isValid(listOf(NoteItem("1", emojiLimit + emoji))))

        val maxNotes = (1..NotesCodec.MAX_NOTES).map { NoteItem("id-$it", "x") }
        assertTrue(NotesCodec.isValid(maxNotes))
        assertFalse(NotesCodec.isValid(maxNotes + NoteItem("overflow", "x")))
        assertNull(
            NotesCodec.decode(NotesCodec.encode(maxNotes + NoteItem("overflow", "x"))),
        )
    }

    @Test
    fun notesOrderingKeepsCreationOrderWithinGroups() {
        val notes = listOf(
            NoteItem("a", "newest", done = true),
            NoteItem("b", "middle", done = false),
            NoteItem("c", "oldest", done = true),
            NoteItem("d", "before-middle", done = false),
        )
        assertEquals(listOf("b", "d", "a", "c"), orderedNotes(notes).map { it.id })
    }

    @Test
    fun notesStoreHandlesAbsentSaveLoadAndCorruptPreservation() {
        val dir = Files.createTempDirectory("still-notes-test").toFile()
        val file = File(dir, "notes.json")
        val store = NotesStore(file)

        assertEquals(NotesLoadResult.Success(emptyList()), store.load())

        val notes = listOf(NoteItem("a", "first"), NoteItem("b", "done", done = true))
        assertTrue(store.save(notes))
        assertEquals(NotesLoadResult.Success(notes), store.load())
        assertFalse(file.name.endsWith(".tmp"))

        val original = file.readBytes()
        file.writeText("corrupt {")
        val corruptBytes = file.readBytes()
        assertEquals(NotesLoadResult.Corrupt, store.load())
        assertTrue(corruptBytes.contentEquals(file.readBytes()))
        // Invalid save never replaces the corrupt file.
        assertFalse(store.save((1..501).map { NoteItem("id-$it", "x") }))
        assertTrue(corruptBytes.contentEquals(file.readBytes()))

        // Successful save replaces it later.
        assertTrue(store.save(notes))
        assertEquals(NotesLoadResult.Success(notes), store.load())
        assertTrue(original.isNotEmpty())
    }

    @Test
    fun notesStoreTreatsZeroByteAndOverCapFilesAsCorrupt() {
        val dir = Files.createTempDirectory("still-notes-corrupt").toFile()
        val file = File(dir, "notes.json")
        val store = NotesStore(file)

        file.writeText("")
        assertEquals(NotesLoadResult.Corrupt, store.load())

        val overCap = (1..501).joinToString(prefix = "{\"version\":1,\"notes\":[", postfix = "]}") {
            "{\"id\":\"id-$it\",\"text\":\"x\",\"done\":false}"
        }
        file.writeText(overCap)
        assertEquals(NotesLoadResult.Corrupt, store.load())
        assertEquals(overCap, file.readText())

        val tooLong = "{\"version\":1,\"notes\":[{\"id\":\"a\",\"text\":\"" +
            "a".repeat(NotesCodec.MAX_NOTE_CODE_POINTS + 1) +
            "\",\"done\":false}]}"
        file.writeText(tooLong)
        assertEquals(NotesLoadResult.Corrupt, store.load())
        assertEquals(tooLong, file.readText())
    }

    @Test
    fun notesStoreFailureLeavesOriginalIntact() {
        val dir = Files.createTempDirectory("still-notes-fail").toFile()
        // A directory at the notes path makes the atomic replace fail.
        val path = File(dir, "notes.json")
        assertTrue(path.mkdirs())
        val store = NotesStore(path)
        assertFalse(store.save(listOf(NoteItem("a", "x"))))
        assertTrue(path.isDirectory)
    }

    @Test
    fun notesStoreSerializesConcurrentWriters() {
        val dir = Files.createTempDirectory("still-notes-threads").toFile()
        val store = NotesStore(File(dir, "notes.json"))
        val failures = java.util.Collections.synchronizedList(ArrayList<Throwable>())
        val threads = (1..4).map { worker ->
            Thread {
                try {
                    repeat(25) { i ->
                        val notes = listOf(NoteItem("w$worker-$i", "text $worker $i"))
                        assertTrue(store.save(notes))
                        val loaded = store.load()
                        assertTrue(loaded is NotesLoadResult.Success)
                    }
                } catch (t: Throwable) {
                    failures += t
                }
            }
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }
        assertTrue("failures: $failures", failures.isEmpty())
        assertTrue(store.load() is NotesLoadResult.Success)
    }
}
