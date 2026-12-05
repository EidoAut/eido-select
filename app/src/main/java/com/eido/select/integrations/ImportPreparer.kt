/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide import preparer for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import com.eido.select.domain.Archive
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import javax.inject.Inject

/** Bounded parsing and metadata-stripping preparation. Does not persist or grant consent. */
class ImportPreparer @Inject constructor() {
    fun decode(text: String): Archive {
        return CardCodec.decode(text).let { decoded ->
            fun sanitized(c: Contact): Contact {
                val a = c.appearance
                fun clean(value: String, square: Boolean, alpha: Boolean = false): String = if (value.isBlank()) {
                    ""
                } else {
                    com.eido.select.integrations.LocalImages.sanitize(
                        java.util.Base64.getDecoder().decode(value),
                        square,
                        preserveAlpha = alpha
                    )
                }
                return c.copy(
                    appearance = a.copy(
                        photo = clean(a.photo, true),
                        logo = clean(a.logo, false, true),
                        backdrop = clean(a.backdrop, false)
                    )
                )
            }
            decoded.copy(contacts = decoded.contacts.map(::sanitized), profile = decoded.profile?.let(::sanitized))
        }
    }
}
