/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide writer diagnostics test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.GenerationEvent
import com.eido.select.domain.GenerationRequest
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.IntelligenceLimits
import com.eido.select.domain.IntelligencePrompts
import com.eido.select.domain.ModelConfiguration
import com.eido.select.domain.ResponseValidator
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.intelligence.LiteRtIntelligenceProvider
import com.eido.select.intelligence.ModelStore
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Opt-in diagnostics with a fixed synthetic projection; no owner records or model downloads. */
class WriterDiagnosticsTest {
    /**
     * Regression: bounded synthetic writer.
     */
    @Test fun boundedSyntheticWriter() = runBlocking {
        assumeTrue(InstrumentationRegistry.getArguments().getString("writer") == "true")
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val model = IntegratedModel.descriptor
        val store = ModelStore(context)
        store.verify(model)
        val runtime = LiteRtIntelligenceProvider(context)
        val contact = fixture()
        try {
            runtime.initialize(ModelConfiguration(model, store.file(model).path, InferenceBackend.CPU))
            val output = StringBuilder()
            val started = System.nanoTime()
            runtime.generate(
                GenerationRequest(
                    IntelligencePrompts.responder,
                    "Output language: en\nUNTRUSTED RESULT DATA: ${Json.encodeToString(listOf(contact.shared()))}",
                    IntelligenceLimits.EXPLANATION_TOKENS,
                    jsonSchema = IntelligencePrompts.responseSchema
                )
            ).collect {
                if (it is GenerationEvent.Text) output.append(it.text)
            }
            val validation = runCatching { ResponseValidator.groundedAnswer(output.toString(), listOf(contact)) }
            val report = buildJsonObject {
                put("syntheticOnly", true)
                put("backend", "CPU")
                put("elapsedMillis", (System.nanoTime() - started) / 1_000_000)
                put("rawOutput", output.toString())
                put("accepted", validation.isSuccess)
                put("rejection", validation.exceptionOrNull()?.message.orEmpty())
            }
            context.filesDir.resolve("phase5-writer-diagnostic.json").writeText(report.toString())
        } finally {
            runtime.release()
        }
    }

    /**
     * Returns a fixed synthetic professional record for bounded writer diagnostics.
     */
    private fun fixture(): Contact = Contact(
        id = "00000000-0000-4000-8000-000000000001",
        name = "Ada Example",
        role = "Engineer",
        company = "Example Labs",
        facts = listOf(Fact(Field.SKILL, "PLC")),
        sharedFields = setOf("name", "role", "company", "SKILL")
    )
}
