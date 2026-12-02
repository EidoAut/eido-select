package com.eido.select

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.compose.ui.graphics.asAndroidBitmap
import android.graphics.Bitmap

@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun mainDestinationsAndEditorAreReachable() {
        val context = compose.activity
        compose.onAllNodesWithText(context.getString(R.string.network)).onFirst().performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.add_contact)).performClick()
        compose.onAllNodesWithText(context.getString(R.string.name)).onFirst().assertExists()
        compose.onNodeWithText(context.getString(R.string.cancel)).performClick()
        compose.onAllNodesWithText(context.getString(R.string.intelligence)).onFirst().performClick()
        compose.onNodeWithText(context.getString(R.string.intelligence_title)).assertExists()
        compose.onNodeWithText(context.getString(R.string.intelligence_conventional)).performClick()
        compose.onNodeWithText(context.getString(R.string.local_engine)).assertExists()
        compose.onAllNodesWithText(context.getString(R.string.my_card)).onFirst().performClick()
        compose.onNodeWithText(context.getString(R.string.card_empty)).assertExists()
        compose.onNodeWithContentDescription(context.getString(R.string.settings)).performClick()
        compose.onNodeWithText(context.getString(R.string.demo)).assertExists()
    }
    @Test fun createAndDeleteContactThroughUi() {
        val context = compose.activity
        compose.onAllNodesWithText(context.getString(R.string.network)).onFirst().performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.add_contact)).performClick()
        compose.onAllNodesWithText(context.getString(R.string.name)).onFirst().performTextInput("UI Test Contact")
        compose.onAllNodesWithText(context.getString(R.string.company)).onFirst().performTextInput("Example Testing")
        compose.onNodeWithText(context.getString(R.string.save)).performClick()
        compose.onNodeWithText(context.getString(R.string.search_hint)).performTextInput("UI Test Contact")
        val contactResult = hasText("UI Test Contact") and !hasSetTextAction()
        compose.waitUntil(10000) { compose.onAllNodes(contactResult).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(contactResult).performClick()
        compose.onNodeWithText(context.getString(R.string.delete)).performScrollTo().performClick()
        compose.onAllNodesWithText(context.getString(R.string.delete)).onLast().performClick()
        compose.waitUntil(10000) { compose.onAllNodes(contactResult).fetchSemanticsNodes().isEmpty() }
    }
    @Test fun intelligenceModelsRemainOptional() {
        val context = compose.activity
        compose.onAllNodesWithText(context.getString(R.string.intelligence)).onFirst().performClick()
        compose.onNodeWithText(context.getString(R.string.intelligence_no_model)).assertExists()
        compose.onRoot().captureToImage().asAndroidBitmap().let { bitmap -> context.filesDir.resolve("intelligence-chat.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } }
        compose.onNodeWithText(context.getString(R.string.intelligence_models)).performClick()
        compose.onNodeWithText("Qwen3 0.6B · Lite").assertExists()
        compose.onRoot().captureToImage().asAndroidBitmap().let { bitmap -> context.filesDir.resolve("intelligence-models.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } }
    }
}

