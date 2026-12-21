// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

/**
 * Schema-v3 codec for `swipe_left` / `swipe_right`:
 * `off`, `notes`, or a flattened launcher component string.
 */
object GestureCodec {
    const val VALUE_OFF = "off"
    const val VALUE_NOTES = "notes"

    fun encode(target: GestureTarget): String = when (target) {
        GestureTarget.Off -> VALUE_OFF
        GestureTarget.Notes -> VALUE_NOTES
        is GestureTarget.App -> target.component
    }

    fun decode(raw: String?): GestureTarget {
        val value = raw?.trim().orEmpty()
        if (value.isEmpty() || value == VALUE_OFF) return GestureTarget.Off
        if (value == VALUE_NOTES) return GestureTarget.Notes
        val slash = value.indexOf('/')
        if (slash <= 0 || slash >= value.lastIndex) return GestureTarget.Off
        if (value.substring(0, slash).isBlank() || value.substring(slash + 1).isBlank()) {
            return GestureTarget.Off
        }
        return GestureTarget.App(value)
    }

    fun clearApp(target: GestureTarget, component: String): GestureTarget =
        if (target is GestureTarget.App && target.component == component) GestureTarget.Off else target

    fun resolveDefaultRight(
        cameraComponent: String?,
        launcherComponents: Set<String>,
        hiddenComponents: Set<String>,
    ): GestureTarget {
        val camera = cameraComponent?.takeIf { it.isNotBlank() } ?: return GestureTarget.Off
        if (camera !in launcherComponents || camera in hiddenComponents) return GestureTarget.Off
        return GestureTarget.App(camera)
    }
}
