package com.anatej.filemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.LocalAnatejSpec
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun AppDrawer(
    vm: FileManagerViewModel,
    onClose: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenBrowser: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenApps: () -> Unit,
    onOpenAnalyzer: () -> Unit,
    onOpenTrash: () -> Unit,
    onOpenRemote: () -> Unit,
    onOpenOperations: () -> Unit,
) {
    val spec = LocalAnatejSpec.current
    val volume = vm.volumes.firstOrNull()
    ModalDrawerSheet(
        drawerContainerColor = Surface,
        drawerContentColor = TextPrimary,
        modifier = Modifier.fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Wordmark()
            Spacer(Modifier.height(12.dp))
            Text(
                text = "${spec.name} · ${spec.homeLayout.label}",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(10.dp))
            if (volume != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(SurfaceRaised.copy(alpha = 0.65f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Storage, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(volume.name, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${formatBytes(volume.freeBytes)} free",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            DrawerItem(Icons.Outlined.Home, "Home", onOpenHome, onClose)
            DrawerItem(Icons.Outlined.FolderOpen, "Browser", onOpenBrowser, onClose)
            DrawerItem(Icons.Outlined.Apps, "Applications", onOpenApps, onClose)
            DrawerItem(Icons.Outlined.BarChart, "Storage analyzer", onOpenAnalyzer, onClose)
            DrawerItem(Icons.Outlined.Delete, "Recycle bin", onOpenTrash, onClose)
            DrawerItem(Icons.Outlined.Cloud, "Remote storage", onOpenRemote, onClose)
            DrawerItem(Icons.Outlined.History, "Operations", onOpenOperations, onClose)

            // The primary volume is already shown in the summary card above.
            // List only additional volumes here so its name is not repeated.
            val otherVolumes = vm.volumes.drop(1)
            if (otherVolumes.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                SectionLabel("Other storage")
                Spacer(Modifier.height(4.dp))
                otherVolumes.forEach { volumeItem ->
                    DrawerItem(
                        Icons.Outlined.Storage,
                        volumeItem.name,
                        {
                            vm.openLocation(volumeItem.location)
                            onClose()
                        },
                        onClose,
                        subtitle = "${formatBytes(volumeItem.freeBytes)} free",
                    )
                }
            }

            if (vm.bookmarks.isNotEmpty() || vm.cloudFolders.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                SectionLabel("Places")
                Spacer(Modifier.height(4.dp))
                vm.bookmarks.forEach { bookmark ->
                    DrawerItem(
                        Icons.Outlined.BookmarkBorder,
                        bookmark.label,
                        { vm.openBookmark(bookmark.key); onClose() },
                        onClose,
                    )
                }
                vm.cloudFolders.forEach { cloud ->
                    DrawerItem(
                        Icons.Outlined.Cloud,
                        cloud.label,
                        { vm.openCloudFolder(cloud.treeUri); onClose() },
                        onClose,
                    )
                }
            }

            if (vm.rootAvailable) {
                Spacer(Modifier.height(14.dp))
                SectionLabel("Advanced")
                Spacer(Modifier.height(4.dp))
                DrawerItem(
                    Icons.Outlined.Terminal,
                    "Root explorer",
                    {
                        if (vm.rootEnabled) vm.openRoot() else vm.onSettings()
                        onClose()
                    },
                    onClose,
                    subtitle = if (vm.rootEnabled) "Enabled" else "Enable in Settings",
                )
            }

            Spacer(Modifier.height(16.dp))
            DrawerItem(Icons.Outlined.Settings, "Settings", onOpenSettings, onClose)
            Spacer(Modifier.height(20.dp))
            Text(
                "Anatej Files 1.0.0 · GPL-3.0",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    onClose: () -> Unit,
    subtitle: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable { onClick(); onClose() }
            .heightIn(min = 48.dp)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Gold.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                )
            }
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = OutlineSoft, modifier = Modifier.size(16.dp))
    }
}
