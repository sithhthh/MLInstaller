package com.sithhth.installer.data

import com.sithhth.installer.core.InstallConfig
import com.sithhth.installer.core.copyWithProgress
import com.sithhth.installer.domain.FileSink
import com.sithhth.installer.domain.VerificationException
import com.sithhth.installer.domain.WriteFailedException
import java.io.IOException
import java.io.InputStream

/**
 * Streams data straight into `cat > target` running in a privileged shell.
 * No temporary copy is made, so every byte is written only once.
 */
class ShizukuFileSink(
    private val shell: Shell,
    private val bufferSize: Int = InstallConfig.BUFFER_SIZE,
) : FileSink {

    override fun write(target: String, input: InputStream, onBytes: (Long) -> Unit): Long {
        val dir = target.substringBeforeLast('/')
        val process = shell.start("mkdir -p ${quote(dir)} && rm -f ${quote(target)} && cat > ${quote(target)}")

        var written = 0L
        var pipeError: IOException? = null
        try {
            // Closing stdin signals EOF to `cat`.
            process.stdin.use { out ->
                written = input.copyWithProgress(out, ByteArray(bufferSize), onBytes)
            }
        } catch (e: IOException) {
            pipeError = e   // usually "broken pipe": the shell command failed early
        }

        val result = process.awaitResult()
        if (result.exitCode != 0 || pipeError != null) {
            val reason = result.output.ifEmpty { pipeError?.message ?: "exit code ${result.exitCode}" }
            throw WriteFailedException("Shell write failed: $reason", pipeError)
        }

        val actual = shell.run("stat -c %s ${quote(target)}").output.trim().toLongOrNull()
        if (actual != written) throw VerificationException(target, written, actual)
        return written
    }

    /** Single-quotes [value] for `sh`, escaping embedded quotes. */
    private fun quote(value: String) = "'" + value.replace("'", "'\\''") + "'"
}
