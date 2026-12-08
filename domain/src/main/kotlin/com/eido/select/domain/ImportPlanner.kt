/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * SPDX-License-Identifier: MIT
 * Purpose: Define one duplicate import policy for preview and transactional commit.
 * Responsibility: Classify validated incoming records without changing stored contacts.
 */
package com.eido.select.domain

/** User-visible counts describe decisions per incoming record, including duplicates within a batch. */
data class ImportReport(val added: Int, val merged: Int, val skipped: Int)

/** A target is present only for a unique merge; ambiguity never selects a person automatically. */
data class ImportStep(val incoming: Contact, val target: String?, val skipped: Boolean)

/** A deterministic plan is recomputed under the storage transaction before committing. */
data class ImportPlan(val steps: List<ImportStep>, val report: ImportReport)

/** Shared preview/commit policy; imported identities and assistant permissions are sanitized. */
object ImportPlanner {
    /** Simulates accepted writes so later items can match records earlier in the same file. */
    fun prepare(incoming: List<Contact>, existing: List<Contact>, merge: Boolean): ImportPlan {
        require(incoming.size <= Limits.CONTACTS)
        val current = existing.associateBy { it.id }.toMutableMap()
        val identities = mutableMapOf<String, String>()
        val steps = incoming.map { raw ->
            raw.validate()
            val candidate = raw.copy(id = identities[raw.id] ?: raw.id)
            val matches = Duplicates.find(candidate, current.values.toList())
            val imported = CardCodec.imported(raw)
            val skipped = matches.size > 1 || (!merge && matches.isNotEmpty())
            val target = matches.singleOrNull()?.id
            if (!skipped) {
                val next = if (target == null) imported else Duplicates.merge(current.getValue(target), imported)
                identities[raw.id] = next.id
                current[next.id] = next.withoutMedia()
                require(current.size <= Limits.CONTACTS) { "Contact capacity exceeded" }
            }
            ImportStep(imported, target, skipped)
        }
        return ImportPlan(
            steps,
            ImportReport(
                steps.count { !it.skipped && it.target == null },
                steps.count { !it.skipped && it.target != null },
                steps.count { it.skipped }
            )
        )
    }
}
