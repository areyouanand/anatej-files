package com.anatej.filemanager.ui

import androidx.compose.foundation.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Launch
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.*
import com.anatej.filemanager.core.*
import com.anatej.filemanager.ui.theme.*

@Composable
fun WorkspacePreferences(w: Workspace) {
    var expanded by remember { mutableStateOf(false) }
    AnatejCard(contentPadding = PaddingValues(12.dp)) {
        Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }.heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Tune, null, tint = Gold)
            Spacer(Modifier.width(10.dp))
            Text("Layout & motion", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Icon(if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null, tint = TextSecondary)
        }
        if (expanded) {
            Choices("Surface", Finish.entries, w.finish) { w.appearance(surface = it) }
            Choices("File icons", IconSet.entries, w.icons) { w.appearance(pack = it) }
            if (w.icons == IconSet.Custom) CustomIcons(w)
            Choices("Motion speed", listOf(.7f, 1f, 1.4f, 2f), w.speed) { w.tune(rate = it) }
            Choices("Motion intensity", listOf(0f, .5f, 1f, 1.5f), w.intensity) { w.tune(amount = it) }
            Choices("Text scale", listOf(.9f, 1f, 1.1f, 1.2f), w.textScale) { w.tune(type = it) }
            Choices("Thumbnail size (dp)", listOf(34, 42, 52, 62), w.thumbnail) { w.tune(size = it) }
            Choices("Row spacing (dp)", listOf(0, 2, 6, 10), w.gap) { w.tune(spacing = it) }
            SectionLabel("Bottom navigation", Modifier.padding(vertical = 10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                w.shortcuts.forEachIndexed { i, shortcut ->
                    var menu by remember { mutableStateOf(false) }
                    Box {
                        AtlasIconButton({ menu = true }) { Icon(shortcut.icon(), shortcut.name, tint = Gold) }
                        androidx.compose.material3.DropdownMenu(menu, { menu = false }, containerColor = SurfaceRaised) {
                            Shortcut.entries.forEach { choice ->
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(choice.name, color = TextPrimary) },
                                    leadingIcon = { Icon(choice.icon(), null, tint = Gold) },
                                    onClick = { w.assign(i, choice); menu = false },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomIcons(w: Workspace) {
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf(false) }
    var selected by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(EntryKind.FOLDER) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val target = selected
            scope.launch { error = !w.custom.replace(target, uri) }
        }
    }
    Row(Modifier.horizontalScroll(rememberScrollState())) {
        EntryKind.entries.forEach { kind ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AtlasIconButton({ selected = kind; picker.launch("image/*") }) {
                    w.custom[kind]?.let { Image(it, kind.name, Modifier.size(34.dp)) }
                        ?: Icon(Icons.Outlined.Add, "Choose " + kind.name, tint = Gold)
                }
                Text(kind.name.lowercase(), Modifier.padding(horizontal = 6.dp), color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                if (w.custom[kind] != null) AtlasIconButton({ w.custom.reset(kind) }) {
                    Icon(Icons.Outlined.Close, "Reset " + kind.name, tint = TextMuted)
                } else Spacer(Modifier.height(48.dp))
            }
        }
    }
    if (error) Text("Could not read this image", color = Rose)
}

@Composable
private fun <T> Choices(label: String, options: List<T>, value: T, change: (T) -> Unit) {
    Text(label, Modifier.padding(top = 12.dp, bottom = 5.dp), color = TextSecondary, style = MaterialTheme.typography.labelMedium)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        options.forEach { option -> ClayChip(option.toString(), value == option, { change(option) }) }
    }
}

fun Shortcut.icon(): ImageVector = when (this) {
    Shortcut.Home -> Icons.Outlined.Home
    Shortcut.Files -> Icons.Outlined.FolderOpen
    Shortcut.Search -> Icons.Outlined.Search
    Shortcut.More -> Icons.Outlined.MoreHoriz
    Shortcut.Recent -> Icons.Outlined.History
    Shortcut.Transfers -> Icons.Outlined.SwapVert
    Shortcut.Bin -> Icons.Outlined.Delete
    Shortcut.Settings -> Icons.Outlined.Settings
}

fun navigation(vm: FileManagerViewModel, more: () -> Unit): List<ClayBottomItem> =
    vm.workspace.shortcuts.map { shortcut ->
        val active = when (shortcut) {
            Shortcut.Home -> vm.screen == Screen.Home
            Shortcut.Files -> vm.screen == Screen.Browser
            Shortcut.Search -> vm.screen == Screen.Search
            else -> false
        }
        ClayBottomItem(shortcut.name, shortcut.icon(), active) {
            when (shortcut) {
                Shortcut.Home -> vm.onHome()
                Shortcut.Files -> vm.onBrowser()
                Shortcut.Search -> vm.openSearch()
                Shortcut.More -> more()
                Shortcut.Recent -> vm.openCategory("Recent files", null, recent = true)
                Shortcut.Transfers -> vm.onOperations()
                Shortcut.Bin -> vm.loadTrash()
                Shortcut.Settings -> vm.onSettings()
            }
        }
    }

@Composable
fun ClipboardStack(vm: FileManagerViewModel, close: () -> Unit) {
    ClayBottomSheet(onDismissRequest = close) {
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp)) {
            item { SectionLabel("Clipboard", Modifier.padding(vertical = 10.dp)) }
            if (vm.clips.isEmpty()) item { Text("Clipboard empty", Modifier.padding(vertical = 22.dp), color = TextMuted) }
            items(vm.clips) { clip ->
                Row(Modifier.fillMaxWidth().clickable { vm.useClip(clip); close() }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (clip.move) Icons.Outlined.ContentCut else Icons.Outlined.ContentCopy,
                        if (clip.move) "Cut" else "Copy", tint = Gold)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        Text(clip.entries.first().name + if (clip.entries.size > 1) " +${clip.entries.size - 1}" else "",
                            color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(clip.entries.first().location.key.substringAfter(':'), color = TextMuted,
                            style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    if (vm.clipboard === clip) Icon(Icons.Outlined.Check, "Active", tint = Gold)
                    AtlasIconButton({ vm.discardClip(clip) }) { Icon(Icons.Outlined.Close, "Remove", tint = TextMuted) }
                }
            }
        }
    }
}

@Composable
fun TransferControls(vm: FileManagerViewModel) {
    if (vm.transferActive) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (vm.paused) "Paused" else "Transferring", Modifier.weight(1f), color = TextPrimary)
            AtlasIconButton(vm::togglePause) {
                Icon(if (vm.paused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                    if (vm.paused) "Resume" else "Pause", tint = Gold)
            }
        }
    }
    if (vm.pendingTransfers.isNotEmpty()) {
        SectionLabel("Queued · ${vm.pendingTransfers.size}")
        vm.pendingTransfers.toList().forEach { transfer ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(transfer.title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, color = TextSecondary)
                AtlasIconButton({ vm.pendingTransfers.remove(transfer) }) {
                    Icon(Icons.Outlined.Close, "Remove from queue", tint = TextMuted)
                }
            }
        }
    }
}

@Composable
fun UndoHistory(vm: FileManagerViewModel, close: () -> Unit) {
    ClayBottomSheet(onDismissRequest = close) {
        LazyColumn(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 18.dp)) {
            item { SectionLabel("Undo history", Modifier.padding(vertical = 14.dp)) }
            if (vm.undoItems.isEmpty()) item {
                Text("No reversible changes this session", Modifier.padding(vertical = 18.dp), color = TextMuted)
            }
            items(vm.undoItems) { item ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(item.label, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(item.change?.original?.path ?: item.trash?.originalParentKey.orEmpty(),
                            style = MaterialTheme.typography.labelSmall, color = TextMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    AtlasIconButton({ vm.undo(listOf(item)); close() }, enabled = vm.operation == null) {
                        Icon(Icons.Outlined.Restore, "Undo " + item.label, tint = Gold)
                    }
                }
            }
        }
    }
}

@Composable
fun QuickLook(vm: FileManagerViewModel, entry: FileEntry, close: () -> Unit) {
    ClayBottomSheet(onDismissRequest = close) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().verticalScroll(rememberScrollState())
            .padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FileGlyph(entry)
                Text(entry.name, Modifier.weight(1f).padding(horizontal = 12.dp), color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                AtlasIconButton({ close(); if (entry.isDirectory) vm.openLocation(entry.location, vm.activePaneSecondary) else vm.openEntry(entry) }) {
                    Icon(Icons.AutoMirrored.Outlined.Launch, "Open", tint = Gold)
                }
            }
            Text(listOfNotNull(entry.displayExtension, if (entry.isDirectory) null else formatBytes(entry.size), formatShortDate(entry.lastModified)).joinToString("  /  "),
                color = TextMuted, style = MaterialTheme.typography.labelSmall)
            Box(Modifier.fillMaxWidth().height(290.dp).clip(MaterialTheme.shapes.medium).background(Surface)
                .padding(12.dp), contentAlignment = Alignment.Center) {
                when {
                    entry.isDirectory -> {
                        val entries by produceState<List<FileEntry>?>(null, entry) { value = vm.previewChildren(entry.location) }
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            if (entries.isNullOrEmpty()) Text(if (entries == null) "Loading…" else "No visible items", color = TextMuted)
                            entries?.forEach {
                                Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FileGlyph(it, 24.dp)
                                    Text(it.name, Modifier.padding(start = 10.dp), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    entry.kind == EntryKind.TEXT || entry.extension in listOf("txt", "md", "json", "csv", "xml", "log") -> {
                        val text by produceState("Loading…", entry) { value = vm.previewText(entry) ?: "Preview unavailable" }
                        Text(text, Modifier.fillMaxSize().verticalScroll(rememberScrollState()), color = TextPrimary,
                            style = MaterialTheme.typography.bodySmall)
                    }
                    else -> {
                        val picture by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, entry) {
                            value = runCatching { vm.thumbnails.load(entry, 900)?.asImageBitmap() }.getOrNull()
                        }
                        picture?.let { Image(it, entry.name, Modifier.fillMaxSize().arrive()) } ?: FileGlyph(entry, 84.dp)
                    }
                }
            }
        }
    }
}
