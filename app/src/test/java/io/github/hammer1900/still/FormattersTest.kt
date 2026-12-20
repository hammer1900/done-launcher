// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.WeatherFamily
import io.github.hammer1900.still.data.formatClock
import io.github.hammer1900.still.data.formatDateBattery
import io.github.hammer1900.still.data.formatScreenTime
import io.github.hammer1900.still.data.isExactSearchMatch
import io.github.hammer1900.still.data.matchesSearch
import io.github.hammer1900.still.data.normalizeSearch
import io.github.hammer1900.still.data.roundCoordinate
import io.github.hammer1900.still.data.weatherFamily
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class FormattersTest {

    private val utc = TimeZone.getTimeZone("UTC")
    private val sampleMillis = Calendar.getInstance(utc, Locale.ENGLISH).apply {
        clear()
        set(2026, Calendar.DECEMBER, 20, 19, 2, 0)
    }.timeInMillis

    @Test
    fun clockRespects24HourSetting() {
        assertEquals("19:02", formatClock(sampleMillis, utc, is24Hour = true))
        assertEquals("7:02 PM", formatClock(sampleMillis, utc, is24Hour = false))
    }

    @Test
    fun dateLineWithAndWithoutBattery() {
        assertEquals("Sun. 20 Dec. 38%", formatDateBattery(sampleMillis, utc, 38))
        assertEquals("Sun. 20 Dec.", formatDateBattery(sampleMillis, utc, null))
    }

    @Test
    fun screenTimeFormatsHoursAndMinutes() {
        assertEquals("0m", formatScreenTime(0L))
        assertEquals("0m", formatScreenTime(30_000L))
        assertEquals("38m", formatScreenTime(38 * 60_000L))
        assertEquals("5h", formatScreenTime(5 * 3_600_000L))
        assertEquals("5h 38m", formatScreenTime((5 * 3_600_000L) + (38 * 60_000L)))
    }

    @Test
    fun coordinateRoundsToOneDecimal() {
        assertEquals(12.4, roundCoordinate(12.36), 0.0001)
        assertEquals(-12.3, roundCoordinate(-12.34), 0.0001)
    }

    @Test
    fun wmoCodesMapToGlyphFamilies() {
        assertEquals(WeatherFamily.CLEAR, weatherFamily(0))
        assertEquals(WeatherFamily.CLOUD, weatherFamily(2))
        assertEquals(WeatherFamily.FOG, weatherFamily(45))
        assertEquals(WeatherFamily.RAIN, weatherFamily(61))
        assertEquals(WeatherFamily.RAIN, weatherFamily(82))
        assertEquals(WeatherFamily.SNOW, weatherFamily(73))
        assertEquals(WeatherFamily.THUNDER, weatherFamily(95))
    }

    @Test
    fun searchIsCaseAndDiacriticInsensitive() {
        assertEquals("cafe", normalizeSearch("Café"))
        assertTrue(matchesSearch("Café", "CAF"))
        assertFalse(matchesSearch("Calculator", "calc2"))
        assertTrue(isExactSearchMatch("Café", "cafe"))
        assertFalse(isExactSearchMatch("Calculator", "calc"))
        assertFalse(isExactSearchMatch("Calculator", ""))
    }
}
