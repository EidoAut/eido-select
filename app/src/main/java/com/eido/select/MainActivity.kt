/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide main activity for EIDO Select.
 * Responsibility: Wire Android entry points and application-owned dependencies.
 */

package com.eido.select

import android.content.Intent
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.data.Settings
import com.eido.select.integrations.IncomingFiles
import com.eido.select.intelligence.IntelligenceTaskService
import com.eido.select.ui.AppLock
import com.eido.select.ui.EidoApp
import com.eido.select.ui.EidoTheme
import com.eido.select.ui.IntelligenceSession
import com.eido.select.ui.LocalIntelligenceModel
import com.eido.select.ui.LocalIntelligenceSession
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Android entry point coordinating incoming imports, lock state and retained intelligence
 * presentation.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    @Inject lateinit var settings: Settings

    @Inject lateinit var intelligenceSession: IntelligenceSession

    /**
     * Routes a new explicit intent into the existing activity without bypassing import review or app
     * locking.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openIntelligence(intent)
        IncomingFiles.accept(intent)
    }

    /**
     * Consumes the explicit notification navigation flag without accepting contact data from the
     * intent.
     */
    private fun openIntelligence(intent: Intent) {
        if (intent.getBooleanExtra(IntelligenceTaskService.OPEN_INTELLIGENCE, false)) {
            intelligenceSession.requestOpen()
            intent.removeExtra(IntelligenceTaskService.OPEN_INTELLIGENCE)
        }
    }

    /**
     * Wires lifecycle-owned UI, lock and process-owned intelligence state without bypassing pending-
     * import authorization.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        if (savedInstanceState == null) IncomingFiles.accept(intent)
        openIntelligence(intent)
        val intelligence = intelligenceSession.model(defaultViewModelProviderFactory, defaultViewModelCreationExtras)
        setContent {
            val dark = isSystemInDarkTheme()
            SideEffect {
                val style = SystemBarStyle.auto(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.TRANSPARENT
                ) { dark }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            CompositionLocalProvider(
                LocalIntelligenceModel provides intelligence,
                LocalIntelligenceSession provides intelligenceSession
            ) {
                EidoTheme { AppLock(settings) { EidoApp(viewModel()) } }
            }
        }
    }
}
