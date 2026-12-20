package com.sithhth.installer.domain

import java.io.InputStream

/** Where the files to install come from (read side). */
interface AssetSource {
    /** Every file (not directory) below [root], as full asset paths. */
    fun listFiles(root: String): List<String>

    /** Size in bytes, or -1 when it cannot be known cheaply. */
    fun sizeOf(path: String): Long

    fun open(path: String): InputStream
}

/** Where the files are written to (write side). */
interface FileSink {
    /**
     * Writes [input] to [target], creating parent directories and replacing any
     * existing file. Implementations must verify the result.
     *
     * @return bytes written.
     */
    fun write(target: String, input: InputStream, onBytes: (Long) -> Unit): Long
}

/** Tells which write strategy is currently possible. */
fun interface AccessChecker {
    fun check(): AccessState
}
