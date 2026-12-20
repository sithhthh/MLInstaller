package com.sithhth.installer.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sithhth.installer.R

/**
 * Minimal screen: one small button. No file names, sizes or progress numbers.
 * A short hint appears only when the person must act or something failed.
 */
@Composable
fun MainScreen(
    state: UiState,
    onInstallClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Palette.BgTop, Palette.BgBottom)))
            .systemBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        InstallButton(state, onInstallClick)

        val hint = hintText(state)
        if (hint != null) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = hint,
                color = Palette.TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun InstallButton(state: UiState, onClick: () -> Unit) {
    val (start, end) = Palette.buttonColors(state)
    val running = state is UiState.Running
    val (icon, label) = buttonContent(state)

    Row(
        modifier = Modifier
            .alpha(if (running) 0.75f else 1f)
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.horizontalGradient(listOf(start, end)))
            .clickable(enabled = !running, onClick = onClick)
            .padding(horizontal = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (running) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = Palette.TextPrimary,
                strokeWidth = 2.dp,
            )
        } else {
            Text(text = icon, fontSize = 18.sp)
        }
        Text(
            text = label,
            color = Palette.TextPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun buttonContent(state: UiState): Pair<String, String> = when (state) {
    is UiState.Running -> "" to stringResource(R.string.btn_running)
    is UiState.Success -> "✔" to stringResource(R.string.btn_done)
    is UiState.Failure -> "🔁" to stringResource(R.string.btn_retry)
    else -> "🚁" to stringResource(R.string.btn_drone_view)
}

/** Only failures and required actions get a line of text; progress stays silent. */
@Composable
private fun hintText(state: UiState): String? = when (state) {
    is UiState.Failure -> {
        val base = when (state.kind) {
            FailureKind.NOTHING_TO_INSTALL -> stringResource(R.string.status_error_nothing)
            FailureKind.IO -> stringResource(R.string.status_error, state.detail.orEmpty())
        }
        if (state.suggestShizuku) base + stringResource(R.string.status_hint_shizuku) else base
    }

    is UiState.ActionRequired -> stringResource(
        when (state.action) {
            RequiredAction.SHIZUKU_PERMISSION -> R.string.status_need_shizuku
            RequiredAction.ALL_FILES_ACCESS -> R.string.status_need_storage
            RequiredAction.SHIZUKU_DENIED -> R.string.status_shizuku_denied
            RequiredAction.STORAGE_DENIED -> R.string.status_storage_denied
        },
    )

    else -> null
}
