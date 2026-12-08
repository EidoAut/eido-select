/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card customization for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.eido.select.R
import com.eido.select.domain.CardTemplate
import com.eido.select.domain.Contact
import com.eido.select.media.LocalImages
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Edits a card appearance draft with preset, color and background choices; the parent owns saving.
 */
@Composable fun CardCustomization(draft: Contact, change: (Contact) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var target by rememberSaveable { mutableStateOf("photo") }
    var input by remember { mutableStateOf<ByteArray?>(null) }
    var error by remember { mutableStateOf(false) }
    var inputUri by rememberSaveable { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri !=
            null
        ) {
            inputUri = uri.toString()
        }
    }
    LaunchedEffect(inputUri) {
        input = null
        inputUri?.let { value ->
            try {
                input = withContext(Dispatchers.IO) { LocalImages.read(context, android.net.Uri.parse(value)) }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: java.io.IOException) {
                error = true
            } catch (_: SecurityException) {
                error = true
            } catch (_: IllegalArgumentException) {
                error = true
            }
        }
    }
    Disclosure(R.string.card_preview_styles, leadingIcon = Icons.Outlined.Palette) {
        ProfessionalCard(draft, false, null)
        CardPresetGallery(draft, change)
    }
    ProfileActionRow {
        if (draft.appearance.photo.isNotBlank()) ContactAvatar(draft, EidoTokens.AvatarCompact)
        TextButton(onClick = {
            target = "photo"
            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }) {
            Icon(Icons.Outlined.AddAPhoto, null)
            Spacer(Modifier.width(EidoTokens.Compact))
            Text(stringResource(if (draft.appearance.photo.isBlank()) R.string.add_photo else R.string.change_photo))
        }
        if (draft.appearance.photo.isNotBlank()) {
            TextButton(onClick = {
                change(draft.copy(appearance = draft.appearance.copy(photo = "")))
            }) { Text(stringResource(R.string.remove_photo)) }
        }
    }
    if (draft.appearance.photo.isNotBlank()) {
        Toggle(R.string.share_card_photo, "photo" in draft.sharedFields) { enabled ->
            change(
                draft.copy(sharedFields = if (enabled) draft.sharedFields + "photo" else draft.sharedFields - "photo")
            )
        }
    }
    Text(stringResource(R.string.image_privacy), style = MaterialTheme.typography.bodySmall)
    Disclosure(R.string.card_design) {
        CardTemplate.entries.forEach { template ->
            ProfileActionRow {
                RadioButton(draft.appearance.template == template, {
                    change(draft.copy(appearance = draft.appearance.copy(template = template)))
                })
                TextButton(onClick = {
                    change(draft.copy(appearance = draft.appearance.copy(template = template)))
                }) {
                    Text(
                        stringResource(
                            when (template) {
                                CardTemplate.MINIMAL -> R.string.minimal
                                CardTemplate.PROFESSIONAL -> R.string.professional
                                CardTemplate.CORPORATE -> R.string.corporate
                            }
                        )
                    )
                }
            }
        }
        CardColorChoices(R.string.card_accent, draft.appearance.accent, CardPalette.accents) {
            change(draft.copy(appearance = draft.appearance.copy(accent = it)))
        }
        CardColorChoices(R.string.card_background, draft.appearance.background, CardPalette.backgrounds) {
            change(draft.copy(appearance = draft.appearance.copy(background = it)))
        }
        Disclosure(R.string.custom_colors) {
            var accent by remember(draft.appearance.accent) { mutableStateOf(draft.appearance.accent) }
            var background by remember(draft.appearance.background) { mutableStateOf(draft.appearance.background) }
            Input(accent, {
                accent = it.take(7)
                if (accent.matches(
                        Regex("#[0-9a-fA-F]{6}")
                    )
                ) {
                    change(draft.copy(appearance = draft.appearance.copy(accent = accent)))
                }
            }, R.string.accent_color)
            Input(background, {
                background = it.take(7)
                if (background.matches(
                        Regex("#[0-9a-fA-F]{6}")
                    )
                ) {
                    change(draft.copy(appearance = draft.appearance.copy(background = background)))
                }
            }, R.string.background_color)
        }
        listOf("logo" to R.string.logo, "backdrop" to R.string.backdrop).forEach { (key, label) ->
            ProfileActionRow {
                TextButton(onClick = {
                    target = key
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text(stringResource(label)) }
                val exists = when (key) {
                    "photo" -> draft.appearance.photo
                    "logo" -> draft.appearance.logo
                    else -> draft.appearance.backdrop
                }.isNotBlank()
                if (exists) {
                    TextButton(onClick = {
                        change(
                            draft.copy(
                                appearance = when (key) {
                                    "photo" -> draft.appearance.copy(photo = "")
                                    "logo" -> draft.appearance.copy(logo = "")
                                    else -> draft.appearance.copy(backdrop = "")
                                }
                            )
                        )
                    }) { Text(stringResource(R.string.delete)) }
                }
            }
            if (when (key) {
                    "logo" -> draft.appearance.logo
                    else -> draft.appearance.backdrop
                }.isNotBlank()
            ) {
                Toggle(
                    if (key ==
                        "logo"
                    ) {
                        R.string.share_card_logo
                    } else {
                        R.string.share_card_backdrop
                    },
                    key in draft.sharedFields
                ) { enabled ->
                    change(
                        draft.copy(sharedFields = if (enabled) draft.sharedFields + key else draft.sharedFields - key)
                    )
                }
            }
        }
    }
    if (LocalAppUnlocked.current &&
        input != null
    ) {
        ImageCropDialog(input!!, target, dismiss = {
            inputUri = null
            input = null
        }) { image ->
            change(
                draft.copy(
                    appearance = when (target) {
                        "photo" -> draft.appearance.copy(photo = image)
                        "logo" -> draft.appearance.copy(logo = image)
                        else -> draft.appearance.copy(backdrop = image)
                    }
                )
            )
            inputUri = null
            input = null
        }
    }
    if (LocalAppUnlocked.current &&
        error
    ) {
        AlertDialog(onDismissRequest = {
            error = false
        }, text = { Text(stringResource(R.string.error)) }, confirmButton = {
            TextButton(onClick = {
                error =
                    false
            }) { Text(stringResource(R.string.dismiss)) }
        })
    }
}
