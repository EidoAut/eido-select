/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide settings group for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.eido.select.R

/**
 * Provides an expandable settings section with a shared heading and child content slot.
 */
@Composable
internal fun SettingsGroup(title: Int, content: @Composable () -> Unit) {
    val icon = when (title) {
        R.string.appearance -> Icons.Outlined.Palette
        R.string.language -> Icons.Outlined.Language
        R.string.ai_settings -> Icons.Outlined.AutoAwesome
        R.string.network -> Icons.Outlined.PeopleOutline
        R.string.permissions_category -> Icons.Outlined.Shield
        R.string.import_export -> Icons.Outlined.Backup
        else -> Icons.Outlined.Info
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = EidoTokens.Carbon,
        shape = RoundedCornerShape(EidoTokens.RadiusLarge),
        border = BorderStroke(EidoTokens.Hairline, EidoTokens.Border)
    ) {
        Column(Modifier.padding(EidoTokens.Compact)) {
            Disclosure(title, leadingIcon = icon, content = content)
        }
    }
}
