package com.eido.select.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.integrations.LocalImages
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable fun ContactAvatar(contact: Contact, size: Dp = EidoTokens.TouchTarget) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, contact.appearance.photo) {
        value = withContext(Dispatchers.IO) { runCatching { LocalImages.bitmap(contact.appearance.photo) }.getOrNull() }
    }
    if (bitmap !=
        null
    ) {
        Image(
            bitmap!!.asImageBitmap(),
            null,
            Modifier.size(size).clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    } else {
        Surface(Modifier.size(size), shape = CircleShape, color = EidoTokens.Graphite) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    contact.name.split(' ').take(2).mapNotNull {
                        it.firstOrNull()
                    }.joinToString(""),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContactActions(contact: Contact, expanded: Boolean = false) {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val phones = (listOf(contact.phone) + contact.phones).filter(String::isNotBlank).distinct()
    val emails = (listOf(contact.email) + contact.emails).filter(String::isNotBlank).distinct()
    val links = (listOf(contact.website, contact.linkedIn) + contact.links.map { it.url }).filter { value ->
        runCatching {
            Uri.parse(value).let {
                it.scheme in
                    listOf("https", "http") &&
                    !it.host.isNullOrBlank()
            }
        }.getOrDefault(false)
    }.distinct()
    if (phones.isEmpty() && emails.isEmpty() && links.isEmpty()) return
    fun launch(action: String, uri: Uri) {
        open = false
        try {
            context.startActivity(Intent(action, uri))
        } catch (
            _: android.content.ActivityNotFoundException
        ) {
            failed =
                true
        } catch (_: SecurityException) {
            failed = true
        }
    }
    if (expanded) {
        Row(horizontalArrangement = Arrangement.spacedBy(EidoTokens.Tiny)) {
            phones.firstOrNull()?.let { phone ->
                IconButton(onClick = {
                    launch(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null))
                }) { Icon(Icons.Outlined.Call, stringResource(R.string.call)) }
            }
            emails.firstOrNull()?.let { email ->
                IconButton(onClick = {
                    launch(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null))
                }) { Icon(Icons.Outlined.Email, stringResource(R.string.send_email)) }
            }
            listOf(contact.website to R.string.website, contact.linkedIn to R.string.linkedin).filter {
                it.first in links
            }.forEach { (url, label) ->
                IconButton(onClick = { launch(Intent.ACTION_VIEW, Uri.parse(url)) }) {
                    Icon(
                        if (label ==
                            R.string.linkedin
                        ) {
                            Icons.Outlined.BusinessCenter
                        } else {
                            Icons.Outlined.Language
                        },
                        stringResource(label)
                    )
                }
            }
        }
    }
    if (!expanded || phones.size > 1 || emails.size > 1 ||
        links.any { it != contact.website && it != contact.linkedIn }
    ) {
        Box {
            androidx.compose.material3.FilledTonalButton(onClick = { open = true }) {
                Text(stringResource(R.string.profile_contact_action))
            }
            DropdownMenu(open, { open = false }) {
                phones.forEach { phone ->
                    DropdownMenuItem(text = {
                        Text(stringResource(R.string.call) + " · " + phone)
                    }, onClick = { launch(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)) })
                }
                emails.forEach { email ->
                    DropdownMenuItem(text = {
                        Text(stringResource(R.string.send_email) + " · " + email)
                    }, onClick = { launch(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null)) })
                }
                links.forEach { link ->
                    DropdownMenuItem(text = { Text(link) }, onClick = { launch(Intent.ACTION_VIEW, Uri.parse(link)) })
                }
            }
        }
    }
    if (LocalAppUnlocked.current &&
        failed
    ) {
        AlertDialog(onDismissRequest = {
            failed = false
        }, text = { Text(stringResource(R.string.error)) }, confirmButton = {
            TextButton(onClick = {
                failed =
                    false
            }) { Text(stringResource(R.string.dismiss)) }
        })
    }
}
