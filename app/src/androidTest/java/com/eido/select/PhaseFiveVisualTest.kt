/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide phase five visual test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.IntelligenceState
import com.eido.select.domain.NetworkingIntelligenceEngine
import com.eido.select.domain.Provenance
import com.eido.select.domain.Requirement
import com.eido.select.domain.SearchRequest
import com.eido.select.domain.ToolArguments
import com.eido.select.domain.ToolRequest
import com.eido.select.domain.ToolRequirement
import com.eido.select.ui.ComparisonMatrix
import com.eido.select.ui.CompetencyMatrix
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.IntelligenceCriteria
import com.eido.select.ui.IntelligenceTaskBar
import com.eido.select.ui.IntelligenceUiState
import com.eido.select.ui.MatchCoverage
import com.eido.select.ui.NetworkInsightsPanel
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Synthetic, in-memory component fixtures. Never imports into the owner's database. */
class PhaseFiveVisualTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private val contact = Contact(
        name = "Alexandra María Fernández-Williams",
        role = "Senior automation and commissioning engineer",
        company = "Example Engineering / Technical Services",
        facts = listOf(Fact(Field.SKILL, "PLC", Provenance.VERIFIED), Fact(Field.LANGUAGE, "English"))
    )
    private val request = SearchRequest(
        required = listOf(Requirement(Field.SKILL, "PLC")),
        preferred = listOf(Requirement(Field.LANGUAGE, "German"))
    )

    /**
     * Regression: removing criterion applies the visible plan.
     */
    @Test fun removingCriterionAppliesTheVisiblePlan() {
        val plan = ToolRequest("searchContacts", ToolArguments(required = listOf(ToolRequirement(Field.SKILL, "PLC"))))
        var saved: ToolRequest? = null
        compose.runOnUiThread {
            compose.activity.setContent { EidoTheme { IntelligenceCriteria(plan, true) { saved = it } } }
        }
        compose.onNodeWithContentDescription(
            compose.activity.getString(R.string.remove_criterion) + ": PLC"
        ).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.apply_criteria)).performClick()
        compose.runOnIdle { assertTrue(saved?.arguments?.required?.isEmpty() == true) }
    }

    /**
     * Regression: mandatory criterion can become preferred.
     */
    @Test fun mandatoryCriterionCanBecomePreferred() {
        val plan = ToolRequest("searchContacts", ToolArguments(required = listOf(ToolRequirement(Field.SKILL, "PLC"))))
        var saved: ToolRequest? = null
        compose.runOnUiThread {
            compose.activity.setContent { EidoTheme { IntelligenceCriteria(plan, true) { saved = it } } }
        }
        val label = compose.activity.getString(R.string.field_skill) + " · PLC · " +
            compose.activity.getString(R.string.criterion_mandatory)
        compose.onNodeWithText(label).performClick()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.ToggleableState)).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.save)).performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.apply_criteria)).performClick()
        compose.runOnIdle {
            assertTrue(saved?.arguments?.required?.isEmpty() == true)
            assertTrue(saved?.arguments?.preferred == plan.arguments.required)
        }
    }

    /**
     * Regression: synthetic professional surfaces.
     */
    @Test fun syntheticProfessionalSurfaces() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("phase5") == "true")
        show {
            MatchCoverage(NetworkingIntelligenceEngine().evidence(contact, request))
            CompetencyMatrix(contact)
        }
        compose.onNodeWithText(compose.activity.getString(R.string.field_skill)).assertIsDisplayed()
        capture("matrix")
        show { ComparisonMatrix(listOf(contact, Contact(name = "Incomplete synthetic profile")), request, {}) }
        capture("comparison")
        show { NetworkInsightsPanel(listOf(contact)) }
        compose.onNodeWithText(compose.activity.getString(R.string.network_insights)).performClick()
        capture("insights")
        show {
            IntelligenceCriteria(
                ToolRequest(
                    "searchContacts",
                    ToolArguments(
                        required = listOf(ToolRequirement(Field.SKILL, "PLC")),
                        preferred = listOf(ToolRequirement(Field.LANGUAGE, "German"))
                    )
                ),
                true,
                {}
            )
        }
        capture("criteria")
        show { IntelligenceTaskBar(IntelligenceUiState(busy = true, phase = IntelligenceState.INTERPRETING), {}, {}) }
        capture("background-task")
    }

    /**
     * Installs the supplied synthetic Compose content on the activity thread for interaction and
     * screenshot assertions.
     */
    private fun show(content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    Surface(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        Column(
                            Modifier.verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
                            verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
                        ) { content() }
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
        compose.waitForIdle()
        // Capture the synchronized Compose root, not a stale system-compositor frame.
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        compose.activity.filesDir.resolve("phase5-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
}
