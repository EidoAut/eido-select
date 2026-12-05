/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide ai walkthrough test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.os.SystemClock
import android.view.WindowManager
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.ui.NetworkViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Records a real installed model through the production UI, using existing demo contacts only. */
class AiWalkthroughTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: natural language search.
     */
    @Test fun naturalLanguageSearch() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("aiWalkthrough") == "true")
        val settings = compose.activity.settings
        check(runBlocking(Dispatchers.IO) { settings.demoMode() && settings.localConsented() })
        val remember = runBlocking(Dispatchers.IO) { settings.rememberHistory() }
        try {
            // Do not read, overwrite or clear either stored conversation during recording.
            runBlocking(Dispatchers.IO) { settings.setRememberHistory(false) }
            record()
        } finally {
            runBlocking(Dispatchers.IO) { settings.setRememberHistory(remember) }
        }
    }

    /**
     * Selects the walkthrough locale and waits for the synthetic presentation to become ready.
     */
    private fun prepareScreen() {
        compose.runOnUiThread { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es")) }
        compose.waitUntil(SETUP_TIMEOUT) { compose.activity.resources.configuration.locales[0].language == "es" }
        compose.waitForIdle()
        compose.runOnUiThread {
            compose.activity.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    /**
     * Exercises a real local query against synthetic demo contacts while the external recorder
     * captures the screen.
     */
    private fun record() {
        prepareScreen()
        val network = ViewModelProvider(compose.activity)[NetworkViewModel::class.java]
        compose.waitUntil(SETUP_TIMEOUT) { network.state.value.demo && network.state.value.contacts.size == DEMO_COUNT }
        check(network.state.value.contacts.map { it.name }.toSet() == setOf("Lucía Romero", "Daniel Weber"))
        val before = network.state.value.contacts
        val model = compose.activity.intelligenceSession.model(compose.activity.defaultViewModelProviderFactory)
        compose.waitUntil(SETUP_TIMEOUT) { model.state.value.ready || model.state.value.error }
        check(model.state.value.ready && !model.state.value.error) { "Installed model did not initialize" }
        check(model.state.value.messages.isEmpty()) { "Recording requires a fresh process conversation" }
        compose.onNodeWithContentDescription(text(R.string.network)).performClick()
        awaitRecorder()
        SystemClock.sleep(READING_MILLIS)
        compose.onNodeWithContentDescription(text(R.string.intelligence)).performClick()
        compose.onNodeWithContentDescription(text(R.string.command_hint)).performTextInput(QUERY)
        SystemClock.sleep(READING_MILLIS)
        val started = SystemClock.elapsedRealtime()
        compose.onNodeWithContentDescription(text(R.string.intelligence_send)).performClick()
        compose.waitUntil(INFERENCE_TIMEOUT) { model.state.value.messages.any { !it.user } || model.state.value.error }
        compose.waitUntil(SETUP_TIMEOUT) { !model.state.value.busy }
        val result = model.state.value
        val evidence = JSONObject().put("query", QUERY).put("syntheticOnly", true)
            .put("model", IntegratedModel.descriptor.id).put("modelSha256", IntegratedModel.descriptor.sha256)
            .put("elapsedMillis", SystemClock.elapsedRealtime() - started).put("error", result.error)
            .put("resultNames", JSONArray(result.results.map { it.name }))
            .put("response", result.messages.lastOrNull { !it.user }?.text)
            .put("plan", result.plan.toString())
        compose.activity.filesDir.resolve("ai-video-evidence.json").writeText(evidence.toString())
        check(!result.error && result.results.map { it.name } == listOf("Lucía Romero"))
        check(network.state.value.contacts == before)
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(QUERY))
        SystemClock.sleep(RESULT_READING_MILLIS)
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Lucía Romero"))
        SystemClock.sleep(RESULT_READING_MILLIS)
        compose.activity.filesDir.resolve("ai-video-done").writeText("done")
        SystemClock.sleep(READING_MILLIS)
    }

    /**
     * Signals readiness and waits for a bounded external recording handshake; a missing recorder fails
     * the test.
     */
    private fun awaitRecorder() {
        val directory = compose.activity.filesDir
        directory.resolve("ai-video-ready").writeText("ready")
        val deadline = SystemClock.elapsedRealtime() + SETUP_TIMEOUT
        while (!directory.resolve("ai-video-start").exists() && SystemClock.elapsedRealtime() < deadline) {
            SystemClock.sleep(POLL_MILLIS)
        }
        check(directory.resolve("ai-video-start").exists())
    }

    /**
     * Resolves the current activity locale so semantic selectors match the rendered resource labels.
     */
    private fun text(id: Int) = compose.activity.getString(id)

    /**
     * Bounds and deterministic constants for this test fixture; no production configuration is
     * changed.
     */
    private companion object {
        const val QUERY = "Necesito alguien que programe PLC y hable español"
        const val DEMO_COUNT = 2
        const val SETUP_TIMEOUT = 60000L
        const val INFERENCE_TIMEOUT = 120000L
        const val READING_MILLIS = 5000L
        const val RESULT_READING_MILLIS = 10000L
        const val POLL_MILLIS = 100L
    }
}
