// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done

import io.github.hammer1900.done.data.StarPromptLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StarPromptTest {
    private val day = 24L * 60L * 60L * 1000L

    @Test
    fun firstPromptIsTwoDaysOut() {
        val now = 1_700_000_000_000L
        assertEquals(now + 2L * day, StarPromptLogic.initialNextAt(now))
    }

    @Test
    fun laterSnoozesTwentyDays() {
        val now = 1_700_000_000_000L
        assertEquals(now + 20L * day, StarPromptLogic.snoozeNextAt(now))
    }

    @Test
    fun dueOnlyWhenNotDoneAndAtOrPastNextAt() {
        val now = 1_700_000_000_000L
        assertFalse(StarPromptLogic.isDue(done = false, nextAt = 0L, now = now))
        assertFalse(StarPromptLogic.isDue(done = false, nextAt = now + 1L, now = now))
        assertTrue(StarPromptLogic.isDue(done = false, nextAt = now, now = now))
        assertTrue(StarPromptLogic.isDue(done = false, nextAt = now - 1L, now = now))
        assertFalse(StarPromptLogic.isDue(done = true, nextAt = now - 1L, now = now))
    }
}
