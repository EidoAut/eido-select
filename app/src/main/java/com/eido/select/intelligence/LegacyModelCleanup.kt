/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide legacy model cleanup for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import java.io.File
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Deletes only retired, generated model artifacts; never traverses user-selected document paths. */
internal class LegacyModelCleanup(private val models: File, private val caches: File) {
    /** Idempotent upgrade cleanup. A failed deletion is reported and may be retried on next startup. */
    suspend fun run() {
        for (id in RETIRED_IDS) {
            currentCoroutineContext().ensureActive()
            deleteOwnedModelArtifact(models, "$id.litertlm")
            deleteOwnedModelArtifact(models, "$id.part")
            deleteOwnedModelArtifact(caches, id)
            models.listFiles()?.filter { it.name.startsWith("$id.litertlm_") }?.forEach {
                deleteOwnedModelArtifact(models, it.name)
            }
        }
    }

    /**
     * Shared constants and construction rules for LegacyModelCleanup; no per-instance mutable user
     * state.
     */
    private companion object {
        val RETIRED_IDS = listOf("gemma4-e2b", "embeddinggemma2-text-270m")
    }
}
