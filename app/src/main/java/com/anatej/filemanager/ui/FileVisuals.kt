package com.anatej.filemanager.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Android
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.ThumbnailLoader
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClaySpec

val LocalThumbnailLoader = staticCompositionLocalOf<ThumbnailLoader?> { null }

fun fileIcon(entry: FileEntry): ImageVector = when (entry.kind) {
    EntryKind.FOLDER -> Icons.Outlined.Folder
    EntryKind.IMAGE -> Icons.Outlined.Image
    EntryKind.VIDEO -> Icons.Outlined.Movie
    EntryKind.AUDIO -> Icons.Outlined.MusicNote
    EntryKind.DOCUMENT -> Icons.Outlined.Description
    EntryKind.ARCHIVE -> Icons.Outlined.Archive
    EntryKind.APK -> Icons.Outlined.Android
    EntryKind.TEXT -> Icons.Outlined.Code
    EntryKind.OTHER -> Icons.AutoMirrored.Outlined.InsertDriveFile
}

@Composable
fun fileTintForKind(kind: EntryKind): Color {
    val palette = LocalClayPalette.current
    val dark = palette.background.luminance() < 0.5f
    return if (dark) {
        when (kind) {
            EntryKind.FOLDER -> palette.accentDeep
            EntryKind.IMAGE -> Color(0xFFF48FB1)
            EntryKind.VIDEO -> Color(0xFFB39DDB)
            EntryKind.AUDIO -> Color(0xFF4DD0E1)
            EntryKind.DOCUMENT -> Color(0xFFFFB74D)
            EntryKind.ARCHIVE -> Color(0xFFA995F0)
            EntryKind.APK -> Color(0xFF81C784)
            EntryKind.TEXT -> Color(0xFF90CAF9)
            EntryKind.OTHER -> Color(0xFFB0BEC5)
        }
    } else {
        when (kind) {
            EntryKind.FOLDER -> palette.accentDeep
            EntryKind.IMAGE -> Color(0xFFC2185B)
            EntryKind.VIDEO -> Color(0xFF6A4CC4)
            EntryKind.AUDIO -> Color(0xFF007A8A)
            EntryKind.DOCUMENT -> Color(0xFFB26A00)
            EntryKind.ARCHIVE -> Color(0xFF6B46C1)
            EntryKind.APK -> Color(0xFF2E7D32)
            EntryKind.TEXT -> Color(0xFF1565C0)
            EntryKind.OTHER -> Color(0xFF546E7A)
        }
    }
}

@Composable
fun fileTint(entry: FileEntry): Color = fileTintForKind(entry.kind)

@Composable
fun FileGlyph(
    entry: FileEntry,
    size: Dp = 40.dp,
    showThumbnail: Boolean = true,
) {
    val workspace = com.anatej.filemanager.LocalWorkspace.current
    val custom = workspace?.takeIf { it.icons == com.anatej.filemanager.IconSet.Custom }?.custom?.get(entry.kind)
    if (entry.kind == EntryKind.FOLDER) {
        if (custom != null && workspace.decorations[entry.location.key] == null) {
            Image(custom, null, Modifier.size(size))
            return
        }
        FolderArt(entry, size)
        return
    }
    val pack = workspace?.icons
    val loader = LocalThumbnailLoader.current
    val palette = LocalClayPalette.current
    val dark = palette.background.luminance() < 0.5f
    val borderColor = if (dark) palette.outline.copy(alpha = 0.75f) else Color.White.copy(alpha = 0.55f)
    val specShadow = LocalClaySpec.current.shadow
    val shadowAmbient = Color.Black.copy(alpha = if (dark) 0.32f else 0.12f)
    val shadowSpot = Color.Black.copy(alpha = if (dark) 0.22f else 0.10f)
    val glyphShadow = (specShadow * 0.45f).coerceAtMost(5.dp)
    val density = LocalDensity.current
    val sizePx = with(density) { (size * 2).roundToPx() }
    val canThumb = showThumbnail && loader != null && when {
        entry.kind == EntryKind.IMAGE || entry.kind == EntryKind.VIDEO -> true
        entry.kind == EntryKind.APK -> true
        entry.kind == EntryKind.DOCUMENT && entry.extension == "pdf" -> true
        else -> false
    }
    val bitmap by produceState<ImageBitmap?>(null, entry.location.key, entry.lastModified, canThumb, sizePx) {
        value = if (canThumb) loader.load(entry, sizePx)?.asImageBitmap() else null
    }
    val shape = RoundedCornerShape(8.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.arrive(key = bitmap)
                .size(size)
                .then(if (glyphShadow > 0.dp) Modifier.shadow(glyphShadow, shape, ambientColor = shadowAmbient, spotColor = shadowSpot) else Modifier)
                .clip(shape)
                .border(1.dp, borderColor, shape),
        )
    } else if (custom != null) {
        Image(custom, null, Modifier.size(size))
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .then(if (glyphShadow > 0.dp) Modifier.shadow(glyphShadow, shape, ambientColor = shadowAmbient, spotColor = shadowSpot) else Modifier)
                .clip(shape)
                .background(when (pack) {
                    com.anatej.filemanager.IconSet.Solid -> fileTint(entry)
                    com.anatej.filemanager.IconSet.Outline -> Color.Transparent
                    else -> fileTint(entry).copy(.12f)
                })
                .border(1.dp, fileTint(entry).copy(.22f), shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = fileIcon(entry),
                contentDescription = null,
                tint = if (pack == com.anatej.filemanager.IconSet.Solid) { if (dark) Ink else Color.White } else fileTint(entry),
                modifier = Modifier.size(size * 0.56f),
            )
        }
    }
}
