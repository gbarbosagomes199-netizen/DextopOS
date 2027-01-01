package com.dextopos.launcher.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DextopScreen() {
    val context = LocalContext.current

    val installedApps = remember {
        loadLauncherApps(context)
    }

    val desktopShortcuts = remember {
        listOf(
            DesktopApp("files", "Ficheiros", icon = Icons.Default.Folder, isSystemAction = true),
            DesktopApp("terminal", "Consola", icon = Icons.Default.Terminal, isSystemAction = true),
            DesktopApp("settings", "Definições", icon = Icons.Default.Settings, isSystemAction = true),
            DesktopApp("about", "Dextop OS", icon = Icons.Default.Computer, isSystemAction = true)
        )
    }

    val openWindows = remember { mutableStateListOf<DesktopWindow>() }
    var activeWindowId by remember { mutableStateOf<String?>(null) }
    var showAppDrawer by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var clockText by remember { mutableStateOf(currentClock()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000L)
            clockText = currentClock()
        }
    }

    fun openApp(app: DesktopApp) {
        showAppDrawer = false
        if (app.isSystemAction && app.id == "settings") {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
            return
        }

        val existing = openWindows.find { it.id == app.id }
        if (existing != null) {
            val index = openWindows.indexOf(existing)
            openWindows[index] = existing.copy(isMinimized = false)
            activeWindowId = existing.id
            return
        }

        if (!app.isSystemAction && app.packageName != null) {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (launchIntent != null) {
                runCatching {
                    context.startActivity(launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
        }

        val win = DesktopWindow(
            id = app.id,
            title = app.name,
            packageName = app.packageName
        )
        openWindows.add(win)
        activeWindowId = win.id
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A1220),
                        Color(0xFF102238),
                        Color(0xFF09101A)
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    desktopShortcuts.forEach { shortcut ->
                        DesktopShortcutItem(
                            app = shortcut,
                            onClick = { openApp(shortcut) }
                        )
                    }
                }

                val activeWindow = openWindows.find { it.id == activeWindowId && !it.isMinimized }
                if (activeWindow != null) {
                    DesktopWindowCard(
                        window = activeWindow,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth(if (activeWindow.isMaximized) 1f else 0.72f)
                            .fillMaxHeight(if (activeWindow.isMaximized) 1f else 0.82f),
                        onMinimize = {
                            val idx = openWindows.indexOfFirst { it.id == activeWindow.id }
                            if (idx >= 0) {
                                openWindows[idx] = openWindows[idx].copy(isMinimized = true)
                            }
                            activeWindowId = openWindows.lastOrNull { !it.isMinimized }?.id
                        },
                        onToggleMaximize = {
                            val idx = openWindows.indexOfFirst { it.id == activeWindow.id }
                            if (idx >= 0) {
                                openWindows[idx] = openWindows[idx].copy(
                                    isMaximized = !openWindows[idx].isMaximized
                                )
                            }
                        },
                        onClose = {
                            openWindows.removeAll { it.id == activeWindow.id }
                            activeWindowId = openWindows.lastOrNull { !it.isMinimized }?.id
                        }
                    )
                }

                if (showAppDrawer) {
                    AppDrawerOverlay(
                        apps = installedApps.filter {
                            searchQuery.isBlank() || it.name.contains(searchQuery, ignoreCase = true)
                        },
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onAppClick = { openApp(it) },
                        onDismiss = { showAppDrawer = false },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.56f)
                            .fillMaxHeight(0.84f)
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 10.dp)
                ) {
                    IconButton(
                        onClick = { showAppDrawer = !showAppDrawer },
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (showAppDrawer) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = "Aplicações",
                            tint = if (showAppDrawer) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(openWindows, key = { it.id }) { win ->
                            val isSelected = win.id == activeWindowId && !win.isMinimized
                            Box(
                                contentAlignment = Alignment.CenterStart,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        val idx = openWindows.indexOfFirst { it.id == win.id }
                                        if (idx >= 0) {
                                            openWindows[idx] = openWindows[idx].copy(isMinimized = false)
                                        }
                                        activeWindowId = win.id
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = win.title,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = clockText,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopShortcutItem(
    app: DesktopApp,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(6.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
        ) {
            Icon(
                imageVector = app.icon,
                contentDescription = app.name,
                tint = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = app.name,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun DesktopWindowCard(
    window: DesktopWindow,
    modifier: Modifier = Modifier,
    onMinimize: () -> Unit,
    onToggleMaximize: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(12.dp),
        tonalElevation = 8.dp,
        modifier = modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(12.dp)
        )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = window.title,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMinimize, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Minimize, contentDescription = "Minimizar")
                }
                IconButton(onClick = onToggleMaximize, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.OpenInFull, contentDescription = "Maximizar")
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar")
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Sessão ativa: ${window.title}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = window.packageName?.let { "Pacote: $it" }
                        ?: "Módulo interno do Dextop OS para Samsung Galaxy A27 5G.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AppDrawerOverlay(
    apps: List<DesktopApp>,
    query: String,
    onQueryChange: (String) -> Unit,
    onAppClick: (DesktopApp) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        shape = RoundedCornerShape(14.dp),
        tonalElevation = 10.dp,
        modifier = modifier.border(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline,
            shape = RoundedCornerShape(14.dp)
        )
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    placeholder = { Text("Pesquisar aplicações...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Fechar menu")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(apps, key = { it.id }) { app ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onAppClick(app) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = app.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = app.name,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

private fun loadLauncherApps(context: android.content.Context): List<DesktopApp> {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolveInfos = pm.queryIntentActivities(intent, 0)

    return resolveInfos
        .mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            val label = info.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
            DesktopApp(
                id = pkg,
                name = label,
                packageName = pkg,
                icon = Icons.Default.Apps
            )
        }
        .distinctBy { it.packageName }
        .sortedBy { it.name.lowercase(Locale.getDefault()) }
}

private fun currentClock(): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
