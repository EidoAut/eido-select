/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide intelligence task bar for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eido.select.R
import com.eido.select.data.Settings
import com.eido.select.intelligence.phaseLabel
import com.eido.select.ui.IntelligenceSession

internal val LocalIntelligenceModel = staticCompositionLocalOf<IntelligenceViewModel?> { null }
internal val LocalIntelligenceSession = staticCompositionLocalOf<IntelligenceSession?> { null }

/**
 * Observes configured automatic local-model loading without surfacing query progress during quiet
 * warmup.
 */
@Composable internal fun IntelligenceStartup(vm: IntelligenceViewModel, settings: Settings) {
    val state by vm.state.collectAsStateWithLifecycle()
    val auto by settings.intelligence.autoLoad.collectAsStateWithLifecycle(initialValue = true)
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(state.installed, state.consent, auto) {
        if (state.consent && auto) vm.autoActivate()
    }
    LaunchedEffect(state.busy, state.silentWarmup) {
        if (!state.busy || state.silentWarmup || !state.consent) return@LaunchedEffect
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !settings.intelligence.notificationAsked()) {
            settings.intelligence.markNotificationAsked()
            permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}

/**
 * Displays current inference progress and delegates cancellation; it does not own native engine
 * lifetime.
 */
@Composable internal fun IntelligenceTaskBar(vm: IntelligenceViewModel, open: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    IntelligenceTaskBar(state, vm::cancel, open)
}

/**
 * Displays current inference progress and delegates cancellation; it does not own native engine
 * lifetime.
 */
@Composable internal fun IntelligenceTaskBar(state: IntelligenceUiState, cancel: () -> Unit, open: () -> Unit) {
    if (!state.busy || state.silentWarmup) return
    val context = LocalContext.current
    val allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    Surface(color = EidoTokens.Graphite) {
        Column(Modifier.fillMaxWidth().padding(EidoTokens.Small)) {
            Text(
                stringResource(phaseLabel(state.phase)),
                style = MaterialTheme.typography.labelLarge,
                color = EidoTokens.EidoAccent
            )
            Text(
                stringResource(if (allowed) R.string.ai_background_hint else R.string.ai_background_no_notifications),
                style = MaterialTheme.typography.bodySmall,
                color = EidoTokens.Silver
            )
            val progress = state.progress
            if (progress == null) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            } else {
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            }
            Row {
                TextButton(onClick = open) { Text(stringResource(R.string.ai_open_task)) }
                TextButton(onClick = cancel) { Text(stringResource(R.string.cancel)) }
            }
        }
    }
}
