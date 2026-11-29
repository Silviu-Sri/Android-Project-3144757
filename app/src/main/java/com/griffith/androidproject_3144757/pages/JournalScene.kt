/*
 Draws the plant, sky and weather information
 into a bitmap for the photo journal.
 */
package com.griffith.androidproject_3144757.pages

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import com.griffith.androidproject_3144757.R
import kotlin.math.max
import kotlin.math.min

fun renderJournalScene(context: Context, width: Int, height: Int, density: Float, skies: List<ImageBitmap>, heading: String, conditions: String, plantStageResource: Int): Bitmap {
    require(width > 0 && height > 0 && skies.isNotEmpty())
    val tileHeight = 64f * density
    val result = Bitmap.createBitmap(width, height + tileHeight.toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(result)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    var headerX = 0f
    var headerIndex = 0
    while (headerX < width) {
        val sky = skies[headerIndex % skies.size].asAndroidBitmap()
        val tileWidth = sky.width * tileHeight / sky.height
        canvas.drawBitmap(sky, null, RectF(headerX, 0f, headerX + tileWidth, tileHeight), paint)
        headerX += tileWidth
        headerIndex++
    }
    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; textSize = 14f * context.resources.displayMetrics.scaledDensity; typeface = android.graphics.Typeface.DEFAULT_BOLD }
    val headingWidth = textPaint.measureText(heading)
    val detailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; textSize = 12f * context.resources.displayMetrics.scaledDensity }
    val boxWidth = min(width - 32f * density, max(headingWidth, detailPaint.measureText(conditions)) + 20f * density)
    val boxLeft = 16f * density
    val boxTop = 8f * density
    paint.color = android.graphics.Color.argb(230, 255, 255, 255)
    canvas.drawRoundRect(RectF(boxLeft, boxTop, boxLeft + boxWidth, boxTop + 48f * density), 8f * density, 8f * density, paint)
    canvas.save()
    canvas.clipRect(boxLeft, boxTop, boxLeft + boxWidth, boxTop + 48f * density)
    canvas.drawText(heading, boxLeft + 10f * density, boxTop + 19f * density, textPaint)
    canvas.drawText(conditions, boxLeft + 10f * density, boxTop + 37f * density, detailPaint)
    canvas.restore()
    paint.color = android.graphics.Color.WHITE
    // Draw the plant scene below the weather header.
    canvas.translate(0f, tileHeight)
    val order = listOf(1, 2, 0)
    var y = 0f
    while (y < height * 0.45f) {
        var x = 0f
        var index = 0
        while (x < width) {
            val sky = skies[order[index % 3] % skies.size].asAndroidBitmap()
            val tileWidth = sky.width * tileHeight / sky.height
            canvas.drawBitmap(sky, null, RectF(x, y, x + tileWidth, y + tileHeight), paint)
            x += tileWidth
            index++
        }
        y += tileHeight
    }
    val options = BitmapFactory.Options().apply { inScaled = false }
    val background = BitmapFactory.decodeResource(context.resources, R.drawable.background, options)
        ?: throw java.io.IOException("Background unavailable")
    val plant = BitmapFactory.decodeResource(context.resources, plantStageResource, options)
        ?: throw java.io.IOException("Plant unavailable")
    try {
        fun drawCentered(bitmap: Bitmap, scale: Float, centerY: Float) {
            val w = bitmap.width * scale
            val h = bitmap.height * scale
            canvas.drawBitmap(bitmap, null, RectF((width - w) / 2f, centerY - h / 2f, (width + w) / 2f, centerY + h / 2f), paint)
        }
        drawCentered(background, max(width.toFloat() / background.width, height.toFloat() / background.height), height / 2f)
        val plantScale = min(width.toFloat() / plant.width, height.toFloat() / plant.height) * 1.15f
        drawCentered(plant, plantScale, height / 2f - 108f * density)
    // These decoded bitmaps are temporary; the returned bitmap remains in use.
    } finally {
        background.recycle()
        plant.recycle()
    }
    return result
}
