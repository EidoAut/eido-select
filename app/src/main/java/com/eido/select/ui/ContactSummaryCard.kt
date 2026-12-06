/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Compact contact identity rendering.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import com.eido.select.domain.Contact
import com.eido.select.domain.Field

/** Compact identity card with one supporting fact and no truncated names. */
@Composable fun EidoContactCard(contact: Contact, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = EidoTokens.Carbon,
        shape = RoundedCornerShape(EidoTokens.RadiusMedium),
        border = BorderStroke(EidoTokens.Hairline, EidoTokens.Border),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (LocalDensity.current.fontScale >= EidoTokens.CompactNavigationFontScale) {
            Column(Modifier.padding(EidoTokens.Space), verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
                ContactAvatar(contact, EidoTokens.TouchTarget)
                ContactSummary(contact)
            }
        } else {
            Row(
                Modifier.padding(EidoTokens.Space),
                horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
            ) {
                ContactAvatar(contact, EidoTokens.TouchTarget)
                ContactSummary(contact, Modifier.weight(1f))
                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = EidoTokens.Silver)
            }
        }
    }
}

/**
 * Displays professional identity and a bounded summary while preserving the original contact record.
 */
@Composable
private fun ContactSummary(contact: Contact, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
        Text(contact.name, style = MaterialTheme.typography.titleMedium)
        if (contact.role.isNotBlank()) {
            Text(contact.role, style = MaterialTheme.typography.bodyMedium, color = EidoTokens.Silver)
        }
        if (contact.company.isNotBlank()) {
            Text(contact.company, style = MaterialTheme.typography.bodySmall, color = EidoTokens.Silver)
        }
        val supporting = contact.facts.firstOrNull { it.field == Field.SKILL }
            ?: contact.facts.firstOrNull { it.field == Field.CITY }
            ?: contact.facts.firstOrNull { it.field == Field.COUNTRY }
        supporting?.let {
            Text(it.value, style = MaterialTheme.typography.bodySmall, color = EidoTokens.EidoAccent)
        }
    }
}
