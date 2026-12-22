// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

/**
 * Schedule for the local, honor-based "star the repo" reminder.
 *
 * First reminder is due two days after install/upgrade (or after the previous
 * snooze); choosing Later pushes it out 20 days. Choosing Star on GitHub
 * stops reminders locally — the app cannot verify a GitHub star without
 * accounts/network, so this is deliberately trust-based.
 */
object StarPromptLogic {
    const val FIRST_DELAY_MS = 2L * 24L * 60L * 60L * 1000L
    const val SNOOZE_MS = 20L * 24L * 60L * 60L * 1000L

    fun initialNextAt(now: Long): Long = now + FIRST_DELAY_MS

    fun snoozeNextAt(now: Long): Long = now + SNOOZE_MS

    fun isDue(done: Boolean, nextAt: Long, now: Long): Boolean =
        !done && nextAt > 0L && now >= nextAt
}
