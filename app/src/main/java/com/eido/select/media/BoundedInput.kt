/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide bounded input for EIDO Select.
 * Responsibility: Adapt explicit application operations to validated Android platform boundaries.
 */

package com.eido.select.media

import com.eido.select.domain.Limits
import java.io.ByteArrayOutputStream
import java.io.InputStream

/** API 29-compatible reader that never buffers more than the import limit. */
fun InputStream.readBoundedBytes(limit: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = read(buffer)
        if (count < 0) break
        require(output.size() + count <= limit) { "Input too large" }
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}

/**
 * Reads bounded interchange text from the caller-owned stream using the supported encoding.
 */

fun InputStream.readCardText(): String = readBoundedBytes(Limits.FILE_BYTES).toString(Charsets.UTF_8)
