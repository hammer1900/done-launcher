// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

data class TimeInterval(val start: Long, val end: Long)

/**
 * Merge overlapping or adjacent intervals. De-overlaps split-screen/multi-window
 * usage so the day total never double-counts the same wall-clock time.
 */
fun mergeIntervals(intervals: List<TimeInterval>): List<TimeInterval> {
    val sorted = intervals.filter { it.end > it.start }.sortedBy { it.start }
    if (sorted.isEmpty()) return emptyList()
    val merged = ArrayList<TimeInterval>()
    var currentStart = sorted.first().start
    var currentEnd = sorted.first().end
    for (interval in sorted.drop(1)) {
        if (interval.start <= currentEnd) {
            if (interval.end > currentEnd) currentEnd = interval.end
        } else {
            merged += TimeInterval(currentStart, currentEnd)
            currentStart = interval.start
            currentEnd = interval.end
        }
    }
    merged += TimeInterval(currentStart, currentEnd)
    return merged
}

fun mergedForegroundMillis(
    intervals: List<TimeInterval>,
    dayStart: Long,
    now: Long,
): Long {
    if (now <= dayStart) return 0L
    val clipped = intervals.mapNotNull { interval ->
        val start = maxOf(interval.start, dayStart)
        val end = minOf(interval.end, now)
        if (end > start) TimeInterval(start, end) else null
    }
    return mergeIntervals(clipped).sumOf { it.end - it.start }
}
