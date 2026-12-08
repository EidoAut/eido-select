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
            "2b537af3a9f02232399c13d4598b84a1bffc5117f11dcca942c8236cd9a34462",
            digest(IntelligencePrompts.responseSchema)
        )
        assertEquals(
            "0fd3cf0adb1591ca2578d807d3aab33230dfa2b4e2df5c438ced53d05ec6ca16",
            digest(IntelligencePrompts.responder)
        )
    }

    /** Hashes model input bytes without locale-dependent transformations. */
    private fun digest(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
}
