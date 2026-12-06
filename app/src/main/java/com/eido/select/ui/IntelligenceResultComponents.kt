/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Grounded result and conversation rendering.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.domain.ConversationMessage
import com.eido.select.domain.Field
import com.eido.select.domain.Recommendation

/** Engine evidence only. Ranking scores are intentionally not presented as compatibility. */
@Composable fun EidoEvidence(result: Recommendation) {
    var expanded by rememberSaveable(result.contact.id) { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
        val status = when {
            result.unmet.isNotEmpty() -> R.string.evidence_conflict
            result.unknown.isNotEmpty() -> R.string.evidence_partial
            result.matched.isNotEmpty() -> R.string.evidence_match
            else -> R.string.evidence_no_criteria
        }
        Text(
            stringResource(status),
            style = MaterialTheme.typography.labelLarge,
            color = if (result.unmet.isNotEmpty()) EidoTokens.Error else EidoTokens.Silver
        )
        TextButton(onClick = { expanded = !expanded }) {
            Text(stringResource(R.string.intelligence_evidence))
            Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
        }
        if (expanded) EvidenceDetails(result)
    }
}

/** Renders recorded matches and explicitly missing/conflicting criteria without model inference. */
@Composable
private fun EvidenceDetails(result: Recommendation) {
    result.matched.forEach {
        Text(
            it.actual,
            style = MaterialTheme.typography.bodyMedium
        )
    }
    if (result.unknown.isNotEmpty()) {
        Text(
            stringResource(R.string.unknown) + ": " + result.unknown.map {
                evidenceCriterion(it)
            }.joinToString(),
            color = EidoTokens.Warning
        )
    }
    if (result.unmet.isNotEmpty()) {
        Text(
            stringResource(R.string.unmet) + ": " + result.unmet.map {
                evidenceCriterion(it)
            }.joinToString(),
            color = EidoTokens.Error
        )
    }
}

/** Opens the selected contact while retaining its deterministic matching evidence. */

@Composable fun EidoIntelligenceResult(contact: Contact, match: Recommendation?, detail: (String) -> Unit) {
    Surface(color = EidoTokens.Carbon, shape = RoundedCornerShape(EidoTokens.Compact)) {
        Column(Modifier.padding(horizontal = EidoTokens.Small).padding(bottom = EidoTokens.Small)) {
            EidoContactCard(contact) { detail(contact.id) }
            match?.let { Box(Modifier.padding(top = EidoTokens.Small)) { EidoEvidence(it) } }
        }
    }
}

/** Presents a message using source-aware labeling and stable alignment. */
@Composable fun EidoMessage(message: ConversationMessage) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (message.user) Arrangement.End else Arrangement.Start) {
        Surface(
            Modifier.fillMaxWidth(if (message.user) EidoTokens.UserMessageWidth else 1f),
            shape = RoundedCornerShape(EidoTokens.Space),
            color = if (message.user) EidoTokens.Graphite else Color.Transparent
        ) {
            Column(
                Modifier.padding(
                    horizontal = if (message.user) EidoTokens.Space else 0.dp,
                    vertical = EidoTokens.Small
                ),
                verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
            ) {
                Text(
                    stringResource(messageLabel(message)),
                    style = MaterialTheme.typography.labelMedium,
                    color = EidoTokens.EidoAccent
                )
                Text(messageContent(message))
            }
        }
    }
}

/** Localizes a recognized field prefix while preserving the original criterion value. */
@Composable private fun evidenceCriterion(value: String): String {
    val key = value.substringBefore(":")
    val field = Field.entries.firstOrNull { it.name == key } ?: return value
    return stringResource(fieldLabel(field)) + ":" + value.substringAfter(":")
}

/** Labels user text, deterministic evidence and generated prose as distinct sources. */
private fun messageLabel(message: ConversationMessage): Int = when {
    message.user -> R.string.intelligence_you
    message.verifiedResultCount != null -> R.string.verified_contact_data
    else -> R.string.ai_explanation
}

/** Uses localized engine outcomes when generated prose was not requested or failed grounding. */
@Composable
private fun messageContent(message: ConversationMessage): String {
    val count = message.verifiedResultCount ?: return message.text
    val label = when {
        count == 0 -> R.string.no_results
        !message.explanationRequested -> R.string.engine_results
        else -> R.string.intelligence_verified_fallback
    }

    return stringResource(label)
}
