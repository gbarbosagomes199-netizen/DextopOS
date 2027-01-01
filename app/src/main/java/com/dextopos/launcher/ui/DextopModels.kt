package com.dextopos.launcher.ui

import androidx.compose.ui.graphics.vector.ImageVector

data class DesktopApp(
    val id: String,
    val name: String,
    val packageName: String? = null,
    val icon: ImageVector,
    val isSystemAction: Boolean = false
)

data class DesktopWindow(
    val id: String,
    val title: String,
    val packageName: String? = null,
    val isMinimized: Boolean = false,
    val isMaximized: Boolean = false
)
