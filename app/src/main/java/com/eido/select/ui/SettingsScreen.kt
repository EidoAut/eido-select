/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide settings screen for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.R
import com.eido.select.integrations.AssistantAvailability
import com.eido.select.integrations.DeviceAuthentication
import kotlinx.coroutines.launch

/**
 * Renders an expandable settings explanation whose expansion state is local to presentation.
 */
@Composable fun Disclosure(
    title: Int,
    initiallyOpen: Boolean = false,
    accessibilityLabel: String? = null,
    leadingIcon: ImageVector? = null,
    content: @Composable () -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(initiallyOpen) }
    val description = stringResource(if (expanded) R.string.section_expanded else R.string.section_collapsed)
    Column(Modifier.fillMaxWidth().animateContentSize(animationSpec = tween(EidoTokens.MotionMillis))) {
        TextButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth().semantics {
                stateDescription = description
                accessibilityLabel?.let { contentDescription = it }
            }
        ) {
            leadingIcon?.let {
                Icon(it, null, tint = EidoTokens.EidoAccent)
                Spacer(Modifier.width(EidoTokens.Small))
            }
            Text(
                stringResource(title),
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
        }
        if (expanded) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = EidoTokens.Compact),
                verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
            ) {
                content()
            }
        }
    }
}

/**
 * Renders appearance, language, privacy and local-intelligence controls through explicit settings
 * callbacks.
 */
@Composable fun SettingsScreen(
    state: NetworkState,
    vm: NetworkViewModel,
    importFile: () -> Unit,
    restore: () -> Unit,
    backup: () -> Unit,
    csv: () -> Unit,
    androidContacts: () -> Unit,
    advanced: () -> Unit,
    customize: () -> Unit,
    intelligence: IntelligenceViewModel = LocalIntelligenceModel.current ?: viewModel()
) {
    var confirm by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ai by intelligence.state.collectAsStateWithLifecycle()
    val authenticated = LocalAuthenticationGranted.current
    val autoLoad by vm.settings.intelligence.autoLoad.collectAsStateWithLifecycle(initialValue = true)
    val locked by vm.settings.appLock.collectAsStateWithLifecycle(initialValue = false)
    val availability = remember { AssistantAvailability.available(context) }
    var syncFailed by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf(false) }
    LaunchedEffect(state.consent) { syncFailed = !AssistantAvailability.sync(context, state.consent) }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
    ) {
        PageHeading(R.string.settings, R.string.settings_intro)
        SettingsGroup(R.string.appearance) {
            TextButton(onClick = customize) { Text(stringResource(R.string.edit_card_design)) }
        }
        SettingsGroup(R.string.language) {
            val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
            listOf(
                "" to R.string.system_language,
                "es" to R.string.spanish,
                "en" to R.string.english
            ).forEach { (tag, label) ->
                Row {
                    RadioButton(selected = current == tag, onClick = {
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                    })
                    TextButton(onClick = {
                        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tag))
                    }) { Text(stringResource(label)) }
                }
            }
        }
        SettingsGroup(R.string.ai_settings) {
            Text(stringResource(R.string.local_setup_help))
            Toggle(R.string.intelligence_consent, ai.consent, intelligence::consent)
            Toggle(R.string.ai_auto_load, autoLoad, intelligence::setAutoLoad)
            TextButton(onClick = {
                context.startActivity(
                    android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
                )
            }) { Text(stringResource(R.string.ai_enable_notifications)) }
            IntelligenceAvailability(ai, intelligence)
            Toggle(R.string.intelligence_history, ai.rememberHistory, intelligence::rememberHistory)
            if (ai.busy && !ai.silentWarmup) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (ai.error) {
                Text(
                    stringResource(ai.failure?.message ?: R.string.intelligence_error),
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        SettingsGroup(R.string.network) {
            TextButton(onClick = androidContacts) { Text(stringResource(R.string.import_android)) }
            Toggle(R.string.demo, state.demo, vm::demo)
            Text(stringResource(R.string.demo_help), style = MaterialTheme.typography.bodySmall)
        }
        SettingsGroup(R.string.permissions_category) {
            Text(stringResource(R.string.biometric_help))
            Toggle(R.string.biometric_lock, locked) { value ->
                val activity = context.activity() as? FragmentActivity
                if (activity == null || !DeviceAuthentication.available(activity)) {
                    authError = true
                } else {
                    DeviceAuthentication.authenticate(activity) { success ->
                        if (success) {
                            authenticated()
                            scope.launch { vm.settings.setAppLock(value) }
                        } else {
                            authError =
                                true
                        }
                    }
                }
            }
            if (authError) Text(stringResource(R.string.biometric_unavailable), color = MaterialTheme.colorScheme.error)
            Text(stringResource(if (availability) R.string.assistant_available else R.string.assistant_unavailable))
            Text(stringResource(R.string.assistant_warning), style = MaterialTheme.typography.bodySmall)
            Toggle(R.string.assistant_consent, state.consent, vm::consent)
            if (syncFailed) Text(stringResource(R.string.assistant_sync_error), color = MaterialTheme.colorScheme.error)
            TextButton(onClick = {
                confirm = true
            }) { Text(stringResource(R.string.delete_all), color = MaterialTheme.colorScheme.error) }
        }
        SettingsGroup(R.string.import_export) {
            TextButton(onClick = importFile) { Text(stringResource(R.string.import_file)) }
            TextButton(onClick = backup) { Text(stringResource(R.string.backup)) }
            TextButton(onClick = restore) { Text(stringResource(R.string.restore)) }
            TextButton(onClick = csv) { Text(stringResource(R.string.export_csv)) }
        }
        TextButton(onClick = advanced, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.advanced)) }
        SettingsGroup(R.string.about) {
            EidoBrandMark()
            Text(stringResource(R.string.app_name))
            Text(stringResource(R.string.brand_provisional), style = MaterialTheme.typography.bodySmall)
            Text(
                context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty(),
                style = MaterialTheme.typography.bodySmall
            )
            Text(stringResource(R.string.onboarding_help))
        }
    }
    if (confirm) {
        AlertDialog(onDismissRequest = {
            confirm = false
        }, text = { Text(stringResource(R.string.delete_confirm)) }, confirmButton = {
            TextButton(onClick = {
                vm.clear()
                confirm =
                    false
            }) { Text(stringResource(R.string.delete)) }
        }, dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } })
    }
}
