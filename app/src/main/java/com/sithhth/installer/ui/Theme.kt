package com.sithhth.installer.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Design tokens in one place. */
object Palette {
    val BgTop = Color(0xFF0B1026)
    val BgBottom = Color(0xFF2A0F4F)
    val Cyan = Color(0xFF00E5FF)
    val Violet = Color(0xFF7C4DFF)
    val Green = Color(0xFF00E676)
    val Blue = Color(0xFF00B0FF)
    val Red = Color(0xFFFF5252)
    val Orange = Color(0xFFFF9100)
    val Slate1 = Color(0xFF546E7A)
    val Slate2 = Color(0xFF37474F)
    val Glow = Color(0x4400E5FF)
    val Card = Color(0x22FFFFFF)
    val CardBorder = Color(0x33FFFFFF)
    val Track = Color(0x33FFFFFF)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFF9FA8DA)
    val TextBody = Color(0xFFE8EAF6)

    /** Button gradient for the given state. */
    fun buttonColors(state: UiState): Pair<Color, Color> = when (state) {
        is UiState.Running -> Slate1 to Slate2
        is UiState.Success -> Green to Blue
        is UiState.Failure -> Red to Orange
        else -> Cyan to Violet
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(primary = Palette.Cyan, surface = Palette.BgTop),
        content = content,
    )
}
