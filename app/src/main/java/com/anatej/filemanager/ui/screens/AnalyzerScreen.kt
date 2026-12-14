package com.anatej.filemanager.ui.screens

import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.AnalyzerReport
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.FolderUsage
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.core.parentPath
import com.anatej.filemanager.ui.ClayButton
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.ThinDivider
import com.anatej.filemanager.ui.fileIcon
import com.anatej.filemanager.ui.fileTint
import com.anatej.filemanager.ui.theme.LocalClayPalette
import kotlin.math.roundToInt

@Composable
fun AnalyzerScreen(vm: FileManagerViewModel) {
    val report = vm.analyzer
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        AnalyzerHeader(
            subtitle = report?.rootPath ?: "Scan a folder to find what fills your device",
            onBack = vm::navigateBack,
            onRescan = vm::analyzeCurrentFolder,
        )

        when {
            vm.analyzerRunning -> AnalyzingCard()
            report == null -> AnalyzerIntroCard(
                onAnalyzeStorage = {
                    vm.analyze(Location.Local(Environment.getExternalStorageDirectory().absolutePath))
                },
            )
            else -> AnalyzerContent(
                report = report,
                onDrillDown = { folder -> vm.analyze(Location.Local(folder.path)) },
                onReveal = { entry -> vm.openLocation(containingFolder(entry)) },
            )
        }
    }
}

@Composable
private fun AnalyzerHeader(
    subtitle: String,
    onBack: () -> Unit,
    onRescan: () -> Unit,
) {
    val palette = LocalClayPalette.current
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ClayIconButton(
            icon = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Back",
            onClick = onBack,
            tint = palette.textSecondary,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                "Storage analyzer",
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                subtitle,
                color = palette.textMuted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        ClayIconButton(
            icon = Icons.Outlined.Refresh,
            contentDescription = "Rescan this folder",
            onClick = onRescan,
        )
    }
}

@Composable
private fun AnalyzingCard() {
    val palette = LocalClayPalette.current
    ClayCard(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        Text("Scanning folder…", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.size(10.dp))
        ClayProgressBar(progress = null, height = 10.dp)
        Spacer(Modifier.size(8.dp))
        Text(
            "Large folders can take a few seconds.",
            color = palette.textMuted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun AnalyzerIntroCard(onAnalyzeStorage: () -> Unit) {
    val palette = LocalClayPalette.current
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(64.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(palette.accent.copy(alpha = 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.BarChart,
                    contentDescription = null,
                    tint = palette.accentDeep,
                    modifier = Modifier.size(30.dp),
                )
            }
            Spacer(Modifier.size(14.dp))
            Text(
                "See where the space goes",
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.size(6.dp))
            Text(
                "Scan internal storage or the folder you are browsing to find the largest folders and files.",
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.size(18.dp))
            ClayButton(
                text = "Analyze internal storage",
                onClick = onAnalyzeStorage,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AnalyzerContent(
    report: AnalyzerReport,
    onDrillDown: (FolderUsage) -> Unit,
    onReveal: (FileEntry) -> Unit,
) {
    val palette = LocalClayPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ClayCard(Modifier.fillMaxWidth()) {
                SectionLabel("Total size")
                Spacer(Modifier.size(4.dp))
                Text(
                    formatBytes(report.totalBytes),
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.size(2.dp))
                Text(
                    "${report.fileCount} files · ${report.folderCount} folders",
                    color = palette.textSecondary,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.size(10.dp))
                Text(
                    report.rootPath,
                    color = palette.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        if (report.byKind.isNotEmpty()) {
            item {
                ClayCard(contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)) {
                    SectionLabel("By type")
                    Spacer(Modifier.size(6.dp))
                    report.byKind.forEach { (kind, bytes) ->
                        CategoryBar(kind, bytes, report.totalBytes)
                    }
                }
            }
        }

        if (report.topFolders.isNotEmpty()) {
            item {
                ClayCard(contentPadding = PaddingValues(vertical = 10.dp)) {
                    Row(
                        Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SectionLabel("Largest folders", Modifier.weight(1f))
                        Text(
                            "Tap to analyze",
                            color = palette.textMuted,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                    report.topFolders.take(12).forEachIndexed { index, folder ->
                        if (index > 0) {
                            ThinDivider(Modifier.padding(horizontal = 18.dp))
                        }
                        FolderRow(folder, report.totalBytes) { onDrillDown(folder) }
                    }
                }
            }
        }

        item {
            ClayCard(contentPadding = PaddingValues(vertical = 10.dp)) {
                Row(
                    Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel("Largest files", Modifier.weight(1f))
                    Text(
                        "Tap to show folder",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
                if (report.topFiles.isEmpty()) {
                    Text(
                        "No individual files were found in this folder.",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    )
                }
                report.topFiles.take(30).forEachIndexed { index, entry ->
                    if (index > 0) {
                        ThinDivider(Modifier.padding(horizontal = 18.dp))
                    }
                    FileRow(entry) { onReveal(entry) }
                }
            }
        }
    }
}

@Composable
private fun CategoryBar(kind: EntryKind, bytes: Long, total: Long) {
    val palette = LocalClayPalette.current
    val tint = kindTint(kind)
    val fraction = if (total <= 0L) 0f else (bytes.toFloat() / total).coerceIn(0f, 1f)
    Column(Modifier.padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    fileIcon(kindSample(kind)),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(17.dp),
                )
            }
            Spacer(Modifier.width(9.dp))
            Text(
                kindLabel(kind),
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                formatBytes(bytes),
                color = palette.textPrimary,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Spacer(Modifier.size(6.dp))
        ClayProgressBar(progress = fraction, height = 8.dp, color = tint)
    }
}

@Composable
private fun FolderRow(folder: FolderUsage, total: Long, onDrillDown: () -> Unit) {
    val palette = LocalClayPalette.current
    val tint = kindTint(EntryKind.FOLDER)
    val fraction = if (total <= 0L) 0f else (folder.bytes.toFloat() / total).coerceIn(0f, 1f)
    val percent = (fraction * 100).roundToInt()
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(
                role = Role.Button,
                onClickLabel = "Analyze ${folder.name}",
                onClick = onDrillDown,
            )
            .padding(horizontal = 18.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(MaterialTheme.shapes.small)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                fileIcon(kindSample(EntryKind.FOLDER)),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                folder.name,
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.size(4.dp))
            ClayProgressBar(progress = fraction, height = 6.dp, color = tint)
            Spacer(Modifier.size(3.dp))
            Text(
                "$percent% of this folder",
                color = palette.textMuted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            formatBytes(folder.bytes),
            color = palette.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
        Spacer(Modifier.width(2.dp))
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun FileRow(entry: FileEntry, onReveal: () -> Unit) {
    val palette = LocalClayPalette.current
    val tint = fileTint(entry)
    val containing = entry.location.key
        .substringAfter(':')
        .substringBeforeLast('/')
        .trimStart('/')
        .ifBlank { "/" }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .clip(MaterialTheme.shapes.small)
            .clickable(
                role = Role.Button,
                onClickLabel = "Show folder containing ${entry.name}",
                onClick = onReveal,
            )
            .padding(horizontal = 18.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(MaterialTheme.shapes.small)
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                fileIcon(entry),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                containing,
                color = palette.textMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            formatBytes(entry.size),
            color = palette.textPrimary,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
        Spacer(Modifier.width(2.dp))
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = palette.textMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun containingFolder(entry: FileEntry): Location = when (val location = entry.location) {
    is Location.Local -> Location.Local(parentPath(location.path))
    is Location.Root -> Location.Root(parentPath(location.path))
    is Location.Saf -> Location.Saf(
        treeUri = location.treeUri,
        name = location.name,
        relativePath = parentPath(location.relativePath).trim('/'),
    )
    is Location.Remote -> Location.Remote(location.profileId, parentPath(location.path))
}

/**
 * [fileTint] takes a [FileEntry]. Category rows only know the kind, so build a
 * lightweight sample instead of duplicating the kind palette here.
 */
private fun kindSample(kind: EntryKind): FileEntry = FileEntry(
    name = kind.name,
    location = Location.Local("/"),
    isDirectory = kind == EntryKind.FOLDER,
    kind = kind,
)

@Composable
private fun kindTint(kind: EntryKind): Color = fileTint(kindSample(kind))

private fun kindLabel(kind: EntryKind): String = when (kind) {
    EntryKind.IMAGE -> "Images"
    EntryKind.VIDEO -> "Videos"
    EntryKind.AUDIO -> "Audio"
    EntryKind.DOCUMENT -> "Documents"
    EntryKind.ARCHIVE -> "Archives"
    EntryKind.APK -> "Applications"
    EntryKind.TEXT -> "Text and code"
    EntryKind.FOLDER -> "Folders"
    EntryKind.OTHER -> "Other"
}