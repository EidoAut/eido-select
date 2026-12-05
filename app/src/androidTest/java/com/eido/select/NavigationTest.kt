/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide navigation test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.compose.ui.test.cancel
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression scenarios for navigation using explicitly controlled test inputs.
 */
@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: main destinations and editor are reachable.
     */
    @Test fun mainDestinationsAndEditorAreReachable() {
        val context = compose.activity
        compose.onNodeWithContentDescription(context.getString(R.string.network)).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.add_contact)).performClick()
        compose.onNodeWithText(context.getString(R.string.add_manual)).performClick()
        compose.onAllNodesWithText(context.getString(R.string.name)).onFirst().assertExists()
        compose.onNodeWithText(context.getString(R.string.cancel)).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.intelligence)).performClick()
        compose.onNodeWithText(context.getString(R.string.intelligence_title)).assertExists()
        compose.onNodeWithText(context.getString(R.string.search_with_ai)).assertExists()
        compose.onNodeWithText(context.getString(R.string.search_advanced_filters)).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.objective)).assertExists()
        compose.onNodeWithContentDescription(context.getString(R.string.my_card)).performClick()
        // Navigation remains valid when an earlier isolated visual fixture created a profile.
        compose.onAllNodes(
            hasText(context.getString(R.string.card_empty)) or hasText(context.getString(R.string.show_qr))
        ).onFirst().assertExists()
        compose.onNodeWithContentDescription(context.getString(R.string.settings)).performClick()
        compose.onNodeWithText(context.getString(R.string.language)).assertExists()
    }

    /**
     * Regression: create and delete contact through ui.
     */
    @Test fun createAndDeleteContactThroughUi() {
        val context = compose.activity
        compose.onNodeWithContentDescription(context.getString(R.string.network)).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.add_contact)).performClick()
        compose.onNodeWithText(context.getString(R.string.add_manual)).performClick()
        compose.onAllNodesWithText(context.getString(R.string.name)).onFirst().performTextInput("UI Test Contact")
        compose.onAllNodesWithText(context.getString(R.string.company)).onFirst().performTextInput("Example Testing")
        compose.onNodeWithText(context.getString(R.string.save)).performClick()
        compose.onNodeWithContentDescription(
            context.getString(R.string.search_hint)
        ).performTextInput("UI Test Contact")
        val contactResult = hasText("UI Test Contact") and !hasSetTextAction()
        compose.waitUntil(10000) { compose.onAllNodes(contactResult).fetchSemanticsNodes().isNotEmpty() }
        compose.onNode(contactResult).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.profile_operations)).performClick()
        compose.onNodeWithText(context.getString(R.string.delete)).performClick()
        compose.onAllNodesWithText(context.getString(R.string.delete)).onLast().performClick()
        compose.waitUntil(10000) { compose.onAllNodes(contactResult).fetchSemanticsNodes().isEmpty() }
    }

    /**
     * Regression: integrated intelligence remains optional.
     */
    @Test fun integratedIntelligenceRemainsOptional() {
        val context = compose.activity
        compose.onNodeWithContentDescription(context.getString(R.string.intelligence)).performClick()
        compose.onNodeWithText(context.getString(R.string.search_with_ai)).assertExists()
        compose.onNodeWithText(context.getString(R.string.search_advanced_filters)).performClick()
        compose.onNodeWithContentDescription(context.getString(R.string.objective)).assertExists()
        compose.onNodeWithContentDescription(context.getString(R.string.settings)).performClick()
        compose.onNodeWithText(context.getString(R.string.advanced)).performScrollTo().performClick()
        compose.onNodeWithText(com.eido.select.intelligence.IntegratedModel.descriptor.displayName).assertExists()
    }
}
