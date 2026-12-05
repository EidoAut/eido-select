/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide release components for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.eido.select.R

/**
 * Renders the shared page title, supporting text and optional action affordance.
 */
@Composable
internal fun PageHeading(title: Int, subtitle: Int, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
        Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        Text(stringResource(subtitle), style = MaterialTheme.typography.bodyMedium, color = EidoTokens.Silver)
    }
}

/**
 * Displays a semantic feature icon on the shared accented surface.
 */
@Composable
internal fun FeatureIcon(icon: ImageVector) {
    Surface(color = EidoTokens.AccentSurface, shape = RoundedCornerShape(EidoTokens.RadiusMedium)) {
        Box(Modifier.size(EidoTokens.TouchTarget), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = EidoTokens.EidoAccent)
        }
    }
}

/**
 * Renders a localized status or error explanation with an optional recovery callback.
 */
@Composable
internal fun InlineNotice(message: Int, error: Boolean = false) {
    Surface(
        color = if (error) EidoTokens.ErrorSurface else EidoTokens.AccentSurface,
        shape = RoundedCornerShape(EidoTokens.RadiusMedium),
        modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }
    ) {
        Row(Modifier.padding(EidoTokens.Space), horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
            Icon(
                if (error) Icons.Outlined.ErrorOutline else Icons.Outlined.Info,
                null,
                tint = if (error) EidoTokens.Error else EidoTokens.EidoAccent
            )
            Text(stringResource(message), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

/**
 * Presents an actionable query suggestion without submitting until the user selects it.
 */
@Composable
internal fun SuggestionRow(text: String, icon: ImageVector, select: () -> Unit) {
    Surface(
        onClick = select,
        modifier = Modifier.fillMaxWidth(),
        color = EidoTokens.Carbon,
        shape = RoundedCornerShape(EidoTokens.RadiusMedium),
        border = BorderStroke(EidoTokens.Hairline, EidoTokens.Border)
    ) {
        Row(
            Modifier.heightIn(min = EidoTokens.TouchTarget).padding(EidoTokens.Small),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
        ) {
            Icon(icon, null, tint = EidoTokens.EidoAccent)
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            Icon(Icons.AutoMirrored.Outlined.ArrowForward, null, tint = EidoTokens.Silver)
        }
    }
}

/**
 * Displays the supplied network summary counts using consistent metric cells.
 */
@Composable
internal fun NetworkMetrics(contacts: Int, followups: Int) {
    Surface(
        color = EidoTokens.Carbon,
        shape = RoundedCornerShape(EidoTokens.RadiusLarge),
        border = BorderStroke(EidoTokens.Hairline, EidoTokens.Border)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(EidoTokens.Space),
            horizontalArrangement = Arrangement.spacedBy(EidoTokens.Space)
        ) {
            NetworkMetric(contacts, R.string.network, Icons.Outlined.PeopleOutline, Modifier.weight(1f))
            NetworkMetric(followups, R.string.pending_followups, Icons.Outlined.EventAvailable, Modifier.weight(1f))
        }
    }
}

/**
 * Renders one labeled network count; the value is provided by the owning state.
 */
@Composable
private fun NetworkMetric(value: Int, label: Int, icon: ImageVector, modifier: Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)) {
        Icon(icon, null, tint = EidoTokens.EidoAccent)
        Text(value.toString(), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(label), style = MaterialTheme.typography.bodyMedium, color = EidoTokens.Silver)
    }
}

/**
 * Draws a destination icon using the current selection state.
 */
@Composable
internal fun NavigationGlyph(icon: ImageVector, selected: Boolean) {
    Surface(
        color = if (selected) EidoTokens.AccentSurface else androidx.compose.ui.graphics.Color.Transparent,
        shape = RoundedCornerShape(EidoTokens.RadiusLarge)
    ) {
        Box(
            Modifier.size(EidoTokens.NavigationIndicatorWidth, EidoTokens.NavigationIndicatorHeight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = if (selected) EidoTokens.EidoAccent else EidoTokens.Silver)
        }
    }
}
