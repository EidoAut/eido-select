/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * SPDX-License-Identifier: MIT
 * Purpose: Retain recoverable editor drafts outside Android saved-state bundles.
 * Responsibility: Serialize bounded draft checkpoints on IO and erase explicitly finished drafts.
 */
package com.eido.select.ui

import android.app.Application
import android.util.AtomicFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.eido.select.domain.Contact
import com.eido.select.domain.Field
import com.eido.select.domain.Limits
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Includes raw date/fact input so incomplete edits survive recreation too. */
@Serializable
data class EditorDraft(
    val original: Contact,
    val contact: Contact,
    val date: String,
    val facts: Map<Field, String>
)

/** Keeps images out of Bundles; checkpoints are app-private, excluded from backup and never shared. */
class EditorDraftViewModel(application: Application) : AndroidViewModel(application) {
    private val mutable = MutableStateFlow<EditorDraft?>(null)
    val state = mutable.asStateFlow()
    private val failures = MutableStateFlow(false)
    val failed = failures.asStateFlow()
    private val root = application.noBackupFilesDir.resolve("editor-drafts")
    private val writes = Channel<Unit>(Channel.CONFLATED)
    private val pending = mutableMapOf<String, EditorDraft?>()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            for (signal in writes) {
                val batch = synchronized(pending) { pending.toMap().also { pending.clear() } }
                for ((id, draft) in batch) {
                    try {
                        if (!root.isDirectory && !root.mkdirs()) {
                            throw java.io.IOException("Cannot create draft storage")
                        }
                        val file = AtomicFile(root.resolve(id))
                        if (draft == null) {
                            file.delete()
                        } else {
                            val bytes = Json.encodeToString(draft).toByteArray()
                            require(bytes.size <= Limits.FILE_BYTES * 2)
                            val output = file.startWrite()
                            try {
                                output.write(bytes)
                                file.finishWrite(output)
                            } catch (failure: java.io.IOException) {
                                file.failWrite(output)
                                throw failure
                            }
                        }
                    } catch (_: java.io.IOException) {
                        failures.value = true
                    } catch (_: IllegalArgumentException) {
                        failures.value = true
                    }
                }
            }
        }
    }

    /** Restores the private checkpoint before presenting editable content. */
    suspend fun open(original: Contact) {
        if (mutable.value?.original?.id == original.id) return
        require(runCatching { java.util.UUID.fromString(original.id) }.isSuccess)
        val restored = withContext(Dispatchers.IO) {
            try {
                val file = AtomicFile(root.resolve(original.id))
                if (file.baseFile.exists()) {
                    require(file.baseFile.length() <= Limits.FILE_BYTES * 2)
                    Json.decodeFromString<EditorDraft>(file.readFully().toString(Charsets.UTF_8))
                        .also { require(it.original.id == original.id && it.contact.id == original.id) }
                } else {
                    null
                }
            } catch (_: java.io.IOException) {
                failures.value = true
                null
            } catch (_: IllegalArgumentException) {
                failures.value = true
                null
            }
        }
        mutable.value = restored ?: EditorDraft(
            original,
            original,
            original.followUp?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
            }.orEmpty(),
            Field.entries.associateWith { field ->
                original.facts.filter { it.field == field }.joinToString(", ") { it.value }
            }
        )
        checkpoint(original.id, mutable.value)
    }

    /** Updates immediately in memory and queues ordered durable checkpoints off main. */
    fun change(contact: Contact? = null, date: String? = null, facts: Map<Field, String>? = null) {
        val current = mutable.value ?: return
        val next = current.copy(
            contact = contact ?: current.contact,
            date = date ?: current.date,
            facts = facts ?: current.facts
        )
        mutable.value = next
        checkpoint(next.original.id, next)
    }

    /** Coalesces rapid edits while keeping explicit deletion ordered per contact. */
    private fun checkpoint(id: String, draft: EditorDraft?) {
        synchronized(pending) { pending[id] = draft }
        writes.trySend(Unit)
    }

    /** Called only after explicit discard or confirmed repository persistence. */
    fun finish() {
        mutable.value?.let { checkpoint(it.original.id, null) }
        mutable.value = null
        failures.value = false
    }
}
