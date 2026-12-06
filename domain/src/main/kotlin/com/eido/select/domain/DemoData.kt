/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide demo data for EIDO Select.
 * Responsibility: Own domain rules and immutable contracts independently of Android adapters.
 */

package com.eido.select.domain

import java.util.UUID

/**
 * Isolated synthetic fixtures for demonstrations and deterministic engine tests; never a production
 * data source.
 */
object DemoData {

    /**
     * Builds synthetic domain-only contact fixtures; it never reads the owner database.
     */
    fun contacts(): List<Contact> {
        val sectors =
            listOf(
                "Automation",
                "Robotics",
                "Engineering",
                "Software",
                "Logistics",
                "Finance",
                "Consulting",
                "Human resources",
                "Marketing",
                "Manufacturing",
                "Import export",
                "Legal services"
            )
        val skills =
            listOf(
                "Siemens TIA Portal",
                "Fanuc",
                "Industrial retrofit",
                "Kotlin",
                "Supply chain",
                "Financial planning",
                "Strategy",
                "Recruitment",
                "Brand strategy",
                "CNC",
                "Industrial components",
                "Commercial contracts"
            )
        val countries = listOf("Germany", "Spain", "China", "France", "Portugal")
        return (0 until 50).map { i ->
            Contact(
                id = UUID.nameUUIDFromBytes(
                    "eido-demo-$i".toByteArray()
                ).toString(),
                name = "${listOf("Alex", "Sofia", "Daniel", "Marta", "Leon")[i % 5]} Demo ${i + 1}",
                role = skills[
                    i %
                        12
                ],
                company = "Example ${sectors[i % 12]} ${i + 1}",
                description = "Fictional professional for demonstration only.",
                facts = listOf(
                    Fact(
                        Field.SKILL,
                        skills[i % 12],
                        if (i % 3 ==
                            0
                        ) {
                            Provenance.VERIFIED
                        } else {
                            Provenance.DECLARED
                        }
                    ),
                    Fact(Field.INDUSTRY, sectors[i % 12]),
                    Fact(
                        Field.COUNTRY,
                        countries[
                            i %
                                5
                        ]
                    ),
                    Fact(
                        Field.LANGUAGE,
                        if (i % 2 ==
                            0
                        ) {
                            "German"
                        } else {
                            "English"
                        }
                    ),
                    Fact(
                        Field.SERVICE,
                        if (i % 12 ==
                            0
                        ) {
                            "Industrial modernization"
                        } else {
                            skills[i % 12]
                        }
                    ),
                    Fact(Field.MARKET, "International"),
                    Fact(Field.AVAILABILITY, "Available")
                ),
                source = "demo", followUp = if (i % 7 == 0) 1700000000000L else null,
                sharedFields = setOf(
                    "name",
                    "role",
                    "company",
                    "SKILL",
                    "SERVICE",
                    "INDUSTRY",
                    "COUNTRY",
                    "LANGUAGE",
                    "MARKET",
                    "AVAILABILITY"
                ),
                assistantVisible = true
            )
        }
    }
}
