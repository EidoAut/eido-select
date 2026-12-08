/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * SPDX-License-Identifier: MIT
 * Purpose: Guard defects reproduced during the complete audit.
 * Responsibility: Exercise isolated persistence and draft restoration behavior.
 */
package com.eido.select.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Evidence positions cannot express invented relationships or cross-person prose. */
class EvidenceSelectionTest {
    private val lucia = Contact(name = "Lucia", facts = listOf(Fact(Field.LANGUAGE, "Spanish")))
    private val daniel = Contact(name = "Daniel", facts = listOf(Fact(Field.LANGUAGE, "German")))

    /** Arbitrary prose, including the original cross-person counterexample, is rejected. */
    @Test fun rejectsProseAndAlteredIdentity() {
        listOf("Lucia habla German", "Lucia does not speak Spanish", "Daniel employs Lucia").forEach { claim ->
            assertThrows(IllegalArgumentException::class.java) {
                ResponseValidator.groundedAnswer(
                    """{"references":["${lucia.id}"],"summary":"$claim"}""",
                    listOf(lucia, daniel)
                )
            }
        }
        assertThrows(IllegalArgumentException::class.java) {
            ResponseValidator.groundedAnswer("""{"contacts":[{"id":"${daniel.id}","facts":[0]}]}""", listOf(lucia))
        }
    }

    /** Rendering looks up evidence under its owner, never from a pooled vocabulary. */
    @Test fun rendersOnlyOwnedFactsInEngineOrder() {
        assertEquals(
            "Lucia: Spanish\nDaniel: German",
            ResponseValidator.groundedAnswer(
                """{"contacts":[{"id":"${lucia.id}","facts":[0]},{"id":"${daniel.id}","facts":[0]}]}""",
                listOf(lucia, daniel)
            )
        )
        assertThrows(IllegalArgumentException::class.java) {
            ResponseValidator.groundedAnswer("""{"contacts":[{"id":"${lucia.id}","facts":[1]}]}""", listOf(lucia))
        }
    }
}
