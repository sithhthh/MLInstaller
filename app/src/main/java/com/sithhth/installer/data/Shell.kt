package com.sithhth.installer.data

import java.io.OutputStream

data class ShellResult(val exitCode: Int, val output: String)

/** A running shell command whose standard input can be fed with data. */
interface ShellProcess {
    val stdin: OutputStream

    /** Blocks until the command exits (call after closing [stdin]). */
    fun awaitResult(): ShellResult
}

/** Minimal shell abstraction so the file sink can be tested without Shizuku. */
interface Shell {
    fun start(command: String): ShellProcess

    fun run(command: String): ShellResult
}
