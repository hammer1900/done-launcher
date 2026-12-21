// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.ShortcutCodec
import io.github.hammer1900.still.data.ShortcutIcon
import io.github.hammer1900.still.data.ShortcutKind
import io.github.hammer1900.still.data.StoredShortcut
import io.github.hammer1900.still.data.matchesSearch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortcutIconTest {

    @Test
    fun shortcutCodecRoundTripsIconsAndOmitsDefault() {
        val shortcuts = listOf(
            StoredShortcut(
                component = "pkg/.Camera",
                action = "android.media.action.STILL_IMAGE_CAMERA",
                kind = ShortcutKind.CAMERA,
                icon = "camera",
            ),
            StoredShortcut(component = "pkg/.App", action = null, kind = ShortcutKind.APP, icon = null),
            StoredShortcut(component = "pkg/.Map", action = null, kind = ShortcutKind.APP, icon = "maps"),
        )
        val encoded = ShortcutCodec.encode(shortcuts)
        assertEquals(shortcuts, ShortcutCodec.decode(encoded))
        assertEquals(2, Regex("\"icon\":").findAll(encoded).count())
        assertTrue(encoded.contains("{\"component\":\"pkg/.App\",\"kind\":\"APP\"}"))
        assertFalse(encoded.contains("\"icon\":\"null\""))
    }

    @Test
    fun shortcutCodecPreservesUnknownAndBlankIconsVerbatim() {
        val raw = "[{\"component\":\"a/.B\",\"kind\":\"APP\",\"icon\":\"future-token\"}," +
            "{\"component\":\"c/.D\",\"kind\":\"APP\",\"icon\":\"\"}," +
            "{\"component\":\"e/.F\",\"kind\":\"APP\",\"icon\":\"   \"}]"
        val decoded = ShortcutCodec.decode(raw)
        assertEquals(
            listOf(
                StoredShortcut("a/.B", kind = ShortcutKind.APP, icon = "future-token"),
                StoredShortcut("c/.D", kind = ShortcutKind.APP, icon = ""),
                StoredShortcut("e/.F", kind = ShortcutKind.APP, icon = "   "),
            ),
            decoded,
        )
        val reencoded = ShortcutCodec.encode(decoded!!)
        assertTrue(reencoded.contains("\"icon\":\"future-token\""))
        assertEquals(decoded, ShortcutCodec.decode(reencoded))
        assertNull(ShortcutIcon.fromToken("future-token"))
        assertNull(ShortcutIcon.fromToken(""))
        assertNull(ShortcutIcon.fromToken("   "))
    }

    @Test
    fun shortcutCodecToleratesMalformedIconTypesEntryLocally() {
        val raw = "[{\"component\":\"a/.One\",\"kind\":\"APP\",\"icon\":5}," +
            "{\"component\":\"a/.Two\",\"kind\":\"PHONE\",\"icon\":{}}," +
            "{\"component\":\"a/.Three\",\"kind\":\"APP\",\"icon\":[]}," +
            "{\"component\":\"a/.Four\",\"kind\":\"CAMERA\",\"icon\":null}," +
            "{\"component\":\"a/.Five\",\"kind\":\"APP\",\"action\":\"act\",\"icon\":true}]"
        val decoded = ShortcutCodec.decode(raw)
        assertEquals(
            listOf(
                StoredShortcut("a/.One", kind = ShortcutKind.APP),
                StoredShortcut("a/.Two", kind = ShortcutKind.PHONE),
                StoredShortcut("a/.Three", kind = ShortcutKind.APP),
                StoredShortcut("a/.Four", kind = ShortcutKind.CAMERA),
                StoredShortcut("a/.Five", action = "act", kind = ShortcutKind.APP),
            ),
            decoded,
        )
    }

    @Test
    fun shortcutIconCatalogIsStableLowercaseAndUnique() {
        val expected = listOf(
            "camera", "phone", "messages", "browser", "music", "image", "video", "games",
            "calendar", "clock", "weather", "maps", "mail", "notes", "files", "settings",
        )
        assertEquals(expected, ShortcutIcon.entries.map { it.token })
        assertEquals(expected.size, ShortcutIcon.entries.map { it.token }.distinct().size)
        ShortcutIcon.entries.forEach { icon ->
            assertEquals(icon.token.lowercase(), icon.token)
            assertEquals(icon, ShortcutIcon.fromToken(icon.token))
        }
        assertNull(ShortcutIcon.fromToken(null))
        assertNull(ShortcutIcon.fromToken("IMAGE"))
        assertNull(ShortcutIcon.fromToken("unknown"))
    }

    @Test
    fun iconSearchUsesNormalizedSubstringMatching() {
        assertTrue(matchesSearch("Messages", "mess"))
        assertTrue(matchesSearch("Image", "MAG"))
        assertTrue(matchesSearch("Weather", ""))
        assertTrue(matchesSearch("Café", "cafe"))
        assertFalse(matchesSearch("Calendar", "clock"))
    }
}
