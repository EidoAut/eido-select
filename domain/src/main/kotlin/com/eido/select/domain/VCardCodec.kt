/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide vcard codec for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.io.ByteArrayOutputStream
import java.util.Base64

/** Bounded vCard 2.1/3.0/4.0 interchange; unknown properties survive as private extensions. */
object VCardCodec {

    /**
     * Escapes supported vCard text delimiters without changing the source record.
     */
    private fun escape(s: String) = s.replace(
        "\\",
        "\\\\"
    ).replace(
        "\r",
        ""
    ).replace(
        "\n",
        "\\n"
    ).replace(
        ";",
        "\\;"
    ).replace(
        ",",
        "\\,"
    )

    /**
     * Decodes supported vCard text escapes without executing embedded data.
     */
    private fun unescape(s: String) = s.replace(Regex("\\\\([nN,;\\\\])")) {
        if (it.groupValues[1].equals(
                "n",
                true
            )
        ) {
            "\n"
        } else {
            it.groupValues[1]
        }
    }
    private val known =
        setOf("VERSION", "FN", "N", "ORG", "TITLE", "EMAIL", "TEL", "URL", "NOTE", "PHOTO", "X-SOCIALPROFILE")

    /**
     * Writes the supported shared-card fields in vCard form.
     */
    fun encode(c: Contact, includePhoto: Boolean = true): String {
        require(c.name.isNotBlank())
        val lines = mutableListOf("BEGIN:VCARD", "VERSION:3.0", "FN:${escape(c.name)}", "N:;${escape(c.name)};;;")
        listOf("ORG" to c.company, "TITLE" to c.role, "NOTE" to c.description).filter {
            it.second.isNotBlank()
        }.forEach {
            lines +=
                "${it.first}:${escape(it.second)}"
        }
        (listOf(c.phone) + c.phones).filter(String::isNotBlank).distinct().forEach { lines += "TEL:${escape(it)}" }
        (listOf(c.email) + c.emails).filter(String::isNotBlank).distinct().forEach { lines += "EMAIL:${escape(it)}" }
        (listOf(c.website, c.linkedIn) + c.links.map { it.url }).filter(String::isNotBlank).distinct().forEach {
            lines +=
                "URL:${escape(it)}"
        }
        if (includePhoto && c.appearance.photo.isNotEmpty()) lines += "PHOTO;ENCODING=b;TYPE=JPEG:${c.appearance.photo}"
        c.extraVcard.forEach { line ->
            val name = line.substringBefore(':').substringBefore(';').substringAfterLast('.').uppercase()
            require(name.matches(Regex("[A-Z0-9-]+")) && name !in known && name !in setOf("BEGIN", "END"))
            lines += line
        }
        lines += "END:VCARD"
        return lines.joinToString("\r\n") { line ->
            val chunks = mutableListOf<String>()
            var part = ""
            line.codePoints().forEach { cp ->
                val ch = String(Character.toChars(cp))
                if ((part + ch).toByteArray(Charsets.UTF_8).size > 72) {
                    chunks += part
                    part = " "
                }
                part += ch
            }
            chunks += part
            chunks.joinToString("\r\n")
        } + "\r\n"
    }

    /**
     * Reads bounded supported vCard properties into unpersisted contact drafts.
     */
    fun decode(text: String): List<Contact> {
        require(text.toByteArray().size <= Limits.FILE_BYTES)
        val logical = mutableListOf<StringBuilder>()
        text.lines().forEach { line ->
            if (logical.isNotEmpty() &&
                (line.startsWith(" ") || line.startsWith("\t"))
            ) {
                logical.last().append(line.drop(1))
            } else if (logical.lastOrNull()?.let {
                    it.toString().substringBefore(':').contains("QUOTED-PRINTABLE", true) &&
                        it.endsWith("=")
                } ==
                true
            ) {
                logical.last().setLength(logical.last().length - 1)
                logical.last().append(line)
            } else {
                logical += StringBuilder(line.trimEnd('\r'))
            }
        }
        val unfolded = logical.joinToString("\n")
        val cards = Regex(
            "BEGIN:VCARD\\s*(.*?)END:VCARD",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
        ).findAll(unfolded).toList()
        require(cards.isNotEmpty() && cards.size <= Limits.CONTACTS)
        return cards.map { card ->
            val rows = card.groupValues[1].lines().filter { it.isNotBlank() }.map { line ->
                require(':' in line) { "Malformed property" }
                val header = line.substringBefore(':')
                val name = header.substringBefore(';').substringAfterLast('.').uppercase()
                val raw = line.substringAfter(':').trimEnd()
                val value = when {
                    header.contains("ENCODING=QUOTED-PRINTABLE", true) -> {
                        val charset =
                            Regex("CHARSET=([^;:]+)", RegexOption.IGNORE_CASE).find(header)?.groupValues?.get(1)
                                ?: "UTF-8"
                        require(charset.uppercase() in setOf("UTF-8", "ISO-8859-1", "WINDOWS-1252"))
                        val out = ByteArrayOutputStream()
                        var i = 0
                        while (i <
                            raw.length
                        ) {
                            if (raw[i] ==
                                '='
                            ) {
                                require(i + 2 < raw.length)
                                out.write(raw.substring(i + 1, i + 3).toInt(16))
                                i +=
                                    3
                            } else {
                                out.write(raw[i].code)
                                i++
                            }
                        }
                        out.toByteArray().toString(java.nio.charset.Charset.forName(charset))
                    }

                    header.contains(
                        "ENCODING=",
                        true
                    ) && name != "PHOTO" -> throw IllegalArgumentException("Unsupported encoded property")

                    else -> raw
                }
                Triple(name, header, value)
            }
            require(
                listOf("VERSION", "FN", "N", "ORG", "TITLE", "PHOTO").all { name ->
                    rows.count { it.first == name } <=
                        1
                }
            ) { "Multiple identity/photo properties require separate cards" }

            /**
             * Collects supported repeated property values while respecting the parser limits.
             */
            fun values(name: String) = rows.filter { it.first == name }.map {
                unescape(it.third).removePrefix(
                    if (name ==
                        "TEL"
                    ) {
                        "tel:"
                    } else if (name == "EMAIL") {
                        "mailto:"
                    } else {
                        ""
                    }
                )
            }.filter(String::isNotBlank)
            require(values("VERSION").singleOrNull() in setOf("2.1", "3.0", "4.0"))
            val photo = rows.firstOrNull { it.first == "PHOTO" }?.let {
                val data = when {
                    it.third.startsWith("data:image/") && ";base64," in it.third -> it.third.substringAfter(";base64,")
                    it.second.contains("ENCODING=b", true) -> it.third
                    else -> throw IllegalArgumentException("External or unsupported photo; import a local image")
                }
                require(data.length <= MediaLimits.ENCODED_BYTES * 4 / 3 + 4)
                Base64.getDecoder().decode(data)
                data
            }.orEmpty()
            val phones = values("TEL").distinct()
            val emails = values("EMAIL").distinct()
            val urls = (
                values("URL") +
                    values("X-SOCIALPROFILE")
                ).distinct()
            Contact(
                name =
                    values("FN").firstOrNull()
                        ?: values(
                            "N"
                        ).firstOrNull()?.split(';')?.filter(String::isNotBlank)?.joinToString(" ").orEmpty(),
                role = values("TITLE").firstOrNull().orEmpty(), company = values("ORG").firstOrNull().orEmpty(),
                phone = phones.firstOrNull().orEmpty(),
                phones = phones.drop(
                    1
                ),
                email = emails.firstOrNull().orEmpty(), emails = emails.drop(1),
                website = urls.firstOrNull().orEmpty(), links = urls.drop(1).map { ProfessionalLink("", it) },
                description = values("NOTE").joinToString("\n"), appearance = CardAppearance(photo = photo),
                extraVcard = rows.filter {
                    it.first !in known
                }.map { "${it.second}:${it.third}" },
                source = "vcard"
            ).validate()
        }
    }
}
