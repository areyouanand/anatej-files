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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary

@Composable
fun CollectionScreen(vm: FileManagerViewModel) {
    val collection = vm.collection
    val grid = collection.title == "Images" || collection.title == "Videos"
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
                Text(collection.title, color = TextPrimary, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${collection.entries.size} item(s)",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Icon(
                if (grid) Icons.Outlined.Image else Icons.Outlined.FolderOpen,
                contentDescription = null,
                tint = Gold,
                modifier = Modifier.size(20.dp),
            )
        }

        when {
            collection.loading -> LoadingLine("Collecting files…")
            collection.entries.isEmpty() -> EmptyState(
                icon = Icons.Outlined.FolderOpen,
                title = "Nothing here yet",
                message = "Files of this type will appear once the system has indexed them.",
            )
            grid -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(collection.entries, key = { it.location.key }) { entry ->
                    CollectionTile(entry) {
                        if (entry.isDirectory) vm.openLocation(entry.location) else vm.openEntry(entry)
                    }
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(collection.entries, key = { it.location.key }) { entry ->
                    CollectionRow(entry) {
                        if (entry.isDirectory) vm.openLocation(entry.location) else vm.openEntry(entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun CollectionTile(entry: FileEntry, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Surface.copy(alpha = 0.55f))
            .border(1.dp, OutlineSoft.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(10.dp),
    ) {
        FileGlyph(entry, 58.dp)
        Spacer(Modifier.height(9.dp))
        Text(
            entry.name,
            color = TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            if (entry.isDirectory) "Folder" else formatBytes(entry.size),
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun CollectionRow(entry: FileEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FileGlyph(entry, 40.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                entry.location.key.substringAfter(':').trimStart('/'),
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            if (entry.isDirectory) "FOLDER" else formatBytes(entry.size),
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
