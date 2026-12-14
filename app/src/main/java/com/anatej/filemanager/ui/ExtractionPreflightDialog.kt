package com.anatej.filemanager.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ExtractionMode
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun ExtractionPreflightDialog(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    if (vm.extractionPreflightLoading) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = palette.surfaceRaised,
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("Checking archive", color = palette.textPrimary) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 3.dp,
                        color = palette.accentDeep,
                    )
                    Spacer(Modifier.width(14.dp))
                    Text(
                        "Calculating extracted size and checking free space…",
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {},
        )
        return
    }
    val preflight = vm.extractionPreflight ?: return
    var deleteArchive by remember(preflight) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = vm::dismissExtractionPreflight,
        containerColor = palette.surfaceRaised,
        shape = MaterialTheme.shapes.extraLarge,
        title = {
            Text(
                "Extract " + preflight.entry.name,
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                PreflightRow("Archive size", formatBytes(preflight.archiveSize))
                PreflightRow(
                    "Extracted size",
                    if (preflight.extractedBytes != null) {
                        formatBytes(preflight.extractedBytes) + if (preflight.isEstimate) " (estimate)" else ""
                    } else {
                        "Unknown before extracting"
                    },
                )
                if (preflight.entryCount > 0) {
                    PreflightRow("Entries", preflight.entryCount.toString())
                }
                PreflightRow("Free space", formatBytes(preflight.freeBytes))
                if (preflight.extractedBytes != null) {
                    PreflightRow("Safety margin", formatBytes(preflight.safetyMarginBytes))
                }
                if (preflight.isLocal) {
                    PreflightRow("Destination", preflight.destination.path)
                }
                HorizontalDivider(color = palette.outline.copy(alpha = 0.45f))
                if (preflight.fitsNormal) {
                    Text(
                        if (preflight.extractedBytes == null) {
                            "Free space will be tracked while extracting."
                        } else {
                            "Enough free space for normal extraction."
                        },
                        color = palette.accentDeep,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { deleteArchive = !deleteArchive }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = deleteArchive,
                            onCheckedChange = { deleteArchive = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = palette.accentDeep,
                                uncheckedColor = palette.textMuted,
                                checkmarkColor = palette.onAccent,
                            ),
                        )
                        Column(Modifier.padding(start = 6.dp)) {
                            Text(
                                "Delete archive when finished",
                                color = palette.textPrimary,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                "Frees the archive space after extraction",
                                color = palette.textMuted,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                } else {
                    Text(
                        "Not enough free space for normal extraction.",
                        color = palette.danger,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Short by " + formatBytes(preflight.neededMoreBytes) + " including the safety margin.",
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    if (preflight.canSpaceSaving) {
                        Text(
                            "Space-saving mode extracts a batch, rewrites the ZIP without those files, and repeats. The archive shrinks as files unpack and is removed when finished.",
                            color = palette.textSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        Text(
                            "Space-saving mode needs an unencrypted local ZIP stored on the same volume as the destination.",
                            color = palette.textMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                if (preflight.highCompressionRatio) {
                    Text(
                        "High compression ratio: this archive expands more than 100×. Make sure you trust its source.",
                        color = palette.danger,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (preflight.isEstimate) {
                    Text(
                        "This archive format does not store its final uncompressed size, so free space is monitored during extraction.",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        confirmButton = {
            when {
                preflight.fitsNormal -> TextButton(
                    onClick = { vm.confirmExtraction(ExtractionMode.NORMAL, deleteArchive) },
                ) {
                    Text("Extract", color = palette.accentDeep, style = MaterialTheme.typography.labelLarge)
                }
                preflight.canSpaceSaving -> TextButton(
                    onClick = { vm.confirmExtraction(ExtractionMode.SPACE_SAVING, true) },
                ) {
                    Text("Space-saving extract", color = palette.accentDeep, style = MaterialTheme.typography.labelLarge)
                }
                else -> TextButton(onClick = vm::dismissExtractionPreflight) {
                    Text("Close", color = palette.textMuted, style = MaterialTheme.typography.labelLarge)
                }
            }
        },
        dismissButton = if (preflight.fitsNormal || preflight.canSpaceSaving) {
            {
                TextButton(onClick = vm::dismissExtractionPreflight) {
                    Text("Cancel", color = palette.textMuted, style = MaterialTheme.typography.labelLarge)
                }
            }
        } else {
            null
        },
    )
}

@Composable
private fun PreflightRow(label: String, value: String) {
    val palette = LocalClayPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(
            label,
            color = palette.textMuted,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(112.dp),
        )
        Text(
            value,
            color = palette.textSecondary,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
    }
}
