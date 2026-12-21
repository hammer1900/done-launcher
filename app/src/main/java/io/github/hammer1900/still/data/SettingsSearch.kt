// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

data class SettingsSearchItem(
    val id: String,
    val group: String,
    val label: String,
    val value: String,
    val keywords: List<String>,
)

fun filterSettingsItems(items: List<SettingsSearchItem>, query: String): List<SettingsSearchItem> {
    val normalizedQuery = normalizeSearch(query).trim()
    if (normalizedQuery.isEmpty()) return items
    return items.filter { item ->
        matchesSearch(item.label, normalizedQuery) ||
            matchesSearch(item.group, normalizedQuery) ||
            matchesSearch(item.value, normalizedQuery) ||
            item.keywords.any { matchesSearch(it, normalizedQuery) }
    }
}

fun joinNatural(items: List<String>): String = when (items.size) {
    0 -> ""
    1 -> items[0]
    2 -> "${items[0]} and ${items[1]}"
    else -> items.dropLast(1).joinToString(", ") + " and " + items.last()
}
