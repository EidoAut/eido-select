/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide conversation store for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import android.content.Context
import com.eido.select.domain.Conversation
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/** Optional private history, never a training or logging source. */
class ConversationStore @Inject constructor(@ApplicationContext private val context: Context) {
    /**
     * Shared constants and construction rules for ConversationStore; no per-instance mutable user
     * state.
     */
    companion object {
        const val MAX_HISTORY_BYTES = 100_000
    }

    /**
     * Selects the private history file for the captured real/demo mode.
     */
    private fun file(demo: Boolean): java.io.File {
        val name = if (demo) "conversation-demo.json" else "conversation.json"

        return context.filesDir.resolve(name)
    }

    /**
     * Reads bounded optional history without creating contact records.
     */
    suspend fun read(demo: Boolean): Conversation? = withContext(Dispatchers.IO) {
        val source = file(demo)
        if (!source.exists()) {
            null
        } else {
            require(source.length() <= MAX_HISTORY_BYTES)
            Json.decodeFromString<Conversation>(source.readText())
        }
    }

    /**
     * Writes the bounded conversation to the captured mode history file.
     */
    suspend fun save(demo: Boolean, conversation: Conversation) = withContext(Dispatchers.IO) {
        val bytes = Json.encodeToString(conversation).toByteArray()
        require(bytes.size <= MAX_HISTORY_BYTES)
        val destination = file(demo)
        val temporary = context.filesDir.resolve(destination.name + ".part")
        try {
            temporary.outputStream().use {
                it.write(bytes)
                it.fd.sync()
            }
            Files.move(
                temporary.toPath(),
                destination.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
            Unit
        } finally {
            temporary.delete()
        }
    }

    /**
     * Removes retained conversations without removing contacts or model weights.
     */
    suspend fun clear() = withContext(Dispatchers.IO) {
        listOf(false, true).forEach { mode ->
            val target = file(mode)
            check(!target.exists() || target.delete())
        }
        Unit
    }
}
