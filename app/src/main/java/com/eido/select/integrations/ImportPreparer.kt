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
import com.eido.select.media.LocalImages
import javax.inject.Inject

/** Bounded parsing and metadata-stripping preparation. Does not persist or grant consent. */
class ImportPreparer @Inject constructor() {
    /**
     * Validates bounded interchange text and sanitizes embedded media without persisting or granting
     * consent.
     */
    fun decode(text: String): Archive {
        return CardCodec.decode(text).let { decoded ->
            /**
             * Strips embedded image metadata while preserving the validated contact draft fields.
             */
            fun sanitized(c: Contact): Contact {
                val a = c.appearance

                /**
                 * Returns an empty image for absent input or a bounded sanitized representation of
                 * decoded bytes.
                 */
                fun clean(value: String, square: Boolean, alpha: Boolean = false): String = if (value.isBlank()) {
                    ""
                } else {
                    com.eido.select.media.LocalImages.sanitize(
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
