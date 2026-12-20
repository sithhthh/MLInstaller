package com.sithhth.installer.data

import android.content.pm.PackageManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import rikka.shizuku.Shizuku

/** Thin wrapper that hides every Shizuku API call (and its exceptions). */
class ShizukuGateway {

    val isAvailable: Boolean
        get() = runCatching { Shizuku.pingBinder() }.getOrDefault(false)

    val isGranted: Boolean
        get() = runCatching { Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED }
            .getOrDefault(false)

    /** @return false when the request could not even be sent. */
    fun requestPermission(): Boolean =
        runCatching { Shizuku.requestPermission(REQUEST_CODE) }.isSuccess

    /** Emits `true`/`false` for every answer to [requestPermission]. */
    fun permissionResults(): Flow<Boolean> = callbackFlow {
        val listener = Shizuku.OnRequestPermissionResultListener { code, result ->
            if (code == REQUEST_CODE) {
                trySend(result == PackageManager.PERMISSION_GRANTED)
            }
        }
        Shizuku.addRequestPermissionResultListener(listener)
        awaitClose { Shizuku.removeRequestPermissionResultListener(listener) }
    }

    private companion object {
        const val REQUEST_CODE = 100
    }
}
