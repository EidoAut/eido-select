/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide professional components for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign

/**
 * Renders a consistently styled section title with an optional trailing action slot.
 */
@Composable fun EidoSectionHeader(label: Int) {
    Text(
        stringResource(label),
        Modifier.padding(top = EidoTokens.Small).semantics {
            heading()
        },
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

/**
 * Renders one recorded skill value with shared spacing and color tokens.
 */
@Composable fun EidoSkillChip(text: String) {
    Surface(color = EidoTokens.Graphite, shape = RoundedCornerShape(EidoTokens.Compact)) {
        Text(
            text,
            Modifier.padding(horizontal = EidoTokens.Compact, vertical = EidoTokens.Tiny),
            style = MaterialTheme.typography.labelMedium,
            color = EidoTokens.Silver
        )
    }
}

/**
 * Displays an empty-state explanation and an optional explicit recovery action.
 */
@Composable fun EidoEmptyState(title: Int, detail: Int? = null) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = EidoTokens.Section),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
    ) {
        Icon(
            Icons.Outlined.PeopleOutline,
            null,
            tint = EidoTokens.EidoAccent,
            modifier = Modifier.size(EidoTokens.TouchTarget)
        )
        Text(stringResource(title), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        detail?.let {
            Text(
                stringResource(it),
                style = MaterialTheme.typography.bodyMedium,
                color = EidoTokens.Silver,
                textAlign = TextAlign.Center
            )
        }
    }
}
