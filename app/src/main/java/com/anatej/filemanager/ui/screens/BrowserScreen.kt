@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.PaneState
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.SortMode
import com.anatej.filemanager.core.SortSpec
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.core.remoteName
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.AnatejConfirmDialog
import com.anatej.filemanager.ui.AnatejInputDialog
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.theme.AnatejBorderWidth
import com.anatej.filemanager.ui.theme.CornerStyle
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.HomeLayoutStyle
import com.anatej.filemanager.ui.theme.Ink
import com.anatej.filemanager.ui.theme.LocalAnatejPalette
import com.anatej.filemanager.ui.theme.LocalAnatejSpec
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import kotlinx.coroutines.launch

private class FileHandlers(
    val open: (FileEntry) -> Unit,
    val openWith: (FileEntry) -> Unit,
    val share: (FileEntry) -> Unit,
    val rename: (FileEntry) -> Unit,
    val copy: (FileEntry) -> Unit,
    val cut: (FileEntry) -> Unit,
    val delete: (FileEntry, Boolean) -> Unit,
    val compress: (FileEntry) -> Unit,
    val extract: (FileEntry) -> Unit,
    val properties: (FileEntry) -> Unit,
    val copyPath: (FileEntry) -> Unit,
    val checksum: (FileEntry) -> Unit,
    val encrypt: (FileEntry) -> Unit,
    val decrypt: (FileEntry) -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun BrowserScreen(vm: FileManagerViewModel, onOpenDrawer: () -> Unit) {
    val host = LocalHostActions.current
    val scope = rememberCoroutineScope()
    val pane = vm.primary
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSheet by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var showNewFolder by remember { mutableStateOf(false) }
    var showNewFile by remember { mutableStateOf(false) }
    var showBatchRename by remember { mutableStateOf(false) }
    var renameEntry by remember { mutableStateOf<FileEntry?>(null) }
    var deleteTarget by remember { mutableStateOf<Pair<List<FileEntry>, Boolean>?>(null) }
    var extractTarget by remember { mutableStateOf<FileEntry?>(null) }
    var passwordTarget by remember { mutableStateOf<FileEntry?>(null) }
    var encryptTarget by remember { mutableStateOf<FileEntry?>(null) }
    var decryptTarget by remember { mutableStateOf<FileEntry?>(null) }
    var selectionMenu by remember { mutableStateOf(false) }

    val handlers = remember(vm) {
        FileHandlers(
            open = vm::openEntry,
            openWith = vm::openWith,
            share = { vm.share(listOf(it)) },
            rename = { renameEntry = it },
            copy = { entry -> vm.toggleSelection(entry); vm.copySelection() },
            cut = { entry -> vm.toggleSelection(entry); vm.cutSelection() },
            delete = { entry, forever -> deleteTarget = listOf(entry) to forever },
            compress = { vm.compress(listOf(it)) },
            extract = { entry -> extractTarget = entry },
            properties = vm::inspect,
            copyPath = { vm.showMessage(it.location.key.substringAfter(':').trimStart('/')) },
            checksum = vm::computeChecksum,
            encrypt = { encryptTarget = it },
            decrypt = { decryptTarget = it },
        )
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        if (pane.selection.isNotEmpty()) {
            SelectionTopBar(
                count = pane.selection.size,
                onClose = { vm.clearSelection() },
                onSelectAll = { vm.selectAll() },
                onCopy = { vm.copySelection() },
                onCut = { vm.cutSelection() },
                onDelete = {
                    deleteTarget = pane.selectedEntries to false
                },
                onMore = { selectionMenu = true },
            )
            SelectionActionsMenu(
                expanded = selectionMenu,
                onDismiss = { selectionMenu = false },
                onCompress = {
                    vm.compress(pane.selectedEntries)
                    selectionMenu = false
                },
                onBatchRename = {
                    showBatchRename = true
                    selectionMenu = false
                },
                onInspect = {
                    pane.selectedEntries.firstOrNull()?.let(vm::inspect)
                    selectionMenu = false
                },
                onShare = {
                    vm.share(pane.selectedEntries)
                    selectionMenu = false
                },
            )
        } else {
            BrowserTopBar(
                title = pane.location?.let { locationTitle(it) } ?: "Files",
                subtitle = pane.location?.let(::locationSubtitle) ?: "",
                onMenu = onOpenDrawer,
                onBack = {
                    if (!vm.goBack()) vm.navigateUp()
                },
                onSearch = vm::openSearch,
                onSort = { showSort = true },
                onMore = { showOverflow = true },
                onBookmark = vm::addCurrentBookmark,
            )
            BrowserOverflowMenu(
                expanded = showOverflow,
                onDismiss = { showOverflow = false },
                onNewFolder = { showNewFolder = true; showOverflow = false },
                onNewFile = { showNewFile = true; showOverflow = false },
                onSelectAll = { vm.selectAll(); showOverflow = false },
                onBookmark = { vm.addCurrentBookmark(); showOverflow = false },
                onCloud = { host.pickCloudFolder(); showOverflow = false },
                onAnalyze = { vm.primary.location?.let(vm::analyze); showOverflow = false },
                onDual = { vm.updateDualPane(!vm.dualPane); showOverflow = false },
                onHidden = { vm.updateShowHidden(!vm.showHidden); showOverflow = false },
                onGrid = { vm.updateGridMode(!vm.gridMode); showOverflow = false },
                onSettings = { vm.onSettings(); showOverflow = false },
                dual = vm.dualPane,
                hidden = vm.showHidden,
                grid = vm.gridMode,
            )
            SortMenu(
                expanded = showSort,
                onDismiss = { showSort = false },
                sort = vm.sortSpec,
                onSort = vm::setSort,
            )
        }

        TabStrip(
            tabs = vm.tabs,
            active = vm.activeTab,
            onSelect = vm::selectTab,
            onClose = vm::closeTab,
            onAdd = vm::addTab,
        )
        BreadcrumbBar(
            crumbs = pane.location?.let(vm::pathTo) ?: emptyList(),
            onOpen = vm::navigateBreadcrumb,
            onRefresh = { vm.refreshPane() },
        )
        if (vm.clipboard != null) {
            ClipboardBar(
                count = vm.clipboard!!.entries.size,
                move = vm.clipboard!!.move,
                onPaste = { vm.paste() },
                onClear = vm::clearClipboard,
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (vm.dualPane) {
                Row(Modifier.fillMaxSize()) {
                    PaneView(
                        vm = vm,
                        secondary = false,
                        handlers = handlers,
                        showHeader = true,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(OutlineSoft.copy(alpha = 0.7f)),
                    )
                    PaneView(
                        vm = vm,
                        secondary = true,
                        handlers = handlers,
                        showHeader = true,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                PaneView(
                    vm = vm,
                    secondary = false,
                    handlers = handlers,
                    showHeader = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            FloatingActionButton(
                onClick = { showSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp),
                shape = MaterialTheme.shapes.large,
                containerColor = Gold,
                contentColor = LocalAnatejPalette.current.onAccent,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Add")
            }
        }
    }

    if (showSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSheet = false },
            sheetState = sheetState,
            containerColor = Surface,
            contentColor = TextPrimary,
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            NewSheet(
                hasClipboard = vm.clipboard != null,
                onNewFolder = { showSheet = false; showNewFolder = true },
                onNewFile = { showSheet = false; showNewFile = true },
                onPaste = { showSheet = false; vm.paste() },
                onBookmark = { showSheet = false; vm.addCurrentBookmark() },
                onCloud = { showSheet = false; host.pickCloudFolder() },
                onAnalyze = {
                    showSheet = false
                    vm.primary.location?.let(vm::analyze)
                },
                onSelectAll = { showSheet = false; vm.selectAll() },
            )
        }
    }

    if (showNewFolder) {
        AnatejInputDialog(
            title = "New folder",
            label = "Folder name",
            onConfirm = vm::createFolder,
            onDismiss = { showNewFolder = false },
        )
    }
    if (showNewFile) {
        AnatejInputDialog(
            title = "New file",
            label = "File name",
            placeholder = "notes.txt",
            onConfirm = vm::createFile,
            onDismiss = { showNewFile = false },
        )
    }
    renameEntry?.let { entry ->
        AnatejInputDialog(
            title = "Rename",
            label = "New name",
            initial = entry.name,
            onConfirm = { vm.rename(entry, it) },
            onDismiss = { renameEntry = null },
        )
    }
    if (showBatchRename) {
        AnatejInputDialog(
            title = "Batch rename",
            label = "Pattern",
            initial = "{name}",
            placeholder = "{name} — use {name}, {ext}, {n}",
            onConfirm = { pattern -> vm.batchRename(pane.selectedEntries, pattern) },
            onDismiss = { showBatchRename = false },
        )
    }
    deleteTarget?.let { (entries, forever) ->
        val message = if (forever) {
            "Permanently delete ${entries.size} item(s)? This cannot be undone."
        } else if (vm.recycleBin()) {
            "Move ${entries.size} item(s) to the recycle bin?"
        } else {
            "Delete ${entries.size} item(s)? The recycle bin is off."
        }
        AnatejConfirmDialog(
            title = if (forever) "Delete permanently" else "Delete",
            message = message,
            confirmLabel = if (forever) "Delete forever" else "Delete",
            destructive = true,
            onConfirm = { vm.delete(entries, perpetuallySafe(forever), secondaryPane = false) },
            onDismiss = { deleteTarget = null },
        )
    }
    extractTarget?.let { entry ->
        AnatejConfirmDialog(
            title = "Extract archive",
            message = "Extract ${entry.name} into a new folder here?",
            confirmLabel = "Extract",
            onConfirm = { vm.extract(entry) },
            onDismiss = { extractTarget = null },
        )
    }
    passwordTarget?.let { entry ->
        AnatejInputDialog(
            title = "Archive password",
            label = "Password",
            password = true,
            onConfirm = { vm.extract(entry, it) },
            onDismiss = { passwordTarget = null },
        )
    }
    encryptTarget?.let { entry ->
        AnatejInputDialog(
            title = "Encrypt ${entry.name}",
            label = "Password",
            placeholder = "At least 6 characters",
            confirmLabel = "Encrypt",
            password = true,
            onConfirm = { vm.encryptEntry(entry, it) },
            onDismiss = { encryptTarget = null },
        )
    }
    decryptTarget?.let { entry ->
        AnatejInputDialog(
            title = "Decrypt ${entry.name}",
            label = "Password",
            confirmLabel = "Decrypt",
            password = true,
            onConfirm = { vm.decryptEntry(entry, it) },
            onDismiss = { decryptTarget = null },
        )
    }
    vm.checksumInfo?.let { info ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = vm::dismissChecksum,
            containerColor = SurfaceRaised,
            shape = MaterialTheme.shapes.large,
            title = { Text("SHA-256", color = TextPrimary) },
            text = {
                Column {
                    Text(info.entry.name, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.foundation.text.selection.SelectionContainer {
                        Text(
                            info.hash,
                            color = Gold,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        )
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = vm::dismissChecksum) {
                    Text("Close", color = Gold)
                }
            },
        )
    }
}

private fun perpetuallySafe(requested: Boolean): Boolean = requested

@Composable
private fun BrowserTopBar(
    title: String,
    subtitle: String,
    onMenu: () -> Unit,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onSort: () -> Unit,
    onMore: () -> Unit,
    onBookmark: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMenu) {
            Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = TextSecondary)
        }
        IconButton(onClick = onBack) {
            Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = TextSecondary)
        }
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = TextPrimary,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        IconButton(onClick = onBookmark) {
            Icon(Icons.Outlined.StarBorder, contentDescription = "Bookmark", tint = TextSecondary)
        }
        IconButton(onClick = onSearch) {
            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = TextSecondary)
        }
        IconButton(onClick = onSort) {
            Icon(Icons.Outlined.Sort, contentDescription = "Sort", tint = TextSecondary)
        }
        IconButton(onClick = onMore) {
            Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = TextSecondary)
        }
    }
}

@Composable
private fun SelectionTopBar(
    count: Int,
    onClose: () -> Unit,
    onSelectAll: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onDelete: () -> Unit,
    onMore: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceRaised.copy(alpha = 0.8f))
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) {
            Icon(Icons.Outlined.Close, contentDescription = "Clear selection", tint = TextPrimary)
        }
        Text(
            "$count selected",
            color = TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onSelectAll) {
            Icon(Icons.Outlined.SelectAll, contentDescription = "Select all", tint = Gold)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = TextSecondary)
        }
        IconButton(onClick = onCut) {
            Icon(Icons.Outlined.ContentCut, contentDescription = "Cut", tint = TextSecondary)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Rose)
        }
        IconButton(onClick = onMore) {
            Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = TextSecondary)
        }
    }
}

@Composable
private fun SelectionActionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onCompress: () -> Unit,
    onBatchRename: () -> Unit,
    onInspect: () -> Unit,
    onShare: () -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.medium,
    ) {
        DropdownMenuItem(
            text = { Text("Compress to ZIP", color = TextPrimary) },
            leadingIcon = { Icon(Icons.Outlined.Archive, null, tint = Gold) },
            onClick = onCompress,
        )
        DropdownMenuItem(
            text = { Text("Batch rename", color = TextPrimary) },
            leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, null, tint = Gold) },
            onClick = onBatchRename,
        )
        DropdownMenuItem(
            text = { Text("Share", color = TextPrimary) },
            leadingIcon = { Icon(Icons.Outlined.Share, null, tint = Gold) },
            onClick = onShare,
        )
        DropdownMenuItem(
            text = { Text("Properties", color = TextPrimary) },
            leadingIcon = { Icon(Icons.Outlined.Info, null, tint = Gold) },
            onClick = onInspect,
        )
    }
}

@Composable
private fun BrowserOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onSelectAll: () -> Unit,
    onBookmark: () -> Unit,
    onCloud: () -> Unit,
    onAnalyze: () -> Unit,
    onDual: () -> Unit,
    onHidden: () -> Unit,
    onGrid: () -> Unit,
    onSettings: () -> Unit,
    dual: Boolean,
    hidden: Boolean,
    grid: Boolean,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.medium,
    ) {
        MenuItem(Icons.Outlined.CreateNewFolder, "New folder", onNewFolder)
        MenuItem(Icons.Outlined.NoteAdd, "New file", onNewFile)
        MenuItem(Icons.Outlined.SelectAll, "Select all", onSelectAll)
        MenuItem(Icons.Outlined.BookmarkAdd, "Bookmark this folder", onBookmark)
        MenuItem(Icons.Outlined.Cloud, "Add cloud / SD folder", onCloud)
        MenuItem(Icons.Outlined.BarChart, "Analyze this folder", onAnalyze)
        ThinMenuDivider()
        MenuItem(
            if (dual) Icons.Outlined.SwapHoriz else Icons.Outlined.ViewAgenda,
            if (dual) "Dual pane on" else "Dual pane",
            onDual,
            trailing = if (dual) Icons.Outlined.Check else null,
        )
        MenuItem(
            if (hidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
            if (hidden) "Hidden files shown" else "Show hidden files",
            onHidden,
            trailing = if (hidden) Icons.Outlined.Check else null,
        )
        MenuItem(
            Icons.Outlined.GridView,
            if (grid) "Grid view on" else "Grid view",
            onGrid,
            trailing = if (grid) Icons.Outlined.Check else null,
        )
        ThinMenuDivider()
        MenuItem(Icons.Outlined.Settings, "Settings", onSettings)
    }
}

@Composable
private fun SortMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    sort: SortSpec,
    onSort: (SortSpec) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(
            "SORT BY",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
        SortMode.entries.forEach { mode ->
            DropdownMenuItem(
                text = { Text(mode.label, color = TextPrimary) },
                onClick = { onSort(sort.copy(mode = mode)); onDismiss() },
                trailingIcon = {
                    if (sort.mode == mode) Icon(Icons.Outlined.Check, null, tint = Gold)
                },
            )
        }
        ThinMenuDivider()
        DropdownMenuItem(
            text = { Text("Ascending", color = TextPrimary) },
            onClick = { onSort(sort.copy(ascending = !sort.ascending)) },
            trailingIcon = { if (sort.ascending) Icon(Icons.Outlined.Check, null, tint = Gold) },
        )
        DropdownMenuItem(
            text = { Text("Folders first", color = TextPrimary) },
            onClick = { onSort(sort.copy(foldersFirst = !sort.foldersFirst)) },
            trailingIcon = { if (sort.foldersFirst) Icon(Icons.Outlined.Check, null, tint = Gold) },
        )
        DropdownMenuItem(
            text = { Text("Close", color = Gold) },
            onClick = onDismiss,
        )
    }
}

@Composable
private fun MenuItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    trailing: androidx.compose.ui.graphics.vector.ImageVector? = null,
) {
    DropdownMenuItem(
        text = { Text(label, color = TextPrimary) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = Gold) },
        trailingIcon = trailing?.let { { Icon(it, contentDescription = null, tint = Gold) } },
        onClick = onClick,
    )
}

@Composable
private fun ThinMenuDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .height(1.dp)
            .background(OutlineSoft.copy(alpha = 0.6f)),
    )
}

@Composable
private fun TabStrip(
    tabs: List<com.anatej.filemanager.BrowserTab>,
    active: Int,
    onSelect: (Int) -> Unit,
    onClose: (Int) -> Unit,
    onAdd: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.forEachIndexed { index, tab ->
            val selected = index == active
            Row(
                modifier = Modifier
                    .padding(end = 6.dp, top = 2.dp, bottom = 2.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(if (selected) Gold.copy(alpha = 0.14f) else Surface.copy(alpha = 0.45f))
                    .border(
                        1.dp,
                        if (selected) Gold else OutlineSoft.copy(alpha = 0.5f),
                        MaterialTheme.shapes.small,
                    )
                    .combinedClickable(
                        onClick = { onSelect(index) },
                        onLongClick = { onClose(index) },
                    )
                    .padding(start = 10.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    tab.location.label.ifBlank { "Storage" },
                    color = if (selected) Gold else TextSecondary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    modifier = Modifier.width(86.dp),
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(onClick = { onClose(index) }, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close tab", tint = TextMuted, modifier = Modifier.size(13.dp))
                }
            }
        }
        IconButton(onClick = onAdd, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Outlined.Add, contentDescription = "New tab", tint = Gold, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun BreadcrumbBar(
    crumbs: List<Pair<String, String>>,
    onOpen: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        crumbs.forEachIndexed { index, (token, label) ->
            if (index > 0) {
                Text("/", color = TextMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 2.dp))
            }
            Text(
                label,
                color = if (index == crumbs.lastIndex) Gold else TextSecondary,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.extraSmall)
                    .combinedClickable(
                        onClick = { onOpen(token) },
                        onLongClick = {},
                    )
                    .padding(horizontal = 5.dp, vertical = 3.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onRefresh, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Outlined.Refresh, contentDescription = "Refresh", tint = TextMuted, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun ClipboardBar(
    count: Int,
    move: Boolean,
    onPaste: () -> Unit,
    onClear: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(MaterialTheme.shapes.small)
            .background(Gold.copy(alpha = 0.10f))
            .border(1.dp, Gold.copy(alpha = 0.35f), MaterialTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (move) Icons.Outlined.ContentCut else Icons.Outlined.ContentCopy,
            contentDescription = null,
            tint = Gold,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            "$count item(s) ready to ${if (move) "move" else "copy"}",
            color = TextSecondary,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        Text(
            "PASTE",
            color = Gold,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier
                .clip(MaterialTheme.shapes.extraSmall)
                .combinedClickable(onClick = onPaste, onLongClick = {})
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
        IconButton(onClick = onClear, modifier = Modifier.size(24.dp)) {
            Icon(Icons.Outlined.Close, contentDescription = "Clear clipboard", tint = TextMuted, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun InlineSelectionBar(
    vm: FileManagerViewModel,
    secondary: Boolean,
    pane: PaneState,
) {
    var confirmDelete by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 3.dp)
            .clip(MaterialTheme.shapes.small)
            .background(Gold.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${pane.selection.size}",
            color = Gold,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = { vm.copySelection(secondary) }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = { vm.cutSelection(secondary) }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Outlined.ContentCut, contentDescription = "Cut", tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = { confirmDelete = true }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Rose, modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = { vm.clearSelection(secondary) }, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = TextMuted, modifier = Modifier.size(16.dp))
        }
    }
    if (confirmDelete) {
        AnatejConfirmDialog(
            title = "Delete",
            message = if (vm.recycleBin()) {
                "Move ${pane.selection.size} item(s) to the recycle bin?"
            } else {
                "Delete ${pane.selection.size} item(s)? The recycle bin is off."
            },
            confirmLabel = "Delete",
            destructive = true,
            onConfirm = { vm.delete(pane.selectedEntries, perpetuallySafe(false), secondaryPane = secondary) },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun PaneView(
    vm: FileManagerViewModel,
    secondary: Boolean,
    handlers: FileHandlers,
    showHeader: Boolean,
    modifier: Modifier = Modifier,
) {
    val pane = vm.pane(secondary)
    val spec = LocalAnatejSpec.current
    val useGrid = vm.gridMode ||
        spec.homeLayout == HomeLayoutStyle.CYBER_GRID ||
        spec.homeLayout == HomeLayoutStyle.NORD_BENTO
    Column(modifier) {
        if (showHeader) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    pane.location?.label?.ifBlank { "Storage" } ?: "—",
                    color = Gold,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { vm.navigateUp(secondaryPane = secondary) }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Outlined.ArrowUpward, contentDescription = "Up", tint = TextMuted, modifier = Modifier.size(14.dp))
                }
            }
        }
        if (pane.selection.isNotEmpty()) {
            InlineSelectionBar(vm = vm, secondary = secondary, pane = pane)
        }
        if (pane.loading && pane.entries.isNotEmpty()) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = Gold,
                trackColor = androidx.compose.ui.graphics.Color.Transparent,
            )
        }
        when {
            pane.loading && pane.entries.isEmpty() -> {
                com.anatej.filemanager.ui.LoadingLine("Reading folder…")
            }

            pane.entries.isEmpty() -> {
                EmptyState(
                    icon = if (pane.error != null) Icons.Outlined.FolderOff else Icons.Outlined.Folder,
                    title = if (pane.error != null) "Cannot open this folder" else "Empty folder",
                    message = pane.error ?: "Files you add here will appear in this list.",
                )
            }

            useGrid -> {
                val columns = if (vm.dualPane) 1 else 2
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(pane.entries, key = { it.location.key }) { entry ->
                        GridTile(
                            entry = entry,
                            selected = entry.location.key in pane.selection,
                            selectionMode = pane.selection.isNotEmpty(),
                            handlers = handlers,
                            onOpen = { if (pane.selection.isNotEmpty()) vm.toggleSelection(entry, secondary) else vm.openEntry(entry) },
                            onToggle = { vm.toggleSelection(entry, secondary) },
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(if (spec.homeLayout == HomeLayoutStyle.CRT_LEDGER) 2.dp else 6.dp),
                ) {
                    items(pane.entries, key = { it.location.key }) { entry ->
                        ThemedFileRow(
                            entry = entry,
                            selected = entry.location.key in pane.selection,
                            selectionMode = pane.selection.isNotEmpty(),
                            handlers = handlers,
                            layout = spec.homeLayout,
                            onOpen = { if (pane.selection.isNotEmpty()) vm.toggleSelection(entry, secondary) else vm.openEntry(entry) },
                            onToggle = { vm.toggleSelection(entry, secondary) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThemedFileRow(
    entry: FileEntry,
    selected: Boolean,
    selectionMode: Boolean,
    handlers: FileHandlers,
    layout: HomeLayoutStyle,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    val base = Modifier
        .fillMaxWidth()
        .clip(shape)
        .background(
            if (selected) Gold.copy(alpha = 0.12f)
            else if (layout == HomeLayoutStyle.LUXURY_CARDS ||
                layout == HomeLayoutStyle.EDITORIAL_STACK
            ) Surface.copy(alpha = 0.62f) else Color.Transparent,
        )
        .then(
            if (selected) Modifier.border(1.dp, Gold, shape)
            else if (layout == HomeLayoutStyle.LUXURY_CARDS ||
                layout == HomeLayoutStyle.EDITORIAL_STACK
            ) Modifier.border(AnatejBorderWidth, OutlineSoft.copy(alpha = 0.5f), shape)
            else Modifier,
        )
        .combinedClickable(
            onClick = onOpen,
            onLongClick = onToggle,
        )
        .padding(horizontal = 10.dp, vertical = if (layout == HomeLayoutStyle.CRT_LEDGER) 7.dp else 9.dp)

    Row(modifier = base, verticalAlignment = Alignment.CenterVertically) {
        if (selectionMode) {
            Icon(
                if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                contentDescription = null,
                tint = if (selected) Gold else TextMuted,
                modifier = Modifier.padding(end = 8.dp).size(18.dp),
            )
        }
        FileGlyph(entry, if (layout == HomeLayoutStyle.CRT_LEDGER) 30.dp else 40.dp)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            when (layout) {
                HomeLayoutStyle.TERMINAL_LOG -> {
                    Text(
                        text = "[${entry.displayExtension.take(3)}] ${entry.name}",
                        color = if (selected) Gold else TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "STATUS: ${if (entry.isDirectory) "DIR" else formatBytes(entry.size)} // ${formatShortDate(entry.lastModified)}",
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }

                HomeLayoutStyle.CRT_LEDGER -> {
                    Text(
                        text = "> ${entry.name}",
                        color = if (selected) Gold else TextPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${if (entry.isDirectory) "DIR" else formatBytes(entry.size)} | ${formatShortDate(entry.lastModified)}",
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                }

                HomeLayoutStyle.EDITORIAL_STACK -> {
                    Text(
                        text = entry.name,
                        color = if (selected) Gold else TextPrimary,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = meta(entry),
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }

                else -> {
                    Text(
                        text = entry.name,
                        color = if (selected) Gold else TextPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (layout == HomeLayoutStyle.LUXURY_CARDS) FontWeight.Medium else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = meta(entry),
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                    )
                }
            }
        }
        RowMenu(entry, handlers)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GridTile(
    entry: FileEntry,
    selected: Boolean,
    selectionMode: Boolean,
    handlers: FileHandlers,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (selected) Gold.copy(alpha = 0.12f) else Surface.copy(alpha = 0.5f))
            .border(if (selected) 1.dp else AnatejBorderWidth, if (selected) Gold else OutlineSoft.copy(alpha = 0.5f), shape)
            .combinedClickable(onClick = onOpen, onLongClick = onToggle)
            .padding(10.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            FileGlyph(entry, 46.dp)
            Spacer(Modifier.weight(1f))
            if (selectionMode) {
                Icon(
                    if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                    contentDescription = null,
                    tint = if (selected) Gold else TextMuted,
                    modifier = Modifier.size(18.dp),
                )
            } else {
                RowMenu(entry, handlers)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            entry.name,
            color = if (selected) Gold else TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            meta(entry),
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
        )
    }
}

@Composable
private fun RowMenu(entry: FileEntry, handlers: FileHandlers) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }, modifier = Modifier.size(30.dp)) {
            Icon(Icons.Outlined.MoreVert, contentDescription = "Actions", tint = TextMuted, modifier = Modifier.size(17.dp))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = SurfaceRaised,
            shape = MaterialTheme.shapes.medium,
        ) {
            MenuItem(Icons.Outlined.OpenInNew, "Open", { expanded = false; handlers.open(entry) })
            if (!entry.isDirectory) {
                MenuItem(Icons.Outlined.OpenInNew, "Open with…", { expanded = false; handlers.openWith(entry) })
                MenuItem(Icons.Outlined.Share, "Share", { expanded = false; handlers.share(entry) })
            }
            MenuItem(Icons.Outlined.DriveFileRenameOutline, "Rename", { expanded = false; handlers.rename(entry) })
            MenuItem(Icons.Outlined.ContentCopy, "Copy", { expanded = false; handlers.copy(entry) })
            MenuItem(Icons.Outlined.ContentCut, "Cut", { expanded = false; handlers.cut(entry) })
            if (entry.kind == EntryKind.ARCHIVE) {
                MenuItem(Icons.Outlined.Archive, "Extract here", { expanded = false; handlers.extract(entry) })
            }
            if (!entry.isDirectory) {
                MenuItem(
                    Icons.Outlined.Security,
                    "Checksum (SHA-256)",
                    { expanded = false; handlers.checksum(entry) },
                )
                if (com.anatej.filemanager.core.FileCrypto.isEncrypted(entry.name)) {
                    MenuItem(Icons.Outlined.LockOpen, "Decrypt…", { expanded = false; handlers.decrypt(entry) })
                } else {
                    MenuItem(Icons.Outlined.Lock, "Encrypt…", { expanded = false; handlers.encrypt(entry) })
                }
            }
            MenuItem(Icons.Outlined.Archive, "Compress to ZIP", { expanded = false; handlers.compress(entry) })
            MenuItem(Icons.Outlined.Info, "Properties", { expanded = false; handlers.properties(entry) })
            MenuItem(Icons.Outlined.Description, "Copy path", { expanded = false; handlers.copyPath(entry) })
            MenuItem(Icons.Outlined.Delete, "Delete", { expanded = false; handlers.delete(entry, false) })
        }
    }
}

@Composable
private fun NewSheet(
    hasClipboard: Boolean,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onPaste: () -> Unit,
    onBookmark: () -> Unit,
    onCloud: () -> Unit,
    onAnalyze: () -> Unit,
    onSelectAll: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 22.dp)
            .padding(bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SectionLabel("Create and add")
        Spacer(Modifier.height(8.dp))
        SheetAction(Icons.Outlined.CreateNewFolder, "New folder", "Create an empty folder here", onNewFolder)
        SheetAction(Icons.Outlined.NoteAdd, "New file", "Create an empty text file", onNewFile)
        if (hasClipboard) {
            SheetAction(Icons.Outlined.ContentCopy, "Paste", "Paste copied or cut items into this folder", onPaste)
        }
        SheetAction(Icons.Outlined.BookmarkAdd, "Bookmark this folder", "Pin it to Places on the home screen", onBookmark)
        SheetAction(Icons.Outlined.Cloud, "Add cloud / SD folder", "Open Android's document picker", onCloud)
        SheetAction(Icons.Outlined.SelectAll, "Select all", "Start a bulk selection", onSelectAll)
        SheetAction(Icons.Outlined.BarChart, "Analyze this folder", "See what uses the most space", onAnalyze)
    }
}

@Composable
private fun SheetAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(onClick = onClick, onLongClick = {})
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Gold.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun meta(entry: FileEntry): String =
    if (entry.isDirectory) "Folder · ${formatShortDate(entry.lastModified)}"
    else "${formatBytes(entry.size)} · ${formatShortDate(entry.lastModified)}"

private fun locationTitle(location: Location): String = when (location) {
    is Location.Local -> location.path.substringAfterLast('/').ifBlank { "Storage" }
    is Location.Root -> location.path.substringAfterLast('/').ifBlank { "Root" }
    is Location.Saf -> location.relativePath.substringAfterLast('/').ifBlank { location.name }
    is Location.Remote -> remoteName(location.path).ifBlank { "Remote" }
}

private fun locationSubtitle(location: Location): String = when (location) {
    is Location.Local -> location.path
    is Location.Root -> "root · ${location.path}"
    is Location.Saf -> location.relativePath.ifBlank { "Document tree" }
    is Location.Remote -> "remote · ${location.path}"
}
