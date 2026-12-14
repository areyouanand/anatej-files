package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.anatej.filemanager.ui.ClayScreenHeader
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.GhostButton
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun CleanupScreen(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    var pendingDelete by remember { mutableStateOf<Pair<List<FileEntry>, String>?>(null) }
    var expandedGroup by remember { mutableStateOf<String?>(null) }
    val recycle = vm.recycleBin()

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        ClayScreenHeader(
            title = "Cleanup",
            navigationIcon = {
                ClayIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", vm::navigateBack, tint = palette.textSecondary)
            },
            actions = {
                ClayIconButton(
                    icon = Icons.Outlined.Refresh,
                    contentDescription = "Scan again",
                    onClick = vm::scanCleanup,
                    tint = palette.accentDeep,
                )
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ClayCard {
                    Column(Modifier.fillMaxWidth()) {
                        Text("Scanning folder", color = palette.textMuted, style = MaterialTheme.typography.labelMedium)
                        Text(vm.cleanupSource?.path ?: "Downloads", color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.height(12.dp))
                    GhostButton(
                        text = "Change source",
                        onClick = vm::onBrowser,
                        icon = Icons.Outlined.FolderOpen,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CleanupCategory.entries.forEach { category ->
                        ClayChip(category.label, vm.cleanupCategory == category, { vm.updateCleanupCategory(category) })
                    }
                }
            }

            when (vm.cleanupCategory) {
                CleanupCategory.DUPLICATES -> {
                    item {
                        Text("Matched by size and SHA-256. The first copy in each group is kept.", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    if (!vm.cleanupScanning && vm.cleanupDuplicates.isNotEmpty()) {
                        item {
                            val extras = vm.duplicateExtras()
                            val reclaim = extras.sumOf { it.size }
                            ClayCard {
                                Text(countLabel(vm.cleanupDuplicates.size, "duplicate group"), color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
                                Text(countLabel(extras.size, "extra copy", "extra copies") + " · " + formatBytes(reclaim) + " recoverable", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                                Spacer(Modifier.height(12.dp))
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
                        Text("Folders with no files or subfolders. Symlinks are ignored.", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    if (!vm.cleanupScanning && vm.cleanupEmptyFolders.isNotEmpty()) {
                        item {
                            ClayCard {
                                Text(countLabel(vm.cleanupEmptyFolders.size, "empty folder"), color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(12.dp))
                                ClayButton(
                                    text = if (recycle) "Move empty folders to recycle bin" else "Delete empty folders",
                                    onClick = { pendingDelete = vm.cleanupEmptyFolders to "Remove empty folders" },
                                    icon = Icons.Outlined.Delete,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                        items(vm.cleanupEmptyFolders, key = { it.location.key }) { folder ->
                            EntryCard(folder, trailing = null)
                        }
                    }
                }
                CleanupCategory.LARGE_FILES -> {
                    item {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        Spacer(Modifier.height(12.dp))
                        ClayProgressBar(progress = null)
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
            message = countLabel(entries.size, "item") +
                if (recycle) " will be moved to the recycle bin." else " will be permanently deleted. This cannot be undone.",
            confirmLabel = if (recycle) "Move to recycle bin" else "Delete permanently",
            destructive = true,
            onConfirm = { vm.cleanupDelete(entries, label) },
            dismissLabel = "Cancel",
        )
    }
}

private fun countLabel(count: Int, singular: String, plural: String = singular + "s"): String =
    "$count ${if (count == 1) singular else plural}"

@Composable
private fun DuplicateGroupCard(group: DuplicateGroup, expanded: Boolean, onToggle: () -> Unit) {
    val palette = LocalClayPalette.current
    ClayCard(onClick = onToggle, contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(formatBytes(group.size) + " each", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                Text(countLabel(group.files.size, "matching file"), color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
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
        }
    }
}

@Composable
private fun EntryCard(
    entry: FileEntry,
    trailing: String?,
    onReveal: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    ClayCard(
        onClick = onReveal,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FileGlyph(entry, 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.name, color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(entry.location.key.substringAfter(':').trimStart('/'), color = palette.textMuted, style = MaterialTheme.typography.labelSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (trailing != null) {
                    Text(trailing, color = palette.textSecondary, style = MaterialTheme.typography.labelMedium)
                }
            }
            if (onDelete != null) {
                ClayIconButton(Icons.Outlined.Delete, "Delete " + entry.name, onDelete, tint = palette.danger)
            }
        }
    }
}
