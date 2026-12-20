package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun CollectionScreen(vm: FileManagerViewModel) {
    val collection = vm.collection
    val palette = LocalClayPalette.current
    var sortMode by remember { mutableIntStateOf(0) }
    val mediaGrid = collection.entries.firstOrNull()?.kind in setOf(EntryKind.IMAGE, EntryKind.VIDEO)
    val sorted = remember(collection.entries, sortMode) {
        when (sortMode) {
            1 -> collection.entries.sortedByDescending { it.lastModified }
            2 -> collection.entries.sortedByDescending { it.size }
            else -> collection.entries.sortedBy { it.name.lowercase() }
        }
    }
    val columns = fileGridColumns()

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            ClayIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", vm::navigateBack, tint = palette.textSecondary)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Library", color = palette.textPrimary, style = MaterialTheme.typography.headlineSmall)
                Text(
                    collection.title + " · " + collection.entries.size + " items · " + formatBytes(collection.entries.sumOf { it.size }),
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                )
            }
            if (vm.partialMedia && (collection.recent || collection.kind in setOf(EntryKind.IMAGE, EntryKind.VIDEO))) {
                ClayIconButton(Icons.Outlined.GridView, "Change selected photos and videos",
                    com.anatej.filemanager.ui.LocalHostActions.current.chooseMedia, tint = palette.accent)
            }
            ClayChip(
                label = listOf("Name", "Date", "Size")[sortMode],
                selected = false,
                onClick = { sortMode = (sortMode + 1) % 3 },
                leadingIcon = Icons.AutoMirrored.Outlined.Sort,
            )
        }
        when {
            collection.loading -> LoadingLine("Collecting files…")
            collection.entries.isEmpty() -> EmptyState(
                Icons.Outlined.FolderOpen,
                "Nothing here yet",
                "Files of this type will appear once the system has indexed them.",
            )
            mediaGrid -> LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp, 6.dp, 32.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(sorted, key = { it.location.key }) { entry -> CollectionTile(entry) { vm.openEntry(entry) } }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp, 6.dp, 32.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(sorted, key = { it.location.key }) { entry -> CollectionRow(entry) { vm.openEntry(entry) } }
            }
        }
    }
}

@Composable
private fun CollectionTile(entry: FileEntry, onClick: () -> Unit) {
    val palette = LocalClayPalette.current
    ClayCard(onClick = onClick, modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp), contentPadding = PaddingValues(12.dp)) {
        FileGlyph(entry, 64.dp)
        Spacer(Modifier.height(10.dp))
        Text(entry.name, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(if (entry.isDirectory) "Folder" else formatBytes(entry.size), color = palette.textMuted, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun CollectionRow(entry: FileEntry, onClick: () -> Unit) {
    val palette = LocalClayPalette.current
    ClayCard(onClick = onClick, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FileGlyph(entry, 42.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(entry.name, color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(entry.location.key.substringAfter(':').trimStart('/'), color = palette.textMuted, style = MaterialTheme.typography.labelMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text(if (entry.isDirectory) "Folder" else formatBytes(entry.size), color = palette.textMuted, style = MaterialTheme.typography.labelMedium)
        }
    }
}
