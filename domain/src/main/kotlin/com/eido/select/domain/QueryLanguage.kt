/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide query language for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** Conservative language hints; ambiguous technical phrases retain the app locale. */
object QueryLanguage {
    /** Chooses the stronger lexical language hint; ties use the supplied application locale. */
    fun detect(query: String, fallback: String): String {
        val tokens = normalize(query).split(' ').toSet()
        val spanish = tokens.intersect(spanishHints).size
        val english = tokens.intersect(englishHints).size

        return when {
            spanish > english -> "Spanish"
            english > spanish -> "English"
            fallback.substringBefore('-').equals("es", true) -> "Spanish"
            else -> "English"
        }
    }

    private val spanishHints = setOf(
        "necesito", "busco", "quien", "compara", "descarta", "quiero", "automatas", "hable",
        "hablen", "muestrame", "tarjeta", "seguimiento", "solo", "los", "para", "con"
    )
    private val englishHints = setOf(
        "need", "find", "who", "compare", "exclude", "want", "speaks", "show", "card", "follow",
        "my", "only", "the", "with", "for"
    )
}
