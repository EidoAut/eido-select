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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import com.eido.select.R

/** A decorative frame around the live camera; analysis and import validation remain unchanged. */
@Composable
internal fun ScannerViewfinder(success: Boolean, modifier: Modifier, content: @Composable BoxScope.() -> Unit) {
    val accent = EidoTokens.EidoAccent
    val colors = listOf(EidoTokens.AccentSurface, EidoTokens.Obsidian)
    Box(modifier.clip(RoundedCornerShape(EidoTokens.RadiusLarge)).background(Brush.verticalGradient(colors))) {
        content()
        Canvas(Modifier.fillMaxSize()) {
            val inset = EidoTokens.ScannerInset.toPx()
            val corner = EidoTokens.ScannerCorner.toPx()
            val width = EidoTokens.ScannerStroke.toPx()
            listOf(
                Offset(inset, inset),
                Offset(size.width - inset, inset),
                Offset(inset, size.height - inset),
                Offset(size.width - inset, size.height - inset)
            ).forEach { origin ->
                val dx = if (origin.x < center.x) corner else -corner
                val dy = if (origin.y < center.y) corner else -corner
                drawLine(accent, origin, origin + Offset(dx, 0f), width, StrokeCap.Round)
                drawLine(accent, origin, origin + Offset(0f, dy), width, StrokeCap.Round)
            }
        }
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
