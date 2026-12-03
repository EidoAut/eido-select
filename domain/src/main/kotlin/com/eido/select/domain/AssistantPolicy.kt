package com.eido.select.domain

/** Projects data before ranking so hidden facts cannot leak through explanations or scores. */
object AssistantPolicy {
    fun contacts(consent: Boolean, contacts: List<Contact>): List<Contact> {
        check(consent) { "Assistant consent required" }
        return contacts.filter {
            it.assistantVisible && !it.archived && "name" in it.sharedFields
        }.map { it.shared().copy(appearance = CardAppearance(), extraVcard = emptyList()) }
    }
}
class RequestLimiter(private val maxRequests: Int = 30, private val windowMillis: Long = 60000) {
    private val calls = ArrayDeque<Long>()

    @Synchronized fun allow(now: Long): Boolean {
        while (calls.isNotEmpty() && now - calls.first() >= windowMillis) calls.removeFirst()
        if (calls.size >= maxRequests) return false
        calls.addLast(now)
        return true
    }
}
