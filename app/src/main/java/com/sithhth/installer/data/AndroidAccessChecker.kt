package com.sithhth.installer.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import com.sithhth.installer.domain.AccessChecker
import com.sithhth.installer.domain.AccessState

/** Decides the best available strategy: Shizuku first, then direct storage access. */
class AndroidAccessChecker(
    private val context: Context,
    private val shizuku: ShizukuGateway,
) : AccessChecker {

    override fun check(): AccessState = when {
        shizuku.isAvailable ->
            if (shizuku.isGranted) AccessState.SHIZUKU_READY else AccessState.SHIZUKU_PERMISSION_NEEDED
        hasStorageAccess() -> AccessState.DIRECT_READY
        else -> AccessState.STORAGE_PERMISSION_NEEDED
    }

    private fun hasStorageAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }
}
