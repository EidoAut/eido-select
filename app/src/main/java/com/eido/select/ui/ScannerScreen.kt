package com.eido.select.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.eido.select.R
import com.eido.select.domain.Limits
import com.google.zxing.*
import com.google.zxing.common.HybridBinarizer
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable fun ScannerScreen(scanned: (String) -> Unit, importFile: () -> Unit, error: () -> Unit) {
    val context = LocalContext.current; val lifecycle = LocalLifecycleOwner.current
    var allowed by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { allowed = it }
    val preview = remember { PreviewView(context) }; val consumed = remember { AtomicBoolean(false) }
    val onScan by rememberUpdatedState(scanned); val onError by rememberUpdatedState(error)
    DisposableEffect(allowed, lifecycle) {
        val executor = Executors.newSingleThreadExecutor(); var provider: ProcessCameraProvider? = null; var disposed = false
        if (allowed) {
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({ if (!disposed) {
                try {
                    provider = future.get()
                    val cameraPreview = Preview.Builder().build().also { it.surfaceProvider = preview.surfaceProvider }
                    val analysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
                    val reader = MultiFormatReader().apply { setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE), DecodeHintType.CHARACTER_SET to "UTF-8")) }
                    analysis.setAnalyzer(executor) { image ->
                        try {
                            if (!consumed.get()) {
                                val plane = image.planes[0]; val buffer = plane.buffer; val bytes = ByteArray(buffer.remaining()); buffer.get(bytes)
                                val luminance = ByteArray(image.width * image.height)
                                for (y in 0 until image.height) for (x in 0 until image.width) luminance[y * image.width + x] = bytes[y * plane.rowStride + x * plane.pixelStride]
                                val source = PlanarYUVLuminanceSource(luminance, image.width, image.height, 0, 0, image.width, image.height, false)
                                val result = reader.decodeWithState(BinaryBitmap(HybridBinarizer(source))).text
                                if (result.toByteArray().size <= Limits.FILE_BYTES && consumed.compareAndSet(false, true)) ContextCompat.getMainExecutor(context).execute { onScan(result) }
                            }
                        } catch (_: NotFoundException) { /* A frame without a QR is expected. */ }
                        catch (_: ChecksumException) { /* Wait for a readable frame. */ }
                        catch (_: FormatException) { /* Wait for a valid symbol. */ }
                        finally { reader.reset(); image.close() }
                    }
                    provider!!.bindToLifecycle(lifecycle, CameraSelector.DEFAULT_BACK_CAMERA, cameraPreview, analysis)
                } catch (_: java.util.concurrent.ExecutionException) { onError() }
                catch (_: IllegalArgumentException) { onError() }
                catch (_: IllegalStateException) { onError() }
            } }, ContextCompat.getMainExecutor(context))
        }
        onDispose { disposed = true; provider?.unbindAll(); executor.shutdown() }
    }
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.scan), style = MaterialTheme.typography.headlineLarge); Text(stringResource(R.string.scan_hint))
        if (allowed) { AndroidView(factory = { preview }, modifier = Modifier.fillMaxWidth().weight(1f)); Text(stringResource(R.string.scanning)) }
        else { Text(stringResource(R.string.camera_denied)); Button(onClick = { permission.launch(Manifest.permission.CAMERA) }) { Text(stringResource(R.string.camera_permission)) } }
        OutlinedButton(onClick = importFile, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.import_file)) }
    }
}
