package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.OperationRecord
import com.anatej.filemanager.OperationStatus
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.Mint
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun OperationsScreen(vm: FileManagerViewModel) {
    Column(Modifier.fillMaxSize().padding(top = 4.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = vm::onBrowser) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = TextSecondary)
            }
            Column(Modifier.weight(1f)) {
                Text("Operations", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
                Text("Transfers, failures and retries", color = TextMuted, style = MaterialTheme.typography.bodySmall)
            }
            if (vm.operationHistory.isNotEmpty()) {
                TextButton(onClick = vm::clearOperationHistory, enabled = vm.operation == null) {
                    Text("Clear", color = Gold)
                }
            }
        }
        if (vm.operationHistory.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.History,
                title = "No operations yet",
                message = "Copy, move, delete and backup activity will appear here.",
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp, 8.dp, 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(vm.operationHistory, key = { it.id }) { record -> OperationCard(vm, record) }
            }
        }
    }
}

@Composable
private fun OperationCard(vm: FileManagerViewModel, record: OperationRecord) {
    val tint = when (record.status) {
        OperationStatus.RUNNING -> Gold
        OperationStatus.COMPLETED -> Mint
        OperationStatus.FAILED -> Rose
        OperationStatus.CANCELLED -> TextMuted
    }
    Column(
        Modifier.fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Surface.copy(alpha = 0.7f))
            .border(1.dp, OutlineSoft.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(34.dp).clip(CircleShape).background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    when (record.status) {
                        OperationStatus.COMPLETED -> Icons.Outlined.CheckCircle
                        OperationStatus.FAILED -> Icons.Outlined.ErrorOutline
                        else -> Icons.Outlined.History
                    },
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(record.title, color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                Text(record.status.name.lowercase().replaceFirstChar { it.uppercase() }, color = tint, style = MaterialTheme.typography.labelSmall)
            }
            if ((record.status == OperationStatus.FAILED || record.status == OperationStatus.CANCELLED) && vm.canRetryOperation(record.id)) {
                TextButton(onClick = { vm.retryOperation(record.id) }) {
                    Icon(Icons.Outlined.Refresh, null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Retry", color = Gold)
                }
            }
        }
        Text(record.detail, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        if (record.status == OperationStatus.RUNNING) {
            LinearProgressIndicator(Modifier.fillMaxWidth(), color = Gold, trackColor = Surface)
        }
        record.failures.forEach { failure ->
            Text(failure, color = Rose, style = MaterialTheme.typography.bodySmall)
        }
    }
}
