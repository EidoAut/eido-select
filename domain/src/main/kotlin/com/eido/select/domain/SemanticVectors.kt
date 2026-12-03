package com.eido.select.domain

import java.security.MessageDigest
import kotlin.math.sqrt

object SemanticVectors {
    fun cosine(a: FloatArray, b: FloatArray): Double {
        require(a.isNotEmpty() && a.size == b.size && a.size <= IntelligenceLimits.VECTOR_DIMENSIONS)
        require(a.all { it.isFinite() } && b.all { it.isFinite() })
        var dot = 0.0
        var left = 0.0
        var right = 0.0
        a.indices.forEach { i ->
            dot += a[i].toDouble() * b[i]
            left += a[i].toDouble() * a[i]
            right +=
                b[i].toDouble() * b[i]
        }
        return if (left == 0.0 || right == 0.0) 0.0 else (dot / sqrt(left * right)).coerceIn(-1.0, 1.0)
    }
    fun text(contact: Contact) = buildString {
        appendLine("Profession: ${contact.role}")
        appendLine("Company: ${contact.company}")
        contact.facts.sortedWith(
            compareBy<Fact> {
                it.field.name
            }.thenBy { it.value }
        ).forEach { appendLine("${it.field}: ${it.value}") }
    }.take(Limits.TEXT)
    fun hash(text: String): String = MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") { "%02x".format(it) }
}
