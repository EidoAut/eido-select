/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 * Purpose: Map contact fields to localized labels.
 * Responsibility: Keep domain names independent of Android resources.
 */

package com.eido.select.ui

import com.eido.select.R
import com.eido.select.domain.Field

/** Returns the localized label resource for every supported professional fact category. */
// Exhaustive enum-to-resource mapping; every branch is a supported domain field, not algorithmic complexity.
@Suppress("CyclomaticComplexMethod")
fun fieldLabel(field: Field) = when (field) {
    Field.SKILL -> R.string.field_skill
    Field.SERVICE -> R.string.field_service
    Field.INDUSTRY -> R.string.field_industry
    Field.COUNTRY -> R.string.field_country
    Field.CITY -> R.string.field_city
    Field.MARKET -> R.string.field_market
    Field.LANGUAGE -> R.string.field_language
    Field.CERTIFICATION -> R.string.field_certification
    Field.TAG -> R.string.field_tag
    Field.PRODUCT -> R.string.field_product
    Field.INTEREST -> R.string.field_interest
    Field.COLLABORATION -> R.string.field_collaboration
    Field.AVAILABILITY -> R.string.field_availability
}
val basicLabels = linkedMapOf(
    "name" to R.string.name,
    "role" to R.string.role,
    "company" to R.string.company,
    "description" to R.string.description,
    "email" to R.string.email,
    "phone" to R.string.phone,
    "website" to R.string.website,
    "linkedIn" to R.string.linkedin
)
