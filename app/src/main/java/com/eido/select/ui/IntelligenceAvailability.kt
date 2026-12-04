package com.eido.select.ui

import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.eido.select.R

/** Integrated intelligence controls; installation is always a deliberate user action. */
@Composable
internal fun IntelligenceAvailability(state: IntelligenceUiState, model: IntelligenceViewModel) {
    Text(stringResource(if (state.ready && state.consent) R.string.ai_available else R.string.ai_unavailable))
    if (!state.ready) {
        Button(enabled = state.consent && !state.busy, onClick = { model.activate(!state.installed) }) {
            Text(stringResource(if (state.installed) R.string.activate_installed else R.string.download_activate))
        }
    }
    if (state.installed) {
        TextButton(enabled = !state.busy, onClick = model::removeIntelligence) {
            Text(stringResource(R.string.ai_remove_data))
        }
    }
    if (state.busy) {
        val progress = state.progress
        if (progress == null) LinearProgressIndicator() else LinearProgressIndicator(progress = { progress })
        TextButton(onClick = model::cancel) { Text(stringResource(R.string.cancel)) }
    }
}
