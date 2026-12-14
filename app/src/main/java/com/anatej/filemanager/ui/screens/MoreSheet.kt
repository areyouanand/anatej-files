package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.ui.ClayCard
import androidx.compose.ui.graphics.luminance
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

private data class MoreItem(val label: String, val icon: ImageVector, val danger: Boolean = false, val action: () -> Unit)

@Composable
fun MoreSheet(vm: FileManagerViewModel, onDismiss: () -> Unit) {
    val dark = LocalClayPalette.current.background.luminance() < 0.5f
    val items = listOf(
        MoreItem("Applications", Icons.Outlined.Android) { vm.loadApps() },
        MoreItem("Storage analyzer", Icons.Outlined.BarChart) {
            vm.analyze(Location.Local(android.os.Environment.getExternalStorageDirectory().absolutePath))
        },
        MoreItem("Operations", Icons.Outlined.History) { vm.onOperations() },
        MoreItem("Organize files", Icons.AutoMirrored.Outlined.Rule) { vm.openOrganizer() },
        MoreItem("Cleanup tools", Icons.Outlined.CleaningServices) { vm.openCleanup() },
        MoreItem("Recycle bin", Icons.Outlined.Delete) { vm.loadTrash() },
        MoreItem(
            if (dark) "Switch to light" else "Switch to dark",
            if (dark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
        ) { vm.toggleQuickTheme() },
        MoreItem("Settings", Icons.Outlined.Settings) { vm.onSettings() },
        MoreItem("About", Icons.Outlined.Info) { vm.onAbout() },
    )
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("More", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
        Text("Tools, preferences and app information", color = TextSecondary, style = MaterialTheme.typography.bodySmall)
        items.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                rowItems.forEach { item -> MoreTile(item, onDismiss, Modifier.weight(1f)) }
                if (rowItems.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        if (vm.rootAvailable) {
            MoreTile(MoreItem("Root explorer", Icons.Outlined.Terminal) { vm.openRoot() }, onDismiss)
        }
    }
}

@Composable
private fun MoreTile(item: MoreItem, onDismiss: () -> Unit, modifier: Modifier = Modifier) {
    ClayCard(
        onClick = {
            onDismiss()
            item.action()
        },
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(40.dp).clip(CircleShape).background(Gold.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(item.icon, null, tint = if (item.danger) Rose else Gold, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(11.dp))
        Text(item.label, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
    }
}
