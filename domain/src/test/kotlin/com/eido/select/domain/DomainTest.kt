/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide domain test for EIDO Select.
 * Responsibility: Verify deterministic domain contracts without Android or user-owned data.
 */

package com.eido.select.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression scenarios for domain using explicitly controlled test inputs.
 */
class DomainTest {
    private val engine = NetworkingIntelligenceEngine()
    private val fixtures = DemoData.contacts()

    /**
     * Regression: tia portal is found.
     */
    @Test fun tiaPortalIsFound() {
        assertTrue(
            engine.search(fixtures, SearchRequest("Siemens TIA Portal")).first().contact.facts.any {
                it.value ==
                    "Siemens TIA Portal"
            }
        )
    }

    /**
     * Regression: fanuc with international availability.
     */
    @Test fun fanucWithInternationalAvailability() {
        assertTrue(
            engine.search(
                fixtures,
                SearchRequest(
                    "Fanuc",
                    required = listOf(
                        Requirement(Field.MARKET, "International"),
                        Requirement(Field.AVAILABILITY, "Available")
                    )
                )
            ).all {
                it.contact.role ==
                    "Fanuc"
            }
        )
    }

    /**
     * Regression: chinese industrial supplier.
     */
    @Test fun chineseIndustrialSupplier() {
        assertTrue(
            engine.search(
                fixtures,
                SearchRequest("Industrial components", required = listOf(Requirement(Field.COUNTRY, "China")))
            ).any {
                it.contact.facts.any { f ->
                    f.value ==
                        "Industrial components"
                }
            }
        )
    }

    /**
     * Regression: german speaking automation.
     */
    @Test fun germanSpeakingAutomation() {
        assertTrue(
            engine.search(
                fixtures,
                SearchRequest("automatización", required = listOf(Requirement(Field.LANGUAGE, "alemán")))
            ).isNotEmpty()
        )
    }

    /**
     * Regression: retrofit synonym.
     */
    @Test fun retrofitSynonym() {
        assertTrue(engine.search(fixtures, SearchRequest("retrofit")).isNotEmpty())
    }

    /**
     * Regression: impossible mandatory certification excludes unknown.
     */
    @Test fun impossibleMandatoryCertificationExcludesUnknown() {
        assertTrue(
            engine.search(
                fixtures,
                SearchRequest(
                    "automation",
                    required = listOf(Requirement(Field.CERTIFICATION, "No such certificate", true))
                )
            ).isEmpty()
        )
    }

    /**
     * Regression: unknown preference is reported.
     */
    @Test fun unknownPreferenceIsReported() {
        val result = engine.search(
            listOf(fixtures.first()),
            SearchRequest("TIA Portal", preferred = listOf(Requirement(Field.CERTIFICATION, "ISO 9001")))
        ).single()
        assertTrue(result.unknown.any { "ISO 9001" in it })
    }

    /**
     * Regression: declared certificate cannot satisfy verified requirement.
     */
    @Test fun declaredCertificateCannotSatisfyVerifiedRequirement() {
        val c = fixtures.first().copy(facts = listOf(Fact(Field.CERTIFICATION, "ISO 9001")))
        assertTrue(
            engine.search(
                listOf(c),
                SearchRequest(required = listOf(Requirement(Field.CERTIFICATION, "ISO 9001", true)))
            ).isEmpty()
        )
    }

    /**
     * Regression: no unrelated candidates.
     */
    @Test fun noUnrelatedCandidates() {
        assertTrue(engine.search(fixtures, SearchRequest("astrophysics quantum gravity")).isEmpty())
    }

    /**
     * Regression: archived contacts excluded.
     */
    @Test fun archivedContactsExcluded() {
        assertTrue(engine.search(listOf(fixtures.first().copy(archived = true)), SearchRequest("TIA Portal")).isEmpty())
    }

    /**
     * Regression: ranking is deterministic.
     */
    @Test fun rankingIsDeterministic() {
        assertEquals(
            engine.search(fixtures, SearchRequest("automation")),
            engine.search(fixtures.reversed(), SearchRequest("automation"))
        )
    }

    /**
     * Regression: weight configuration is validated.
     */
    @Test fun weightConfigurationIsValidated() {
        assertThrows(IllegalArgumentException::class.java) {
            NetworkingIntelligenceEngine(mapOf(Field.SKILL to Double.NaN))
        }
    }

    /**
     * Regression: bounded results.
     */
    @Test fun boundedResults() {
        assertTrue(engine.search(fixtures, SearchRequest("International", maxResults = 3)).size <= 3)
        assertThrows(IllegalArgumentException::class.java) { engine.search(fixtures, SearchRequest(maxResults = 100)) }
    }

    /**
     * Regression: fifty distinct fictional contacts.
     */
    @Test fun fiftyDistinctFictionalContacts() {
        assertEquals(50, fixtures.size)
        assertEquals(50, fixtures.map { it.id }.distinct().size)
        assertTrue(
            fixtures.all {
                it.source ==
                    "demo"
            }
        )
    }

    /**
     * Regression: private fields never leave projection.
     */
    @Test fun privateFieldsNeverLeaveProjection() {
        val c = fixtures.first().copy(
            notes = "secret",
            phone = "123456789",
            sharedFields = setOf("name"),
            assistantVisible = true
        )
        val projected = AssistantPolicy.contacts(true, listOf(c)).single()
        assertEquals("", projected.notes)
        assertEquals("", projected.phone)
        assertTrue(projected.facts.isEmpty())
        assertTrue(engine.search(listOf(projected), SearchRequest("Siemens")).isEmpty())
    }

    /**
     * Regression: consent is mandatory.
     */
    @Test fun consentIsMandatory() {
        assertThrows(IllegalStateException::class.java) { AssistantPolicy.contacts(false, fixtures) }
    }

    /**
     * Regression: per contact opt in required.
     */
    @Test fun perContactOptInRequired() {
        assertTrue(AssistantPolicy.contacts(true, listOf(fixtures.first().copy(assistantVisible = false))).isEmpty())
    }

    /**
     * Regression: revoked name hides contact.
     */
    @Test fun revokedNameHidesContact() {
        assertTrue(AssistantPolicy.contacts(true, listOf(fixtures.first().copy(sharedFields = emptySet()))).isEmpty())
    }

    /**
     * Regression: rate limiter boundary.
     */
    @Test fun rateLimiterBoundary() {
        val limiter = RequestLimiter(2, 1000)
        assertTrue(limiter.allow(0))
        assertTrue(limiter.allow(1))
        assertFalse(limiter.allow(999))
        assertTrue(limiter.allow(1000))
    }

    /**
     * Regression: vcard round trip and escaping.
     */
    @Test fun vcardRoundTripAndEscaping() {
        val c =
            Contact(
                name = "María; García, 王",
                company = "A; B",
                description = "Line one\nLine two",
                sharedFields = setOf("name", "company", "description")
            )
        val parsed = CardCodec.decode(CardCodec.vcard(c)).contacts.single()
        assertEquals(c.name, parsed.name)
        assertEquals(c.company, parsed.company)
        assertEquals(c.description, parsed.description)
    }

    /**
     * Regression: long unicode vcard folds by bytes.
     */
    @Test fun longUnicodeVcardFoldsByBytes() {
        val c = Contact(name = "名".repeat(60))
        val text = CardCodec.vcard(c)
        assertTrue(text.lines().all { it.toByteArray().size <= 75 })
        assertEquals(c.name, CardCodec.decode(text).contacts.single().name)
    }

    /**
     * Regression: mecard import.
     */
    @Test fun mecardImport() {
        assertEquals(
            "Alex Doe",
            CardCodec.decode("MECARD:N:Alex,Doe;EMAIL:alex@example.invalid;;").contacts.single().name
        )
    }

    /**
     * Regression: json backup round trip.
     */
    @Test fun jsonBackupRoundTrip() {
        val archive = Archive(contacts = fixtures)
        assertEquals(archive, CardCodec.decode(CardCodec.backup(archive)))
    }

    /**
     * Regression: enriched card does not leak private information.
     */
    @Test fun enrichedCardDoesNotLeakPrivateInformation() {
        assertFalse(
            CardCodec.enriched(fixtures.first().copy(notes = "secret-private-note")).contains("secret-private-note")
        )
    }

    /**
     * Regression: schema version rejected.
     */
    @Test fun schemaVersionRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            CardCodec.decode(CardCodec.backup(Archive(version = 99, contacts = fixtures)))
        }
    }

    /**
     * Regression: oversized input rejected.
     */
    @Test fun oversizedInputRejected() {
        assertThrows(IllegalArgumentException::class.java) { CardCodec.decode("x".repeat(Limits.FILE_BYTES + 1)) }
    }

    /**
     * Regression: invalid id rejected.
     */
    @Test fun invalidIdRejected() {
        assertThrows(IllegalArgumentException::class.java) { Contact(id = "../data", name = "A").validate() }
    }

    /**
     * Regression: unknown format rejected.
     */
    @Test fun unknownFormatRejected() {
        assertThrows(IllegalArgumentException::class.java) { CardCodec.decode("https://example.invalid/do-not-open") }
    }

    /**
     * Regression: import cannot forge verification or consent.
     */
    @Test fun importCannotForgeVerificationOrConsent() {
        val imported = CardCodec.imported(fixtures.first().copy(notes = "private"))
        assertFalse(imported.assistantVisible)
        assertTrue(
            imported.facts.all {
                it.provenance ==
                    Provenance.DECLARED
            }
        )
        assertEquals("", imported.notes)
    }

    /**
     * Regression: duplicate email case insensitive.
     */
    @Test fun duplicateEmailCaseInsensitive() {
        val c = Contact(name = "A", email = "a@example.invalid")
        assertEquals(listOf(c), Duplicates.find(Contact(name = "B", email = "A@example.invalid"), listOf(c)))
    }

    /**
     * Regression: duplicate phone ignores formatting.
     */
    @Test fun duplicatePhoneIgnoresFormatting() {
        val c = Contact(name = "A", phone = "+34 600-123-456")
        assertEquals(listOf(c), Duplicates.find(Contact(name = "B", phone = "+34600123456"), listOf(c)))
    }

    /**
     * Regression: empty identity fields do not create duplicates.
     */
    @Test fun emptyIdentityFieldsDoNotCreateDuplicates() {
        assertTrue(Duplicates.find(Contact(name = "A"), listOf(Contact(name = "B"))).isEmpty())
    }

    /**
     * Regression: merge preserves privacy and private notes.
     */
    @Test fun mergePreservesPrivacyAndPrivateNotes() {
        val old = Contact(name = "A", notes = "private")
        val incoming = Contact(name = "B", email = "a@example.invalid", assistantVisible = true)
        val merged = Duplicates.merge(old, incoming)
        assertEquals(old.id, merged.id)
        assertEquals("private", merged.notes)
        assertFalse(merged.assistantVisible)
        assertEquals(incoming.email, merged.email)
    }

    /**
     * Regression: csv neutralizes formula injection.
     */
    @Test fun csvNeutralizesFormulaInjection() {
        assertTrue(CardCodec.csv(listOf(Contact(name = "=1+1"))).contains("'=1+1"))
    }

    /**
     * Regression: qr budget enforced.
     */
    @Test fun qrBudgetEnforced() {
        val c = Contact(name = "A", description = "x".repeat(1500), sharedFields = setOf("name", "description"))
        assertThrows(IllegalArgumentException::class.java) { CardCodec.qr(c) }
    }
}
