package com.eido.select.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.R
import com.eido.select.domain.IntelligenceState
import com.eido.select.domain.NetworkingIntelligenceEngine
import com.eido.select.domain.toSearchRequest
import com.eido.select.intelligence.IntegratedModel

@Composable fun IntelligenceChatScreen(
    detail: (String) -> Unit,
    conventional: @Composable () -> Unit,
    advanced: Boolean = false,
    forceConventional: Boolean = false,
    vm: IntelligenceViewModel = LocalIntelligenceModel.current ?: viewModel()
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val language = LocalConfiguration.current.locales[0].language
    val models = advanced
    var basic by rememberSaveable { mutableStateOf(false) }
    var input by rememberSaveable { mutableStateOf("") }
    val exporter =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
            it?.let(vm::exportBenchmark)
        }
    Column(Modifier.fillMaxSize()) {
        if (!advanced && (!state.ready || basic || forceConventional)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = EidoTokens.Page),
                horizontalArrangement = Arrangement.End
            ) {
                if (state.ready) {
                    TextButton(onClick = {
                        basic = false
                    }) { Text(stringResource(R.string.intelligence_chat)) }
                }
            }
            if (state.busy) {
                Column(Modifier.padding(horizontal = EidoTokens.Page)) {
                    LinearProgressIndicator(Modifier.fillMaxWidth())
                    Text(stringResource(R.string.intelligence_loading), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = vm::cancel) { Text(stringResource(R.string.cancel)) }
                }
            }
            if (!state.ready &&
                !state.busy
            ) {
                Text(
                    stringResource(R.string.local_model_unavailable),
                    Modifier.padding(horizontal = EidoTokens.Page, vertical = EidoTokens.Compact),
                    style = MaterialTheme.typography.bodySmall,
                    color = EidoTokens.Silver
                )
            }
            conventional()
            return@Column
        }
        if (!advanced) {
            ConversationActions(state.busy, { basic = true }, vm::newConversation)
        }

        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(EidoTokens.Page),
            verticalArrangement = Arrangement.spacedBy(EidoTokens.Space)
        ) {
            item {
                Text(
                    stringResource(if (advanced) R.string.advanced else R.string.intelligence_title),
                    style = MaterialTheme.typography.headlineLarge
                )
            }
            if (advanced) {
                item {
                    Toggle(R.string.intelligence_consent, state.consent, vm::consent)
                    Text(stringResource(R.string.intelligence_consent_help), style = MaterialTheme.typography.bodySmall)
                }
            }
            if (models) {
                item { Toggle(R.string.intelligence_history, state.rememberHistory, vm::rememberHistory) }
                item {
                    Text(IntegratedModel.descriptor.displayName, style = MaterialTheme.typography.titleMedium)
                    Text(IntegratedModel.descriptor.license, style = MaterialTheme.typography.bodySmall)
                    IntelligenceAvailability(state, vm)
                }
                if (state.ready) {
                    item {
                        OutlinedButton(onClick = vm::benchmark, enabled = !state.busy) {
                            Text(stringResource(R.string.intelligence_benchmark))
                        }
                    }
                }
                state.benchmark?.let { result ->
                    item {
                        Text(
                            stringResource(
                                R.string.intelligence_benchmark_result,
                                result.loadMillis,
                                result.firstTokenMillis ?: -1,
                                result.generationMillis,
                                result.sampledPssKb / 1024
                            )
                        )
                        TextButton(onClick = {
                            exporter.launch("eido-benchmark.json")
                        }, enabled = !state.busy) { Text(stringResource(R.string.intelligence_export_diagnostics)) }
                    }
                }
            } else {
                if (state.messages.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.intelligence_find_people),
                            style = MaterialTheme.typography.titleLarge
                        )
                        val suggestion = stringResource(R.string.intelligence_suggestion)
                        SuggestionChip(onClick = { input = suggestion }, label = { Text(suggestion) })
                    }
                }
                state.plan?.let { plan ->
                    item { IntelligenceCriteria(plan, !state.busy, vm::applyCriteria) }
                }
                if (state.rememberHistory) {
                    item {
                        Disclosure(R.string.recent_queries) {
                            state.messages.filter { it.user }.map { it.text }.distinct().forEach { query ->
                                TextButton(onClick = { input = query }) { Text(query) }
                            }
                        }
                    }
                }
                items(state.messages.takeLast(2)) { message ->
                    if (!message.user && message.text.isNotBlank()) {
                        Text(stringResource(R.string.ai_summary_scope), style = MaterialTheme.typography.labelSmall)
                    }
                    EidoMessage(message)
                }
                if (state.results.isNotEmpty()) {
                    item {
                        Text(stringResource(R.string.result_engine), style = MaterialTheme.typography.labelMedium)
                        Text(stringResource(R.string.professional_count, state.results.size), color = EidoTokens.Silver)
                    }
                }
                items(state.results, key = { it.id }) { contact ->
                    EidoIntelligenceResult(contact, state.matches.firstOrNull { it.contact.id == contact.id }, detail)
                    state.plan?.let { plan ->
                        MatchCoverage(
                            NetworkingIntelligenceEngine().evidence(
                                contact,
                                plan.arguments.toSearchRequest()
                            )
                        )
                    }
                }
            }
            if (advanced && state.fallback) item { Text(stringResource(R.string.intelligence_cpu_fallback)) }
            if (state.error) {
                item {
                    Text(stringResource(state.failure?.message ?: R.string.intelligence_error), color = MaterialTheme.colorScheme.error)
                }
            }
            if (state.busy) {
                item {
                    val progress = state.progress
                    if (progress !=
                        null
                    ) {
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                    } else {
                        LinearProgressIndicator(Modifier.fillMaxWidth())
                    }
                    Text(
                        stringResource(
                            when (state.phase) {
                                IntelligenceState.INITIALIZING -> R.string.intelligence_loading
                                IntelligenceState.INTERPRETING -> R.string.intelligence_interpreting
                                IntelligenceState.EXECUTING_TOOL -> R.string.intelligence_retrieving
                                else -> R.string.intelligence_processing
                            }
                        )
                    )
                    TextButton(onClick = vm::cancel) { Text(stringResource(R.string.cancel)) }
                }
            }
        }
        if (!models) {
            Box(Modifier.fillMaxWidth().imePadding().padding(EidoTokens.Small)) {
                EidoComposer(
                    input,
                    { input = it },
                    {
                        vm.send(input, language)
                        input = ""
                    },
                    state.ready && state.consent && input.isNotBlank(),
                    state.busy,
                    vm::cancel,
                    hint = R.string.command_hint
                )
            }
        }
    }
}

/** Conversation actions wrap at narrow widths and large font sizes. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConversationActions(busy: Boolean, search: () -> Unit, start: () -> Unit) {
    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = EidoTokens.Page),
        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Compact, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)
    ) {
        TextButton(onClick = search) { Text(stringResource(R.string.intelligence_conventional)) }
        TextButton(onClick = start, enabled = !busy) { Text(stringResource(R.string.intelligence_new)) }
    }
}
