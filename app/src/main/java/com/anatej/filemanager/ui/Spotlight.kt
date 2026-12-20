package com.anatej.filemanager.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.*
import com.anatej.filemanager.core.*
import com.anatej.filemanager.ui.theme.*

private data class Match(val label: String, val icon: ImageVector, val action: () -> Unit)

@Composable
fun Spotlight(vm: FileManagerViewModel, query: String) {
    LaunchedEffect(Unit) { vm.indexApps() }
    val needle = query.trim().removePrefix("#")
    val matches = buildList {
        fun offer(label: String, icon: ImageVector, action: () -> Unit) {
            if (label.contains(needle, true)) add(Match(label, icon, action))
        }
        vm.workspace.decorations.forEach { (key, style) ->
            val location = Location.fromKey(key)
            if (style.tag.isNotBlank() && location != null) {
                offer("#${style.tag} · ${vm.locationTitle(location)}", Icons.AutoMirrored.Outlined.Label) { vm.openLocation(location) }
            }
        }
        vm.bookmarks.forEach { place ->
            offer(place.label, Icons.Outlined.BookmarkBorder) { vm.openBookmark(place.key) }
        }
        vm.recentKeys.mapNotNull(Location::fromKey).forEach { location ->
            offer(vm.locationTitle(location), Icons.Outlined.History) { vm.openLocation(location) }
        }
        offer("Settings", Icons.Outlined.Settings, vm::onSettings)
        offer("Operations", Icons.Outlined.SwapVert, vm::onOperations)
        offer("Recycle bin", Icons.Outlined.Delete, vm::loadTrash)
        offer("Applications", Icons.Outlined.Apps, vm::loadApps)
        offer("Cleanup", Icons.Outlined.CleaningServices) { vm.openCleanup() }
        if (needle.isNotEmpty()) vm.apps.filterNot { it.system }.forEach { app ->
            offer(app.label, Icons.Outlined.Android) { vm.launchApp(app) }
        }
    }
    val scroll = rememberScrollState()
    LaunchedEffect(query) { scroll.scrollTo(0) }
    Row(Modifier.fillMaxWidth().height(52.dp).horizontalScroll(scroll).padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        matches.take(16).forEach { match ->
            Row(Modifier.clip(MaterialTheme.shapes.medium).background(SurfaceRaised)
                .clickable(onClick = match.action).height(48.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(match.icon, null, Modifier.size(18.dp), tint = Gold)
                Text(match.label, Modifier.widthIn(max = 175.dp).padding(start = 7.dp), color = TextPrimary,
                    style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        if (matches.isEmpty()) Text("Files only", color = TextMuted, style = MaterialTheme.typography.labelSmall)
    }
}
