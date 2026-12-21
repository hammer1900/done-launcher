// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

/**
 * Schema-v4 category list codec: JSON array of {"id":"...","name":"..."} in
 * editor order (built-ins first, customs in creation order, Other last).
 * Absent or malformed values return null so callers fall back to defaults.
 */
object CategoryCodec {

    fun encode(categories: List<AppCategoryDef>): String =
        categories.joinToString(separator = ",", prefix = "[", postfix = "]") { category ->
            "{\"id\":${MiniJson.quote(category.id)},\"name\":${MiniJson.quote(category.name)}}"
        }

    fun decode(raw: String?): List<AppCategoryDef>? {
        if (raw.isNullOrBlank()) return null
        return try {
            val array = MiniJson.parse(raw.trim()) as? List<*> ?: return null
            val decoded = array.mapNotNull { item ->
                val obj = item as? Map<*, *> ?: return@mapNotNull null
                val id = (obj["id"] as? String)?.trim().orEmpty()
                val name = (obj["name"] as? String)?.trim().orEmpty()
                if (id.isEmpty() || name.isEmpty()) return@mapNotNull null
                AppCategoryDef(id, name)
            }
            if (decoded.isEmpty() || decoded.size != array.size) return null
            if (decoded.map { it.id }.distinct().size != decoded.size) return null
            if (decoded.none { it.id == CategoryIds.OTHER }) return null
            if (decoded.map { normalizeSearch(it.name).trim() }.distinct().size != decoded.size) return null
            decoded
        } catch (_: Exception) {
            null
        }
    }
}
