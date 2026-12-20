package com.sithhth.installer.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sithhth.installer.core.InstallConfig
import com.sithhth.installer.domain.AccessChecker
import com.sithhth.installer.domain.AccessState
import com.sithhth.installer.domain.InstallFilesUseCase
import com.sithhth.installer.domain.NothingToInstallException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Holds the screen state and runs the install off the main thread.
 * Has no Android dependencies: everything is injected, so it is unit-testable.
 */
class MainViewModel(
    private val accessChecker: AccessChecker,
    private val useCaseFactory: (AccessState) -> InstallFilesUseCase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _state = MutableStateFlow<UiState>(UiState.Idle)
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    fun onInstallClicked() {
        if (_state.value is UiState.Running) return

        when (val access = accessChecker.check()) {
            AccessState.SHIZUKU_PERMISSION_NEEDED -> {
                _state.value = UiState.ActionRequired(RequiredAction.SHIZUKU_PERMISSION)
                _events.trySend(UiEvent.RequestShizukuPermission)
            }
            AccessState.STORAGE_PERMISSION_NEEDED -> {
                _state.value = UiState.ActionRequired(RequiredAction.ALL_FILES_ACCESS)
                _events.trySend(UiEvent.RequestStorageAccess)
            }
            AccessState.SHIZUKU_READY, AccessState.DIRECT_READY -> install(access)
        }
    }

    fun onShizukuPermissionResult(granted: Boolean) {
        if (granted) onInstallClicked()
        else _state.value = UiState.ActionRequired(RequiredAction.SHIZUKU_DENIED)
    }

    fun onStoragePermissionResult(granted: Boolean) {
        if (granted) onInstallClicked()
        else _state.value = UiState.ActionRequired(RequiredAction.STORAGE_DENIED)
    }

    private fun install(access: AccessState) {
        _state.value = UiState.Running(progress = null)
        viewModelScope.launch {
            val outcome: UiState = try {
                withContext(ioDispatcher) {
                    val report = useCaseFactory(access).execute(
                        sourceRoot = InstallConfig.SOURCE_ASSET_ROOT,
                        targetRoot = InstallConfig.TARGET_ROOT,
                    ) { progress -> _state.value = UiState.Running(progress) }
                    UiState.Success(report)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                e.toFailure(access)
            }
            _state.value = outcome
        }
    }

    private fun Throwable.toFailure(access: AccessState): UiState.Failure = when (this) {
        is NothingToInstallException ->
            UiState.Failure(FailureKind.NOTHING_TO_INSTALL, message, suggestShizuku = false)
        else ->
            UiState.Failure(
                FailureKind.IO,
                message ?: javaClass.simpleName,
                suggestShizuku = access != AccessState.SHIZUKU_READY,
            )
    }
}
