/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide image crop test for EIDO Select.
 * Responsibility: Verify deterministic domain contracts without Android or user-owned data.
 */

package com.eido.select.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression scenarios for image crop using explicitly controlled test inputs.
 */
class ImageCropTest {
    /**
     * Regression: portrait and card crops stay within source.
     */
    @Test fun portraitAndCardCropsStayWithinSource() {
        for ((width, height) in listOf(1200 to 600, 600 to 1200, 1 to 1)) {
            for (aspect in listOf(1f, 1200f / 756f)) {
                val crop = ImageCrop(aspect).transform(width, height, -10f, 10f, 100f)
                val b = crop.pixels(width, height)
                assertEquals(ImageCrop.MAX_ZOOM, crop.zoom)
                assertTrue(b.left >= 0 && b.top >= 0 && b.width > 0 && b.height > 0)
                assertTrue(b.left + b.width <= width && b.top + b.height <= height)
            }
        }
    }

    /**
     * Regression: dragging changes both axes and zoom keeps anchor.
     */
    @Test fun draggingChangesBothAxesAndZoomKeepsAnchor() {
        val initial = ImageCrop(zoom = 2f)
        val moved = initial.transform(1000, 1000, .1f, -.1f, 1f)
        assertTrue(moved.x < initial.x)
        assertTrue(moved.y > initial.y)
        val zoomed = initial.transform(1000, 1000, 0f, 0f, 2f, 0f, 0f)
        assertEquals(initial.pixels(1000, 1000).left, zoomed.pixels(1000, 1000).left)
        assertEquals(initial.pixels(1000, 1000).top, zoomed.pixels(1000, 1000).top)
    }

    /**
     * Regression: invalid input is rejected.
     */
    @Test fun invalidInputIsRejected() {
        assertThrows(IllegalArgumentException::class.java) { ImageCrop(zoom = Float.NaN) }
        assertThrows(IllegalArgumentException::class.java) { ImageCrop(aspect = 0f) }
        assertThrows(IllegalArgumentException::class.java) { ImageCrop().transform(100, 100, Float.NaN, 0f, 1f) }
    }
}
