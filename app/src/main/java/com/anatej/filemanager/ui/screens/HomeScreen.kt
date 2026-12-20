package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.animation.core.*
import androidx.compose.runtime.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.ui.Ink
import com.anatej.filemanager.ui.Signal
import com.anatej.filemanager.ui.arrive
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import com.anatej.filemanager.ui.AtlasIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.Volume
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.fileTintForKind
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.Wordmark
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun HomeScreen(vm: FileManagerViewModel, onOpenDrawer: () -> Unit) {
    val host = LocalHostActions.current
    val width = windowWidth()
    val fontScale = LocalDensity.current.fontScale
    val reducedMotion = LocalClayReducedMotion.current
    // Only wide tablets keep eight category tiles. Narrower screens use four
    // wider tiles so accessibility font scaling cannot break labels mid-word;
    // very large fonts on phones fall back to two columns.
    val columns = when {
        width >= 1000.dp && fontScale <= 1.4f -> 8
        width >= 600.dp -> 4
        width < 360.dp || fontScale > 1.1f -> 2
        else -> 4
    }
    val palette = LocalClayPalette.current
    val categories = listOf(
        Category("Images", Icons.Outlined.Image, fileTintForKind(EntryKind.IMAGE)) { vm.openCategory("Images", EntryKind.IMAGE) },
        Category("Videos", Icons.Outlined.Movie, fileTintForKind(EntryKind.VIDEO)) { vm.openCategory("Videos", EntryKind.VIDEO) },
        Category("Audio", Icons.Outlined.MusicNote, fileTintForKind(EntryKind.AUDIO)) { vm.openCategory("Audio", EntryKind.AUDIO) },
        Category("Docs", Icons.Outlined.Description, fileTintForKind(EntryKind.DOCUMENT)) { vm.openCategory("Documents", EntryKind.DOCUMENT) },
        Category("Download", Icons.Outlined.Download, palette.accentDeep) { vm.openDownloads() },
        Category("Archives", Icons.Outlined.Archive, fileTintForKind(EntryKind.ARCHIVE)) { vm.openCategory("Archives", EntryKind.ARCHIVE) },
        Category("Recent", Icons.Outlined.History, palette.secondary) { vm.openCategory("Recent files", null, recent = true) },
        Category("Apps", Icons.Outlined.Apps, fileTintForKind(EntryKind.APK)) { vm.loadApps() },
    )

    LazyColumn(
        modifier = Modifier.fillMaxWidth().statusBarsPadding().navigationBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenDrawer) { Icon(Icons.Outlined.Menu, "Menu", tint = TextSecondary) }
                Wordmark(modifier = Modifier.weight(1f), compact = true)
                IconButton(onClick = vm::onSettings) { Icon(Icons.Outlined.Settings, "Settings", tint = TextSecondary) }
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
        item { StorageOverview(vm.volumes) { volume -> vm.openLocation(volume.location) } }

        item {
            SectionLabel("Collections")
            Spacer(Modifier.height(8.dp))
            categories.chunked(columns).forEachIndexed { index, rowItems ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.arrive(65 + index * 50).padding(bottom = 8.dp)) {
                    rowItems.forEach { category -> CategoryTile(category, Modifier.weight(1f)) }
                    repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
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
            items(vm.homeRecents.take(4), key = { it.location.key }) { entry ->
                Box(if (reducedMotion) Modifier else Modifier.animateItem()) {
                    RecentFileRow(entry) { vm.openEntry(entry) }
                }
            }
        }


    }
}

private data class Category(val label: String, val icon: ImageVector, val tint: Color, val onClick: () -> Unit)

@Composable
private fun StorageOverview(volumes: List<Volume>, onOpen: (Volume) -> Unit) {
    val volume = volumes.firstOrNull()
    if (volume == null) return
    val reduced = LocalClayReducedMotion.current
    val fill = remember(volume.location.key) { Animatable(0f) }
    val fraction = volume.usedFraction.coerceIn(0f, 1f)
    LaunchedEffect(fraction, reduced) {
        if (reduced) fill.snapTo(fraction) else fill.animateTo(fraction, tween(840, 90))
    }
    Column {
        Box(Modifier.fillMaxWidth().arrive().clip(MaterialTheme.shapes.extraLarge)
            .background(Ink).clickable { onOpen(volume) }) {
            Contours(Modifier.matchParentSize())
            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Storage, null, tint = Signal, modifier = Modifier.size(19.dp))
                    Spacer(Modifier.width(9.dp))
                    Text(volume.name, color = Color.White, style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.weight(1f))
                    Icon(Icons.Outlined.ChevronRight, null, tint = Signal)
                }
                Spacer(Modifier.height(15.dp))
                Text(formatBytes(volume.freeBytes) + " free", color = Color.White,
                    style = MaterialTheme.typography.displaySmall, letterSpacing = (-1).sp)
                Spacer(Modifier.height(12.dp))
                Canvas(Modifier.fillMaxWidth().height(15.dp)) {
                    val step = size.width / 54
                    repeat(54) { i ->
                        val color = if (i + .5f <= 54 * fill.value) Signal else Color(0xFF465075)
                        drawRoundRect(color, Offset(step*i, 0f), Size(step*.65f, size.height), CornerRadius(step*.2f))
                    }
                }
                Spacer(Modifier.height(9.dp))
                Text("${(fraction * 100).toInt()}% used  /  ${formatBytes(volume.totalBytes)} total",
                    color = Color(0xFFDCE3FF), style = MaterialTheme.typography.labelSmall)
            }
        }
        if (volumes.size > 1) {
            Spacer(Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(volumes, key = { it.location.key }) { item ->
                    Row(
                        Modifier.clip(MaterialTheme.shapes.large).background(SurfaceRaised).clickable { onOpen(item) }.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Storage, null, tint = Gold, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(7.dp))
                        Text(item.name, color = TextPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTile(category: Category, modifier: Modifier = Modifier) {
    ClayCard(
        onClick = category.onClick,
        modifier = modifier,
        elevation = 0.dp,
        containerColor = lerp(SurfaceRaised, category.tint, .09f),
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 11.dp),
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(category.icon, null, tint = category.tint, modifier = Modifier.size(26.dp))
            Spacer(Modifier.height(7.dp))
            Text(category.label, color = TextPrimary, style = MaterialTheme.typography.labelMedium,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun Contours(modifier: Modifier) {
    val phase = if (LocalClayReducedMotion.current) null else {
        val speed = com.anatej.filemanager.LocalWorkspace.current?.speed ?: 1f
        rememberInfiniteTransition(label = "terrain").animateFloat(0f, 1f,
            infiniteRepeatable(tween((5400 / speed).toInt(), easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "drift")
    }
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val t = phase?.value ?: .5f
        val path = Path()
        repeat(23) { i ->
            val y = h * (i * .044f - .36f)
            path.reset()
            path.moveTo(w*.43f, y - h*.35f)
            path.cubicTo(w*(.64f + t*.09f), y - h*.54f, w*.6f, y + h*.48f, w*.8f, y + h*.18f)
            path.cubicTo(w*.9f, y, w*(.92f + t*.08f), y - h*.14f, w*1.1f, y + h*.23f)
            drawPath(path, Color(0xFF999CFF).copy(.47f), style = Stroke(1.dp.toPx()))
        }
        drawRect(Brush.horizontalGradient(listOf(Ink, Ink.copy(.9f), Color.Transparent)))
    }
}

@Composable
private fun PlaceChip(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    ClayCard(
        onClick = onClick,
        modifier = Modifier.width(210.dp),
        contentPadding = PaddingValues(12.dp),
        elevation = 6.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Gold, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = TextMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        }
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
