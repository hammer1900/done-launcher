// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.AppCategory
import io.github.hammer1900.still.data.AppCategoryDef
import io.github.hammer1900.still.data.CategoryIds
import io.github.hammer1900.still.data.CategoryLogic
import io.github.hammer1900.still.data.CategoryOrderCodec
import io.github.hammer1900.still.data.LauncherApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V5DataTest {
    private fun app(component: String, auto: AppCategory = AppCategory.OTHER) =
        LauncherApp(
            component = component,
            label = component.substringAfter('/'),
            packageName = component.substringBefore('/'),
            autoCategory = auto,
        )

    private val categories = listOf(
        AppCategoryDef(CategoryIds.GAMES, "Games"),
        AppCategoryDef(CategoryIds.SOCIAL, "Social"),
        AppCategoryDef(CategoryIds.CUSTOM_PREFIX + "x", "Study"),
        AppCategoryDef(CategoryIds.OTHER, "Other"),
    )

    @Test
    fun orderCodecRoundTripsAndHandlesMalformedValues() {
        val orders = mapOf(
            CategoryIds.GAMES to listOf("p/.A", "p/.B"),
            CategoryIds.OTHER to listOf("p/.C"),
        )
        assertEquals(orders, CategoryOrderCodec.decode(CategoryOrderCodec.encode(orders)))
        assertEquals(emptyMap<String, List<String>>(), CategoryOrderCodec.decode(null))
        assertEquals(emptyMap<String, List<String>>(), CategoryOrderCodec.decode(""))
        assertEquals(emptyMap<String, List<String>>(), CategoryOrderCodec.decode("bad"))
        assertEquals(emptyMap<String, List<String>>(), CategoryOrderCodec.decode("[]"))
        assertEquals(
            mapOf("games" to listOf("p/.A", "p/.B")),
            CategoryOrderCodec.decode(
                "{\"games\":[\"p/.A\",\"p/.B\",\"p/.A\",\"\",3],\"bad\":5,\"empty\":[],\"\":[\"p/.C\"]}",
            ),
        )
        val overCap = (0..CategoryOrderCodec.MAX_COMPONENTS_PER_CATEGORY + 5)
            .joinToString(prefix = "{\"games\":[", postfix = "]}") { "\"p/.A$it\"" }
        assertEquals(
            CategoryOrderCodec.MAX_COMPONENTS_PER_CATEGORY,
            CategoryOrderCodec.decode(overCap).getValue("games").size,
        )
    }

    @Test
    fun orderedComponentsUsesStoredOrderThenAlphabeticalTail() {
        val members = listOf("p/.A", "p/.B", "p/.C", "p/.D")
        assertEquals(members, CategoryLogic.orderedComponents(null, members))
        assertEquals(
            listOf("p/.C", "p/.A", "p/.B", "p/.D"),
            CategoryLogic.orderedComponents(listOf("p/.C", "p/.X", "p/.C"), members),
        )
    }

    @Test
    fun reorderMembersPreservesHiddenMemberSlots() {
        // Full order includes hidden H at position 1; visible A,B,C reorder.
        val full = listOf("p/.A", "p/.H", "p/.B", "p/.C")
        assertEquals(
            listOf("p/.C", "p/.H", "p/.A", "p/.B"),
            CategoryLogic.reorderMembers(
                storedOrder = null,
                allMemberComponents = full,
                visibleOrderedComponents = listOf("p/.C", "p/.A", "p/.B"),
            ),
        )
        // Missing visible items are appended in default order.
        assertEquals(
            listOf("p/.B", "p/.H", "p/.A", "p/.C"),
            CategoryLogic.reorderMembers(
                storedOrder = listOf("p/.B", "p/.H", "p/.A", "p/.C"),
                allMemberComponents = full,
                visibleOrderedComponents = listOf("p/.B"),
            ),
        )
    }

    @Test
    fun overrideChangesMoveAndAppendOrderEntries() {
        val orders = mapOf(
            CategoryIds.GAMES to listOf("p/.A", "p/.B"),
            CategoryIds.SOCIAL to listOf("p/.C"),
        )
        assertEquals(
            mapOf(
                CategoryIds.GAMES to listOf("p/.B"),
                CategoryIds.SOCIAL to listOf("p/.C", "p/.A"),
            ),
            CategoryLogic.updateOrdersForOverrideChange(
                orders = orders,
                component = "p/.A",
                oldCategoryId = CategoryIds.GAMES,
                newCategoryId = CategoryIds.SOCIAL,
            ),
        )
        // Moving into a category with no manual order does not create one.
        assertEquals(
            mapOf(
                CategoryIds.GAMES to listOf("p/.B"),
                CategoryIds.SOCIAL to listOf("p/.C"),
            ),
            CategoryLogic.updateOrdersForOverrideChange(
                orders = orders,
                component = "p/.A",
                oldCategoryId = CategoryIds.GAMES,
                newCategoryId = CategoryIds.CUSTOM_PREFIX + "x",
            ),
        )
        // Same category leaves orders unchanged.
        assertEquals(
            orders,
            CategoryLogic.updateOrdersForOverrideChange(
                orders = orders,
                component = "p/.A",
                oldCategoryId = CategoryIds.GAMES,
                newCategoryId = CategoryIds.GAMES,
            ),
        )
    }

    @Test
    fun pruneOrdersKeepsHiddenMembersAndDropsUninstalledUnknownAndMoved() {
        val apps = listOf(
            app("p/.A", AppCategory.GAMES),
            app("p/.H", AppCategory.GAMES), // hidden Games member stays stored
            app("p/.B", AppCategory.GAMES),
            app("p/.C", AppCategory.SOCIAL),
        )
        val overrides = mapOf(
            "p/.C" to CategoryIds.GAMES,
        )
        val orders = mapOf(
            CategoryIds.GAMES to listOf("p/.H", "p/.A", "p/.GONE", "p/.C"),
            CategoryIds.SOCIAL to listOf("p/.C"),
            "deleted-category" to listOf("p/.A"),
        )
        val pruned = CategoryLogic.pruneOrders(orders, categories, apps, overrides)
        assertEquals(
            mapOf(CategoryIds.GAMES to listOf("p/.H", "p/.A", "p/.C")),
            pruned,
        )
        assertTrue(pruned[CategoryIds.SOCIAL] == null)
    }

    @Test
    fun deleteCategoryRemovesItsOrderEntry() {
        val orders = mapOf(
            CategoryIds.GAMES to listOf("p/.A"),
            CategoryIds.CUSTOM_PREFIX + "x" to listOf("p/.B"),
        )
        val updated = orders - (CategoryIds.CUSTOM_PREFIX + "x")
        assertEquals(mapOf(CategoryIds.GAMES to listOf("p/.A")), updated)
    }
}
