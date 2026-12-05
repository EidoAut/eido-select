/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide product integration test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.eido.select.data.ContactRow
import com.eido.select.data.EidoDatabase
import com.eido.select.data.LocalRepository
import com.eido.select.domain.BackupCipher
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.CardCodec
import com.eido.select.domain.CardTemplate
import com.eido.select.domain.Contact
import com.eido.select.domain.MediaLimits
import com.eido.select.integrations.CardImages
import com.eido.select.integrations.CardRenderer
import com.eido.select.media.LocalImages
import java.io.ByteArrayOutputStream
import java.util.Base64
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Regression scenarios for product integration using explicitly controlled test inputs.
 */
@RunWith(AndroidJUnit4::class)
class ProductIntegrationTest {
    private val context get() = ApplicationProvider.getApplicationContext<android.content.Context>()

    /**
     * Creates deterministic bitmap bytes for image import/export tests without using personal photos.
     */
    private fun image(): ByteArray {
        val bitmap = Bitmap.createBitmap(800, 400, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.rgb(80, 140, 110))
        return try {
            ByteArrayOutputStream().use {
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                it.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }
    }

    /**
     * Regression: sanitized images and unified card export.
     */
    @Test fun sanitizedImagesAndUnifiedCardExport() {
        val media = LocalImages.sanitize(image(), true)
        val decoded = LocalImages.bitmap(media)!!
        assertEquals(decoded.width, decoded.height)
        assertTrue(decoded.width <= MediaLimits.AVATAR_EDGE)
        decoded.recycle()
        assertTrue(Base64.getDecoder().decode(media).size <= MediaLimits.ENCODED_BYTES)
        for (template in CardTemplate.entries) {
            val contact =
                Contact(
                    name = "Alexandra Long Professional Name With International Characters Müller",
                    role = "Industrial automation and commissioning specialist",
                    company = "Example Engineering and Industrial Systems",
                    appearance = CardAppearance(template = template, photo = media, logo = media),
                    sharedFields = setOf("name", "role", "company", "photo", "logo")
                )
            val rendered = CardRenderer.render(context, contact)
            val png = CardImages.png(context, contact)
            val exported = BitmapFactory.decodeByteArray(png, 0, png.size)
            assertTrue(rendered.sameAs(exported))
            rendered.recycle()
            exported.recycle()
            val restored = CardCodec.decode(CardCodec.vcard(contact)).contacts.single()
            assertEquals(media, restored.appearance.photo)
        }
    }

    /**
     * Regression: gallery qr and private image projection.
     */
    @Test fun galleryQrAndPrivateImageProjection() {
        val contact =
            Contact(name = "QR International Müller", phone = "+34644585609", sharedFields = setOf("name", "phone"))
        val decoded = CardCodec.decode(LocalImages.qr(CardImages.qrPng(contact))).contacts.single()
        assertEquals(contact.name, decoded.name)
        assertEquals(contact.phone, decoded.phone)
        assertThrows(Exception::class.java) { LocalImages.qr(image()) }
    }

    /**
     * Regression: old payload and rich profile persist without schema destruction.
     */
    @Test fun oldPayloadAndRichProfilePersistWithoutSchemaDestruction() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, EidoDatabase::class.java).build()
        try {
            val oldId = java.util.UUID.randomUUID().toString()
            db.dao().upsert(ContactRow(oldId, "Existing", "", "{\"id\":\"$oldId\",\"name\":\"Existing\"}"))
            val repo = LocalRepository(db)
            val original = repo.contact(oldId)!!
            assertEquals(CardAppearance(), original.appearance)
            val updated = original.copy(
                appearance = CardAppearance(photo = LocalImages.sanitize(image(), true)),
                phones = listOf("+442079460018")
            )
            repo.save(updated)
            repo.saveProfile(updated)
            assertEquals(updated, repo.contact(oldId))
            assertEquals(updated, repo.profile())
            val restored = CardCodec.decode(
                BackupCipher.decrypt(
                    BackupCipher.encrypt(
                        CardCodec.backup(repo.backup()).toByteArray(),
                        "example password".toCharArray()
                    ),
                    "example password".toCharArray()
                ).toString(Charsets.UTF_8)
            )
            assertEquals(updated, restored.profile)
        } finally {
            db.close()
        }
    }

    /**
     * Regression: logo alpha and aspect are preserved.
     */
    @Test fun logoAlphaAndAspectArePreserved() {
        val bitmap = Bitmap.createBitmap(800, 200, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.TRANSPARENT)
        bitmap.setPixel(400, 100, Color.GREEN)
        val bytes = ByteArrayOutputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
            it.toByteArray()
        }
        bitmap.recycle()
        val encoded = LocalImages.sanitize(bytes, false, preserveAlpha = true)
        val decoded = LocalImages.bitmap(encoded)!!
        assertEquals(4, decoded.width / decoded.height)
        assertEquals(0, Color.alpha(decoded.getPixel(0, 0)))
        assertTrue(Base64.getDecoder().decode(encoded).size <= MediaLimits.ENCODED_BYTES)
        decoded.recycle()
    }

    /**
     * Regression: ambiguous batch import does not partially write.
     */
    @Test fun ambiguousBatchImportDoesNotPartiallyWrite() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, EidoDatabase::class.java).build()
        try {
            val repo = LocalRepository(db)
            repo.save(Contact(name = "First", email = "same@example.test"))
            repo.save(Contact(name = "Second", email = "same@example.test"))
            val before = repo.contacts()
            try {
                repo.importContacts(
                    listOf(Contact(name = "Would be new"), Contact(name = "Ambiguous", email = "same@example.test")),
                    true
                )
                fail("Ambiguous batch must fail")
            } catch (_: IllegalArgumentException) { }
            assertEquals(before, repo.contacts())
        } finally {
            db.close()
        }
    }

    /**
     * Regression: sanitization applies orientation and removes location metadata.
     */
    @Test fun sanitizationAppliesOrientationAndRemovesLocationMetadata() {
        val file = java.io.File.createTempFile("eido-metadata-", ".jpg", context.cacheDir)
        try {
            val source = Bitmap.createBitmap(800, 400, Bitmap.Config.ARGB_8888)
            source.eraseColor(Color.GREEN)
            file.outputStream().use { source.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            source.recycle()
            android.media.ExifInterface(file.path).apply {
                setAttribute(
                    android.media.ExifInterface.TAG_ORIENTATION,
                    android.media.ExifInterface.ORIENTATION_ROTATE_90.toString()
                )
                setAttribute(android.media.ExifInterface.TAG_GPS_LATITUDE, "40/1,25/1,0/1")
                setAttribute(android.media.ExifInterface.TAG_GPS_LATITUDE_REF, "N")
                saveAttributes()
            }
            val clean = Base64.getDecoder().decode(LocalImages.sanitize(file.readBytes(), false))
            val metadata = android.media.ExifInterface(java.io.ByteArrayInputStream(clean))
            assertNull(metadata.getAttribute(android.media.ExifInterface.TAG_GPS_LATITUDE))
            val decoded = LocalImages.decode(clean)
            assertEquals(400, decoded.width)
            assertEquals(800, decoded.height)
            decoded.recycle()
        } finally {
            file.delete()
        }
    }
}
