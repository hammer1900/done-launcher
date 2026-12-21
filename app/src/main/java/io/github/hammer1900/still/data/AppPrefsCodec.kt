// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

/**
 * Schema-v2 JSON codecs for v0.3 component-keyed app customizations:
 * - `custom_labels`: {"component":"label"}
 * - `hidden_apps`: ["component", ...]
 * - `category_overrides`: {"component":"games"}
 * Malformed values return empty defaults rather than crashing.
 */
object AppPrefsCodec {

    fun encodeLabels(labels: Map<String, String>): String =
        labels.entries.joinToString(separator = ",", prefix = "{", postfix = "}") { (component, label) ->
            "${MiniJson.quote(component)}:${MiniJson.quote(label)}"
        }

    fun decodeLabels(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = MiniJson.parse(raw.trim()) as? Map<*, *> ?: return emptyMap()
            obj.entries.mapNotNull { (key, value) ->
                val component = key as? String ?: return@mapNotNull null
                val label = value as? String ?: return@mapNotNull null
                val trimmed = label.trim()
                if (component.isBlank() || trimmed.isEmpty()) null else component to trimmed
            }.toMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun encodeHidden(hidden: Set<String>): String =
        hidden.sorted().joinToString(separator = ",", prefix = "[", postfix = "]") { MiniJson.quote(it) }

    fun decodeHidden(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return try {
            val array = MiniJson.parse(raw.trim()) as? List<*> ?: return emptySet()
            array.mapNotNull { item ->
                (item as? String)?.takeIf { it.isNotBlank() }
            }.toSet()
        } catch (_: Exception) {
            emptySet()
        }
    }

    fun encodeCategories(overrides: Map<String, String>): String =
        overrides.entries.joinToString(separator = ",", prefix = "{", postfix = "}") { (component, categoryId) ->
            "${MiniJson.quote(component)}:${MiniJson.quote(categoryId)}"
        }

    fun decodeCategories(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = MiniJson.parse(raw.trim()) as? Map<*, *> ?: return emptyMap()
            obj.entries.mapNotNull { (key, value) ->
                val component = key as? String ?: return@mapNotNull null
                val categoryId = (value as? String)?.trim()?.takeIf { it.isNotEmpty() }
                    ?: return@mapNotNull null
                if (component.isBlank()) null else component to categoryId
            }.toMap()
        } catch (_: Exception) {
            emptyMap()
        }
    }

    /** Schema v3 stored AppCategory.storageValue; those values are also the v4 built-in IDs. */
    fun migrateV3CategoryOverrides(raw: String?): Map<String, String> {
        val legacy = decodeCategories(raw)
        return legacy.mapNotNull { (component, value) ->
            val builtIn = AppCategory.fromStorage(value) ?: return@mapNotNull null
            component to builtIn.storageValue
        }.toMap()
    }
}
