// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

data class LauncherApp(
    val component: String,
    val label: String,
    val packageName: String,
    val originalLabel: String? = null,
    val autoCategory: AppCategory = AppCategory.OTHER,
    val firstInstallTime: Long = 0L,
)

data class AppCategoryDef(
    val id: String,
    val name: String,
)

object CategoryIds {
    const val GAMES = "games"
    const val SOCIAL = "social"
    const val PRODUCTIVITY = "productivity"
    const val MEDIA = "media"
    const val OTHER = "other"

    val builtIns = listOf(GAMES, SOCIAL, PRODUCTIVITY, MEDIA, OTHER)
    val builtInSet: Set<String> = builtIns.toSet()
    const val CUSTOM_PREFIX = "custom-"

    fun isBuiltIn(id: String): Boolean = id in builtInSet

    fun newCustomId(): String =
        CUSTOM_PREFIX + java.util.UUID.randomUUID().toString()
}

enum class CategoryView(val storageValue: String) {
    NONE("none"),
    CHIPS("chips"),

    /** Hidden legacy value kept for stored-data tolerance; decodes as CHIPS. */
    LIST("list");

    companion object {
        val DEFAULT = CHIPS

        fun fromStorage(value: String?): CategoryView = when (value) {
            NONE.storageValue -> NONE
            CHIPS.storageValue, LIST.storageValue -> CHIPS
            else -> DEFAULT
        }

        /** Schema v5 migration rule: keep only explicit none; everything else becomes chips. */
        fun migratedStorageValue(value: String?): String =
            if (value == NONE.storageValue) NONE.storageValue else CHIPS.storageValue
    }
}

enum class CategoryNameError { BLANK, TOO_LONG, RESERVED, DUPLICATE }

const val MAX_CATEGORY_NAME_LENGTH = 24

fun validateCategoryName(
    raw: String,
    existing: List<AppCategoryDef>,
    ignoreId: String? = null,
): CategoryNameError? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return CategoryNameError.BLANK
    if (trimmed.length > MAX_CATEGORY_NAME_LENGTH) return CategoryNameError.TOO_LONG
    val normalized = normalizeSearch(trimmed).trim()
    if (normalized == normalizeSearch("New").trim()) return CategoryNameError.RESERVED
    if (existing.any { it.id != ignoreId && normalizeSearch(it.name).trim() == normalized }) {
        return CategoryNameError.DUPLICATE
    }
    return null
}

enum class AppCategory(val storageValue: String) {
    GAMES("games"),
    SOCIAL("social"),
    PRODUCTIVITY("productivity"),
    MEDIA("media"),
    OTHER("other");

    companion object {
        fun fromStorage(value: String?): AppCategory? =
            entries.firstOrNull { it.storageValue == value }
    }
}

object CategoryMapper {
    // Android ApplicationInfo.CATEGORY_* constants (verified against API 36 android.jar; API 26+).
    const val ANDROID_UNDEFINED = -1
    const val ANDROID_GAME = 0
    const val ANDROID_AUDIO = 1
    const val ANDROID_VIDEO = 2
    const val ANDROID_IMAGE = 3
    const val ANDROID_SOCIAL = 4
    const val ANDROID_NEWS = 5
    const val ANDROID_MAPS = 6
    const val ANDROID_PRODUCTIVITY = 7
    const val ANDROID_ACCESSIBILITY = 8

    fun fromAndroidCategory(category: Int): AppCategory = when (category) {
        ANDROID_GAME -> AppCategory.GAMES
        ANDROID_SOCIAL -> AppCategory.SOCIAL
        ANDROID_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
        ANDROID_AUDIO, ANDROID_VIDEO, ANDROID_IMAGE, ANDROID_NEWS, ANDROID_MAPS -> AppCategory.MEDIA
        else -> AppCategory.OTHER
    }
}

enum class ShortcutKind { CAMERA, SETTINGS, PHONE, APP }

/** Stable tokens for the closed shortcut icon picker set; order is display order. */
enum class ShortcutIcon(val token: String) {
    CAMERA("camera"),
    PHONE("phone"),
    MESSAGES("messages"),
    BROWSER("browser"),
    MUSIC("music"),
    IMAGE("image"),
    VIDEO("video"),
    GAMES("games"),
    CALENDAR("calendar"),
    CLOCK("clock"),
    WEATHER("weather"),
    MAPS("maps"),
    MAIL("mail"),
    NOTES("notes"),
    FILES("files"),
    SETTINGS("settings");

    companion object {
        fun fromToken(token: String?): ShortcutIcon? =
            if (token == null) null else entries.firstOrNull { it.token == token }
    }
}

data class StoredShortcut(
    val component: String,
    val action: String? = null,
    val kind: ShortcutKind = ShortcutKind.APP,
    /** Raw stored token; unknown/blank values are preserved and resolve to Default at render. */
    val icon: String? = null,
)

data class ResolvedShortcut(
    val kind: ShortcutKind,
    val component: String,
    val action: String?,
    val label: String? = null,
    /** Raw stored token; may be unknown/blank (renders as the kind's default glyph). */
    val icon: String? = null,
)

data class WeatherReading(
    val tempC: Int,
    val code: Int,
    val fetchedAt: Long,
)

enum class FontFamilyOption(val storageValue: String) {
    SYSTEM("system"),
    POPPINS("poppins");

    companion object {
        fun fromStorage(value: String?): FontFamilyOption =
            entries.firstOrNull { it.storageValue == value } ?: SYSTEM
    }
}

enum class FontSizeOption(val multiplier: Float, val storageValue: String) {
    X08(0.8f, "0.8"),
    X09(0.9f, "0.9"),
    X10(1.0f, "1.0"),
    X11(1.1f, "1.1"),
    X12(1.2f, "1.2"),
    X13(1.3f, "1.3"),
    X14(1.4f, "1.4");

    companion object {
        val DEFAULT = X10

        fun fromStorage(value: String?): FontSizeOption {
            val parsed = value?.toFloatOrNull() ?: return DEFAULT
            return entries.firstOrNull { kotlin.math.abs(it.multiplier - parsed) < 0.001f } ?: DEFAULT
        }
    }
}

enum class HomeAlignment(val storageValue: String) {
    LEFT("left"),
    CENTER("center"),
    RIGHT("right");

    companion object {
        val DEFAULT = LEFT

        fun fromStorage(value: String?): HomeAlignment =
            entries.firstOrNull { it.storageValue == value } ?: DEFAULT
    }
}

sealed interface GestureTarget {
    data object Off : GestureTarget
    data object Notes : GestureTarget
    data class App(val component: String) : GestureTarget
}

enum class HidePlacement { SWIPE_LEFT, SWIPE_RIGHT, HOME_APPS, RIGHT_SHORTCUTS }
