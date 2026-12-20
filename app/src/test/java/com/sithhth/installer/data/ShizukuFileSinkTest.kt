package com.sithhth.installer.data

import com.sithhth.installer.domain.VerificationException
import com.sithhth.installer.domain.WriteFailedException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.OutputStream

private class FakeShell(
    private val statOutput: String,
    private val exitCode: Int = 0,
) : Shell {
    val commands = mutableListOf<String>()
    val stdinData = ByteArrayOutputStream()

    override fun start(command: String): ShellProcess {
        commands += command
        return object : ShellProcess {
            override val stdin: OutputStream = stdinData
            override fun awaitResult() = ShellResult(exitCode, if (exitCode == 0) "" else "denied")
        }
    }

    override fun run(command: String): ShellResult {
        commands += command
        return ShellResult(0, statOutput)
    }
}

class ShizukuFileSinkTest {

    private val data = byteArrayOf(1, 2, 3, 4, 5)

    @Test
    fun streamsBytesIntoTheShellAndVerifiesSize() {
        val shell = FakeShell(statOutput = "5\n")

        val written = ShizukuFileSink(shell, bufferSize = 2)
            .write("/t/dir/file.bin", ByteArrayInputStream(data)) {}

        assertEquals(5L, written)
        assertArrayEquals(data, shell.stdinData.toByteArray())
        assertTrue(shell.commands.first().contains("mkdir -p '/t/dir'"))
        assertTrue(shell.commands.first().contains("cat > '/t/dir/file.bin'"))
    }

    @Test(expected = VerificationException::class)
    fun failsWhenReportedSizeDiffers() {
        ShizukuFileSink(FakeShell(statOutput = "4"), bufferSize = 2)
            .write("/t/file.bin", ByteArrayInputStream(data)) {}
    }

    @Test(expected = WriteFailedException::class)
    fun failsWhenTheShellExitsWithError() {
        ShizukuFileSink(FakeShell(statOutput = "5", exitCode = 1), bufferSize = 2)
            .write("/t/file.bin", ByteArrayInputStream(data)) {}
    }
}
