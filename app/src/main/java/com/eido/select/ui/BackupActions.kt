/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup actions for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.net.Uri

/**
 * Presentation callbacks for export, staged restore confirmation and cancellation; storage stays with
 * the owner.
 */
internal data class BackupActions(
    val state: BackupUiState,
    val export: () -> Unit,
    val restore: () -> Unit,
    val receive: (Uri) -> Unit,
    val cancel: () -> Unit
)
