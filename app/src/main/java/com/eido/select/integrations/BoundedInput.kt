package com.eido.select.integrations

import com.eido.select.domain.Limits
import java.io.ByteArrayOutputStream
import java.io.InputStream

/** API 29-compatible reader that never buffers more than the import limit. */
fun InputStream.readCardText(): String {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = read(buffer)
        if (count < 0) break
        require(output.size() + count <= Limits.FILE_BYTES) { "Input too large" }
        output.write(buffer, 0, count)
    }
    return output.toByteArray().toString(Charsets.UTF_8)
}
