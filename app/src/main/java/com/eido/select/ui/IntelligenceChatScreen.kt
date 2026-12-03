package com.eido.select.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.R
import com.eido.select.domain.*
import com.eido.select.intelligence.ModelCatalog

@Composable fun IntelligenceChatScreen(detail: (String) -> Unit, conventional: @Composable () -> Unit, advanced: Boolean = false, forceConventional: Boolean = false, vm: IntelligenceViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val language = LocalConfiguration.current.locales[0].language
    val models = advanced
    var basic by rememberSaveable { mutableStateOf(false) }
    var input by rememberSaveable { mutableStateOf("") }
    var importId by rememberSaveable { mutableStateOf<String?>(null) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> uri?.let { value -> ModelCatalog.models.find { it.id == importId }?.let { vm.import(it, value) } } }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { it?.let(vm::exportBenchmark) }
    Column(Modifier.fillMaxSize()) {
        if (!advanced && (!state.ready || basic || forceConventional)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = EidoTokens.Page), horizontalArrangement = Arrangement.End) {
                if (state.ready) TextButton(onClick = { basic = false }) { Text(stringResource(R.string.intelligence_chat)) }
            }
            conventional()
            return@Column
        }
        if (!advanced) Row(Modifier.fillMaxWidth().padding(horizontal = EidoTokens.Page), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = { basic = true }) { Text(stringResource(R.string.intelligence_conventional)) }
            TextButton(onClick = vm::newConversation, enabled = !state.busy) { Text(stringResource(R.string.intelligence_new)) }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(EidoTokens.Page), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Text(stringResource(if (advanced) R.string.advanced else R.string.intelligence_title), style = MaterialTheme.typography.headlineLarge)

            }
            if (advanced) item { Toggle(R.string.intelligence_consent, state.consent, vm::consent); Text(stringResource(R.string.intelligence_consent_help), style = MaterialTheme.typography.bodySmall) }
            if (models) {
                item { Toggle(R.string.intelligence_history, state.rememberHistory, vm::rememberHistory) }
                items(ModelCatalog.models) { model ->
                    OutlinedCard { Column(Modifier.padding(EidoTokens.Space), verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
                        Text(model.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(R.string.intelligence_model_size, model.fileSize / (1024 * 1024), model.recommendedMemory / (1024 * 1024)))
                        Text(model.license + " · " + model.quantization)
                        if (model.id in state.installed) {
                            if (model.purpose == ModelPurpose.EMBEDDING) TextButton(onClick = vm::rebuildIndex, enabled = !state.busy && state.consent) { Text(stringResource(R.string.intelligence_rebuild)) }
                            Row { InferenceBackend.entries.forEach { backend -> TextButton(onClick = { vm.load(model, backend) }, enabled = !state.busy && model.purpose == ModelPurpose.GENERATION) { Text(stringResource(R.string.intelligence_load, backend.name)) } } }
                            TextButton(onClick = { vm.remove(model) }, enabled = !state.busy) { Text(stringResource(R.string.delete)) }
                        } else {
                            Button(onClick = { vm.download(model) }, enabled = !state.busy) { Text(stringResource(R.string.intelligence_download)) }
                            TextButton(onClick = { importId = model.id; importer.launch(arrayOf("*/*")) }, enabled = !state.busy) { Text(stringResource(R.string.intelligence_import)) }
                        }
                    } }
                }
                item { Text(stringResource(R.string.intelligence_model_help), style = MaterialTheme.typography.bodySmall) }
                if (state.ready) item { OutlinedButton(onClick = vm::benchmark, enabled = !state.busy) { Text(stringResource(R.string.intelligence_benchmark)) } }
                state.benchmark?.let { result -> item {
                    Text(stringResource(R.string.intelligence_benchmark_result, result.loadMillis, result.firstTokenMillis ?: -1, result.generationMillis, result.sampledPssKb / 1024))
                    TextButton(onClick = { exporter.launch("eido-benchmark.json") }, enabled = !state.busy) { Text(stringResource(R.string.intelligence_export_diagnostics)) }
                } }
            } else {
                if (state.messages.isEmpty()) item {
                    Text(stringResource(R.string.intelligence_find_people), style = MaterialTheme.typography.titleLarge)
                    val suggestion = stringResource(R.string.intelligence_suggestion)
                    SuggestionChip(onClick = { input = suggestion }, label = { Text(suggestion) })
                }
                items(state.messages) { message -> OutlinedCard(Modifier.fillMaxWidth()) { Column(Modifier.padding(14.dp)) { Text(stringResource(if (message.user) R.string.intelligence_you else R.string.intelligence_title), style = MaterialTheme.typography.labelSmall, color = EidoTokens.Titanium); Text(if (message.verifiedResultCount != null) stringResource(if (message.verifiedResultCount == 0) R.string.no_results else if (!message.explanationRequested) R.string.engine_results else R.string.intelligence_verified_fallback) else message.text) } } }
                items(state.results, key = { it.id }) { contact ->
                    Column { ContactTile(contact) { detail(contact.id) }
                        state.matches.firstOrNull { it.contact.id == contact.id }?.let { match ->
                            Text(stringResource(R.string.score, match.score.toInt()))
                            var expanded by remember { mutableStateOf(false) }
                            TextButton(onClick = { expanded = !expanded }) { Text(stringResource(R.string.intelligence_evidence)) }
                            if (expanded) { match.matched.forEach { Text(it.actual + " · " + stringResource(if (it.provenance == Provenance.VERIFIED) R.string.verified else R.string.declared)) }; if (match.unknown.isNotEmpty()) Text(stringResource(R.string.unknown) + ": " + match.unknown.joinToString()) }
                        }
                    }
                }
            }
            if (advanced && state.fallback) item { Text(stringResource(R.string.intelligence_cpu_fallback)) }
            if (state.error) item { Text(stringResource(R.string.intelligence_error), color = MaterialTheme.colorScheme.error) }
            if (state.busy) item {
                if (state.draft.isNotBlank()) { Text(stringResource(R.string.intelligence_draft), style = MaterialTheme.typography.labelSmall); Text(state.draft) }
                val progress = state.progress
                if (progress != null) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth()) else LinearProgressIndicator(Modifier.fillMaxWidth())
                Text(stringResource(when (state.phase) { IntelligenceState.INITIALIZING -> R.string.intelligence_loading; IntelligenceState.INTERPRETING -> R.string.intelligence_interpreting; IntelligenceState.EXECUTING_TOOL -> R.string.intelligence_retrieving; else -> R.string.intelligence_processing }))
                TextButton(onClick = vm::cancel) { Text(stringResource(R.string.cancel)) }
            }
        }
        if (!models) Row(Modifier.fillMaxWidth().imePadding().padding(EidoTokens.Small)) {
            OutlinedTextField(input, { input = it.take(Limits.QUERY) }, modifier = Modifier.weight(1f), placeholder = { Text(stringResource(R.string.intelligence_ask)) }, maxLines = 4)
            TextButton(onClick = { vm.send(input, language); input = "" }, enabled = state.ready && state.consent && !state.busy && input.isNotBlank()) { Text(stringResource(R.string.intelligence_send)) }
        }
    }
}
