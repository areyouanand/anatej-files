package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.Prefs
import com.anatej.filemanager.core.Volume
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.StorageBar
import com.anatej.filemanager.ui.Wordmark
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.GoldBright
import com.anatej.filemanager.ui.theme.LocalAnatejSpec
import com.anatej.filemanager.ui.theme.Mint
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun HomeScreen(vm: FileManagerViewModel, onOpenDrawer: () -> Unit) {
    val host = LocalHostActions.current
    val spec = LocalAnatejSpec.current
    val primaryVolume = vm.volumes.firstOrNull()
    val extraVolumes = vm.volumes.drop(1)
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = 18.dp,
            end = 18.dp,
            top = 10.dp,
            bottom = 40.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = TextSecondary)
                }
                Wordmark(modifier = Modifier.weight(1f))
                IconButton(onClick = vm::onSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings", tint = TextSecondary)
                }
            }
        }

        item {
            Column {
                Text(
                    text = "Every file. One place.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Normal,
                )
                Text(
                    text = "${spec.name} · ${spec.homeLayout.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                )
            }
        }

        if (!vm.storageGranted) {
            item {
                AnatejCard(onClick = { host.requestStorageAccess() }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, contentDescription = null, tint = Gold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Allow access to all files", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Android needs this to browse SD cards and shared folders.",
                                color = TextMuted,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Text("GRANT", color = Gold, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            StorageOverview(volume = primaryVolume, volumeCount = vm.volumes.size) {
                if (primaryVolume != null) vm.openLocation(primaryVolume.location) else vm.onSettings()
            }
        }

        item {
            SectionLabel("Quick access")
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryTile("Images", Icons.Outlined.Image, Color(0xFFF48FB1), Modifier.weight(1f)) {
                        vm.openCategory("Images", EntryKind.IMAGE)
                    }
                    CategoryTile("Videos", Icons.Outlined.Movie, Color(0xFFB39DDB), Modifier.weight(1f)) {
                        vm.openCategory("Videos", EntryKind.VIDEO)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryTile("Audio", Icons.Outlined.MusicNote, Color(0xFF4DD0E1), Modifier.weight(1f)) {
                        vm.openCategory("Audio", EntryKind.AUDIO)
                    }
                    CategoryTile("Documents", Icons.Outlined.Description, Color(0xFFFFB74D), Modifier.weight(1f)) {
                        vm.openCategory("Documents", EntryKind.DOCUMENT)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryTile("Downloads", Icons.Outlined.Download, Gold, Modifier.weight(1f)) {
                        vm.openDownloads()
                    }
                    CategoryTile("Archives", Icons.Outlined.Archive, Color(0xFF9575CD), Modifier.weight(1f)) {
                        vm.openCategory("Archives", EntryKind.ARCHIVE)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CategoryTile("Recent", Icons.Outlined.History, Mint, Modifier.weight(1f)) {
                        vm.openCategory("Recent files", null, recent = true)
                    }
                    CategoryTile("Apps", Icons.Outlined.Apps, Color(0xFF81C784), Modifier.weight(1f)) {
                        vm.loadApps()
                    }
                }
            }
        }

        if (extraVolumes.isNotEmpty()) {
            item {
                SectionLabel("Other storage")
                Spacer(Modifier.height(8.dp))
                extraVolumes.forEach { volume ->
                    PlaceRow(
                        icon = Icons.Outlined.Storage,
                        title = volume.name,
                        subtitle = "${formatBytes(volume.freeBytes)} free of ${formatBytes(volume.totalBytes)}",
                        onClick = { vm.openLocation(volume.location) },
                        trailing = if (volume.removable) "SD" else null,
                    )
                }
            }
        }

        if (vm.bookmarks.isNotEmpty() || vm.cloudFolders.isNotEmpty()) {
            item {
                SectionLabel("Places")
                Spacer(Modifier.height(8.dp))
                if (vm.bookmarks.isEmpty()) {
                    Text(
                        "Long-press a toolbar star in the browser to bookmark a folder.",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                vm.bookmarks.forEach { bookmark ->
                    PlaceRow(
                        icon = Icons.Outlined.BookmarkBorder,
                        title = bookmark.label,
                        subtitle = bookmark.key.substringAfter(':').trimStart('/').let {
                            if (it.isEmpty()) "Bookmark" else "/$it"
                        },
                        onClick = { vm.openBookmark(bookmark.key) },
                        onLongClick = { vm.removeBookmark(bookmark.key) },
                    )
                }
                vm.cloudFolders.forEach { cloud ->
                    PlaceRow(
                        icon = Icons.Outlined.Cloud,
                        title = cloud.label,
                        subtitle = "Document tree · cloud or SD card",
                        onClick = { vm.openCloudFolder(cloud.treeUri) },
                        onLongClick = { vm.removeCloudFolder(cloud.treeUri) },
                    )
                }
            }
        }

        item {
            SectionLabel("Tools")
            Spacer(Modifier.height(8.dp))
            PlaceRow(
                icon = Icons.Outlined.BarChart,
                title = "Storage analyzer",
                subtitle = "Find what is using your space",
                onClick = { vm.analyze(Location.Local(android.os.Environment.getExternalStorageDirectory().absolutePath)) },
            )
            PlaceRow(
                icon = Icons.Outlined.Delete,
                title = "Recycle bin",
                subtitle = "Restore recently deleted files",
                onClick = vm::loadTrash,
            )
            PlaceRow(
                icon = Icons.Outlined.Cloud,
                title = "Remote storage",
                subtitle = "FTP, FTPS, SFTP, SMB and WebDAV",
                onClick = vm::loadRemoteProfiles,
            )
            if (vm.rootAvailable) {
                PlaceRow(
                    icon = Icons.Outlined.Terminal,
                    title = "Root explorer",
                    subtitle = if (vm.rootEnabled) "Open protected system folders" else "Enable in Settings → Advanced",
                    onClick = {
                        if (vm.rootEnabled) vm.openRoot() else vm.onSettings()
                    },
                )
            }
            PlaceRow(
                icon = Icons.Outlined.Settings,
                title = "Settings",
                subtitle = "Themes, behaviour and advanced",
                onClick = vm::onSettings,
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(Surface.copy(alpha = 0.4f))
                    .border(1.dp, OutlineSoft.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
                    .clickable { host.pickCloudFolder() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = Gold)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Add a cloud or SD folder", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Uses Android's document picker — Drive, OneDrive, Dropbox and more.",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextMuted)
            }
        }
    }
}

@Composable
private fun StorageOverview(volume: Volume?, volumeCount: Int, onOpen: () -> Unit) {
    AnatejCard(onClick = onOpen, contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Gold.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.FolderOpen, contentDescription = null, tint = Gold, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    volume?.name ?: "Storage",
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    if (volume != null) "${formatBytes(volume.usedBytes)} used · ${formatBytes(volume.freeBytes)} free"
                    else "Grant access to read storage",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (volumeCount > 1) {
                Text("$volumeCount", color = Gold, style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(Modifier.height(14.dp))
        StorageBar(volume?.usedFraction ?: 0f)
        Spacer(Modifier.height(8.dp))
        Row {
            Text(
                if (volume != null) "${(volume.usedFraction * 100).toInt()}% used" else "No volume",
                color = TextSecondary,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.weight(1f))
            Text("OPEN", color = Gold, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CategoryTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(Surface.copy(alpha = 0.72f))
            .border(1.dp, OutlineSoft.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(13.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(23.dp))
        Spacer(Modifier.height(9.dp))
        Text(
            label,
            color = TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlaceRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    trailing: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 4.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(MaterialTheme.shapes.small)
                .background(SurfaceRaised.copy(alpha = 0.8f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) {
            Text(trailing, color = Gold, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.width(6.dp))
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
    }
}
