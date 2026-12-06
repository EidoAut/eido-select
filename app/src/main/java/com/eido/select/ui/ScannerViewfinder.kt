/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide scanner viewfinder for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import com.eido.select.R

/** A decorative frame around the live camera; analysis and import validation remain unchanged. */
@Composable
internal fun ScannerViewfinder(
    success: Boolean,
    modifier: Modifier,
    cameraActive: Boolean,
    content: @Composable BoxScope.() -> Unit
) {
    val accent = EidoTokens.ScannerFrame
    val colors = listOf(EidoTokens.AccentSurface, EidoTokens.Obsidian)
    Box(modifier.clip(RoundedCornerShape(EidoTokens.RadiusLarge)).background(Brush.verticalGradient(colors))) {
        content()
        if (cameraActive) Canvas(Modifier.fillMaxSize()) { drawScannerGuide(accent) }
        if (success) {
            Surface(
                modifier = Modifier.align(Alignment.BottomCenter).padding(EidoTokens.Page),
                shape = RoundedCornerShape(EidoTokens.RadiusLarge),
                color = EidoTokens.AccentSurface
            ) {
                Text(
                    stringResource(R.string.scan_success),
                    Modifier.padding(EidoTokens.Small),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * Draws the visual QR framing guide without changing camera analysis or decoding.
 */

private fun DrawScope.drawScannerGuide(accent: Color) {
    val half = ((minOf(size.width, size.height) - EidoTokens.ScannerInset.toPx() * 2) / 2).coerceAtLeast(0f)
    val frame = Rect(center.x - half, center.y - half, center.x + half, center.y + half)
    val radius = CornerRadius(EidoTokens.RadiusSmall.toPx())
    val mask = Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(Rect(0f, 0f, size.width, size.height))
        addRoundRect(RoundRect(frame, radius))
    }
    drawPath(mask, EidoTokens.ScannerScrim)
    drawRoundRect(
        EidoTokens.ScannerOutline,
        frame.topLeft,
        frame.size,
        radius,
        style = Stroke((EidoTokens.ScannerStroke + EidoTokens.Hairline * 2).toPx())
    )
    drawRoundRect(accent, frame.topLeft, frame.size, radius, style = Stroke(EidoTokens.ScannerStroke.toPx()))
}
