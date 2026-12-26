// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done

import io.github.hammer1900.done.data.AppCategory
import io.github.hammer1900.done.data.AppCategoryDef
import io.github.hammer1900.done.data.AppPrefsCodec
import io.github.hammer1900.done.data.CategoryCodec
import io.github.hammer1900.done.data.CategoryIds
import io.github.hammer1900.done.data.CategoryLogic
import io.github.hammer1900.done.data.CategoryNameError
import io.github.hammer1900.done.data.CategoryView
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.SettingsSnapshot
import io.github.hammer1900.done.data.SettingsStore
import io.github.hammer1900.done.data.appLabelIsTooLong
import io.github.hammer1900.done.data.appLabelOverride
import io.github.hammer1900.done.data.normalizedAppLabelInput
import io.github.hammer1900.done.data.validateCategoryName
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoriesDataTest {

    private fun app(component: String, label: String, auto: AppCategory = AppCategory.OTHER) =
        LauncherApp(
            component = component,
            label = label,
            packageName = component.substringBefore('/'),
            autoCategory = auto,
        )

    private val defaults = listOf(
        AppCategoryDef(CategoryIds.GAMES, "Games"),
        AppCategoryDef(CategoryIds.SOCIAL, "Social"),
        AppCategoryDef(CategoryIds.PRODUCTIVITY, "Productivity"),
        AppCategoryDef(CategoryIds.MEDIA, "Media"),
        AppCategoryDef(CategoryIds.OTHER, "Other"),
    )

    @Test
    fun categoryCodecRoundTripsEditorOrderAndCustoms() {
        val categories = listOf(
            AppCategoryDef(CategoryIds.GAMES, "Games"),
            AppCategoryDef(CategoryIds.SOCIAL, "Social"),
            AppCategoryDef(CategoryIds.PRODUCTIVITY, "Productivity"),
            AppCategoryDef(CategoryIds.MEDIA, "Media"),
            AppCategoryDef(CategoryIds.CUSTOM_PREFIX + "one", "Study notes"),
            AppCategoryDef(CategoryIds.CUSTOM_PREFIX + "two", "A \"quoted\" \\ name"),
            AppCategoryDef(CategoryIds.OTHER, "Other"),
        )
        assertEquals(categories, CategoryCodec.decode(CategoryCodec.encode(categories)))
    }

    @Test
    fun categoryCodecRejectsEmptyMalformedAndInvalidLists() {
        assertNull(CategoryCodec.decode(null))
        assertNull(CategoryCodec.decode(""))
        assertNull(CategoryCodec.decode("not json"))
        assertNull(CategoryCodec.decode("{}"))
        assertNull(CategoryCodec.decode("[]"))
        assertNull(CategoryCodec.decode("[{\"id\":\"games\",\"name\":\"Games\"}]"))
        assertNull(
            CategoryCodec.decode(
                "[{\"id\":\"games\",\"name\":\"Games\"},{\"id\":\"games\",\"name\":\"More\"}," +
                    "{\"id\":\"other\",\"name\":\"Other\"}]",
            ),
        )
        assertNull(
            CategoryCodec.decode(
                "[{\"id\":\"games\",\"name\":\"Games\"},{\"id\":\"other\",\"name\":\"games\"}]",
            ),
        )
        assertNull(
            CategoryCodec.decode(
                "[{\"id\":\"\",\"name\":\"Blank\"},{\"id\":\"other\",\"name\":\"Other\"}]",
            ),
        )
    }

    @Test
    fun overrideCodecStoresCustomCategoryIdsAndMigratesV3() {
        val overrides = mapOf(
            "pkg/.A" to "custom-123",
            "pkg/.B" to CategoryIds.MEDIA,
        )
        assertEquals(overrides, AppPrefsCodec.decodeCategories(AppPrefsCodec.encodeCategories(overrides)))
        assertEquals(emptyMap<String, String>(), AppPrefsCodec.decodeCategories("bad"))
        assertEquals(
            mapOf(
                "pkg/.A" to CategoryIds.GAMES,
                "pkg/.B" to CategoryIds.OTHER,
            ),
            AppPrefsCodec.migrateV3CategoryOverrides(
                "{\"pkg/.A\":\"games\",\"pkg/.B\":\"other\",\"pkg/.C\":\"bogus\"}",
            ),
        )
        assertEquals(
            emptyMap<String, String>(),
            AppPrefsCodec.migrateV3CategoryOverrides(null),
        )
    }

    @Test
    fun schemaDefaultsKeepAutoKeyboardOnAndCategoryViewChips() {
        assertEquals(8, SettingsStore.SCHEMA_VERSION)
        assertEquals(CategoryView.CHIPS, CategoryView.fromStorage(null))
        assertEquals(CategoryView.CHIPS, CategoryView.fromStorage("bogus"))
        assertEquals(CategoryView.CHIPS, CategoryView.fromStorage("list"))
        assertEquals(CategoryView.CHIPS, CategoryView.fromStorage("chips"))
        assertEquals(CategoryView.NONE, CategoryView.fromStorage("none"))
        assertEquals("chips", CategoryView.migratedStorageValue(null))
        assertEquals("chips", CategoryView.migratedStorageValue("list"))
        assertEquals("chips", CategoryView.migratedStorageValue("chips"))
        assertEquals("chips", CategoryView.migratedStorageValue("bogus"))
        assertEquals("none", CategoryView.migratedStorageValue("none"))
        val snapshot = SettingsSnapshot(
            homeApps = null,
            setupSeen = false,
            weather = null,
            lockHintShown = false,
        )
        assertTrue(snapshot.drawerAutoKeyboard)
        assertFalse(snapshot.starPromptDone)
        assertEquals(0L, snapshot.starPromptNextAt)
        assertEquals(CategoryView.CHIPS, snapshot.drawerCategoryView)
        assertEquals(emptyMap<String, List<String>>(), snapshot.categoryAppOrders)
        assertNull(snapshot.categories)
    }

    @Test
    fun deleteFallbackSemanticsClearOverridesAndKeepOther() {
        val custom = AppCategoryDef(CategoryIds.CUSTOM_PREFIX + "x", "Custom")
        val categories = defaults + custom
        val overrides = mapOf(
            "pkg/.A" to custom.id,
            "pkg/.B" to CategoryIds.GAMES,
        )
        val result = CategoryLogic.deleteCategory(categories, overrides, custom.id)
        assertNotNull(result)
        assertFalse(result!!.categories.any { it.id == custom.id })
        assertEquals(mapOf("pkg/.B" to CategoryIds.GAMES), result.overrides)
        assertNull(CategoryLogic.deleteCategory(categories, overrides, CategoryIds.OTHER))

        val deletedGames = CategoryLogic.deleteCategory(
            categories,
            mapOf("pkg/.B" to CategoryIds.GAMES),
            CategoryIds.GAMES,
        )!!
        assertFalse(deletedGames.categories.any { it.id == CategoryIds.GAMES })
        assertTrue(deletedGames.overrides.isEmpty())
        // Auto-mapped Games app now falls back to Other because Games was deleted.
        assertEquals(
            CategoryIds.OTHER,
            CategoryLogic.effectiveCategoryId(null, AppCategory.GAMES, deletedGames.categories),
        )
        val customDeleted = CategoryLogic.deleteCategory(categories, mapOf("pkg/.A" to custom.id), custom.id)!!
        assertEquals(
            CategoryIds.OTHER,
            CategoryLogic.effectiveCategoryId(null, AppCategory.OTHER, customDeleted.categories),
        )
    }

    @Test
    fun toggleAndEffectiveCategorySemantics() {
        val custom = AppCategoryDef(CategoryIds.CUSTOM_PREFIX + "x", "Custom")
        val categories = defaults + custom
        // Manual override missing from categories is ignored.
        assertEquals(
            CategoryIds.GAMES,
            CategoryLogic.effectiveCategoryId("deleted-category", AppCategory.GAMES, categories),
        )
        // Non-member joins via override.
        assertEquals(
            custom.id,
            CategoryLogic.toggleMembershipOverride(
                currentOverrideId = CategoryIds.OTHER,
                effectiveCategoryId = CategoryIds.OTHER,
                autoCategoryId = CategoryIds.OTHER,
                categoryId = custom.id,
            ),
        )
        // Manual member of a custom category leaves: override cleared (Automatic).
        assertNull(
            CategoryLogic.toggleMembershipOverride(
                currentOverrideId = custom.id,
                effectiveCategoryId = custom.id,
                autoCategoryId = CategoryIds.GAMES,
                categoryId = custom.id,
            ),
        )
        // Automatic member leaves: override Other.
        assertEquals(
            CategoryIds.OTHER,
            CategoryLogic.toggleMembershipOverride(
                currentOverrideId = null,
                effectiveCategoryId = CategoryIds.GAMES,
                autoCategoryId = CategoryIds.GAMES,
                categoryId = CategoryIds.GAMES,
            ),
        )
        // Manual override matching the automatic category must move to Other
        // so removal actually leaves the category.
        assertEquals(
            CategoryIds.OTHER,
            CategoryLogic.toggleMembershipOverride(
                currentOverrideId = CategoryIds.GAMES,
                effectiveCategoryId = CategoryIds.GAMES,
                autoCategoryId = CategoryIds.GAMES,
                categoryId = CategoryIds.GAMES,
            ),
        )
        // Other's automatic fallback cannot be removed by a toggle.
        assertEquals(
            CategoryIds.OTHER,
            CategoryLogic.toggleMembershipOverride(
                currentOverrideId = null,
                effectiveCategoryId = CategoryIds.OTHER,
                autoCategoryId = CategoryIds.OTHER,
                categoryId = CategoryIds.OTHER,
            ),
        )
    }

    @Test
    fun listViewGroupingUsesEditorOrderAndHidesEmptyGroups() {
        val custom = AppCategoryDef(CategoryIds.CUSTOM_PREFIX + "x", "Study notes")
        val categories = defaults + custom
        val apps = listOf(
            app("p/.A", "Alpha", AppCategory.GAMES),
            app("p/.B", "Beta", AppCategory.OTHER),
            app("p/.C", "Gamma", AppCategory.GAMES),
        )
        val overrides = mapOf("p/.B" to custom.id)
        val grouped = CategoryLogic.groupByCategories(apps, categories) { component ->
            CategoryLogic.effectiveCategoryId(
                overrides[component],
                apps.first { it.component == component }.autoCategory,
                categories,
            )
        }
        assertEquals(listOf(CategoryIds.GAMES, custom.id), grouped.map { it.first.id })
        assertEquals(listOf("Alpha", "Gamma"), grouped[0].second.map { it.label })
        assertEquals(listOf("Beta"), grouped[1].second.map { it.label })
    }

    @Test
    fun appRenameValidationBlankResetAndFortyCap() {
        assertEquals("", normalizedAppLabelInput("   "))
        assertNull(appLabelOverride("   ", "Original"))
        assertNull(appLabelOverride("Original", "Original"))
        assertEquals("Custom", appLabelOverride("  Custom  ", "Original"))
        assertEquals("a".repeat(40), appLabelOverride("a".repeat(40), "Original"))
        assertFalse(appLabelIsTooLong("a".repeat(40)))
        assertTrue(appLabelIsTooLong("a".repeat(41)))
        assertTrue(appLabelIsTooLong(" " + "a".repeat(41) + " "))
        assertFalse(appLabelIsTooLong(" " + "a".repeat(40) + " "))
    }

    @Test
    fun categoryNameValidationBlankTwentyFourCapAndDuplicates() {
        assertEquals(
            CategoryNameError.BLANK,
            validateCategoryName("   ", defaults),
        )
        assertNull(validateCategoryName("a".repeat(24), defaults))
        assertEquals(
            CategoryNameError.TOO_LONG,
            validateCategoryName("a".repeat(25), defaults),
        )
        // Case-insensitive duplicate.
        assertEquals(
            CategoryNameError.DUPLICATE,
            validateCategoryName("  games ", defaults),
        )
        // Same name on itself (rename) is allowed.
        assertNull(
            validateCategoryName("Games", defaults, ignoreId = CategoryIds.GAMES),
        )
        // Diacritic-insensitive duplicate.
        val withAccent = defaults + AppCategoryDef("custom-cafe", "Café")
        assertEquals(
            CategoryNameError.DUPLICATE,
            validateCategoryName("cafe", withAccent),
        )
        assertEquals(
            CategoryNameError.BLANK,
            validateCategoryName("", defaults + AppCategoryDef("custom-x", "New")),
        )
    }
}
