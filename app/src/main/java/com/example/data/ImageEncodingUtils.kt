package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.roundToInt

enum class CropSpec(
    val title: String,
    val specBadge: String,
    val aspectRatio: Float,
    val outputWidth: Int,
    val outputHeight: Int,
    val quality: Int = 82
) {
    CATEGORY_MENU_LOGO(
        title = "CROP MENU LOGO",
        specBadge = "1:1 • 192×192 px",
        aspectRatio = 1f,
        outputWidth = 192,
        outputHeight = 192,
        quality = 82
    ),
    CATALOG_ITEM_ART(
        title = "CROP ITEM ARTWORK",
        specBadge = "16:10 • 320×200 px",
        aspectRatio = 1.6f,
        outputWidth = 320,
        outputHeight = 200,
        quality = 82
    )
}

data class CropTransformState(
    val scale: Float = 1f,
    val offset: Offset = Offset.Zero
)

object ImageEncodingUtils {

    /**
     * Loads a Photo Picker Uri into a correctly EXIF-oriented software ARGB_8888 Bitmap
     * suitable for interactive zoom/pan cropping without excessive memory usage.
     */
    suspend fun loadUriBitmapForCrop(
        context: Context,
        uri: Uri,
        maxDecodeDim: Int = 1080
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val orientation = context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val origW = boundsOpts.outWidth.coerceAtLeast(1)
            val origH = boundsOpts.outHeight.coerceAtLeast(1)
            var sampleSize = 1
            while ((origW / sampleSize) > maxDecodeDim * 2 || (origH / sampleSize) > maxDecodeDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@runCatching null

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.postRotate(90f)
                    matrix.postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.postRotate(270f)
                    matrix.postScale(-1f, 1f)
                }
            }

            val oriented = if (!matrix.isIdentity) {
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            if (oriented.config != Bitmap.Config.ARGB_8888) {
                oriented.copy(Bitmap.Config.ARGB_8888, false).also {
                    oriented.recycle()
                }
            } else {
                oriented
            }
        }.getOrNull()
    }

    /**
     * Computes exact clamped image bounds and source crop rect for a viewport + CropSpec + zoom/pan state.
     */
    fun computeCropGeometry(
        bitmapWidth: Int,
        bitmapHeight: Int,
        viewportWidth: Float,
        viewportHeight: Float,
        aspectRatio: Float,
        scale: Float,
        rawOffset: Offset
    ): CropGeometry {
        val safeBmpW = bitmapWidth.coerceAtLeast(1).toFloat()
        val safeBmpH = bitmapHeight.coerceAtLeast(1).toFloat()
        val safeViewW = viewportWidth.coerceAtLeast(1f)
        val safeViewH = viewportHeight.coerceAtLeast(1f)

        val maxCropW = safeViewW * 0.86f
        val maxCropH = safeViewH * 0.86f
        val cropW: Float
        val cropH: Float
        if (maxCropW / maxCropH > aspectRatio) {
            cropH = maxCropH
            cropW = cropH * aspectRatio
        } else {
            cropW = maxCropW
            cropH = cropW / aspectRatio
        }

        val clampedScale = scale.coerceIn(1f, 4f)
        val baseScale = maxOf(cropW / safeBmpW, cropH / safeBmpH)
        val effectiveScale = baseScale * clampedScale
        val drawnW = safeBmpW * effectiveScale
        val drawnH = safeBmpH * effectiveScale

        val maxOffsetX = ((drawnW - cropW) / 2f).coerceAtLeast(0f)
        val maxOffsetY = ((drawnH - cropH) / 2f).coerceAtLeast(0f)
        val clampedOffset = Offset(
            x = rawOffset.x.coerceIn(-maxOffsetX, maxOffsetX),
            y = rawOffset.y.coerceIn(-maxOffsetY, maxOffsetY)
        )

        val cropLeft = (safeViewW - cropW) / 2f
        val cropTop = (safeViewH - cropH) / 2f
        val imgLeft = (safeViewW / 2f + clampedOffset.x) - (drawnW / 2f)
        val imgTop = (safeViewH / 2f + clampedOffset.y) - (drawnH / 2f)

        val srcLeft = ((cropLeft - imgLeft) / effectiveScale).coerceIn(0f, safeBmpW - 1f)
        val srcTop = ((cropTop - imgTop) / effectiveScale).coerceIn(0f, safeBmpH - 1f)
        val srcWidth = (cropW / effectiveScale).coerceIn(1f, safeBmpW - srcLeft)
        val srcHeight = (cropH / effectiveScale).coerceIn(1f, safeBmpH - srcTop)

        return CropGeometry(
            cropLeft = cropLeft,
            cropTop = cropTop,
            cropWidth = cropW,
            cropHeight = cropH,
            imgLeft = imgLeft,
            imgTop = imgTop,
            drawnWidth = drawnW,
            drawnHeight = drawnH,
            clampedOffset = clampedOffset,
            srcLeft = srcLeft,
            srcTop = srcTop,
            srcWidth = srcWidth,
            srcHeight = srcHeight
        )
    }

    /**
     * Crops the source Bitmap according to the WYSIWYG viewport geometry, scales cleanly to the
     * CropSpec's standard outputWidth x outputHeight, and returns a compressed Base64 JPEG string.
     */
    suspend fun cropBitmapToBase64(
        sourceBitmap: Bitmap,
        spec: CropSpec,
        viewportWidth: Float,
        viewportHeight: Float,
        scale: Float,
        offset: Offset
    ): String? = withContext(Dispatchers.IO) {
        runCatching {
            val geometry = computeCropGeometry(
                bitmapWidth = sourceBitmap.width,
                bitmapHeight = sourceBitmap.height,
                viewportWidth = viewportWidth,
                viewportHeight = viewportHeight,
                aspectRatio = spec.aspectRatio,
                scale = scale,
                rawOffset = offset
            )

            val srcRect = Rect(
                geometry.srcLeft.roundToInt().coerceIn(0, sourceBitmap.width - 1),
                geometry.srcTop.roundToInt().coerceIn(0, sourceBitmap.height - 1),
                (geometry.srcLeft + geometry.srcWidth).roundToInt().coerceIn(1, sourceBitmap.width),
                (geometry.srcTop + geometry.srcHeight).roundToInt().coerceIn(1, sourceBitmap.height)
            )
            if (srcRect.width() <= 0 || srcRect.height() <= 0) return@runCatching null

            val output = Bitmap.createBitmap(
                spec.outputWidth,
                spec.outputHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(output)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
            canvas.drawBitmap(
                sourceBitmap,
                srcRect,
                RectF(0f, 0f, spec.outputWidth.toFloat(), spec.outputHeight.toFloat()),
                paint
            )

            val out = ByteArrayOutputStream()
            output.compress(Bitmap.CompressFormat.JPEG, spec.quality, out)
            output.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun decodeBase64ToImageBitmap(base64: String?): ImageBitmap? {
        if (base64.isNullOrBlank()) return null
        return runCatching {
            val clean = base64.substringAfter("base64,", base64)
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
}

data class CropGeometry(
    val cropLeft: Float,
    val cropTop: Float,
    val cropWidth: Float,
    val cropHeight: Float,
    val imgLeft: Float,
    val imgTop: Float,
    val drawnWidth: Float,
    val drawnHeight: Float,
    val clampedOffset: Offset,
    val srcLeft: Float,
    val srcTop: Float,
    val srcWidth: Float,
    val srcHeight: Float
)
