/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Bounded query entry controls.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import com.eido.select.R
import com.eido.select.domain.Limits

/** Bounded single-line query editor with explicit clear and optional filter actions. */
// Reviewed cohesive text-field semantics and actions; splitting would distribute focus/IME ownership.
@Suppress("LongMethod")
@Composable
fun EidoSearchBar(value: String, change: (String) -> Unit, filters: (() -> Unit)? = null, active: Boolean = false) {
    val hint = stringResource(R.string.search_hint)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(color = EidoTokens.Graphite, shape = RoundedCornerShape(EidoTokens.RadiusMedium)) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = EidoTokens.TouchTarget),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, null, Modifier.padding(horizontal = EidoTokens.Small), tint = EidoTokens.Silver)
            BasicTextField(
                value, {
                    change(it.take(Limits.QUERY))
                },
                Modifier.weight(1f).padding(vertical = EidoTokens.Small).semantics {
                    contentDescription =
                        hint
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    focus.clearFocus()
                    keyboard?.hide()
                }),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = EidoTokens.Platinum
                ),
                cursorBrush = SolidColor(EidoTokens.EidoAccent),
                decorationBox = { field ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                hint,
                                color = EidoTokens.Silver,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        field()
                    }
                }
            )
            if (value.isNotEmpty()) {
                IconButton(onClick = {
                    change("")
                }) { Icon(Icons.Outlined.Close, stringResource(R.string.clear_search)) }
            }
            filters?.let {
                IconButton(onClick = it) {
                    Icon(
                        Icons.Outlined.Tune,
                        stringResource(R.string.filters),
                        tint = if (active) EidoTokens.EidoAccent else EidoTokens.Silver
                    )
                }
            }
        }
    }
}

/** Shared multiline query control. Execution and cancellation stay with the caller. */
// Reviewed cohesive multiline editor; caller owns execution and cancellation.
@Suppress("LongMethod")
@Composable
fun EidoComposer(
    value: String,
    change: (String) -> Unit,
    send: () -> Unit,
    enabled: Boolean,
    busy: Boolean = false,
    cancel: (() -> Unit)? = null,
    hint: Int = R.string.intelligence_ask,
    sendLabel: Int = R.string.intelligence_send
) {
    val placeholder = stringResource(hint)
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    Surface(
        color = EidoTokens.Carbon,
        shape = RoundedCornerShape(EidoTokens.RadiusLarge),
        border = BorderStroke(EidoTokens.Hairline, EidoTokens.Border)
    ) {
        Row(Modifier.fillMaxWidth().padding(EidoTokens.Tiny), verticalAlignment = Alignment.Bottom) {
            BasicTextField(
                value,
                {
                    change(it.take(Limits.QUERY))
                },
                Modifier.weight(1f).heightIn(min = EidoTokens.TouchTarget).padding(EidoTokens.Small).semantics {
                    contentDescription =
                        placeholder
                },
                maxLines = EidoTokens.ComposerMaxLines,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = EidoTokens.Platinum),
                cursorBrush = SolidColor(EidoTokens.EidoAccent),
                decorationBox = { field ->
                    Box {
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = EidoTokens.Silver
                            )
                        }
                        field()
                    }
                }
            )
            if (busy &&
                cancel != null
            ) {
                IconButton(onClick = cancel) { Icon(Icons.Outlined.Stop, stringResource(R.string.cancel)) }
            } else {
                FilledTonalIconButton(
                    onClick = {
                        focus.clearFocus()
                        keyboard?.hide()
                        send()
                    },
                    enabled =
                        enabled && !busy,
                    shape = RoundedCornerShape(EidoTokens.Compact)
                ) {
                    Icon(Icons.Outlined.ArrowUpward, stringResource(sendLabel))
                }
            }
        }
    }
}
