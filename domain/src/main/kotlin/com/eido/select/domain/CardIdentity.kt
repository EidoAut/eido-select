/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card identity for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import com.google.i18n.phonenumbers.PhoneNumberUtil
import java.util.Base64
import java.util.Locale
import kotlinx.serialization.Serializable

/**
 * Central bounds for sanitized card-image dimensions, bytes and decoding work.
 */
object MediaLimits {
    const val ENCODED_BYTES = 160_000
    const val INPUT_BYTES = 12 * 1024 * 1024
    const val MAX_EDGE = 1200
    const val AVATAR_EDGE = 480
    const val MAX_PIXELS = 32_000_000L
    const val CHANNELS = 12
}

/**
 * Supported local card designs; persisted enum identity keeps preview and export consistent.
 */
@Serializable enum class CardTemplate { MINIMAL, PROFESSIONAL, CORPORATE }

/**
 * Persisted appearance and owned sanitized image payloads; appearance alone does not authorize sharing
 * media.
 */
@Serializable data class CardAppearance(
    val template: CardTemplate = CardTemplate.PROFESSIONAL,
    val accent: String = "#83B59A",
    val background: String = "#141518",
    val photo: String = "",
    val logo: String = "",
    val backdrop: String = ""
) {
    /**
     * Rejects media, template or appearance fields outside the supported bounded card representation.
     */
    fun validate() {
        require(listOf(accent, background).all { it.matches(Regex("#[0-9a-fA-F]{6}")) })
        listOf(photo, logo, backdrop).filter(String::isNotEmpty).forEach {
            require(it.length <= MediaLimits.ENCODED_BYTES * 4 / 3 + 4)
            require(Base64.getDecoder().decode(it).size <= MediaLimits.ENCODED_BYTES)
        }
    }
}

/**
 * Named professional channel address retained as contact data and validated before external dispatch.
 */
@Serializable data class ProfessionalLink(val label: String, val url: String)

/** Local parsing only. A country is required for national-format input; never assume Spain. */
object PhoneNumbers {
    private val util = PhoneNumberUtil.getInstance()

    /**
     * Normalizes a plausible phone number using the supplied region; returns null when unsupported.
     */
    fun normalize(value: String, region: String = Locale.getDefault().country): String? = try {
        val parsed = util.parse(value, region.uppercase(Locale.ROOT).ifBlank { "ZZ" })
        if (util.isValidNumber(parsed)) util.format(parsed, PhoneNumberUtil.PhoneNumberFormat.E164) else null
    } catch (_: com.google.i18n.phonenumbers.NumberParseException) {
        null
    }

    /**
     * Compares normalized phone values under the same region without mutating either input.
     */
    fun matches(first: String, second: String, region: String = Locale.getDefault().country): Boolean {
        val a = normalize(first, region)
        val b = normalize(second, region)
        return a != null && a == b
    }
}
