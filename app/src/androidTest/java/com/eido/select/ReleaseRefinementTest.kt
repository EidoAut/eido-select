/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide release refinement test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.Contact
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.InlineNotice
import com.eido.select.ui.NetworkScreen
import com.eido.select.ui.NetworkViewModel
import com.eido.select.ui.Toggle
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Opt-in emulator-only visual walkthrough. Synthetic demo storage is the only mutable fixture. */
class ReleaseRefinementTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: destinations and profile.
     */
    @Test fun destinationsAndProfile() {
        visualOnly()
        val firstContact = seed()
        listOf(
            R.string.overview to "home",
            R.string.network to "network",
            R.string.scan to "scanner",
            R.string.intelligence to "assistant",
            R.string.my_card to "card"
        ).forEach { (label, name) ->
            navigate(label)
            capture(name)
        }
        compose.onNodeWithText(text(R.string.edit)).performScrollTo().performClick()
        capture("card-editor")
        compose.onNodeWithText(text(R.string.card_preview_styles)).performScrollTo().performClick()
        capture("card-styles")
        compose.onNodeWithText(text(R.string.cancel)).performClick()
        navigate(R.string.network)
        compose.onNodeWithText(firstContact).performScrollTo().performClick()
        capture("profile")
        compose.onNodeWithText(text(R.string.profile_expertise_tab)).performScrollTo().performClick()
        capture("skills")
        navigate(R.string.back)
        navigate(R.string.settings)
        capture("settings")
        compose.onNodeWithText(text(R.string.language)).performScrollTo().performClick()
        capture("settings-expanded")
    }

    /**
     * Regression: empty search has aworking recovery action.
     */
    @Test fun emptySearchHasAWorkingRecoveryAction() {
        visualOnly()
        compose.activity.setContent {
            EidoTheme {
                Surface(Modifier.fillMaxSize()) {
                    NetworkScreen(listOf(Contact(name = "Alex Morgan")), {}, {}, emptySet(), {}, {})
                }
            }
        }
        compose.onNodeWithContentDescription(text(R.string.search_hint)).performTextReplacement("unmatched")
        compose.onNodeWithText(text(R.string.clear_search_filters)).performScrollTo().assertExists()
        capture("empty-search")
        compose.onNodeWithText(text(R.string.clear_search_filters)).performClick()
        compose.onNodeWithText("Alex Morgan").assertExists()
    }

    /**
     * Regression: whole switch row toggles only once.
     */
    @Test fun wholeSwitchRowTogglesOnlyOnce() {
        visualOnly()
        var enabled by mutableStateOf(false)
        var changes = 0
        compose.activity.setContent {
            EidoTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(EidoTokens.Page)) {
                        Toggle(R.string.intelligence_history, enabled) {
                            enabled = it
                            changes++
                        }
                        InlineNotice(R.string.failure_storage, error = true)
                    }
                }
            }
        }
        compose.onNodeWithText(text(R.string.intelligence_history)).performClick()
        compose.runOnIdle {
            assertEquals(true, enabled)
            assertEquals(1, changes)
        }
        capture("error-and-switch")
    }

    /**
     * Prepares isolated demonstration records and waits for their observable state before returning
     * fixture access.
     */
    private fun seed(): String {
        val vm = ViewModelProvider(compose.activity)[NetworkViewModel::class.java]
        vm.demo(true)
        compose.waitUntil(TIMEOUT_MS) { vm.state.value.demo && !vm.state.value.busy }
        vm.clear()
        compose.waitUntil(TIMEOUT_MS) { !vm.state.value.busy && vm.state.value.contacts.isEmpty() }
        vm.demo(true)
        vm.save(Contact(name = "Alex Morgan", role = "Automation engineer", company = "Example Engineering"), true)
        compose.waitUntil(TIMEOUT_MS) {
            val current = vm.state.value
            current.contacts.size == FIXTURE_CONTACTS && current.profile != null
        }
        return vm.state.value.contacts.first().name
    }

    /**
     * Activates a destination by its localized accessible label.
     */
    private fun navigate(label: Int) {
        compose.onNodeWithContentDescription(text(label)).performClick()
    }

    /**
     * Resolves the current activity locale so semantic selectors match the rendered resource labels.
     */
    private fun text(label: Int): String = compose.activity.getString(label)

    /**
     * Requires the explicit visual flag and emulator model before mutating synthetic visual fixtures.
     */
    private fun visualOnly() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("releaseVisual") == "true")
        assumeTrue(android.os.Build.MODEL.contains("sdk", ignoreCase = true))
    }

    /**
     * Writes the observed rendered image as visual evidence; the filename identifies the synthetic
     * test state.
     */
    private fun capture(name: String) {
        compose.waitForIdle()
        android.os.SystemClock.sleep(SETTLE_MS)
        val locale = compose.activity.resources.configuration.locales[0].language
        val image = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
        try {
            compose.activity.filesDir.resolve("release-$locale-$name.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, PNG_QUALITY, it)
            }
        } finally {
            image.recycle()
        }
    }

    /**
     * Bounds and deterministic constants for this test fixture; no production configuration is
     * changed.
     */
    private companion object {
        const val FIXTURE_CONTACTS = 2
        const val TIMEOUT_MS = 10_000L
        const val SETTLE_MS = 350L
        const val PNG_QUALITY = 100
    }
}
