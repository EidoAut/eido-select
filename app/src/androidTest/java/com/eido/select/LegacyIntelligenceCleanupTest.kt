/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide legacy intelligence cleanup test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.intelligence.LegacyModelCleanup
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Fixed cleanup allowlist is verified in a separate synthetic directory, never the installed model directory. */
class LegacyIntelligenceCleanupTest {
    /**
     * Regression: cleanup preserves integrated model and unrelated content.
     */
    @Test fun cleanupPreservesIntegratedModelAndUnrelatedContent() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fixture = Files.createTempDirectory(context.cacheDir.toPath(), "cleanup-fixture-").toFile()
        try {
            val models = fixture.resolve("models").apply { mkdirs() }
            val caches = fixture.resolve("cache").apply { mkdirs() }
            val retired = models.resolve("embeddinggemma2-text-270m.litertlm").apply { writeText("synthetic") }
            val partial = models.resolve("gemma4-e2b.part").apply { writeText("synthetic") }
            val generated = caches.resolve("gemma4-e2b").apply { mkdirs() }
            generated.resolve("compiled.bin").writeText("synthetic")
            val integrated = models.resolve("qwen3-06b-int8.litertlm").apply { writeText("synthetic") }
            val unrelated = models.resolve("gemma4-e2b-user-notes.txt").apply { writeText("preserve") }
            val cleanup = LegacyModelCleanup(models, caches)
            cleanup.run()
            cleanup.run()
            assertFalse(retired.exists())
            assertFalse(partial.exists())
            assertFalse(generated.exists())
            assertTrue(integrated.exists())
            assertTrue(unrelated.exists())
        } finally {
            fixture.deleteRecursively()
        }
    }
}
