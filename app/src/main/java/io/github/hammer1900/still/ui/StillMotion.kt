// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Shared motion language for Still. Compose animation APIs scale with the
 * system animator duration scale, so Remove animations disables travel.
 */
object StillMotion {
    const val FastMs = 140
    const val StandardMs = 240
    const val ExitMs = 160
    const val DrawerMs = 320

    val Emphasized = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val Standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    fun <T> fast() = tween<T>(durationMillis = FastMs, easing = Standard)
    fun <T> standard() = tween<T>(durationMillis = StandardMs, easing = Emphasized)
    fun <T> exit() = tween<T>(durationMillis = ExitMs, easing = Standard)
    fun <T> drawer() = tween<T>(durationMillis = DrawerMs, easing = Emphasized)

    /**
     * Spring for spatial control movement (05 · Orion motion study values:
     * mass 1, stiffness 380, damping ratio ≈0.75 with slight overshoot).
     * Used for the Settings switch thumb; app-wide springs remain undecided.
     */
    fun switchSpring() = spring<Float>(dampingRatio = 0.75f, stiffness = 380f)
}
