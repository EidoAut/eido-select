/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card renderer for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.eido.select.R
import com.eido.select.domain.CardTemplate
import com.eido.select.domain.Contact
import com.eido.select.media.LocalImages

/** One pixel composition for preview and export. Text wraps and scales; no substring truncation. */
object CardRenderer {
    const val WIDTH = 1200
    const val HEIGHT = 756
    private const val MARGIN = 64f

    /**
     * Draws a contact card using local appearance data and the approved visual tokens.
     */
    fun render(context: Context, contact: Contact): Bitmap {
        val c = contact.shared()
        val style = c.appearance
        val result = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        CardBackground.draw(canvas, style)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        /**
         * Draws a bounded embedded image within the target card region.
         */
        fun image(data: String, rect: RectF, fit: Boolean = false) {
            LocalImages.bitmap(data)?.let { bitmap ->
                try {
                    if (fit) {
                        val scale = minOf(rect.width() / bitmap.width, rect.height() / bitmap.height)
                        val width = bitmap.width * scale
                        val height = bitmap.height * scale
                        canvas.drawBitmap(
                            bitmap,
                            null,
                            RectF(
                                rect.centerX() - width / 2,
                                rect.centerY() - height / 2,
                                rect.centerX() + width / 2,
                                rect.centerY() + height / 2
                            ),
                            paint
                        )
                    } else {
                        val scale = maxOf(rect.width() / bitmap.width, rect.height() / bitmap.height)
                        val width = rect.width() / scale
                        val height = rect.height() / scale
                        val source =
                            Rect(
                                ((bitmap.width - width) / 2).toInt(),
                                ((bitmap.height - height) / 2).toInt(),
                                (
                                    (
                                        bitmap.width +
                                            width
                                        ) /
                                        2
                                    ).toInt(),
                                ((bitmap.height + height) / 2).toInt()
                            )
                        canvas.drawBitmap(bitmap, source, rect, paint)
                    }
                } finally {
                    bitmap.recycle()
                }
            }
        }
        if (style.backdrop.isNotBlank()) {
            image(style.backdrop, RectF(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat()))
            paint.color = Color.argb(200, 0, 0, 0)
            canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        }
        val accent = Color.parseColor(style.accent)
        paint.color = accent
        when (style.template) {
            CardTemplate.MINIMAL -> canvas.drawRect(MARGIN, 70f, MARGIN + 72f, 76f, paint)
            CardTemplate.PROFESSIONAL -> canvas.drawRect(0f, 0f, 12f, HEIGHT.toFloat(), paint)
            CardTemplate.CORPORATE -> canvas.drawRect(0f, 0f, WIDTH.toFloat(), 18f, paint)
        }
        val light = style.backdrop.isBlank() && Color.luminance(Color.parseColor(style.background)) > .5f
        val text = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (light) Color.rgb(20, 21, 24) else Color.WHITE
            typeface =
                ResourcesCompat.getFont(context, R.font.manrope_regular)
        }

        /**
         * Draws a wrapped text block within the card layout constraints.
         */
        fun block(value: String, x: Float, y: Float, width: Int, height: Int, initial: Float): Int {
            if (value.isBlank()) return 0
            var size = initial
            lateinit var layout: StaticLayout
            do {
                text.textSize = size
                layout =
                    StaticLayout.Builder.obtain(
                        value,
                        0,
                        value.length,
                        text,
                        width
                    ).setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(false).build()
                size -= 1f
            } while (layout.height > height && size >= 8f)
            canvas.save()
            canvas.translate(x, y)
            if (layout.height > height) {
                val scale = height.toFloat() / layout.height
                canvas.scale(scale, scale)
            }
            layout.draw(canvas)
            canvas.restore()
            return minOf(layout.height, height)
        }
        val hasPhoto = style.photo.isNotBlank()
        val contentWidth = if (hasPhoto) 800 else 1072
        if (hasPhoto) image(style.photo, RectF(920f, 90f, 1136f, 306f))
        if (style.logo.isNotBlank()) image(style.logo, RectF(984f, 532f, 1136f, 684f), fit = true)
        text.typeface = ResourcesCompat.getFont(context, R.font.manrope_semibold)
        val nameHeight = block(c.name, MARGIN, 130f, contentWidth, 150, 80f)
        text.typeface = ResourcesCompat.getFont(context, R.font.manrope_regular)
        val roleY = 150f + nameHeight
        val roleHeight = block(c.role, MARGIN, roleY, contentWidth, 110, 52f)
        text.color = if (light) Color.rgb(65, 68, 70) else Color.rgb(190, 195, 199)
        block(c.company, MARGIN, roleY + roleHeight + 20, contentWidth, 80, 46f)
        val channels = (
            listOf(c.email, c.phone, c.website, c.linkedIn) + c.emails + c.phones + c.links.map {
                it.url
            }
            ).filter(String::isNotBlank).distinct()
        block(channels.joinToString("\n"), MARGIN, 538f, if (style.logo.isBlank()) 1072 else 880, 158, 40f)
        return result
    }
}
