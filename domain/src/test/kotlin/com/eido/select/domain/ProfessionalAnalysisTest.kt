/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide professional analysis test for EIDO Select.
 * Responsibility: Verify deterministic domain contracts without Android or user-owned data.
 */

package com.eido.select.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression scenarios for professional analysis using explicitly controlled test inputs.
 */
class ProfessionalAnalysisTest {
    private val engine = NetworkingIntelligenceEngine()
    private val request = SearchRequest(
        required = listOf(Requirement(Field.SKILL, "PLC")),
        preferred = listOf(Requirement(Field.LANGUAGE, "English"))
    )

    /**
     * Regression: spoken language does not imply residence.
     */
    @Test fun spokenLanguageDoesNotImplyResidence() {
        val plan = ToolRequest(
            "findBestContact",
            ToolArguments(
                required = listOf(
                    ToolRequirement(Field.LANGUAGE, "German"),
                    ToolRequirement(Field.COUNTRY, "Germany")
                )
            )
        )
        val guarded = ConversationManager.anchorSkills(plan, "Find someone who speaks German")
        assertEquals(listOf(ToolRequirement(Field.LANGUAGE, "German")), guarded.arguments.required)
        assertEquals(listOf(ToolRequirement(Field.COUNTRY, "Germany")), guarded.arguments.preferred)
        val explicit = ConversationManager.anchorSkills(plan, "Find someone in Germany who speaks German")
        assertEquals(plan, explicit)
    }

    /**
     * Regression: missing evidence is unknown and never supported.
     */
    @Test fun missingEvidenceIsUnknownAndNeverSupported() {
        val evidence = engine.evidence(Contact(name = "Unknown"), request)
        assertTrue(evidence.all { it.status == EvidenceStatus.UNKNOWN })
        assertTrue(evidence.none { it.supported })
        assertEquals(2, evidence.size)
    }

    /**
     * Regression: declared evidence does not satisfy verification requirement.
     */
    @Test fun declaredEvidenceDoesNotSatisfyVerificationRequirement() {
        val contact = Contact(name = "Declared", facts = listOf(Fact(Field.SKILL, "PLC")))
        val verified = request.copy(required = listOf(Requirement(Field.SKILL, "PLC", verifiedOnly = true)))
        assertEquals(EvidenceStatus.UNSUPPORTED_CRITERION, engine.evidence(contact, verified).first().status)
        assertTrue(engine.search(listOf(contact), verified).isEmpty())
    }

    /**
     * Regression: evidence and retrieval share synonyms and verification.
     */
    @Test fun evidenceAndRetrievalShareSynonymsAndVerification() {
        val contact = Contact(
            name = "Ada",
            facts = listOf(
                Fact(Field.SKILL, "PLC", Provenance.VERIFIED),
                Fact(Field.LANGUAGE, "inglés")
            )
        )
        val evidence = engine.evidence(contact, request)
        assertEquals(listOf(EvidenceStatus.VERIFIED, EvidenceStatus.SELF_REPORTED), evidence.map { it.status })
        val result = engine.search(listOf(contact), request).single()
        assertEquals(2, result.matched.size)
        assertEquals(request, result.request)
        assertTrue(evidence.first().mandatory)
        assertFalse(evidence.last().mandatory)
    }

    /**
     * Regression: insights count people not repeated facts and exclude archived.
     */
    @Test fun insightsCountPeopleNotRepeatedFactsAndExcludeArchived() {
        val contact = Contact(
            name = "Ada",
            company = " ACME ",
            followUp = 100L,
            facts = listOf(Fact(Field.SKILL, "PLC"), Fact(Field.SKILL, "plc", Provenance.VERIFIED))
        )
        val next = Contact(name = "Ben", company = "acme", followUp = 300L)
        val result = ProfessionalAnalysis.insights(listOf(contact, next, contact.copy(archived = true)), 200L)
        assertEquals(2, result.activeContacts)
        assertEquals(1, result.companies)
        assertEquals(mapOf("plc" to 1), result.distributions.getValue(Field.SKILL))
        assertEquals(1, result.missing.getValue(Field.SKILL))
        assertEquals(1, result.dueFollowUps)
        assertEquals(1, result.futureFollowUps)
    }

    /**
     * Regression: blank network has no fabricated distribution.
     */
    @Test fun blankNetworkHasNoFabricatedDistribution() {
        val result = ProfessionalAnalysis.insights(emptyList(), 0L)
        assertEquals(0, result.activeContacts)
        assertTrue(result.distributions.values.all { it.isEmpty() })
        assertTrue(result.missing.values.all { it == 0 })
    }
}
