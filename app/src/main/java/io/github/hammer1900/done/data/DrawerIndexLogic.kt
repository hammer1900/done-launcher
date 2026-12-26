// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.done.data

import java.text.Normalizer
import java.util.Locale

data class DrawerBucket(
    val label: String,
    val firstIndex: Int,
)

/**
 * Pure A–Z rail index rules. Labels are expected in drawer collator order;
 * buckets record each label's first index without assuming contiguity (# may
 * appear in more than one place in non-Latin locales).
 */
object DrawerIndexLogic {
    private val combiningMarks = Regex("\\p{M}+")

    /** First code point folded by NFKD, marks stripped, uppercased; else #. */
    fun letterFor(label: String): String {
        val trimmed = label.trim()
        if (trimmed.isEmpty()) return "#"
        val codePoint = trimmed.codePointAt(0)
        val first = String(Character.toChars(codePoint))
        val decomposed = Normalizer.normalize(first, Normalizer.Form.NFKD)
            .replace(combiningMarks, "")
            .uppercase(Locale.ROOT)
        return if (decomposed.length == 1 && decomposed[0] in 'A'..'Z') decomposed else "#"
    }

    /** # first (if present), then present A–Z letters in order. */
    fun buckets(labels: List<String>): List<DrawerBucket> {
        val firstByLetter = LinkedHashMap<String, Int>()
        labels.forEachIndexed { index, label ->
            val letter = letterFor(label)
            if (!firstByLetter.containsKey(letter)) firstByLetter[letter] = index
        }
        val result = ArrayList<DrawerBucket>(firstByLetter.size)
        firstByLetter["#"]?.let { result += DrawerBucket("#", it) }
        firstByLetter.keys
            .filter { it != "#" }
            .sorted()
            .forEach { result += DrawerBucket(it, firstByLetter.getValue(it)) }
        return result
    }

    /**
     * Picks the bucket indices drawn on the rail: all of them when they fit,
     * otherwise an evenly distributed subset including first and last.
     */
    fun railSlots(count: Int, maxLabels: Int): List<Int> {
        if (count <= 0) return emptyList()
        if (maxLabels < 2 || count <= maxLabels) return (0 until count).toList()
        val slots = maxLabels.coerceAtMost(count)
        val result = ArrayList<Int>(slots)
        for (slot in 0 until slots) {
            val index = ((slot.toDouble() * (count - 1) / (slots - 1)) + 0.5).toInt()
                .coerceIn(0, count - 1)
            if (result.isEmpty() || index > result.last()) result += index
        }
        if (result.last() != count - 1) result[result.size - 1] = count - 1
        return result
    }

    /** Maps a touch Y inside a band of [height] to a bucket index (all buckets shown). */
    fun bucketIndexAt(y: Float, height: Float, count: Int): Int =
        bucketIndexAt(y, height, count, (0 until count).toList())

    /**
     * Maps a touch Y to a bucket index using the drawn [shownIndices] slots.
     * Touching a drawn letter selects that letter; positions between two drawn
     * slots interpolate through any skipped buckets between them.
     */
    fun bucketIndexAt(
        y: Float,
        height: Float,
        count: Int,
        shownIndices: List<Int>,
    ): Int {
        if (count <= 1 || height <= 0f) return 0
        if (shownIndices.isEmpty()) return 0
        if (shownIndices.size == 1) return shownIndices[0].coerceIn(0, count - 1)
        val fraction = (y / height).coerceIn(0f, 1f)
        val slotPosition = fraction * (shownIndices.size - 1)
        val lowerSlot = slotPosition.toInt().coerceIn(0, shownIndices.size - 1)
        val upperSlot = (lowerSlot + 1).coerceAtMost(shownIndices.size - 1)
        val lowerBucket = shownIndices[lowerSlot]
        val upperBucket = shownIndices[upperSlot]
        if (lowerSlot == upperSlot) return lowerBucket.coerceIn(0, count - 1)
        val within = slotPosition - lowerSlot
        val bucket = (lowerBucket + (upperBucket - lowerBucket) * within + 0.5f).toInt()
        return bucket.coerceIn(0, count - 1)
    }

    /** Fraction (0..1) along the rail for a bucket, interpolating skipped slots. */
    fun slotFractionForBucket(bucketIndex: Int, shownIndices: List<Int>): Float {
        if (shownIndices.isEmpty()) return 0f
        if (shownIndices.size == 1) return 0f
        val exact = shownIndices.indexOf(bucketIndex)
        if (exact >= 0) return exact.toFloat() / (shownIndices.size - 1)
        if (bucketIndex <= shownIndices.first()) return 0f
        if (bucketIndex >= shownIndices.last()) return 1f
        var lowerSlot = 0
        for (i in 0 until shownIndices.size - 1) {
            if (bucketIndex in shownIndices[i]..shownIndices[i + 1]) {
                lowerSlot = i
                break
            }
        }
        val lowerBucket = shownIndices[lowerSlot]
        val upperBucket = shownIndices[lowerSlot + 1]
        val within = if (upperBucket == lowerBucket) {
            0f
        } else {
            (bucketIndex - lowerBucket).toFloat() / (upperBucket - lowerBucket)
        }
        return (lowerSlot + within) / (shownIndices.size - 1)
    }
}
