// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

/**
 * Additive schema-v5 JSON codec for `shortcuts`:
 * [{"component":"...","action":"...","kind":"CAMERA","icon":"camera"}]
 *
 * `action` and `icon` are optional. `icon` is a stable lowercase token from
 * [ShortcutIcon]; unknown/blank strings are preserved verbatim and unknown
 * fields/types fall back entry-locally without throwing.
 */
object ShortcutCodec {

    fun encode(shortcuts: List<StoredShortcut>): String =
        shortcuts.joinToString(separator = ",", prefix = "[", postfix = "]") { shortcut ->
            val fields = ArrayList<String>(4)
            fields += "\"component\":${MiniJson.quote(shortcut.component)}"
            shortcut.action?.let { fields += "\"action\":${MiniJson.quote(it)}" }
            fields += "\"kind\":${MiniJson.quote(shortcut.kind.name)}"
            shortcut.icon?.let { fields += "\"icon\":${MiniJson.quote(it)}" }
            "{${fields.joinToString(",")}}"
        }

    fun decode(raw: String?): List<StoredShortcut>? {
        if (raw == null) return null
        val text = raw.trim()
        if (text.isEmpty()) return null
        return try {
            val value = MiniJson.parse(text)
            val array = value as? List<*> ?: return null
            array.mapNotNull { item ->
                val obj = item as? Map<*, *> ?: return@mapNotNull null
                val component = obj["component"] as? String ?: return@mapNotNull null
                if (component.isBlank()) return@mapNotNull null
                val action = (obj["action"] as? String)?.takeIf { it.isNotBlank() }
                val kindName = obj["kind"] as? String
                val kind = ShortcutKind.entries.firstOrNull { it.name == kindName } ?: ShortcutKind.APP
                val icon = obj["icon"] as? String
                StoredShortcut(component = component, action = action, kind = kind, icon = icon)
            }
        } catch (_: Exception) {
            null
        }
    }
}
