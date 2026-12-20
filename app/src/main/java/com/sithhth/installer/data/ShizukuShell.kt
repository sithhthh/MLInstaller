package com.sithhth.installer.data

import rikka.shizuku.Shizuku
import java.io.OutputStream

/**
 * Runs commands with the privileges of Shizuku (adb shell).
 *
 * `Shizuku.newProcess` is not part of the public API since 13.x, so it is
 * resolved once through reflection.
 */
class ShizukuShell : Shell {

    override fun start(command: String): ShellProcess = ProcessAdapter(newProcess(command))

    override fun run(command: String): ShellResult {
        val process = newProcess(command)
        val out = process.inputStream.bufferedReader().use { it.readText() }
        val err = process.errorStream.bufferedReader().use { it.readText() }
        return ShellResult(process.waitFor(), (out + err).trim())
    }

    private fun newProcess(command: String): Process =
        newProcessMethod.invoke(null, arrayOf("sh", "-c", command), null, null) as Process

    private class ProcessAdapter(private val process: Process) : ShellProcess {
        override val stdin: OutputStream get() = process.outputStream

        override fun awaitResult(): ShellResult {
            val err = process.errorStream.bufferedReader().use { it.readText() }.trim()
            return ShellResult(process.waitFor(), err)
        }
    }

    private companion object {
        val newProcessMethod by lazy {
            Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java,
            ).apply { isAccessible = true }
        }
    }
}
