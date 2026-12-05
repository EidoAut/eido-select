/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide phase four visual test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.up
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.Contact
import com.eido.select.domain.ConversationMessage
import com.eido.select.domain.Evidence
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.Provenance
import com.eido.select.domain.Recommendation
import com.eido.select.media.LocalImages
import com.eido.select.ui.EidoComposer
import com.eido.select.ui.EidoIntelligenceResult
import com.eido.select.ui.EidoMessage
import com.eido.select.ui.EidoNavigation
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.EidoTopAppBar
import com.eido.select.ui.NetworkViewModel
import com.eido.select.ui.ProfileEditor
import com.eido.select.ui.activity
import com.eido.select.ui.fieldLabel
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Explicit opt-in; synthetic fixtures in the demo database on a disposable emulator only. */
class PhaseFourVisualTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Resolves the current activity locale so semantic selectors match the rendered resource labels.
     */
    private fun text(id: Int) = compose.activity.getString(id)

    /**
     * Writes the observed rendered image as visual evidence; the filename identifies the synthetic
     * test state.
     */
    private fun capture(name: String) {
        compose.waitForIdle()
        android.os.SystemClock.sleep(450)
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().let { image ->
            compose.activity.filesDir.resolve("phase4-$name.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    /**
     * Regression: compact card editor preserves optional information.
     */
    @Test fun compactCardEditorPreservesOptionalInformation() {
        val original =
            Contact(
                name = "Synthetic owner",
                description = "Keep this description",
                website = "https://example.com",
                facts = listOf(Fact(Field.SKILL, "PLC"))
            )
        var saved: Contact? = null
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme { ProfileEditor(original, true, {}, { saved = it }) }
            }
        }
        compose.onNodeWithText(text(R.string.add_photo)).assertIsDisplayed()
        compose.onNodeWithText(text(R.string.description)).assertDoesNotExist()
        capture("compact-card-editor")
        compose.onNodeWithText(text(R.string.card_optional_details)).performScrollTo().performClick()
        compose.onNodeWithText(original.description).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(text(R.string.save)).performClick()
        compose.runOnIdle {
            org.junit.Assert.assertEquals(original.description, saved?.description)
            org.junit.Assert.assertEquals(original.website, saved?.website)
            org.junit.Assert.assertEquals(original.facts, saved?.facts)
        }
    }

    /**
     * Regression: realistic dossier and conversation.
     */
    @Test fun realisticDossierAndConversation() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("phase4") == "true")
        val vm = ViewModelProvider(compose.activity)[NetworkViewModel::class.java]
        vm.demo(true)
        compose.waitUntil(10000) { vm.state.value.demo }
        vm.clear()
        compose.waitUntil(10000) { !vm.state.value.busy && vm.state.value.contacts.isEmpty() }
        val c =
            Contact(
                name = "Alexandra María Fernández-Williams",
                role = "Senior industrial automation and commissioning engineer",
                company = "Example Engineering / Example Technical Services",
                description = (
                    "Synthetic professional profile for interface review. Supports commissioning " +
                        "teams and industrial control systems."
                    ),
                phone = "+442079460018",
                email = "alexandra@example.com",
                website = "https://example.com",
                linkedIn = "https://www.linkedin.com",
                notes = "Synthetic private follow-up note. Never shared with an assistant.",
                followUp = 1700000000000L,
                facts =
                    listOf(
                        Fact(Field.SKILL, "Siemens TIA Portal", Provenance.VERIFIED),
                        Fact(Field.LANGUAGE, "German"),
                        Fact(Field.CITY, "Madrid"),
                        Fact(Field.COUNTRY, "Spain"),
                        Fact(Field.AVAILABILITY, "Project availability to confirm")
                    ) +
                        (1..18).map { Fact(Field.SKILL, "Industrial competency $it") }
            )
        val portrait = InstrumentationRegistry.getInstrumentation().context.assets.open("synthetic-engineer.png").use {
            LocalImages.sanitize(it.readBytes(), true)
        }
        vm.save(c.copy(appearance = CardAppearance(photo = portrait)))
        vm.save(
            Contact(
                name = "Daniel Becker",
                role = "Control systems architect",
                company = "Example Controls",
                facts = listOf(Fact(Field.SKILL, "PLC programming"))
            )
        )
        vm.save(Contact(name = "Sarah Laurent", company = "Example Energy"))
        vm.save(Contact(name = "Incomplete synthetic profile"))
        compose.waitUntil(10000) { vm.state.value.contacts.size == 4 }
        for (locale in listOf("en", "es")) {
            compose.runOnUiThread { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(locale)) }
            compose.waitUntil(10000) { compose.activity.resources.configuration.locales[0].language == locale }
            compose.onNodeWithContentDescription(text(R.string.network)).performClick()
            capture("$locale-long-network")
            compose.onNodeWithText(c.name).performClick()
            compose.onNodeWithText(text(R.string.profile_overview_tab)).performScrollTo().performClick()
            compose.onNodeWithContentDescription(text(R.string.profile_operations)).performScrollTo()
            capture("$locale-dossier")
            compose.onNodeWithText(text(R.string.profile_expertise_tab)).performScrollTo().performClick()
            compose.onNodeWithText("Industrial competency 18").performScrollTo().assertIsDisplayed()
            capture("$locale-professional-details")
            // Return through the vertical profile before scrolling the horizontal tab strip.
            compose.onNodeWithContentDescription(text(R.string.profile_operations)).performScrollTo()
            compose.onNodeWithText(text(R.string.profile_activity_tab)).performScrollTo().performClick()
            compose.onNodeWithText(c.notes).performScrollTo().assertIsDisplayed()
            capture("$locale-private-activity")
            compose.onNodeWithContentDescription(text(R.string.back)).performClick()
        }
        compose.runOnUiThread { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) }
        compose.waitUntil(10000) { compose.activity.resources.configuration.locales[0].language == "en" }
        val result =
            Recommendation(
                c,
                12.0,
                listOf(Evidence("SKILL", "PLC", "Siemens TIA Portal", Provenance.VERIFIED)),
                listOf("LANGUAGE:French"),
                listOf("CERTIFICATION:ISO 9001")
            )
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    Scaffold(topBar = { EidoTopAppBar() }, bottomBar = {
                        Column {
                            Box(Modifier.padding(EidoTokens.Small)) { EidoComposer("", {}, {}, true) }
                            EidoNavigation(3) {}
                        }
                    }) { padding ->
                        LazyColumn(
                            Modifier.padding(padding),
                            contentPadding = PaddingValues(EidoTokens.Page),
                            verticalArrangement = Arrangement.spacedBy(EidoTokens.Space)
                        ) {
                            item {
                                Text(
                                    "Synthetic conversation / presentation only",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            item { EidoMessage(ConversationMessage(true, "Find a PLC specialist who speaks French.")) }
                            item {
                                EidoMessage(
                                    ConversationMessage(
                                        false,
                                        (
                                            "Alexandra has recorded Siemens TIA Portal expertise. " +
                                                "French is not supported by " +
                                                "the recorded languages. Confirm certification before proceeding."
                                            )
                                    )
                                )
                            }
                            item { EidoIntelligenceResult(c, result) {} }
                            item { EidoMessage(ConversationMessage(false, "", verifiedResultCount = 1)) }
                        }
                    }
                }
            }
        }
        capture("generated-presentation")
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text(R.string.intelligence_evidence)))
        compose.onNodeWithText(text(R.string.intelligence_evidence)).performScrollTo().performClick()
        compose.onNodeWithText(
            text(R.string.unmet) + ": " + text(fieldLabel(Field.LANGUAGE)) + ":French"
        ).performScrollTo().assertIsDisplayed()
        capture("grounded-evidence")
        compose.runOnUiThread { AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList()) }
    }
}
