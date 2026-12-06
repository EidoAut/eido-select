/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide profile channel icons for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.net.toUri
import com.eido.select.R
import com.eido.select.domain.PhoneNumbers

/** Local channel shortcuts. Opening a chat never sends a message. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileChannelIcons(
    phones: List<String>,
    emails: List<String>,
    links: List<String>,
    launch: (String, Uri) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(EidoTokens.Compact),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
    ) {
        phones.firstOrNull()?.let { phone ->
            ChannelIcon(R.string.call, Icons.Outlined.Call) {
                launch(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))
            }
        }
        emails.firstOrNull()?.let { email ->
            ChannelIcon(R.string.send_email, Icons.Outlined.Email) {
                launch(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null))
            }
        }
        links.forEach { url -> LinkChannelIcon(url, launch) }
        val whatsappNumber = phones.firstNotNullOfOrNull { PhoneNumbers.normalize(it, "ZZ") }
        if (whatsappNumber != null) {
            ChannelIcon(R.string.whatsapp, drawable = R.drawable.ic_whatsapp) {
                launch(Intent.ACTION_VIEW, "https://wa.me/${whatsappNumber.removePrefix("+")}".toUri())
            }
        }
    }
}

/**
 * Chooses a recognizable icon for a supported link channel without fetching the destination.
 */
@Composable
private fun LinkChannelIcon(url: String, launch: (String, Uri) -> Unit) {
    val label = channelLabel(url)
    val drawable = when (label) {
        R.string.linkedin -> R.drawable.ic_linkedin
        R.string.whatsapp -> R.drawable.ic_whatsapp
        R.string.instagram -> R.drawable.ic_instagram
        R.string.facebook -> R.drawable.ic_facebook
        else -> null
    }
    ChannelIcon(
        label,
        image = if (label == R.string.github) Icons.Outlined.Code else Icons.Outlined.Language,
        drawable = drawable
    ) { launch(Intent.ACTION_VIEW, url.toUri()) }
}

/**
 * Selects the localized accessible label for a supported contact channel.
 */

private fun channelLabel(url: String): Int {
    val host = url.toUri().host.orEmpty().lowercase(java.util.Locale.ROOT)
    return when {
        host.isChannelHost("linkedin.com") -> R.string.linkedin
        host.isChannelHost("wa.me") || host.isChannelHost("whatsapp.com") -> R.string.whatsapp
        host.isChannelHost("github.com") -> R.string.github
        host.isChannelHost("instagram.com") -> R.string.instagram
        host.isChannelHost("facebook.com") -> R.string.facebook
        else -> R.string.website
    }
}

/**
 * Checks the supported channel host before choosing its branded icon.
 */

private fun String.isChannelHost(domain: String): Boolean = this == domain || endsWith(".$domain")

/**
 * Draws a labeled contact action with a shared touch target and delegates activation.
 */
@Composable
private fun ChannelIcon(
    label: Int,
    image: ImageVector = Icons.Outlined.Language,
    drawable: Int? = null,
    click: () -> Unit
) {
    val tint = when (label) {
        R.string.linkedin -> EidoTokens.CategoryBlue
        R.string.whatsapp -> EidoTokens.EidoAccent
        else -> EidoTokens.Silver
    }
    FilledTonalIconButton(
        onClick = click,
        modifier = Modifier.size(EidoTokens.TouchTarget),
        colors = IconButtonDefaults.filledTonalIconButtonColors(
            containerColor = tint.copy(alpha = EidoTokens.CategoryTint),
            contentColor = tint
        )
    ) {
        if (drawable != null) {
            Icon(painterResource(drawable), stringResource(label), Modifier.size(EidoTokens.Icon))
        } else {
            Icon(image, stringResource(label), Modifier.size(EidoTokens.Icon))
        }
    }
}
