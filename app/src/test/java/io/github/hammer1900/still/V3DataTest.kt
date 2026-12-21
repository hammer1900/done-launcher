// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still

import io.github.hammer1900.still.data.AppCategory
import io.github.hammer1900.still.data.AppPrefsCodec
import io.github.hammer1900.still.data.CategoryMapper
import io.github.hammer1900.still.data.LauncherApp
import io.github.hammer1900.still.data.appMatchesSearch
import io.github.hammer1900.still.data.findUniqueExactAppMatch
import io.github.hammer1900.still.data.findUniqueSearchMatch
import io.github.hammer1900.still.data.isExactAppMatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class V3DataTest {

    private fun app(
        component: String,
        label: String,
        original: String? = null,
        category: AppCategory = AppCategory.OTHER,
    ) = LauncherApp(
        component = component,
        label = label,
        packageName = component.substringBefore('/'),
        originalLabel = original,
        autoCategory = category,
    )

    @Test
    fun categoryMapperMapsAndroidConstants() {
        assertEquals(AppCategory.GAMES, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_GAME))
        assertEquals(AppCategory.SOCIAL, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_SOCIAL))
        assertEquals(AppCategory.PRODUCTIVITY, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_PRODUCTIVITY))
        assertEquals(AppCategory.MEDIA, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_AUDIO))
        assertEquals(AppCategory.MEDIA, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_VIDEO))
        assertEquals(AppCategory.MEDIA, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_IMAGE))
        assertEquals(AppCategory.MEDIA, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_NEWS))
        assertEquals(AppCategory.MEDIA, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_MAPS))
        assertEquals(AppCategory.OTHER, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_UNDEFINED))
        assertEquals(AppCategory.OTHER, CategoryMapper.fromAndroidCategory(CategoryMapper.ANDROID_ACCESSIBILITY))
        assertEquals(AppCategory.OTHER, CategoryMapper.fromAndroidCategory(999))
    }

    @Test
    fun categoryStorageParsing() {
        assertEquals(AppCategory.GAMES, AppCategory.fromStorage("games"))
        assertEquals(AppCategory.OTHER, AppCategory.fromStorage("other"))
        assertNull(AppCategory.fromStorage("bogus"))
        assertNull(AppCategory.fromStorage(null))
    }

    @Test
    fun labelsCodecRoundTripsAndHandlesSpecialCharacters() {
        val labels = mapOf(
            "pkg/.App" to "Ursula",
            "pkg/.Quote" to "A \"quoted\" \\ name\nline",
            "pkg/.Emoji" to "アプリ",
        )
        val encoded = AppPrefsCodec.encodeLabels(labels)
        assertEquals(labels, AppPrefsCodec.decodeLabels(encoded))
        assertEquals(emptyMap<String, String>(), AppPrefsCodec.decodeLabels(null))
        assertEquals(emptyMap<String, String>(), AppPrefsCodec.decodeLabels(""))
        assertEquals(emptyMap<String, String>(), AppPrefsCodec.decodeLabels("not json"))
        assertEquals(emptyMap<String, String>(), AppPrefsCodec.decodeLabels("[]"))
        assertEquals(mapOf("a/.B" to "X"), AppPrefsCodec.decodeLabels("{\"a/.B\":\"  X  \",\"bad\":5}"))
    }

    @Test
    fun hiddenCodecRoundTripsAndHandlesMalformed() {
        val hidden = setOf("pkg/.A", "pkg/.B")
        assertEquals(hidden, AppPrefsCodec.decodeHidden(AppPrefsCodec.encodeHidden(hidden)))
        assertEquals(emptySet<String>(), AppPrefsCodec.decodeHidden(null))
        assertEquals(emptySet<String>(), AppPrefsCodec.decodeHidden(""))
        assertEquals(emptySet<String>(), AppPrefsCodec.decodeHidden("{bad"))
        assertEquals(emptySet<String>(), AppPrefsCodec.decodeHidden("{}"))
        assertEquals(setOf("ok/.X"), AppPrefsCodec.decodeHidden("[\"ok/.X\",\"\",4]"))
    }

    @Test
    fun categoryOverridesCodecRoundTripsAndIgnoresInvalid() {
        val overrides = mapOf(
            "pkg/.A" to AppCategory.SOCIAL.storageValue,
            "pkg/.B" to "custom-id",
        )
        assertEquals(overrides, AppPrefsCodec.decodeCategories(AppPrefsCodec.encodeCategories(overrides)))
        assertEquals(emptyMap<String, String>(), AppPrefsCodec.decodeCategories(null))
        assertEquals(emptyMap<String, String>(), AppPrefsCodec.decodeCategories("bad"))
        assertEquals(
            mapOf("pkg/.A" to AppCategory.GAMES.storageValue),
            AppPrefsCodec.decodeCategories("{\"pkg/.A\":\"games\",\"pkg/.B\":3,\"x\":3,\"\":\"other\"}"),
        )
    }

    @Test
    fun searchMatchesBothCustomAndOriginalDisplayLabel() {
        val renamed = app("pkg/.Code", label = "Ursula", original = "OpenCode")
        assertTrue(appMatchesSearch(renamed, "urs"))
        assertTrue(appMatchesSearch(renamed, "opencode"))
        assertTrue(appMatchesSearch(renamed, "code"))
        assertTrue(appMatchesSearch(app("pkg/.Phone", "Phone"), "phon"))
        assertFalse(appMatchesSearch(renamed, "zzz"))
        assertTrue(isExactAppMatch(renamed, "Ursula"))
        assertTrue(isExactAppMatch(renamed, "opencode"))
        assertFalse(isExactAppMatch(renamed, "Open"))
    }

    @Test
    fun uniqueExactMatchAcrossCustomAndOriginalNames() {
        val ursula = app("pkg/.Code", label = "Ursula", original = "OpenCode")
        val phone = app("pkg/.Phone", label = "Phone", original = "Phone")
        val apps = listOf(ursula, phone)
        assertEquals(ursula, findUniqueExactAppMatch(apps, "Ursula"))
        assertEquals(ursula, findUniqueExactAppMatch(apps, "opencode"))
        assertEquals(phone, findUniqueExactAppMatch(apps, "phone"))
        assertNull(findUniqueExactAppMatch(apps, "phon"))
        assertNull(findUniqueExactAppMatch(apps, ""))
    }

    @Test
    fun uniquePartialSearchMatchForAutoLaunch() {
        val youtube = app("pkg/.Tube", label = "YouTube", original = "YouTube")
        val you = app("pkg/.You", label = "You", original = "You")
        val phone = app("pkg/.Phone", label = "Phone", original = "Phone")
        val apps = listOf(youtube, you, phone)
        // Multiple partial matches: no auto-launch until narrowed to one.
        assertNull(findUniqueSearchMatch(apps, "you"))
        assertEquals(youtube, findUniqueSearchMatch(apps, "youtu"))
        assertEquals(youtube, findUniqueSearchMatch(apps, "tub"))
        assertEquals(phone, findUniqueSearchMatch(apps, "phon"))
        assertNull(findUniqueSearchMatch(apps, "zzz"))
        assertNull(findUniqueSearchMatch(apps, ""))
        assertNull(findUniqueSearchMatch(apps, "   "))
        // Duplicate labels stay ambiguous for partial matches too.
        val twin = app("pkg/.Tube2", label = "YouTube", original = "YouTube")
        assertNull(findUniqueSearchMatch(listOf(youtube, twin), "youtu"))
        // Original label counts when a custom label is set.
        val renamed = app("pkg/.Code", label = "Ursula", original = "OpenCode")
        assertEquals(renamed, findUniqueSearchMatch(listOf(renamed, phone), "openc"))
    }

    @Test
    fun duplicateExactNamesDoNotAutoLaunch() {
        val first = app("pkg/.One", label = "Ursula", original = "AppOne")
        val second = app("pkg/.Two", label = "Ursula", original = "AppTwo")
        assertNull(findUniqueExactAppMatch(listOf(first, second), "Ursula"))
        assertEquals(first, findUniqueExactAppMatch(listOf(first, second), "appone"))
        // An original name colliding with another app's custom name is ambiguous too.
        val clash = app("pkg/.Three", label = "Other", original = "Ursula")
        assertNull(findUniqueExactAppMatch(listOf(first, clash), "Ursula"))
    }
}
