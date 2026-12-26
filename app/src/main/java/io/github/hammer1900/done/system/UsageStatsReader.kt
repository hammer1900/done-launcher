// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.system

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import io.github.hammer1900.done.data.AppReviewLogic
import io.github.hammer1900.done.data.TimeInterval
import io.github.hammer1900.done.data.mergedForegroundMillis
import java.util.Calendar

sealed interface LastUsedSample {
    data object Unavailable : LastUsedSample
    data class Available(val lastUsedByPackage: Map<String, Long>) : LastUsedSample
}

object UsageStatsReader {

    fun hasAccess(context: Context): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName,
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun openSettings(context: Context): Boolean {
        return try {
            context.startActivity(
                Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    /** Returns today's merged foreground milliseconds, or null when usage access is missing. */
    fun todayForegroundMillis(context: Context, nowMillis: Long = System.currentTimeMillis()): Long? {
        if (!hasAccess(context)) return null
        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return null
        val dayStart = startOfLocalDay(nowMillis)
        val events = try {
            manager.queryEvents(dayStart, nowMillis)
        } catch (_: Exception) {
            return null
        }
        val active = HashMap<String, Long>()
        val intervals = ArrayList<TimeInterval>()
        val event = UsageEvents.Event()
        try {
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val pkg = event.packageName ?: continue
                if (pkg == context.packageName) continue
                when (event.eventType) {
                    UsageEvents.Event.ACTIVITY_RESUMED,
                    UsageEvents.Event.MOVE_TO_FOREGROUND -> active[pkg] = event.timeStamp
                    UsageEvents.Event.ACTIVITY_PAUSED,
                    UsageEvents.Event.MOVE_TO_BACKGROUND -> {
                        val start = active.remove(pkg)
                        if (start != null && event.timeStamp > start) {
                            intervals += TimeInterval(start, event.timeStamp)
                        }
                    }
                }
            }
        } catch (_: Exception) {
            // Keep whatever was read before a malformed event stream.
        }
        for ((_, start) in active) {
            if (nowMillis > start) intervals += TimeInterval(start, nowMillis)
        }
        return mergedForegroundMillis(intervals, dayStart, nowMillis)
    }

    /**
     * Best-effort last-used timestamps for foreground events since
     * [sinceMillis] (recent events, capped at a 7-day lookback) plus aggregated
     * `queryUsageStats(INTERVAL_DAILY)` seed/fallback over the last 62 days.
     * Returns [LastUsedSample.Unavailable] when access is missing or revoked;
     * an empty map means the device reported no usable events, not "unused".
     */
    fun sampleLastUsed(
        context: Context,
        sinceMillis: Long,
        nowMillis: Long = System.currentTimeMillis(),
    ): LastUsedSample {
        if (!hasAccess(context)) return LastUsedSample.Unavailable
        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return LastUsedSample.Unavailable
        val ownPackage = context.packageName
        val best = HashMap<String, Long>()
        fun record(pkg: String?, timeStamp: Long) {
            if (pkg.isNullOrBlank() || pkg == ownPackage) return
            if (timeStamp <= 0L || timeStamp > nowMillis) return
            val existing = best[pkg]
            if (existing == null || timeStamp > existing) best[pkg] = timeStamp
        }
        var eventsRead = false
        var statsRead = false
        try {
            val eventStart = maxOf(sinceMillis, nowMillis - AppReviewLogic.SAMPLE_LOOKBACK_MS)
            if (eventStart < nowMillis) {
                val events = manager.queryEvents(eventStart, nowMillis)
                val event = UsageEvents.Event()
                while (events.hasNextEvent()) {
                    events.getNextEvent(event)
                    when (event.eventType) {
                        UsageEvents.Event.ACTIVITY_RESUMED,
                        UsageEvents.Event.MOVE_TO_FOREGROUND -> record(event.packageName, event.timeStamp)
                    }
                }
            }
            eventsRead = true
        } catch (_: SecurityException) {
            return LastUsedSample.Unavailable
        } catch (_: Exception) {
            // Keep whatever aggregated stats can still provide.
        }
        try {
            val statsStart = nowMillis - AppReviewLogic.USAGE_STATS_WINDOW_MS
            val stats = manager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                statsStart,
                nowMillis,
            ) ?: emptyList()
            for (stat in stats) {
                record(stat.packageName, stat.lastTimeUsed)
            }
            statsRead = true
        } catch (_: SecurityException) {
            return LastUsedSample.Unavailable
        } catch (_: Exception) {
            // Empty best map is still "no events", never "unused".
        }
        if (!eventsRead && !statsRead) return LastUsedSample.Unavailable
        return LastUsedSample.Available(best)
    }

    fun startOfLocalDay(nowMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

}
