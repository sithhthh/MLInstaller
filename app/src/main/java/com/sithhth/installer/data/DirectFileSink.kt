package com.sithhth.installer.data

import com.sithhth.installer.core.InstallConfig
import com.sithhth.installer.core.copyWithProgress
import com.sithhth.installer.domain.FileSink
import com.sithhth.installer.domain.VerificationException
import com.sithhth.installer.domain.WriteFailedException
import java.io.File
import java.io.IOException
import java.io.InputStream

/** Writes with plain `java.io` (works where the app may touch the target path). */
class DirectFileSink(
    private val bufferSize: Int = InstallConfig.BUFFER_SIZE,
) : FileSink {

    override fun write(target: String, input: InputStream, onBytes: (Long) -> Unit): Long {
        val file = File(target)
        file.parentFile?.let { dir ->
            if (!dir.exists() && !dir.mkdirs()) {
                throw WriteFailedException("Cannot create directory: ${dir.path}")
            }
        }

        val written = try {
            file.outputStream().use { out ->
                input.copyWithProgress(out, ByteArray(bufferSize), onBytes)
            }
        } catch (e: IOException) {
            throw WriteFailedException("Cannot write ${file.path}: ${e.message}", e)
        }

        if (file.length() != written) {
            throw VerificationException(file.path, written, file.length())
        }
        return written
    }
}
