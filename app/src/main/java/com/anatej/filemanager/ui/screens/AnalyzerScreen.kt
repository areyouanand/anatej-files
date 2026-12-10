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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Refresh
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.AnalyzerReport
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FolderUsage
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.PrimaryButton
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun AnalyzerScreen(vm: FileManagerViewModel) {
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
            IconButton(onClick = { vm.onBrowser() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = TextMuted)
            }
            Column(Modifier.weight(1f)) {
                Text("Storage analyzer", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
                Text(
                    vm.analyzer?.rootPath ?: "Scan a folder to find large files",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = { vm.analyzeCurrentFolder() }) {
                Icon(Icons.Outlined.Refresh, contentDescription = "Rescan", tint = Gold)
            }
        }

        when {
            vm.analyzerRunning -> LoadingLine("Scanning folder…")
            vm.analyzer == null -> EmptyState(
                icon = Icons.Outlined.BarChart,
                title = "See where the space goes",
                message = "Scan internal storage or the folder you are browsing.",
                action = {
                    PrimaryButton(
                        text = "Analyze internal storage",
                        onClick = {
                            vm.analyze(
                                com.anatej.filemanager.core.Location.Local(
                                    android.os.Environment.getExternalStorageDirectory().absolutePath,
                                ),
                            )
                        },
                    )
                },
            )
            else -> AnalyzerContent(vm.analyzer!!) { vm.openEntry(it) }
        }
    }
}

@Composable
private fun AnalyzerContent(report: AnalyzerReport, onOpenFile: (com.anatej.filemanager.core.FileEntry) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AnatejCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.BarChart, contentDescription = null, tint = Gold, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(formatBytes(report.totalBytes), color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
                        Text(
                            "${report.fileCount} files · ${report.folderCount} folders",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        item {
            Text("By type", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(6.dp))
            report.byKind.forEach { (kind, bytes) ->
                CategoryBar(kind, bytes, report.totalBytes)
            }
        }

        if (report.topFolders.isNotEmpty()) {
            item {
                Text("Largest folders", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(4.dp))
                report.topFolders.take(12).forEach { folder ->
                    FolderBar(folder, report.totalBytes)
                }
            }
        }

        item {
            Text("Largest files", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
        }
        items(report.topFiles.take(30), key = { it.location.key }) { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .clickable { onOpenFile(entry) }
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(kindIcon(entry.kind), contentDescription = null, tint = kindColor(entry.kind), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.name, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        entry.location.key.substringAfter(':').trimStart('/'),
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(formatBytes(entry.size), color = TextSecondary, style = MaterialTheme.typography.labelSmall)
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun CategoryBar(kind: EntryKind, bytes: Long, total: Long) {
    val fraction = if (total <= 0) 0f else (bytes.toFloat() / total).coerceIn(0f, 1f)
    Column(Modifier.padding(vertical = 3.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(kindIcon(kind), contentDescription = null, tint = kindColor(kind), modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
            Text(kindLabel(kind), color = TextSecondary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(formatBytes(bytes), color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(Surface),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(5.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(kindColor(kind).copy(alpha = 0.85f)),
            )
        }
    }
}

@Composable
private fun FolderBar(folder: FolderUsage, total: Long) {
    val fraction = if (total <= 0) 0f else (folder.bytes.toFloat() / total).coerceIn(0f, 1f)
    Column(Modifier.padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Folder, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
            Text(folder.name, color = TextSecondary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(formatBytes(folder.bytes), color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(Surface),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(4.dp)
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(Gold.copy(alpha = 0.8f)),
            )
        }
    }
}

private fun kindLabel(kind: EntryKind): String = when (kind) {
    EntryKind.IMAGE -> "Images"
    EntryKind.VIDEO -> "Videos"
    EntryKind.AUDIO -> "Audio"
    EntryKind.DOCUMENT -> "Documents"
    EntryKind.ARCHIVE -> "Archives"
    EntryKind.APK -> "Applications"
    EntryKind.TEXT -> "Text and code"
    EntryKind.FOLDER -> "Folders"
    EntryKind.OTHER -> "Other"
}

private fun kindIcon(kind: EntryKind): ImageVector = when (kind) {
    EntryKind.IMAGE -> Icons.Outlined.Image
    EntryKind.VIDEO -> Icons.Outlined.Movie
    EntryKind.AUDIO -> Icons.Outlined.MusicNote
    EntryKind.DOCUMENT -> Icons.Outlined.Description
    EntryKind.ARCHIVE -> Icons.Outlined.Archive
    EntryKind.APK -> Icons.Outlined.Android
    EntryKind.TEXT -> Icons.Outlined.Code
    EntryKind.FOLDER -> Icons.Outlined.Folder
    EntryKind.OTHER -> Icons.AutoMirrored.Outlined.InsertDriveFile
}

@Composable
private fun kindColor(kind: EntryKind): Color = when (kind) {
    EntryKind.IMAGE -> Color(0xFFF48FB1)
    EntryKind.VIDEO -> Color(0xFFB39DDB)
    EntryKind.AUDIO -> Color(0xFF4DD0E1)
    EntryKind.DOCUMENT -> Color(0xFFFFB74D)
    EntryKind.ARCHIVE -> Color(0xFF9575CD)
    EntryKind.APK -> Color(0xFF81C784)
    EntryKind.TEXT -> Color(0xFF64B5F6)
    EntryKind.FOLDER -> Gold
    EntryKind.OTHER -> Color(0xFF90A4AE)
}
