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
    fun detect(query: String, fallback: String): String {
        val tokens = normalize(query).split(' ').toSet()
        val spanish = tokens.intersect(
            setOf("necesito", "busco", "quien", "compara", "descarta", "quiero", "automatas", "hable", "hablen", "muestrame", "tarjeta", "seguimiento", "solo", "los", "para", "con")
        ).size
        val english = tokens.intersect(
            setOf("need", "find", "who", "compare", "exclude", "want", "speaks", "show", "card", "follow", "my", "only", "the", "with", "for")
        ).size
        return when {
            spanish > english -> "Spanish"
            english > spanish -> "English"
            fallback.substringBefore('-').equals("es", true) -> "Spanish"
            else -> "English"
        }
    }
}
