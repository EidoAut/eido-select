/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide image crop for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import kotlin.math.roundToInt

/** Normalized crop geometry shared by the interactive preview and saved bitmap. */
data class ImageCrop(val aspect: Float = 1f, val zoom: Float = 1f, val x: Float = .5f, val y: Float = .5f) {
    init {
        require(aspect.isFinite() && aspect > 0f)
        require(zoom.isFinite() && zoom in 1f..MAX_ZOOM)
        require(x.isFinite() && y.isFinite())
    }

    /**
     * Converts normalized crop coordinates into bounded source-pixel bounds.
     */
    fun pixels(width: Int, height: Int): CropPixels {
        require(width > 0 && height > 0)
        val cropWidth = (minOf(width.toFloat(), height * aspect) / zoom).roundToInt().coerceIn(1, width)
        val cropHeight = (cropWidth / aspect).roundToInt().coerceIn(1, height)
        return CropPixels(
            (x * width - cropWidth / 2f).roundToInt().coerceIn(0, width - cropWidth),
            (
                y * height -
                    cropHeight / 2f
                ).roundToInt().coerceIn(0, height - cropHeight),
            cropWidth,
            cropHeight
        )
    }

    /**
     * Updates normalized crop position and zoom from the supplied gesture without decoding image
     * bytes.
     */
    fun transform(
        width: Int,
        height: Int,
        panX: Float,
        panY: Float,
        scale: Float,
        anchorX: Float = .5f,
        anchorY: Float = .5f
    ): ImageCrop {
        require(listOf(panX, panY, scale, anchorX, anchorY).all(Float::isFinite) && scale > 0f)
        val old = pixels(width, height)
        val next = copy(zoom = (zoom * scale).coerceIn(1f, MAX_ZOOM))
        val size = next.pixels(width, height)
        val left = (old.left + anchorX * old.width - anchorX * size.width - panX * size.width).coerceIn(
            0f,
            (
                width -
                    size.width
                ).toFloat()
        )
        val top = (old.top + anchorY * old.height - anchorY * size.height - panY * size.height).coerceIn(
            0f,
            (
                height -
                    size.height
                ).toFloat()
        )
        return next.copy(x = (left + size.width / 2f) / width, y = (top + size.height / 2f) / height)
    }

    /**
     * Shared constants and construction rules for ImageCrop; no per-instance mutable user state.
     */
    companion object {
        const val MAX_ZOOM = 5f
    }
}

/**
 * Integer source-image crop rectangle derived from validated normalized crop geometry.
 */
data class CropPixels(val left: Int, val top: Int, val width: Int, val height: Int)
