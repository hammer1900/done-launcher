// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done

import io.github.hammer1900.done.data.AppCategoryDef
import io.github.hammer1900.done.data.CategoryIds
import io.github.hammer1900.done.data.CategoryNameError
import io.github.hammer1900.done.data.CategoryView
import io.github.hammer1900.done.data.DrawerChipSelection
import io.github.hammer1900.done.data.DrawerIndexLogic
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.NewAppLogic
import io.github.hammer1900.done.data.validateCategoryName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewAppAndIndexTest {
    private val hour = 60L * 60L * 1000L
    private val window = NewAppLogic.WINDOW_MS
    private val now = 1_800_000_000_000L

    private fun app(
        id: String,
        label: String = id,
        installed: Long = now,
    ) = LauncherApp(
        component = "p.$id/.Main",
        label = label,
        packageName = "p.$id",
        firstInstallTime = installed,
    )

    @Test
    fun isNewBoundariesAndSkew() {
        assertTrue(NewAppLogic.isNew(now, false, now))
        assertTrue(NewAppLogic.isNew(now - window + 1, false, now))
        assertFalse(NewAppLogic.isNew(now - window, false, now))
        assertFalse(NewAppLogic.isNew(now + 1, false, now))
        assertFalse(NewAppLogic.isNew(0L, false, now))
        assertFalse(NewAppLogic.isNew(-5L, false, now))
        assertFalse(NewAppLogic.isNew(now - hour, true, now))
    }

    @Test
    fun newAppsFilterOrderTieStabilityAndOverride() {
        val input = listOf(
            app("a", "Alpha", now - 2 * hour),
            app("b", "Beta", now - 1 * hour),
            app("c", "Gamma", now - 2 * hour),
            app("overridden", "Overridden", now - hour),
            app("old", "Old", now - window),
        )
        val result = NewAppLogic.newApps(input, now) { it == "p.overridden/.Main" }
        assertEquals(listOf("Beta", "Alpha", "Gamma"), result.map { it.label })
    }

    @Test
    fun windowHoursNormalizeAndCustomBoundariesApply() {
        assertEquals(48, NewAppLogic.normalizeWindowHours(null))
        assertEquals(48, NewAppLogic.normalizeWindowHours(0))
        assertEquals(48, NewAppLogic.normalizeWindowHours(-1))
        assertEquals(48, NewAppLogic.normalizeWindowHours(169))
        assertEquals(1, NewAppLogic.normalizeWindowHours(1))
        assertEquals(6, NewAppLogic.normalizeWindowHours(6))
        assertEquals(168, NewAppLogic.normalizeWindowHours(168))
        val sixHours = 6 * hour
        assertTrue(NewAppLogic.isNew(now - sixHours + 1, false, now, sixHours))
        assertFalse(NewAppLogic.isNew(now - sixHours, false, now, sixHours))
        assertFalse(NewAppLogic.isNew(now - 7 * hour, false, now, sixHours))
        val input = listOf(
            app("a", "Alpha", now - 5 * hour),
            app("b", "Beta", now - 6 * hour),
            app("c", "Gamma", now - 1 * hour),
        )
        assertEquals(
            listOf("Gamma", "Alpha"),
            NewAppLogic.newApps(input, now, sixHours) { false }.map { it.label },
        )
    }

    @Test
    fun effectiveSelectionFallsBackForNoneNewAndDeletedCategory() {
        val ids = setOf(CategoryIds.GAMES, CategoryIds.OTHER)
        assertEquals(
            DrawerChipSelection.All,
            NewAppLogic.effectiveSelection(DrawerChipSelection.Category(CategoryIds.GAMES), CategoryView.NONE, true, ids),
        )
        assertEquals(
            DrawerChipSelection.All,
            NewAppLogic.effectiveSelection(DrawerChipSelection.New, CategoryView.CHIPS, false, ids),
        )
        assertEquals(
            DrawerChipSelection.New,
            NewAppLogic.effectiveSelection(DrawerChipSelection.New, CategoryView.CHIPS, true, ids),
        )
        assertEquals(
            DrawerChipSelection.All,
            NewAppLogic.effectiveSelection(DrawerChipSelection.Category("gone"), CategoryView.CHIPS, true, ids),
        )
        assertEquals(
            DrawerChipSelection.Category(CategoryIds.GAMES),
            NewAppLogic.effectiveSelection(DrawerChipSelection.Category(CategoryIds.GAMES), CategoryView.CHIPS, true, ids),
        )
    }

    @Test
    fun alphabeticalListOnlyForAllAppsWithoutSearch() {
        val ids = setOf(CategoryIds.GAMES, CategoryIds.OTHER)
        assertTrue(NewAppLogic.isAlphabeticalList(DrawerChipSelection.All, CategoryView.CHIPS, "", true, ids))
        assertTrue(NewAppLogic.isAlphabeticalList(DrawerChipSelection.All, CategoryView.NONE, "", true, ids))
        assertFalse(NewAppLogic.isAlphabeticalList(DrawerChipSelection.All, CategoryView.CHIPS, "w", true, ids))
        assertFalse(NewAppLogic.isAlphabeticalList(DrawerChipSelection.New, CategoryView.CHIPS, "", true, ids))
        assertFalse(NewAppLogic.isAlphabeticalList(DrawerChipSelection.Category(CategoryIds.GAMES), CategoryView.CHIPS, "", true, ids))
        // None ignores a stale category/new selection.
        assertTrue(NewAppLogic.isAlphabeticalList(DrawerChipSelection.New, CategoryView.NONE, "", true, ids))
    }

    @Test
    fun bucketLettersFoldAccentsCaseFullWidthDigitsEmojiAndHan() {
        assertEquals("A", DrawerIndexLogic.letterFor("apps"))
        assertEquals("A", DrawerIndexLogic.letterFor("Ångström"))
        assertEquals("A", DrawerIndexLogic.letterFor("Ａpp"))
        assertEquals("Z", DrawerIndexLogic.letterFor("  zed"))
        assertEquals("#", DrawerIndexLogic.letterFor("1Password"))
        assertEquals("#", DrawerIndexLogic.letterFor("🎮 Game"))
        assertEquals("#", DrawerIndexLogic.letterFor("微信"))
        assertEquals("#", DrawerIndexLogic.letterFor("   "))
        assertEquals("#", DrawerIndexLogic.letterFor("Øresund"))
    }

    @Test
    fun bucketsHashFirstThenLettersAndRecordFirstIndexWithoutContiguity() {
        val labels = listOf("微信", "Books", "Camera", "Settings", "WhatsApp", "Zebra", "Zoom")
        val buckets = DrawerIndexLogic.buckets(labels)
        assertEquals("#", buckets.first().label)
        assertEquals(0, buckets.first().firstIndex)
        assertEquals(listOf("#", "B", "C", "S", "W", "Z"), buckets.map { it.label })
        assertEquals(listOf(0, 1, 2, 3, 4, 5), buckets.map { it.firstIndex })

        // Non-contiguous # under another locale keeps the first index only.
        val mixed = listOf("Alpha", "微信", "Weather", "111")
        val mixedBuckets = DrawerIndexLogic.buckets(mixed)
        assertEquals("#", mixedBuckets.first().label)
        assertEquals(1, mixedBuckets.first().firstIndex)
        assertEquals(listOf("#", "A", "W"), mixedBuckets.map { it.label })
    }

    @Test
    fun bucketEmptyListAndEmptyLabels() {
        assertTrue(DrawerIndexLogic.buckets(emptyList()).isEmpty())
        assertEquals("#", DrawerIndexLogic.letterFor(""))
    }

    @Test
    fun bucketIndexMappingClampsAndHandlesSingle() {
        assertEquals(0, DrawerIndexLogic.bucketIndexAt(0f, 300f, 1))
        assertEquals(0, DrawerIndexLogic.bucketIndexAt(50f, 300f, 0))
        assertEquals(0, DrawerIndexLogic.bucketIndexAt(-50f, 300f, 5))
        assertEquals(0, DrawerIndexLogic.bucketIndexAt(0f, 300f, 5))
        assertEquals(2, DrawerIndexLogic.bucketIndexAt(150f, 300f, 5))
        assertEquals(4, DrawerIndexLogic.bucketIndexAt(300f, 300f, 5))
        assertEquals(4, DrawerIndexLogic.bucketIndexAt(999f, 300f, 5))
        assertEquals(0, DrawerIndexLogic.bucketIndexAt(10f, 0f, 5))
    }

    @Test
    fun railSlotsFitAllOrPickEvenSubsetIncludingEnds() {
        assertEquals(listOf(0, 1, 2, 3, 4), DrawerIndexLogic.railSlots(5, 10))
        assertEquals(listOf(0, 1), DrawerIndexLogic.railSlots(2, 2))
        assertTrue(DrawerIndexLogic.railSlots(0, 10).isEmpty())
        assertEquals(listOf(0, 1, 2, 3, 4), DrawerIndexLogic.railSlots(5, 1))

        val subset = DrawerIndexLogic.railSlots(27, 10)
        assertEquals(10, subset.size)
        assertEquals(0, subset.first())
        assertEquals(26, subset.last())
        assertTrue(subset.zipWithNext().all { (a, b) -> b > a })

        val tight = DrawerIndexLogic.railSlots(27, 26)
        assertEquals(26, tight.size)
        assertEquals(0, tight.first())
        assertEquals(26, tight.last())
        assertTrue(tight.zipWithNext().all { (a, b) -> b > a })
    }

    @Test
    fun railTouchSelectsDrawnLetterAndReachesSkippedBucketsBetween() {
        val shown = listOf(0, 3, 6)
        val height = 300f
        // Touching each drawn slot selects exactly that bucket.
        assertEquals(0, DrawerIndexLogic.bucketIndexAt(0f, height, 7, shown))
        assertEquals(3, DrawerIndexLogic.bucketIndexAt(150f, height, 7, shown))
        assertEquals(6, DrawerIndexLogic.bucketIndexAt(300f, height, 7, shown))
        // Between slot 0 and slot 1, skipped buckets 1 and 2 are reachable.
        assertEquals(1, DrawerIndexLogic.bucketIndexAt(25f, height, 7, shown))
        assertEquals(2, DrawerIndexLogic.bucketIndexAt(75f, height, 7, shown))
        // Between slot 1 and slot 2, skipped buckets 4 and 5 are reachable.
        assertEquals(4, DrawerIndexLogic.bucketIndexAt(175f, height, 7, shown))
        assertEquals(5, DrawerIndexLogic.bucketIndexAt(225f, height, 7, shown))
    }

    @Test
    fun slotFractionInterpolatesSkippedBucketsAndClamps() {
        val shown = listOf(0, 3, 6)
        assertEquals(0f, DrawerIndexLogic.slotFractionForBucket(0, shown), 0.0001f)
        assertEquals(0.5f, DrawerIndexLogic.slotFractionForBucket(3, shown), 0.0001f)
        assertEquals(1f, DrawerIndexLogic.slotFractionForBucket(6, shown), 0.0001f)
        assertEquals(1f / 6f, DrawerIndexLogic.slotFractionForBucket(1, shown), 0.0001f)
        assertEquals(5f / 6f, DrawerIndexLogic.slotFractionForBucket(5, shown), 0.0001f)
        assertEquals(0f, DrawerIndexLogic.slotFractionForBucket(-1, shown), 0.0001f)
        assertEquals(1f, DrawerIndexLogic.slotFractionForBucket(9, shown), 0.0001f)
    }

    @Test
    fun categoryNameNewIsReserved() {
        val existing = listOf(AppCategoryDef(CategoryIds.OTHER, "Other"))
        assertEquals(CategoryNameError.RESERVED, validateCategoryName("New", existing))
        assertEquals(CategoryNameError.RESERVED, validateCategoryName("  nëw ", existing))
        assertEquals(null, validateCategoryName("News", existing))
    }
}
