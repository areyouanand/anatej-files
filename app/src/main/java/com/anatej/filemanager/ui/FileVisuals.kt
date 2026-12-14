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
import com.anatej.filemanager.ui.theme.ClayPalette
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

/**
 * Palette-aware file-kind tint. Resolves against the palette's light or dark
 * semantic tint tokens so high-contrast, AMOLED and accented themes all flow
 * through the palette.
 */
fun fileKindTint(kind: EntryKind, palette: ClayPalette): Color = when (kind) {
    EntryKind.FOLDER -> palette.accentDeep
    EntryKind.IMAGE -> palette.fileImageTint
    EntryKind.VIDEO -> palette.fileVideoTint
    EntryKind.AUDIO -> palette.fileAudioTint
    EntryKind.DOCUMENT -> palette.fileDocumentTint
    EntryKind.ARCHIVE -> palette.fileArchiveTint
    EntryKind.APK -> palette.fileApkTint
    EntryKind.TEXT -> palette.fileTextTint
    EntryKind.OTHER -> palette.fileOtherTint
}

@Composable
fun fileTintForKind(kind: EntryKind): Color = fileKindTint(kind, LocalClayPalette.current)

@Composable
fun fileTint(entry: FileEntry): Color = fileTintForKind(entry.kind)

@Composable
fun FileGlyph(
    entry: FileEntry,
    size: Dp = 40.dp,
    showThumbnail: Boolean = true,
) {
    val loader = LocalThumbnailLoader.current
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val dark = palette.background.luminance() < 0.5f
    val borderColor = if (dark) {
        palette.outline.copy(alpha = 0.75f)
    } else {
        palette.surfaceRaised.copy(alpha = 0.85f)
    }
    val shadowColor = if (dark) Color.Black else palette.textPrimary
    val shadowAmbient = shadowColor.copy(alpha = if (dark) 0.32f else 0.12f)
    val shadowSpot = shadowColor.copy(alpha = if (dark) 0.22f else 0.10f)
    val glyphShadow = spec.elevationSoft.coerceAtMost(5.dp)
    val tint = fileTint(entry)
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
    val shape = RoundedCornerShape(spec.cornerSmall)
    if (bitmap != null) {
        Image(
            bitmap = bitmap!!,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .then(if (glyphShadow > 0.dp) Modifier.shadow(glyphShadow, shape, ambientColor = shadowAmbient, spotColor = shadowSpot) else Modifier)
                .clip(shape)
                .border(1.dp, borderColor, shape),
        )
    } else {
        Box(
            modifier = Modifier
                .size(size)
                .then(if (glyphShadow > 0.dp) Modifier.shadow(glyphShadow, shape, ambientColor = shadowAmbient, spotColor = shadowSpot) else Modifier)
                .clip(shape)
                .background(tint.copy(alpha = 0.14f))
                .border(1.dp, borderColor, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = fileIcon(entry),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.56f),
            )
        }
    }
}
