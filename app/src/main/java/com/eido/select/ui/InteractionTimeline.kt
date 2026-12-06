/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide interaction timeline for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.EventNote
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import com.eido.select.R
import com.eido.select.domain.Interaction
import java.time.Instant
import java.time.ZoneId

/** Only recorded events; follow-up scheduling remains a separate owner action. */
@Composable internal fun InteractionTimeline(interactions: List<Interaction>, contactId: String) {
    val events = interactions.filter { it.contactId == contactId }.sortedByDescending { it.at }
    if (events.isEmpty()) Text(stringResource(R.string.no_interactions))
    events.forEach { event ->
        Row(horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
            Icon(Icons.AutoMirrored.Outlined.EventNote, null, tint = EidoTokens.Silver)
            Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
                Text(event.kind, style = MaterialTheme.typography.titleSmall)
                Text(
                    Instant.ofEpochMilli(event.at).atZone(ZoneId.systemDefault()).toLocalDate().toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = FontFamily.Monospace,
                    color = EidoTokens.Silver
                )
                Text(event.summary)
            }
        }
        HorizontalDivider(color = EidoTokens.Border)
    }
}
