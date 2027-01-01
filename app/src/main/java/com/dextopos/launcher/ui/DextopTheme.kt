package com.dextopos.launcher.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DextopDarkColors = darkColorScheme(
    primary = Color(0xFF4EA8DE),
    onPrimary = Color(0xFF06131D),
    secondary = Color(0xFF64DFDF),
    background = Color(0xFF0B1018),
    onBackground = Color(0xFFE6EDF3),
    surface = Color(0xFF131B26),
    onSurface = Color(0xFFE6EDF3),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155)
)

@Composable
fun DextopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DextopDarkColors,
        content = content
    )
}
