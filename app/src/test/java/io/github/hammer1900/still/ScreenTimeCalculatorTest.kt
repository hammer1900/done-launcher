// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.TimeInterval
import io.github.hammer1900.still.data.mergeIntervals
import io.github.hammer1900.still.data.mergedForegroundMillis
import org.junit.Assert.assertEquals
import org.junit.Test

class ScreenTimeCalculatorTest {

    @Test
    fun mergesOverlappingAndAdjacentIntervals() {
        val merged = mergeIntervals(
            listOf(
                TimeInterval(0, 10),
                TimeInterval(5, 15),
                TimeInterval(15, 20),
                TimeInterval(30, 40),
            ),
        )
        assertEquals(listOf(TimeInterval(0, 20), TimeInterval(30, 40)), merged)
    }

    @Test
    fun clipsIntervalsToLocalDayAndNow() {
        val total = mergedForegroundMillis(
            intervals = listOf(
                TimeInterval(0, 10_000),
                TimeInterval(20_000, 50_000),
                TimeInterval(30_000, 60_000),
            ),
            dayStart = 10_000,
            now = 55_000,
        )
        // Clipped: [10_000, 10_000] gone, [20_000, 50_000] + [30_000, 55_000]
        // merged: [20_000, 55_000] => 35_000
        assertEquals(35_000L, total)
    }

    @Test
    fun noIntervalsOrEmptyDayIsZero() {
        assertEquals(0L, mergedForegroundMillis(emptyList(), 0, 1000))
        assertEquals(0L, mergedForegroundMillis(listOf(TimeInterval(0, 500)), 1000, 1000))
    }
}
