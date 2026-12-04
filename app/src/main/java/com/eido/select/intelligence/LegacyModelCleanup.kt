package com.eido.select.intelligence

import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Deletes only retired, generated model artifacts; never traverses user-selected document paths. */
internal class LegacyModelCleanup(private val models: File, private val caches: File) {
    /** Idempotent upgrade cleanup. A failed deletion is reported and may be retried on next startup. */
    suspend fun run() {
        for (id in RETIRED_IDS) {
            currentCoroutineContext().ensureActive()
            deleteOwned(models, "$id.litertlm")
            deleteOwned(models, "$id.part")
            deleteOwned(caches, id)
            models.listFiles()?.filter { it.name.startsWith("$id.litertlm_") }?.forEach {
                deleteOwned(models, it.name)
            }
        }
    }

    /** Rejects symlink/path escape before removing an allowlisted generated file or cache directory. */
    private fun deleteOwned(parent: File, name: String) {
        val target = parent.resolve(name)
        check(target.canonicalFile.toPath().startsWith(parent.canonicalFile.toPath()))
        if (!target.exists()) return
        try {
            // Files.walk does not follow symbolic links; nested links cannot redirect cleanup.
            Files.walk(target.toPath()).use { paths ->
                paths.sorted(Comparator.reverseOrder()).forEach { Files.delete(it) }
            }
        } catch (failure: IOException) {
            throw IOException("Retired intelligence cleanup failed", failure)
        }
    }

    private companion object {
        val RETIRED_IDS = listOf("gemma4-e2b", "embeddinggemma2-text-270m")
    }
}
