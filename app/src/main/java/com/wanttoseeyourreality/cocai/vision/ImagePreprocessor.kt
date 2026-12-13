package com.wanttoseeyourreality.cocai.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlin.math.max

/**
 * Decodes a user-selected screenshot at a bounded size to keep memory use predictable
 * on mid-range Android devices. This is preprocessing only; it does not alter the
 * original image stored in the user's gallery.
 */
object ImagePreprocessor {
    fun decodeForAnalysis(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1280
    ): Bitmap {
        require(maxDimension >= 256) { "maxDimension must be at least 256px" }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri).use { stream ->
            requireNotNull(stream) { "Unable to open selected image" }
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Selected file is not a supported image" }

        var sampleSize = 1
        val longestSide = max(bounds.outWidth, bounds.outHeight)
        while (longestSide / (sampleSize * 2) >= maxDimension) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri).use { stream ->
            requireNotNull(stream) { "Unable to reopen selected image" }
            BitmapFactory.decodeStream(stream, null, options)
        } ?: error("Unable to decode selected image")

        val scale = minOf(
            1f,
            maxDimension.toFloat() / max(decoded.width, decoded.height).toFloat()
        )
        if (scale >= 1f) return decoded

        val resized = Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).toInt().coerceAtLeast(1),
            (decoded.height * scale).toInt().coerceAtLeast(1),
            true
        )
        if (resized !== decoded) decoded.recycle()
        return resized
    }
}
