/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide assistant policy for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

/** Projects data before ranking so hidden facts cannot leak through explanations or scores. */
object AssistantPolicy {
    /**
     * Requires consent and projects only nonarchived, assistant-visible contacts with a shared name.
     */
    fun contacts(consent: Boolean, contacts: List<Contact>): List<Contact> {
        check(consent) { "Assistant consent required" }
        return contacts.filter {
            it.assistantVisible && !it.archived && "name" in it.sharedFields
        }.map { it.shared().copy(appearance = CardAppearance(), extraVcard = emptyList()) }
    }
}

/**
 * Bounds read-only assistant request admission within a monotonic-time window.
 */
class RequestLimiter(private val maxRequests: Int = 30, private val windowMillis: Long = 60000) {
    private val calls = ArrayDeque<Long>()

    /**
     * Records an admitted call within the bounded time window; returns false without admission when
     * capacity is used.
     */

    @Synchronized fun allow(now: Long): Boolean {
        while (calls.isNotEmpty() && now - calls.first() >= windowMillis) calls.removeFirst()
        if (calls.size >= maxRequests) return false
        calls.addLast(now)
        return true
    }
}
