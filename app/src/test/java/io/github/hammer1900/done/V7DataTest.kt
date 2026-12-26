// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done

import io.github.hammer1900.done.data.AppReviewCodec
import io.github.hammer1900.done.data.ReviewRecord
import io.github.hammer1900.done.data.SettingsStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class V7DataTest {

    @Test
    fun schemaVersionIsSeven() {
        assertEquals(7, SettingsStore.SCHEMA_VERSION)
    }

    @Test
    fun codecRoundTripsRecordsAndDropsEmptyEntries() {
        val records = mapOf(
            "p.A/.Main" to ReviewRecord(
                lastUsedAt = 1_700_000_000_000L,
                snoozeUntil = 1_700_100_000_000L,
                hiddenAt = 1_699_000_000_000L,
            ),
            "p.B/.Main" to ReviewRecord(lastUsedAt = 1_700_200_000_000L),
            "p.Empty/.Main" to ReviewRecord(),
        )
        val encoded = AppReviewCodec.encode(records)
        assertTrue(encoded.contains("\"lastUsedAt\":1700000000000"))
        assertTrue(encoded.contains("\"snoozeUntil\":1700100000000"))
        assertTrue(encoded.contains("\"hiddenAt\":1699000000000"))
        assertEquals(
            mapOf(
                "p.A/.Main" to records.getValue("p.A/.Main"),
                "p.B/.Main" to records.getValue("p.B/.Main"),
            ),
            AppReviewCodec.decode(encoded),
        )
    }

    @Test
    fun decodeHandlesMissingMalformedAndEntryLocalBadFields() {
        assertEquals(emptyMap<String, ReviewRecord>(), AppReviewCodec.decode(null))
        assertEquals(emptyMap<String, ReviewRecord>(), AppReviewCodec.decode(""))
        assertEquals(emptyMap<String, ReviewRecord>(), AppReviewCodec.decode("not json"))
        assertEquals(emptyMap<String, ReviewRecord>(), AppReviewCodec.decode("[]"))
        val decoded = AppReviewCodec.decode(
            """{
              "p.A/.Main":{"lastUsedAt":1700000000000,"snoozeUntil":"bad","hiddenAt":-5,"extra":true},
              "p.B/.Main":{"lastUsedAt":0,"snoozeUntil":null},
              "p.C/.Main":{"lastUsedAt":1e30},
              "p.D/.Main":[1,2,3],
              "":{"lastUsedAt":1700000000000},
              "p.E/.Main":{"lastUsedAt":1700000000001,"unknown":9}
            }""",
        )
        assertEquals(
            mapOf(
                "p.A/.Main" to ReviewRecord(lastUsedAt = 1_700_000_000_000L),
                "p.E/.Main" to ReviewRecord(lastUsedAt = 1_700_000_000_001L),
            ),
            decoded,
        )
    }

    @Test
    fun encodeAndDecodeCapAtMaximumEntries() {
        val many = (0 until AppReviewCodec.MAX_ENTRIES + 9).associate { index ->
            "p.C${index.toString().padStart(4, '0')}/.Main" to ReviewRecord(lastUsedAt = 1_700_000_000_000L + index)
        }
        val encoded = AppReviewCodec.encode(many)
        val decoded = AppReviewCodec.decode(encoded)
        assertEquals(AppReviewCodec.MAX_ENTRIES, decoded.size)
        assertEquals(
            "p.C0000/.Main",
            decoded.keys.first(),
        )
        val rawMany = buildString {
            append('{')
            for (index in 0 until AppReviewCodec.MAX_ENTRIES + 9) {
                if (index > 0) append(',')
                append("\"p.D${index.toString().padStart(4, '0')}/.Main\":{\"lastUsedAt\":1700000000000}")
            }
            append('}')
        }
        assertEquals(AppReviewCodec.MAX_ENTRIES, AppReviewCodec.decode(rawMany).size)
    }
}
