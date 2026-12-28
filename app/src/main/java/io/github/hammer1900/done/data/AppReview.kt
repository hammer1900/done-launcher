// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

import java.time.Instant
import java.util.TimeZone

/**
 * Per-component app-review state stored in schema v7 `review_state`.
 *
 * - `lastUsedAt`: last foreground open observed by Done (or a historical seed)
 * - `snoozeUntil`: review snooze (`Not now`) or hidden re-check time
 * - `hiddenAt`: set only when the app was hidden from review (never manual hide)
 */
data class ReviewRecord(
    val lastUsedAt: Long? = null,
    val snoozeUntil: Long? = null,
    val hiddenAt: Long? = null,
) {
    val isEmpty: Boolean
        get() = lastUsedAt == null && snoozeUntil == null && hiddenAt == null
}

data class ReviewApp(
    val component: String,
    val packageName: String,
    val label: String,
    val firstInstallTime: Long,
)

/** JSON codec for `review_state` (schema v7); malformed values decode entry-locally. */
object AppReviewCodec {
    const val MAX_ENTRIES = 1000

    fun encode(records: Map<String, ReviewRecord>): String {
        val entries = records.entries
            .filter { it.key.isNotBlank() && !it.value.isEmpty }
            .sortedWith(evictionOrder())
            .take(MAX_ENTRIES)
        return entries.joinToString(separator = ",", prefix = "{", postfix = "}") { (component, record) ->
            val fields = ArrayList<String>(3)
            record.lastUsedAt?.let { fields += "\"lastUsedAt\":$it" }
            record.snoozeUntil?.let { fields += "\"snoozeUntil\":$it" }
            record.hiddenAt?.let { fields += "\"hiddenAt\":$it" }
            "${MiniJson.quote(component)}:{${fields.joinToString(",")}}"
        }
    }

    fun decode(raw: String?): Map<String, ReviewRecord> {
        if (raw.isNullOrBlank()) return emptyMap()
        return try {
            val obj = MiniJson.parse(raw.trim()) as? Map<*, *> ?: return emptyMap()
            val result = LinkedHashMap<String, ReviewRecord>()
            for ((key, value) in obj) {
                if (result.size >= MAX_ENTRIES) break
                val component = key as? String ?: continue
                if (component.isBlank()) continue
                val fields = value as? Map<*, *> ?: continue
                val record = ReviewRecord(
                    lastUsedAt = timestamp(fields["lastUsedAt"]),
                    snoozeUntil = timestamp(fields["snoozeUntil"]),
                    hiddenAt = timestamp(fields["hiddenAt"]),
                )
                if (!record.isEmpty) result[component] = record
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun timestamp(value: Any?): Long? {
        val number = value as? Number ?: return null
        val d = number.toDouble()
        if (!d.isFinite() || d <= 0.0 || d > Long.MAX_VALUE.toDouble()) return null
        val millis = d.toLong()
        return millis.takeIf { it > 0L }
    }

    /**
     * Eviction order for the 1,000-entry cap: keep entries with active
     * snooze/hidden timers first, then keep the oldest last-used records
     * (the ones most likely to surface), dropping the most recently used first.
     */
    fun evictionOrder(): Comparator<Map.Entry<String, ReviewRecord>> =
        compareBy<Map.Entry<String, ReviewRecord>> {
            if (it.value.snoozeUntil != null || it.value.hiddenAt != null) 0 else 1
        }
            .thenBy { it.value.lastUsedAt ?: Long.MAX_VALUE }
            .thenBy { it.key }
}

/**
 * Pure app-review rules (no Android dependencies) so JVM tests can cover the
 * thresholds, state machine and clock edge cases.
 */
object AppReviewLogic {
    const val DAY_MS = 24L * 60L * 60L * 1000L
    const val GRACE_MS = 7L * DAY_MS
    const val NEW_APP_THRESHOLD_MS = 30L * DAY_MS
    const val DEFAULT_THRESHOLD_DAYS = 60
    const val MIN_THRESHOLD_DAYS = 7
    const val MAX_THRESHOLD_DAYS = 365
    val THRESHOLD_DAYS_OPTIONS = listOf(30, 60, 90)
    const val LAST_USED_THRESHOLD_MS = 60L * DAY_MS
    const val SNOOZE_MS = 30L * DAY_MS
    const val SAMPLE_THROTTLE_MS = 6L * 60L * 60L * 1000L
    const val GAP_GUARD_MS = 72L * 60L * 60L * 1000L
    const val SAMPLE_LOOKBACK_MS = 7L * DAY_MS
    const val USAGE_STATS_WINDOW_MS = 62L * DAY_MS
    const val MAX_RECORDS = AppReviewCodec.MAX_ENTRIES

    /**
     * Accepts the quick presets and custom 7–365 day values; absent,
     * malformed or out-of-range values fall back to 60.
     */
    fun normalizeThresholdDays(days: Int?): Int =
        if (days != null && days in MIN_THRESHOLD_DAYS..MAX_THRESHOLD_DAYS) {
            days
        } else {
            DEFAULT_THRESHOLD_DAYS
        }

    enum class MetaKind { LAST_USED, SINCE_INSTALL, NO_OPENS_SEEN }

    data class ReviewItem(
        val component: String,
        val label: String,
        val kind: MetaKind,
        val days: Int,
        val stillHidden: Boolean,
    )

    data class ReviewView(
        val warmingUp: Boolean,
        val items: List<ReviewItem>,
    )

    /**
     * Evaluates which apps are due for review. Never claims anything outside
     * the observed tracking window (`effectiveStart = max(enabledAt, trackingSince)`).
     */
    fun evaluate(
        apps: List<ReviewApp>,
        hidden: Set<String>,
        enabledAt: Long,
        trackingSince: Long,
        records: Map<String, ReviewRecord>,
        now: Long,
        zone: TimeZone,
        thresholdDays: Int = DEFAULT_THRESHOLD_DAYS,
    ): ReviewView {
        val effectiveStart = maxOf(enabledAt, trackingSince)
        if (effectiveStart <= 0L || now < effectiveStart) {
            return ReviewView(warmingUp = true, items = emptyList())
        }
        if (now < effectiveStart + GRACE_MS) {
            return ReviewView(warmingUp = true, items = emptyList())
        }
        val thresholdMs = normalizeThresholdDays(thresholdDays) * DAY_MS
        val items = ArrayList<ReviewItem>()
        for (app in apps) {
            val record = records[app.component] ?: ReviewRecord()
            val isHidden = app.component in hidden
            if (isHidden) {
                val hiddenAt = record.hiddenAt ?: continue
                val recheckAt = record.snoozeUntil ?: (hiddenAt + SNOOZE_MS)
                if (now < recheckAt) continue
                val meta = baseMeta(app, record, effectiveStart, now, zone)
                items += ReviewItem(
                    component = app.component,
                    label = app.label,
                    kind = meta.first,
                    days = meta.second,
                    stillHidden = true,
                )
                continue
            }
            if (record.snoozeUntil != null && now < record.snoozeUntil) continue
            val observed = record.lastUsedAt?.takeIf { it in effectiveStart..now }
            val installedAfterTracking = app.firstInstallTime > effectiveStart && app.firstInstallTime <= now
            when {
                observed != null -> {
                    if (now >= observed + thresholdMs) {
                        items += ReviewItem(
                            component = app.component,
                            label = app.label,
                            kind = MetaKind.LAST_USED,
                            days = daysBetween(observed, now, zone),
                            stillHidden = false,
                        )
                    }
                }
                installedAfterTracking -> {
                    if (now >= app.firstInstallTime + NEW_APP_THRESHOLD_MS) {
                        items += ReviewItem(
                            component = app.component,
                            label = app.label,
                            kind = MetaKind.SINCE_INSTALL,
                            days = daysBetween(app.firstInstallTime, now, zone),
                            stillHidden = false,
                        )
                    }
                }
                else -> {
                    if (now >= effectiveStart + thresholdMs) {
                        items += ReviewItem(
                            component = app.component,
                            label = app.label,
                            kind = MetaKind.NO_OPENS_SEEN,
                            days = daysBetween(effectiveStart, now, zone),
                            stillHidden = false,
                        )
                    }
                }
            }
        }
        return ReviewView(
            warmingUp = false,
            items = items.sortedWith(
                compareByDescending<ReviewItem> { it.days }
                    .thenBy { it.label.lowercase() },
            ),
        )
    }

    private fun baseMeta(
        app: ReviewApp,
        record: ReviewRecord,
        effectiveStart: Long,
        now: Long,
        zone: TimeZone,
    ): Pair<MetaKind, Int> {
        val observed = record.lastUsedAt?.takeIf { it in effectiveStart..now }
        return when {
            observed != null -> MetaKind.LAST_USED to daysBetween(observed, now, zone)
            app.firstInstallTime > effectiveStart && app.firstInstallTime <= now ->
                MetaKind.SINCE_INSTALL to daysBetween(app.firstInstallTime, now, zone)
            else -> MetaKind.NO_OPENS_SEEN to daysBetween(effectiveStart, now, zone)
        }
    }

    /** True when a sample should be skipped because the throttle window has not elapsed. */
    fun isThrottled(lastSampleAt: Long, now: Long): Boolean =
        lastSampleAt > 0L && now >= lastSampleAt && now - lastSampleAt < SAMPLE_THROTTLE_MS

    /** True when a long gap or clock rollback means tracking must restart from now. */
    fun needsTrackingReset(lastSampleAt: Long, now: Long): Boolean =
        lastSampleAt > 0L && (lastSampleAt > now || now - lastSampleAt > GAP_GUARD_MS)

    /**
     * Merges observed package foreground timestamps into per-component records.
     * Opens older than the current tracking start are ignored; a newly observed
     * open updates lastUsedAt and clears review snooze/hidden-return timers
     * (use elsewhere cancels escalation) without touching hidden state.
     */
    fun mergeObserved(
        apps: List<ReviewApp>,
        records: Map<String, ReviewRecord>,
        observedByPackage: Map<String, Long>,
        trackingSince: Long,
        now: Long,
    ): Map<String, ReviewRecord> {
        val byComponent = apps.associateBy { it.component }
        val result = LinkedHashMap<String, ReviewRecord>()
        for ((component, record) in records) {
            if (component in byComponent && !record.isEmpty) result[component] = record
        }
        for (app in apps) {
            val observed = observedByPackage[app.packageName]
                ?.takeIf { it in trackingSince..now }
                ?: continue
            val existing = result[app.component]
            if (existing == null) {
                result[app.component] = ReviewRecord(lastUsedAt = observed)
            } else {
                val previous = existing.lastUsedAt
                if (previous == null || observed > previous) {
                    result[app.component] = existing.copy(
                        lastUsedAt = observed,
                        snoozeUntil = null,
                        hiddenAt = null,
                    )
                }
            }
        }
        return result.filterValues { !it.isEmpty }
    }

    /** Keeps only records for currently installed components, capped deterministically. */
    fun pruneRecords(
        records: Map<String, ReviewRecord>,
        validComponents: Set<String>,
    ): Map<String, ReviewRecord> {
        val filtered = records.filter { (component, record) ->
            component in validComponents && !record.isEmpty
        }
        if (filtered.size <= MAX_RECORDS) return filtered
        return filtered.entries
            .sortedWith(AppReviewCodec.evictionOrder())
            .take(MAX_RECORDS)
            .associate { it.key to it.value }
    }

    fun daysBetween(fromMillis: Long, toMillis: Long, zone: TimeZone): Int {
        if (toMillis <= fromMillis) return 0
        val zoneId = zone.toZoneId()
        val fromDay = Instant.ofEpochMilli(fromMillis).atZone(zoneId).toLocalDate().toEpochDay()
        val toDay = Instant.ofEpochMilli(toMillis).atZone(zoneId).toLocalDate().toEpochDay()
        return (toDay - fromDay).coerceAtLeast(0L).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    }
}
