package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.eido.select.R

/** Both routes stay discoverable, including before a local model is installed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SearchModeChoice(filters: Boolean?, choose: (Boolean) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
        FilterChip(
            selected = filters == false,
            onClick = { choose(false) },
            label = { Text(stringResource(R.string.search_with_ai)) },
            leadingIcon = { Icon(Icons.Outlined.AutoAwesome, null) }
        )
        FilterChip(
            selected = filters == true,
            onClick = { choose(true) },
            label = { Text(stringResource(R.string.search_advanced_filters)) },
            leadingIcon = { Icon(Icons.Outlined.Tune, null) }
        )
    }
}

@Composable
internal fun LocalModelPanel(state: IntelligenceUiState, model: IntelligenceViewModel) {
    Disclosure(R.string.ai_device_model, initiallyOpen = !state.installed) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = EidoTokens.Compact),
            verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
        ) {
            Text(stringResource(R.string.ai_optional_model_help), style = MaterialTheme.typography.bodySmall)
            Toggle(R.string.intelligence_consent, state.consent, model::consent)
            IntelligenceAvailability(state, model)
        }
    }
}
