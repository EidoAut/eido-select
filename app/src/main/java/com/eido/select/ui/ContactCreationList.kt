/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide contact creation list for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.eido.select.R

/**
 * Presents supported contact-creation routes; selecting one emits the corresponding navigation action.
 */
@Composable
internal fun ContactCreationList(actions: List<Pair<Int, () -> Unit>>, selected: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Small)
    ) {
        PageHeading(R.string.add_contact, R.string.add_contact_intro)
        actions.forEach { (label, action) ->
            val icon = when (label) {
                R.string.add_manual -> Icons.Outlined.Edit
                R.string.import_android -> Icons.Outlined.Contacts
                R.string.add_phone -> Icons.Outlined.Phone
                R.string.scan -> Icons.Outlined.QrCodeScanner
                else -> Icons.Outlined.UploadFile
            }
            SuggestionRow(stringResource(label), icon) {
                selected()
                action()
            }
        }
    }
}
