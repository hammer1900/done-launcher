// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

import java.text.Normalizer
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val WEEKDAYS = arrayOf("Sun.", "Mon.", "Tue.", "Wed.", "Thu.", "Fri.", "Sat.")
private val MONTHS = arrayOf(
    "Jan.", "Feb.", "Mar.", "Apr.", "May", "Jun.",
    "Jul.", "Aug.", "Sep.", "Oct.", "Nov.", "Dec.",
)

enum class WeatherFamily { CLEAR, CLOUD, FOG, RAIN, SNOW, THUNDER }

fun formatClock(nowMillis: Long, zone: TimeZone, is24Hour: Boolean): String {
    val cal = Calendar.getInstance(zone, Locale.ENGLISH).apply { timeInMillis = nowMillis }
    val hour = cal.get(Calendar.HOUR_OF_DAY)
    val minute = cal.get(Calendar.MINUTE)
    return if (is24Hour) {
        String.format(Locale.ENGLISH, "%02d:%02d", hour, minute)
    } else {
        val hour12 = when {
            hour % 12 == 0 -> 12
            else -> hour % 12
        }
        val suffix = if (hour < 12) "AM" else "PM"
        String.format(Locale.ENGLISH, "%d:%02d %s", hour12, minute, suffix)
    }
}

fun formatDateBattery(nowMillis: Long, zone: TimeZone, batteryPercent: Int?): String {
    val cal = Calendar.getInstance(zone, Locale.ENGLISH).apply { timeInMillis = nowMillis }
    val weekday = WEEKDAYS[cal.get(Calendar.DAY_OF_WEEK) - 1]
    val day = cal.get(Calendar.DAY_OF_MONTH)
    val month = MONTHS[cal.get(Calendar.MONTH)]
    val base = "$weekday $day $month"
    return if (batteryPercent == null) base else "$base $batteryPercent%"
}

/** Safe battery percentage from sticky-broadcast level/scale extras; clamps 0..100. */
fun batteryPercent(level: Int, scale: Int): Int? {
    if (level < 0 || scale <= 0) return null
    return Math.round(level * 100f / scale).coerceIn(0, 100)
}

/**
 * Charging is shown only when a valid percent exists and the battery status is
 * CHARGING or FULL. Unknown/null/not-charging states never show the bolt.
 */
fun isBatteryCharging(percent: Int?, status: Int, plugged: Int = 0): Boolean {
    if (percent == null) return false
    return status == android.os.BatteryManager.BATTERY_STATUS_CHARGING ||
        status == android.os.BatteryManager.BATTERY_STATUS_FULL
}

fun formatScreenTime(totalMs: Long): String {
    val totalMinutes = if (totalMs <= 0L) 0L else totalMs / 60_000L
    val hours = totalMinutes / 60L
    val minutes = totalMinutes % 60L
    return when {
        totalMinutes <= 0L -> "0m"
        hours > 0L && minutes > 0L -> "${hours}h ${minutes}m"
        hours > 0L -> "${hours}h"
        else -> "${minutes}m"
    }
}

fun roundCoordinate(value: Double): Double = Math.round(value * 10.0) / 10.0

fun weatherFamily(code: Int): WeatherFamily = when (code) {
    0 -> WeatherFamily.CLEAR
    1, 2, 3 -> WeatherFamily.CLOUD
    45, 48 -> WeatherFamily.FOG
    in 51..67, in 80..82 -> WeatherFamily.RAIN
    in 71..77, in 85..86 -> WeatherFamily.SNOW
    in 95..99 -> WeatherFamily.THUNDER
    else -> WeatherFamily.CLOUD
}

fun normalizeSearch(text: String): String {
    val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
}

fun matchesSearch(label: String, query: String): Boolean {
    val normalizedQuery = normalizeSearch(query).trim()
    if (normalizedQuery.isEmpty()) return true
    return normalizeSearch(label).contains(normalizedQuery)
}

fun isExactSearchMatch(label: String, query: String): Boolean {
    val normalizedQuery = normalizeSearch(query).trim()
    return normalizedQuery.isNotEmpty() && normalizeSearch(label).trim() == normalizedQuery
}

fun appMatchesSearch(app: LauncherApp, query: String): Boolean {
    if (matchesSearch(app.label, query)) return true
    val original = app.originalLabel ?: return false
    return original != app.label && matchesSearch(original, query)
}

fun isExactAppMatch(app: LauncherApp, query: String): Boolean {
    if (isExactSearchMatch(app.label, query)) return true
    val original = app.originalLabel ?: return false
    return original != app.label && isExactSearchMatch(original, query)
}

fun findUniqueExactAppMatch(apps: List<LauncherApp>, query: String): LauncherApp? =
    apps.filter { isExactAppMatch(it, query) }.singleOrNull()

fun findUniqueSearchMatch(apps: List<LauncherApp>, query: String): LauncherApp? {
    if (normalizeSearch(query).trim().isEmpty()) return null
    return apps.filter { appMatchesSearch(it, query) }.singleOrNull()
}
