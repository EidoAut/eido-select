/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide image crop dialog for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.eido.select.R
import com.eido.select.domain.ImageCrop
import com.eido.select.integrations.CardRenderer
import com.eido.select.media.LocalImages
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Edits normalized crop position and zoom locally; confirmation returns the crop and dismissal
 * preserves input.
 */
@Composable internal fun ImageCropDialog(
    bytes: ByteArray,
    target: String,
    dismiss: () -> Unit,
    save: (String) -> Unit
) {
    var bitmap by remember(bytes) { mutableStateOf<Bitmap?>(null) }
    var error by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val zoomLabel = stringResource(R.string.crop_zoom)
    val horizontalLabel = stringResource(R.string.crop_horizontal)
    val verticalLabel = stringResource(R.string.crop_vertical)
    val aspect = if (target == "backdrop") CardRenderer.WIDTH.toFloat() / CardRenderer.HEIGHT else 1f
    var crop by rememberSaveable(
        target,
        stateSaver = Saver<ImageCrop, List<Float>>(
            save = { listOf(it.aspect, it.zoom, it.x, it.y) },
            restore = { ImageCrop(it[0], it[1], it[2], it[3]) }
        )
    ) { mutableStateOf(ImageCrop(aspect)) }
    LaunchedEffect(bytes) {
        try {
            bitmap = withContext(Dispatchers.Default) { LocalImages.decode(bytes) }
        } catch (
            e: CancellationException
        ) {
            throw e
        } catch (_: Exception) {
            error = true
        }
    }
    // Bitmap lifetime follows the drawing surface; no repeated decoding while fingers move.
    AlertDialog(onDismissRequest = { if (!saving) dismiss() }, title = { Text(stringResource(R.string.crop)) }, text = {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(EidoTokens.Compact)
        ) {
            bitmap?.let { source ->
                if (target ==
                    "logo"
                ) {
                    Image(
                        source.asImageBitmap(),
                        stringResource(R.string.logo),
                        Modifier.fillMaxWidth().aspectRatio(1f)
                    )
                } else {
                    CropSurface(source, crop, { crop = it }, Modifier.fillMaxWidth().aspectRatio(aspect))
                    Text(stringResource(R.string.crop_gestures), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.crop_zoom))
                    Slider(
                        crop.zoom,
                        {
                            crop = crop.transform(source.width, source.height, 0f, 0f, it / crop.zoom)
                        },
                        valueRange =
                            1f..ImageCrop.MAX_ZOOM,
                        enabled = !saving
                    )
                    Disclosure(R.string.crop_precise) {
                        Text(stringResource(R.string.crop_horizontal))
                        Slider(
                            crop.x.coerceIn(0f, 1f),
                            { crop = crop.copy(x = it) },
                            modifier = Modifier.semantics {
                                contentDescription =
                                    horizontalLabel
                            },
                            enabled = !saving
                        )
                        Text(stringResource(R.string.crop_vertical))
                        Slider(
                            crop.y.coerceIn(0f, 1f),
                            { crop = crop.copy(y = it) },
                            modifier = Modifier.semantics {
                                contentDescription =
                                    verticalLabel
                            },
                            enabled = !saving
                        )
                    }
                    TextButton(onClick = {
                        crop = ImageCrop(aspect)
                    }, enabled = !saving) { Text(stringResource(R.string.crop_reset)) }
                }
            }
            if (bitmap == null && !error) CircularProgressIndicator()
            if (error) Text(stringResource(R.string.error), color = MaterialTheme.colorScheme.error)
            if (saving) LinearProgressIndicator(Modifier.fillMaxWidth())
        }
    }, confirmButton = {
        TextButton(enabled = bitmap != null && !saving, onClick = {
            saving = true
            error = false
            val selected = crop
            scope.launch {
                try {
                    val image =
                        withContext(Dispatchers.Default) {
                            LocalImages.sanitize(
                                bytes,
                                target == "photo",
                                preserveAlpha =
                                    target == "logo",
                                crop = if (target == "logo") null else selected
                            )
                        }
                    save(image)
                } catch (
                    e: CancellationException
                ) {
                    throw e
                } catch (_: Exception) {
                    error = true
                } finally {
                    saving = false
                }
            }
        }) { Text(stringResource(R.string.save)) }
    }, dismissButton = { TextButton(onClick = dismiss, enabled = !saving) { Text(stringResource(R.string.cancel)) } })
}

/**
 * Draws the selected image and maps pan/zoom gestures to bounded crop state.
 */
@Composable internal fun CropSurface(
    bitmap: Bitmap,
    crop: ImageCrop,
    change: (ImageCrop) -> Unit,
    modifier: Modifier = Modifier
) {
    val live = remember(bitmap) { mutableStateOf(crop) }
    SideEffect { live.value = crop }
    val onChange by rememberUpdatedState(change)
    val description = stringResource(R.string.crop_gestures)
    Canvas(
        modifier.testTag("image-crop").semantics { contentDescription = description }.pointerInput(bitmap) {
            detectTransformGestures { centroid, pan, zoom, _ ->
                if (size.width > 0 && size.height > 0) {
                    val next = live.value.transform(
                        bitmap.width,
                        bitmap.height,
                        pan.x / size.width,
                        pan.y / size.height,
                        zoom,
                        centroid.x / size.width,
                        centroid.y / size.height
                    )
                    live.value = next
                    onChange(next)
                }
            }
        }
    ) {
        val bounds = crop.pixels(bitmap.width, bitmap.height)
        drawImage(
            bitmap.asImageBitmap(),
            srcOffset = IntOffset(bounds.left, bounds.top),
            srcSize = IntSize(bounds.width, bounds.height),
            dstSize = IntSize(size.width.toInt(), size.height.toInt())
        )
    }
}
