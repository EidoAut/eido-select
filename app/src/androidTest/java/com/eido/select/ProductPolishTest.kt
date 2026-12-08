/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide product polish test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.eido.select.domain.Contact
import com.eido.select.domain.IntelligenceState
import com.eido.select.integrations.CardRenderer
import com.eido.select.ui.CardPresetGallery
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.IntelligenceAvailability
import com.eido.select.ui.IntelligenceTaskBar
import com.eido.select.ui.IntelligenceUiState
import com.eido.select.ui.ProfileContactDetails
import com.eido.select.ui.ScannerScreen
import com.eido.select.ui.SearchModeChoice
import com.eido.select.ui.applyTo
import com.eido.select.ui.cardPresets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Synthetic visual and interaction evidence; never downloads or queries a model. */
class ProductPolishTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val contact = Contact(
        name = "Alex Morgan",
        role = "Automation engineer",
        company = "Example Engineering",
        phone = "+1 202 555 0143",
        email = "alex@example.com",
        website = "https://example.com",
        linkedIn = "https://www.linkedin.com/"
    )

    /**
     * Regression: both search routes stay available.
     */
    @Test fun bothSearchRoutesStayAvailable() {
        var filters: Boolean? = null
        show { SearchModeChoice(null) { filters = it } }
        compose.onNodeWithText(text(R.string.search_advanced_filters)).performClick()
        compose.runOnIdle { assertEquals(true, filters) }
        compose.onNodeWithText(text(R.string.search_with_ai)).performClick()
        compose.runOnIdle { assertEquals(false, filters) }
        capture("search-modes")
    }

    /**
     * Regression: warmup is quiet but query work is visible.
     */
    @Test fun warmupIsQuietButQueryWorkIsVisible() {
        val loading = IntelligenceUiState(busy = true, phase = IntelligenceState.INITIALIZING)
        show { IntelligenceTaskBar(loading.copy(silentWarmup = true), {}, {}) }
        compose.onNodeWithText(text(R.string.intelligence_loading)).assertDoesNotExist()
        show { IntelligenceTaskBar(loading, {}, {}) }
        compose.onNodeWithText(text(R.string.intelligence_loading)).assertExists()
    }

    /**
     * Regression: templates preserve contact and sharing.
     */
    @Test fun templatesPreserveContactAndSharing() {
        show { CardPresetGallery(contact) {} }
        compose.onNodeWithText(text(R.string.card_emerald)).assertIsEnabled()
        capture("card-gallery")
        cardPresets.forEachIndexed { index, preset ->
            val chosen = preset.applyTo(contact)
            assertEquals(contact.name, chosen.name)
            assertEquals(contact.sharedFields, chosen.sharedFields)
            assertEquals(contact.appearance.photo, chosen.appearance.photo)
            val bitmap = CardRenderer.render(compose.activity, chosen)
            assertEquals(CardRenderer.WIDTH, bitmap.width)
            compose.activity.filesDir.resolve("product-card-$index.png").outputStream().use {
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it))
            }
            bitmap.recycle()
        }
        show { ProfileContactDetails(contact) }
        compose.onNodeWithText(contact.email).assertExists()
        capture("contact-details")
    }

    /**
     * Regression: model management requires consent and confirms removal.
     */
    @Test fun modelManagementRequiresConsentAndConfirmsRemoval() {
        val model = compose.activity.intelligenceSession.model(compose.activity.defaultViewModelProviderFactory)
        show { IntelligenceAvailability(IntelligenceUiState(), model) }
        compose.onNodeWithText(text(R.string.download_activate)).assertIsNotEnabled()
        capture("model-download")
        show { IntelligenceAvailability(IntelligenceUiState(installed = true, ready = true), model) }
        compose.onNodeWithText(text(R.string.ai_remove_data)).performClick()
        compose.onNodeWithText(text(R.string.ai_remove_model_confirm)).assertExists()
        compose.onNodeWithText(text(R.string.cancel)).performClick()
        compose.onNodeWithText(text(R.string.ai_remove_model_confirm)).assertDoesNotExist()
    }

    /**
     * Regression: scanner offers gallery and file import.
     */
    @Test fun scannerOffersGalleryAndFileImport() {
        var imported = false
        show(scroll = false) { ScannerScreen({}, { imported = true }, {}) }
        val width = compose.activity.resources.configuration.screenWidthDp.dp - EidoTokens.Page * 2
        compose.onNodeWithTag("scanner-preview")
            .assertWidthIsEqualTo(width).assertHeightIsEqualTo(width)
        compose.onNodeWithContentDescription(text(R.string.gallery_qr))
            .performScrollTo().assertHeightIsAtLeast(EidoTokens.TouchTarget)
        compose.onNodeWithContentDescription(text(R.string.import_file))
            .performScrollTo().assertHeightIsAtLeast(EidoTokens.TouchTarget).performClick()
        compose.runOnIdle { assertTrue(imported) }
        capture("scanner")
    }

    /**
     * Resolves the current activity locale so semantic selectors match the rendered resource labels.
     */
    private fun text(id: Int) = compose.activity.getString(id)

    /**
     * Installs the supplied synthetic Compose content on the activity thread for interaction and
     * screenshot assertions.
     */
    private fun show(scroll: Boolean = true, content: @Composable () -> Unit) {
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    Surface(Modifier.fillMaxSize(), color = EidoTokens.Obsidian) {
                        if (scroll) {
                            Column(
                                Modifier.verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
                                verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
                            ) { content() }
                        } else {
                            content()
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    /**
     * Writes the observed rendered image as visual evidence; the filename identifies the synthetic
     * test state.
     */
    private fun capture(name: String) {
        val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
        compose.activity.filesDir.resolve("product-$name.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
    }
}
