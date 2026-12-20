package com.sithhth.installer

import android.content.Context
import com.sithhth.installer.core.InstallConfig
import com.sithhth.installer.data.AndroidAccessChecker
import com.sithhth.installer.data.AndroidAssetSource
import com.sithhth.installer.data.DirectFileSink
import com.sithhth.installer.data.ShizukuFileSink
import com.sithhth.installer.data.ShizukuGateway
import com.sithhth.installer.data.ShizukuShell
import com.sithhth.installer.domain.AccessChecker
import com.sithhth.installer.domain.AccessState
import com.sithhth.installer.domain.FileSink
import com.sithhth.installer.domain.InstallFilesUseCase

/**
 * Manual dependency injection: the only place that knows concrete classes.
 * (Swap for Hilt/Koin later without touching any other file.)
 */
class AppGraph(context: Context) {
    private val appContext = context.applicationContext

    val shizuku = ShizukuGateway()
    val accessChecker: AccessChecker = AndroidAccessChecker(appContext, shizuku)

    fun useCaseFor(access: AccessState): InstallFilesUseCase {
        val sink: FileSink =
            if (access == AccessState.SHIZUKU_READY) {
                ShizukuFileSink(ShizukuShell(), InstallConfig.BUFFER_SIZE)
            } else {
                DirectFileSink(InstallConfig.BUFFER_SIZE)
            }
        return InstallFilesUseCase(AndroidAssetSource(appContext.assets), sink)
    }
}
