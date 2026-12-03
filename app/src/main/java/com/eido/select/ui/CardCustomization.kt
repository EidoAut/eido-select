package com.eido.select.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.eido.select.R
import com.eido.select.domain.*
import com.eido.select.integrations.LocalImages
import kotlinx.coroutines.*

@Composable fun CardCustomization(draft: Contact, change: (Contact) -> Unit) {
    val context = LocalContext.current; val scope = rememberCoroutineScope()
    var target by remember { mutableStateOf("photo") }; var input by remember { mutableStateOf<ByteArray?>(null) }
    var position by remember { mutableFloatStateOf(.5f) }; var preview by remember { mutableStateOf<String?>(null) }; var error by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch { try { input = withContext(Dispatchers.IO) { LocalImages.read(context, uri) }; position = .5f } catch (e: CancellationException) { throw e } catch (_: Exception) { error = true } }
    }
    LaunchedEffect(input, position) {
        val bytes = input ?: return@LaunchedEffect
        preview = null
        try { preview = withContext(Dispatchers.Default) { LocalImages.sanitize(bytes, target == "photo", position, position, preserveAlpha = target == "logo") } } catch (e: CancellationException) { throw e } catch (_: Exception) { error = true; input = null }
    }
    Text(stringResource(R.string.card_preview), style = MaterialTheme.typography.labelLarge)
    ProfessionalCard(draft, false) {}
    Row {
        if (draft.appearance.photo.isNotBlank()) ContactAvatar(draft, EidoTokens.AvatarCompact)
        TextButton(onClick = { target = "photo"; picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
            Text(stringResource(if (draft.appearance.photo.isBlank()) R.string.add_photo else R.string.change_photo))
        }
        if (draft.appearance.photo.isNotBlank()) TextButton(onClick = { change(draft.copy(appearance = draft.appearance.copy(photo = ""))) }) { Text(stringResource(R.string.remove_photo)) }
    }
    if (draft.appearance.photo.isNotBlank()) Toggle(R.string.share_card_photo, "photo" in draft.sharedFields) { enabled ->
        change(draft.copy(sharedFields = if (enabled) draft.sharedFields + "photo" else draft.sharedFields - "photo"))
    }
    Text(stringResource(R.string.image_privacy), style = MaterialTheme.typography.bodySmall)
    Disclosure(R.string.appearance) {
        CardTemplate.entries.forEach { template -> Row { RadioButton(draft.appearance.template == template, { change(draft.copy(appearance = draft.appearance.copy(template = template))) }); TextButton(onClick = { change(draft.copy(appearance = draft.appearance.copy(template = template))) }) { Text(stringResource(when (template) { CardTemplate.MINIMAL -> R.string.minimal; CardTemplate.PROFESSIONAL -> R.string.professional; CardTemplate.CORPORATE -> R.string.corporate })) } } }
        var accent by remember { mutableStateOf(draft.appearance.accent) }; var background by remember { mutableStateOf(draft.appearance.background) }
        Input(accent, { accent = it.take(7); if (accent.matches(Regex("#[0-9a-fA-F]{6}"))) change(draft.copy(appearance = draft.appearance.copy(accent = accent))) }, R.string.accent_color)
        Input(background, { background = it.take(7); if (background.matches(Regex("#[0-9a-fA-F]{6}"))) change(draft.copy(appearance = draft.appearance.copy(background = background))) }, R.string.background_color)
        listOf("logo" to R.string.logo, "backdrop" to R.string.backdrop).forEach { (key, label) ->
            Row { TextButton(onClick = { target = key; picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) { Text(stringResource(label)) }
                val exists = when (key) { "photo" -> draft.appearance.photo; "logo" -> draft.appearance.logo; else -> draft.appearance.backdrop }.isNotBlank()
                if (exists) TextButton(onClick = { change(draft.copy(appearance = when (key) { "photo" -> draft.appearance.copy(photo = ""); "logo" -> draft.appearance.copy(logo = ""); else -> draft.appearance.copy(backdrop = "") })) }) { Text(stringResource(R.string.delete)) }
            }
        }
    }
    if (LocalAppUnlocked.current && input != null) AlertDialog(onDismissRequest = { input = null; preview = null }, title = { Text(stringResource(R.string.crop)) }, text = {
        Column {
            val bitmap by produceState<android.graphics.Bitmap?>(null, preview) { value = withContext(Dispatchers.Default) { preview?.let(LocalImages::bitmap) } }
            bitmap?.let { Image(it.asImageBitmap(), stringResource(R.string.card_preview), Modifier.fillMaxWidth().height(220.dp)) }
            if (target == "photo") { Text(stringResource(R.string.crop_focus)); Slider(position, { position = it }) }
        }
    }, confirmButton = { TextButton(enabled = preview != null, onClick = { val image = preview!!; change(draft.copy(appearance = when (target) { "photo" -> draft.appearance.copy(photo = image); "logo" -> draft.appearance.copy(logo = image); else -> draft.appearance.copy(backdrop = image) })); input = null; preview = null }) { Text(stringResource(R.string.save)) } }, dismissButton = { TextButton(onClick = { input = null; preview = null }) { Text(stringResource(R.string.cancel)) } })
    if (LocalAppUnlocked.current && error) AlertDialog(onDismissRequest = { error = false }, text = { Text(stringResource(R.string.error)) }, confirmButton = { TextButton(onClick = { error = false }) { Text(stringResource(R.string.dismiss)) } })
}
