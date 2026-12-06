/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide refinement visual test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.cancel
import androidx.compose.ui.test.hasAnyChild
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModelProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.Contact
import com.eido.select.domain.DemoData
import com.eido.select.media.LocalImages
import com.eido.select.ui.NetworkViewModel
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Opt-in disposable-emulator visual fixtures. Never run against the user's phone. */
class RefinementVisualTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Writes the observed rendered image as visual evidence; the filename identifies the synthetic
     * test state.
     */
    private fun capture(name: String) {
        compose.waitForIdle()
        android.os.SystemClock.sleep(450) // Wait for platform-window animation, outside the UI thread.
        InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot().let { image ->
            compose.activity.filesDir.resolve("refinement-$name.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    /**
     * Regression: all destinations in both languages.
     */
    @Test fun allDestinationsInBothLanguages() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("visual") == "true")
        val context = compose.activity.applicationContext
        val vm = ViewModelProvider(compose.activity)[NetworkViewModel::class.java]
        vm.demo(true)
        compose.waitUntil(10000) { vm.state.value.demo }
        vm.clear()
        compose.waitUntil(10000) { !vm.state.value.busy && vm.state.value.contacts.isEmpty() }
        val bitmap = Bitmap.createBitmap(480, 480, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.rgb(38, 58, 48))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color =
                Color.rgb(174, 193, 184)
        }
        canvas.drawCircle(240f, 170f, 85f, paint)
        canvas.drawOval(80f, 280f, 400f, 550f, paint)
        val image = ByteArrayOutputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            LocalImages.sanitize(it.toByteArray(), true)
        }
        bitmap.recycle()
        val logo = context.resources.openRawResource(R.drawable.eido_logo).use {
            LocalImages.sanitize(it.readBytes(), false, preserveAlpha = true)
        }
        val owner =
            Contact(
                name = "Alex Morgan",
                role = "Industrial automation engineer",
                company = "Example Engineering",
                email = "alex@example.com",
                phone = "+442079460018",
                appearance = CardAppearance(photo = image, logo = logo),
                sharedFields = setOf("name", "role", "company", "email", "phone", "photo", "logo")
            )
        vm.save(owner, true)
        DemoData.contacts().take(6).forEach { vm.save(it.copy(appearance = CardAppearance(photo = image))) }
        compose.waitUntil(10000) { vm.state.value.contacts.size == 6 && vm.state.value.profile?.name == owner.name }
        for (locale in listOf("en", "es")) {
            compose.runOnUiThread { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(locale)) }
            compose.waitUntil(10000) { compose.activity.resources.configuration.locales[0].language == locale }
            val labels =
                listOf(R.string.overview, R.string.network, R.string.scan, R.string.intelligence, R.string.my_card)
            val names = listOf("overview", "network", "scan", "intelligence", "card")
            labels.forEachIndexed { index, label ->
                compose.onNodeWithContentDescription(
                    compose.activity.getString(label),
                    useUnmergedTree = true
                ).performClick()
                compose.waitForIdle()
                capture("$locale-${names[index]}")
            }
            compose.onNodeWithContentDescription(
                compose.activity.getString(R.string.network),
                useUnmergedTree = true
            ).performClick()
            compose.onNodeWithContentDescription(
                compose.activity.getString(R.string.search_hint)
            ).performTextReplacement("Alex")
            compose.onNodeWithContentDescription(compose.activity.getString(R.string.search_hint)).performImeAction()
            capture("$locale-search-results")
            compose.onNodeWithContentDescription(compose.activity.getString(R.string.filters)).performClick()
            capture("$locale-filters")
            compose.onNodeWithText(compose.activity.getString(R.string.confirm)).performScrollTo().performClick()
            compose.onNodeWithText("Alex Demo 1", substring = true).performClick()
            capture("$locale-profile")
            compose.onNodeWithContentDescription(compose.activity.getString(R.string.profile_operations)).performClick()
            compose.onNodeWithText(compose.activity.getString(R.string.edit)).performClick()
            capture("$locale-editor")
            compose.onNodeWithText(compose.activity.getString(R.string.cancel)).performClick()
            compose.onNodeWithContentDescription(compose.activity.getString(R.string.back)).performClick()
            compose.onNodeWithContentDescription(
                compose.activity.getString(R.string.intelligence),
                useUnmergedTree = true
            ).performClick()
            compose.onNodeWithContentDescription(
                compose.activity.getString(R.string.objective)
            ).performTextReplacement("Siemens")
            compose.onNode(
                hasContentDescription(compose.activity.getString(R.string.search)) and hasClickAction() and
                    !hasAnyChild(hasText(compose.activity.getString(R.string.nav_ai)))
            ).performClick()
            compose.waitUntil(10000) { vm.state.value.searched && !vm.state.value.busy }
            capture("$locale-recommendations")
            compose.onNodeWithContentDescription(compose.activity.getString(R.string.settings)).performClick()
            capture("$locale-settings")
            compose.onNodeWithContentDescription(compose.activity.getString(R.string.back)).performClick()
        }
        compose.runOnUiThread { AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList()) }
    }
}
