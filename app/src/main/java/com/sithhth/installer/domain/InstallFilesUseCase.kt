package com.sithhth.installer.domain

import com.sithhth.installer.core.InstallConfig

/**
 * Copies every file below a source folder to a target root.
 *
 * Depends only on the [AssetSource]/[FileSink] abstractions, so it contains no
 * Android code and can be tested with plain fakes.
 */
class InstallFilesUseCase(
    private val source: AssetSource,
    private val sink: FileSink,
    private val clock: () -> Long = System::currentTimeMillis,
    private val progressIntervalMs: Long = InstallConfig.PROGRESS_INTERVAL_MS,
) {
    fun execute(
        sourceRoot: String,
        targetRoot: String,
        onProgress: (CopyProgress) -> Unit = {},
    ): InstallReport {
        val startedAt = clock()

        val files = source.listFiles(sourceRoot)
        if (files.isEmpty()) throw NothingToInstallException(sourceRoot)

        val totalBytes = files.fold(0L) { acc, path -> acc + source.sizeOf(path).coerceAtLeast(0L) }
        val tracker = ProgressTracker(totalBytes, progressIntervalMs, clock)

        val copied = files.map { path ->
            val name = path.substringAfterLast('/')
            val written = source.open(path).use { input ->
                sink.write("$targetRoot/$path", input) { bytes ->
                    tracker.add(bytes, name)?.let(onProgress)
                }
            }
            CopiedFile(name, written)
        }
        return InstallReport(copied, clock() - startedAt)
    }
}
