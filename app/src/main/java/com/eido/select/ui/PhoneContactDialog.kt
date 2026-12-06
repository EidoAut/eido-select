/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Render phone-number entry and normalization feedback.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.domain.PhoneNumbers
import com.eido.select.domain.normalize
import kotlinx.coroutines.cancel

/** Displays phone input without reading contacts; lookup and matching are explicit parent callbacks. */
@Composable
internal fun PhoneContactDialog(
    phoneNumber: String,
    region: String,
    changeNumber: (String) -> Unit,
    changeRegion: (String) -> Unit,
    lookup: (String) -> Unit,
    confirm: (String) -> Unit,
    dismiss: () -> Unit
) {
    AlertDialog(onDismissRequest = {
        dismiss()
    }, title = { Text(stringResource(R.string.add_phone)) }, text = {
        Column {
            Input(phoneNumber, {
                changeNumber(it.take(EidoTokens.PhoneInputCharacters))
            }, R.string.phone)
            Input(region, { changeRegion(it.take(2).uppercase()) }, R.string.phone_region)
            if (phoneNumber.isNotBlank() &&
                PhoneNumbers.normalize(phoneNumber, region) == null
            ) {
                Text(stringResource(R.string.phone_invalid))
            }
            TextButton(
                enabled =
                    PhoneNumbers.normalize(phoneNumber, region) != null,
                onClick = {
                    lookup(requireNotNull(PhoneNumbers.normalize(phoneNumber, region)))
                }
            ) { Text(stringResource(R.string.lookup_phone)) }
        }
    }, confirmButton = {
        TextButton(
            enabled =
                PhoneNumbers.normalize(phoneNumber, region) != null,
            onClick = {
                confirm(requireNotNull(PhoneNumbers.normalize(phoneNumber, region)))
                dismiss()
            }
        ) { Text(stringResource(R.string.confirm)) }
    }, dismissButton = {
        TextButton(onClick = {
            dismiss()
        }) { Text(stringResource(R.string.cancel)) }
    })
}
