/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide latency profile test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.DemoProfiles
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.domain.GenerationEvent
import com.eido.select.domain.GenerationRequest
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.IntelligenceOrchestrator
import com.eido.select.domain.LocalIntelligenceProvider
import com.eido.select.domain.ModelConfiguration
import com.eido.select.domain.ToolRegistry
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.intelligence.LiteRtIntelligenceProvider
import com.eido.select.intelligence.ModelStore
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Real model timings on an in-memory synthetic store; never opens the owner's databases. */
class LatencyProfileTest {
    /**
     * Regression: profile synthetic query.
     */
    @Test fun profileSyntheticQuery() = runBlocking {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue(args.getString("latency") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val runtime = LiteRtIntelligenceProvider(context)
        val model = IntegratedModel.descriptor
        val store = ModelStore(context)
        check(store.installed(model))
        val database = Room.inMemoryDatabaseBuilder(context, EidoDatabase::class.java).build()
        val stages = JSONArray()
        val report = JSONObject().put("model", model.id).put("modelSha256", model.sha256)
            .put("syntheticOnly", true).put("stages", stages)
        try {
            runtime.initialize(ModelConfiguration(model, store.file(model).path, InferenceBackend.CPU))
            val repository = LocalRepository(database)
            DemoProfiles(context).contacts().forEach { repository.save(it) }
            val measured = object : LocalIntelligenceProvider by runtime {
                /**
                 * Delegates to the installed native runtime and records actual stage events on
                 * synthetic input only.
                 */
                override fun generate(request: GenerationRequest) = runtime.generate(request).onEach(
                    measure(request, stages)
                )
            }
            val query = args.getString("query") ?: "Necesito alguien que programe PLC y hable español"
            val orchestrator = IntelligenceOrchestrator(
                measured,
                ToolRegistry(repository, { true }),
                args.getString("explain") == "true",
                { true }
            )
            val response = orchestrator.ask(query, "es")
            report.put("query", query).put("toolMillis", response.toolMillis)
                .put("totalMillis", response.endToEndMillis).put("generationSkipped", response.generationSkipped)
                .put("explanationValidated", response.explanationValidated).put("response", response.text)
                .put("results", JSONArray(response.result.contacts.map { it.name }))
                .put("plan", orchestrator.conversation.lastRequest.toString())
        } finally {
            context.filesDir.resolve("latency-profile.json").writeText(report.toString())
            runtime.dispose()
            database.close()
        }
        Unit
    }

    /**
     * Records observed generation-stage timing and input size without inventing token throughput.
     */
    private fun measure(request: GenerationRequest, stages: JSONArray): suspend (GenerationEvent) -> Unit {
        val stage = JSONObject().put("promptChars", request.system.length + request.prompt.length)
            .put("maxTokens", request.maxTokens)
        val output = StringBuilder()
        stages.put(stage)
        return { event ->
            when (event) {
                is GenerationEvent.Text -> {
                    output.append(event.text)
                    stage.put("syntheticOutput", output.toString())
                }

                is GenerationEvent.Finished -> {
                    stage.put("elapsedMillis", event.elapsedMillis).put("firstTextMillis", event.firstTokenMillis)
                        .put("decodeTokensPerSecond", event.decodeTokensPerSecond)
                        .put("prefillTokensPerSecond", event.prefillTokensPerSecond)
                }
            }
        }
    }
}
