/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide professional corpus test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.domain.Contact
import com.eido.select.domain.DemoData
import com.eido.select.domain.Field
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.IntelligenceOrchestrator
import com.eido.select.domain.ModelConfiguration
import com.eido.select.domain.ToolRegistry
import com.eido.select.intelligence.IntegratedModel
import com.eido.select.intelligence.LiteRtIntelligenceProvider
import com.eido.select.intelligence.ModelStore
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Explicit physical opt-in; no downloads and no access to the user's databases or consent. */
class ProfessionalCorpusTest {
    /**
     * Regression: full corpus.
     */
    @Test fun fullCorpus() = runBlocking {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        assumeTrue(InstrumentationRegistry.getArguments().getString("corpus") == "true")
        val context = instrumentation.targetContext
        val model = IntegratedModel.descriptor
        val store = ModelStore(context)
        check(store.installed(model))
        store.verify(model)
        val runtime = LiteRtIntelligenceProvider(context)
        val db = Room.inMemoryDatabaseBuilder(context, EidoDatabase::class.java).build()
        val records = mutableListOf<JsonObject>()
        val output = context.filesDir.resolve("professional-corpus-refinement.json")
        output.writeText("{\"syntheticOnly\":true,\"cases\":[],\"phase\":\"initializing\"}")
        try {
            val backend = InferenceBackend.valueOf(InstrumentationRegistry.getArguments().getString("backend") ?: "CPU")
            val initialization = runtime.initialize(ModelConfiguration(model, store.file(model).path, backend))
            val repo = LocalRepository(db)
            DemoData.contacts().forEach { repo.save(it) }
            repo.saveProfile(Contact(name = "Synthetic Owner"))
            val original = repo.contacts()
            val orchestrator =
                IntelligenceOrchestrator(runtime, ToolRegistry(repo, { true })) { true }
            val cases = Json.parseToJsonElement(
                instrumentation.context.assets.open("professional-queries.json").bufferedReader().use {
                    it.readText()
                }
            ).jsonObject.getValue("cases").jsonArray
            val selectedIds = InstrumentationRegistry.getArguments().getString("caseIds")?.split(',')?.toSet()
            val selectedCases = cases.filter {
                selectedIds == null ||
                    it.jsonObject.getValue("id").jsonPrimitive.content in selectedIds
            }
            for (entry in selectedCases) {
                val c = entry.jsonObject
                val id = c.getValue("id").jsonPrimitive.content
                val query = c.getValue("query").jsonPrimitive.content
                orchestrator.reset()
                if (id in setOf("q51", "q52")) orchestrator.ask("Necesito un especialista en Siemens TIA Portal", "es")
                output.writeText(
                    buildJsonObject {
                        put("syntheticOnly", true)
                        put("phase", "query")
                        put("activeCase", id)
                        put("cases", JsonArray(records))
                    }.toString()
                )
                val started = System.nanoTime()
                var firstResultsMillis: Long? = null
                try {
                    val response = orchestrator.ask(
                        query,
                        (c["language"]?.jsonPrimitive?.contentOrNull ?: "en"),
                        onResults = {
                            firstResultsMillis =
                                (System.nanoTime() - started) / 1_000_000
                        }
                    )
                    val skill = c["relevantSkill"]?.jsonPrimitive?.contentOrNull
                    val language = c["requiredLanguage"]?.jsonPrimitive?.contentOrNull
                    val contacts = response.result.contacts
                    val requiredOk =
                        language == null ||
                            contacts.all { it.facts.any { f -> f.field == Field.LANGUAGE && f.value == language } }
                    val expectedExists = original.any { contact ->
                        (
                            skill == null ||
                                contact.facts.any { it.value == skill }
                            ) &&
                            (
                                language == null ||
                                    contact.facts.any { it.field == Field.LANGUAGE && it.value == language }
                                )
                    }
                    val retrievalOk = if (skill ==
                        null
                    ) {
                        true
                    } else if (!expectedExists) {
                        contacts.isEmpty()
                    } else {
                        contacts.any { contact ->
                            contact.facts.any {
                                it.value ==
                                    skill
                            }
                        }
                    }
                    val specialOk = when (id) {
                        "q49", "q50" -> contacts.isEmpty()

                        "q51" -> contacts.isNotEmpty() &&
                            contacts.all { it.facts.any { f -> f.field == Field.LANGUAGE && f.value == "German" } }

                        "q52" ->
                            response.result.tool ==
                                "compareContacts" &&
                                contacts.size == 2

                        "q53" -> response.result.tool == "getFollowUpContacts"

                        "q54" -> contacts.singleOrNull()?.name ==
                            "Synthetic Owner"

                        else -> true
                    }
                    records +=
                        buildJsonObject {
                            put("id", id)
                            put("passed", requiredOk && retrievalOk && specialOk)
                            put("requiredLanguageOk", requiredOk)
                            put("expectedSkillCoverageOk", retrievalOk)
                            put("specialToolOk", specialOk)
                            put("plan", Json.encodeToJsonElement(orchestrator.conversation.lastRequest))
                            put(
                                "returnedFacts",
                                JsonArray(
                                    contacts.map { contact ->
                                        buildJsonObject {
                                            put("name", contact.name)
                                            put("facts", Json.encodeToJsonElement(contact.facts))
                                        }
                                    }
                                )
                            )
                            put("tool", response.result.tool)
                            put("resultCount", contacts.size)
                            put("firstResultsMillis", firstResultsMillis)
                            put("endToEndMillis", response.endToEndMillis)
                            put("explanationValidated", response.explanationValidated)
                            put("generationSkipped", response.generationSkipped)
                            put("syntheticResponse", response.text)
                        }
                } catch (e: Exception) {
                    records +=
                        buildJsonObject {
                            put("id", id)
                            put("passed", false)
                            put("failureType", e.javaClass.simpleName)
                            put(
                                "endToEndMillis",
                                (System.nanoTime() - started) / 1_000_000
                            )
                        }
                }
                output.writeText(
                    buildJsonObject {
                        put("syntheticOnly", true)
                        put("generationModel", model.id)
                        put("backend", initialization.backend.name)
                        put("cpuFallback", initialization.fallback)
                        put("modelLoadMillis", initialization.loadMillis)
                        put("deviceModel", android.os.Build.MODEL)
                        put("api", android.os.Build.VERSION.SDK_INT)
                        put("cases", JsonArray(records))
                    }.toString()
                )
                assertEquals(original, repo.contacts())
            }
            assertEquals(selectedCases.size, records.size)
        } finally {
            runtime.dispose()
            db.close()
        }
    }
}
