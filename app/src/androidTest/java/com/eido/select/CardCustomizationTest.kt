/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card customization test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import android.graphics.Color
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.center
import androidx.compose.ui.test.centerX
import androidx.compose.ui.test.centerY
import androidx.compose.ui.test.height
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.width
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.Contact
import com.eido.select.domain.ImageCrop
import com.eido.select.media.LocalImages
import com.eido.select.ui.CardCustomization
import com.eido.select.ui.CropSurface
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.ImageCropDialog
import com.eido.select.ui.activity
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Regression scenarios for card customization using explicitly controlled test inputs.
 */
class CardCustomizationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Writes the observed rendered image as visual evidence; the filename identifies the synthetic
     * test state.
     */
    private fun capture(name: String) {
        compose.waitForIdle()
        android.os.SystemClock.sleep(450)
        val image = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        compose.activity.filesDir.resolve("customization-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    /**
     * Regression: palette changes colors without changing sharing consent.
     */
    @Test fun paletteChangesColorsWithoutChangingSharingConsent() {
        val original = Contact(name = "Synthetic owner")
        var result = original
        compose.runOnUiThread {
            compose.activity.setContent {
                var draft by remember { mutableStateOf(original) }
                EidoTheme {
                    Surface {
                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Page)) {
                            CardCustomization(draft) {
                                draft =
                                    it
                                result = it
                            }
                        }
                    }
                }
            }
        }
        compose.onNodeWithText(compose.activity.getString(R.string.card_design)).performScrollTo().performClick()
        val label = compose.activity.getString(
            R.string.card_color_choice,
            compose.activity.getString(R.string.card_background),
            "#001020"
        )
        compose.onNodeWithContentDescription(label).performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals("#001020", result.appearance.background)
            assertEquals(original.sharedFields, result.sharedFields)
        }
        capture("palette")
    }

    /**
     * Regression: crop dialog saves portrait after gesture.
     */
    @Test fun cropDialogSavesPortraitAfterGesture() {
        val bytes = InstrumentationRegistry.getInstrumentation().context.assets.open("synthetic-engineer.png").use {
            it.readBytes()
        }
        var saved: String? = null
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    ImageCropDialog(bytes, "photo", {}, {
                        saved =
                            it
                    })
                }
            }
        }
        compose.waitUntil(10000) { compose.onAllNodesWithTag("image-crop").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("image-crop").performTouchInput {
            pinch(
                start0 = Offset(centerX - 25, centerY),
                end0 = Offset(centerX - 70, centerY),
                start1 = Offset(centerX + 25, centerY),
                end1 = Offset(centerX + 70, centerY)
            )
        }
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress)).assert(
            SemanticsMatcher("Zoom accumulated across pointer events") {
                it.config[SemanticsProperties.ProgressBarRangeInfo].current in
                    1.4f..3f
            }
        )
        capture("crop")
        compose.onNodeWithText(compose.activity.getString(R.string.save)).performClick()
        compose.waitUntil(10000) { saved != null }
        val bitmap = requireNotNull(LocalImages.bitmap(saved!!))
        assertEquals(bitmap.width, bitmap.height)
        bitmap.recycle()
    }

    /**
     * Regression: pinch and drag change crop.
     */
    @Test fun pinchAndDragChangeCrop() {
        val bitmap = Bitmap.createBitmap(800, 800, Bitmap.Config.ARGB_8888).apply { eraseColor(Color.BLUE) }
        var result = ImageCrop()
        compose.runOnUiThread {
            compose.activity.setContent {
                var crop by remember { mutableStateOf(ImageCrop()) }
                EidoTheme {
                    CropSurface(bitmap, crop, {
                        crop = it
                        result = it
                    }, Modifier.fillMaxWidth().aspectRatio(1f))
                }
            }
        }
        compose.onNodeWithTag("image-crop").performTouchInput {
            pinch(
                start0 = Offset(centerX - 20, centerY),
                end0 = Offset(centerX - 80, centerY),
                start1 = Offset(centerX + 20, centerY),
                end1 = Offset(centerX + 80, centerY)
            )
        }
        compose.runOnIdle { assertTrue(result.zoom > 1f) }
        val before = result
        compose.onNodeWithTag("image-crop").performTouchInput { swipe(center, center + Offset(40f, 35f)) }
        compose.runOnIdle {
            assertTrue(result.x < before.x)
            assertTrue(result.y < before.y)
        }
    }

    /**
     * Regression: saved crop uses selected region and preserves bounds.
     */
    @Test fun savedCropUsesSelectedRegionAndPreservesBounds() {
        val bitmap = Bitmap.createBitmap(800, 400, Bitmap.Config.ARGB_8888)
        for (x in 0 until bitmap.width) {
            for (y in 0 until bitmap.height) {
                bitmap.setPixel(
                    x,
                    y,
                    if (x <
                        400
                    ) {
                        Color.RED
                    } else {
                        Color.BLUE
                    }
                )
            }
        }
        val bytes = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.toByteArray()
        val encoded = LocalImages.sanitize(bytes, true, crop = ImageCrop(zoom = 2f, x = .8f))
        val saved = requireNotNull(LocalImages.bitmap(encoded))
        assertEquals(saved.width, saved.height)
        val pixel = saved.getPixel(saved.width / 2, saved.height / 2)
        assertTrue(Color.blue(pixel) > 200 && Color.red(pixel) < 30)
        bitmap.recycle()
        saved.recycle()
    }
}
