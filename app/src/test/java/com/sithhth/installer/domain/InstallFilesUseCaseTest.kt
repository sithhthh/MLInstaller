package com.sithhth.installer.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class InstallFilesUseCaseTest {

    private val files = mapOf(
        "root/a/one.bin" to ByteArray(10),
        "root/two.bin" to ByteArray(5),
    )

    @Test
    fun copiesEveryFileBelowTheTargetRoot() {
        val sink = RecordingSink()

        val report = InstallFilesUseCase(FakeAssetSource(files), sink).execute("root", "/target")

        assertEquals(setOf("/target/root/a/one.bin", "/target/root/two.bin"), sink.written.keys)
        assertEquals(listOf("one.bin", "two.bin"), report.files.map { it.name })
        assertEquals(listOf(10L, 5L), report.files.map { it.bytes })
    }

    @Test(expected = NothingToInstallException::class)
    fun failsWhenThereIsNothingToCopy() {
        InstallFilesUseCase(FakeAssetSource(emptyMap()), RecordingSink()).execute("root", "/target")
    }

    @Test
    fun reportsProgressUpToTheTotal() {
        val updates = mutableListOf<CopyProgress>()

        InstallFilesUseCase(FakeAssetSource(files), RecordingSink(), progressIntervalMs = 0)
            .execute("root", "/target") { updates += it }

        assertEquals(15L, updates.last().totalBytes)
        assertEquals(15L, updates.last().doneBytes)
        assertEquals(100, updates.last().percent)
    }
}
