/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide demo profiles for EIDO Select.
 * Responsibility: Manage app-private persistence and distinguish real records from synthetic demo data.
 */

package com.eido.select.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.eido.select.R
import com.eido.select.domain.CardAppearance
import com.eido.select.domain.Contact
import com.eido.select.domain.Fact
import com.eido.select.domain.Field
import com.eido.select.domain.ManagedContactRepository
import com.eido.select.domain.MediaLimits
import com.eido.select.domain.ProfessionalLink
import com.eido.select.media.LocalImages
import com.eido.select.media.readBoundedBytes
import java.util.UUID
import kotlinx.coroutines.flow.first

/** Bundled fictional identities; called on the repository IO dispatcher only. */
class DemoProfiles(private val context: Context) {
    private val ready = booleanPreferencesKey("curated_demo_v1")
    private val resetting = booleanPreferencesKey("curated_demo_resetting")

    /**
     * Applies the synthetic fixture version only to the explicitly supplied demo store.
     */

    suspend fun ensure(repository: ManagedContactRepository, seedIfEmpty: Boolean) {
        val existing = repository.contacts()
        val status = context.settingsStore.data.first()
        if (status[resetting] != true && !needsSeed(status[ready] == true, existing.isEmpty(), seedIfEmpty)) return
        // Decode and validate both portraits before changing the isolated demo store.
        val fresh = contacts()
        context.settingsStore.edit { it[resetting] = true }
        existing.forEach { repository.delete(it.id) }
        fresh.forEach { repository.save(it) }
        context.settingsStore.edit {
            it[ready] = true
            it.remove(resetting)
        }
    }

    /**
     * Checks whether the isolated fixture version requires reseeding.
     */

    private fun needsSeed(initialized: Boolean, empty: Boolean, explicit: Boolean): Boolean {
        if (initialized) return explicit && empty
        return explicit || !empty
    }

    /**
     * Builds the two curated fictional profiles with local bundled portraits.
     */

    fun contacts(): List<Contact> = listOf(
        profile("lucia", R.array.demo_lucia, "lucia.png"),
        profile("daniel", R.array.demo_daniel, "daniel.png")
    )

    /**
     * Localized fields used to construct the isolated synthetic demonstration profiles.
     */
    private enum class Part {
        NAME,
        ROLE,
        COMPANY,
        ABOUT,
        CITY,
        COUNTRY,
        SKILL,
        SECOND_SKILL,
        SERVICE,
        INDUSTRY,
        LANGUAGE,
        SECOND_LANGUAGE
    }

    /**
     * Builds one fictional professional identity for the demonstration fixture.
     */

    private fun profile(key: String, resource: Int, photo: String): Contact {
        val values = context.resources.getStringArray(resource)

        /**
         * Reads a localized demo label from application resources.
         */
        fun value(part: Part) = values[part.ordinal]
        val image = context.assets.open("demo/$photo").use { it.readBoundedBytes(MediaLimits.INPUT_BYTES) }
        return Contact(
            id = UUID.nameUUIDFromBytes("eido-curated-$key".toByteArray(Charsets.UTF_8)).toString(),
            name = value(Part.NAME), role = value(Part.ROLE), company = value(Part.COMPANY),
            description = value(Part.ABOUT), email = "$key@example.com",
            website = "https://example.com/", linkedIn = "https://www.linkedin.com/",
            links = listOf(ProfessionalLink("GitHub", "https://github.com/")),
            appearance = CardAppearance(photo = LocalImages.sanitize(image, true)),
            facts = listOf(
                Fact(Field.CITY, value(Part.CITY)),
                Fact(Field.COUNTRY, value(Part.COUNTRY)),
                Fact(Field.SKILL, value(Part.SKILL)),
                Fact(Field.SKILL, value(Part.SECOND_SKILL)),
                Fact(Field.SERVICE, value(Part.SERVICE)),
                Fact(Field.INDUSTRY, value(Part.INDUSTRY)),
                Fact(Field.LANGUAGE, value(Part.LANGUAGE)),
                Fact(Field.LANGUAGE, value(Part.SECOND_LANGUAGE))
            ),
            source = "curated-demo", assistantVisible = true,
            sharedFields = setOf(
                "name", "role", "company", "SKILL", "SERVICE", "INDUSTRY", "CITY", "COUNTRY", "LANGUAGE"
            )
        ).validate()
    }
}
