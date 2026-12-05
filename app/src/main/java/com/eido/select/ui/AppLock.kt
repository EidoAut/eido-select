/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide app lock for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.eido.select.R
import com.eido.select.data.Settings
import com.eido.select.integrations.DeviceAuthentication
import kotlinx.coroutines.flow.map

val LocalAppUnlocked = staticCompositionLocalOf { true }
val LocalAuthenticationGranted = staticCompositionLocalOf<() -> Unit> { {} }

/**
 * Gates child content behind the configured device authentication and observes activity lifecycle
 * relocking.
 */
@Composable fun AppLock(settings: Settings, content: @Composable () -> Unit) {
    val enabled by remember(settings) {
        settings.appLock.map { it as Boolean? }
    }.collectAsStateWithLifecycle(initialValue = null)
    var unlocked by remember { mutableStateOf(false) }
    var hasUnlocked by remember { mutableStateOf(false) }
    var authenticating by remember { mutableStateOf(false) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val activity = LocalContext.current.activity() as? FragmentActivity
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_STOP) unlocked = false }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val accessible = enabled == false || (enabled == true && unlocked)
    if (accessible) hasUnlocked = true
    DisposableEffect(activity, enabled) {
        if (enabled == true) activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE) }
    }
    val lockContent: @Composable () -> Unit = {
        Surface(Modifier.fillMaxSize()) {
            Column(
                Modifier.fillMaxSize().padding(EidoTokens.Page),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (enabled == null) {
                    CircularProgressIndicator()
                } else {
                    Text(stringResource(R.string.locked), style = MaterialTheme.typography.headlineSmall)
                    Button(enabled = !authenticating && activity != null, onClick = {
                        authenticating = true
                        DeviceAuthentication.authenticate(activity!!) {
                            unlocked = it
                            authenticating = false
                        }
                    }) { Text(stringResource(R.string.unlock)) }
                }
            }
        }
    }
    Box(Modifier.fillMaxSize()) {
        if (hasUnlocked) {
            Box(if (accessible) Modifier else Modifier.clearAndSetSemantics {}) {
                CompositionLocalProvider(
                    LocalAppUnlocked provides accessible,
                    LocalAuthenticationGranted provides { unlocked = true }
                ) { content() }
            }
        }
        if (!accessible) {
            // A modal window covers subordinate editor/picker dialogs as well as the activity.
            // Keeping their composition preserves drafts and ActivityResult registrations.
            if (hasUnlocked) {
                Dialog(
                    onDismissRequest = {},
                    properties = DialogProperties(
                        dismissOnBackPress = false,
                        dismissOnClickOutside = false,
                        usePlatformDefaultWidth = false,
                        decorFitsSystemWindows = false
                    )
                ) { lockContent() }
            } else {
                lockContent()
            }
        }
    }
}
