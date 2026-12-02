package com.eido.select.ui

import android.os.Build
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.integrations.AssistantAvailability

@Composable fun SettingsScreen(state: NetworkState, vm: NetworkViewModel, importFile: () -> Unit, restore: () -> Unit, backup: () -> Unit, csv: () -> Unit, androidContacts: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }; val context = LocalContext.current
    val availability = remember { AssistantAvailability.available(context) }
    var syncFailed by remember { mutableStateOf(false) }
    LaunchedEffect(state.consent) { syncFailed = !AssistantAvailability.sync(context, state.consent) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.settings), style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(R.string.onboarding_help)); Toggle(R.string.demo, state.demo, vm::demo); Text(stringResource(R.string.demo_help), color = EidoTokens.Silver)
        HorizontalDivider(); Text(stringResource(R.string.assistant), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(if (availability) R.string.assistant_available else R.string.assistant_unavailable))
        Text(stringResource(R.string.assistant_warning), color = EidoTokens.Silver)
        Toggle(R.string.assistant_consent, state.consent, vm::consent)
        if (syncFailed) Text(stringResource(R.string.assistant_sync_error), color = MaterialTheme.colorScheme.error)
        HorizontalDivider(); OutlinedButton(onClick = importFile, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.import_file)) }
        Text(stringResource(R.string.permission_contacts)); OutlinedButton(onClick = androidContacts, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.import_android)) }
        OutlinedButton(onClick = backup, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.backup)) }
        OutlinedButton(onClick = restore, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.restore)) }
        OutlinedButton(onClick = csv, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.export_csv)) }
        HorizontalDivider(); Text(stringResource(R.string.language), style = MaterialTheme.typography.titleLarge); Text(stringResource(R.string.language_help))
        TextButton(onClick = { confirm = true }) { Text(stringResource(R.string.delete_all), color = MaterialTheme.colorScheme.error) }
        Text(stringResource(R.string.descriptor)); Text(stringResource(R.string.tagline), color = EidoTokens.Titanium)
    }
    if (confirm) AlertDialog(onDismissRequest = { confirm = false }, text = { Text(stringResource(R.string.delete_confirm)) }, confirmButton = { TextButton(onClick = { vm.clear(); confirm = false }) { Text(stringResource(R.string.delete)) } }, dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } })
}
