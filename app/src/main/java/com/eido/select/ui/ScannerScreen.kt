/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide scanner screen for EIDO Select.
 * Responsibility: Present local application state and coordinate explicit user actions.
 */

package com.eido.select.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.ViewPort
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlashlightOn
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.eido.select.R
import com.eido.select.domain.CardCodec
import com.eido.select.domain.Limits
import com.eido.select.media.LocalImages
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.ChecksumException
import com.google.zxing.DecodeHintType
import com.google.zxing.FormatException
import com.google.zxing.MultiFormatReader
import com.google.zxing.NotFoundException
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Owns camera preview and QR detection lifecycle; decoded input goes through validation and review.
 */
@Composable fun ScannerScreen(
    scanned: (String) -> Unit,
    importFile: () -> Unit,
    error: () -> Unit,
    previewOpen: Boolean = false
) {
    val appUnlocked = LocalAppUnlocked.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current
    var camera by remember { mutableStateOf<Camera?>(null) }
    var torch by remember { mutableStateOf(false) }
    var unsupported by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf(false) }
    var retry by remember { mutableStateOf(0) }
    var success by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current
    var allowed by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                allowed = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycle.lifecycle.addObserver(observer)
        onDispose { lifecycle.lifecycle.removeObserver(observer) }
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }
    val preview = remember { PreviewView(context) }
    val consumed = remember { AtomicBoolean(false) }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri !=
            null
        ) {
            scope.launch {
                try {
                    val text =
                        withContext(Dispatchers.IO) {
                            LocalImages.qr(LocalImages.read(context, uri)).also { CardCodec.decode(it) }
                        }
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
                    success =
                        true
                    scanned(text)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    error()
                }
            }
        }
    }
    LaunchedEffect(previewOpen) {
        if (!previewOpen) {
            consumed.set(false)
            success = false
        }
    }
    val onScan by rememberUpdatedState(scanned)
    val onError by rememberUpdatedState(error)
    DisposableEffect(allowed, lifecycle, appUnlocked, retry) {
        val executor = Executors.newSingleThreadExecutor()
        var provider: ProcessCameraProvider? = null
        var disposed = false
        cameraError = false
        if (allowed && appUnlocked) {
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                if (!disposed) {
                    try {
                        provider = future.get()
                        val cameraPreview = Preview.Builder().build().also {
                            it.surfaceProvider =
                                preview.surfaceProvider
                        }
                        val analysis = ImageAnalysis.Builder().setBackpressureStrategy(
                            ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                        ).build()
                        val reader = MultiFormatReader().apply {
                            setHints(
                                mapOf(
                                    DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                                    DecodeHintType.CHARACTER_SET to "UTF-8"
                                )
                            )
                        }
                        analysis.setAnalyzer(executor) { image ->
                            try {
                                if (!consumed.get()) {
                                    val plane = image.planes[0]
                                    val buffer = plane.buffer
                                    val bytes = ByteArray(buffer.remaining())
                                    buffer.get(bytes)
                                    val luminance = ByteArray(image.width * image.height)
                                    for (y in 0 until image.height) {
                                        for (x in 0 until image.width) {
                                            luminance[
                                                y * image.width +
                                                    x
                                            ] =
                                                bytes[y * plane.rowStride + x * plane.pixelStride]
                                        }
                                    }
                                    val crop = image.cropRect
                                    val side = (minOf(crop.width(), crop.height()) * EidoTokens.ScannerGuideFraction)
                                        .toInt().coerceAtLeast(1)
                                    val left = crop.centerX() - side / 2
                                    val top = crop.centerY() - side / 2
                                    val source =
                                        PlanarYUVLuminanceSource(
                                            luminance,
                                            image.width,
                                            image.height,
                                            left,
                                            top,
                                            side,
                                            side,
                                            false
                                        )
                                    val result = reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
                                    if (result.toByteArray().size <= Limits.FILE_BYTES &&
                                        consumed.compareAndSet(false, true)
                                    ) {
                                        val valid = runCatching { CardCodec.decode(result) }.isSuccess
                                        ContextCompat.getMainExecutor(context).execute {
                                            unsupported = !valid
                                            if (!valid) {
                                                consumed.set(false)
                                                return@execute
                                            }
                                            success =
                                                true
                                            view.performHapticFeedback(
                                                android.view.HapticFeedbackConstants.KEYBOARD_TAP
                                            )
                                            onScan(result)
                                        }
                                    }
                                }
                            } catch (
                                _: NotFoundException
                            ) { /* A frame without a QR is expected. */ } catch (
                                _: ChecksumException
                            ) { /* Wait for a readable frame. */ } catch (
                                _: FormatException
                            ) { /* Wait for a valid symbol. */ } finally {
                                reader.reset()
                                image.close()
                            }
                        }
                        camera =
                            provider!!.bindToLifecycle(
                                lifecycle,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                UseCaseGroup.Builder()
                                    .setViewPort(
                                        ViewPort.Builder(
                                            android.util.Rational(1, 1),
                                            preview.display?.rotation ?: android.view.Surface.ROTATION_0
                                        )
                                            .setScaleType(ViewPort.FILL_CENTER).build()
                                    )
                                    .addUseCase(cameraPreview).addUseCase(analysis).build()
                            )
                    } catch (
                        _: java.util.concurrent.ExecutionException
                    ) {
                        cameraError = true
                        onError()
                    } catch (
                        _: IllegalArgumentException
                    ) {
                        cameraError = true
                        onError()
                    } catch (_: IllegalStateException) {
                        cameraError = true
                        onError()
                    } catch (_: NullPointerException) {
                        // CameraX may reject vendor dynamic-range metadata during binding.
                        cameraError = true
                        onError()
                    }
                }
            }, ContextCompat.getMainExecutor(context))
        }
        onDispose {
            disposed = true
            camera?.cameraControl?.enableTorch(false)
            provider?.unbindAll()
            camera = null
            executor.shutdown()
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val previewHeight = maxWidth - EidoTokens.Page * 2

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Page),
            verticalArrangement = Arrangement.spacedBy(EidoTokens.Space)
        ) {
            Row(Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.scan), Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
                if (camera?.cameraInfo?.hasFlashUnit() ==
                    true
                ) {
                    IconToggleButton(torch, {
                        torch = it
                        camera?.cameraControl?.enableTorch(it)
                    }) { Icon(Icons.Outlined.FlashlightOn, stringResource(R.string.torch)) }
                }
            }
            Text(
                stringResource(R.string.scan_frame_help),
                style = MaterialTheme.typography.bodyMedium,
                color = EidoTokens.Silver
            )
            ScannerViewfinder(
                success,
                Modifier.fillMaxWidth().height(previewHeight).testTag("scanner-preview"),
                cameraActive = camera != null && !cameraError
            ) {
                if (allowed) {
                    AndroidView(factory = { preview }, modifier = Modifier.fillMaxSize())
                } else {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(EidoTokens.Section),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(EidoTokens.Space, Alignment.CenterVertically)
                    ) {
                        Icon(
                            Icons.Outlined.QrCodeScanner,
                            null,
                            Modifier.size(EidoTokens.AvatarLarge),
                            tint = EidoTokens.EidoAccent
                        )
                    }
                }
            }
            if (unsupported) Text(stringResource(R.string.scanner_unsupported))
            if (allowed && camera == null) {
                Text(stringResource(if (cameraError) R.string.scanner_unavailable else R.string.scanner_loading))
                if (cameraError) TextButton(onClick = { retry++ }) { Text(stringResource(R.string.retry)) }
            }
            if (!allowed) {
                Button(
                    onClick = { permission.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.camera_permission))
                }
            }
            Text(
                stringResource(if (allowed) R.string.scan_privacy_hint else R.string.camera_denied),
                style = MaterialTheme.typography.bodySmall,
                color = EidoTokens.Silver
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                FilledTonalIconButton(
                    onClick = {
                        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.size(EidoTokens.TouchTarget)
                ) { Icon(Icons.Outlined.PhotoLibrary, stringResource(R.string.gallery_qr)) }
                FilledTonalIconButton(onClick = importFile, modifier = Modifier.size(EidoTokens.TouchTarget)) {
                    Icon(Icons.Outlined.UploadFile, stringResource(R.string.import_file))
                }
                if (success) {
                    TextButton(onClick = {
                        success = false
                        consumed.set(false)
                    }) { Text(stringResource(R.string.scan_again)) }
                }
            }
        }
    }
}
