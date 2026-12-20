// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

/**
 * Schema-v2 JSON codec for `shortcuts`:
 * [{"component":"...","action":"...","kind":"CAMERA"}]
 */
object ShortcutCodec {

    fun encode(shortcuts: List<StoredShortcut>): String =
        shortcuts.joinToString(separator = ",", prefix = "[", postfix = "]") { shortcut ->
            val fields = ArrayList<String>(3)
            fields += "\"component\":${MiniJson.quote(shortcut.component)}"
            shortcut.action?.let { fields += "\"action\":${MiniJson.quote(it)}" }
            fields += "\"kind\":${MiniJson.quote(shortcut.kind.name)}"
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
                StoredShortcut(component = component, action = action, kind = kind)
            }
        } catch (_: Exception) {
            null
        }
    }
}
