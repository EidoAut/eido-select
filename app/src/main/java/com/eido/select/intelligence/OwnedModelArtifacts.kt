/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide owned model artifacts for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import java.io.File
import java.io.IOException
import java.nio.file.Files

/** Removes a known generated artifact without following links outside the app-owned directory. */
internal fun deleteOwnedModelArtifact(parent: File, name: String) {
    val target = parent.resolve(name)
    require(target.canonicalFile.toPath().startsWith(parent.canonicalFile.toPath()))
    if (!target.exists()) return
    try {
        // Files.walk does not follow nested symbolic links. Callers supply fixed generated names only.
        Files.walk(target.toPath()).use { paths ->
            paths.sorted(Comparator.reverseOrder()).forEach { Files.delete(it) }
        }
    } catch (failure: IOException) {
        throw IOException("Generated intelligence cleanup failed", failure)
    }
}
