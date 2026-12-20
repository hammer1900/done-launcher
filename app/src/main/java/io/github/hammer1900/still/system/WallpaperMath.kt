// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.system

data class CropRect(
    val left: Int,
    val top: Int,
    val width: Int,
    val height: Int,
)

object WallpaperMath {
    const val MAX_DECODE_SIDE = 4096

    /** Center-crops a source rectangle to the destination aspect ratio. */
    fun centerCrop(srcWidth: Int, srcHeight: Int, dstWidth: Int, dstHeight: Int): CropRect {
        require(srcWidth > 0 && srcHeight > 0 && dstWidth > 0 && dstHeight > 0)
        val srcRatio = srcWidth.toDouble() / srcHeight.toDouble()
        val dstRatio = dstWidth.toDouble() / dstHeight.toDouble()
        return if (srcRatio > dstRatio) {
            val cropWidth = (srcHeight * dstRatio).toInt().coerceIn(1, srcWidth)
            val left = ((srcWidth - cropWidth) / 2).coerceAtLeast(0)
            CropRect(left = left, top = 0, width = cropWidth, height = srcHeight)
        } else {
            val cropHeight = (srcWidth / dstRatio).toInt().coerceIn(1, srcHeight)
            val top = ((srcHeight - cropHeight) / 2).coerceAtLeast(0)
            CropRect(left = 0, top = top, width = srcWidth, height = cropHeight)
        }
    }

    /**
     * Computes a power-of-two inSampleSize so the decoded bitmap stays within
     * `maxSide` and at least covers the destination dimensions.
     */
    fun sampleSize(srcWidth: Int, srcHeight: Int, dstWidth: Int, dstHeight: Int, maxSide: Int = MAX_DECODE_SIDE): Int {
        if (srcWidth <= 0 || srcHeight <= 0) return 1
        val cap = maxOf(maxSide, maxOf(dstWidth, dstHeight), 1)
        var sample = 1
        while ((srcWidth / (sample * 2) >= dstWidth && srcHeight / (sample * 2) >= dstHeight) ||
            maxOf(srcWidth, srcHeight) / (sample * 2) >= cap
        ) {
            sample *= 2
        }
        return sample
    }
}
