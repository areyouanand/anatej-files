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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.ThumbnailLoader
import com.anatej.filemanager.ui.theme.Gold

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
fun fileTint(entry: FileEntry): Color = when (entry.kind) {
    EntryKind.FOLDER -> Gold
    EntryKind.IMAGE -> Color(0xFFF48FB1)
    EntryKind.VIDEO -> Color(0xFFB39DDB)
    EntryKind.AUDIO -> Color(0xFF4DD0E1)
    EntryKind.DOCUMENT -> Color(0xFFFFB74D)
    EntryKind.ARCHIVE -> Color(0xFF9575CD)
    EntryKind.APK -> Color(0xFF81C784)
    EntryKind.TEXT -> Color(0xFF64B5F6)
    EntryKind.OTHER -> Color(0xFF90A4AE)
}

@Composable
fun FileGlyph(
    entry: FileEntry,
    size: Dp = 40.dp,
    showThumbnail: Boolean = true,
) {
    val loader = LocalThumbnailLoader.current
    val density = LocalDensity.current
    val sizePx = with(density) { (size * 2).roundToPx() }
    val canThumb = showThumbnail && loader != null && when {
        entry.kind == EntryKind.IMAGE || entry.kind == EntryKind.VIDEO -> true
        entry.kind == EntryKind.APK -> true
        entry.kind == EntryKind.DOCUMENT && entry.extension == "pdf" -> true
        else -> false
    }
    val bitmap by produceState<ImageBitmap?>(null, entry.location.key, entry.lastModified, canThumb) {
        value = if (canThumb) loader?.load(entry, sizePx)?.asImageBitmap() else null
    }
    val shape = RoundedCornerShape(14.dp)
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .shadow(5.dp, shape, ambientColor = Color.Black.copy(alpha = 0.12f), spotColor = Color.Black.copy(alpha = 0.10f))
                .clip(shape)
                .border(1.dp, Color.White.copy(alpha = 0.55f), shape),
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .shadow(5.dp, shape, ambientColor = Color.Black.copy(alpha = 0.10f), spotColor = Color.Black.copy(alpha = 0.08f))
                .clip(shape)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(fileTint(entry).copy(alpha = 0.24f), fileTint(entry).copy(alpha = 0.10f)),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.55f), shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = fileIcon(entry),
                contentDescription = null,
                tint = fileTint(entry),
                modifier = Modifier.size(size * 0.56f),
            )
        }
    }
}
