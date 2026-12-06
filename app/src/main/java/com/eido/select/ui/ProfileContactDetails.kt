/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide profile contact details for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.domain.Contact

/**
 * Groups available basic contact channels into accessible rows without inventing missing values.
 */
@Composable
internal fun ProfileContactDetails(contact: Contact) {
    val rows = listOf(
        Triple(R.string.phone, Icons.Outlined.Call, listOf(contact.phone) + contact.phones),
        Triple(R.string.email, Icons.Outlined.Email, listOf(contact.email) + contact.emails),
        Triple(R.string.linkedin, Icons.Outlined.Language, listOf(contact.linkedIn)),
        Triple(R.string.website, Icons.Outlined.Language, listOf(contact.website) + contact.links.map { it.url })
    ).map { (label, icon, values) -> Triple(label, icon, values.filter(String::isNotBlank).distinct()) }
        .filter { it.third.isNotEmpty() }
    if (rows.isEmpty()) return
    EidoSectionHeader(R.string.profile_channels)
    Surface(color = EidoTokens.Carbon, shape = RoundedCornerShape(EidoTokens.RadiusLarge)) {
        Column(Modifier.fillMaxWidth().padding(EidoTokens.Page)) {
            rows.forEachIndexed { index, (label, icon, values) ->
                if (index > 0) {
                    HorizontalDivider(Modifier.padding(vertical = EidoTokens.Space), color = EidoTokens.Border)
                }
                ContactDetailRow(label, icon, values)
            }
        }
    }
}

/**
 * Displays one channel value and its explicitly supplied activation callback.
 */
@Composable
private fun ContactDetailRow(label: Int, icon: ImageVector, values: List<String>) {
    Row(horizontalArrangement = Arrangement.spacedBy(EidoTokens.Space)) {
        if (label == R.string.linkedin) {
            Icon(painterResource(R.drawable.ic_linkedin), null, tint = EidoTokens.CategoryBlue)
        } else {
            Icon(icon, null, tint = EidoTokens.EidoAccent)
        }
        Column(verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
            Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = EidoTokens.Silver)
            SelectionContainer { Text(values.joinToString("\n"), style = MaterialTheme.typography.bodyMedium) }
        }
    }
}
