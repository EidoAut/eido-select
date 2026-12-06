/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card text parser test for EIDO Select.
 * Responsibility: Verify deterministic domain contracts without Android or user-owned data.
 */

package com.eido.select.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression scenarios for card text parser using explicitly controlled test inputs.
 */
class CardTextParserTest {
    /**
     * Regression: literal channels and labelled identity become an unshared draft.
     */
    @Test fun literalChannelsAndLabelledIdentityBecomeAnUnsharedDraft() {
        val text = listOf(
            "Nombre: Lucía Romero",
            "Cargo: Ingeniera industrial",
            "Empresa: Nexo Industrial SL",
            "lucia@example.com",
            "+34 612 345 678",
            "www.example.com",
            "linkedin.com/in/lucia-example"
        ).joinToString("\n")
        val draft = CardTextParser.parse(text)
        assertEquals("Lucía Romero", draft.contact.name)
        assertEquals("Ingeniera industrial", draft.contact.role)
        assertEquals("Nexo Industrial SL", draft.contact.company)
        assertEquals("lucia@example.com", draft.contact.email)
        assertEquals("+34612345678", draft.contact.phone)
        assertEquals("https://www.example.com", draft.contact.website)
        assertEquals("https://linkedin.com/in/lucia-example", draft.contact.linkedIn)
        assertTrue(draft.contact.sharedFields.isEmpty())
        assertFalse(draft.contact.assistantVisible)
        assertEquals(text, draft.recognizedText)
    }

    /**
     * Regression: missing fields stay empty and national numbers do not gain acountry.
     */
    @Test fun missingFieldsStayEmptyAndNationalNumbersDoNotGainACountry() {
        val contact = CardTextParser.parse("alex@example.com\n612 345 678").contact
        assertEquals("", contact.name)
        assertEquals("", contact.company)
        assertEquals("", contact.role)
        assertEquals("612 345 678", contact.phone)
        assertEquals("", contact.website)
    }

    /**
     * Regression: urls and email digits do not become phone numbers.
     */
    @Test fun urlsAndEmailDigitsDoNotBecomePhoneNumbers() {
        val contact = CardTextParser.parse("alex123456789@example.com\nhttps://example.com/123456789").contact
        assertEquals("", contact.phone)
        assertEquals("https://example.com/123456789", contact.website)
    }

    /**
     * Regression: duplicate channels are collapsed without inventing identity.
     */
    @Test fun duplicateChannelsAreCollapsedWithoutInventingIdentity() {
        val lines = listOf("a@example.com", "a@example.com", "b@example.com", "www.example.com")
        val contact = CardTextParser.parse(lines.joinToString("\n")).contact
        assertEquals("a@example.com", contact.email)
        assertEquals(listOf("b@example.com"), contact.emails)
        assertEquals("", contact.name)
    }

    /**
     * Regression: oversized recognition is rejected.
     */
    @Test(expected = IllegalArgumentException::class)
    fun oversizedRecognitionIsRejected() {
        CardTextParser.parse("x".repeat(CardTextLimits.CHARACTERS + 1))
    }
}
