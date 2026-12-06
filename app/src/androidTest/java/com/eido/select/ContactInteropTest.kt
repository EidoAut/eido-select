/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide contact interop test for EIDO Select.
 * Responsibility: Verify Android behavior using isolated synthetic fixtures and explicit test prerequisites.
 */

package com.eido.select

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract as C
import androidx.test.platform.app.InstrumentationRegistry
import com.eido.select.integrations.AndroidContacts
import com.eido.select.integrations.IncomingFiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Synthetic provider fixture on a disposable emulator; deleted in finally. */
class ContactInteropTest {
    /**
     * Regression: selected address book contact and number lookup.
     */
    @Test fun selectedAddressBookContactAndNumberLookup() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val resolver = instrumentation.targetContext.contentResolver
        instrumentation.uiAutomation.adoptShellPermissionIdentity(
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS
        )
        var raw: Uri? = null
        try {
            raw =
                resolver.insert(
                    C.RawContacts.CONTENT_URI,
                    ContentValues().apply {
                        putNull(C.RawContacts.ACCOUNT_TYPE)
                        putNull(C.RawContacts.ACCOUNT_NAME)
                    }
                )!!
            val rawId = ContentUris.parseId(raw)

            /**
             * Inserts one synthetic Android contact data row; the surrounding fixture owns provider
             * cleanup.
             */
            fun row(type: String, value: String, fourth: String? = null) {
                resolver.insert(
                    C.Data.CONTENT_URI,
                    ContentValues().apply {
                        put(C.Data.RAW_CONTACT_ID, rawId)
                        put(C.Data.MIMETYPE, type)
                        put(C.Data.DATA1, value)
                        if (fourth != null) put(C.Data.DATA4, fourth)
                    }
                )
            }
            row(C.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE, "EIDO Synthetic Interop")
            row(C.CommonDataKinds.Organization.CONTENT_ITEM_TYPE, "Synthetic Company", "PLC Programmer")
            row(C.CommonDataKinds.Phone.CONTENT_ITEM_TYPE, "+442079460018")
            row(C.CommonDataKinds.Email.CONTENT_ITEM_TYPE, "synthetic@example.test")
            row(C.CommonDataKinds.Email.CONTENT_ITEM_TYPE, "second@example.test")
            row(C.CommonDataKinds.Website.CONTENT_ITEM_TYPE, "https://example.test")
            val id = resolver.query(raw, arrayOf(C.RawContacts.CONTACT_ID), null, null, null)!!.use {
                assertTrue(it.moveToFirst())
                it.getLong(0)
            }
            val contact = AndroidContacts.selected(
                instrumentation.targetContext,
                ContentUris.withAppendedId(C.Contacts.CONTENT_URI, id)
            )!!
            assertEquals("EIDO Synthetic Interop", contact.name)
            assertEquals("PLC Programmer", contact.role)
            assertEquals("Synthetic Company", contact.company)
            assertEquals(
                setOf("synthetic@example.test", "second@example.test"),
                (contact.emails + contact.email).toSet()
            )
            assertEquals("https://example.test", contact.links.single().url)
            assertFalse(contact.assistantVisible)
            assertTrue(
                AndroidContacts.number(instrumentation.targetContext, "+442079460018").any {
                    it.name ==
                        contact.name
                }
            )
        } finally {
            raw?.let { resolver.delete(it, null, null) }
            instrumentation.uiAutomation.dropShellPermissionIdentity()
        }
    }

    /**
     * Regression: incoming files accept only user content uris.
     */
    @Test fun incomingFilesAcceptOnlyUserContentUris() {
        try {
            IncomingFiles.consumed(IncomingFiles.pending.value)
            IncomingFiles.accept(Intent(Intent.ACTION_VIEW, Uri.parse("https://example.test/card.vcf")))
            assertNull(IncomingFiles.pending.value)
            val uri = Uri.parse("content://synthetic.provider/card.vcf")
            IncomingFiles.accept(Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uri).setType("text/vcard"))
            assertEquals(uri, IncomingFiles.pending.value)
        } finally {
            IncomingFiles.consumed(IncomingFiles.pending.value)
        }
    }
}
