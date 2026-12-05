/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide backup records for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.util.UUID
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Limits apply before allocation or database mutation; they do not depend on untrusted archive fields. */
object BackupLimits {
    const val RECORD_BYTES = 2 * 1024 * 1024
    const val ARCHIVE_BYTES = 2L * 1024 * 1024 * 1024
    const val INTERACTIONS = Limits.CONTACTS * 10
    const val RECORDS = Limits.CONTACTS + INTERACTIONS + 1
    const val ID_PAGE = 128
    const val PASSWORD_MIN = 10
    const val PASSWORD_MAX = 256
    const val INTERACTION_KIND_CHARS = 100
}

/** Authenticated expected counts. A successful restore must match every declared count exactly. */
@Serializable
data class BackupManifest(val contacts: Int, val interactions: Int, val hasProfile: Boolean) {
    val records: Int get() = contacts + interactions + if (hasProfile) 1 else 0

    /** Rejects oversized or negative manifests before a record is accepted. */
    fun validate(): BackupManifest {
        require(contacts in 0..Limits.CONTACTS && interactions in 0..BackupLimits.INTERACTIONS)
        return this
    }
}

/** Versioned record types contain user-owned data only; no models, vectors or platform secrets. */
@Serializable
sealed interface BackupRecord {
    /**
     * Serialized owner-card record in a staged authenticated backup stream.
     */
    @Serializable
    @SerialName("profile")
    data class Profile(val value: Contact) : BackupRecord

    /**
     * Serialized network-contact record in a staged authenticated backup stream.
     */
    @Serializable
    @SerialName("contact")
    data class Person(val value: Contact) : BackupRecord

    /**
     * Serialized private interaction record whose referenced contact must exist during staging.
     */
    @Serializable
    @SerialName("interaction")
    data class Event(val value: Interaction) : BackupRecord
}

/**
 * Completed and total record counts for real backup progress; counts are not byte or time estimates.
 */
data class BackupProgress(val completed: Int, val total: Int)

/** Enforces canonical record order and counts independently of the persistence adapter. */
internal class BackupRecordTracker(private val manifest: BackupManifest) {
    private var profiles = 0
    private var contacts = 0
    private var interactions = 0
    val progress: BackupProgress get() = BackupProgress(profiles + contacts + interactions, manifest.records)

    /** Validates each bounded record before handing it to a staging writer. */
    fun accept(record: BackupRecord) {
        when (record) {
            is BackupRecord.Profile -> {
                require(manifest.hasProfile && progress.completed == 0)
                record.value.validate()
                profiles++
            }

            is BackupRecord.Person -> {
                require(profiles == expectedProfiles() && interactions == 0 && contacts < manifest.contacts)
                record.value.validate()
                contacts++
            }

            is BackupRecord.Event -> {
                require(profiles == expectedProfiles() && contacts == manifest.contacts)
                require(interactions < manifest.interactions)
                validateInteraction(record.value)
                interactions++
            }
        }
    }

    /** A final authentication tag alone does not excuse a missing or duplicated record category. */
    fun complete() {
        require(
            profiles == expectedProfiles() && contacts == manifest.contacts && interactions == manifest.interactions
        )
    }

    /**
     * Returns the expected owner-card record count from the authenticated manifest.
     */

    private fun expectedProfiles(): Int = if (manifest.hasProfile) 1 else 0
}

/** Storage-independent interaction validation used by both archive versions. */
fun validateInteraction(value: Interaction) {
    UUID.fromString(value.id)
    UUID.fromString(value.contactId)
    require(value.summary.length <= Limits.TEXT && value.kind.length <= BackupLimits.INTERACTION_KIND_CHARS)
    require('\u0000' !in value.summary && '\u0000' !in value.kind)
}
