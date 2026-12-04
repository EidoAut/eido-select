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
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.ui.AssistantWelcome
import com.eido.select.ui.EidoContactCard
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.ProfileNoteDialog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** In-memory presentation fixtures; never loads a model or writes owner contact storage. */
class PresentationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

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

    @Test fun savingNoteReturnsEditedText() {
        var saved: String? = null
        show { ProfileNoteDialog("Existing private note", {}, { saved = it }) }
        compose.onNodeWithText("Existing private note").performTextReplacement("Follow up next week")
        compose.onNodeWithText(text(R.string.save)).performClick()
        compose.runOnIdle { assertEquals("Follow up next week", saved) }
    }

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
        compose.onNodeWithText(
            "Senior automation and commissioning engineer · Example Engineering / Technical Services"
        ).assertExists()
        capture("contacts")
    }

    private fun text(resource: Int) = compose.activity.getString(resource)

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

    private fun capture(name: String) {
        val image = compose.onRoot().captureToImage().asAndroidBitmap()
        compose.activity.filesDir.resolve("presentation-$name.png").outputStream().use {
            image.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        image.recycle()
    }
}
