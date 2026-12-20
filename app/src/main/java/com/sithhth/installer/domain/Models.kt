package com.sithhth.installer.domain

/** Snapshot of the copy operation, safe to show in the UI. */
data class CopyProgress(
    val doneBytes: Long,
    val totalBytes: Long,
    val currentFile: String,
) {
    /** 0..100, or null when the total size is unknown. */
    val percent: Int?
        get() = if (totalBytes > 0) (doneBytes * 100 / totalBytes).toInt().coerceIn(0, 100) else null

    val megabytesDone: Long
        get() = doneBytes / (1024 * 1024)
}

data class CopiedFile(val name: String, val bytes: Long)

data class InstallReport(val files: List<CopiedFile>, val elapsedMs: Long)

/** What the app is currently allowed to do with the storage. */
enum class AccessState {
    SHIZUKU_READY,
    SHIZUKU_PERMISSION_NEEDED,
    STORAGE_PERMISSION_NEEDED,
    DIRECT_READY,
}
