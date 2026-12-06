/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card color choices for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.shape
import com.eido.select.R

/**
 * Shared card color choices used by preview and appearance controls.
 */
internal object CardPalette {
    val accents = listOf("#60C0E0", "#83B59A", "#C4A46C", "#B9A1E8", "#E59AAF", "#FFFFFF")
    val backgrounds = listOf("#141518", "#001020", "#1F3029", "#302438", "#49352D", "#F4F6F8")
}

/**
 * Displays selectable appearance colors and emits a selection without persisting the card.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CardColorChoices(label: Int, selectedColor: String, colors: List<String>, change: (String) -> Unit) {
    Text(stringResource(label), style = MaterialTheme.typography.titleSmall)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Compact),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
    ) {
        colors.forEach { hex ->
            val chosen = selectedColor.equals(hex, ignoreCase = true)
            val color = android.graphics.Color.parseColor(hex)
            val description = stringResource(R.string.card_color_choice, stringResource(label), hex)
            Surface(
                onClick = { change(hex) },
                modifier = Modifier.size(EidoTokens.TouchTarget).semantics {
                    contentDescription =
                        description
                    selected = chosen
                    role = Role.RadioButton
                },
                color = Color(color),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(EidoTokens.Hairline, EidoTokens.Silver)
            ) {
                if (chosen) {
                    Icon(
                        Icons.Outlined.Check,
                        null,
                        tint = if (android.graphics.Color.luminance(color) >
                            .5f
                        ) {
                            Color.Black
                        } else {
                            Color.White
                        },
                        modifier = Modifier.padding(EidoTokens.Small)
                    )
                }
            }
        }
    }
}
