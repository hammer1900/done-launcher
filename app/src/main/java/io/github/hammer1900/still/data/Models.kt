// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.data

data class LauncherApp(
    val component: String,
    val label: String,
    val packageName: String,
    val originalLabel: String? = null,
    val autoCategory: AppCategory = AppCategory.OTHER,
)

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

data class StoredShortcut(
    val component: String,
    val action: String? = null,
    val kind: ShortcutKind = ShortcutKind.APP,
)

data class ResolvedShortcut(
    val kind: ShortcutKind,
    val component: String,
    val action: String?,
    val label: String? = null,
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
