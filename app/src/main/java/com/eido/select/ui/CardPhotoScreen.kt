/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide card photo screen for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.eido.select.R
import com.eido.select.domain.Contact

/**
 * Switches QR and business-card capture modes while retaining the owning screen's callbacks.
 */
@Composable
fun ContactCaptureScreen(
    scanned: (String) -> Unit,
    importFile: () -> Unit,
    error: () -> Unit,
    previewOpen: Boolean,
    save: (Contact, () -> Unit) -> Unit,
    saving: Boolean = false
) {
    var photo by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        FlowRow(
            Modifier.padding(horizontal = EidoTokens.Page),
            horizontalArrangement = Arrangement.spacedBy(EidoTokens.Small)
        ) {
            FilterChip(!photo, { photo = false }, label = { Text(stringResource(R.string.ocr_qr_mode)) })
            FilterChip(photo, { photo = true }, label = { Text(stringResource(R.string.ocr_photo_mode)) })
        }
        Box(Modifier.weight(1f)) {
            if (photo) CardPhotoScreen(save, saving) else ScannerScreen(scanned, importFile, error, previewOpen)
        }
    }
}

/**
 * Connects camera/gallery selection and local OCR state to review; recognized data is never saved
 * implicitly.
 */
@Composable
private fun CardPhotoScreen(
    save: (Contact, () -> Unit) -> Unit,
    saving: Boolean,
    model: CardPhotoViewModel = viewModel()
) {
    val state by model.state.collectAsStateWithLifecycle()
    val owner: EditorDraftViewModel = viewModel()
    val unlocked = LocalAppUnlocked.current
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture(), model::captured)
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed ->
        if (allowed) model.prepareCapture() else model.error()
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let(model::read)
    }
    LaunchedEffect(state.capture, unlocked) {
        state.capture?.takeIf { unlocked }?.let { uri ->
            model.captureLaunched()
            try {
                camera.launch(uri)
            } catch (_: android.content.ActivityNotFoundException) {
                model.captured(false)
                model.error()
            }
        }
    }
    CardPhotoContent(
        state,
        { permission.launch(Manifest.permission.CAMERA) },
        { gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        model::install,
        model::remove,
        model::cancel
    )
    state.draft?.takeIf { unlocked }?.let { draft ->
        ProfileEditor(draft.contact, false, model::discard, save = { contact ->
            save(contact) {
                owner.finish()
                model.discard()
            }
        }, reviewText = draft.recognizedText, saving = saving, owner = owner)
    }
}

/**
 * Renders OCR readiness, progress and draft review actions from the supplied state.
 */
@Composable
private fun CardPhotoContent(
    state: CardPhotoState,
    camera: () -> Unit,
    gallery: () -> Unit,
    install: () -> Unit,
    remove: () -> Unit,
    cancel: () -> Unit
) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
        verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
    ) {
        FeatureIcon(Icons.Outlined.PhotoCamera)
        PageHeading(R.string.ocr_title, R.string.ocr_help)
        if (state.busy) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(stringResource(state.status))
            TextButton(onClick = cancel) { Text(stringResource(R.string.cancel)) }
        } else if (state.ready) {
            Button(onClick = camera, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Outlined.PhotoCamera, null)
                Text(stringResource(R.string.ocr_take_photo), Modifier.padding(start = EidoTokens.Small))
            }
            TextButton(onClick = gallery) {
                Icon(Icons.Outlined.PhotoLibrary, null)
                Text(stringResource(R.string.ocr_gallery), Modifier.padding(start = EidoTokens.Small))
            }
            TextButton(onClick = remove) { Text(stringResource(R.string.ocr_remove)) }
        } else {
            Text(stringResource(R.string.ocr_download_help))
            Button(onClick = install) { Text(stringResource(R.string.ocr_download)) }
        }
        state.error?.let { InlineNotice(it, error = true) }
    }
}
