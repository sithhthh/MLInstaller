package com.sithhth.installer.ui

import com.sithhth.installer.domain.CopyProgress
import com.sithhth.installer.domain.InstallReport

/** Everything the screen needs, as one immutable value. */
sealed interface UiState {
    data object Idle : UiState
    data class Running(val progress: CopyProgress?) : UiState
    data class Success(val report: InstallReport) : UiState
    data class Failure(
        val kind: FailureKind,
        val detail: String?,
        val suggestShizuku: Boolean,
    ) : UiState
    data class ActionRequired(val action: RequiredAction) : UiState
}

enum class FailureKind { NOTHING_TO_INSTALL, IO }

enum class RequiredAction { SHIZUKU_PERMISSION, ALL_FILES_ACCESS, SHIZUKU_DENIED, STORAGE_DENIED }

/** One-shot commands for the Activity (things a ViewModel must not do itself). */
sealed interface UiEvent {
    data object RequestShizukuPermission : UiEvent
    data object RequestStorageAccess : UiEvent
}
