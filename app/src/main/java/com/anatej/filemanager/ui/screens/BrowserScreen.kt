@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FilterList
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
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.PaneState
import com.anatej.filemanager.core.ConflictPolicy
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.RowDensity
import com.anatej.filemanager.core.SortMode
import com.anatej.filemanager.core.SortSpec
import com.anatej.filemanager.core.formatBytes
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

private data class RenameTarget(val entry: FileEntry, val secondaryPane: Boolean)
private data class DeleteTarget(val entries: List<FileEntry>, val forever: Boolean, val secondaryPane: Boolean)
private data class ConflictRequest(val secondaryPane: Boolean, val names: List<String>)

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
    var newFolderSecondary by remember { mutableStateOf(false) }
    var newFileSecondary by remember { mutableStateOf(false) }
    var showBatchRename by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<RenameTarget?>(null) }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }
    var extractTarget by remember { mutableStateOf<Pair<FileEntry, Boolean>?>(null) }
    var passwordTarget by remember { mutableStateOf<FileEntry?>(null) }
    var encryptTarget by remember { mutableStateOf<FileEntry?>(null) }
    var decryptTarget by remember { mutableStateOf<FileEntry?>(null) }
    var selectionMenu by remember { mutableStateOf(false) }
    var filterMenu by remember { mutableStateOf(false) }
    var filterKindName by rememberSaveable { mutableStateOf<String?>(null) }
    var splitFraction by rememberSaveable { mutableFloatStateOf(0.5f) }
    var conflictRequest by remember { mutableStateOf<ConflictRequest?>(null) }
    val filterKind = EntryKind.entries.firstOrNull { it.name == filterKindName }

    fun requestPaste(secondaryPane: Boolean) {
        val clip = vm.clipboard ?: return
        val destination = vm.pane(secondaryPane).location ?: return
        val conflicts = vm.conflictingNames(clip.entries, destination)
        if (conflicts.isEmpty()) vm.paste(secondaryPane)
        else conflictRequest = ConflictRequest(secondaryPane, conflicts)
    }

    val handlers = remember(vm) {
        FileHandlers(
            open = vm::openEntry,
            openWith = vm::openWith,
            share = { vm.share(listOf(it)) },
            rename = { renameTarget = RenameTarget(it, false) },
            copy = { vm.setClipboard(listOf(it), false) },
            cut = { vm.setClipboard(listOf(it), true) },
            delete = { entry, forever -> deleteTarget = DeleteTarget(listOf(entry), forever, false) },
            compress = { vm.compress(listOf(it), false) },
            extract = { entry -> extractTarget = entry to false },
            properties = vm::inspect,
            copyPath = vm::copyPath,
            checksum = vm::computeChecksum,
            encrypt = { encryptTarget = it },
            decrypt = { decryptTarget = it },
        )
    }
    val secondaryHandlers = remember(vm) {
        FileHandlers(
            open = vm::openEntry,
            openWith = vm::openWith,
            share = { vm.share(listOf(it)) },
            rename = { renameTarget = RenameTarget(it, true) },
            copy = { vm.setClipboard(listOf(it), false) },
            cut = { vm.setClipboard(listOf(it), true) },
            delete = { entry, forever -> deleteTarget = DeleteTarget(listOf(entry), forever, true) },
            compress = { vm.compress(listOf(it), true) },
            extract = { entry -> extractTarget = entry to true },
            properties = vm::inspect,
            copyPath = vm::copyPath,
            checksum = vm::computeChecksum,
            encrypt = { encryptTarget = it },
            decrypt = { decryptTarget = it },
        )
    }

    val crumbs = pane.location?.let(vm::pathTo) ?: emptyList()
    val showBreadcrumb = crumbs.size > 1
    // Multiple tabs and dual pane already name the current folder in their own
    // headers, so the top bar only keeps the path as an address line.
    val topBarTitle = if (vm.tabs.size > 1 || vm.dualPane) "" else pane.location?.let(vm::locationTitle) ?: "Files"

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        if (pane.selection.isNotEmpty()) {
            SelectionTopBar(
                count = pane.selection.size,
                onClose = { vm.clearSelection() },
                onCopy = { vm.copySelection() },
                onCut = { vm.cutSelection() },
                onDelete = {
                    deleteTarget = DeleteTarget(pane.selectedEntries, false, false)
                },
                onMore = { selectionMenu = true },
            ) {
                SelectionActionsMenu(
                    expanded = selectionMenu,
                    onDismiss = { selectionMenu = false },
                    onSelectAll = { vm.selectAll(); selectionMenu = false },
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
            }
        } else {
            BrowserTopBar(
                title = topBarTitle,
                subtitle = pane.location?.let(vm::locationSubtitle) ?: "",
                onMenu = onOpenDrawer,
                onBack = {
                    if (!vm.goBack()) vm.navigateUp()
                },
                onSearch = { vm.openSearch(com.anatej.filemanager.core.SearchScope.THIS_FOLDER) },
                onMore = { showOverflow = true },
            ) {
                BrowserOverflowMenu(
                    expanded = showOverflow,
                    onDismiss = { showOverflow = false },
                    onNewFolder = { showNewFolder = true; showOverflow = false },
                    onNewFile = { showNewFile = true; showOverflow = false },
                    onNewTab = { vm.addTab(); showOverflow = false },
                    onRefresh = { vm.refreshPane(); showOverflow = false },
                    onSort = { showOverflow = false; showSort = true },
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
            }
        }

        if (vm.tabs.size > 1) {
            TabStrip(
                tabs = vm.tabs,
                active = vm.activeTab,
                onSelect = vm::selectTab,
                onClose = vm::closeTab,
                onAdd = vm::addTab,
                labelFor = vm::locationTitle,
            )
        }
        if (showBreadcrumb) {
            // The current folder is already named by the title (or the active tab),
            // so the breadcrumb only lists ancestors that can be navigated to.
            BreadcrumbBar(
                crumbs = crumbs.dropLast(1),
                onOpen = vm::navigateBreadcrumb,
                onRefresh = { vm.refreshPane() },
            )
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box {
                TextButton(onClick = { filterMenu = true }) {
                    Icon(Icons.Outlined.FilterList, null, tint = if (filterKind != null) Gold else TextMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(filterKind?.name?.lowercase()?.replaceFirstChar { it.uppercase() } ?: "Filter", color = if (filterKind != null) Gold else TextMuted)
                }
                DropdownMenu(expanded = filterMenu, onDismissRequest = { filterMenu = false }, containerColor = SurfaceRaised) {
                    DropdownMenuItem(text = { Text("All types", color = TextPrimary) }, onClick = { filterKindName = null; filterMenu = false })
                    EntryKind.entries.filter { it != EntryKind.OTHER }.forEach { kind ->
                        DropdownMenuItem(text = { Text(kind.name.lowercase().replaceFirstChar { it.uppercase() }, color = TextPrimary) }, onClick = { filterKindName = kind.name; filterMenu = false })
                    }
                }
            }
            Box {
                TextButton(onClick = { showSort = true }) {
                    Icon(Icons.AutoMirrored.Outlined.Sort, null, tint = TextMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(vm.sortSpec.mode.label + if (vm.sortSpec.ascending) " ↑" else " ↓", color = TextMuted)
                }
                SortMenu(expanded = showSort, onDismiss = { showSort = false }, sort = vm.sortSpec, onSort = vm::setSort)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { vm.updateGridMode(!vm.gridMode) }, modifier = Modifier.size(48.dp)) {
                Icon(if (vm.gridMode) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView, if (vm.gridMode) "List view" else "Grid view", tint = TextMuted)
            }
        }
        if (vm.clipboard != null) {
            ClipboardBar(
                count = vm.clipboard!!.entries.size,
                move = vm.clipboard!!.move,
                onPaste = { requestPaste(false) },
                onClear = vm::clearClipboard,
            )
        }

        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val wide = maxWidth >= 600.dp
            if (vm.dualPane && wide) {
                val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                Row(Modifier.fillMaxSize()) {
                    PaneView(
                        vm = vm,
                        secondary = false,
                        handlers = handlers,
                        showHeader = true,
                        filterKind = filterKind,
                        gridColumns = 1,
                        onNewFolder = { newFolderSecondary = false; showNewFolder = true },
                        onNewFile = { newFileSecondary = false; showNewFile = true },
                        onPaste = { requestPaste(false) },
                        modifier = Modifier.fillMaxWidth().weight(splitFraction),
                    )
                    Box(
                        Modifier.width(28.dp).fillMaxHeight()
                            .pointerInput(widthPx) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    splitFraction = (splitFraction + dragAmount.x / widthPx).coerceIn(0.25f, 0.75f)
                                }
                            }
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(Modifier.width(3.dp).height(54.dp).background(Gold.copy(alpha = 0.55f), MaterialTheme.shapes.small))
                    }
                    PaneView(
                        vm = vm,
                        secondary = true,
                        handlers = secondaryHandlers,
                        showHeader = true,
                        filterKind = filterKind,
                        gridColumns = 1,
                        onNewFolder = { newFolderSecondary = true; showNewFolder = true },
                        onNewFile = { newFileSecondary = true; showNewFile = true },
                        onPaste = { requestPaste(true) },
                        modifier = Modifier.fillMaxWidth().weight(1f - splitFraction),
                    )
                }
            } else {
                val configuration = LocalConfiguration.current
                val columns = if (configuration.screenWidthDp >= 600) 3 else 2
                PaneView(
                    vm = vm,
                    secondary = false,
                    handlers = handlers,
                    showHeader = false,
                    filterKind = filterKind,
                    gridColumns = columns,
                    onNewFolder = { newFolderSecondary = false; showNewFolder = true },
                    onNewFile = { newFileSecondary = false; showNewFile = true },
                    onPaste = { requestPaste(false) },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            FloatingActionButton(
                onClick = { if (vm.clipboard != null) requestPaste(false) else showSheet = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(18.dp),
                shape = MaterialTheme.shapes.large,
                containerColor = Gold,
                contentColor = LocalAnatejPalette.current.onAccent,
            ) {
                Icon(
                    if (vm.clipboard != null) Icons.Outlined.ContentPaste else Icons.Outlined.Add,
                    contentDescription = if (vm.clipboard != null) "Paste" else "Add",
                )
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
                onNewFolder = { showSheet = false; newFolderSecondary = false; showNewFolder = true },
                onNewFile = { showSheet = false; newFileSecondary = false; showNewFile = true },
                onPaste = { showSheet = false; requestPaste(false) },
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
            onConfirm = { vm.createFolder(it, newFolderSecondary); showNewFolder = false },
            onDismiss = { showNewFolder = false },
        )
    }
    if (showNewFile) {
        AnatejInputDialog(
            title = "New file",
            label = "File name",
            placeholder = "notes.txt",
            onConfirm = { vm.createFile(it, newFileSecondary); showNewFile = false },
            onDismiss = { showNewFile = false },
        )
    }
    renameTarget?.let { target ->
        AnatejInputDialog(
            title = "Rename",
            label = "New name",
            initial = target.entry.name,
            onConfirm = {
                vm.rename(target.entry, it, target.secondaryPane)
                renameTarget = null
            },
            onDismiss = { renameTarget = null },
        )
    }
    if (showBatchRename) {
        AnatejInputDialog(
            title = "Batch rename",
            label = "Pattern",
            initial = "{name}",
            placeholder = "{name} — use {name}, {ext}, {n}",
            onConfirm = { pattern -> vm.batchRename(pane.selectedEntries, pattern); showBatchRename = false },
            onDismiss = { showBatchRename = false },
        )
    }
    deleteTarget?.let { target ->
        val entries = target.entries
        val forever = target.forever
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
            onConfirm = {
                vm.delete(entries, perpetuallySafe(forever), secondaryPane = target.secondaryPane)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
    extractTarget?.let { (entry, secondaryPane) ->
        AnatejConfirmDialog(
            title = "Extract archive",
            message = "Extract ${entry.name} into a new folder here?",
            confirmLabel = "Extract",
            onConfirm = { vm.extract(entry, secondaryPane = secondaryPane); extractTarget = null },
            onDismiss = { extractTarget = null },
        )
    }
    passwordTarget?.let { entry ->
        AnatejInputDialog(
            title = "Archive password",
            label = "Password",
            password = true,
            onConfirm = { vm.extract(entry, it); passwordTarget = null },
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
            onConfirm = { vm.encryptEntry(entry, it); encryptTarget = null },
            onDismiss = { encryptTarget = null },
        )
    }
    decryptTarget?.let { entry ->
        AnatejInputDialog(
            title = "Decrypt ${entry.name}",
            label = "Password",
            confirmLabel = "Decrypt",
            password = true,
            onConfirm = { vm.decryptEntry(entry, it); decryptTarget = null },
            onDismiss = { decryptTarget = null },
        )
    }
    conflictRequest?.let { request ->
        AlertDialog(
            onDismissRequest = { conflictRequest = null },
            containerColor = SurfaceRaised,
            title = { Text("Resolve name conflicts", color = TextPrimary) },
            text = {
                Column {
                    Text(request.names.size.toString() + " item(s) already exist in this folder.", color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                    request.names.take(4).forEach { Text(it, color = TextPrimary, style = MaterialTheme.typography.bodySmall) }
                    if (request.names.size > 4) Text("and " + (request.names.size - 4) + " more…", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = { vm.paste(request.secondaryPane, ConflictPolicy.KEEP_BOTH); conflictRequest = null }) { Text("Keep both", color = Gold) }
                    TextButton(onClick = { vm.paste(request.secondaryPane, ConflictPolicy.REPLACE); conflictRequest = null }) { Text("Replace", color = Rose) }
                    TextButton(onClick = { vm.paste(request.secondaryPane, ConflictPolicy.SKIP); conflictRequest = null }) { Text("Skip", color = TextMuted) }
                }
            },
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
    onMore: () -> Unit,
    menuContent: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMenu) {
            Icon(Icons.Outlined.Menu, contentDescription = "Menu", tint = TextSecondary)
        }
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = TextSecondary)
        }
        Column(Modifier.weight(1f)) {
            if (title.isNotBlank()) {
                Text(
                    title,
                    color = TextPrimary,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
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
        IconButton(onClick = onSearch) {
            Icon(Icons.Outlined.Search, contentDescription = "Search", tint = TextSecondary)
        }
        Box {
            IconButton(onClick = onMore) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = TextSecondary)
            }
            menuContent()
        }
    }
}

@Composable
private fun SelectionTopBar(
    count: Int,
    onClose: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onDelete: () -> Unit,
    onMore: () -> Unit,
    menuContent: @Composable () -> Unit,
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
        IconButton(onClick = onCopy) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = TextSecondary)
        }
        IconButton(onClick = onCut) {
            Icon(Icons.Outlined.ContentCut, contentDescription = "Cut", tint = TextSecondary)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Rose)
        }
        Box {
            IconButton(onClick = onMore) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = TextSecondary)
            }
            menuContent()
        }
    }
}

@Composable
private fun SelectionActionsMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSelectAll: () -> Unit,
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
            text = { Text("Select all", color = TextPrimary) },
            leadingIcon = { Icon(Icons.Outlined.SelectAll, null, tint = Gold) },
            onClick = onSelectAll,
        )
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
    onNewTab: () -> Unit,
    onRefresh: () -> Unit,
    onSort: () -> Unit,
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
        MenuItem(Icons.Outlined.CreateNewFolder, "New folder", onClick = onNewFolder)
        MenuItem(Icons.AutoMirrored.Outlined.NoteAdd, "New file", onClick = onNewFile)
        MenuItem(Icons.Outlined.Add, "New tab", onNewTab)
        MenuItem(Icons.Outlined.Refresh, "Refresh", onRefresh)
        MenuItem(Icons.AutoMirrored.Outlined.Sort, "Sort and view…", onSort)
        MenuItem(Icons.Outlined.SelectAll, "Select all", onClick = onSelectAll)
        MenuItem(Icons.Outlined.BookmarkAdd, "Bookmark this folder", onClick = onBookmark)
        MenuItem(Icons.Outlined.Cloud, "Add cloud / SD folder", onClick = onCloud)
        MenuItem(Icons.Outlined.BarChart, "Analyze this folder", onClick = onAnalyze)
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
    labelFor: (Location) -> String,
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
                    labelFor(tab.location),
                    color = if (selected) Gold else TextSecondary,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    modifier = Modifier.widthIn(min = 70.dp, max = 160.dp),
                    overflow = TextOverflow.Ellipsis,
                )
                IconButton(onClick = { onClose(index) }, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close tab", tint = TextMuted, modifier = Modifier.size(13.dp))
                }
            }
        }
        IconButton(onClick = onAdd, modifier = Modifier.size(48.dp)) {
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
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        IconButton(onClick = onRefresh, modifier = Modifier.size(48.dp)) {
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
                .heightIn(min = 48.dp)
                .padding(horizontal = 8.dp, vertical = 8.dp),
        )
        IconButton(onClick = onClear, modifier = Modifier.size(48.dp)) {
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
        IconButton(onClick = { vm.copySelection(secondary) }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy", tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = { vm.cutSelection(secondary) }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.ContentCut, contentDescription = "Cut", tint = TextSecondary, modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = { confirmDelete = true }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = Rose, modifier = Modifier.size(16.dp))
        }
        IconButton(onClick = { vm.clearSelection(secondary) }, modifier = Modifier.size(48.dp)) {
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
    filterKind: EntryKind?,
    gridColumns: Int,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pane = vm.pane(secondary)
    val visibleEntries = pane.entries.filter { filterKind == null || it.kind == filterKind }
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
                    pane.location?.let(vm::locationTitle) ?: "—",
                    color = Gold,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = { vm.navigateUp(secondaryPane = secondary) }, modifier = Modifier.size(48.dp)) {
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

            visibleEntries.isEmpty() -> {
                EmptyState(
                    icon = if (pane.error != null) Icons.Outlined.FolderOff else Icons.Outlined.Folder,
                    title = when {
                        pane.error != null -> "Cannot open this folder"
                        filterKind != null -> "No matching files"
                        else -> "Empty folder"
                    },
                    message = pane.error ?: if (filterKind != null) "Choose another type or clear the filter." else "Files you add here will appear in this list.",
                    action = if (pane.error == null && filterKind == null) {
                        {
                            Row {
                                TextButton(onClick = onNewFolder) { Text("New folder", color = Gold) }
                                TextButton(onClick = onNewFile) { Text("New file", color = Gold) }
                                if (vm.clipboard != null) TextButton(onClick = onPaste) { Text("Paste", color = Gold) }
                            }
                        }
                    } else null,
                )
            }

            useGrid -> {
                val columns = gridColumns.coerceAtLeast(1)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleEntries, key = { it.location.key }) { entry ->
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
                    items(visibleEntries, key = { it.location.key }) { entry ->
                        ThemedFileRow(
                            entry = entry,
                            selected = entry.location.key in pane.selection,
                            selectionMode = pane.selection.isNotEmpty(),
                            handlers = handlers,
                            layout = spec.homeLayout,
                            density = vm.rowDensity,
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
    density: RowDensity,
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
        .semantics { stateDescription = if (selected) "Selected" else "Not selected" }
        .combinedClickable(
            onClick = onOpen,
            onLongClick = onToggle,
        )
        .heightIn(min = if (density == RowDensity.COMPACT) 48.dp else 56.dp)
        .padding(horizontal = 10.dp, vertical = if (density == RowDensity.COMPACT) 4.dp else if (layout == HomeLayoutStyle.CRT_LEDGER) 7.dp else 9.dp)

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
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" }
            .combinedClickable(onClick = onOpen, onLongClick = onToggle)
            .heightIn(min = 96.dp)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RowMenu(entry: FileEntry, handlers: FileHandlers) {
    var showActions by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    Box {
        IconButton(onClick = { showActions = true }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.MoreVert, "Actions for " + entry.name, tint = TextMuted)
        }
        if (showActions) {
            ModalBottomSheet(
                onDismissRequest = { showActions = false },
                sheetState = sheetState,
                containerColor = Surface,
                contentColor = TextPrimary,
            ) {
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding()
                        .padding(horizontal = 20.dp).padding(bottom = 20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FileGlyph(entry, 58.dp)
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(entry.name, color = TextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(meta(entry), color = TextMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    SheetAction(Icons.AutoMirrored.Outlined.OpenInNew, "Open", "Open this item") { showActions = false; handlers.open(entry) }
                    if (!entry.isDirectory) {
                        SheetAction(Icons.AutoMirrored.Outlined.OpenInNew, "Open with…", "Choose another app") { showActions = false; handlers.openWith(entry) }
                        SheetAction(Icons.Outlined.Share, "Share", "Send a copy to another app") { showActions = false; handlers.share(entry) }
                    }
                    SheetAction(Icons.Outlined.DriveFileRenameOutline, "Rename", "Change the display name") { showActions = false; handlers.rename(entry) }
                    SheetAction(Icons.Outlined.ContentCopy, "Copy", "Copy into another folder") { showActions = false; handlers.copy(entry) }
                    SheetAction(Icons.Outlined.ContentCut, "Cut", "Move into another folder") { showActions = false; handlers.cut(entry) }
                    if (entry.kind == EntryKind.ARCHIVE) {
                        SheetAction(Icons.Outlined.Archive, "Extract here", "Extract into a new folder") { showActions = false; handlers.extract(entry) }
                    }
                    if (!entry.isDirectory) {
                        SheetAction(Icons.Outlined.Security, "Checksum (SHA-256)", "Verify the file fingerprint") { showActions = false; handlers.checksum(entry) }
                        if (com.anatej.filemanager.core.FileCrypto.isEncrypted(entry.name)) {
                            SheetAction(Icons.Outlined.LockOpen, "Decrypt…", "Unlock an Anatej encrypted file") { showActions = false; handlers.decrypt(entry) }
                        } else {
                            SheetAction(Icons.Outlined.Lock, "Encrypt…", "Protect this file with a password") { showActions = false; handlers.encrypt(entry) }
                        }
                    }
                    SheetAction(Icons.Outlined.Archive, "Compress to ZIP", "Create an archive beside this item") { showActions = false; handlers.compress(entry) }
                    SheetAction(Icons.Outlined.Info, "Properties", "Size, path, permissions and details") { showActions = false; handlers.properties(entry) }
                    SheetAction(Icons.Outlined.Description, "Copy path", "Copy the full location") { showActions = false; handlers.copyPath(entry) }
                    SheetAction(Icons.Outlined.Delete, "Delete", "Move to the recycle bin", destructive = true) { showActions = false; handlers.delete(entry, false) }
                }
            }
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
        SheetAction(Icons.Outlined.CreateNewFolder, "New folder", "Create an empty folder here", onClick = onNewFolder)
        SheetAction(Icons.AutoMirrored.Outlined.NoteAdd, "New file", "Create an empty text file", onClick = onNewFile)
        if (hasClipboard) {
            SheetAction(Icons.Outlined.ContentCopy, "Paste", "Paste copied or cut items into this folder", onClick = onPaste)
        }
        SheetAction(Icons.Outlined.BookmarkAdd, "Bookmark this folder", "Pin it to Places on the home screen", onClick = onBookmark)
        SheetAction(Icons.Outlined.Cloud, "Add cloud / SD folder", "Open Android's document picker", onClick = onCloud)
        SheetAction(Icons.Outlined.SelectAll, "Select all", "Start a bulk selection", onClick = onSelectAll)
        SheetAction(Icons.Outlined.BarChart, "Analyze this folder", "See what uses the most space", onClick = onAnalyze)
    }
}

@Composable
private fun SheetAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(onClick = onClick, onLongClick = {})
            .heightIn(min = 56.dp)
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
            Icon(icon, contentDescription = null, tint = if (destructive) Rose else Gold, modifier = Modifier.size(20.dp))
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
