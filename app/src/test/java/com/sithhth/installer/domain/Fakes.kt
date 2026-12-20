package com.sithhth.installer.domain

import java.io.ByteArrayInputStream
import java.io.InputStream

class FakeAssetSource(private val files: Map<String, ByteArray>) : AssetSource {
    override fun listFiles(root: String): List<String> =
        files.keys.filter { it.startsWith(root) }.sorted()

    override fun sizeOf(path: String): Long = files[path]?.size?.toLong() ?: -1L

    override fun open(path: String): InputStream = ByteArrayInputStream(files.getValue(path))
}

class RecordingSink : FileSink {
    val written = linkedMapOf<String, ByteArray>()

    override fun write(target: String, input: InputStream, onBytes: (Long) -> Unit): Long {
        val bytes = input.readBytes()
        written[target] = bytes
        onBytes(bytes.size.toLong())
        return bytes.size.toLong()
    }
}
