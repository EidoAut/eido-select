/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide profile fact cards for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.eido.select.domain.Fact
import com.eido.select.domain.Field

/** Category colors are navigation cues, never confidence or verification scores. */
@Composable
internal fun ProfileFactSection(title: Int, facts: List<Fact>) {
    if (facts.isEmpty()) return
    val field = facts.first().field
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = EidoTokens.Carbon,
        shape = RoundedCornerShape(EidoTokens.RadiusLarge),
        border = BorderStroke(EidoTokens.Hairline, EidoTokens.Border)
    ) {
        Column(Modifier.padding(EidoTokens.Page), verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
            ) {
                FactCategoryIcon(field)
                Text(
                    stringResource(title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
            }
            facts.groupBy { it.field }.entries.forEachIndexed { index, (category, values) ->
                if (index > 0) HorizontalDivider(color = EidoTokens.Border)
                if (fieldLabel(category) != title) {
                    Text(
                        stringResource(fieldLabel(category)),
                        style = MaterialTheme.typography.labelLarge,
                        color = EidoTokens.Silver
                    )
                }
                FactValues(category, values.map { it.value }.distinct())
            }
        }
    }
}

/**
 * Returns the semantic accent for a professional fact category; labels remain the source of meaning.
 */

@Composable
private fun categoryColor(field: Field) = when (field) {
    Field.LANGUAGE, Field.COUNTRY, Field.CITY, Field.MARKET -> EidoTokens.CategoryBlue
    Field.CERTIFICATION, Field.INTEREST, Field.COLLABORATION -> EidoTokens.CategoryViolet
    Field.SERVICE, Field.INDUSTRY, Field.PRODUCT -> EidoTokens.Warning
    else -> EidoTokens.EidoAccent
}

/**
 * Maps a professional fact category to its shared visual accent and icon.
 */
@Composable
private fun FactCategoryIcon(field: Field) {
    val color = categoryColor(field)
    val icon = when (field) {
        Field.SKILL -> Icons.Outlined.Code
        Field.LANGUAGE -> Icons.Outlined.Language
        Field.COUNTRY, Field.CITY, Field.MARKET -> Icons.Outlined.LocationOn
        Field.CERTIFICATION -> Icons.Outlined.School
        Field.INDUSTRY, Field.PRODUCT -> Icons.Outlined.BusinessCenter
        else -> Icons.Outlined.WorkOutline
    }
    Surface(color = color.copy(alpha = EidoTokens.CategoryTint), shape = RoundedCornerShape(EidoTokens.RadiusMedium)) {
        Box(Modifier.size(EidoTokens.CategoryIconFrame), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(EidoTokens.Icon))
        }
    }
}

/**
 * Displays supplied fact values as bounded wrapping chips, retaining their recorded text.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FactValues(field: Field, values: List<String>) {
    val color = categoryColor(field)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Compact),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
    ) {
        values.forEach { value ->
            Surface(
                color = color.copy(alpha = EidoTokens.CategoryTint),
                shape = RoundedCornerShape(EidoTokens.RadiusSmall)
            ) {
                Text(
                    value,
                    Modifier.padding(horizontal = EidoTokens.Small, vertical = EidoTokens.Tiny),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
