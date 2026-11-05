package com.anatej.filemanager.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.BuildConfig
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.theme.AccentCatalog
import com.anatej.filemanager.ui.theme.AccentPickerRow
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.MotionPills
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import com.anatej.filemanager.ui.theme.ThemeCatalog
import com.anatej.filemanager.ui.theme.ThemePickerCard
import com.anatej.filemanager.ui.theme.LocalAnatejSpec

@Composable
fun SettingsScreen(vm: FileManagerViewModel) {
    val host = LocalHostActions.current
    val spec = LocalAnatejSpec.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { vm.onBrowser() }) {
                    Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                }
                Column(Modifier.weight(1f)) {
                    Text("Settings", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
                    Text("${spec.name} · ${spec.tagline}", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            SectionLabel("Appearance")
            Spacer(Modifier.height(10.dp))
            Text(
                "App theme",
                color = TextPrimary,
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(7.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ThemeCatalog.specs.forEach { theme ->
                    ThemePickerCard(
                        spec = theme,
                        selected = vm.themeId == theme.id,
                        onClick = { vm.setTheme(theme.id) },
                    )
                }
            }
        }

        item {
            Text("Accent gradient", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
            Text(
                "Overrides the theme's accent while keeping its surfaces and type.",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                AccentPickerRow(
                    accent = com.anatej.filemanager.ui.theme.AccentGradient(
                        id = "DEFAULT",
                        name = "Theme default",
                        colors = spec.palette.accentGradient,
                    ),
                    selected = vm.accentId == null,
                    onClick = { vm.setAccent(null) },
                )
                AccentCatalog.all.forEach { accent ->
                    AccentPickerRow(
                        accent = accent,
                        selected = vm.accentId == accent.id,
                        onClick = { vm.setAccent(accent.id) },
                    )
                }
            }
        }

        item {
            Text("Background motion", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
            Text(
                "Ambient effects run at ~30 fps, hold one frame, or switch off.",
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(8.dp))
            MotionPills(value = vm.ambientMotion, onChange = vm::setMotion)
        }

        item {
            SectionLabel("Browser behaviour")
            Spacer(Modifier.height(8.dp))
            AnatejCard(contentPadding = PaddingValues(4.dp)) {
                SettingSwitch("Show hidden files", "Display dotfiles and dot-folders", vm.showHidden, onChange = vm::updateShowHidden)
                SettingSwitch("Thumbnails", "Load previews for images, videos and PDFs", vm.thumbnailsPref, onChange = vm::setThumbnails)
                SettingSwitch("Grid view", "Two-column tiles instead of theme rows", vm.gridMode, onChange = vm::updateGridMode)
                SettingSwitch("Dual pane", "Two independent file panes", vm.dualPane, onChange = vm::updateDualPane)
                SettingSwitch("Confirm delete", "Ask before removing items", vm.confirmDeletePref, onChange = vm::setConfirmDelete)
                SettingSwitch("Recycle bin", "Keep deleted items restorable for 30 days", vm.recycleBinPref, onChange = vm::setRecycleBin)
            }
        }

        item {
            SectionLabel("Storage and access")
            Spacer(Modifier.height(8.dp))
            AnatejCard(contentPadding = PaddingValues(4.dp)) {
                SettingAction(
                    icon = Icons.Outlined.Security,
                    title = "All files access",
                    subtitle = if (vm.storageGranted) "Granted" else "Required to browse shared storage and SD cards",
                    trailing = if (vm.storageGranted) "GRANTED" else "OPEN",
                    onClick = { host.requestStorageAccess() },
                )
                SettingAction(
                    icon = Icons.Outlined.Cloud,
                    title = "Add cloud or SD folder",
                    subtitle = "Google Drive, OneDrive, Dropbox and other document providers",
                    trailing = "ADD",
                    onClick = { host.pickCloudFolder() },
                )
                SettingAction(
                    icon = Icons.Outlined.Storage,
                    title = "Storage analyzer",
                    subtitle = "Inspect what is using space in a folder",
                    trailing = "OPEN",
                    onClick = {
                        vm.analyze(
                            com.anatej.filemanager.core.Location.Local(
                                android.os.Environment.getExternalStorageDirectory().absolutePath,
                            ),
                        )
                    },
                )
                SettingAction(
                    icon = Icons.Outlined.Delete,
                    title = "Recycle bin",
                    subtitle = "Restore or permanently erase deleted files",
                    trailing = "OPEN",
                    onClick = vm::loadTrash,
                )
            }
        }

        item {
            SectionLabel("Advanced")
            Spacer(Modifier.height(8.dp))
            AnatejCard(contentPadding = PaddingValues(4.dp)) {
                SettingSwitch(
                    title = "Root access",
                    subtitle = if (vm.rootAvailable) {
                        "Browse protected system folders through su"
                    } else {
                        "No working su binary was detected on this device"
                    },
                    checked = vm.rootEnabled && vm.rootAvailable,
                    enabled = vm.rootAvailable,
                    onChange = vm::updateRootEnabled,
                )
                if (vm.rootAvailable) {
                    SettingAction(
                        icon = Icons.Outlined.Terminal,
                        title = "Open root explorer",
                        subtitle = "Start at the filesystem root",
                        trailing = "OPEN",
                        onClick = vm::openRoot,
                    )
                }
            }
        }

        item {
            SectionLabel("About")
            Spacer(Modifier.height(8.dp))
            AnatejCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Gold.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.Folder, contentDescription = null, tint = Gold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Anatej Files", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    "A local-first file manager with tabs, dual pane, archives, a recycle bin, " +
                        "storage analysis, app backups, root browsing, SAF cloud folders and the " +
                        "six-theme Anatej design language shared with Anatej Wallet.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "Open source · GPL-3.0 · no account, no analytics. Network permission is " +
                        "present only for future remote storage; files are never uploaded.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = enabled) { onChange(!checked) }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = if (enabled) TextPrimary else TextMuted,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = com.anatej.filemanager.ui.theme.LocalAnatejPalette.current.onAccent,
                checkedTrackColor = Gold,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceRaised,
                uncheckedBorderColor = OutlineSoft,
            ),
        )
    }
}

@Composable
private fun SettingAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    trailing: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(MaterialTheme.shapes.small)
                .background(Surface.copy(alpha = 0.8f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
        Text(trailing, color = Gold, style = MaterialTheme.typography.labelSmall)
    }
}
