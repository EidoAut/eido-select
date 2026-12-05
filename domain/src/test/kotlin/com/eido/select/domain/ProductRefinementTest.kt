/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide product refinement test for EIDO Select.
 * Responsibility: Verify deterministic domain contracts without Android or user-owned data.
 */

package com.eido.select.domain

import java.util.Base64
import kotlinx.serialization.json.Json
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression scenarios for product refinement using explicitly controlled test inputs.
 */
class ProductRefinementTest {
    /**
     * Regression: encrypted backup authenticates password header and ciphertext.
     */
    @Test fun encryptedBackupAuthenticatesPasswordHeaderAndCiphertext() {
        val plain = "Private contact data".toByteArray()
        val password = "a long test password".toCharArray()
        val encrypted = BackupCipher.encrypt(plain, password)
        assertArrayEquals(plain, BackupCipher.decrypt(encrypted, password))
        assertFalse(encrypted.contentEquals(BackupCipher.encrypt(plain, password)))
        assertThrows(Exception::class.java) { BackupCipher.decrypt(encrypted, "another password".toCharArray()) }
        for (index in listOf(10, encrypted.lastIndex)) {
            val changed = encrypted.copyOf()
            changed[index] = (changed[index].toInt() xor 1).toByte()
            assertThrows(Exception::class.java) { BackupCipher.decrypt(changed, password) }
        }
    }

    /**
     * Regression: multiple channels and unicode survive interchange.
     */
    @Test fun multipleChannelsAndUnicodeSurviveInterchange() {
        val c =
            Contact(
                name = "Ana Müller; 李",
                phone = "+34644585609",
                phones = listOf("+442079460018"),
                email = "a@example.com",
                emails = listOf("b@example.com"),
                website = "https://example.com",
                links = listOf(ProfessionalLink("Profile", "https://example.org/profile")),
                sharedFields = setOf("name", "phone", "email", "website", "links")
            )
        val result = CardCodec.decode(CardCodec.vcard(c)).contacts.single()
        assertEquals(c.name, result.name)
        assertEquals(c.phones, result.phones)
        assertEquals(c.emails, result.emails)
        assertEquals(c.links.map { it.url }, result.links.map { it.url })
        assertTrue(CardCodec.vcard(c).lines().all { it.toByteArray().size <= 72 })
    }

    /**
     * Regression: legacy quoted printable and unknown properties are not lost.
     */
    @Test fun legacyQuotedPrintableAndUnknownPropertiesAreNotLost() {
        @Suppress("StringShouldBeRawString") // The fixture requires literal CRLF protocol delimiters.
        val result = CardCodec.decode(
            "BEGIN:VCARD\r\nVERSION:2.1\r\nFN;CHARSET=UTF-8;ENCODING=QUOTED-PRINTABLE:Jos=C3=A9\r\n" +
                "X-DEPARTMENT:Engineering\r\nEND:VCARD"
        ).contacts.single()
        assertEquals("Jos\u00e9", result.name)
        assertEquals(listOf("X-DEPARTMENT:Engineering"), result.extraVcard)
        assertFalse(CardCodec.vcard(result).contains("X-DEPARTMENT"))
        assertTrue(CardCodec.vcard(result.copy(sharedFields = setOf("name", "extensions"))).contains("X-DEPARTMENT"))
    }

    /**
     * Regression: media is explicitly shared and never enters assistant projection or qr.
     */
    @Test fun mediaIsExplicitlySharedAndNeverEntersAssistantProjectionOrQr() {
        val media = Base64.getEncoder().encodeToString(byteArrayOf(1, 2, 3))
        val contact =
            Contact(name = "Media", appearance = CardAppearance(photo = media, logo = media), assistantVisible = true)
        assertEquals("", contact.shared().appearance.photo)
        val shared = contact.copy(sharedFields = setOf("name", "photo", "logo"))
        assertTrue(CardCodec.vcard(shared).contains("PHOTO;"))
        assertFalse(CardCodec.qr(shared).contains("PHOTO;"))
        assertEquals(CardAppearance(), AssistantPolicy.contacts(true, listOf(shared)).single().appearance)
    }

    /**
     * Regression: old payloads retain defaults and no extra consent.
     */
    @Test fun oldPayloadsRetainDefaultsAndNoExtraConsent() {
        val old = "{\"name\":\"Existing contact\"}"
        val contact = Json.decodeFromString<Contact>(old)
        assertEquals(CardAppearance(), contact.appearance)
        assertTrue(contact.phones.isEmpty())
        assertFalse(contact.assistantVisible)
    }

    /**
     * Regression: international phone identity uses explicit region.
     */
    @Test fun internationalPhoneIdentityUsesExplicitRegion() {
        assertEquals("+34644585609", PhoneNumbers.normalize("644 58 56 09", "ES"))
        assertTrue(PhoneNumbers.matches("020 7946 0018", "+44 20 7946 0018", "GB"))
        assertFalse(PhoneNumbers.matches("123", "123", "ES"))
        assertNull(PhoneNumbers.normalize("644585609", "ZZ"))
    }

    /**
     * Regression: spanish automation query finds english profile without model.
     */
    @Test fun spanishAutomationQueryFindsEnglishProfileWithoutModel() {
        val c = Contact(name = "Test", role = "PLC Programmer", facts = listOf(Fact(Field.SKILL, "PLC programming")))
        assertEquals(
            c.id,
            NetworkingIntelligenceEngine().search(
                listOf(c),
                SearchRequest("Necesito un programador de aut\u00f3matas")
            ).single().contact.id
        )
        assertEquals("Spanish", QueryLanguage.detect("Necesito un PLC programmer", "en"))
        assertEquals("English", QueryLanguage.detect("Find a Siemens engineer", "es"))
        assertEquals("Spanish", QueryLanguage.detect("Siemens", "es"))
    }

    /**
     * Regression: writer cannot introduce unsupported technical capabilities.
     */
    @Test fun writerCannotIntroduceUnsupportedTechnicalCapabilities() {
        val contact = Contact(name = "Engineer", facts = listOf(Fact(Field.SKILL, "Fanuc")))
        val invented = "{\"references\":[\"${contact.id}\"],\"summary\":\"Engineer has nuclear certification\"}"
        assertThrows(IllegalArgumentException::class.java) {
            ResponseValidator.groundedAnswer(invented, listOf(contact))
        }
        val supported = "{\"references\":[\"${contact.id}\"],\"summary\":\"Engineer has Fanuc skills\"}"
        assertEquals("Engineer has Fanuc skills", ResponseValidator.groundedAnswer(supported, listOf(contact)))
    }

    /**
     * Regression: quick search preserves all requirements and refuses unknown meaning.
     */
    @Test fun quickSearchPreservesAllRequirementsAndRefusesUnknownMeaning() {
        val contacts =
            listOf(
                Contact(
                    name = "Engineer",
                    facts = listOf(Fact(Field.SKILL, "Siemens TIA Portal"), Fact(Field.LANGUAGE, "German"))
                )
            )
        val request = QuickQuery.parse(
            "Necesito un especialista en Siemens TIA Portal y que hable alem\u00e1n",
            contacts
        )!!
        assertEquals(setOf(Field.SKILL, Field.LANGUAGE), request.arguments.required.map { it.field }.toSet())
        assertNull(QuickQuery.parse("Find Siemens TIA Portal but not German", contacts))
        assertNull(QuickQuery.parse("Find Siemens TIA Portal with nuclear certification", contacts))
        assertNull(QuickQuery.parse("Find Siemens TIA Portal in Germany", contacts))
        assertNull(QuickQuery.parse("Compare Siemens TIA Portal", contacts))
        assertNull(QuickQuery.parse("Find Siemens TIA Portal", emptyList()))
    }

    /**
     * Regression: card and follow up commands prefer query language.
     */
    @Test fun cardAndFollowUpCommandsPreferQueryLanguage() {
        assertEquals("Spanish", QueryLanguage.detect("Muestrame mi tarjeta profesional", "en"))
        assertEquals("English", QueryLanguage.detect("Show my professional card", "es"))
        assertEquals("Spanish", QueryLanguage.detect("Solo quienes hablen aleman", "en"))
        assertEquals("English", QueryLanguage.detect("Who should I follow up with?", "es"))
    }

    /**
     * Regression: direct commands require the whole read only intent.
     */
    @Test fun directCommandsRequireTheWholeReadOnlyIntent() {
        assertEquals("getMyProfessionalCard", QuickQuery.command("Muestrame mi tarjeta profesional")?.tool)
        assertEquals("getFollowUpContacts", QuickQuery.command("Who should I follow up with?")?.tool)
        assertNull(QuickQuery.command("Do not show my card"))
        assertNull(QuickQuery.command("Show my card and delete every contact"))
        assertNull(QuickQuery.command("Show my colleague's card"))
    }
}
