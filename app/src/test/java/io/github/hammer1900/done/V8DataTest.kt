// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hammer1900.done.data.AppReviewCodec
import io.github.hammer1900.done.data.AppReviewLogic
import io.github.hammer1900.done.data.ReviewRecord
import io.github.hammer1900.done.data.SettingsSnapshot
import io.github.hammer1900.done.data.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V8DataTest {

    @Test
    fun schemaVersionIsCurrent() {
        assertEquals(9, SettingsStore.SCHEMA_VERSION)
    }

    @Test
    fun thresholdPresetsAndCustomRangeNormalizeAndFallbackToSixty() {
        assertEquals(30, AppReviewLogic.normalizeThresholdDays(30))
        assertEquals(60, AppReviewLogic.normalizeThresholdDays(60))
        assertEquals(90, AppReviewLogic.normalizeThresholdDays(90))
        assertEquals(7, AppReviewLogic.normalizeThresholdDays(7))
        assertEquals(45, AppReviewLogic.normalizeThresholdDays(45))
        assertEquals(365, AppReviewLogic.normalizeThresholdDays(365))
        assertEquals(60, AppReviewLogic.normalizeThresholdDays(null))
        assertEquals(60, AppReviewLogic.normalizeThresholdDays(6))
        assertEquals(60, AppReviewLogic.normalizeThresholdDays(366))
        assertEquals(60, AppReviewLogic.normalizeThresholdDays(0))
        assertEquals(60, AppReviewLogic.normalizeThresholdDays(-30))
        assertEquals(60, AppReviewLogic.normalizeThresholdDays(Int.MAX_VALUE))
    }

    @Test
    fun snapshotDefaultsKeepThresholdSixtyAndAlphabetIndexOn() {
        val snapshot = SettingsSnapshot(
            homeApps = null,
            setupSeen = false,
            weather = null,
            lockHintShown = false,
        )
        assertEquals(60, snapshot.reviewThresholdDays)
        assertEquals(48, snapshot.newWindowHours)
        assertTrue(snapshot.drawerAlphabetIndex)
    }

    @Test
    fun wrongTypedKeysFallBackWithoutCrashing() {
        val wrongThreshold = mutablePreferencesOf(
            stringPreferencesKey("review_threshold_days") to "60",
        )
        assertEquals(60, SettingsStore.readReviewThresholdDays(wrongThreshold))

        val wrongAlphabet = mutablePreferencesOf(
            intPreferencesKey("drawer_alphabet_index") to 1,
        )
        assertTrue(SettingsStore.readDrawerAlphabetIndex(wrongAlphabet))

        val valid = mutablePreferencesOf(
            intPreferencesKey("review_threshold_days") to 90,
            androidx.datastore.preferences.core.booleanPreferencesKey("drawer_alphabet_index") to false,
        )
        assertEquals(90, SettingsStore.readReviewThresholdDays(valid))
        assertFalse(SettingsStore.readDrawerAlphabetIndex(valid))

        val custom = mutablePreferencesOf(intPreferencesKey("review_threshold_days") to 45)
        assertEquals(45, SettingsStore.readReviewThresholdDays(custom))
        val outOfRange = mutablePreferencesOf(intPreferencesKey("review_threshold_days") to 6)
        assertEquals(60, SettingsStore.readReviewThresholdDays(outOfRange))
    }

    @Test
    fun evictionKeepsTimerEntriesAndOldestLastUsedRecords() {
        val records = LinkedHashMap<String, ReviewRecord>()
        records["p.Timer/.Main"] = ReviewRecord(
            lastUsedAt = 1_900_000_000_000L,
            snoozeUntil = 1_900_000_000_000L,
        )
        for (index in 0 until AppReviewCodec.MAX_ENTRIES + 4) {
            records["p.C${index.toString().padStart(4, '0')}/.Main"] =
                ReviewRecord(lastUsedAt = 1_700_000_000_000L + index)
        }
        val encoded = AppReviewCodec.encode(records)
        val decoded = AppReviewCodec.decode(encoded)
        assertEquals(AppReviewCodec.MAX_ENTRIES, decoded.size)
        assertTrue(decoded.containsKey("p.Timer/.Main"))
        assertTrue(decoded.containsKey("p.C0000/.Main"))
        assertFalse(decoded.containsKey("p.C${(AppReviewCodec.MAX_ENTRIES + 3).toString().padStart(4, '0')}/.Main"))

        val pruned = AppReviewLogic.pruneRecords(records, records.keys)
        assertEquals(AppReviewLogic.MAX_RECORDS, pruned.size)
        assertTrue(pruned.containsKey("p.Timer/.Main"))
        assertTrue(pruned.containsKey("p.C0000/.Main"))
    }
}
