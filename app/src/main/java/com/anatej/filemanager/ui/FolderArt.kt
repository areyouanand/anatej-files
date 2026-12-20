package com.anatej.filemanager.ui

import androidx.compose.foundation.*
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.*
import com.anatej.filemanager.core.*
import com.anatej.filemanager.ui.theme.*

private val symbols = mapOf(
    "Downloads" to Icons.Outlined.Download, "Camera" to Icons.Outlined.PhotoCamera,
    "Photos" to Icons.Outlined.Image, "Music" to Icons.Outlined.MusicNote,
    "Video" to Icons.Outlined.Movie, "Documents" to Icons.Outlined.Description,
    "System" to Icons.Outlined.Android, "Work" to Icons.Outlined.Work,
    "Star" to Icons.Outlined.Star, "Cloud" to Icons.Outlined.Cloud,
)
private val colors = listOf(Color.Unspecified, Color(0xFF3478D0), Color(0xFF8C60CF),
    Color(0xFF008477), Color(0xFFC26312), Color(0xFFCA4271), Color(0xFF526788))

private fun symbol(name: String) = when (name.lowercase()) {
    "download", "downloads" -> "Downloads"
    "dcim", "camera" -> "Camera"
    "pictures", "photos", "screenshots" -> "Photos"
    "music", "recordings", "audiobooks", "podcasts" -> "Music"
    "movies", "videos" -> "Video"
    "documents", "docs" -> "Documents"
    "android" -> "System"
    else -> ""
}

@Composable
fun FolderArt(entry: FileEntry, size: androidx.compose.ui.unit.Dp) {
    val w = LocalWorkspace.current
    val style = w?.decorations?.get(entry.location.key) ?: FolderStyle()
    val name = if (style.symbol == "Auto") symbol(entry.name) else style.symbol
    val mark = symbols[name]
    val hue = if (style.hue > 0) style.hue else (symbols.keys.indexOf(name) + 1) % colors.size
    val color = if (hue in 1..colors.lastIndex) colors[hue] else Gold
    Box(Modifier.size(size), contentAlignment = Alignment.Center) {
        when (w?.icons) {
            IconSet.Outline -> Icon(Icons.Outlined.Folder, null, Modifier.fillMaxSize(), tint = color)
            IconSet.Solid -> Icon(Icons.Outlined.FolderOpen, null, Modifier.fillMaxSize(), tint = color)
            else -> FolderMark(color, Modifier.fillMaxSize())
        }
        if (mark != null) {
            Box(Modifier.align(Alignment.BottomEnd).size(size * .52f)
                .background(SurfaceRaised, MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                Icon(mark, null, Modifier.fillMaxSize(.79f), tint = color)
            }
        }
    }
}

@Composable
fun CustomizeFolder(entry: FileEntry, w: Workspace, close: () -> Unit) {
    var style by remember(entry) { mutableStateOf(w.decorations[entry.location.key] ?: FolderStyle()) }
    ClayDialog(onDismissRequest = close, title = entry.name, confirmLabel = "Save", dismissLabel = "Cancel",
        onConfirm = { w.decorate(entry.location.key, style.copy(tag = style.tag.trim())) }) {
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            colors.forEachIndexed { index, color ->
                AtlasIconButton({ style = style.copy(hue = index) }) {
                    Box(Modifier.size(32.dp).background(if (index == 0) Gold else color, MaterialTheme.shapes.medium)
                        .semantics { contentDescription = listOf("Automatic", "Blue", "Violet", "Teal", "Orange", "Rose", "Slate")[index] }, contentAlignment = Alignment.Center) {
                        if (index == style.hue) Icon(Icons.Outlined.Check, "Selected", tint = Color.White)
                    }
                }
            }
        }
        Row(Modifier.horizontalScroll(rememberScrollState())) {
            (mapOf("Auto" to Icons.Outlined.AutoAwesome, "Plain" to Icons.Outlined.Folder) + symbols).forEach { (name, icon) ->
                AtlasIconButton({ style = style.copy(symbol = name) },
                    Modifier.background(if (style.symbol == name) Gold.copy(.16f) else Color.Transparent, MaterialTheme.shapes.medium)) {
                    Icon(icon, name, tint = if (style.symbol == name) Gold else TextMuted)
                }
            }
        }
        AnatejTextField(value = style.tag, onValueChange = { style = style.copy(tag = it.take(40)) },
            label = "Tag", singleLine = true)
    }
}
