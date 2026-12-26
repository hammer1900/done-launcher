// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

sealed interface DrawerChipSelection {
    data object All : DrawerChipSelection
    data object New : DrawerChipSelection
    data class Category(val id: String) : DrawerChipSelection
}

/**
 * Pure New-chip rules: apps installed within 48 h and not explicitly placed in
 * a category. Derived from firstInstallTime only; no persisted state.
 */
object NewAppLogic {
    const val WINDOW_MS = 48L * 60L * 60L * 1000L

    /**
     * New means firstInstallTime > 0 and 0 <= now - firstInstallTime < 48 h:
     * exactly 48 h is out, exactly now is in. Any category_overrides entry
     * (including an explicit Other override) ends New; clock skew is not New.
     */
    fun isNew(firstInstallTime: Long, hasCategoryOverride: Boolean, now: Long): Boolean {
        if (hasCategoryOverride) return false
        if (firstInstallTime <= 0L) return false
        val age = now - firstInstallTime
        return age in 0L until WINDOW_MS
    }

    /**
     * Visible apps (already in drawer collator order) filtered to New, newest
     * install first; equal install times keep the input (label) order.
     */
    fun newApps(
        apps: List<LauncherApp>,
        now: Long,
        hasCategoryOverride: (String) -> Boolean,
    ): List<LauncherApp> = apps
        .filter { isNew(it.firstInstallTime, hasCategoryOverride(it.component), now) }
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
