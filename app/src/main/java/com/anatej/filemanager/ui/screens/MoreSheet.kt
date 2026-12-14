package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.theme.LocalClayPalette

private data class MoreItem(val label: String, val icon: ImageVector, val action: () -> Unit)

@Composable
fun MoreSheet(vm: FileManagerViewModel, onDismiss: () -> Unit) {
    val palette = LocalClayPalette.current
    val dark = palette.background.luminance() < 0.5f
    val tools = listOf(
        MoreItem("Applications", Icons.Outlined.Android) { vm.loadApps() },
        MoreItem("Operations", Icons.Outlined.History) { vm.onOperations() },
        MoreItem("Recycle bin", Icons.Outlined.Delete) { vm.loadTrash() },
    )
    val preferences = listOf(
        MoreItem(
            if (dark) "Switch to light" else "Switch to dark",
            if (dark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
        ) { vm.toggleQuickTheme() },
        MoreItem("Settings", Icons.Outlined.Settings) { vm.onSettings() },
        MoreItem("About", Icons.Outlined.Info) { vm.onAbout() },
    )
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("More", color = palette.textPrimary, style = MaterialTheme.typography.headlineSmall)
        SectionLabel("Tools")
        MoreGrid(tools, onDismiss)
        SectionLabel("Preferences")
        MoreGrid(preferences, onDismiss)
    }
}

@Composable
private fun MoreGrid(items: List<MoreItem>, onDismiss: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { item -> MoreTile(item, onDismiss, Modifier.weight(1f)) }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MoreTile(item: MoreItem, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    val palette = LocalClayPalette.current
    ClayCard(
        onClick = {
            onDismiss()
            item.action()
        },
        modifier = modifier.fillMaxWidth().heightIn(min = 92.dp),
        contentPadding = PaddingValues(12.dp),
    ) {
        Icon(item.icon, contentDescription = null, tint = palette.accentDeep, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(8.dp))
        Text(
            item.label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
