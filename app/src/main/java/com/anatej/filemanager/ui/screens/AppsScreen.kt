package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import com.anatej.filemanager.ui.AtlasIconButton as IconButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.core.AppEntry
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejTextField
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun AppsScreen(vm: FileManagerViewModel) {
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
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { vm.navigateBack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = TextMuted)
            }
            Column(Modifier.weight(1f)) {
                Text("Applications", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${filtered.size} shown · ${vm.apps.size} installed",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Icon(Icons.Outlined.Android, contentDescription = null, tint = Gold, modifier = Modifier.size(22.dp))
        }

        AnatejTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.padding(horizontal = 12.dp),
            placeholder = "Filter applications",
            leadingIcon = Icons.Outlined.Search,
            singleLine = true,
        )
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterPill("User apps", !showSystem) { showSystem = false }
            Spacer(Modifier.width(8.dp))
            FilterPill("All apps", showSystem) { showSystem = true }
            Spacer(Modifier.weight(1f))
            FilterPill("Largest", sortBySize) { sortBySize = !sortBySize }
        }

        when {
            vm.appsLoading -> LoadingLine("Reading installed applications…")
            filtered.isEmpty() -> EmptyState(
                icon = Icons.Outlined.Android,
                title = "No applications",
                message = "Try including system apps or clearing the filter.",
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(filtered, key = { it.packageName }) { app ->
                    AppRow(vm, app)
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    ClayChip(label = label, selected = selected, onClick = onClick)
}

@Composable
private fun AppRow(vm: FileManagerViewModel, app: AppEntry) {
    var menu by remember { mutableStateOf(false) }
    var confirmUninstall by remember { mutableStateOf(false) }
    val icon by produceState<ImageBitmap?>(null, app.packageName) {
        value = vm.appIcon(app, 96)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { vm.launchApp(app) }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(SurfaceRaised.copy(alpha = 0.8f)),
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
                Icon(Icons.Outlined.Android, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                app.label,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                "${app.packageName}${if (app.versionName.isNotBlank()) " · ${app.versionName}" else ""}",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(formatBytes(app.size), color = TextMuted, style = MaterialTheme.typography.labelSmall)
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "Actions", tint = TextMuted, modifier = Modifier.size(17.dp))
            }
            DropdownMenu(
                expanded = menu,
                onDismissRequest = { menu = false },
                containerColor = SurfaceRaised,
                shape = MaterialTheme.shapes.medium,
            ) {
                AppMenuItem(Icons.AutoMirrored.Outlined.Launch, "Open") { menu = false; vm.launchApp(app) }
                AppMenuItem(Icons.Outlined.Download, "Back up APK") { menu = false; vm.backupApp(app) }
                AppMenuItem(Icons.Outlined.Info, "App info") { menu = false; vm.appInfo(app) }
                AppMenuItem(Icons.Outlined.Delete, "Uninstall", danger = true) { menu = false; confirmUninstall = true }
            }
        }
    }
    if (confirmUninstall) {
        com.anatej.filemanager.ui.AnatejConfirmDialog(
            title = "Uninstall " + app.label + "?",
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
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        text = { Text(label, color = if (danger) com.anatej.filemanager.ui.theme.Rose else TextPrimary) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = if (danger) com.anatej.filemanager.ui.theme.Rose else Gold) },
        onClick = onClick,
    )
}
