/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide app lock test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.window.Dialog
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.Settings
import com.eido.select.ui.AppLock
import com.eido.select.ui.EidoTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Tests the modal privacy gate, not hardware biometric authentication. Emulator only. */
class AppLockTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: lock covers subordinate dialog and blocks dismissal.
     */
    @Test fun lockCoversSubordinateDialogAndBlocksDismissal() = runBlocking {
        val settings = Settings(compose.activity.applicationContext)
        settings.setAppLock(false)
        try {
            compose.runOnUiThread {
                compose.activity.setContent {
                    EidoTheme {
                        AppLock(settings) {
                            Text("Protected activity")
                            Dialog(onDismissRequest = {
                            }) { Surface(Modifier.fillMaxSize()) { Text("Protected editor") } }
                        }
                    }
                }
            }
            compose.onNodeWithText("Protected editor").assertExists()
            settings.setAppLock(true)
            val unlock = compose.activity.getString(R.string.unlock)
            compose.waitUntil(10000) { compose.onAllNodesWithText(unlock).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithText(unlock).assertIsDisplayed()
            val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
            automation.waitForIdle(500, 5000)
            /**
             * Traverses accessibility descendants to detect whether protected content is exposed while
             * locked.
             */
            fun texts(node: android.view.accessibility.AccessibilityNodeInfo?): List<String> {
                if (node == null) return emptyList()
                return listOfNotNull(node.text?.toString()) +
                    (0 until node.childCount).flatMap { texts(node.getChild(it)) }
            }
            val visible = texts(automation.rootInActiveWindow)
            assertTrue(visible.contains(unlock))
            assertFalse(visible.contains("Protected editor"))
            automation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
            compose.onNodeWithText(unlock).assertIsDisplayed()
        } finally {
            settings.setAppLock(false)
        }
        Unit
    }

    /**
     * Regression: import completing while locked waits for unlock.
     */
    @Test fun importCompletingWhileLockedWaitsForUnlock() = runBlocking {
        val settings = Settings(compose.activity.applicationContext)
        settings.setAppLock(false)
        val settingsLabel = compose.activity.getString(R.string.settings)
        compose.waitUntil(10000) {
            compose.onAllNodesWithContentDescription(settingsLabel).fetchSemanticsNodes().isNotEmpty()
        }
        val vm = androidx.lifecycle.ViewModelProvider(compose.activity)[com.eido.select.ui.NetworkViewModel::class.java]
        compose.waitForIdle()
        try {
            settings.setAppLock(true)
            val unlock = compose.activity.getString(R.string.unlock)
            compose.waitUntil(10000) { compose.onAllNodesWithText(unlock).fetchSemanticsNodes().isNotEmpty() }
            val archive = com.eido.select.domain.Archive(
                contacts = listOf(com.eido.select.domain.Contact(name = "Sensitive pending import"))
            )
            vm.preview(com.eido.select.domain.CardCodec.backup(archive))
            compose.waitUntil(10000) { vm.state.value.imported != null }
            compose.onNodeWithText(unlock).assertIsDisplayed()
            compose.onNodeWithText("Sensitive pending import", substring = true).assertDoesNotExist()
            settings.setAppLock(false)
            compose.waitUntil(10000) {
                compose.onAllNodesWithText(
                    "Sensitive pending import",
                    substring = true
                ).fetchSemanticsNodes().isNotEmpty()
            }
        } finally {
            vm.cancelImport()
            settings.setAppLock(false)
        }
        Unit
    }
}
