// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

const val MAX_APP_LABEL_LENGTH = 40

fun normalizedAppLabelInput(raw: String): String = raw.trim()

fun appLabelIsTooLong(raw: String): Boolean =
    normalizedAppLabelInput(raw).length > MAX_APP_LABEL_LENGTH

fun appLabelOverride(rawLabel: String?, original: String): String? {
    val trimmed = normalizedAppLabelInput(rawLabel.orEmpty())
    if (trimmed.isEmpty() || trimmed == original) return null
    return trimmed
}

data class CategoryDeleteResult(
    val categories: List<AppCategoryDef>,
    val overrides: Map<String, String>,
)

object CategoryLogic {

    fun effectiveCategoryId(
        overrideId: String?,
        autoCategory: AppCategory,
        categories: List<AppCategoryDef>,
    ): String {
        if (overrideId != null && categories.any { it.id == overrideId }) return overrideId
        val auto = autoCategory.storageValue
        if (categories.any { it.id == auto }) return auto
        return CategoryIds.OTHER
    }

    fun toggleMembershipOverride(
        currentOverrideId: String?,
        effectiveCategoryId: String,
        autoCategoryId: String,
        categoryId: String,
    ): String? {
        val isMember = effectiveCategoryId == categoryId
        return when {
            !isMember -> categoryId
            currentOverrideId == null -> CategoryIds.OTHER
            // Clearing a manual override only removes the app when Automatic
            // does not land back in this same category.
            autoCategoryId == categoryId -> CategoryIds.OTHER
            else -> null
        }
    }

    fun orderedComponents(
        storedOrder: List<String>?,
        allMemberComponents: List<String>,
    ): List<String> {
        val members = allMemberComponents.toSet()
        val ordered = storedOrder.orEmpty().filter { it in members }.distinct()
        val orderedSet = ordered.toSet()
        return ordered + allMemberComponents.filter { it !in orderedSet }
    }

    /**
     * Reorders visible members while preserving hidden members' slots in the
     * stored order so restoring a hidden app returns it to its position.
     */
    fun reorderMembers(
        storedOrder: List<String>?,
        allMemberComponents: List<String>,
        visibleOrderedComponents: List<String>,
    ): List<String> {
        val full = orderedComponents(storedOrder, allMemberComponents)
        val visibleSet = visibleOrderedComponents.toSet()
        val fullVisible = full.filter { it in visibleSet }
        val normalizedVisible = visibleOrderedComponents.distinct()
            .filter { it in visibleSet }
            .let { ordered -> ordered + fullVisible.filterNot { it in ordered } }
        val iterator = normalizedVisible.iterator()
        return full.map { component ->
            if (component in visibleSet && iterator.hasNext()) iterator.next() else component
        }
    }

    fun updateOrdersForOverrideChange(
        orders: Map<String, List<String>>,
        component: String,
        oldCategoryId: String,
        newCategoryId: String,
    ): Map<String, List<String>> {
        if (oldCategoryId == newCategoryId) return orders
        val updated = orders.toMutableMap()
        updated[oldCategoryId]?.let { list ->
            val filtered = list.filterNot { it == component }
            if (filtered.isEmpty()) updated.remove(oldCategoryId) else updated[oldCategoryId] = filtered
        }
        updated[newCategoryId]?.let { list ->
            if (component !in list) updated[newCategoryId] = list + component
        }
        return updated
    }

    fun pruneOrders(
        orders: Map<String, List<String>>,
        categories: List<AppCategoryDef>,
        apps: List<LauncherApp>,
        overrides: Map<String, String>,
    ): Map<String, List<String>> {
        if (orders.isEmpty()) return emptyMap()
        val validCategoryIds = categories.map { it.id }.toSet()
        val byComponent = apps.associateBy { it.component }
        val result = LinkedHashMap<String, List<String>>()
        orders.forEach { (categoryId, list) ->
            if (categoryId !in validCategoryIds) return@forEach
            val cleaned = list.distinct().filter { component ->
                val app = byComponent[component] ?: return@filter false
                effectiveCategoryId(overrides[component], app.autoCategory, categories) == categoryId
            }
            if (cleaned.isNotEmpty()) result[categoryId] = cleaned
        }
        return result
    }

    fun deleteCategory(
        categories: List<AppCategoryDef>,
        overrides: Map<String, String>,
        categoryId: String,
    ): CategoryDeleteResult? {
        if (categoryId == CategoryIds.OTHER) return null
        return CategoryDeleteResult(
            categories = categories.filterNot { it.id == categoryId },
            overrides = overrides.filterValues { it != categoryId },
        )
    }

    fun groupByCategories(
        apps: List<LauncherApp>,
        categories: List<AppCategoryDef>,
        categoryIdFor: (String) -> String,
    ): List<Pair<AppCategoryDef, List<LauncherApp>>> =
        categories.map { category ->
            category to apps.filter { categoryIdFor(it.component) == category.id }
        }.filter { it.second.isNotEmpty() }
}
