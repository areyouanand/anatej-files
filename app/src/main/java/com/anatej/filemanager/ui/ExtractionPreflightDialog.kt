package com.anatej.filemanager.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ExtractionMode
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun ExtractionPreflightDialog(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    if (vm.extractionPreflightLoading) {
        ClayDialogSurface(
            onDismissRequest = {},
            title = "Checking archive",
            content = {
                ClayProgressBar(progress = null)
            },
        )
        return
    }
    val preflight = vm.extractionPreflight ?: return
    var deleteArchive by remember(preflight) { mutableStateOf(false) }
    val canExtract = preflight.fitsNormal || preflight.canSpaceSaving

    ClayDialog(
        onDismissRequest = vm::dismissExtractionPreflight,
        title = "Extract " + preflight.entry.name,
        confirmLabel = when {
            preflight.fitsNormal -> "Extract"
            preflight.canSpaceSaving -> "Space-saving extract"
            else -> "Close"
        },
        onConfirm = when {
            preflight.fitsNormal -> ({ vm.confirmExtraction(ExtractionMode.NORMAL, deleteArchive) })
            preflight.canSpaceSaving -> ({ vm.confirmExtraction(ExtractionMode.SPACE_SAVING, true) })
            else -> ({ vm.dismissExtractionPreflight() })
        },
        dismissLabel = if (canExtract) "Cancel" else null,
        onDismiss = vm::dismissExtractionPreflight,
        content = {
            PreflightRow("Archive size", formatBytes(preflight.archiveSize))
            PreflightRow(
                "Extracted size",
                if (preflight.extractedBytes != null) {
                    formatBytes(preflight.extractedBytes) + if (preflight.isEstimate) " (estimated)" else ""
                } else {
                    "Unknown"
                },
            )
            if (preflight.entryCount > 0) {
                PreflightRow("Entries", preflight.entryCount.toString())
            }
            PreflightRow("Free space", formatBytes(preflight.freeBytes))
            if (preflight.extractedBytes != null) {
                PreflightRow("Safety reserve", formatBytes(preflight.safetyMarginBytes))
            }
            if (preflight.isLocal) {
                PreflightRow("Destination", preflight.destination.path)
            }
            HorizontalDivider(color = palette.outline.copy(alpha = 0.45f))
            if (preflight.fitsNormal) {
                Text(
                    if (preflight.extractedBytes == null) {
                        "Size is estimated. Free space is checked during extraction."
                    } else {
                        "Enough free space."
                    },
                    color = palette.accentDeep,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { deleteArchive = !deleteArchive }
                        .padding(vertical = 4.dp),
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
                    Text(
                        "Delete archive when finished",
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            } else {
                Text(
                    "Not enough free space.",
                    color = palette.danger,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "Short by " + formatBytes(preflight.neededMoreBytes) + " after the safety reserve.",
                    color = palette.textSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
                if (preflight.canSpaceSaving) {
                    Text(
                        "Extracts in batches and removes the archive when done.",
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                } else {
                    Text(
                        "Space-saving requires an unencrypted local ZIP on the same volume.",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            if (preflight.highCompressionRatio) {
                Text(
                    "Expands over 100×. Extract only if you trust the source.",
                    color = palette.danger,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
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