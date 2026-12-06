/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide phase three ui test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.cancel
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.Contact
import com.eido.select.domain.ConversationMessage
import com.eido.select.domain.DemoData
import com.eido.select.domain.Evidence
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.Provenance
import com.eido.select.domain.Recommendation
import com.eido.select.ui.EidoContactCard
import com.eido.select.ui.EidoIntelligenceResult
import com.eido.select.ui.EidoMessage
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.EidoTopAppBar
import com.eido.select.ui.NetworkViewModel
import com.eido.select.ui.ProfileFactSection
import com.eido.select.ui.activity
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

private const val RESTORATION_TIMEOUT_MS = 10_000L

/** Synthetic emulator-only navigation and UI presentation checks; no fake inference in production. */
class PhaseThreeUiTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Resolves the current activity locale so semantic selectors match the rendered resource labels.
     */
    private fun text(id: Int) = compose.activity.getString(id)

    /**
     * Prepares isolated demonstration records and waits for their observable state before returning
     * fixture access.
     */
    private fun seed(): NetworkViewModel {
        val vm = ViewModelProvider(compose.activity)[NetworkViewModel::class.java]
        vm.demo(true)
        compose.waitUntil(10000) { vm.state.value.demo }
        vm.clear()
        compose.waitUntil(10000) { !vm.state.value.busy && vm.state.value.contacts.isEmpty() }
        DemoData.contacts().forEach(vm::save)
        compose.waitUntil(10000) { vm.state.value.contacts.size == 50 }
        return vm
    }

    /**
     * Regression: search scroll and filters survive profile and recreation.
     */
    @Test fun searchScrollAndFiltersSurviveProfileAndRecreation() {
        seed()
        compose.onNodeWithContentDescription(text(R.string.network), useUnmergedTree = true).performClick()
        compose.onNodeWithContentDescription(text(R.string.search_hint)).performTextInput("Demo")
        compose.onNodeWithContentDescription(text(R.string.filters)).performClick()
        compose.onNodeWithText(text(R.string.sort_recent)).performClick()
        compose.onNodeWithText(text(R.string.confirm)).performScrollTo().performClick()
        compose.onNodeWithTag("network-list").performScrollToNode(hasText("Daniel Demo 8"))
        compose.onNodeWithText("Daniel Demo 8", substring = true).performClick()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        awaitRestoredContact()
        compose.onNodeWithText("Daniel Demo 8", substring = true).assertIsDisplayed()
        compose.activityRule.scenario.recreate()
        awaitRestoredContact()
        compose.onNodeWithText("Daniel Demo 8", substring = true).assertIsDisplayed()
        compose.onNodeWithTag("network-list").performScrollToIndex(0)
        compose.onNode(hasSetTextAction() and hasText("Demo")).assertExists()
        compose.onNodeWithTag("network-list").performScrollToNode(hasText(text(R.string.active_filters)))
        compose.onNodeWithText(text(R.string.active_filters)).assertIsDisplayed()
    }

    /**
     * Waits for navigation/layout and asynchronous lock preferences without scrolling the list.
     * A lost saved position still fails within the bounded deadline instead of being repaired by the test.
     */
    private fun awaitRestoredContact() {
        compose.waitUntil(RESTORATION_TIMEOUT_MS) {
            compose.onNodeWithText("Daniel Demo 8", substring = true).isDisplayed()
        }
    }

    /**
     * Regression: unsaved editor requires explicit discard.
     */
    @Test fun unsavedEditorRequiresExplicitDiscard() {
        seed()
        compose.onNodeWithContentDescription(text(R.string.network), useUnmergedTree = true).performClick()
        compose.onNodeWithContentDescription(text(R.string.add_contact)).performClick()
        compose.onNodeWithText(text(R.string.add_manual)).performClick()
        compose.onNodeWithText(text(R.string.name)).performTextInput("Unsaved synthetic contact")
        compose.onNodeWithText(text(R.string.cancel)).performClick()
        compose.onNodeWithText(text(R.string.discard_title)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.keep_editing)).performClick()
        compose.onNodeWithText("Unsaved synthetic contact").assertExists()
        compose.onNodeWithText(text(R.string.cancel)).performClick()
        compose.onNodeWithText(text(R.string.discard_changes)).performClick()
        compose.onNodeWithText("Unsaved synthetic contact").assertDoesNotExist()
    }

    /**
     * Regression: synthetic conversation and stress capture.
     */
    @Test fun syntheticConversationAndStressCapture() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("visual") == "true")
        val c =
            Contact(
                name = "Alexandra María Fernández-Williams",
                role = "Senior industrial automation and commissioning engineer",
                company = "Example International Engineering and Technical Services",
                facts = listOf(
                    Fact(Field.SKILL, "Siemens TIA Portal", Provenance.VERIFIED),
                    Fact(Field.SKILL, "PLC programming"),
                    Fact(Field.SKILL, "Industrial communication networks"),
                    Fact(Field.LANGUAGE, "German"),
                    Fact(Field.COUNTRY, "Portugal")
                )
            )
        val result =
            Recommendation(
                c,
                12.0,
                listOf(Evidence("SKILL", "PLC", "Siemens TIA Portal", Provenance.VERIFIED)),
                listOf("ISO 9001"),
                listOf("Travel availability")
            )
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    Scaffold(topBar = { EidoTopAppBar() }) { padding ->
                        LazyColumn(
                            Modifier.padding(padding),
                            contentPadding = PaddingValues(EidoTokens.Page),
                            verticalArrangement = Arrangement.spacedBy(EidoTokens.Space)
                        ) {
                            item { EidoMessage(ConversationMessage(true, "Find a PLC programmer who speaks German")) }
                            item { EidoMessage(ConversationMessage(false, "", verifiedResultCount = 1)) }
                            item { EidoIntelligenceResult(c, result) {} }
                            item { EidoContactCard(Contact(name = "Incomplete synthetic profile")) {} }
                        }
                    }
                }
            }
        }
        compose.onRoot().captureToImage().asAndroidBitmap().let { image ->
            compose.activity.filesDir.resolve("phase3-conversation.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text(R.string.intelligence_evidence)))
        compose.onNodeWithText(text(R.string.intelligence_evidence)).performScrollTo().performClick()
        compose.onNodeWithText("ISO 9001", substring = true).performScrollTo().assertIsDisplayed()
        compose.onRoot().captureToImage().asAndroidBitmap().let { image ->
            compose.activity.filesDir.resolve("phase3-evidence.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    Scaffold(topBar = { EidoTopAppBar() }) { padding ->
                        Column(
                            Modifier.padding(padding).verticalScroll(rememberScrollState()).padding(EidoTokens.Page)
                        ) {
                            ProfileFactSection(
                                R.string.profile_competencies,
                                (1..40).map {
                                    Fact(Field.SKILL, "Synthetic technical competency $it")
                                }
                            )
                        }
                    }
                }
            }
        }
        compose.onNodeWithText(
            "Synthetic technical competency 40",
            substring = true
        ).performScrollTo().assertIsDisplayed()
        compose.onRoot().captureToImage().asAndroidBitmap().let { image ->
            compose.activity.filesDir.resolve("phase3-extensive-skills.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }
}
