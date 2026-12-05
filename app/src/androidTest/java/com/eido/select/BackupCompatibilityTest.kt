/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup compatibility test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.net.Uri
import android.os.Build
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.data.RepositoryProvider
import com.eido.select.domain.Archive
import com.eido.select.domain.BackupCipher
import com.eido.select.domain.BackupRecord
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Contact
import com.eido.select.integrations.BackupService
import com.eido.select.media.LocalImages
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Exercises the actual legacy import adapter on disposable emulators; never commits to a user store. */
class BackupCompatibilityTest {
    /**
     * Regression: legacy plain and encrypted archives prepare without replacing data.
     */
    @Test fun legacyPlainAndEncryptedArchivesPrepareWithoutReplacingData() = runBlocking {
        assumeTrue(Build.FINGERPRINT.contains("generic") || Build.MODEL.contains("sdk"))
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val service = BackupService(context, RepositoryProvider(context))
        val image = InstrumentationRegistry.getInstrumentation().context.assets.open("synthetic-engineer.png").use {
            LocalImages.sanitize(it.readBytes(), true)
        }
        val contact = Contact(
            name = "Legacy synthetic",
            notes = "Preserve private fixture",
            appearance = CardAppearance(photo = image, logo = image, backdrop = image)
        )
        val plain = CardCodec.backup(Archive(contacts = listOf(contact))).toByteArray()
        val password = "synthetic-password".toCharArray()
        for (bytes in listOf(plain, BackupCipher.encrypt(plain, password))) {
            val file = context.cacheDir.resolve("legacy-${UUID.randomUUID()}.eidobak")
            try {
                file.writeBytes(bytes)
                val prepared = service.prepare(Uri.fromFile(file), password) {}
                try {
                    assertEquals(1, prepared.manifest.contacts)
                    val records = mutableListOf<BackupRecord>()
                    prepared.store.records { records.add(it) }
                    assertEquals(listOf(BackupRecord.Person(contact)), records)
                } finally {
                    prepared.close()
                }
            } finally {
                file.delete()
            }
        }
        password.fill('\u0000')
    }
}
