package com.eido.select.intelligence

import android.content.Context
import android.net.Uri
import com.eido.select.domain.*
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import javax.inject.Inject
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

object ModelCatalog {
    const val VERSION = 1
    val models = listOf(
        ModelDescriptor(
            id = "qwen3-06b-int8", displayName = "Qwen3 0.6B · Lite", version = "8d42ab5f1db14cad987fac57aeb17d070f9e180d",
            architecture = "Qwen3", parameterCount = "0.6B", quantization = "Dynamic INT8", fileSize = 613722264,
            downloadUrl = "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/8d42ab5f1db14cad987fac57aeb17d070f9e180d/Qwen3-0.6B.litertlm",
            sha256 = "c5f39b4191926786c3e6668b62af4d6eb15248dfc7a5348252a9b406f33f2108",
            license = "Apache-2.0", licenseUrl = "https://huggingface.co/Qwen/Qwen3-0.6B/blob/main/LICENSE",
            supportedLanguages = listOf(
                "en",
                "es"
            ),
            supportedBackends = listOf(InferenceBackend.CPU, InferenceBackend.GPU),
            contextLength = 4096, recommendedMemory = 3L * 1024 * 1024 * 1024
        ),
        ModelDescriptor(
            id = "gemma4-e2b", displayName = "Gemma 4 E2B · Advanced", version = "2e12bfd869b2962984f97a1f2a26807316d534cc",
            architecture = "Gemma4", parameterCount = "E2B", quantization = "LiteRT mixed precision", fileSize = 2588147712,
            downloadUrl = "https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/2e12bfd869b2962984f97a1f2a26807316d534cc/gemma-4-E2B-it.litertlm",
            sha256 = "181938105e0eefd105961417e8da75903eacda102c4fce9ce90f50b97139a63c",
            license = "Apache-2.0", licenseUrl = "https://huggingface.co/google/gemma-4-E2B-it",
            supportedLanguages = listOf(
                "en",
                "es"
            ),
            supportedBackends = listOf(InferenceBackend.CPU, InferenceBackend.GPU), contextLength = 4096,
            recommendedMemory = 6L * 1024 * 1024 * 1024, tier = "Advanced"
        ),
        ModelDescriptor(
            id = "embeddinggemma2-text-270m", displayName = "EmbeddingGemma 2 Text 270M", version = "9be6e8b90982095dc05c2bd162e4b954ee4dbac7",
            architecture = "EmbeddingGemma2", parameterCount = "270M", quantization = "INT4 QAT", fileSize = 164626432,
            downloadUrl = "https://huggingface.co/litert-community/embeddinggemma-2-text-270m-litert-lm/resolve/9be6e8b90982095dc05c2bd162e4b954ee4dbac7/embeddinggemma-2-text-270m.litertlm",
            sha256 = "2d079ee2f6f066b1f368e8d7c819f55214eaef1d0513b312321901f30ab286fb",
            license = "Apache-2.0", licenseUrl = "https://huggingface.co/google/embeddinggemma-2",
            supportedLanguages = listOf(
                "en",
                "es"
            ),
            supportedBackends = listOf(InferenceBackend.CPU), contextLength = 512,
            recommendedMemory = 1024L * 1024 * 1024, purpose = ModelPurpose.EMBEDDING
        )
    )
}

/** Network boundary: downloads fixed catalog URLs only; never accepts prompts or contact data. */
class ModelStore @Inject constructor(@ApplicationContext private val context: Context) {
    private val mutex = Mutex()
    private val root get() = context.filesDir.resolve("models").apply { mkdirs() }
    fun file(model: ModelDescriptor): File {
        require(model in ModelCatalog.models)
        return root.resolve("${model.id}.litertlm")
    }
    fun installed(model: ModelDescriptor) = file(model).let { it.isFile && it.length() == model.fileSize }
    suspend fun remove(model: ModelDescriptor) = withContext(Dispatchers.IO) {
        mutex.withLock {
            check(!file(model).exists() || file(model).delete())
            root.resolve("${model.id}.part").delete()
            context.cacheDir.resolve("models/${model.id}").deleteRecursively()
            root.listFiles()?.filter { it.name.startsWith("${model.id}.litertlm_") }?.forEach { check(it.delete()) }
            Unit
        }
    }
    suspend fun import(model: ModelDescriptor, uri: Uri, progress: (Long) -> Unit) = withContext(Dispatchers.IO) {
        mutex.withLock {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
                if (descriptor.length >=
                    0
                ) {
                    require(descriptor.length == model.fileSize) { "Model size does not match catalog" }
                }
            }
            context.contentResolver.openInputStream(uri)?.use { install(model, it, progress) }
                ?: error("Cannot read model")
        }
    }
    suspend fun download(model: ModelDescriptor, progress: (Long) -> Unit) = withContext(Dispatchers.IO) {
        mutex.withLock {
            require(model in ModelCatalog.models)
            var url = URL(model.downloadUrl)
            var connection: HttpURLConnection? = null
            val partial = root.resolve("${model.id}.part")
            if (partial.length() >= model.fileSize) check(partial.delete())
            val offset = partial.length()
            try {
                for (redirect in 0..5) {
                    require(url.protocol == "https")
                    connection =
                        (url.openConnection() as HttpURLConnection).apply {
                            connectTimeout = 15000
                            readTimeout = 15000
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
            } catch (e: CancellationException) {
                partial.delete()
                throw e
            } finally {
                connection?.disconnect()
            }
        }
    }
    private suspend fun install(
        model: ModelDescriptor,
        input: InputStream,
        progress: (Long) -> Unit,
        offset: Long = 0,
        retainNetworkFailure: Boolean = false
    ) {
        require(model.fileSize in 1..IntelligenceLimits.MODEL_BYTES)
        check(root.usableSpace >= model.fileSize - offset + IntelligenceLimits.STORAGE_RESERVE) {
            "Insufficient storage"
        }
        val temp = root.resolve("${model.id}.part")
        val hash = MessageDigest.getInstance("SHA-256")
        var keepPartial = false
        try {
            var total = offset
            if (offset > 0) {
                require(temp.length() == offset)
                temp.inputStream().use { prior ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val n = prior.read(buffer)
                        if (n <
                            0
                        ) {
                            break
                        }
                        hash.update(buffer, 0, n)
                    }
                }
            }
            FileOutputStream(temp, offset > 0).use { output ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read < 0) break
                    total += read
                    require(total <= model.fileSize) { "Model exceeds declared size" }
                    hash.update(buffer, 0, read)
                    output.write(buffer, 0, read)
                    progress(total)
                }
                output.fd.sync()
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
        } catch (e: IOException) {
            keepPartial =
                retainNetworkFailure && currentCoroutineContext().isActive && temp.length() in 1 until model.fileSize
            throw e
        } finally {
            if (!keepPartial) temp.delete()
        }
    }
    suspend fun verify(model: ModelDescriptor) = withContext(Dispatchers.IO) {
        check(installed(model))
        val hash = MessageDigest.getInstance("SHA-256")
        file(model).inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                currentCoroutineContext().ensureActive()
                val n = input.read(buffer)
                if (n <
                    0
                ) {
                    break
                }
                hash.update(buffer, 0, n)
            }
        }
        check(hash.digest().joinToString("") { "%02x".format(it) } == model.sha256)
    }
}
