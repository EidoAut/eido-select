/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide search mode choice for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import com.eido.select.R

/** Both routes stay discoverable, including before a local model is installed. */
@Composable
internal fun SearchModeChoice(filters: Boolean?, choose: (Boolean) -> Unit) {
    if (LocalDensity.current.fontScale >= EidoTokens.CompactNavigationFontScale) {
        Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
            ModeChoices(filters, choose, Modifier.fillMaxWidth())
        }
    } else {
        Row(
            Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
        ) {
            ModeChoices(filters, choose, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

/**
 * Offers AI search and advanced filters as explicit modes without enabling model consent implicitly.
 */
@Composable
private fun ModeChoices(filters: Boolean?, choose: (Boolean) -> Unit, modifier: Modifier) {
    FilterChip(
        modifier = modifier.heightIn(min = EidoTokens.TouchTarget),
        selected = filters == false,
        onClick = { choose(false) },
        label = { Text(stringResource(R.string.search_with_ai)) },
        leadingIcon = { Icon(Icons.Outlined.AutoAwesome, null) }
    )
    FilterChip(
        modifier = modifier.heightIn(min = EidoTokens.TouchTarget),
        selected = filters == true,
        onClick = { choose(true) },
        label = { Text(stringResource(R.string.search_advanced_filters)) },
        leadingIcon = { Icon(Icons.Outlined.Tune, null) }
    )
}

/**
 * Displays optional model availability and installation/removal actions from observed state.
 */
@Composable
internal fun LocalModelPanel(state: IntelligenceUiState, model: IntelligenceViewModel) {
    Disclosure(
        if (state.installed) R.string.ai_device_model else R.string.ai_setup_device,
        leadingIcon = if (state.installed) Icons.Outlined.AutoAwesome else Icons.Outlined.Download
    ) {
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
