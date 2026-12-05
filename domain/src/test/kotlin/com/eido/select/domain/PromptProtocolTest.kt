/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 * Purpose: Protect evaluated model protocol bytes during source formatting.
 * Responsibility: Detect prompt or response schema changes independently of inference.
 */

package com.eido.select.domain

import java.security.MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Byte-level regression evidence for wrapped model literals. */
class PromptProtocolTest {
    /** Formatting must preserve the exact evaluated UTF-8 prompt and schema. */
    @Test fun wrappedProtocolPreservesEvaluatedBytes() {
        assertEquals(
            "39d92d6336c665d5dbb0ee290539e716a4ae6a5d9ab32cc63cedde6524e05bc0",
            digest(IntelligencePrompts.responseSchema)
        )
        assertEquals(
            "a409cb01f0c1a3d578c204fab874e43862d3da326c361f60354bf6f1f57f7f2c",
            digest(IntelligencePrompts.responder)
        )
    }

    /** Hashes model input bytes without locale-dependent transformations. */
    private fun digest(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}
