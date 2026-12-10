package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejConfirmDialog
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.formatDate
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun TrashScreen(vm: FileManagerViewModel) {
    var confirmEmpty by remember { mutableStateOf(false) }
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
                Text("Recycle bin", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${vm.trashItems.size} item(s) · kept for 30 days",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            if (vm.trashItems.isNotEmpty()) {
                TextButton(onClick = { confirmEmpty = true }) {
                    Text("Empty", color = Rose, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (vm.trashItems.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Delete,
                title = "Recycle bin is empty",
                message = "Deleted files wait here for 30 days so a mis-tap can be undone.",
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(vm.trashItems, key = { it.id }) { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .background(Surface.copy(alpha = 0.55f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.name,
                                color = TextPrimary,
                                style = MaterialTheme.typography.bodyLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                "${if (item.isDirectory) "Folder" else formatBytes(item.size)} · " +
                                    "deleted ${formatDate(item.deletedAt)}",
                                color = TextMuted,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                            Text(
                                item.originalParentKey.substringAfter(':').trimStart('/'),
                                color = TextMuted,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { vm.restoreTrash(item) }) {
                            Icon(Icons.Outlined.Restore, contentDescription = "Restore", tint = Gold, modifier = Modifier.size(20.dp))
                        }
                        IconButton(onClick = { vm.deleteTrash(item) }) {
                            Icon(Icons.Outlined.DeleteForever, contentDescription = "Delete forever", tint = Rose, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }

    if (confirmEmpty) {
        AnatejConfirmDialog(
            title = "Empty recycle bin",
            message = "Permanently delete every item in the recycle bin? This cannot be undone.",
            confirmLabel = "Empty bin",
            destructive = true,
            onConfirm = vm::emptyTrash,
            onDismiss = { confirmEmpty = false },
        )
    }
}
