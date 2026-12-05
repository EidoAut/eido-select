/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card preset for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.domain.CardTemplate
import com.eido.select.domain.Contact

/**
 * Named appearance template with localized labeling and coordinated card colors.
 */
internal data class CardPreset(val label: Int, val template: CardTemplate, val background: String, val accent: String)

internal val cardPresets = listOf(
    CardPreset(R.string.card_emerald, CardTemplate.PROFESSIONAL, "#102720", "#69D8B1"),
    CardPreset(R.string.card_midnight, CardTemplate.CORPORATE, "#101D34", "#8CBEF0"),
    CardPreset(R.string.card_ivory, CardTemplate.MINIMAL, "#F6F1E7", "#87662B"),
    CardPreset(R.string.card_violet, CardTemplate.PROFESSIONAL, "#271A36", "#C1A7EE")
)

/** Presets change only design fields; portraits, identity and sharing choices stay intact. */
internal fun CardPreset.applyTo(contact: Contact): Contact = contact.copy(
    appearance = contact.appearance.copy(template = template, background = background, accent = accent, backdrop = "")
)

/**
 * Shows selectable card templates using the current draft; selection updates appearance through a
 * callback.
 */
@Composable
internal fun CardPresetGallery(contact: Contact, change: (Contact) -> Unit) {
    EidoSectionHeader(R.string.card_templates)
    LazyRow(horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)) {
        items(cardPresets) { preset ->
            val preview = preset.applyTo(contact)
            val selected = preview.appearance == contact.appearance
            Surface(
                Modifier.width(EidoTokens.CardPresetWidth),
                shape = RoundedCornerShape(EidoTokens.RadiusLarge),
                border = BorderStroke(EidoTokens.Hairline, if (selected) EidoTokens.EidoAccent else EidoTokens.Border)
            ) {
                Column(Modifier.padding(EidoTokens.Compact)) {
                    ProfessionalCard(preview, false) { change(preview) }
                    TextButton(onClick = { change(preview) }) {
                        if (selected) Icon(Icons.Outlined.Check, null)
                        Text(stringResource(preset.label))
                    }
                }
            }
        }
    }
}
