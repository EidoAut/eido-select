package com.eido.select.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.domain.Contact
import com.eido.select.integrations.LocalImages
import kotlinx.coroutines.*

@Composable fun ContactAvatar(contact: Contact) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, contact.appearance.photo) {
        value = withContext(Dispatchers.IO) { runCatching { LocalImages.bitmap(contact.appearance.photo) }.getOrNull() }
    }
    if (bitmap != null) Image(bitmap!!.asImageBitmap(), null, Modifier.size(EidoTokens.TouchTarget).clip(CircleShape))
    else Surface(shape = CircleShape, color = EidoTokens.Graphite) { Text(contact.name.split(' ').take(2).mapNotNull { it.firstOrNull() }.joinToString(""), Modifier.padding(14.dp)) }
}
@Composable fun ContactActions(contact: Contact) {
    val context = LocalContext.current; var open by remember { mutableStateOf(false) }; var failed by remember { mutableStateOf(false) }
    val phones = (listOf(contact.phone) + contact.phones).filter(String::isNotBlank).distinct()
    val emails = (listOf(contact.email) + contact.emails).filter(String::isNotBlank).distinct()
    val links = (listOf(contact.website, contact.linkedIn) + contact.links.map { it.url }).filter { value -> runCatching { Uri.parse(value).let { it.scheme in listOf("https", "http") && !it.host.isNullOrBlank() } }.getOrDefault(false) }.distinct()
    if (phones.isEmpty() && emails.isEmpty() && links.isEmpty()) return
    fun launch(action: String, uri: Uri) { open = false; try { context.startActivity(Intent(action, uri)) } catch (_: android.content.ActivityNotFoundException) { failed = true } catch (_: SecurityException) { failed = true } }
    Box {
        IconButton(onClick = { open = true }) { Icon(Icons.Outlined.MoreVert, stringResource(R.string.network_actions)) }
        DropdownMenu(open, { open = false }) {
            phones.forEach { phone -> DropdownMenuItem(text = { Text(stringResource(R.string.call) + " · " + phone) }, onClick = { launch(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)) }) }
            emails.forEach { email -> DropdownMenuItem(text = { Text(stringResource(R.string.send_email) + " · " + email) }, onClick = { launch(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null)) }) }
            links.forEach { link -> DropdownMenuItem(text = { Text(link) }, onClick = { launch(Intent.ACTION_VIEW, Uri.parse(link)) }) }
        }
    }
    if (LocalAppUnlocked.current && failed) AlertDialog(onDismissRequest = { failed = false }, text = { Text(stringResource(R.string.error)) }, confirmButton = { TextButton(onClick = { failed = false }) { Text(stringResource(R.string.dismiss)) } })
}
