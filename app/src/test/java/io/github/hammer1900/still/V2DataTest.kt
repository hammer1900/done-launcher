// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.FontFamilyOption
import io.github.hammer1900.still.data.FontSizeOption
import io.github.hammer1900.still.data.HomeAlignment
import io.github.hammer1900.still.data.ShortcutCodec
import io.github.hammer1900.still.data.ShortcutKind
import io.github.hammer1900.still.data.StoredShortcut
import io.github.hammer1900.still.system.WallpaperMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V2DataTest {

    @Test
    fun fontFamilyParsingDefaultsToSystem() {
        assertEquals(FontFamilyOption.SYSTEM, FontFamilyOption.fromStorage(null))
        assertEquals(FontFamilyOption.SYSTEM, FontFamilyOption.fromStorage("unknown"))
        assertEquals(FontFamilyOption.POPPINS, FontFamilyOption.fromStorage("poppins"))
        assertEquals("system", FontFamilyOption.SYSTEM.storageValue)
        assertEquals("poppins", FontFamilyOption.POPPINS.storageValue)
    }

    @Test
    fun fontSizeParsingSupportsPresetsAndFallsBack() {
        assertEquals(7, FontSizeOption.entries.size)
        assertEquals(0.8f, FontSizeOption.fromStorage("0.8").multiplier, 0.001f)
        assertEquals(1.4f, FontSizeOption.fromStorage("1.4").multiplier, 0.001f)
        assertEquals(FontSizeOption.X10, FontSizeOption.fromStorage(null))
        assertEquals(FontSizeOption.X10, FontSizeOption.fromStorage("9.9"))
        assertEquals(FontSizeOption.X10, FontSizeOption.fromStorage("abc"))
        assertEquals(1.0f, FontSizeOption.DEFAULT.multiplier, 0.001f)
    }

    @Test
    fun homeAlignmentParsingDefaultsToLeft() {
        assertEquals(HomeAlignment.LEFT, HomeAlignment.fromStorage(null))
        assertEquals(HomeAlignment.LEFT, HomeAlignment.fromStorage("bogus"))
        assertEquals(HomeAlignment.CENTER, HomeAlignment.fromStorage("center"))
        assertEquals(HomeAlignment.RIGHT, HomeAlignment.fromStorage("right"))
        assertEquals("left", HomeAlignment.LEFT.storageValue)
    }

    @Test
    fun shortcutCodecRoundTripsEscapedValuesAndKinds() {
        val shortcuts = listOf(
            StoredShortcut("pkg/.Camera", action = "android.media.action.STILL_IMAGE_CAMERA", kind = ShortcutKind.CAMERA),
            StoredShortcut("pkg/.App", action = null, kind = ShortcutKind.APP),
            StoredShortcut("weird/\"quote\"\\name\nline", action = "a\tb", kind = ShortcutKind.PHONE),
            StoredShortcut("unicode/アプリ", action = null, kind = ShortcutKind.APP),
        )
        val encoded = ShortcutCodec.encode(shortcuts)
        val decoded = ShortcutCodec.decode(encoded)
        assertEquals(shortcuts, decoded)
    }

    @Test
    fun shortcutCodecHandlesEmptyAndMalformedInput() {
        assertEquals(emptyList<StoredShortcut>(), ShortcutCodec.decode("[]"))
        assertNull(ShortcutCodec.decode(null))
        assertNull(ShortcutCodec.decode(""))
        assertNull(ShortcutCodec.decode("[{\"component\":"))
        assertNull(ShortcutCodec.decode("not json"))
        assertNull(ShortcutCodec.decode("{}"))
    }

    @Test
    fun shortcutCodecIgnoresUnknownKeysAndSkipsInvalidEntries() {
        val raw = "[{\"component\":\"a/.B\",\"kind\":\"BOGUS\",\"extra\":123},{\"action\":\"x\"},42]"
        val decoded = ShortcutCodec.decode(raw)
        assertNotNull(decoded)
        assertEquals(listOf(StoredShortcut("a/.B", action = null, kind = ShortcutKind.APP)), decoded)
    }

    @Test
    fun centerCropMatchesDestinationAspectRatio() {
        val landscape = WallpaperMath.centerCrop(4000, 3000, 1080, 2400)
        // Destination is portrait: crop width to 1350, keep full height.
        assertEquals(1350, landscape.width)
        assertEquals(3000, landscape.height)
        assertEquals(0, landscape.top)
        assertEquals((4000 - 1350) / 2, landscape.left)

        val portrait = WallpaperMath.centerCrop(1080, 2400, 1920, 1080)
        assertEquals(1080, portrait.width)
        assertEquals(1080 * 1080 / 1920, portrait.height)
        assertEquals(0, portrait.left)
        assertTrue(portrait.top > 0)
    }

    @Test
    fun centerCropHandlesExactAspectAndSquares() {
        val exact = WallpaperMath.centerCrop(1920, 1080, 1920, 1080)
        assertEquals(1920, exact.width)
        assertEquals(1080, exact.height)
        assertEquals(0, exact.left)
        assertEquals(0, exact.top)

        val square = WallpaperMath.centerCrop(100, 100, 200, 100)
        assertEquals(100, square.width)
        assertEquals(50, square.height)
    }

    @Test
    fun sampleSizeKeepsDecodeWithinBounds() {
        assertEquals(1, WallpaperMath.sampleSize(1080, 2400, 1080, 2400))
        // 3000px tall source cannot be subsampled 2x and still cover a 2400px tall target.
        assertEquals(1, WallpaperMath.sampleSize(4000, 3000, 1080, 2400))
        assertEquals(2, WallpaperMath.sampleSize(8000, 6000, 1080, 2400))
        // Huge input is capped at MAX_DECODE_SIDE while still covering the destination.
        val hugeSample = WallpaperMath.sampleSize(16384, 12288, 1080, 2400)
        assertTrue(hugeSample >= 4)
        assertTrue(16384 / hugeSample <= WallpaperMath.MAX_DECODE_SIDE)
        assertTrue(16384 / hugeSample >= 1080)
        assertTrue(12288 / hugeSample >= 2400)
    }
}
