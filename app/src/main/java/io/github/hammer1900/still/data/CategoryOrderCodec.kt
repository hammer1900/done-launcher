// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

/**
 * Schema-v5 category app order codec:
 * {"categoryId":["component", ...], ...}
 * Malformed values/entries are ignored per key; never crashes or wipes
 * unrelated settings.
 */
object CategoryOrderCodec {
    const val MAX_COMPONENTS_PER_CATEGORY = 1000

    fun encode(orders: Map<String, List<String>>): String {
        val entries = orders.entries
            .filter { it.key.isNotBlank() && it.value.isNotEmpty() }
            .sortedBy { it.key }
        return entries.joinToString(separator = ",", prefix = "{", postfix = "}") { (id, list) ->
            "${MiniJson.quote(id)}:[${list.joinToString(",") { MiniJson.quote(it) }}]"
        }
    }

    fun decode(raw: String?): Map<String, List<String>> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = MiniJson.parse(raw.trim()) as? Map<*, *> ?: return emptyMap()
            val result = LinkedHashMap<String, List<String>>()
            obj.forEach { (key, value) ->
                val id = (key as? String)?.trim().orEmpty()
                if (id.isEmpty()) return@forEach
                val array = value as? List<*> ?: return@forEach
                val components = array.asSequence()
                    .mapNotNull { item -> (item as? String)?.trim()?.takeIf { it.isNotEmpty() } }
                    .distinct()
                    .take(MAX_COMPONENTS_PER_CATEGORY)
                    .toList()
                if (components.isNotEmpty()) result[id] = components
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }
}
