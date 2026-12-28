// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done

import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.mutablePreferencesOf
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.hammer1900.done.data.NewAppLogic
import io.github.hammer1900.done.data.SettingsSnapshot
import io.github.hammer1900.done.data.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Test

class V9DataTest {

    @Test
    fun schemaVersionIsNineAndDefaultsAreApplied() {
        assertEquals(9, SettingsStore.SCHEMA_VERSION)
        val snapshot = SettingsSnapshot(
            homeApps = null,
            setupSeen = false,
            weather = null,
            lockHintShown = false,
        )
        assertEquals(48, snapshot.newWindowHours)
        assertEquals(60, snapshot.reviewThresholdDays)
    }

    @Test
    fun newWindowHoursGuardReadsValidValuesAndFallsBackOnInvalidOrWrongType() {
        assertEquals(
            NewAppLogic.DEFAULT_WINDOW_HOURS,
            SettingsStore.readNewWindowHours(mutablePreferencesOf()),
        )
        assertEquals(
            NewAppLogic.DEFAULT_WINDOW_HOURS,
            SettingsStore.readNewWindowHours(
                mutablePreferencesOf(intPreferencesKey("new_window_hours") to 0),
            ),
        )
        assertEquals(
            NewAppLogic.DEFAULT_WINDOW_HOURS,
            SettingsStore.readNewWindowHours(
                mutablePreferencesOf(intPreferencesKey("new_window_hours") to 169),
            ),
        )
        assertEquals(
            NewAppLogic.DEFAULT_WINDOW_HOURS,
            SettingsStore.readNewWindowHours(
                mutablePreferencesOf(stringPreferencesKey("new_window_hours") to "48"),
            ),
        )
        assertEquals(
            6,
            SettingsStore.readNewWindowHours(
                mutablePreferencesOf(intPreferencesKey("new_window_hours") to 6),
            ),
        )
        assertEquals(
            168,
            SettingsStore.readNewWindowHours(
                mutablePreferencesOf(intPreferencesKey("new_window_hours") to 168),
            ),
        )
    }
}
