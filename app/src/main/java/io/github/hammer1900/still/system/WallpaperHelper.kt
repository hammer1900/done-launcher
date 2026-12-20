// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.hammer1900.still.system

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface WallpaperApplyResult {
    data object Success : WallpaperApplyResult
    data object PartialLockFailed : WallpaperApplyResult
    data object Failed : WallpaperApplyResult
}

object WallpaperHelper {

    suspend fun setBlack(context: Context): WallpaperApplyResult = withContext(Dispatchers.IO) {
        val (width, height) = displaySize(context)
        val bitmap = try {
            createBitmap(width, height, Bitmap.Config.ARGB_8888).also {
                it.eraseColor(Color.BLACK)
            }
        } catch (_: Exception) {
            return@withContext WallpaperApplyResult.Failed
        }
        try {
            applyBitmap(context, bitmap)
        } finally {
            bitmap.recycle()
        }
    }

    suspend fun setFromUri(context: Context, uri: Uri): WallpaperApplyResult = withContext(Dispatchers.IO) {
        val (targetWidth, targetHeight) = displaySize(context)
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        try {
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        } catch (_: Exception) {
            return@withContext WallpaperApplyResult.Failed
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext WallpaperApplyResult.Failed

        val sample = WallpaperMath.sampleSize(
            srcWidth = bounds.outWidth,
            srcHeight = bounds.outHeight,
            dstWidth = targetWidth,
            dstHeight = targetHeight,
        )
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val source = try {
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOptions) }
        } catch (_: Exception) {
            null
        } ?: return@withContext WallpaperApplyResult.Failed

        val target = try {
            val crop = WallpaperMath.centerCrop(source.width, source.height, targetWidth, targetHeight)
            val cropped = createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(cropped)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(
                source,
                Rect(crop.left, crop.top, crop.left + crop.width, crop.top + crop.height),
                Rect(0, 0, targetWidth, targetHeight),
                paint,
            )
            cropped
        } catch (_: Exception) {
            source.recycle()
            return@withContext WallpaperApplyResult.Failed
        }
        source.recycle()
        try {
            applyBitmap(context, target)
        } finally {
            target.recycle()
        }
    }

    private fun applyBitmap(context: Context, bitmap: Bitmap): WallpaperApplyResult {
        val manager = context.getSystemService(Context.WALLPAPER_SERVICE) as? WallpaperManager
            ?: return WallpaperApplyResult.Failed
        val homeApplied = try {
            manager.setBitmap(bitmap, null, false, WallpaperManager.FLAG_SYSTEM) != 0
        } catch (_: Exception) {
            false
        }
        if (!homeApplied) return WallpaperApplyResult.Failed
        val lockApplied = try {
            manager.setBitmap(bitmap, null, false, WallpaperManager.FLAG_LOCK) != 0
        } catch (_: Exception) {
            false
        }
        return if (lockApplied) WallpaperApplyResult.Success else WallpaperApplyResult.PartialLockFailed
    }

    private fun displaySize(context: Context): Pair<Int, Int> {
        val metrics = context.resources.displayMetrics
        return maxOf(metrics.widthPixels, 1) to maxOf(metrics.heightPixels, 1)
    }
}
