/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card review test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.eido.select.domain.CardTextParser
import com.eido.select.domain.Contact
import com.eido.select.ui.ContactCaptureScreen
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.ProfileEditor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/**
 * Regression scenarios for card review using explicitly controlled test inputs.
 */
class CardReviewTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: recognition does not save until explicit confirmation.
     */
    @Test fun recognitionDoesNotSaveUntilExplicitConfirmation() {
        val draft = CardTextParser.parse("Alex Morgan\nalex@example.com")
        var saved: Contact? = null
        compose.activity.setContent {
            EidoTheme { ProfileEditor(draft.contact, false, {}, { saved = it }, draft.recognizedText) }
        }
        compose.waitForIdle()
        assertNull(saved)
        val image = compose.onNode(isDialog()).captureToImage().asAndroidBitmap()
        compose.activity.filesDir.resolve("ocr-review.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it)
        }
        image.recycle()
        compose.onNodeWithText("Alex Morgan").performTextReplacement("Alex Morgan Reviewed")
        compose.waitForIdle()
        compose.onNodeWithText(compose.activity.getString(R.string.save)).assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(draft.contact.copy(name = "Alex Morgan Reviewed"), saved) }
    }

    /**
     * Regression: cancel never saves arecognized card.
     */
    @Test fun cancelNeverSavesARecognizedCard() {
        val draft = CardTextParser.parse("Alex Morgan\nalex@example.com")
        var saved: Contact? = null
        var dismissed = false
        compose.activity.setContent {
            EidoTheme {
                ProfileEditor(draft.contact, false, { dismissed = true }, { saved = it }, draft.recognizedText)
            }
        }
        compose.onNodeWithText(compose.activity.getString(R.string.cancel)).performClick()
        compose.runOnIdle {
            assertEquals(true, dismissed)
            assertNull(saved)
        }
    }

    /**
     * Regression: photo mode offers an explicit local reader download.
     */
    @Test fun photoModeOffersAnExplicitLocalReaderDownload() {
        compose.activity.setContent {
            EidoTheme {
                Surface(Modifier.fillMaxSize()) { ContactCaptureScreen({}, {}, {}, false, { _, saved -> saved() }) }
            }
        }
        compose.onNodeWithText(compose.activity.getString(R.string.ocr_photo_mode)).performClick()
        compose.waitForIdle()
        compose.onNodeWithText(compose.activity.getString(R.string.ocr_download)).assertIsEnabled()
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        compose.activity.filesDir.resolve("ocr-photo-mode.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it)
        }
        image.recycle()
    }

    /**
     * Bounds and deterministic constants for this test fixture; no production configuration is
     * changed.
     */
    private companion object {
        const val PNG_QUALITY = 100
    }
}
