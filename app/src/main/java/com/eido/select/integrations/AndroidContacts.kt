/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide android contacts for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.integrations

import android.content.Context
import android.net.Uri
import android.provider.ContactsContract as C
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.Contact
import com.eido.select.domain.Limits
import com.eido.select.domain.MediaLimits
import com.eido.select.domain.ProfessionalLink
import com.eido.select.media.LocalImages
import com.eido.select.media.readBoundedBytes

/** Queries only the selected contact or explicitly entered number; never enumerates the address book. */
object AndroidContacts {

    /**
     * Reads a user-selected address-book URI and returns an unsaved contact draft.
     */
    fun selected(context: Context, uri: Uri): Contact? {
        require(uri.scheme == "content" && uri.authority == C.AUTHORITY)
        val id =
            context.contentResolver.query(uri, arrayOf(C.Contacts._ID), null, null, null)?.use {
                if (it.moveToFirst()) it.getLong(0) else null
            }
                ?: return null
        return byId(context, id)
    }

    /**
     * Looks up explicit phone input in the authorized address book without importing automatically.
     */
    fun number(context: Context, number: String): List<Contact> {
        require(number.length <= 100)
        val uri = Uri.withAppendedPath(C.PhoneLookup.CONTENT_FILTER_URI, Uri.encode(number))
        val ids = context.contentResolver.query(uri, arrayOf(C.PhoneLookup._ID), null, null, null)?.use { cursor ->
            buildList { while (cursor.moveToNext() && size < MediaLimits.CHANNELS) add(cursor.getLong(0)) }
        }.orEmpty()
        return ids.distinct().mapNotNull { byId(context, it) }
    }

    /**
     * Maps bounded address-book fields into a draft without persisting or granting assistant access.
     */
    private fun byId(context: Context, id: Long): Contact? {
        var name = ""
        var company = ""
        var role = ""
        var photo = ""
        val phones = mutableListOf<String>()
        val emails = mutableListOf<String>()
        val links = mutableListOf<ProfessionalLink>()
        val columns = arrayOf(C.Data.MIMETYPE, C.Data.DATA1, C.Data.DATA4)
        context.contentResolver.query(
            C.Data.CONTENT_URI,
            columns,
            "${C.Data.CONTACT_ID} = ?",
            arrayOf(id.toString()),
            null
        )?.use { cursor ->
            var count = 0
            while (cursor.moveToNext()) {
                require(++count <= Limits.FACTS)
                val value = cursor.getString(1).orEmpty()
                when (cursor.getString(0)) {
                    C.CommonDataKinds.StructuredName.CONTENT_ITEM_TYPE -> name = value

                    C.CommonDataKinds.Organization.CONTENT_ITEM_TYPE -> {
                        company = value
                        role =
                            cursor.getString(2).orEmpty()
                    }

                    C.CommonDataKinds.Phone.CONTENT_ITEM_TYPE -> if (value.isNotBlank()) phones += value

                    C.CommonDataKinds.Email.CONTENT_ITEM_TYPE -> if (value.isNotBlank()) emails += value

                    C.CommonDataKinds.Website.CONTENT_ITEM_TYPE -> if (value.startsWith("https://") ||
                        value.startsWith("http://")
                    ) {
                        links += ProfessionalLink("", value)
                    }
                }
            }
        }
        val uri = Uri.withAppendedPath(C.Contacts.CONTENT_URI, id.toString())
        C.Contacts.openContactPhotoInputStream(context.contentResolver, uri, true)?.use { stream ->
            val bytes = stream.readBoundedBytes(MediaLimits.INPUT_BYTES)
            require(bytes.size <= MediaLimits.INPUT_BYTES)
            photo = LocalImages.sanitize(bytes, true)
        }
        if (name.isBlank()) return null
        return Contact(
            name = name, role = role, company = company, phone = phones.firstOrNull().orEmpty(),
            phones = phones.drop(
                1
            ).distinct(),
            email = emails.firstOrNull().orEmpty(), emails = emails.drop(1).distinct(),
            links = links.distinctBy {
                it.url
            },
            appearance = CardAppearance(photo = photo), source = "android"
        ).validate()
    }
}
