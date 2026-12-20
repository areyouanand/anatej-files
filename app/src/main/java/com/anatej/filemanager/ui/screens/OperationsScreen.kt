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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import com.anatej.filemanager.ui.AtlasIconButton as IconButton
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
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.OperationRecord
import com.anatej.filemanager.OperationStatus
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion

@Composable
fun OperationsScreen(vm: FileManagerViewModel) {
    var filter by remember { mutableStateOf<OperationStatus?>(null) }
    var history by remember { mutableStateOf(false) }
    if (history) com.anatej.filemanager.ui.UndoHistory(vm) { history = false }
    var confirmClear by remember { mutableStateOf(false) }
    val palette = LocalClayPalette.current
    val visible = vm.operationHistory.filter { filter == null || it.status == filter }
    val reducedMotion = LocalClayReducedMotion.current

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(top = 4.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            ClayIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", vm::navigateBack, tint = palette.textSecondary)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Operations", color = palette.textPrimary, style = MaterialTheme.typography.headlineSmall)
                Text("Transfers, failures and retries", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = { history = true }) { Icon(Icons.Outlined.History, "Undo history", tint = palette.accent) }
            if (vm.operationHistory.isNotEmpty()) {
                TextButton(onClick = { confirmClear = true }, enabled = vm.operation == null) { Text("Clear", color = palette.accentDeep) }
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            ClayChip("All", filter == null, { filter = null })
            ClayChip("Running", filter == OperationStatus.RUNNING, { filter = OperationStatus.RUNNING })
            ClayChip("Failed", filter == OperationStatus.FAILED, { filter = OperationStatus.FAILED })
            ClayChip("Done", filter == OperationStatus.COMPLETED, { filter = OperationStatus.COMPLETED })
        }
        if (visible.isEmpty()) {
            EmptyState(
                Icons.Outlined.History,
                if (vm.operationHistory.isEmpty()) "No operations yet" else "No matching operations",
                if (vm.operationHistory.isEmpty()) "Copy, move, delete and backup activity will appear here." else "Choose another filter to see earlier tasks.",
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 8.dp, 32.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item { Column { com.anatej.filemanager.ui.TransferControls(vm) } }
                items(visible, key = { it.id }) { record ->
                    Box(if (reducedMotion) Modifier else Modifier.animateItem()) {
                        OperationCard(vm, record)
                    }
                }
            }
        }
    }

    if (confirmClear) {
        ClayDialog(
            onDismissRequest = { confirmClear = false },
            title = "Clear operation history?",
            message = "This removes the history list. Files already copied, moved, or deleted are not changed.",
            confirmLabel = "Clear history",
            onConfirm = { vm.clearOperationHistory() },
            dismissLabel = "Cancel",
        )
    }
}

@Composable
private fun OperationCard(vm: FileManagerViewModel, record: OperationRecord) {
    val palette = LocalClayPalette.current
    val tint = when (record.status) {
        OperationStatus.RUNNING -> palette.accentDeep
        OperationStatus.COMPLETED -> palette.secondary
        OperationStatus.FAILED -> palette.danger
        OperationStatus.CANCELLED -> palette.textMuted
    }
    ClayCard(contentPadding = PaddingValues(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(CircleShape).background(tint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                Icon(
                    when (record.status) {
                        OperationStatus.COMPLETED -> Icons.Outlined.CheckCircle
                        OperationStatus.FAILED -> Icons.Outlined.ErrorOutline
                        else -> Icons.Outlined.History
                    },
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(record.title, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                Text(record.status.name.lowercase().replaceFirstChar { it.uppercase() }, color = tint, style = MaterialTheme.typography.labelMedium)
            }
            if ((record.status == OperationStatus.FAILED || record.status == OperationStatus.CANCELLED) && vm.canRetryOperation(record.id)) {
                TextButton(onClick = { vm.retryOperation(record.id) }) {
                    Icon(Icons.Outlined.Refresh, null, tint = palette.accentDeep, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Retry", color = palette.accentDeep)
                }
            }
        }
        Text(record.detail, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall)
        if (record.bytesTotal > 0L) {
            Text(
                formatBytes(record.bytesCopied) + " of " + formatBytes(record.bytesTotal) + " transferred",
                color = palette.textMuted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        if (record.status == OperationStatus.RUNNING) {
            ClayProgressBar(progress = null)
        }
        record.failures.forEach { failure -> Text(failure, color = palette.danger, style = MaterialTheme.typography.bodySmall) }
    }
}
