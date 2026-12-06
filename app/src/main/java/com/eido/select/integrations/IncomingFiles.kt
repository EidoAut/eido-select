/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide incoming files for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Pending user-selected content only. Content is not processed until the activity is unlocked. */
object IncomingFiles {
    private val mutable = MutableStateFlow<Uri?>(null)
    val pending = mutable.asStateFlow()

    /**
     * Clears only the URI that was handled, preserving a newer concurrently delivered import.
     */
    fun consumed(uri: Uri?) {
        mutable.compareAndSet(uri, null)
    }

    /**
     * Accepts only content URIs from supported user intents; actual reading waits for the UI unlock
     * gate.
     */
    fun accept(intent: Intent?) {
        val uri = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data

            Intent.ACTION_SEND ->
                @Suppress("DEPRECATION")
                intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)

            else -> null
        }
        if (uri?.scheme == "content") mutable.value = uri
    }
}
