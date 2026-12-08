/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide model store for EIDO Select.
 * Responsibility: Provide bounded local intelligence infrastructure without remote inference.
 */

package com.eido.select.intelligence

import android.content.Context
import com.eido.select.domain.InferenceBackend
import com.eido.select.domain.IntelligenceLimits
import com.eido.select.domain.Limits
import com.eido.select.domain.ModelDescriptor
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Fixed product manifest. Updating weights requires a reviewed revision and integrity hash. */
object IntegratedModel {
    val descriptor = ModelDescriptor(
        id = "qwen3-06b-int8",
        displayName = "Qwen3 0.6B INT8",
        version = "8d42ab5f1db14cad987fac57aeb17d070f9e180d",
        architecture = "Qwen3", parameterCount = "0.6B", quantization = "Dynamic INT8", fileSize = 613722264,
        downloadUrl = "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/" +
            "8d42ab5f1db14cad987fac57aeb17d070f9e180d/Qwen3-0.6B.litertlm",
        sha256 = "c5f39b4191926786c3e6668b62af4d6eb15248dfc7a5348252a9b406f33f2108",
        license = "Apache-2.0", licenseUrl = "https://huggingface.co/Qwen/Qwen3-0.6B/blob/main/LICENSE",
        supportedLanguages = listOf(
            "en",
            "es"
        ),
        supportedBackends = listOf(InferenceBackend.CPU),
        contextLength = 4096, recommendedMemory = 3L * 1024 * 1024 * 1024
    )
}

/** Network boundary: downloads fixed catalog URLs only; never accepts prompts or contact data. */
class ModelStore @Inject constructor(@ApplicationContext private val context: Context) {
    /**
     * Shared constants and construction rules for ModelStore; no per-instance mutable user state.
     */
    private companion object {
        const val BUFFER_BYTES = 64 * 1024
        const val NETWORK_TIMEOUT_MILLIS = 15_000
        const val MAX_REDIRECTS = 5
        const val HTTPS_PORT = 443
    }

    /** Runs only after an app update has stopped the previous process and its native engines. */
    suspend fun cleanupLegacy() = withContext(Dispatchers.IO) {
        mutex.withLock { LegacyModelCleanup(root, context.cacheDir.resolve("models")).run() }
    }
    private val mutex = Mutex()
    private val root get() = context.filesDir.resolve("models").apply { mkdirs() }

    /**
     * Returns only the pinned product model path inside app-private storage.
     */
    fun file(model: ModelDescriptor): File {
        require(model == IntegratedModel.descriptor)
        return root.resolve("${model.id}.litertlm")
    }

    /**
     * Checks expected presence and size; full hash verification remains mandatory before loading.
     */
    fun installed(model: ModelDescriptor) = file(model).let { it.isFile && it.length() == model.fileSize }

    /** Caller must release the native engine first. Removes weights and generated caches, never user records. */
    suspend fun remove(model: ModelDescriptor) = withContext(Dispatchers.IO) {
        mutex.withLock {
            require(model == IntegratedModel.descriptor)
            deleteOwnedModelArtifact(root, "${model.id}.litertlm")
            deleteOwnedModelArtifact(root, "${model.id}.part")
            deleteOwnedModelArtifact(context.cacheDir.resolve("models"), model.id)
            deleteOwnedModelArtifact(context.cacheDir, "inference")
            root.listFiles()?.filter { it.name.startsWith("${model.id}.litertlm_") }?.forEach {
                deleteOwnedModelArtifact(root, it.name)
            }
            Unit
        }
    }

    /**
     * Downloads only the pinned model with bounded HTTPS redirects, resumable transfer and verified
     * installation.
     */
    suspend fun download(model: ModelDescriptor, progress: (Long) -> Unit) = withContext(Dispatchers.IO) {
        mutex.withLock {
            require(model == IntegratedModel.descriptor)
            var url = URL(model.downloadUrl)
            var connection: HttpURLConnection? = null
            val partial = root.resolve("${model.id}.part")
            if (partial.length() >= model.fileSize) check(partial.delete())
            val offset = partial.length()
            check(root.usableSpace >= model.fileSize - offset + Limits.STORAGE_RESERVE) { "Insufficient storage" }
            try {
                for (redirect in 0..MAX_REDIRECTS) {
                    require(
                        url.protocol == "https" && url.userInfo == null &&
                            (url.port == -1 || url.port == HTTPS_PORT)
                    ) {
                        "Model redirects must retain authenticated HTTPS without user credentials"
                    }
                    connection =
                        (url.openConnection() as HttpURLConnection).apply {
                            connectTimeout = NETWORK_TIMEOUT_MILLIS
                            readTimeout = NETWORK_TIMEOUT_MILLIS
                            instanceFollowRedirects =
                                false
                        }
                    if (offset > 0) connection.setRequestProperty("Range", "bytes=$offset-")
                    val code = connection.responseCode
                    if (code in 300..399) {
                        val next = URL(url, connection.getHeaderField("Location") ?: error("Missing redirect"))
                        connection.disconnect()
                        url = next
                    } else {
                        check(code == 200 || code == 206) { "Model download denied or unavailable ($code)" }
                        break
                    }
                }
                val current = checkNotNull(connection)
                check(current.responseCode == 200 || current.responseCode == 206)
                val resumed = if (current.responseCode == 206) offset else 0L
                if (current.responseCode ==
                    206
                ) {
                    require(
                        current.getHeaderField(
                            "Content-Range"
                        )?.matches(Regex("bytes $offset-[0-9]+/${model.fileSize}")) ==
                            true
                    ) { "Invalid resumed response" }
                }
                if (current.contentLengthLong >= 0) require(current.contentLengthLong == model.fileSize - resumed)
                current.inputStream.use { install(model, it, progress, resumed, retainNetworkFailure = true) }
            } finally {
                connection?.disconnect()
            }
        }
    }

    /** Writes a bounded partial stream and atomically publishes only the pinned verified model. */
    internal suspend fun install(
        model: ModelDescriptor,
        input: InputStream,
        progress: (Long) -> Unit,
        offset: Long = 0,
        retainNetworkFailure: Boolean = false
    ) {
        require(model == IntegratedModel.descriptor)
        require(model.fileSize in 1..IntelligenceLimits.MODEL_BYTES && offset in 0 until model.fileSize)
        check(root.usableSpace >= model.fileSize - offset + Limits.STORAGE_RESERVE) {
            "Insufficient storage"
        }
        val temp = root.resolve("${model.id}.part")
        val hash = MessageDigest.getInstance("SHA-256")
        var keepPartial = false
        try {
            if (offset > 0) hashFile(temp, offset, hash)
            val total = FileOutputStream(temp, offset > 0).use { output ->
                copyToModel(input, output, hash, model.fileSize, offset, progress).also { output.fd.sync() }
            }
            require(
                total == model.fileSize && hash.digest().joinToString("") {
                    "%02x".format(it)
                } == model.sha256
            ) { "Model integrity check failed" }
            java.nio.file.Files.move(
                temp.toPath(),
                file(model).toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE
            )
        } catch (e: CancellationException) {
            keepPartial = retainPartial(retainNetworkFailure, temp, model)
            throw e
        } catch (e: IOException) {
            keepPartial =
                retainPartial(retainNetworkFailure, temp, model)
            throw e
        } finally {
            if (!keepPartial) deleteOwnedModelArtifact(root, temp.name)
        }
    }

    /** A partial is never loaded; resumption rehashes the complete prefix before final verification. */
    private fun retainPartial(enabled: Boolean, file: File, model: ModelDescriptor): Boolean {
        val bytes = file.length()
        return enabled && bytes in 1 until model.fileSize
    }

    /** Hashes exactly the expected bytes; truncation/growth is rejected without unbounded reading. */
    private suspend fun hashFile(source: File, expected: Long, hash: MessageDigest) {
        require(source.length() == expected)
        source.inputStream().use { input ->
            val buffer = ByteArray(BUFFER_BYTES)
            var total = 0L
            while (true) {
                currentCoroutineContext().ensureActive()
                val count = input.read(buffer)
                if (count < 0) break
                total += count
                require(total <= expected)
                hash.update(buffer, 0, count)
            }
            require(total == expected)
        }
    }

    /** Bounded stream loop shared by normal and resumed network transfer; progress includes the prior prefix. */
    private suspend fun copyToModel(
        input: InputStream,
        output: FileOutputStream,
        hash: MessageDigest,
        limit: Long,
        offset: Long,
        progress: (Long) -> Unit
    ): Long {
        val buffer = ByteArray(BUFFER_BYTES)
        var total = offset
        while (true) {
            currentCoroutineContext().ensureActive()
            val count = input.read(buffer)
            if (count < 0) break
            total += count
            require(total <= limit) { "Model exceeds declared size" }
            hash.update(buffer, 0, count)
            output.write(buffer, 0, count)
            progress(total)
        }
        return total
    }

    /** Full pinned hash verification is required before every native load, not just installation. */
    suspend fun verify(model: ModelDescriptor) = withContext(Dispatchers.IO) {
        check(installed(model))
        val hash = MessageDigest.getInstance("SHA-256")
        hashFile(file(model), model.fileSize, hash)
        check(hash.digest().joinToString("") { "%02x".format(it) } == model.sha256)
    }
}
