package com.sithhth.installer.core

import java.io.InputStream
import java.io.OutputStream

/**
 * Copies this stream into [out] using the caller-provided [buffer].
 * [onBytes] is invoked after every chunk with the chunk size.
 *
 * @return total number of bytes copied.
 */
fun InputStream.copyWithProgress(
    out: OutputStream,
    buffer: ByteArray,
    onBytes: (Long) -> Unit,
): Long {
    var total = 0L
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        out.write(buffer, 0, read)
        total += read
        onBytes(read.toLong())
    }
    return total
}
