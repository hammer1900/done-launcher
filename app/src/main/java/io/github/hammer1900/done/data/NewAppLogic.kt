// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

sealed interface DrawerChipSelection {
    data object All : DrawerChipSelection
    data object New : DrawerChipSelection
    data class Category(val id: String) : DrawerChipSelection
}

/**
 * Pure New-chip rules: apps installed within the configured window and not
 * explicitly placed in a category. Derived from firstInstallTime only; no
 * persisted per-app state.
 */
object NewAppLogic {
    const val HOUR_MS = 60L * 60L * 1000L
    const val DEFAULT_WINDOW_HOURS = 48
    const val MIN_WINDOW_HOURS = 1
    const val MAX_WINDOW_HOURS = 168
    val PRESET_WINDOW_HOURS = listOf(6, 12, 24, 48, 72, 168)
    const val WINDOW_MS = DEFAULT_WINDOW_HOURS * HOUR_MS

    /** Invalid, absent or out-of-range values fall back to the 48-hour default. */
    fun normalizeWindowHours(hours: Int?): Int =
        if (hours != null && hours in MIN_WINDOW_HOURS..MAX_WINDOW_HOURS) {
            hours
        } else {
            DEFAULT_WINDOW_HOURS
        }

    /**
     * New means firstInstallTime > 0 and 0 <= now - firstInstallTime < window:
     * exactly the window is out, exactly now is in. Any category_overrides
     * entry (including an explicit Other override) ends New; clock skew is not
     * New.
     */
    fun isNew(
        firstInstallTime: Long,
        hasCategoryOverride: Boolean,
        now: Long,
        windowMs: Long = WINDOW_MS,
    ): Boolean {
        if (hasCategoryOverride) return false
        if (firstInstallTime <= 0L) return false
        val age = now - firstInstallTime
        return age in 0L until windowMs
    }

    /**
     * Visible apps (already in drawer collator order) filtered to New, newest
     * install first; equal install times keep the input (label) order.
     */
    fun newApps(
        apps: List<LauncherApp>,
        now: Long,
        windowMs: Long = WINDOW_MS,
        hasCategoryOverride: (String) -> Boolean,
    ): List<LauncherApp> = apps
        .filter { isNew(it.firstInstallTime, hasCategoryOverride(it.component), now, windowMs) }
        .sortedByDescending { it.firstInstallTime }

    /** Effective drawer chip selection after view fallbacks. */
    fun effectiveSelection(
        selection: DrawerChipSelection,
        view: CategoryView,
        hasNewApps: Boolean,
        validCategoryIds: Set<String>,
    ): DrawerChipSelection = when {
        view == CategoryView.NONE -> DrawerChipSelection.All
        selection == DrawerChipSelection.New && !hasNewApps -> DrawerChipSelection.All
        selection is DrawerChipSelection.Category && selection.id !in validCategoryIds ->
            DrawerChipSelection.All
        else -> selection
    }

    /** True when the current list is flat alphabetical (rail-eligible). */
    fun isAlphabeticalList(
        selection: DrawerChipSelection,
        view: CategoryView,
        query: String,
        hasNewApps: Boolean,
        validCategoryIds: Set<String>,
    ): Boolean {
        if (query.isNotEmpty()) return false
        val effective = effectiveSelection(selection, view, hasNewApps, validCategoryIds)
        return effective == DrawerChipSelection.All
    }
}
