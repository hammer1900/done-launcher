// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done

import io.github.hammer1900.done.data.AppReviewLogic
import io.github.hammer1900.done.data.ReviewApp
import io.github.hammer1900.done.data.ReviewRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class AppReviewLogicTest {
    private val zone = TimeZone.getTimeZone("UTC")
    private val day = AppReviewLogic.DAY_MS
    private val t0 = Instant.parse("2026-01-01T12:00:00Z").toEpochMilli()

    private fun app(
        id: String,
        pkg: String = "pkg.$id",
        install: Long = t0 - 100 * day,
    ) = ReviewApp(
        component = "p.$id/.Main",
        packageName = pkg,
        label = "App $id",
        firstInstallTime = install,
    )

    private fun eval(
        apps: List<ReviewApp>,
        records: Map<String, ReviewRecord> = emptyMap(),
        hidden: Set<String> = emptySet(),
        enabledAt: Long = t0,
        trackingSince: Long = t0,
        now: Long = t0 + 60 * day,
        thresholdDays: Int = AppReviewLogic.DEFAULT_THRESHOLD_DAYS,
    ) = AppReviewLogic.evaluate(
        apps = apps,
        hidden = hidden,
        enabledAt = enabledAt,
        trackingSince = trackingSince,
        records = records,
        now = now,
        zone = zone,
        thresholdDays = thresholdDays,
    )

    @Test
    fun sevenDayGraceNeverListsAnythingBeforeItEnds() {
        val apps = listOf(app("A"))
        assertTrue(eval(apps, now = t0 + 6 * day + AppReviewLogic.DAY_MS - 1).warmingUp)
        assertTrue(eval(apps, now = t0 + 6 * day).items.isEmpty())
        val afterGrace = eval(apps, now = t0 + 7 * day)
        assertFalse(afterGrace.warmingUp)
        assertTrue(afterGrace.items.isEmpty())
    }

    @Test
    fun preexistingNeverObservedSurfacesAtSixtyDays() {
        val apps = listOf(app("A"))
        assertTrue(eval(apps, now = t0 + 59 * day).items.isEmpty())
        val view = eval(apps, now = t0 + 60 * day)
        assertEquals(1, view.items.size)
        assertEquals(AppReviewLogic.MetaKind.NO_OPENS_SEEN, view.items[0].kind)
        assertEquals(60, view.items[0].days)
        assertFalse(view.items[0].stillHidden)
    }

    @Test
    fun installedAfterEnableSurfacesAtThirtyDays() {
        val installed = t0 + 2 * day
        val apps = listOf(app("A", install = installed))
        assertTrue(eval(apps, now = installed + 30 * day - 1).items.isEmpty())
        val view = eval(apps, now = installed + 30 * day)
        assertEquals(1, view.items.size)
        assertEquals(AppReviewLogic.MetaKind.SINCE_INSTALL, view.items[0].kind)
        assertEquals(30, view.items[0].days)
    }

    @Test
    fun observedOpenUsesSixtyDaysSinceLastOpen() {
        val component = "p.A/.Main"
        val lastUsed = t0 + 10 * day
        val records = mapOf(component to ReviewRecord(lastUsedAt = lastUsed))
        val apps = listOf(app("A"))
        assertTrue(eval(apps, records = records, now = lastUsed + 60 * day - 1).items.isEmpty())
        val view = eval(apps, records = records, now = lastUsed + 60 * day)
        assertEquals(1, view.items.size)
        assertEquals(AppReviewLogic.MetaKind.LAST_USED, view.items[0].kind)
        assertEquals(60, view.items[0].days)
    }

    @Test
    fun openBeforeTrackingStartIsIgnoredAndDoesNotAgeTheApp() {
        val apps = listOf(app("A"))
        val records = mapOf("p.A/.Main" to ReviewRecord(lastUsedAt = t0 - 5 * day))
        assertTrue(eval(apps, records = records, now = t0 + 59 * day).items.isEmpty())
        val view = eval(apps, records = records, now = t0 + 60 * day)
        assertEquals(1, view.items.size)
        assertEquals(AppReviewLogic.MetaKind.NO_OPENS_SEEN, view.items[0].kind)
        assertEquals(60, view.items[0].days)
    }

    @Test
    fun snoozeHidesUntilThirtyDaysPass() {
        val snoozeUntil = t0 + 60 * day + AppReviewLogic.SNOOZE_MS
        val records = mapOf("p.A/.Main" to ReviewRecord(snoozeUntil = snoozeUntil))
        val apps = listOf(app("A"))
        assertTrue(eval(apps, records = records, now = snoozeUntil - 1).items.isEmpty())
        assertEquals(1, eval(apps, records = records, now = snoozeUntil).items.size)
    }

    @Test
    fun hiddenFromReviewReturnsStillHiddenAfterThirtyDays() {
        val hiddenAt = t0 + 60 * day
        val recheckAt = hiddenAt + AppReviewLogic.SNOOZE_MS
        val records = mapOf(
            "p.A/.Main" to ReviewRecord(hiddenAt = hiddenAt, snoozeUntil = recheckAt),
        )
        val apps = listOf(app("A"), app("Manual"))
        val hidden = setOf("p.A/.Main", "p.Manual/.Main")
        assertTrue(eval(apps, records = records, hidden = hidden, now = recheckAt - 1).items.isEmpty())
        val view = eval(apps, records = records, hidden = hidden, now = recheckAt)
        assertEquals(1, view.items.size)
        assertEquals("p.A/.Main", view.items[0].component)
        assertTrue(view.items[0].stillHidden)
        assertEquals(AppReviewLogic.MetaKind.NO_OPENS_SEEN, view.items[0].kind)
        assertEquals(90, view.items[0].days)
    }

    @Test
    fun manualHideWithoutReviewRecordNeverEntersReview() {
        val apps = listOf(app("Manual"))
        val view = eval(apps, hidden = setOf("p.Manual/.Main"), now = t0 + 200 * day)
        assertTrue(view.items.isEmpty())
    }

    @Test
    fun mergeObservedUpdatesOpenAndClearsReviewTimersWithoutUnhiding() {
        val apps = listOf(app("A", pkg = "pkg.a"))
        val component = "p.A/.Main"
        val existing = ReviewRecord(
            lastUsedAt = t0 + 2 * day,
            snoozeUntil = t0 + 90 * day,
            hiddenAt = t0 + 50 * day,
        )
        val openedAt = t0 + 70 * day
        val merged = AppReviewLogic.mergeObserved(
            apps = apps,
            records = mapOf(component to existing),
            observedByPackage = mapOf("pkg.a" to openedAt),
            trackingSince = t0,
            now = t0 + 80 * day,
        )
        assertEquals(ReviewRecord(lastUsedAt = openedAt), merged[component])
    }

    @Test
    fun mergeObservedIgnoresOldFutureUnknownAndUnchangedOpens() {
        val apps = listOf(app("A", pkg = "pkg.a"))
        val component = "p.A/.Main"
        val snoozed = ReviewRecord(lastUsedAt = t0 + 10 * day, snoozeUntil = t0 + 80 * day)
        val unchanged = AppReviewLogic.mergeObserved(
            apps = apps,
            records = mapOf(component to snoozed, "p.Unknown/.Main" to ReviewRecord(lastUsedAt = t0)),
            observedByPackage = mapOf(
                "pkg.a" to t0 + 10 * day,
                "pkg.other" to t0 + 60 * day,
            ),
            trackingSince = t0,
            now = t0 + 70 * day,
        )
        assertEquals(mapOf(component to snoozed), unchanged)

        val old = AppReviewLogic.mergeObserved(
            apps = apps,
            records = mapOf(component to ReviewRecord()),
            observedByPackage = mapOf("pkg.a" to t0 - 1),
            trackingSince = t0,
            now = t0 + 10 * day,
        )
        assertTrue(old.isEmpty())

        val future = AppReviewLogic.mergeObserved(
            apps = apps,
            records = mapOf(component to ReviewRecord()),
            observedByPackage = mapOf("pkg.a" to t0 + 20 * day),
            trackingSince = t0,
            now = t0 + 10 * day,
        )
        assertTrue(future.isEmpty())
    }

    @Test
    fun clockRollbackAndFutureInstallsNeverProduceNegativeAges() {
        val apps = listOf(app("A", install = t0 + 100 * day))
        val rolledBack = eval(apps, now = t0 - 1)
        assertTrue(rolledBack.warmingUp)
        assertTrue(rolledBack.items.isEmpty())

        val futureInstall = eval(apps, now = t0 + 60 * day)
        assertEquals(1, futureInstall.items.size)
        assertEquals(AppReviewLogic.MetaKind.NO_OPENS_SEEN, futureInstall.items[0].kind)
        assertEquals(60, futureInstall.items[0].days)

        val futureOpen = mapOf("p.A/.Main" to ReviewRecord(lastUsedAt = t0 + 500 * day))
        val withFutureOpen = eval(apps, records = futureOpen, now = t0 + 60 * day)
        assertEquals(AppReviewLogic.MetaKind.NO_OPENS_SEEN, withFutureOpen.items[0].kind)
        assertEquals(0, AppReviewLogic.daysBetween(t0, t0 - 5 * day, zone))
    }

    @Test
    fun worstFirstAndTieBrokenByLabel() {
        val records = mapOf(
            "p.A/.Main" to ReviewRecord(lastUsedAt = t0 + 10 * day),
            "p.B/.Main" to ReviewRecord(lastUsedAt = t0 + 20 * day),
            "p.C/.Main" to ReviewRecord(lastUsedAt = t0 + 20 * day),
        )
        val apps = listOf(app("C"), app("B"), app("A"))
        val view = eval(apps, records = records, now = t0 + 80 * day)
        assertEquals(listOf("p.A/.Main", "p.B/.Main", "p.C/.Main"), view.items.map { it.component })
        assertEquals(listOf(70, 60, 60), view.items.map { it.days })
    }

    @Test
    fun throttleAndGapGuards() {
        assertFalse(AppReviewLogic.isThrottled(0L, t0))
        assertTrue(AppReviewLogic.isThrottled(t0, t0 + AppReviewLogic.SAMPLE_THROTTLE_MS - 1))
        assertFalse(AppReviewLogic.isThrottled(t0, t0 + AppReviewLogic.SAMPLE_THROTTLE_MS))
        assertFalse(AppReviewLogic.isThrottled(t0 + 10, t0))

        assertFalse(AppReviewLogic.needsTrackingReset(0L, t0))
        assertTrue(AppReviewLogic.needsTrackingReset(t0, t0 - 1))
        assertTrue(AppReviewLogic.needsTrackingReset(t0, t0 + AppReviewLogic.GAP_GUARD_MS + 1))
        assertFalse(AppReviewLogic.needsTrackingReset(t0, t0 + AppReviewLogic.GAP_GUARD_MS))
    }

    @Test
    fun localCalendarDaysHandleDayBoundaries() {
        val from = Instant.parse("2026-01-01T23:30:00Z").toEpochMilli()
        val to = Instant.parse("2026-01-02T00:30:00Z").toEpochMilli()
        assertEquals(1, AppReviewLogic.daysBetween(from, to, zone))
        assertEquals(0, AppReviewLogic.daysBetween(from, from + 20 * 60 * 1000L, zone))
    }

    @Test
    fun thresholdPresetsChangeLastUsedAndNoOpensSeenButNotNewApps() {
        val preexisting = listOf(app("A"))
        assertTrue(eval(preexisting, now = t0 + 29 * day, thresholdDays = 30).items.isEmpty())
        assertEquals(1, eval(preexisting, now = t0 + 30 * day, thresholdDays = 30).items.size)
        assertTrue(eval(preexisting, now = t0 + 89 * day, thresholdDays = 90).items.isEmpty())
        assertEquals(1, eval(preexisting, now = t0 + 90 * day, thresholdDays = 90).items.size)

        val lastUsed = t0 + 10 * day
        val records = mapOf("p.A/.Main" to ReviewRecord(lastUsedAt = lastUsed))
        assertTrue(eval(preexisting, records = records, now = lastUsed + 29 * day, thresholdDays = 30).items.isEmpty())
        assertEquals(1, eval(preexisting, records = records, now = lastUsed + 30 * day, thresholdDays = 30).items.size)
        assertTrue(eval(preexisting, records = records, now = lastUsed + 60 * day, thresholdDays = 90).items.isEmpty())
        assertEquals(1, eval(preexisting, records = records, now = lastUsed + 90 * day, thresholdDays = 90).items.size)

        val installed = t0 + 2 * day
        val newApp = listOf(app("N", install = installed))
        val newView = eval(newApp, now = installed + 30 * day, thresholdDays = 90)
        assertEquals(1, newView.items.size)
        assertEquals(AppReviewLogic.MetaKind.SINCE_INSTALL, newView.items[0].kind)
    }

    @Test
    fun customThresholdAppliesToLastUsedAndNoOpensSeenButNotNewApps() {
        val preexisting = listOf(app("A"))
        assertTrue(eval(preexisting, now = t0 + 6 * day, thresholdDays = 7).warmingUp)
        assertTrue(eval(preexisting, now = t0 + 7 * day - 1, thresholdDays = 7).items.isEmpty())
        assertEquals(1, eval(preexisting, now = t0 + 7 * day, thresholdDays = 7).items.size)
        val view45 = eval(preexisting, now = t0 + 44 * day, thresholdDays = 45)
        assertTrue(view45.items.isEmpty())
        assertEquals(1, eval(preexisting, now = t0 + 45 * day, thresholdDays = 45).items.size)
        assertEquals(1, eval(preexisting, now = t0 + 365 * day, thresholdDays = 365).items.size)

        val lastUsed = t0 + 10 * day
        val records = mapOf("p.A/.Main" to ReviewRecord(lastUsedAt = lastUsed))
        assertTrue(eval(preexisting, records = records, now = lastUsed + 44 * day, thresholdDays = 45).items.isEmpty())
        assertEquals(1, eval(preexisting, records = records, now = lastUsed + 45 * day, thresholdDays = 45).items.size)

        val installed = t0 + 2 * day
        val newApp = listOf(app("N", install = installed))
        val newView = eval(newApp, now = installed + 30 * day, thresholdDays = 365)
        assertEquals(1, newView.items.size)
        assertEquals(AppReviewLogic.MetaKind.SINCE_INSTALL, newView.items[0].kind)
        assertTrue(eval(newApp, now = installed + 29 * day, thresholdDays = 7).items.isEmpty())
    }

    @Test
    fun hiddenReturnIgnoresThresholdAndShowsTrueDays() {
        val hiddenAt = t0 + 60 * day
        val recheckAt = hiddenAt + AppReviewLogic.SNOOZE_MS
        val records = mapOf(
            "p.A/.Main" to ReviewRecord(
                lastUsedAt = t0 + 10 * day,
                hiddenAt = hiddenAt,
                snoozeUntil = recheckAt,
            ),
        )
        val view = eval(
            apps = listOf(app("A")),
            records = records,
            hidden = setOf("p.A/.Main"),
            now = recheckAt,
            thresholdDays = 90,
        )
        assertEquals(1, view.items.size)
        assertTrue(view.items[0].stillHidden)
        assertEquals(80, view.items[0].days)
    }

    @Test
    fun installBeforeEffectiveStartIsNotNewApp() {
        val installed = t0 + 2 * day
        val apps = listOf(app("A", install = installed))
        val trackingSince = t0 + 5 * day
        assertTrue(
            eval(
                apps = apps,
                enabledAt = t0,
                trackingSince = trackingSince,
                now = trackingSince + 30 * day,
                thresholdDays = 60,
            ).items.isEmpty(),
        )
        val view = eval(
            apps = apps,
            enabledAt = t0,
            trackingSince = trackingSince,
            now = trackingSince + 60 * day,
            thresholdDays = 60,
        )
        assertEquals(1, view.items.size)
        assertEquals(AppReviewLogic.MetaKind.NO_OPENS_SEEN, view.items[0].kind)
    }

    @Test
    fun pruneRecordsKeepsKnownOnlyAndCapsAtMax() {
        val valid = setOf("p.A/.Main", "p.B/.Main")
        val records = mapOf(
            "p.A/.Main" to ReviewRecord(lastUsedAt = t0),
            "p.B/.Main" to ReviewRecord(snoozeUntil = t0),
            "p.Gone/.Main" to ReviewRecord(lastUsedAt = t0),
            "p.Empty/.Main" to ReviewRecord(),
        )
        assertEquals(
            setOf("p.A/.Main", "p.B/.Main"),
            AppReviewLogic.pruneRecords(records, valid).keys,
        )
        val many = (0 until AppReviewLogic.MAX_RECORDS + 5).associate { index ->
            "p.C$index/.Main" to ReviewRecord(lastUsedAt = t0 + index)
        }
        val pruned = AppReviewLogic.pruneRecords(many, many.keys)
        assertEquals(AppReviewLogic.MAX_RECORDS, pruned.size)
    }
}
