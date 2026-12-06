/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide assistant integration test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.content.Context
import androidx.appfunctions.AppFunctionDeniedException
import androidx.appfunctions.AppFunctionInvalidArgumentException
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.RepositoryProvider
import com.eido.select.data.Settings
import com.eido.select.domain.DemoData
import com.eido.select.integrations.AssistantAvailability
import com.eido.select.integrations.ContactCriteria
import com.eido.select.integrations.EidoAppFunctionService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/** Run only on a disposable emulator: this test owns and clears the demo database. */
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 36)
class AssistantIntegrationTest {
    /**
     * Regression: seven functions respect consent and projection.
     */
    @Test fun sevenFunctionsRespectConsentAndProjection() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val settings = Settings(context)
        val previousDemo = settings.demoMode()
        val previousConsent = settings.consented()
        val providers = RepositoryProvider(context)
        val service = EidoAppFunctionService()
        service.settings = settings
        service.providers = providers
        try {
            settings.setDemo(true)
            settings.setConsent(false)
            providers.demo.clear()
            val first = DemoData.contacts().first().copy(
                notes = "PRIVATE-NEVER-SHARE",
                phone = "PRIVATE-PHONE",
                followUp = 1L
            )
            val second = first.copy(id = java.util.UUID.randomUUID().toString(), name = "Second")
            providers.demo.save(first)
            providers.demo.save(second)
            providers.demo.saveProfile(first)
            try {
                service.searchContacts(ContactCriteria(query = "TIA Portal"))
                fail("Consent required")
            } catch (
                _: AppFunctionDeniedException
            ) { }
            settings.setConsent(true)
            val results = service.searchContacts(ContactCriteria(query = "TIA Portal"))
            assertEquals(2, results.size)
            assertTrue(results.all { it.profile.phone.isEmpty() })
            assertFalse(results.toString().contains("PRIVATE"))
            assertEquals(2, service.findBestContact(ContactCriteria(query = "TIA Portal")).size)
            assertEquals(first.name, service.getContactProfile(first.id).name)
            assertEquals(
                2,
                service.compareContacts(listOf(first.id, second.id), ContactCriteria(query = "TIA Portal")).size
            )
            assertEquals(2, service.findBusinessPartners(ContactCriteria(query = "modernization")).size)
            assertEquals(2, service.getFollowUpContacts().size)
            assertEquals(first.name, service.getMyProfessionalCard().name)
            try {
                service.getFollowUpContacts(100)
                fail("Bound required")
            } catch (
                _: AppFunctionInvalidArgumentException
            ) { }
            settings.setConsent(false)
            try {
                service.getContactProfile(first.id)
                fail("Revocation required")
            } catch (
                _: AppFunctionDeniedException
            ) { }
        } finally {
            if (InstrumentationRegistry.getArguments().getString("keepDemoFixture") == "true") {
                settings.setDemo(true)
                settings.setConsent(true)
                AssistantAvailability.sync(context, true)
            } else {
                providers.demo.clear()
                settings.setDemo(previousDemo)
                settings.setConsent(previousConsent)
            }
        }
    }
}
