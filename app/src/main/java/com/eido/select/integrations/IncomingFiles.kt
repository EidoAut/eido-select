package com.eido.select.integrations

import android.content.Intent
import android.net.Uri
import kotlinx.coroutines.flow.MutableStateFlow

/** Pending user-selected content only. Content is not processed until the activity is unlocked. */
object IncomingFiles {
    val pending = MutableStateFlow<Uri?>(null)
    fun accept(intent: Intent?) {
        val uri = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data

            Intent.ACTION_SEND ->
                @Suppress("DEPRECATION")
                intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)

            else -> null
        }
        if (uri?.scheme == "content") pending.value = uri
    }
}
