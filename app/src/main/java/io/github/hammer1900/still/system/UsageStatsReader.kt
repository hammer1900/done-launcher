// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.system

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import io.github.hammer1900.still.data.TimeInterval
import io.github.hammer1900.still.data.mergedForegroundMillis
import java.util.Calendar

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
