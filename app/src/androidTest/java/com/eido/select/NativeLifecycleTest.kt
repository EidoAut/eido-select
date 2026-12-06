/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide native lifecycle test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.os.Debug
import android.os.SystemClock
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.GenerationEvent
import com.eido.select.domain.GenerationRequest
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.ModelConfiguration
import com.eido.select.domain.ModelStatus
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.intelligence.LiteRtIntelligenceProvider
import com.eido.select.intelligence.ModelStore
import java.io.File
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Opt-in real Qwen lifecycle characterization. No contact database is opened and weights are never downloaded. */
class NativeLifecycleTest {
    /**
     * Regression: physical cpu lifecycle.
     */
    @Test fun physicalCpuLifecycle() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("nativeLifecycle") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val model = IntegratedModel.descriptor
        val store = ModelStore(context)
        check(store.installed(model)) { "Install the pinned model explicitly before this test" }
        val runtime = LiteRtIntelligenceProvider(context)
        val configuration = ModelConfiguration(model, store.file(model).path, InferenceBackend.CPU)
        val evidence = mutableListOf<JsonObject>()
        val peakPss = AtomicLong()
        val peakRss = AtomicLong()
        val sampler = sampleMemory(peakPss, peakRss)
        try {
            repeat(2) { iteration ->
                val start = SystemClock.elapsedRealtime()
                val initialized = runtime.initialize(configuration)
                evidence.add(
                    buildJsonObject {
                        put("operation", if (iteration == 0) "first_process_load" else "warm_reload")
                        put("wallMillisIncludingIntegrityVerification", SystemClock.elapsedRealtime() - start)
                        put("nativeLoadMillis", initialized.loadMillis)
                        put("pssKb", pssKb())
                    }
                )
                repeat(2) { evidence.add(generate(runtime, "Say hello in Spanish. /no_think")) }
                if (iteration == 0) runtime.release()
            }
            evidence.add(cancelAndRejectConcurrent(runtime))
            evidence.add(generate(runtime, "Say hello in English. /no_think"))
            assertEquals(ModelStatus.READY, runtime.getStatus())
        } finally {
            runtime.dispose()
            sampler.cancelAndJoin()
            writeEvidence(context.filesDir, peakPss.get(), peakRss.get(), evidence)
        }
    }

    /** Samples this process only; the sampling interval cannot establish an absolute instantaneous peak. */
    private fun kotlinx.coroutines.CoroutineScope.sampleMemory(
        peakPss: AtomicLong,
        peakRss: AtomicLong
    ) = launch(Dispatchers.IO) {
        while (isActive) {
            peakPss.accumulateAndGet(pssKb(), ::maxOf)
            peakRss.accumulateAndGet(rssKb(), ::maxOf)
            delay(SAMPLE_MILLIS)
        }
    }

    /** Retains diagnostics on assertion failure; the caller still reports the test as failed. */
    private fun writeEvidence(directory: File, peakPss: Long, peakRss: Long, evidence: List<JsonObject>) {
        val report = buildJsonObject {
            put("model", IntegratedModel.descriptor.id)
            put("modelSha256", IntegratedModel.descriptor.sha256)
            put("backend", "CPU")
            put("syntheticOnly", true)
            put("sampleIntervalMillis", SAMPLE_MILLIS)
            put("sampledPeakPssKb", peakPss)
            put("sampledPeakRssKb", peakRss)
            put("postReleasePssKb", pssKb())
            put("observations", JsonArray(evidence))
        }
        directory.resolve("phase6-native-lifecycle.json").writeText(report.toString())
    }

    /** Warm generation includes actual first-text and native benchmark values, never estimated tokens. */
    private suspend fun generate(runtime: LiteRtIntelligenceProvider, prompt: String): JsonObject {
        var characters = 0
        var finished: GenerationEvent.Finished? = null
        runtime.generate(GenerationRequest("Respond briefly.", prompt, 32)).collect {
            when (it) {
                is GenerationEvent.Text -> characters += it.text.length
                is GenerationEvent.Finished -> finished = it
            }
        }
        assertTrue(characters > 0)
        val result = checkNotNull(finished)
        return buildJsonObject {
            put("operation", "generation")
            put("firstTextMillis", result.firstTokenMillis)
            put("totalMillis", result.elapsedMillis)
            put("decodeTokensPerSecond", result.decodeTokensPerSecond)
            put("pssKb", pssKb())
        }
    }

    /** Starts a second request only after native output proves the first one owns the engine. */
    private suspend fun cancelAndRejectConcurrent(runtime: LiteRtIntelligenceProvider): JsonObject = supervisorScope {
        val firstText = CompletableDeferred<Unit>()
        val active = async {
            runtime.generate(GenerationRequest("Write a detailed explanation.", "Explain automation. /no_think"))
                .collect { if (it is GenerationEvent.Text) firstText.complete(Unit) }
        }
        try {
            withTimeout(FIRST_TEXT_TIMEOUT_MILLIS) { firstText.await() }
            var rejected = false
            try {
                runtime.generate(GenerationRequest("Respond briefly.", "Hello", 8)).collect { }
            } catch (_: IllegalStateException) {
                rejected = true
            }
            assertTrue("Concurrent request must be rejected, not queued", rejected)
            val start = SystemClock.elapsedRealtime()
            runtime.cancel()
            active.cancelAndJoin()
            buildJsonObject {
                put("operation", "cancel_after_first_text")
                put("concurrentRequestRejected", rejected)
                put("cancelAndCompletionMillis", SystemClock.elapsedRealtime() - start)
            }
        } finally {
            active.cancelAndJoin()
        }
    }

    /**
     * Reads process proportional memory usage in KiB from Android's memory information API.
     */
    private fun pssKb(): Long = Debug.MemoryInfo().also(Debug::getMemoryInfo).totalPss.toLong()

    /**
     * Reads resident process memory in KiB from procfs for the native-lifecycle sample.
     */
    private fun rssKb(): Long = File("/proc/self/status").useLines { lines ->
        lines.first { it.startsWith("VmRSS:") }.substringAfter(':').trim().substringBefore(' ').toLong()
    }

    /**
     * Bounds and deterministic constants for this test fixture; no production configuration is
     * changed.
     */
    private companion object {
        const val SAMPLE_MILLIS = 250L
        const val FIRST_TEXT_TIMEOUT_MILLIS = 60_000L
    }
}
