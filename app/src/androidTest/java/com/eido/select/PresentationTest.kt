/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide presentation test for EIDO Select.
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
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.ui.AssistantWelcome
import com.eido.select.ui.ContactActions
import com.eido.select.ui.EidoContactCard
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.ProfileIdentity
import com.eido.select.ui.ProfileNoteDialog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** In-memory presentation fixtures; never loads a model or writes owner contact storage. */
class PresentationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: cancelling note does not save.
     */
    @Test fun cancellingNoteDoesNotSave() {
        var saved: String? = null
        var dismissed = false
        show { ProfileNoteDialog("Existing private note", { dismissed = true }, { saved = it }) }
        compose.onNodeWithText("Existing private note").performTextReplacement("Unsaved change")
        compose.onNodeWithText(text(R.string.cancel)).performClick()
        compose.runOnIdle {
            assertTrue(dismissed)
            assertNull(saved)
        }
    }

    /**
     * Regression: saving note returns edited text.
     */
    @Test fun savingNoteReturnsEditedText() {
        var saved: String? = null
        show { ProfileNoteDialog("Existing private note", {}, { saved = it }) }
        compose.onNodeWithText("Existing private note").performTextReplacement("Follow up next week")
        compose.onNodeWithText(text(R.string.save)).performClick()
        compose.runOnIdle { assertEquals("Follow up next week", saved) }
    }

    /**
     * Regression: suggestions populate draft only and cards remain readable.
     */
    @Test fun suggestionsPopulateDraftOnlyAndCardsRemainReadable() {
        var selected: String? = null
        show { AssistantWelcome { selected = it } }
        capture("assistant")
        listOf(
            R.string.intelligence_suggestion,
            R.string.assistant_suggestion_skills,
            R.string.assistant_suggestion_language
        )
            .forEach { resource ->
                compose.onNodeWithText(text(resource)).performScrollTo().performClick()
                compose.runOnIdle { assertEquals(text(resource), selected) }
            }
        show {
            EidoContactCard(
                Contact(
                    name = "Alexandra María Fernández-Williams",
                    role = "Senior automation and commissioning engineer",
                    company = "Example Engineering / Technical Services",
                    facts = listOf(Fact(Field.SKILL, "Industrial automation"))
                ),
                {}
            )
            EidoContactCard(Contact(name = "Alex Demo"), {})
        }
        compose.onNodeWithText("Senior automation and commissioning engineer").assertExists()
        compose.onNodeWithText("Example Engineering / Technical Services").assertExists()
        capture("contacts")
    }

    /**
     * Regression: profile channels respect available data.
     */
    @Test fun profileChannelsRespectAvailableData() {
        val contact = Contact(
            name = "Alex Morgan",
            role = "Automation engineer",
            phone = "+1 202 555 0143",
            email = "alex@example.com",
            linkedIn = "https://www.linkedin.com/",
            website = "https://example.com/"
        )
        show {
            ProfileIdentity(contact)
            ContactActions(contact, expanded = true)
        }
        listOf(R.string.linkedin, R.string.whatsapp, R.string.call, R.string.send_email, R.string.website)
            .forEach { compose.onNodeWithContentDescription(text(it)).assertExists() }
        capture("profile-channels")
        show { ContactActions(contact.copy(phone = "2025550143", linkedIn = ""), expanded = true) }
        compose.onNodeWithContentDescription(text(R.string.whatsapp)).assertDoesNotExist()
        compose.onNodeWithContentDescription(text(R.string.linkedin)).assertDoesNotExist()
        show { ContactActions(contact.copy(linkedIn = "https://linkedin.com.example.com"), expanded = true) }
        compose.onNodeWithContentDescription(text(R.string.linkedin)).assertDoesNotExist()
    }

    /**
     * Resolves the current activity locale so semantic selectors match the rendered resource labels.
     */
    private fun text(resource: Int) = compose.activity.getString(resource)

    /**
     * Installs the supplied synthetic Compose content on the activity thread for interaction and
     * screenshot assertions.
     */
    private fun show(content: @Composable () -> Unit) {
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    Surface(Modifier.fillMaxSize(), color = EidoTokens.Obsidian) {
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
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        compose.activity.filesDir.resolve("presentation-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
}
