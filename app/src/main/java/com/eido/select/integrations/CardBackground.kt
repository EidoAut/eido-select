/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card background for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.CardTemplate

/** Decorative backgrounds share the same renderer in the editor and exported cards. */
internal object CardBackground {
    private const val GRADIENT_BLEND = .18f
    private const val DECORATION_ALPHA = 24
    private const val ORBIT_X = .92f
    private const val ORBIT_Y = .22f
    private const val ORBIT_RADIUS = .55f
    private const val PANEL_START = .76f
    private const val PANEL_END = .94f
    private const val PANEL_SLOPE = .24f

    /**
     * Paints the selected card background within the supplied canvas bounds.
     */

    fun draw(canvas: Canvas, style: CardAppearance) {
        val width = canvas.width.toFloat()
        val height = canvas.height.toFloat()
        val background = Color.parseColor(style.background)
        val accent = Color.parseColor(style.accent)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        canvas.drawColor(background)
        if (style.template == CardTemplate.PROFESSIONAL) {
            paint.shader = LinearGradient(
                0f,
                height,
                width,
                0f,
                background,
                ColorUtils.blendARGB(background, accent, GRADIENT_BLEND),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, width, height, paint)
            paint.shader = null
        }
        paint.color = ColorUtils.setAlphaComponent(accent, DECORATION_ALPHA)
        if (style.template == CardTemplate.CORPORATE) {
            val panel = android.graphics.Path().apply {
                moveTo(width * PANEL_START, 0f)
                lineTo(width, 0f)
                lineTo(width, height)
                lineTo(width * (PANEL_START - PANEL_SLOPE), height)
                close()
            }
            canvas.drawPath(panel, paint)
            canvas.drawLine(width * PANEL_END, 0f, width * (PANEL_END - PANEL_SLOPE), height, paint)
        } else {
            canvas.drawCircle(width * ORBIT_X, height * ORBIT_Y, height * ORBIT_RADIUS, paint)
        }
    }
}
