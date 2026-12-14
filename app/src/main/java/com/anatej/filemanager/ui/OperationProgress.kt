package com.anatej.filemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.OperationState
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.ClayBottomSheet
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun OperationProgressContent(operation: OperationState) {
    val palette = LocalClayPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (operation.bytesTotal > 0L) {
            Text(
                "Overall · " + formatBytes(operation.bytesCopied) + " of " + formatBytes(operation.bytesTotal) +
                    " (" + ((operation.bytesCopied * 100L) / operation.bytesTotal) + "%)",
                color = palette.textSecondary,
                style = MaterialTheme.typography.labelMedium,
            )
            ClayProgressBar(
                progress = (operation.bytesCopied.toFloat() / operation.bytesTotal).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            ClayProgressBar(progress = operation.progress, modifier = Modifier.fillMaxWidth())
        }
        Text(
            operation.detail,
            color = palette.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (operation.fileBytesTotal > 0L) {
            Text(
                "Current file · " + formatBytes(operation.fileBytesCopied) + " of " + formatBytes(operation.fileBytesTotal) +
                    " (" + ((operation.fileBytesCopied * 100L) / operation.fileBytesTotal) + "%)",
                color = palette.textSecondary,
                style = MaterialTheme.typography.labelMedium,
            )
            ClayProgressBar(
                progress = (operation.fileBytesCopied.toFloat() / operation.fileBytesTotal).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth(),
                color = palette.secondary,
            )
        }
        if (operation.bytesPerSecond > 0L || operation.etaSeconds != null) {
            val rate = if (operation.bytesPerSecond > 0L) formatBytes(operation.bytesPerSecond) + "/s" else "Calculating…"
            val remaining = operation.etaSeconds?.let(::formatEta) ?: "Calculating…"
            Text("$rate · $remaining remaining", color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
        }
        if (operation.total > 0) {
            Text(operation.current.toString() + " of " + operation.total + " items", color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun TaskTrayPill(operation: OperationState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val palette = com.anatej.filemanager.ui.theme.LocalClayPalette.current
    ClayCard(onClick = onClick, modifier = modifier, contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(MaterialTheme.shapes.large).background(palette.accent.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
                Text(if (operation.progress != null) ((operation.progress * 100).toInt()).toString() + "%" else "…", color = palette.accent, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(operation.title, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(operation.detail, color = palette.textMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (operation.bytesPerSecond > 0L) {
                Text(formatBytes(operation.bytesPerSecond) + "/s", color = palette.textSecondary, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun TaskTraySheet(operation: OperationState, onCancel: () -> Unit, onDismiss: () -> Unit) {
    val palette = LocalClayPalette.current
    ClayBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    operation.title,
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, "Close task details", tint = palette.textMuted)
                }
            }
            OperationProgressContent(operation)
            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onCancel, enabled = operation.cancellable) {
                    Text("Cancel", color = palette.accentDeep)
                }
            }
        }
    }
}

private fun formatEta(seconds: Long): String {
    if (seconds < 60L) return seconds.toString() + "s"
    val minutes = seconds / 60L
    val remaining = seconds % 60L
    return if (minutes < 60L) minutes.toString() + "m " + remaining.toString() + "s"
    else (minutes / 60L).toString() + "h " + (minutes % 60L).toString() + "m"
}
