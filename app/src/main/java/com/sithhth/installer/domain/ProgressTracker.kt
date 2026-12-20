package com.sithhth.installer.domain

/**
 * Accumulates copied bytes and throttles UI notifications.
 * Pure Kotlin with an injectable clock so it is trivially unit-testable.
 */
class ProgressTracker(
    private val totalBytes: Long,
    private val minIntervalMs: Long,
    private val clock: () -> Long = System::currentTimeMillis,
) {
    private var doneBytes = 0L
    private var lastEmit = 0L
    private var hasEmitted = false

    /** @return a progress snapshot, or null when throttled. */
    fun add(bytes: Long, currentFile: String): CopyProgress? {
        doneBytes += bytes
        val now = clock()
        val finished = totalBytes > 0 && doneBytes >= totalBytes
        if (hasEmitted && now - lastEmit < minIntervalMs && !finished) return null
        hasEmitted = true
        lastEmit = now
        return CopyProgress(doneBytes, totalBytes, currentFile)
    }
}
