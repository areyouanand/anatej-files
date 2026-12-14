package com.anatej.filemanager.ui.screens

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.CleanupCategory
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.DuplicateGroup
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.ClayButton
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.GhostButton
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun CleanupScreen(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    var pendingDelete by remember { mutableStateOf<Pair<List<FileEntry>, String>?>(null) }
    var expandedGroup by remember { mutableStateOf<String?>(null) }
    val recycle = vm.recycleBin()

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            ClayIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", vm::navigateBack, tint = palette.textSecondary)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Cleanup tools", color = palette.textPrimary, style = MaterialTheme.typography.headlineSmall)
                Text("Find duplicates, empty folders, and large or old files", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp, 4.dp, 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ClayCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(44.dp).clip(MaterialTheme.shapes.large).background(palette.accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.FolderOpen, null, tint = palette.accentDeep, modifier = Modifier.size(23.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Scanning folder", color = palette.textMuted, style = MaterialTheme.typography.labelMedium)
                            Text(vm.cleanupSource?.path ?: "Downloads", color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        ClayIconButton(Icons.Outlined.Refresh, "Scan again", vm::scanCleanup)
                    }
                    Spacer(Modifier.height(10.dp))
                    GhostButton("Back to Files to choose another folder", onClick = vm::onBrowser)
                }
            }

            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CleanupCategory.entries.forEach { category ->
                        ClayChip(category.label, vm.cleanupCategory == category, { vm.updateCleanupCategory(category) })
                    }
                }
            }

            when (vm.cleanupCategory) {
                CleanupCategory.DUPLICATES -> {
                    item {
                        Text("Duplicate files are matched by size and SHA-256 content. The first copy in each group is kept.", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    if (!vm.cleanupScanning && vm.cleanupDuplicates.isNotEmpty()) {
                        item {
                            val extras = vm.duplicateExtras()
                            val reclaim = extras.sumOf { it.size }
                            ClayCard {
                                Text(vm.cleanupDuplicates.size.toString() + " duplicate groups", color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
                                Text(extras.size.toString() + " extra copies · " + formatBytes(reclaim) + " recoverable", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(10.dp))
                                ClayButton(
                                    text = if (recycle) "Move duplicate copies to recycle bin" else "Delete duplicate copies",
                                    onClick = { pendingDelete = extras to "Remove duplicate copies" },
                                    icon = Icons.Outlined.Delete,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        items(vm.cleanupDuplicates, key = { it.hash + it.size }) { group ->
                            DuplicateGroupCard(group, expandedGroup == group.hash + group.size) {
                                expandedGroup = if (expandedGroup == group.hash + group.size) null else group.hash + group.size
                            }
                        }
                    }
                }
                CleanupCategory.EMPTY_FOLDERS -> {
                    item {
                        Text("Empty folders contain no files or subfolders. Symlinks are ignored.", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    if (!vm.cleanupScanning && vm.cleanupEmptyFolders.isNotEmpty()) {
                        item {
                            ClayCard {
                                Text(vm.cleanupEmptyFolders.size.toString() + " empty folders", color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(10.dp))
                                ClayButton(
                                    text = if (recycle) "Move empty folders to recycle bin" else "Delete empty folders",
                                    onClick = { pendingDelete = vm.cleanupEmptyFolders to "Remove empty folders" },
                                    icon = Icons.Outlined.Delete,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        items(vm.cleanupEmptyFolders, key = { it.location.key }) { folder ->
                            EntryCard(folder, trailing = folder.location.key.substringAfter(':').trimStart('/'))
                        }
                    }
                }
                CleanupCategory.LARGE_FILES -> {
                    item {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf("10 MB" to 10L * 1024 * 1024, "100 MB" to 100L * 1024 * 1024, "1 GB" to 1024L * 1024 * 1024).forEach { (label, bytes) ->
                                ClayChip(label, vm.cleanupMinLargeBytes == bytes, { vm.updateCleanupMinLargeBytes(bytes) })
                            }
                        }
                    }
                    items(vm.cleanupLargeFiles, key = { it.location.key }) { file ->
                        EntryCard(
                            file,
                            trailing = formatBytes(file.size),
                            onReveal = { vm.openLocation(file.location) },
                            onDelete = { pendingDelete = listOf(file) to (if (recycle) "Move file to recycle bin" else "Delete file") },
                        )
                    }
                }
                CleanupCategory.OLD_FILES -> {
                    item {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                            listOf("30 days" to 30, "90 days" to 90, "1 year" to 365).forEach { (label, days) ->
                                ClayChip(label, vm.cleanupAgeDays == days, { vm.updateCleanupAgeDays(days) })
                            }
                        }
                    }
                    items(vm.cleanupOldFiles, key = { it.location.key }) { file ->
                        EntryCard(
                            file,
                            trailing = formatBytes(file.size) + " · " + formatShortDate(file.lastModified),
                            onReveal = { vm.openLocation(file.location) },
                            onDelete = { pendingDelete = listOf(file) to (if (recycle) "Move file to recycle bin" else "Delete file") },
                        )
                    }
                }
            }

            if (vm.cleanupScanning) {
                item {
                    ClayCard {
                        Text("Scanning folder…", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
                        ClayProgressBar(progress = null)
                        Spacer(Modifier.height(8.dp))
                        Text("Large folders can take a while. Results appear as soon as the scan finishes.", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else if (vm.cleanupError != null) {
                item { EmptyState(Icons.Outlined.FolderOpen, "Scan failed", vm.cleanupError ?: "Could not scan this folder") }
            } else {
                val empty = when (vm.cleanupCategory) {
                    CleanupCategory.DUPLICATES -> vm.cleanupDuplicates.isEmpty()
                    CleanupCategory.EMPTY_FOLDERS -> vm.cleanupEmptyFolders.isEmpty()
                    CleanupCategory.LARGE_FILES -> vm.cleanupLargeFiles.isEmpty()
                    CleanupCategory.OLD_FILES -> vm.cleanupOldFiles.isEmpty()
                }
                if (empty) {
                    item {
                        EmptyState(
                            Icons.Outlined.FolderOpen,
                            "Nothing found",
                            when (vm.cleanupCategory) {
                                CleanupCategory.DUPLICATES -> "No duplicate files were found in this folder."
                                CleanupCategory.EMPTY_FOLDERS -> "No empty folders were found."
                                CleanupCategory.LARGE_FILES -> "No files larger than the selected size."
                                CleanupCategory.OLD_FILES -> "No files older than the selected age."
                            },
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { (entries, label) ->
        ClayDialog(
            onDismissRequest = { pendingDelete = null },
            title = label + "?",
            message = entries.size.toString() + " item(s) will be " +
                (if (recycle) "moved to the recycle bin" else "permanently deleted") +
                ". This cannot be undone from the file list.",
            confirmLabel = if (recycle) "Move to recycle bin" else "Delete permanently",
            destructive = true,
            onConfirm = { vm.cleanupDelete(entries, label) },
            dismissLabel = "Cancel",
        )
    }
}

@Composable
private fun DuplicateGroupCard(group: DuplicateGroup, expanded: Boolean, onToggle: () -> Unit) {
    val palette = LocalClayPalette.current
    ClayCard(onClick = onToggle, contentPadding = PaddingValues(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(formatBytes(group.size) + " each", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                Text(group.files.size.toString() + " matching files", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
            }
            Text(if (expanded) "Hide" else "Preview", color = palette.accentDeep, style = MaterialTheme.typography.labelMedium)
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            group.files.forEachIndexed { index, file ->
                Text(
                    (if (index == 0) "Keep: " else "Copy: ") + file.location.key.substringAfter(':').trimStart('/'),
                    color = palette.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text("Hash: " + group.hash.take(16) + "…", color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun EntryCard(
    entry: FileEntry,
    trailing: String,
    onReveal: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    ClayCard(
        onClick = onReveal,
        contentPadding = PaddingValues(13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(entry.name, color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(entry.location.key.substringAfter(':').trimStart('/'), color = palette.textMuted, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(trailing, color = palette.textSecondary, style = MaterialTheme.typography.labelMedium)
            }
            if (onDelete != null) {
                ClayIconButton(Icons.Outlined.Delete, "Delete " + entry.name, onDelete, tint = palette.danger)
            }
        }
    }
}
