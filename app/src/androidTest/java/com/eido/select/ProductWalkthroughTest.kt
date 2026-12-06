/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide product walkthrough test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Color
import android.os.Build
import android.os.SystemClock
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.ui.NetworkViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Opt-in recording of real app interactions, using only the isolated demo store. */
class ProductWalkthroughTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    private lateinit var model: NetworkViewModel
    private lateinit var caption: TextView

    /**
     * Regression: record spanish guide.
     */
    @Test fun recordSpanishGuide() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("walkthrough") == "true")
        assumeTrue(Build.HARDWARE == "ranchu" || Build.HARDWARE == "goldfish")
        prepare()
        attachCaption()
        destination(R.string.network)
        compose.runOnUiThread { caption.text = text(R.string.walkthrough_network) }
        compose.waitForIdle()
        awaitRecorder()
        hold(R.string.walkthrough_network)
        compose.onNodeWithTag("network-list").performScrollToNode(hasText("Lucía Romero"))
        compose.onNodeWithText("Lucía Romero").performClick()
        hold(R.string.walkthrough_profile)
        expertise()
        note()
        search()
        destination(R.string.my_card)
        hold(R.string.walkthrough_card)
        destination(R.string.network)
        hold(R.string.walkthrough_end)
        compose.activity.filesDir.resolve("video-done").writeText("done")
        SystemClock.sleep(READING_MILLIS)
    }

    /**
     * Establishes the test-specific settings and synthetic fixture before executing assertions.
     */
    private fun prepare() {
        compose.runOnUiThread { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("es")) }
        compose.waitUntil(TIMEOUT) { compose.activity.resources.configuration.locales[0].language == "es" }
        compose.waitForIdle()
        model = ViewModelProvider(compose.activity)[NetworkViewModel::class.java]
        model.demo(true)
        compose.waitUntil(TIMEOUT) { model.state.value.demo && !model.state.value.busy }
        model.clear()
        compose.waitUntil(TIMEOUT) { !model.state.value.busy && model.state.value.contacts.isEmpty() }
        val contacts = runBlocking(Dispatchers.IO) { model.settings.demoProfiles.contacts() }
        contacts.forEach(model::save)
        compose.waitUntil(TIMEOUT) { model.state.value.contacts.size == DEMO_COUNT && !model.state.value.busy }
    }

    /**
     * Adds the walkthrough caption overlay to the activity so the recorded action has a localized
     * explanation.
     */
    private fun attachCaption() {
        compose.runOnUiThread {
            val root = compose.activity.findViewById<FrameLayout>(android.R.id.content)
            val height = (CAPTION_HEIGHT * compose.activity.resources.displayMetrics.density).toInt()
            root.getChildAt(0).layoutParams = FrameLayout.LayoutParams(-1, -1).apply { bottomMargin = height }
            caption = TextView(compose.activity).apply {
                textSize = CAPTION_TEXT
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setBackgroundColor(CAPTION_BACKGROUND.toInt())
                setPadding(CAPTION_PADDING, 0, CAPTION_PADDING, 0)
            }
            root.addView(caption, FrameLayout.LayoutParams(-1, height, Gravity.BOTTOM))
        }
    }

    /**
     * Signals readiness and waits for a bounded external recording handshake; a missing recorder fails
     * the test.
     */
    private fun awaitRecorder() {
        val directory = compose.activity.filesDir
        directory.resolve("video-ready").writeText("ready")
        val deadline = SystemClock.elapsedRealtime() + TIMEOUT
        while (!directory.resolve("video-start").exists() && SystemClock.elapsedRealtime() < deadline) {
            SystemClock.sleep(POLL_MILLIS)
        }
        check(directory.resolve("video-start").exists()) { "Recorder did not start" }
    }

    /**
     * Opens the synthetic contact's expertise tab and records the intended walkthrough state.
     */
    private fun expertise() {
        compose.onNodeWithText(text(R.string.profile_expertise_tab)).performScrollTo().performClick()
        compose.onNodeWithText("Siemens TIA Portal").performScrollTo()
        hold(R.string.walkthrough_skills)
        compose.onNodeWithText(text(R.string.field_language)).performScrollTo()
        hold(R.string.walkthrough_skills)
    }

    /**
     * Exercises explicit note creation on a synthetic contact for the recorded walkthrough.
     */
    private fun note() {
        compose.onNodeWithContentDescription(text(R.string.profile_operations)).performScrollTo()
        compose.onNodeWithContentDescription(text(R.string.profile_note_action)).performScrollTo().performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Enviar propuesta de colaboración el lunes.")
        hold(R.string.walkthrough_note)
        compose.onNodeWithText(text(R.string.save)).performClick()
        compose.onNodeWithContentDescription(text(R.string.back)).performClick()
    }

    /**
     * Enters the walkthrough's deterministic contact query and observes its presentation.
     */
    private fun search() {
        compose.onNodeWithContentDescription(text(R.string.search_hint)).performTextInput("PLC")
        compose.onNodeWithContentDescription(text(R.string.search_hint)).performImeAction()
        hold(R.string.walkthrough_search)
        compose.onNodeWithContentDescription(text(R.string.search_hint)).performTextReplacement("")
        destination(R.string.intelligence)
        compose.onNodeWithContentDescription(text(R.string.objective)).performTextInput("PLC")
        compose.onNodeWithContentDescription(text(R.string.search)).performClick()
        compose.waitUntil(TIMEOUT) { model.state.value.searched && !model.state.value.busy }
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Lucía Romero"))
        hold(R.string.walkthrough_engine)
    }

    /**
     * Activates a navigation control using its localized content description.
     */
    private fun destination(label: Int) = compose.onNodeWithContentDescription(text(label)).performClick()

    /**
     * Resolves the current activity locale so semantic selectors match the rendered resource labels.
     */
    private fun text(label: Int) = compose.activity.getString(label)

    /**
     * Updates the recording caption and leaves the observed state visible for the bounded capture
     * interval.
     */
    private fun hold(label: Int) {
        compose.runOnUiThread { caption.text = text(label) }
        compose.waitForIdle()
        SystemClock.sleep(READING_MILLIS)
    }

    /**
     * Bounds and deterministic constants for this test fixture; no production configuration is
     * changed.
     */
    private companion object {
        const val TIMEOUT = 30000L
        const val READING_MILLIS = 6000L
        const val POLL_MILLIS = 100L
        const val DEMO_COUNT = 2
        const val CAPTION_HEIGHT = 80
        const val CAPTION_TEXT = 15f
        const val CAPTION_PADDING = 24
        const val CAPTION_BACKGROUND = 0xFF0B0D10
    }
}
