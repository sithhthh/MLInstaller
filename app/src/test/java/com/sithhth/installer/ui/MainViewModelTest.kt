package com.sithhth.installer.ui

import com.sithhth.installer.domain.AccessChecker
import com.sithhth.installer.domain.AccessState
import com.sithhth.installer.domain.FakeAssetSource
import com.sithhth.installer.domain.InstallFilesUseCase
import com.sithhth.installer.domain.RecordingSink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(access: AccessState, files: Map<String, ByteArray>) = MainViewModel(
        accessChecker = AccessChecker { access },
        useCaseFactory = { InstallFilesUseCase(FakeAssetSource(files), RecordingSink()) },
        ioDispatcher = dispatcher,
    )

    @Test
    fun successfulInstallEndsInSuccessState() = runTest {
        val vm = viewModel(AccessState.DIRECT_READY, mapOf("com.mobile.legends/a.bin" to ByteArray(3)))

        vm.onInstallClicked()

        assertTrue(vm.state.value is UiState.Success)
    }

    @Test
    fun missingAssetsProduceNothingToInstallFailure() = runTest {
        val vm = viewModel(AccessState.DIRECT_READY, emptyMap())

        vm.onInstallClicked()

        val state = vm.state.value as UiState.Failure
        assertEquals(FailureKind.NOTHING_TO_INSTALL, state.kind)
    }

    @Test
    fun shizukuPermissionIsRequestedWhenNeeded() = runTest {
        val vm = viewModel(AccessState.SHIZUKU_PERMISSION_NEEDED, emptyMap())

        vm.onInstallClicked()

        assertEquals(UiEvent.RequestShizukuPermission, vm.events.first())
        assertEquals(UiState.ActionRequired(RequiredAction.SHIZUKU_PERMISSION), vm.state.value)
    }

    @Test
    fun deniedPermissionShowsDeniedMessage() = runTest {
        val vm = viewModel(AccessState.SHIZUKU_PERMISSION_NEEDED, emptyMap())

        vm.onShizukuPermissionResult(false)

        assertEquals(UiState.ActionRequired(RequiredAction.SHIZUKU_DENIED), vm.state.value)
    }
}
