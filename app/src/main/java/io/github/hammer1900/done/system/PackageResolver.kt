// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.system

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.app.role.RoleManager
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.os.Build
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import io.github.hammer1900.done.data.AppCategory
import io.github.hammer1900.done.data.CategoryMapper
import io.github.hammer1900.done.data.LauncherApp
import io.github.hammer1900.done.data.ResolvedShortcut
import androidx.core.net.toUri
import io.github.hammer1900.done.data.ShortcutKind
import io.github.hammer1900.done.data.StoredShortcut

object PackageResolver {

    private fun queryActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
    }

    private fun resolveActivity(pm: PackageManager, intent: Intent): ResolveInfo? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.resolveActivity(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.resolveActivity(intent, 0)
        }
    }

    fun loadLauncherApps(context: Context): List<LauncherApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val ownPackage = context.packageName
        return queryActivities(pm, intent)
            .asSequence()
            .mapNotNull { info ->
                val activity = info.activityInfo ?: return@mapNotNull null
                if (activity.packageName == ownPackage) return@mapNotNull null
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                    .ifEmpty { activity.packageName }
                val firstInstallTime = try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getPackageInfo(activity.packageName, PackageManager.PackageInfoFlags.of(0)).firstInstallTime
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getPackageInfo(activity.packageName, 0).firstInstallTime
                    }
                } catch (_: Exception) {
                    0L
                }
                LauncherApp(
                    component = ComponentName(activity.packageName, activity.name).flattenToString(),
                    label = label,
                    packageName = activity.packageName,
                    autoCategory = CategoryMapper.fromAndroidCategory(activity.applicationInfo.category),
                    firstInstallTime = firstInstallTime,
                )
            }
            .distinctBy { it.component }
            .toList()
    }

    fun resolveDefaultShortcuts(context: Context): List<ResolvedShortcut> {
        val requests = listOf(
            ShortcutKind.CAMERA to Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA),
            ShortcutKind.SETTINGS to Intent(Settings.ACTION_SETTINGS),
            ShortcutKind.PHONE to Intent(Intent.ACTION_DIAL),
        )
        val pm = context.packageManager
        val ownPackage = context.packageName
        return requests.mapNotNull { (kind, intent) ->
            val info = resolveActivity(pm, intent) ?: return@mapNotNull null
            val activity = info.activityInfo ?: return@mapNotNull null
            if (activity.packageName == ownPackage) return@mapNotNull null
            ResolvedShortcut(
                kind = kind,
                component = ComponentName(activity.packageName, activity.name).flattenToString(),
                action = intent.action,
            )
        }
    }

    fun resolveStoredShortcuts(
        context: Context,
        stored: List<StoredShortcut>,
        launcherApps: List<LauncherApp>,
    ): List<ResolvedShortcut> {
        val byComponent = launcherApps.associateBy { it.component }
        val pm = context.packageManager
        return stored.mapNotNull { item ->
            val app = byComponent[item.component]
            val label = if (item.kind == ShortcutKind.APP) {
                app?.label ?: return@mapNotNull null
            } else {
                val componentName = ComponentName.unflattenFromString(item.component) ?: return@mapNotNull null
                val exists = try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        pm.getActivityInfo(componentName, PackageManager.ComponentInfoFlags.of(0))
                    } else {
                        @Suppress("DEPRECATION")
                        pm.getActivityInfo(componentName, 0)
                    }
                    true
                } catch (_: Exception) {
                    false
                }
                if (!exists) return@mapNotNull null
                app?.label
            }
            ResolvedShortcut(
                kind = item.kind,
                component = item.component,
                action = item.action,
                label = label,
                icon = item.icon,
            )
        }
    }

    fun canUninstall(context: Context, packageName: String): Boolean {
        if (packageName == context.packageName) return false
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getApplicationInfo(packageName, 0)
            }
            (info.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0
        } catch (_: Exception) {
            false
        }
    }

    fun resolveSeedHomeApps(context: Context, launcherApps: List<LauncherApp>): List<String> {
        val pm = context.packageManager
        val phoneIntent = Intent(Intent.ACTION_DIAL)
        val messagesIntent = Intent(Intent.ACTION_SENDTO, "smsto:".toUri())
        val phonePackage = resolveActivity(pm, phoneIntent)?.activityInfo?.packageName
        val messagesPackage = resolveActivity(pm, messagesIntent)?.activityInfo?.packageName
        val candidates = listOf(phonePackage, messagesPackage).filterNotNull()
        return candidates.distinct().mapNotNull { pkg ->
            launcherApps.firstOrNull { it.packageName == pkg }?.component
        }.distinct()
    }

    fun isDefaultHome(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java) ?: return false
            return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        }
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val info = resolveActivity(context.packageManager, intent) ?: return false
        return info.activityInfo?.packageName == context.packageName
    }

    fun launchIntent(context: Context, intent: Intent): Boolean {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }

    private fun launchLauncherAppMatching(context: Context, keywords: List<String>): Boolean {
        val pm = context.packageManager
        val ownPackage = context.packageName
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        for (keyword in keywords) {
            val match = queryActivities(pm, intent).firstOrNull { info ->
                val activity = info.activityInfo ?: return@firstOrNull false
                if (activity.packageName == ownPackage) return@firstOrNull false
                val label = info.loadLabel(pm)?.toString().orEmpty()
                activity.packageName.contains(keyword, ignoreCase = true) ||
                    label.contains(keyword, ignoreCase = true)
            } ?: continue
            val activity = match.activityInfo ?: continue
            val component = ComponentName(activity.packageName, activity.name).flattenToString()
            if (launchComponent(context, component)) return true
        }
        return false
    }

    fun launchClock(context: Context): Boolean {
        if (launchIntent(context, Intent(AlarmClock.ACTION_SHOW_ALARMS))) return true
        return launchLauncherAppMatching(context, listOf("deskclock", "clock"))
    }

    fun launchCalendar(context: Context, nowMillis: Long): Boolean {
        val view = Intent(Intent.ACTION_VIEW, "content://com.android.calendar/time/$nowMillis".toUri())
        if (launchIntent(context, view)) return true
        return launchLauncherAppMatching(context, listOf("calendar"))
    }

    fun launchWeather(context: Context): Boolean =
        launchLauncherAppMatching(context, listOf("weather"))

    fun launchComponent(context: Context, component: String, action: String? = null): Boolean {
        val componentName = ComponentName.unflattenFromString(component) ?: return false
        val intent = if (action != null) {
            Intent(action).setComponent(componentName)
        } else {
            Intent().setComponent(componentName)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        } catch (_: Exception) {
            false
        }
    }
}
