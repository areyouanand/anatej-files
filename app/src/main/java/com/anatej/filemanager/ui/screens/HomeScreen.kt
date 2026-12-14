package com.anatej.filemanager.ui.screens

import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.Volume
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.StorageBar
import com.anatej.filemanager.ui.Wordmark
import com.anatej.filemanager.ui.fileTintForKind
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.LocalClaySpec
import kotlinx.coroutines.delay

// Matches the floating bottom navigation bar height (~62dp bar + 2 * 8dp outer padding).
private val HomeFloatingBarHeight = 80.dp
private val HomeBottomContentGap = 16.dp

@Composable
fun HomeScreen(vm: FileManagerViewModel, onOpenDrawer: () -> Unit) {
    val host = LocalHostActions.current
    val configuration = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    val reducedMotion = LocalClayReducedMotion.current
    // Six content categories stay balanced: one row on wide tablets, two rows
    // of three on tablets and phones, and two columns at very large font sizes.
    val columns = when {
        configuration.screenWidthDp >= 1000 && fontScale <= 1.4f -> 6
        fontScale > 1.3f -> 2
        else -> 3
    }
    val palette = LocalClayPalette.current
    val categories = listOf(
        Category("Images", Icons.Outlined.Image, fileTintForKind(EntryKind.IMAGE)) { vm.openCategory("Images", EntryKind.IMAGE) },
        Category("Videos", Icons.Outlined.Movie, fileTintForKind(EntryKind.VIDEO)) { vm.openCategory("Videos", EntryKind.VIDEO) },
        Category("Audio", Icons.Outlined.MusicNote, fileTintForKind(EntryKind.AUDIO)) { vm.openCategory("Audio", EntryKind.AUDIO) },
        Category("Documents", Icons.Outlined.Description, fileTintForKind(EntryKind.DOCUMENT)) { vm.openCategory("Documents", EntryKind.DOCUMENT) },
        Category("Downloads", Icons.Outlined.Download, palette.accentDeep) { vm.openDownloads() },
        Category("Archives", Icons.Outlined.Archive, fileTintForKind(EntryKind.ARCHIVE)) { vm.openCategory("Archives", EntryKind.ARCHIVE) },
    )
    val tools = listOf(
        Tool("Analyzer", Icons.Outlined.BarChart) {
            vm.analyze(Location.Local(Environment.getExternalStorageDirectory().absolutePath))
        },
        Tool("Organize", Icons.AutoMirrored.Outlined.Rule) { vm.openOrganizer() },
        Tool("Cleanup", Icons.Outlined.CleaningServices) { vm.openCleanup() },
    )

    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bottomContentPadding = HomeFloatingBarHeight + navigationBarBottom + HomeBottomContentGap

    LazyColumn(
        modifier = Modifier.fillMaxWidth().statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ClayIconButton(
                    icon = Icons.Outlined.Menu,
                    contentDescription = "Menu",
                    onClick = onOpenDrawer,
                    tint = palette.textSecondary,
                )
                Wordmark(modifier = Modifier.weight(1f), compact = true)
            }
        }
        if (!vm.storageGranted) {
            item {
                ClayCard(onClick = { host.requestStorageAccess() }, contentPadding = PaddingValues(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, null, tint = palette.accent)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Allow access to all files", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                            Text("Required for shared storage and SD cards.", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Text("Grant access", color = palette.accentDeep, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        item { StorageOverview(vm.volumes) { volume -> vm.openLocation(volume.location) } }

        if (vm.homeRecents.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionLabel("Recent files")
                    Spacer(Modifier.weight(1f))
                    Text(
                        "See all",
                        color = palette.accent,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.small)
                            .clickable { vm.openCategory("Recent files", null, recent = true) }
                            .padding(8.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
            itemsIndexed(vm.homeRecents.take(4), key = { _, it -> it.location.key }) { _, entry ->
                Box(if (reducedMotion) Modifier else Modifier.animateItem()) {
                    RecentFileRow(entry) { vm.openEntry(entry) }
                }
            }
        }

        item {
            SectionLabel("Categories")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                categories.chunked(columns).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                        rowItems.forEach { category ->
                            CategoryTile(category, Modifier.weight(1f))
                        }
                        repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }

        item {
            SectionLabel("Tools")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                tools.forEach { tool -> ToolTile(tool, Modifier.weight(1f)) }
            }
        }
    }
}

private data class Category(val label: String, val icon: ImageVector, val tint: Color, val onClick: () -> Unit)
private data class Tool(val label: String, val icon: ImageVector, val onClick: () -> Unit)

@Composable
private fun StorageOverview(volumes: List<Volume>, onOpen: (Volume) -> Unit) {
    val volume = volumes.firstOrNull()
    val reduced = LocalClayReducedMotion.current
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val targetFraction = volume?.usedFraction ?: 0f
    val animatedFraction by animateFloatAsState(
        targetValue = if (reduced || started) targetFraction else 0f,
        animationSpec = if (reduced) snap() else tween(durationMillis = 400, easing = FastOutSlowInEasing),
        label = "storageHeroProgress",
    )
    val palette = LocalClayPalette.current
    ClayCard(
        onClick = if (volume != null) ({ onOpen(volume) }) else null,
        contentPadding = PaddingValues(16.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(volume?.name ?: "Storage", color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                if (volume != null) formatBytes(volume.usedBytes) + " used · " + formatBytes(volume.freeBytes) + " free"
                else "Grant access to read storage",
                color = palette.textMuted,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Spacer(Modifier.height(16.dp))
        StorageBar(animatedFraction)
        Spacer(Modifier.height(8.dp))
        Text(
            if (volume != null) ((volume.usedFraction * 100).toInt()).toString() + "% used" else "No volume",
            color = palette.textSecondary,
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun CategoryTile(category: Category, modifier: Modifier = Modifier) {
    val palette = LocalClayPalette.current
    ClayCard(
        onClick = category.onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 92.dp),
        contentPadding = PaddingValues(12.dp),
    ) {
        Icon(category.icon, null, tint = category.tint, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(category.label, color = palette.textPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ToolTile(tool: Tool, modifier: Modifier = Modifier) {
    val palette = LocalClayPalette.current
    ClayCard(
        onClick = tool.onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 92.dp),
        contentPadding = PaddingValues(12.dp),
    ) {
        Icon(tool.icon, null, tint = palette.accent, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(tool.label, color = palette.textPrimary, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun RecentFileRow(entry: FileEntry, onClick: () -> Unit) {
    val palette = LocalClayPalette.current
    Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        FileGlyph(entry, 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(entry.name, color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(entry.location.key.substringAfter(':').trimStart('/'), color = palette.textMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Text(formatShortDate(entry.lastModified), color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
    }
}
