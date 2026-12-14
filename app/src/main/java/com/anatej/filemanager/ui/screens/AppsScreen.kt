package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.AppEntry
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejConfirmDialog
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayDropdownItem
import com.anatej.filemanager.ui.ClayDropdownMenu
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayScreenHeader
import com.anatej.filemanager.ui.ClayTextField
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun AppsScreen(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    var query by remember { mutableStateOf("") }
    var showSystem by remember { mutableStateOf(false) }
    var sortBySize by remember { mutableStateOf(false) }
    val filtered = remember(vm.apps, query, showSystem, sortBySize) {
        vm.apps.filter { app ->
            (showSystem || !app.system) &&
                (query.isBlank() || app.label.contains(query, true) ||
                    app.packageName.contains(query, true))
        }.sortedWith(if (sortBySize) compareByDescending<AppEntry> { it.size } else compareBy { it.label.lowercase() })
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ClayScreenHeader(
            title = "Applications",
            subtitle = "${filtered.size} of ${vm.apps.size} apps",
            navigationIcon = {
                ClayIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    onClick = { vm.navigateBack() },
                    tint = palette.textSecondary,
                )
            },
        )

        ClayTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            placeholder = "Filter applications",
            leadingIcon = Icons.Outlined.Search,
            singleLine = true,
            trailing = if (query.isNotEmpty()) {
                {
                    ClayIconButton(
                        icon = Icons.Outlined.Close,
                        contentDescription = "Clear app filter",
                        onClick = { query = "" },
                        tint = palette.textMuted,
                    )
                }
            } else {
                null
            },
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClayChip(label = "User apps", selected = !showSystem, onClick = { showSystem = false })
            ClayChip(label = "All apps", selected = showSystem, onClick = { showSystem = true })
            ClayChip(
                label = "Largest first",
                selected = sortBySize,
                onClick = { sortBySize = !sortBySize },
            )
        }

        when {
            vm.appsLoading -> LoadingLine("Reading installed applications…")
            filtered.isEmpty() -> EmptyState(
                icon = Icons.Outlined.Android,
                title = "No applications",
                message = if (query.isNotBlank()) {
                    "No app matches \"$query\"."
                } else {
                    "Switch to All apps to include system applications."
                },
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    AppRow(vm, app)
                }
            }
        }
    }
}

@Composable
private fun AppRow(vm: FileManagerViewModel, app: AppEntry) {
    val palette = LocalClayPalette.current
    var menu by remember { mutableStateOf(false) }
    var confirmUninstall by remember { mutableStateOf(false) }
    val icon by produceState<ImageBitmap?>(null, app.packageName) {
        value = vm.appIcon(app, 96)
    }
    ClayCard(
        onClick = { vm.launchApp(app) },
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(palette.surfaceSoft),
                contentAlignment = Alignment.Center,
            ) {
                val image = icon
                if (image != null) {
                    Image(
                        bitmap = image,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(38.dp),
                    )
                } else {
                    Icon(
                        Icons.Outlined.Android,
                        contentDescription = null,
                        tint = palette.accentDeep,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    app.label,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${app.packageName}${if (app.versionName.isNotBlank()) " · ${app.versionName}" else ""}",
                    color = palette.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(formatBytes(app.size), color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
            Box {
                ClayIconButton(
                    icon = Icons.Outlined.MoreVert,
                    contentDescription = "Actions for ${app.label}",
                    onClick = { menu = true },
                    tint = palette.textMuted,
                )
                ClayDropdownMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                ) {
                    AppMenuItem(Icons.Outlined.Download, "Back up APK") { menu = false; vm.backupApp(app) }
                    AppMenuItem(Icons.Outlined.Info, "App info") { menu = false; vm.appInfo(app) }
                    AppMenuItem(Icons.Outlined.Delete, "Uninstall", danger = true) { menu = false; confirmUninstall = true }
                }
            }
        }
    }
    if (confirmUninstall) {
        AnatejConfirmDialog(
            title = "Uninstall ${app.label}?",
            message = "This removes the app from your device. App data may also be deleted.",
            confirmLabel = "Uninstall",
            destructive = true,
            onConfirm = { vm.uninstallApp(app) },
            onDismiss = { confirmUninstall = false },
        )
    }
}

@Composable
private fun AppMenuItem(
    icon: ImageVector,
    label: String,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = LocalClayPalette.current
    ClayDropdownItem(
        text = label,
        leadingIcon = {
            Icon(icon, contentDescription = null, tint = if (danger) palette.danger else palette.accentDeep)
        },
        textColor = if (danger) palette.danger else null,
        onClick = onClick,
    )
}
