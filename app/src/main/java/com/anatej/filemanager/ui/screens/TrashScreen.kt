package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.TrashItem
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.formatDate
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.theme.LocalClayPalette

private const val TRASH_RETENTION_DAYS = 30
private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

@Composable
fun TrashScreen(vm: FileManagerViewModel) {
    var confirmEmpty by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<TrashItem?>(null) }
    val items = vm.trashItems
    val totalBytes = items.sumOf { it.size }
    val now = remember(items) { System.currentTimeMillis() }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        TrashHeader(
            count = items.size,
            totalBytes = totalBytes,
            onBack = vm::navigateBack,
            onEmpty = if (items.isEmpty()) null else ({ confirmEmpty = true }),
        )

        if (items.isEmpty()) {
            EmptyTrashCard()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    ClayCard {
                        SectionLabel("Reclaimable")
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                formatBytes(totalBytes),
                                color = LocalClayPalette.current.textPrimary,
                                style = MaterialTheme.typography.headlineMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (items.size == 1) "1 item" else "${items.size} items",
                                color = LocalClayPalette.current.textSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Items are permanently removed 30 days after deletion.",
                            color = LocalClayPalette.current.textSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                items(items, key = { it.id }) { item ->
                    TrashItemCard(
                        item = item,
                        daysLeft = trashDaysLeft(item.deletedAt, now),
                        onRestore = { vm.restoreTrash(item) },
                        onDelete = { pendingDelete = item },
                    )
                }
                item {
                    Text(
                        "Restore or delete an item now to free space sooner.",
                        color = LocalClayPalette.current.textMuted,
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    )
                }
            }
        }
    }

    if (confirmEmpty) {
        ClayDialog(
            onDismissRequest = { confirmEmpty = false },
            title = "Empty recycle bin",
            message = "Permanently delete every item in the recycle bin? This cannot be undone.",
            confirmLabel = "Empty bin",
            destructive = true,
            onConfirm = vm::emptyTrash,
            dismissLabel = "Cancel",
        )
    }

    pendingDelete?.let { item ->
        ClayDialog(
            onDismissRequest = { pendingDelete = null },
            title = "Delete forever",
            message = "\"${item.name}\" will be permanently deleted. This cannot be undone.",
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = { vm.deleteTrash(item) },
            dismissLabel = "Cancel",
        )
    }
}

@Composable
private fun TrashHeader(
    count: Int,
    totalBytes: Long,
    onBack: () -> Unit,
    onEmpty: (() -> Unit)?,
) {
    val palette = LocalClayPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClayIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
            tint = palette.textSecondary,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Recycle bin",
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (count == 0) {
                    "Nothing to restore"
                } else {
                    "${if (count == 1) "1 item" else "$count items"} · ${formatBytes(totalBytes)} reclaimable"
                },
                color = palette.textMuted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (onEmpty != null) {
            Spacer(Modifier.width(8.dp))
            ClayIconButton(
                icon = Icons.Outlined.DeleteSweep,
                contentDescription = "Empty recycle bin",
                onClick = onEmpty,
                tint = palette.danger,
            )
        }
    }
}

@Composable
private fun EmptyTrashCard() {
    val palette = LocalClayPalette.current
    ClayCard(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(palette.accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = palette.accentDeep,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Recycle bin is empty",
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Deleted files wait here for 30 days so a mis-tap can be undone.",
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TrashItemCard(
    item: TrashItem,
    daysLeft: Int,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
) {
    val palette = LocalClayPalette.current
    val urgent = daysLeft <= 3
    val statusColor = if (urgent) palette.danger else palette.accentDeep
    val fraction = daysLeft.coerceIn(0, TRASH_RETENTION_DAYS).toFloat() / TRASH_RETENTION_DAYS
    val expiryLabel = when {
        daysLeft <= 0 -> "Expiring today"
        daysLeft == 1 -> "1 day left"
        else -> "$daysLeft days left"
    }
    val glyphTint = if (item.isDirectory) palette.accentDeep else palette.tertiary
    val parent = item.originalParentKey.substringAfter(':').trimStart('/').ifBlank { "/" }

    ClayCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(glyphTint.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (item.isDirectory) Icons.Outlined.Folder else Icons.AutoMirrored.Outlined.InsertDriveFile,
                    contentDescription = null,
                    tint = glyphTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.name,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${if (item.isDirectory) "Folder" else "File"} · ${formatBytes(item.size)}" +
                        " · deleted ${formatShortDate(item.deletedAt)}",
                    color = palette.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    parent,
                    color = palette.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Outlined.Schedule,
                contentDescription = null,
                tint = statusColor,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "$expiryLabel · ${formatDate(trashExpiry(item.deletedAt))}",
                color = statusColor,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.surfaceSoft),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(fraction)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(statusColor),
            )
        }

        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClayIconButton(
                icon = Icons.Outlined.Restore,
                contentDescription = "Restore ${item.name}",
                onClick = onRestore,
                tint = palette.accentDeep,
            )
            Spacer(Modifier.width(8.dp))
            ClayIconButton(
                icon = Icons.Outlined.DeleteForever,
                contentDescription = "Delete ${item.name} permanently",
                onClick = onDelete,
                tint = palette.danger,
            )
        }
    }
}

private fun trashExpiry(deletedAt: Long): Long = deletedAt + TRASH_RETENTION_DAYS * DAY_MILLIS

private fun trashDaysLeft(deletedAt: Long, now: Long): Int {
    val remaining = trashExpiry(deletedAt) - now
    if (remaining <= 0L) return 0
    return ((remaining + DAY_MILLIS - 1) / DAY_MILLIS).toInt()
}