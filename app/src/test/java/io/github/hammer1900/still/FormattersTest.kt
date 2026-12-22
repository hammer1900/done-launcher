// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.WeatherFamily
import io.github.hammer1900.still.data.batteryPercent
import io.github.hammer1900.still.data.formatClock
import io.github.hammer1900.still.data.formatDateBattery
import io.github.hammer1900.still.data.formatScreenTime
import io.github.hammer1900.still.data.isBatteryCharging
import io.github.hammer1900.still.data.isExactSearchMatch
import io.github.hammer1900.still.data.matchesSearch
import io.github.hammer1900.still.data.normalizeSearch
import io.github.hammer1900.still.data.roundCoordinate
import io.github.hammer1900.still.data.weatherFamily
import io.github.hammer1900.still.ui.isHttpsLink
import io.github.hammer1900.still.ui.feedbackMailtoUri
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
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
        assertFalse(formatDateBattery(sampleMillis, utc, 38).endsWith(" "))
    }

    @Test
    fun batteryPercentHandlesInvalidAndClamps() {
        assertNull(batteryPercent(-1, 100))
        assertNull(batteryPercent(50, 0))
        assertNull(batteryPercent(50, -1))
        assertEquals(60, batteryPercent(60, 100))
        assertEquals(50, batteryPercent(1, 2))
        assertEquals(0, batteryPercent(0, 100))
        assertEquals(100, batteryPercent(101, 100))
        assertEquals(100, batteryPercent(120, 100))
    }

    @Test
    fun chargingOnlyForChargingOrFullWithValidPercent() {
        // Android BatteryManager status constants: 1 UNKNOWN, 2 CHARGING, 3 DISCHARGING, 4 NOT_CHARGING, 5 FULL.
        assertTrue(isBatteryCharging(60, 2))
        assertTrue(isBatteryCharging(60, 5))
        assertFalse(isBatteryCharging(60, 1))
        assertFalse(isBatteryCharging(60, 3))
        assertFalse(isBatteryCharging(60, 4))
        assertFalse(isBatteryCharging(null, 2))
        assertFalse(isBatteryCharging(null, 5))
    }

    @Test
    fun onlyHttpsLinksAreAccepted() {
        assertTrue(isHttpsLink("https://github.com/hammer1900/done-launcher"))
        assertFalse(isHttpsLink("http://example.com"))
        assertFalse(isHttpsLink("mailto:someone@example.com"))
        assertFalse(isHttpsLink("https://"))
        assertFalse(isHttpsLink("javascript:alert(1)"))
    }

    @Test
    fun feedbackMailtoEncodesSubjectAndHidesAddressFromUi() {
        val uri = feedbackMailtoUri("Done feedback")
        assertEquals("mailto:ali84908@gmail.com?subject=Done%20feedback", uri)
        assertEquals("mailto:ali84908@gmail.com?subject=Done%20thanks", feedbackMailtoUri("Done thanks"))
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
