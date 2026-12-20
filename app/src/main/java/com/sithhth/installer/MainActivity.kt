package com.sithhth.installer

import android.Manifest
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sithhth.installer.ui.AppTheme
import com.sithhth.installer.ui.MainScreen
import com.sithhth.installer.ui.MainViewModel
import com.sithhth.installer.ui.UiEvent
import kotlinx.coroutines.launch

/** Thin shell: wires the ViewModel to Android-only things (permissions, settings screens). */
class MainActivity : ComponentActivity() {

    private val graph by lazy { AppGraph(this) }

    private val viewModel: MainViewModel by viewModels {
        viewModelFactory {
            initializer { MainViewModel(graph.accessChecker, graph::useCaseFor) }
        }
    }

    private val legacyStoragePermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            viewModel.onStoragePermissionResult(granted)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        // Shizuku answers arrive while our activity is only paused, so collect for the whole lifetime.
        lifecycleScope.launch {
            graph.shizuku.permissionResults().collect { viewModel.onShizukuPermissionResult(it) }
        }
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { handle(it) }
            }
        }

        setContent {
            AppTheme {
                val state = viewModel.state.collectAsStateWithLifecycle().value
                MainScreen(state = state, onInstallClick = viewModel::onInstallClicked)
            }
        }
    }

    private fun handle(event: UiEvent) {
        when (event) {
            UiEvent.RequestShizukuPermission -> {
                if (!graph.shizuku.requestPermission()) viewModel.onShizukuPermissionResult(false)
            }
            UiEvent.RequestStorageAccess -> requestStorageAccess()
        }
    }

    private fun requestStorageAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val appUri = Uri.parse("package:$packageName")
            try {
                startActivity(Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, appUri))
            } catch (e: Exception) {
                startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        } else {
            legacyStoragePermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        }
    }
}
