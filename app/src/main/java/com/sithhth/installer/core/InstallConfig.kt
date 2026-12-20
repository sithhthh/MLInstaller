package com.sithhth.installer.core

/** Central place for tunable constants (no magic values elsewhere). */
object InstallConfig {
    /** Folder inside `assets/` that is copied as-is. */
    const val SOURCE_ASSET_ROOT = "com.mobile.legends"

    /** Destination root; [SOURCE_ASSET_ROOT] is created below it. */
    const val TARGET_ROOT = "/storage/emulated/0/Android/data"

    /** Copy buffer (1 MB): large buffers are much faster on FUSE-backed storage. */
    const val BUFFER_SIZE = 1 shl 20

    /** Minimum delay between two progress notifications. */
    const val PROGRESS_INTERVAL_MS = 120L
}
