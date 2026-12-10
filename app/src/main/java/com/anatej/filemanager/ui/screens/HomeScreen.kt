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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.SearchScope
import com.anatej.filemanager.core.Volume
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.StorageBar
import com.anatej.filemanager.ui.Wordmark
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.LocalAnatejSpec
import com.anatej.filemanager.ui.theme.Mint
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun HomeScreen(vm: FileManagerViewModel, onOpenDrawer: () -> Unit) {
    val host = LocalHostActions.current
    val spec = LocalAnatejSpec.current
    val configuration = LocalConfiguration.current
    val columns = if (configuration.screenWidthDp >= 600) 8 else 4
    val primaryVolume = vm.volumes.firstOrNull()
    val extraVolumes = vm.volumes.drop(1)
    val categories = listOf(
        Category("Images", Icons.Outlined.Image, Color(0xFFF48FB1)) { vm.openCategory("Images", EntryKind.IMAGE) },
        Category("Videos", Icons.Outlined.Movie, Color(0xFFB39DDB)) { vm.openCategory("Videos", EntryKind.VIDEO) },
        Category("Audio", Icons.Outlined.MusicNote, Color(0xFF4DD0E1)) { vm.openCategory("Audio", EntryKind.AUDIO) },
        Category("Docs", Icons.Outlined.Description, Color(0xFFFFB74D)) { vm.openCategory("Documents", EntryKind.DOCUMENT) },
        Category("Download", Icons.Outlined.Download, Gold) { vm.openDownloads() },
        Category("Archives", Icons.Outlined.Archive, Color(0xFF9575CD)) { vm.openCategory("Archives", EntryKind.ARCHIVE) },
        Category("Recent", Icons.Outlined.History, Mint) { vm.openCategory("Recent files", null, recent = true) },
        Category("Apps", Icons.Outlined.Apps, Color(0xFF81C784)) { vm.loadApps() },
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenDrawer) { Icon(Icons.Outlined.Menu, "Menu", tint = TextSecondary) }
                Wordmark(modifier = Modifier.weight(1f), compact = true)
                IconButton(onClick = vm::onSettings) { Icon(Icons.Outlined.Settings, "Settings", tint = TextSecondary) }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(SurfaceRaised.copy(alpha = 0.72f)).border(1.dp, OutlineSoft, MaterialTheme.shapes.large).clickable { vm.openSearch(SearchScope.ALL_VOLUMES) }.padding(horizontal = 16.dp, vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Search, null, tint = Gold, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Search your files", color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                    Text("Names or content, across every volume", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (!vm.storageGranted) {
            item {
                AnatejCard(onClick = { host.requestStorageAccess() }, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, null, tint = Gold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Allow access to all files", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                            Text("Required for shared storage and SD cards.", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("GRANT", color = Gold, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        item { StorageOverview(primaryVolume, vm.volumes.size) { primaryVolume?.let { vm.openLocation(it.location) } ?: vm.onSettings() } }

        vm.primary.location?.let { location ->
            item {
                Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(Surface.copy(alpha = 0.55f)).clickable { vm.openLocation(location) }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FolderOpen, null, tint = Gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Continue browsing", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                        Text(vm.locationTitle(location), color = TextPrimary, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Outlined.ChevronRight, null, tint = TextMuted)
                }
            }
        }

        if (vm.bookmarks.isNotEmpty() || vm.cloudFolders.isNotEmpty()) {
            item {
                SectionLabel("Pinned places")
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(vm.bookmarks, key = { "bookmark-" + it.key }) { bookmark ->
                        PlaceChip(Icons.Outlined.BookmarkBorder, bookmark.label, bookmark.key.substringAfter(':').trimStart('/')) { vm.openBookmark(bookmark.key) }
                    }
                    items(vm.cloudFolders, key = { "cloud-" + it.treeUri }) { cloud ->
                        PlaceChip(Icons.Outlined.Cloud, cloud.label, "Document tree") { vm.openCloudFolder(cloud.treeUri) }
                    }
                }
            }
        }

        if (vm.homeRecents.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("Recent files")
                    Spacer(Modifier.weight(1f))
                    Text("SEE ALL", color = Gold, style = MaterialTheme.typography.labelSmall, modifier = Modifier.clip(MaterialTheme.shapes.small).clickable { vm.openCategory("Recent files", null, recent = true) }.padding(8.dp))
                }
                Spacer(Modifier.height(5.dp))
            }
            items(vm.homeRecents.take(4), key = { it.location.key }) { entry -> RecentFileRow(entry) { vm.openEntry(entry) } }
        }

        item {
            SectionLabel("Categories")
            Spacer(Modifier.height(8.dp))
            categories.chunked(columns).forEach { rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    rowItems.forEach { category -> CategoryTile(category, Modifier.weight(1f)) }
                    repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        if (extraVolumes.isNotEmpty()) {
            item {
                SectionLabel("Other storage")
                Spacer(Modifier.height(5.dp))
                extraVolumes.forEach { volume ->
                    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable { vm.openLocation(volume.location) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Storage, null, tint = Gold, modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(volume.name, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text(formatBytes(volume.freeBytes) + " free", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        if (volume.removable) Text("SD", color = Gold, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item {
            SectionLabel("Tools")
            Spacer(Modifier.height(8.dp))
            val tools = listOf(
                Tool("Analyzer", Icons.Outlined.BarChart) { vm.analyze(Location.Local(android.os.Environment.getExternalStorageDirectory().absolutePath)) },
                Tool("Recycle bin", Icons.Outlined.Delete, Rose) { vm.loadTrash() },
                Tool("Remote", Icons.Outlined.Cloud) { vm.loadRemoteProfiles() },
                Tool("Operations", Icons.Outlined.History) { vm.onOperations() },
                Tool("Applications", Icons.Outlined.Android) { vm.loadApps() },
                Tool("Add cloud / SD", Icons.Outlined.Add) { host.pickCloudFolder() },
            )
            tools.chunked(2).forEach { rowTools ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    rowTools.forEach { tool -> ToolTile(tool, Modifier.weight(1f)) }
                }
            }
        }
        item {
            Text(spec.name + " · " + spec.homeLayout.label, color = TextMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 4.dp))
        }
    }
}

private data class Category(val label: String, val icon: ImageVector, val tint: Color, val onClick: () -> Unit)
private data class Tool(val label: String, val icon: ImageVector, val tint: Color? = null, val onClick: () -> Unit)

@Composable
private fun StorageOverview(volume: Volume?, volumeCount: Int, onOpen: () -> Unit) {
    AnatejCard(onClick = onOpen, contentPadding = PaddingValues(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Gold.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.FolderOpen, null, tint = Gold, modifier = Modifier.size(23.dp))
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(volume?.name ?: "Storage", color = TextPrimary, style = MaterialTheme.typography.titleMedium)
                Text(if (volume != null) formatBytes(volume.usedBytes) + " used · " + formatBytes(volume.freeBytes) + " free" else "Grant access to read storage", color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            if (volumeCount > 1) Text(volumeCount.toString(), color = Gold, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(13.dp))
        StorageBar(volume?.usedFraction ?: 0f)
        Spacer(Modifier.height(7.dp))
        Row {
            Text(if (volume != null) ((volume.usedFraction * 100).toInt()).toString() + "% used" else "No volume", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            Spacer(Modifier.weight(1f))
            Text("OPEN", color = Gold, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun CategoryTile(category: Category, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().height(92.dp).clip(MaterialTheme.shapes.medium).background(Surface.copy(alpha = 0.72f)).border(1.dp, OutlineSoft.copy(alpha = 0.6f), MaterialTheme.shapes.medium).clickable(onClick = category.onClick).padding(11.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(category.icon, null, tint = category.tint, modifier = Modifier.size(23.dp))
        Spacer(Modifier.height(8.dp))
        Text(category.label, color = TextPrimary, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PlaceChip(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier.width(210.dp).clip(MaterialTheme.shapes.medium).background(SurfaceRaised.copy(alpha = 0.65f)).border(1.dp, OutlineSoft.copy(alpha = 0.6f), MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = Gold, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = TextMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ToolTile(tool: Tool, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(Surface.copy(alpha = 0.6f)).clickable(onClick = tool.onClick).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(tool.icon, null, tint = tool.tint ?: Gold, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(10.dp))
        Text(tool.label, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun RecentFileRow(entry: FileEntry, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        FileGlyph(entry, 36.dp)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.name, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(entry.location.key.substringAfter(':').trimStart('/'), color = TextMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(formatShortDate(entry.lastModified), color = TextMuted, style = MaterialTheme.typography.labelSmall)
    }
}
