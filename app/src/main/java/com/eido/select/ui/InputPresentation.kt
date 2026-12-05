/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide input presentation for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.eido.select.R

/** Input affordances only; validation and persistence stay with the existing editor. */
internal fun inputKeyboard(label: Int): KeyboardOptions = when (label) {
    R.string.email, R.string.additional_emails -> KeyboardOptions(keyboardType = KeyboardType.Email)
    R.string.phone, R.string.additional_phones -> KeyboardOptions(keyboardType = KeyboardType.Phone)
    R.string.website, R.string.linkedin -> KeyboardOptions(keyboardType = KeyboardType.Uri)
    else -> KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
}

/**
 * Identifies basic identity/channel fields that use a single-line text editor.
 */

internal fun singleLineInput(label: Int): Boolean = label in setOf(
    R.string.name,
    R.string.role,
    R.string.company,
    R.string.email,
    R.string.phone,
    R.string.website,
    R.string.linkedin
)
