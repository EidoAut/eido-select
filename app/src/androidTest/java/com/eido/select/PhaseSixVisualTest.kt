/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide phase six visual test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import android.os.Build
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.BackupProgress
import com.eido.select.ui.BackupPhase
import com.eido.select.ui.BackupStatus
import com.eido.select.ui.BackupUiState
import com.eido.select.ui.EidoBrandMark
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.EidoTokens
import com.eido.select.ui.OperationFailure
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test

/** Actual production status components with explicit synthetic state; no backup destination or user data is opened. */
class PhaseSixVisualTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    /**
     * Regression: backup states at configured locale and scale.
     */
    @Test fun backupStatesAtConfiguredLocaleAndScale() {
        assumeTrue(InstrumentationRegistry.getArguments().getString("phase6") == "true")
        assumeTrue(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val states = mapOf(
            "preparing" to BackupUiState(BackupPhase.PREPARING),
            "progress" to BackupUiState(BackupPhase.EXPORTING, BackupProgress(567, 1000)),
            "failure" to BackupUiState(BackupPhase.FAILED, failure = OperationFailure.STORAGE),
            "completed" to BackupUiState(BackupPhase.COMPLETED)
        )
        for ((name, state) in states) {
            show { BackupStatus(state) {} }
            val image = compose.onRoot().captureToImage().asAndroidBitmap()
            compose.activity.filesDir.resolve("phase6-$name.png").outputStream().use {
                image.compress(Bitmap.CompressFormat.PNG, 100, it)
            }
            image.recycle()
        }
    }

    /** Scrollable real Compose roots are captured after idleness, never from a stale compositor frame. */
    private fun show(content: @Composable () -> Unit) {
        compose.runOnUiThread {
            compose.activity.setContent {
                EidoTheme {
                    Surface(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        Column(
                            Modifier.verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
                            verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
                        ) {
                            EidoBrandMark()
                            content()
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
    }
}
