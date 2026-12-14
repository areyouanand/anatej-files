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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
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
import com.anatej.filemanager.BuildConfig
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.formatBytes
import androidx.compose.ui.graphics.luminance
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.LocalClayPalette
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
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val volume = vm.volumes.firstOrNull()
    ModalDrawerSheet(
        drawerContainerColor = SurfaceRaised,
        drawerContentColor = TextPrimary,
        drawerShape = RoundedCornerShape(topEnd = 36.dp, bottomEnd = 36.dp),
        modifier = Modifier.fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Wordmark()
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Your files, thoughtfully organized",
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
            val dark = LocalClayPalette.current.background.luminance() < 0.5f
            DrawerItem(
                if (dark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                if (dark) "Switch to light" else "Switch to dark",
                onToggleTheme,
                onClose,
            )
            DrawerItem(Icons.Outlined.Settings, "Settings", onOpenSettings, onClose)
            DrawerItem(Icons.Outlined.Info, "About", onOpenAbout, onClose)
            Spacer(Modifier.height(20.dp))
            Text(
                "Anatej Files ${BuildConfig.VERSION_NAME} · GPL-3.0",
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
    }
}
