package com.eido.select.ui

import android.net.Uri

internal data class BackupActions(
    val state: BackupUiState,
    val export: () -> Unit,
    val restore: () -> Unit,
    val receive: (Uri) -> Unit,
    val cancel: () -> Unit
)
