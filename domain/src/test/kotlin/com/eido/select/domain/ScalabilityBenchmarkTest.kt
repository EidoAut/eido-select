/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide scalability benchmark test for EIDO Select.
 * Responsibility: Verify deterministic domain contracts without Android or user-owned data.
 */

package com.eido.select.domain

import java.nio.file.Files
import java.nio.file.Path
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Opt-in desktop JVM engine benchmark. The 50k case does not change the production 10k storage cap. */
class ScalabilityBenchmarkTest {
    /**
     * Regression: synthetic search scales.
     */
    @Test fun syntheticSearchScales() {
        assumeTrue(System.getenv("EIDO_BENCHMARK") == "1")
        val observations = listOf(50, 100, 1000, 10000, 50000).map(::measure)
        val report = buildJsonObject {
            put("runtime", System.getProperty("java.runtime.version"))
            put("os", System.getProperty("os.name"))
            put("syntheticOnly", true)
            put("scope", "Desktop JVM deterministic engine; excludes Room, UI and model inference")
            put("productionContactLimit", Limits.CONTACTS)
            put("measurements", JsonArray(observations))
        }
        val output = Path.of("build/reports/engineering/scalability.json")
        Files.createDirectories(output.parent)
        Files.writeString(output, report.toString())
    }

    /** Records three observed runs; no time threshold is asserted across heterogeneous machines. */
    private fun measure(count: Int) = buildJsonObject {
        val records = List(count) { index ->
            Contact(
                name = "Synthetic professional $index",
                role = "Automation engineer",
                facts = listOf(
                    Fact(Field.SKILL, if (index % 2 == 0) "Siemens TIA Portal" else "Fanuc"),
                    Fact(Field.LANGUAGE, if (index % 3 == 0) "German" else "English")
                )
            )
        }
        val request = SearchRequest(
            query = "automation",
            required = listOf(Requirement(Field.SKILL, "Siemens TIA Portal")),
            preferred = listOf(Requirement(Field.LANGUAGE, "German"))
        )
        val engine = NetworkingIntelligenceEngine()
        engine.search(records.take(50), request)
        val elapsed = List(3) {
            val start = System.nanoTime()
            val results = engine.search(records, request)
            assertTrue(
                results.isNotEmpty() && results.all { result ->
                    result.contact.facts.any { fact -> fact.field == Field.SKILL && fact.value == "Siemens TIA Portal" }
                }
            )
            (System.nanoTime() - start) / 1_000_000.0
        }.sorted()
        put("contacts", count)
        put("runs", elapsed.size)
        put("minMillis", elapsed.first())
        put("medianMillis", elapsed[elapsed.size / 2])
        put("maxMillis", elapsed.last())
        put("usedHeapBytesAfterRun", Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory())
    }
}
