package com.sithhth.installer.data

import android.content.res.AssetManager
import com.sithhth.installer.domain.AssetSource
import java.io.IOException
import java.io.InputStream

/** [AssetSource] backed by the APK's `assets/` folder. */
class AndroidAssetSource(private val assets: AssetManager) : AssetSource {

    override fun listFiles(root: String): List<String> =
        buildList { collect(root, this) }

    /** Only works for uncompressed assets (see `noCompress` in build.gradle). */
    override fun sizeOf(path: String): Long =
        try {
            assets.openFd(path).use { it.length }
        } catch (e: IOException) {
            -1L
        }

    override fun open(path: String): InputStream = assets.open(path)

    private fun collect(path: String, out: MutableList<String>) {
        val children = assets.list(path).orEmpty()
        if (children.isEmpty()) {
            if (isFile(path)) out.add(path)   // empty folders are skipped
        } else {
            children.forEach { collect("$path/$it", out) }
        }
    }

    /** AssetManager cannot tell files from folders: a folder simply cannot be opened. */
    private fun isFile(path: String): Boolean =
        try {
            assets.open(path).close()
            true
        } catch (e: IOException) {
            false
        }
}
