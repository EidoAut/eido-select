/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide model storage test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.content.ContextWrapper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.Limits
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.intelligence.ModelStore
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.fail
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression scenarios for model storage using explicitly controlled test inputs.
 */
@RunWith(AndroidJUnit4::class)
class ModelStorageTest {
    /**
     * Regression: truncated import never replaces installed model.
     */
    @Test fun truncatedImportNeverReplacesInstalledModel() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val descriptor = IntegratedModel.descriptor
        assumeTrue(context.filesDir.usableSpace >= descriptor.fileSize + Limits.STORAGE_RESERVE)
        val directory = Files.createTempDirectory(context.cacheDir.toPath(), "model-storage-fixture-").toFile()
        val isolated = object : ContextWrapper(context) {
            /**
             * Redirects model storage to the isolated fixture directory.
             */
            override fun getFilesDir() = directory
        }
        val store = ModelStore(isolated)
        val previous = "synthetic-existing-model"
        store.file(descriptor).writeText(previous)
        val fixture = byteArrayOf(1, 2, 3)
        try {
            try {
                store.install(descriptor, fixture.inputStream(), {})
                fail("Truncated model accepted")
            } catch (
                _: IllegalArgumentException
            ) { }
            assertEquals(previous, store.file(descriptor).readText())
            assertFalse(directory.resolve("models/${descriptor.id}.part").exists())
        } finally {
            fixture.fill(0)
            directory.deleteRecursively()
        }
        Unit
    }

    /** Cancellation retains a bounded prefix, which remove explicitly erases; no network or model is used. */
    @Test fun interruptedDownloadCanResumeOrBeRemoved() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val model = IntegratedModel.descriptor
        assumeTrue(context.filesDir.usableSpace >= model.fileSize + Limits.STORAGE_RESERVE)
        val directory = Files.createTempDirectory(context.cacheDir.toPath(), "model-resume-fixture-").toFile()
        val isolated = object : ContextWrapper(context) {
            /** Redirects all model data into the disposable synthetic fixture. */
            override fun getFilesDir() = directory

            /** Redirects cache cleanup into the same disposable fixture. */
            override fun getCacheDir() = directory.resolve("cache").apply { mkdirs() }
        }
        val store = ModelStore(isolated)
        val prefix = byteArrayOf(1, 2, 3, 4)
        try {
            try {
                store.install(model, prefix.inputStream(), {
                    throw kotlinx.coroutines.CancellationException("Synthetic interruption")
                }, retainNetworkFailure = true)
                fail("Expected interruption")
            } catch (_: kotlinx.coroutines.CancellationException) { }
            val partial = directory.resolve("models/${model.id}.part")
            org.junit.Assert.assertArrayEquals(prefix, partial.readBytes())
            assertFalse(store.installed(model))
            store.remove(model)
            assertFalse(partial.exists())
        } finally {
            directory.deleteRecursively()
        }
        Unit
    }
}
