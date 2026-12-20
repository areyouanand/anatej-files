@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.anatej.filemanager.ui.screens


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.material.icons.outlined.ExpandMore
import com.anatej.filemanager.ui.arrive
import com.anatej.filemanager.ui.Ink
import com.anatej.filemanager.ui.Signal
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.History
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.TransformOrigin
import com.anatej.filemanager.LocalWorkspace
import com.anatej.filemanager.ui.dockFinish
import com.anatej.filemanager.ui.folderEntrance
import com.anatej.filemanager.ui.browseGestures
import com.anatej.filemanager.ui.folderBackPreview
import com.anatej.filemanager.ui.FolderTrail
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ViewList
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.Close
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
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import com.anatej.filemanager.ui.AtlasIconButton as IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.BrowserBarAction
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.ConflictPolicy
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.RowDensity
import com.anatej.filemanager.core.SortMode
import com.anatej.filemanager.core.SortSpec
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejInputDialog
import com.anatej.filemanager.ui.ClayBottomSheet
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayFab
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlin.math.roundToInt
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.theme.Gold
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private data class RenameTarget(val entry: FileEntry, val secondaryPane: Boolean)
private data class RenameConflict(val target: RenameTarget, val newName: String)
private data class DeleteTarget(val entries: List<FileEntry>, val forever: Boolean, val secondaryPane: Boolean)
private data class ConflictRequest(val secondaryPane: Boolean, val names: List<String>, val canMerge: Boolean)

private class FileHandlers(
    val preview: (FileEntry) -> Unit,
    val decorate: (FileEntry) -> Unit,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun BrowserScreen(vm: FileManagerViewModel, onOpenDrawer: () -> Unit) {
    val scope = rememberCoroutineScope()
    var quick by remember { mutableStateOf<FileEntry?>(null) }
    var customize by remember { mutableStateOf<FileEntry?>(null) }
    var stack by remember { mutableStateOf(false) }
    var undo by remember { mutableStateOf(false) }
    quick?.let { com.anatej.filemanager.ui.QuickLook(vm, it) { quick = null } }
    customize?.let { com.anatej.filemanager.ui.CustomizeFolder(it, vm.workspace) { customize = null } }
    if (stack) com.anatej.filemanager.ui.ClipboardStack(vm) { stack = false }
    if (undo) com.anatej.filemanager.ui.UndoHistory(vm) { undo = false }
    var showSheet by remember { mutableStateOf(false) }
    var showSort by remember { mutableStateOf(false) }
    var showOverflow by remember { mutableStateOf(false) }
    var showNewFolder by remember { mutableStateOf(false) }
    var showNewFile by remember { mutableStateOf(false) }
    var newFolderSecondary by remember { mutableStateOf(false) }
    var newFileSecondary by remember { mutableStateOf(false) }
    var sheetSecondary by remember { mutableStateOf(false) }
    var showBatchRename by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<RenameTarget?>(null) }
    var renameConflict by remember { mutableStateOf<RenameConflict?>(null) }
    var deleteTarget by remember { mutableStateOf<DeleteTarget?>(null) }
    var passwordTarget by remember { mutableStateOf<FileEntry?>(null) }
    var encryptTarget by remember { mutableStateOf<FileEntry?>(null) }
    var decryptTarget by remember { mutableStateOf<FileEntry?>(null) }
    var selectionMenu by remember { mutableStateOf(false) }
    var filterMenu by remember { mutableStateOf(false) }
    var filterKindName by rememberSaveable { mutableStateOf<String?>(null) }
    var conflictRequest by remember { mutableStateOf<ConflictRequest?>(null) }
    var dragDropActive by remember { mutableStateOf(false) }
    var cancelDragDrop by remember { mutableStateOf(false) }
    val filterKind = EntryKind.entries.firstOrNull { it.name == filterKindName }

    fun requestPaste(secondaryPane: Boolean) {
        val clip = vm.clipboard ?: return
        val destination = vm.pane(secondaryPane).location ?: return
        val conflicts = vm.conflictingNames(clip.entries, destination)
        if (conflicts.isEmpty()) vm.paste(secondaryPane)
        else {
            val conflictingEntries = clip.entries.filter { it.name in conflicts }
            val canMerge = conflictingEntries.isNotEmpty() && conflictingEntries.all { it.isDirectory }
            conflictRequest = ConflictRequest(secondaryPane, conflicts, canMerge)
        }
    }

    LaunchedEffect(vm.browserBarAction) {
        val action = vm.browserBarAction ?: return@LaunchedEffect
        vm.consumeBrowserBarAction()
        val targetSecondary = vm.dualPane && vm.activePaneSecondary
        when (action) {
            BrowserBarAction.ADD -> {
                sheetSecondary = targetSecondary
                showSheet = true
            }
            BrowserBarAction.PASTE -> requestPaste(targetSecondary)
            BrowserBarAction.FILE -> { newFileSecondary = targetSecondary; showNewFile = true }
            BrowserBarAction.FOLDER -> { newFolderSecondary = targetSecondary; showNewFolder = true }
        }
    }

    val handlers = remember(vm) {
        FileHandlers(
            preview = { quick = it },
            decorate = { customize = it },
            open = { entry ->
                if (entry.isDirectory) vm.openLocation(entry.location) else vm.openEntry(entry)
            },
            openWith = vm::openWith,
            share = { vm.share(listOf(it)) },
            rename = { renameTarget = RenameTarget(it, false) },
            copy = { vm.setClipboard(listOf(it), false) },
            cut = { vm.setClipboard(listOf(it), true) },
            delete = { entry, forever -> deleteTarget = DeleteTarget(listOf(entry), forever, false) },
            compress = { vm.compress(listOf(it), false) },
            extract = { entry -> vm.requestExtraction(entry, secondaryPane = false) },
            properties = vm::inspect,
            copyPath = vm::copyPath,
            checksum = vm::computeChecksum,
            encrypt = { encryptTarget = it },
            decrypt = { decryptTarget = it },
        )
    }
    val secondaryHandlers = remember(vm) {
        FileHandlers(
            preview = { quick = it },
            decorate = { customize = it },
            open = { entry ->
                if (entry.isDirectory) vm.openLocation(entry.location, secondaryPane = true) else vm.openEntry(entry)
            },
            openWith = vm::openWith,
            share = { vm.share(listOf(it)) },
            rename = { renameTarget = RenameTarget(it, true) },
            copy = { vm.setClipboard(listOf(it), false) },
            cut = { vm.setClipboard(listOf(it), true) },
            delete = { entry, forever -> deleteTarget = DeleteTarget(listOf(entry), forever, true) },
            compress = { vm.compress(listOf(it), true) },
            extract = { entry -> vm.requestExtraction(entry, secondaryPane = true) },
            properties = vm::inspect,
            copyPath = vm::copyPath,
            checksum = vm::computeChecksum,
            encrypt = { encryptTarget = it },
            decrypt = { decryptTarget = it },
        )
    }

    val activeSecondary = vm.activePaneSecondary
    val activePane = if (activeSecondary) vm.secondary else vm.primary
    val reduceTransitions = LocalClayReducedMotion.current

    val selectionSecondary = activeSecondary
    val selectionPane = activePane

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        if (selectionPane.selection.isNotEmpty()) {
            SelectionTopBar(
                count = selectionPane.selection.size,
                onClose = { vm.clearSelection(selectionSecondary) },
                onSelectAll = { vm.selectAll(selectionSecondary) },
                onCopy = { vm.copySelection(selectionSecondary) },
                onCut = { vm.cutSelection(selectionSecondary) },
                onDelete = {
                    deleteTarget = DeleteTarget(selectionPane.selectedEntries, false, selectionSecondary)
                },
                onMore = { selectionMenu = true },
            ) {
                SelectionActionsMenu(
                    expanded = selectionMenu,
                    onDismiss = { selectionMenu = false },
                    onCompress = {
                        vm.compress(selectionPane.selectedEntries, selectionSecondary)
                        selectionMenu = false
                    },
                    onBatchRename = {
                        showBatchRename = true
                        selectionMenu = false
                    },
                    onInspect = {
                        selectionPane.selectedEntries.firstOrNull()?.let(vm::inspect)
                        selectionMenu = false
                    },
                    onShare = {
                        vm.share(selectionPane.selectedEntries)
                        selectionMenu = false
                    },
                )
            }
        } else {
            BrowserTopBar(
                secondary = activeSecondary,
                vm = vm,
                grid = vm.gridFor(activePane.location),
                onGrid = { vm.folderGrid(!vm.gridFor(activePane.location)) },
                onMenu = onOpenDrawer,
                onMore = { showOverflow = true },
            ) {
                BrowserOverflowMenu(
                    expanded = showOverflow,
                    onDismiss = { showOverflow = false },
                    onNewFolder = {
                        newFolderSecondary = vm.dualPane && vm.activePaneSecondary
                        showNewFolder = true
                        showOverflow = false
                    },
                    onNewFile = {
                        newFileSecondary = vm.dualPane && vm.activePaneSecondary
                        showNewFile = true
                        showOverflow = false
                    },
                    onNewTab = { vm.addTab(); showOverflow = false },
                    onRefresh = { vm.refreshPane(activeSecondary); showOverflow = false },
                    onStack = { showOverflow = false; stack = true },
                    onUndo = { showOverflow = false; undo = true },
                    onSort = { showOverflow = false; showSort = true },
                    onFilter = { showOverflow = false; filterMenu = true },
                    onSelectAll = {
                        vm.selectAll(secondaryPane = vm.dualPane && vm.activePaneSecondary)
                        showOverflow = false
                    },
                    onBookmark = { vm.addCurrentBookmark(vm.activePaneSecondary); showOverflow = false },
                    onAnalyze = { vm.pane(vm.activePaneSecondary).location?.let(vm::analyze); showOverflow = false },
                    onOrganize = { vm.openOrganizer(vm.pane(vm.activePaneSecondary).location); showOverflow = false },
                    onCleanup = { vm.openCleanup(vm.pane(vm.activePaneSecondary).location); showOverflow = false },
                    onHidden = { vm.updateShowHidden(!vm.showHidden); showOverflow = false },
                    onGrid = { vm.folderGrid(!vm.gridFor(activePane.location)); showOverflow = false },
                    onSettings = { vm.onSettings(); showOverflow = false },
                    hidden = vm.showHidden,
                    grid = vm.gridFor(activePane.location),
                )
                FilterMenu(
                    expanded = filterMenu,
                    selectedKind = filterKind,
                    onDismiss = { filterMenu = false },
                    onSelect = { kind ->
                        filterKindName = kind?.name
                        filterMenu = false
                    },
                )
                SortMenu(
                    expanded = showSort,
                    onDismiss = { showSort = false },
                    sort = vm.sortFor(activePane.location),
                    onSort = vm::setSort,
                    onReset = {
                        activePane.location?.let(vm.workspace::resetView)
                        vm.refreshPane(activeSecondary)
                        if (vm.pane(!activeSecondary).location == activePane.location) vm.refreshPane(!activeSecondary)
                        showSort = false
                    },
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

        val columns = fileGridColumns()
        val pagerState = rememberPagerState(
            initialPage = if (vm.activePaneSecondary) 1 else 0,
            pageCount = { 2 },
        )
        LaunchedEffect(pagerState.currentPage) {
            vm.setActiveWindow(pagerState.currentPage == 1)
        }
        LaunchedEffect(activeSecondary) {
            val target = if (activeSecondary) 1 else 0
            if (pagerState.currentPage != target) {
                if (reduceTransitions) pagerState.scrollToPage(target) else pagerState.animateScrollToPage(target)
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            val preview = Modifier.folderBackPreview(vm, activePane.location, activeSecondary, activePane.selection.isEmpty() && !dragDropActive)
            HorizontalPager(
                state = pagerState,
                userScrollEnabled = !dragDropActive,
                modifier = Modifier.fillMaxSize().then(preview),
                beyondViewportPageCount = 1,
            ) { page ->
                val pageSecondary = page == 1
                PaneView(
                    vm = vm,
                    secondary = pageSecondary,
                    handlers = if (pageSecondary) secondaryHandlers else handlers,
                    filterKind = filterKind,
                    gridColumns = columns,
                    onNewFolder = { newFolderSecondary = pageSecondary; showNewFolder = true },
                    onNewFile = { newFileSecondary = pageSecondary; showNewFile = true },
                    onDragActive = { dragDropActive = it; if (!it) cancelDragDrop = false },
                    cancelDragRequested = { cancelDragDrop },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            if (dragDropActive) {
                ClayFab(
                    icon = Icons.Outlined.Close,
                    contentDescription = "Cancel drag and drop",
                    onClick = { cancelDragDrop = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 92.dp),
                )
            }
        }
    }

    if (showSheet) {
        ClayBottomSheet(onDismissRequest = { showSheet = false }) {
            NewSheet(
                hasClipboard = vm.clipboard != null,
                onNewFolder = { showSheet = false; newFolderSecondary = sheetSecondary; showNewFolder = true },
                onNewFile = { showSheet = false; newFileSecondary = sheetSecondary; showNewFile = true },
                onPaste = { showSheet = false; requestPaste(sheetSecondary) },
                onBookmark = { showSheet = false; vm.addCurrentBookmark(sheetSecondary) },
                onAnalyze = {
                    showSheet = false
                    vm.pane(sheetSecondary).location?.let(vm::analyze)
                },
                onSelectAll = { showSheet = false; vm.selectAll(sheetSecondary) },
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
            onConfirm = { newName ->
                scope.launch {
                    if (vm.hasRenameConflict(target.entry, newName)) {
                        renameConflict = RenameConflict(target, newName)
                    } else {
                        vm.rename(target.entry, newName, target.secondaryPane)
                        renameTarget = null
                    }
                }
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
            onConfirm = { pattern -> vm.batchRename(selectionPane.selectedEntries, pattern); showBatchRename = false },
            onDismiss = { showBatchRename = false },
        )
    }
    deleteTarget?.let { target ->
        DeleteFilesDialog(
            count = target.entries.size,
            allowTrash = vm.recycleBin() && !target.forever,
            onDismiss = { deleteTarget = null },
            onConfirm = { permanent ->
                vm.delete(target.entries, permanently = permanent, secondaryPane = target.secondaryPane)
            },
        )
    }
    passwordTarget?.let { entry ->
        AnatejInputDialog(
            title = "Archive password",
            label = "Password",
            password = true,
            onConfirm = { vm.requestExtraction(entry, it); passwordTarget = null },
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
    renameConflict?.let { conflict ->
        AlertDialog(
            onDismissRequest = { renameConflict = null; renameTarget = null },
            containerColor = SurfaceRaised,
            title = { Text("Name already exists", color = TextPrimary) },
            text = {
                Text(
                    "An item named \"" + conflict.newName + "\" already exists. Choose how to rename " + conflict.target.entry.name + ".",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        vm.rename(conflict.target.entry, conflict.newName, conflict.target.secondaryPane, ConflictPolicy.KEEP_BOTH)
                        renameConflict = null; renameTarget = null
                    }) { Text("Keep both", color = Gold) }
                    TextButton(onClick = {
                        vm.rename(conflict.target.entry, conflict.newName, conflict.target.secondaryPane, ConflictPolicy.REPLACE)
                        renameConflict = null; renameTarget = null
                    }) { Text("Replace", color = Rose) }
                    TextButton(onClick = { renameConflict = null; renameTarget = null }) { Text("Skip", color = TextMuted) }
                }
            },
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
                    if (request.canMerge) Text("Merge combines folders and keeps conflicting files as separate copies.", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    request.names.take(4).forEach { Text(it, color = TextPrimary, style = MaterialTheme.typography.bodySmall) }
                    if (request.names.size > 4) Text("and " + (request.names.size - 4) + " more…", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (request.canMerge) {
                        TextButton(onClick = { vm.paste(request.secondaryPane, ConflictPolicy.MERGE); conflictRequest = null }) { Text("Merge", color = Gold) }
                    }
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

@Composable
internal fun DeleteFilesDialog(
    count: Int,
    allowTrash: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Boolean) -> Unit,
) {
    var skipTrash by remember(allowTrash) { mutableStateOf(false) }
    val permanent = !allowTrash || skipTrash
    val items = if (count == 1) "1 item" else "$count items"
    com.anatej.filemanager.ui.ClayDialog(
        title = if (permanent) "Delete $items forever?" else "Move $items to the recycle bin?",
        message = if (permanent) "This cannot be undone." else "You can restore deleted items from the recycle bin.",
        confirmLabel = if (permanent) "Delete forever" else "Move to bin",
        dismissLabel = "Cancel",
        destructive = permanent,
        onConfirm = { onConfirm(permanent) },
        onDismissRequest = onDismiss,
    ) {
        if (allowTrash) {
            Row(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                    .toggleable(skipTrash, role = Role.Switch) { skipTrash = it }.heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Skip recycle bin", Modifier.weight(1f), color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                com.anatej.filemanager.ui.ToggleTrack(skipTrash)
            }
        }
    }
}

@Composable
private fun BrowserTopBar(
    secondary: Boolean,
    vm: FileManagerViewModel,
    grid: Boolean,
    onGrid: () -> Unit,
    onMenu: () -> Unit,
    onMore: () -> Unit,
    menuContent: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
            .clip(MaterialTheme.shapes.large).dockFinish().padding(vertical = 4.dp)
            .heightIn(min = maxOf(48.dp, 40.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMenu) {
            Icon(Icons.Outlined.Menu, "Menu", tint = Color.White)
        }
        val clip = vm.clipboard
        val location = vm.pane(secondary).location
        var showPlaces by remember(secondary) { mutableStateOf(false) }
        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(MaterialTheme.shapes.small)
                .clickable(onClickLabel = "Change storage") { showPlaces = true },
                verticalArrangement = Arrangement.Center) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(location?.let(vm::locationTitle) ?: "Files", color = Color.White,
                        style = MaterialTheme.typography.titleSmall, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                    Icon(Icons.Outlined.ExpandMore, null, tint = Signal, modifier = Modifier.size(18.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (clip != null) {
                        Icon(if (clip.move) Icons.Outlined.ContentCut else Icons.Outlined.ContentCopy,
                            if (clip.move) "Cut" else "Copy", tint = Signal, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(5.dp))
                    }
                    if (clip == null) FolderTrail(vm, location, secondary)
                    else Text(if (clip.entries.size == 1) clip.entries.first().name else "${clip.entries.size} items",
                        color = Signal, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            DropdownMenu(
                expanded = showPlaces,
                onDismissRequest = { showPlaces = false },
                containerColor = SurfaceRaised,
            ) {
                val recent = vm.recentKeys.mapNotNull { Location.fromKey(it) }.filter { it != location }.take(5)
                if (recent.isNotEmpty()) {
                    Text("Recent folders", color = TextMuted, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                    recent.forEach { place ->
                        MenuItem(Icons.Outlined.History, vm.locationTitle(place), {
                            showPlaces = false
                            vm.openLocation(place, secondaryPane = secondary)
                        })
                    }
                    ThinMenuDivider()
                }
                Text("Storage", color = TextMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                vm.volumes.forEach { volume ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(volume.name, color = TextPrimary, style = MaterialTheme.typography.bodyMedium)
                                Text(formatBytes(volume.freeBytes) + " free", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                            }
                        },
                        leadingIcon = { Icon(Icons.Outlined.Storage, null, tint = Gold) },
                        onClick = {
                            showPlaces = false
                            vm.openLocation(volume.location, secondaryPane = secondary)
                        },
                    )
                }
                if (vm.bookmarks.isNotEmpty()) {
                    ThinMenuDivider()
                    Text("Bookmarks", color = TextMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                    vm.bookmarks.forEach { bookmark ->
                        DropdownMenuItem(
                            text = { Text(bookmark.label, color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Outlined.BookmarkBorder, null, tint = Gold) },
                            onClick = {
                                showPlaces = false
                                Location.fromKey(bookmark.key)?.let { vm.openLocation(it, secondaryPane = secondary) }
                            },
                        )
                    }
                }
                if (vm.cloudFolders.isNotEmpty()) {
                    ThinMenuDivider()
                    vm.cloudFolders.forEach { cloud ->
                        DropdownMenuItem(
                            text = { Text(cloud.label, color = TextPrimary) },
                            leadingIcon = { Icon(Icons.Outlined.Cloud, null, tint = Gold) },
                            onClick = {
                                showPlaces = false
                                vm.openLocation(Location.Saf(cloud.treeUri, cloud.label), secondaryPane = secondary)
                            },
                        )
                    }
                }
            }
        }
        IconButton(onClick = { vm.navigateUp(secondaryPane = secondary) }) {
            Icon(Icons.Outlined.ArrowUpward, "Up", tint = Color.White)
        }
        if (clip != null) {
            IconButton(onClick = vm::clearClipboard) {
                Icon(Icons.Outlined.Close, "Clear clipboard", tint = Signal)
            }
        } else {
            IconButton(onClick = onGrid) {
                Icon(if (grid) Icons.AutoMirrored.Outlined.ViewList else Icons.Outlined.GridView,
                    if (grid) "List view" else "Grid view", tint = Color.White)
            }
        }
        Box {
            IconButton(onClick = onMore) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "More", tint = Color.White)
            }
            menuContent()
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
    menuContent: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp)
            .clip(MaterialTheme.shapes.large).dockFinish().padding(vertical = 4.dp)
            .heightIn(min = maxOf(48.dp, 40.dp * androidx.compose.ui.platform.LocalDensity.current.fontScale)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose) { Icon(Icons.Outlined.Close, "Clear selection", tint = Color.White) }
        Text("$count", color = Signal, style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        IconButton(onClick = onSelectAll) { Icon(Icons.Outlined.SelectAll, "Select all", tint = Color.White) }
        TransferShortcut(Icons.Outlined.ContentCopy, "Copy", onCopy)
        TransferShortcut(Icons.Outlined.ContentCut, "Cut", onCut)
        IconButton(onClick = onDelete) { Icon(Icons.Outlined.Delete, "Delete", tint = Color(0xFFFFA7B6)) }
        Box {
            IconButton(onClick = onMore) { Icon(Icons.Outlined.MoreVert, "More", tint = Color.White) }
            menuContent()
        }
    }
}

@Composable
private fun TransferShortcut(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, label, tint = Signal, modifier = Modifier.size(22.dp))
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
    onNewTab: () -> Unit,
    onRefresh: () -> Unit,
    onStack: () -> Unit,
    onUndo: () -> Unit,
    onSort: () -> Unit,
    onFilter: () -> Unit,
    onSelectAll: () -> Unit,
    onBookmark: () -> Unit,
    onAnalyze: () -> Unit,
    onOrganize: () -> Unit,
    onCleanup: () -> Unit,
    onHidden: () -> Unit,
    onGrid: () -> Unit,
    onSettings: () -> Unit,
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
        MenuItem(Icons.Outlined.ContentPaste, "Clipboard", onStack)
        MenuItem(Icons.Outlined.History, "Undo history", onUndo)
        MenuItem(Icons.Outlined.Add, "New tab", onNewTab)
        MenuItem(Icons.Outlined.Refresh, "Refresh", onRefresh)
        MenuItem(Icons.AutoMirrored.Outlined.Sort, "Sort files…", onSort)
        MenuItem(Icons.Outlined.FilterList, "Filter by type", onFilter)
        MenuItem(Icons.Outlined.SelectAll, "Select all", onClick = onSelectAll)
        MenuItem(Icons.Outlined.BookmarkAdd, "Bookmark this folder", onClick = onBookmark)
        MenuItem(Icons.Outlined.BarChart, "Analyze this folder", onClick = onAnalyze)
        MenuItem(Icons.AutoMirrored.Outlined.Rule, "Organize this folder", onClick = onOrganize)
        MenuItem(Icons.Outlined.CleaningServices, "Clean up this folder", onClick = onCleanup)
        ThinMenuDivider()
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
private fun FilterMenu(
    expanded: Boolean,
    selectedKind: EntryKind?,
    onDismiss: () -> Unit,
    onSelect: (EntryKind?) -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(
            "FILTER BY TYPE",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
        DropdownMenuItem(
            text = { Text("All types", color = TextPrimary) },
            leadingIcon = { Icon(Icons.Outlined.FilterList, null, tint = if (selectedKind == null) Gold else TextMuted) },
            trailingIcon = { if (selectedKind == null) Icon(Icons.Outlined.Check, null, tint = Gold) },
            onClick = { onSelect(null) },
        )
        EntryKind.entries.filter { it != EntryKind.OTHER }.forEach { kind ->
            DropdownMenuItem(
                text = { Text(kind.name.lowercase().replaceFirstChar { it.uppercase() }, color = TextPrimary) },
                leadingIcon = { Icon(Icons.Outlined.FilterList, null, tint = if (selectedKind == kind) Gold else TextMuted) },
                trailingIcon = { if (selectedKind == kind) Icon(Icons.Outlined.Check, null, tint = Gold) },
                onClick = { onSelect(kind) },
            )
        }
    }
}

@Composable
private fun SortMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    sort: SortSpec,
    onSort: (SortSpec) -> Unit,
    onReset: () -> Unit,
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
            text = { Text("Reset folder layout", color = Gold) },
            onClick = onReset,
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

private fun Modifier.listDragSelect(
    vm: FileManagerViewModel,
    secondary: Boolean,
    entries: List<FileEntry>,
    state: LazyListState,
    onHaptic: () -> Unit,
    actionLabel: String,
    onHoldTarget: (String?) -> Unit,
    onDragStatus: (String?) -> Unit,
    onDragActive: (Boolean) -> Unit,
    isCancelRequested: () -> Boolean,
    onDragPosition: (List<FileEntry>, Offset?) -> Unit,
    onDrop: (List<FileEntry>, Location) -> Unit,
): Modifier = selectionDrag(vm, secondary, entries, onHaptic, actionLabel, onHoldTarget, onDragStatus, onDragActive, isCancelRequested, onDragPosition, onDrop) { position ->
    entryAtListOffset(state, entries, position)
}

private fun Modifier.gridDragSelect(
    vm: FileManagerViewModel,
    secondary: Boolean,
    entries: List<FileEntry>,
    state: LazyGridState,
    onHaptic: () -> Unit,
    actionLabel: String,
    onHoldTarget: (String?) -> Unit,
    onDragStatus: (String?) -> Unit,
    onDragActive: (Boolean) -> Unit,
    isCancelRequested: () -> Boolean,
    onDragPosition: (List<FileEntry>, Offset?) -> Unit,
    onDrop: (List<FileEntry>, Location) -> Unit,
): Modifier = selectionDrag(vm, secondary, entries, onHaptic, actionLabel, onHoldTarget, onDragStatus, onDragActive, isCancelRequested, onDragPosition, onDrop) { position ->
    entryAtGridOffset(state, entries, position)
}

/**
 * Long-press starts selection, then any items crossed while the finger stays
 * down are added. The gesture is observed on the Initial pass so scroll and
 * click handling remain untouched until the long press actually completes.
 */
private fun Modifier.selectionDrag(
    vm: FileManagerViewModel,
    secondary: Boolean,
    entries: List<FileEntry>,
    onHaptic: () -> Unit,
    actionLabel: String,
    onHoldTarget: (String?) -> Unit,
    onDragStatus: (String?) -> Unit,
    onDragActive: (Boolean) -> Unit,
    isCancelRequested: () -> Boolean,
    onDragPosition: (List<FileEntry>, Offset?) -> Unit,
    onDrop: (List<FileEntry>, Location) -> Unit,
    entryAt: (Offset) -> FileEntry?,
): Modifier = pointerInput(vm, secondary, entries) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val early = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: return@withTimeoutOrNull false
                if (!change.pressed || change.isConsumed || event.changes.size > 1) return@withTimeoutOrNull false
                if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) {
                    return@withTimeoutOrNull false
                }
            }
            @Suppress("UNREACHABLE_CODE")
            false
        }
        if (early != null) return@awaitEachGesture

        val start = entryAt(down.position) ?: return@awaitEachGesture
        onHaptic()
        var lastKey = start.location.key
        var lastPointer = down.position
        fun selectPath(to: Offset) {
            val distance = (to - lastPointer).getDistance()
            val steps = (distance / 24.dp.toPx()).toInt().coerceIn(1, 24)
            for (step in 1..steps) {
                val fraction = step.toFloat() / steps.toFloat()
                val position = Offset(
                    lastPointer.x + (to.x - lastPointer.x) * fraction,
                    lastPointer.y + (to.y - lastPointer.y) * fraction,
                )
                val entry = entryAt(position) ?: continue
                if (entry.location.key != lastKey) {
                    lastKey = entry.location.key
                    if (entry.location.key !in vm.pane(secondary).selection) {
                        vm.toggleSelection(entry, secondary)
                    }
                }
            }
            lastPointer = to
        }
        if (start.location.key !in vm.pane(secondary).selection) {
            vm.toggleSelection(start, secondary)
        }
        val holdStart = System.nanoTime()
        var holding = true
        var dragging = false
        var dragEntries = emptyList<FileEntry>()
        var lastTarget: Location? = null
        onHoldTarget(start.location.key)
        while (true) {
            if (dragging && isCancelRequested()) {
                lastTarget = null
                break
            }
            val event = if (holding) {
                val elapsed = (System.nanoTime() - holdStart) / 1_000_000L
                val remaining = (450L - elapsed).coerceAtLeast(1L)
                withTimeoutOrNull(remaining) { awaitPointerEvent(PointerEventPass.Initial) }
            } else {
                awaitPointerEvent(PointerEventPass.Initial)
            }
            if (event == null) {
                holding = false
                dragging = true
                onHoldTarget(null)
                onDragActive(true)
                dragEntries = vm.pane(secondary).selectedEntries
                onDragPosition(dragEntries, down.position)
                onDragStatus(null)
                continue
            }
            val change = event.changes.firstOrNull { it.id == down.id } ?: break
            change.consume()
            if (!change.pressed) break
            val moved = (change.position - down.position).getDistance() > viewConfiguration.touchSlop
            if (holding) {
                if (moved) {
                    holding = false
                    onHoldTarget(null)
                    selectPath(change.position)
                    continue
                }
                continue
            }
            if (dragging) {
                onDragPosition(dragEntries, change.position)
                val edge = 32.dp.toPx()
                val opposite = if (secondary) change.position.x < edge else change.position.x > size.width - edge
                val sourceKey = vm.pane(secondary).location?.key
                val draggedKeys = dragEntries.map { it.location.key }.toSet()
                val folderOver = if (!opposite) {
                    entryAt(change.position)?.takeIf {
                        it.isDirectory && it.location.key !in draggedKeys
                    }
                } else null
                val target = if (opposite) vm.pane(!secondary).location else folderOver?.location
                if (target != null && target.key != sourceKey) {
                    lastTarget = target
                    onDragStatus("→ " + vm.locationTitle(target))
                } else {
                    lastTarget = null
                    onDragStatus(null)
                }
                continue
            }
            selectPath(change.position)
        }
        onHoldTarget(null)
        onDragStatus(null)
        onDragPosition(emptyList(), null)
        onDragActive(false)
        if (dragging) {
            lastTarget?.let { onDrop(dragEntries, it) }
        }
    }
}

private fun entryAtListOffset(
    state: LazyListState,
    entries: List<FileEntry>,
    position: Offset,
): FileEntry? {
    val y = position.y
    val info = state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
        y >= item.offset && y <= item.offset + item.size
    } ?: return null
    return entries.getOrNull(info.index)
}

private fun entryAtGridOffset(
    state: LazyGridState,
    entries: List<FileEntry>,
    position: Offset,
): FileEntry? {
    val x = position.x
    val y = position.y
    val info = state.layoutInfo.visibleItemsInfo.firstOrNull { item ->
        x >= item.offset.x && x <= item.offset.x + item.size.width &&
            y >= item.offset.y && y <= item.offset.y + item.size.height
    } ?: return null
    return entries.getOrNull(info.index)
}

@Composable
private fun Modifier.holdRipple(active: Boolean): Modifier {
    if (LocalClayReducedMotion.current) return this
    val holdColor = Gold
    val progress = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(450, easing = LinearEasing))
        } else {
            progress.snapTo(0f)
        }
    }
    return drawWithContent {
        drawContent()
        val p = progress.value
        if (p > 0f) {
            val maxRadius = maxOf(size.width, size.height) * 0.72f
            drawCircle(
                color = holdColor.copy(alpha = 0.30f * (1f - p)),
                radius = maxRadius * p,
                style = Stroke(width = 3.dp.toPx()),
            )
            drawCircle(
                color = holdColor.copy(alpha = 0.12f * (1f - p)),
                radius = maxRadius * p * 0.65f,
            )
        }
    }
}


@Composable
private fun PaneView(
    vm: FileManagerViewModel,
    secondary: Boolean,
    handlers: FileHandlers,
    filterKind: EntryKind?,
    gridColumns: Int,
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
    modifier: Modifier = Modifier,
    onDragActive: (Boolean) -> Unit = {},
    cancelDragRequested: () -> Boolean = { false },
) {
    val pane = vm.pane(secondary)
    val haptics = LocalHapticFeedback.current
    val reducedMotion = LocalClayReducedMotion.current
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val hapticLongPress = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
    var holdTargetKey by remember { mutableStateOf<String?>(null) }
    var dragStatus by remember { mutableStateOf<String?>(null) }
    var dragGhostEntries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var dragGhostPosition by remember { mutableStateOf<Offset?>(null) }
    var listOrigin by remember { mutableStateOf(Offset.Zero) }
    var pendingDrop by remember { mutableStateOf<Pair<List<FileEntry>, Location>?>(null) }
    LaunchedEffect(dragStatus) {
        if (dragStatus != null) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }
    val dragActionLabel = if (vm.dragDropMove) "Move" else "Copy"
    val visibleEntries = pane.entries.filter { filterKind == null || it.kind == filterKind }
    val useGrid = vm.gridFor(pane.location)
    var opening by remember { mutableStateOf<Pair<Location, TransformOrigin>?>(null) }
    val origin = opening?.takeIf { it.first == pane.location }?.second
    val anchors = remember { linkedMapOf<Location, String>() }
    fun enterFolder(entry: FileEntry) {
        val key = entry.location.key
        val pivot = if (useGrid) {
            val layout = gridState.layoutInfo
            layout.visibleItemsInfo.find { it.key == key }?.let {
                TransformOrigin(
                    ((it.offset.x + it.size.width * .5f) / layout.viewportSize.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                    ((it.offset.y + it.size.height * .5f) / layout.viewportSize.height.coerceAtLeast(1)).coerceIn(0f, 1f),
                )
            }
        } else {
            val layout = listState.layoutInfo
            layout.visibleItemsInfo.find { it.key == key }?.let {
                TransformOrigin(.1f, ((it.offset + it.size * .5f) / layout.viewportSize.height.coerceAtLeast(1)).coerceIn(0f, 1f))
            }
        }
        opening = pivot?.let { entry.location to it }
        val top = if (useGrid) gridState.firstVisibleItemIndex else listState.firstVisibleItemIndex
        val anchor = visibleEntries.getOrNull(top)
        if (pane.location != null && anchor != null) {
            anchors[pane.location] = anchor.location.key
            if (anchors.size > 32) anchors.remove(anchors.keys.first())
        }
        vm.openLocation(entry.location, secondaryPane = secondary)
    }
    var lastLocation by remember { mutableStateOf(pane.location) }
    var lastGrid by remember { mutableStateOf(useGrid) }
    LaunchedEffect(pane.location, useGrid, pane.loading) {
        if (pane.loading && pane.entries.isEmpty()) return@LaunchedEffect
        if (lastLocation != pane.location || lastGrid != useGrid) {
            val index = if (lastLocation != pane.location) {
                val key = anchors.remove(pane.location)
                if (key == null) 0 else visibleEntries.indexOfFirst { it.location.key == key }.coerceAtLeast(0)
            }
                else if (useGrid) listState.firstVisibleItemIndex else gridState.firstVisibleItemIndex
            if (useGrid) gridState.requestScrollToItem(index) else listState.requestScrollToItem(index)
            lastLocation = pane.location
            lastGrid = useGrid
        }
    }
    val latestEntries by androidx.compose.runtime.rememberUpdatedState(visibleEntries)
    val touches = Modifier.browseGestures(vm, secondary, pane.location, useGrid) { point ->
        if (useGrid) entryAtGridOffset(gridState, latestEntries, point) == null
        else entryAtListOffset(listState, latestEntries, point) == null
    }
    Column(modifier.then(touches)) {
        if (!pane.loading || pane.entries.isEmpty()) Spacer(Modifier.height(2.dp))
        else {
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
                            }
                        }
                    } else null,
                )
            }

            useGrid -> {
                val columns = gridColumns.coerceAtLeast(1)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    modifier = Modifier.fillMaxSize().folderEntrance(pane.location, origin)
                        .onGloballyPositioned { listOrigin = it.positionInParent() }
                        .gridDragSelect(vm, secondary, visibleEntries, gridState, hapticLongPress, dragActionLabel, { holdTargetKey = it }, { dragStatus = it }, onDragActive, cancelDragRequested, { entries, pos -> dragGhostEntries = entries; dragGhostPosition = pos }) { entries, target -> pendingDrop = entries to target },
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 132.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visibleEntries, key = { it.location.key }) { entry ->
                        Box(if (reducedMotion) Modifier else Modifier.animateItem()) {
                            GridTile(
                                entry = entry,
                                selected = entry.location.key in pane.selection,
                                selectionMode = pane.selection.isNotEmpty(),
                                holdActive = holdTargetKey == entry.location.key,
                                handlers = handlers,
                                onOpen = {
                                    if (pane.selection.isNotEmpty()) {
                                        vm.toggleSelection(entry, secondary)
                                    } else if (entry.isDirectory) {
                                        enterFolder(entry)
                                    } else {
                                        vm.openEntry(entry)
                                    }
                                },
                                onToggle = {
                                    hapticLongPress()
                                    if (entry.location.key !in vm.pane(secondary).selection) {
                                        vm.toggleSelection(entry, secondary)
                                    }
                                },
                            )
                        }
                    }
                }
            }

            else -> {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize().folderEntrance(pane.location, origin)
                        .onGloballyPositioned { listOrigin = it.positionInParent() }
                        .listDragSelect(vm, secondary, visibleEntries, listState, hapticLongPress, dragActionLabel, { holdTargetKey = it }, { dragStatus = it }, onDragActive, cancelDragRequested, { entries, pos -> dragGhostEntries = entries; dragGhostPosition = pos }) { entries, target -> pendingDrop = entries to target },
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 132.dp),
                    verticalArrangement = Arrangement.spacedBy(vm.workspace.gap.dp),
                ) {
                    items(visibleEntries, key = { it.location.key }) { entry ->
                        Box(if (reducedMotion) Modifier else Modifier.animateItem()) {
                            ThemedFileRow(
                                entry = entry,
                                selected = entry.location.key in pane.selection,
                                selectionMode = pane.selection.isNotEmpty(),
                                holdActive = holdTargetKey == entry.location.key,
                                handlers = handlers,
                                density = vm.rowDensity,
                                onOpen = {
                                    if (pane.selection.isNotEmpty()) {
                                        vm.toggleSelection(entry, secondary)
                                    } else if (entry.isDirectory) {
                                        enterFolder(entry)
                                    } else {
                                        vm.openEntry(entry)
                                    }
                                },
                                onToggle = {
                                    hapticLongPress()
                                    if (entry.location.key !in vm.pane(secondary).selection) {
                                        vm.toggleSelection(entry, secondary)
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
        dragGhostPosition?.let { position ->
            val first = dragGhostEntries.firstOrNull()
            if (first != null) {
                Popup(
                    offset = IntOffset(
                        (listOrigin.x + position.x + 18f).roundToInt(),
                        (listOrigin.y + position.y - 82f).roundToInt(),
                    ),
                    properties = PopupProperties(focusable = false, clippingEnabled = false),
                ) {
                    Row(
                        Modifier.clip(MaterialTheme.shapes.medium)
                            .background(SurfaceRaised)
                            .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FileGlyph(first, 34.dp)
                        Spacer(Modifier.width(9.dp))
                        Column {
                            Text(first.name, color = TextPrimary, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                            Text(
                                dragStatus ?: if (dragGhostEntries.size > 1) dragGhostEntries.size.toString() + " items" else dragActionLabel,
                                color = TextMuted,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
        pendingDrop?.let { (entries, target) ->
            AlertDialog(
                onDismissRequest = { pendingDrop = null },
                containerColor = SurfaceRaised,
                shape = MaterialTheme.shapes.large,
                title = { Text("Move or copy?", color = TextPrimary) },
                text = {
                    Text(
                        "Send " + entries.size + " item(s) to " + vm.locationTitle(target) + "?",
                        color = TextSecondary,
                    )
                },
                confirmButton = {
                    Row {
                        TextButton(onClick = {
                            vm.dragDrop(entries, target, secondary, move = true)
                            vm.clearSelection(secondary)
                            pendingDrop = null
                        }) { Text("Move", color = Gold) }
                        TextButton(onClick = {
                            vm.dragDrop(entries, target, secondary, move = false)
                            vm.clearSelection(secondary)
                            pendingDrop = null
                        }) { Text("Copy", color = Gold) }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDrop = null }) { Text("Cancel", color = TextMuted) }
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ThemedFileRow(
    entry: FileEntry,
    selected: Boolean,
    selectionMode: Boolean,
    holdActive: Boolean,
    handlers: FileHandlers,
    density: RowDensity,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    val w = LocalWorkspace.current
    val thumb = (w?.thumbnail ?: 42).dp
    val tag = w?.decorations?.get(entry.location.key)?.tag.orEmpty()
    val divider = OutlineSoft.copy(.54f)
    val highlight by androidx.compose.animation.core.animateFloatAsState(
        if (selected) 1f else 0f,
        if (LocalClayReducedMotion.current) androidx.compose.animation.core.snap() else androidx.compose.animation.core.tween(160),
        label = "selection",
    )
    val base = Modifier
        .fillMaxWidth()
        .background(Gold.copy(alpha = highlight * .12f), MaterialTheme.shapes.medium)
        .drawBehind {
            drawLine(divider, Offset((thumb + 24.dp).toPx(), size.height - 1f), Offset(size.width, size.height - 1f))
        }
        .holdRipple(holdActive)
        .semantics { stateDescription = if (selected) "Selected" else "Not selected" }
        .combinedClickable(onClick = onOpen, onLongClick = onToggle)
        .heightIn(min = if (density == RowDensity.COMPACT) 52.dp else 60.dp)
        .padding(horizontal = 12.dp, vertical = if (density == RowDensity.COMPACT) 5.dp else 9.dp)

    Row(modifier = base, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(thumb)) {
            FileGlyph(entry, thumb)
            if (selectionMode) {
                Icon(if (selected) Icons.Outlined.CheckBox else Icons.Outlined.CheckBoxOutlineBlank,
                    contentDescription = null, tint = if (selected) Gold else TextMuted,
                    modifier = Modifier.align(Alignment.BottomEnd).size(20.dp)
                        .background(SurfaceRaised, MaterialTheme.shapes.extraSmall))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                color = if (selected) Gold else TextPrimary,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(if (tag.isBlank()) meta(entry) else "#$tag  ·  " + meta(entry), color = TextMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
    holdActive: Boolean,
    handlers: FileHandlers,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
) {
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .holdRipple(holdActive)
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
        onClick = onOpen,
        onLongClick = onToggle,
        selected = selected,
        elevation = 6.dp,
        contentPadding = PaddingValues(10.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Box(Modifier.heightIn(min = 48.dp)) { FileGlyph(entry, ((LocalWorkspace.current?.thumbnail ?: 42) + 6).dp) }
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
            LocalWorkspace.current?.decorations?.get(entry.location.key)?.tag?.takeIf { it.isNotBlank() }?.let { "#$it" } ?: meta(entry),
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
    Box {
        IconButton(onClick = { showActions = true }, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Outlined.MoreVert, "Actions for " + entry.name, tint = TextMuted)
        }
        if (showActions) {
            ClayBottomSheet(onDismissRequest = { showActions = false }) {
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding()
                        .verticalScroll(rememberScrollState())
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
                    Row(Modifier.fillMaxWidth().arrive().clip(MaterialTheme.shapes.medium).background(Ink),
                        horizontalArrangement = Arrangement.SpaceEvenly) {
                        TransferShortcut(Icons.Outlined.Visibility, "Quick Look") { showActions = false; handlers.preview(entry) }
                        TransferShortcut(Icons.Outlined.ContentCopy, "Copy") { showActions = false; handlers.copy(entry) }
                        TransferShortcut(Icons.Outlined.ContentCut, "Cut") { showActions = false; handlers.cut(entry) }
                        TransferShortcut(Icons.Outlined.DriveFileRenameOutline, "Rename") { showActions = false; handlers.rename(entry) }
                        if (!entry.isDirectory) {
                            TransferShortcut(Icons.Outlined.Share, "Share") { showActions = false; handlers.share(entry) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (entry.isDirectory) {
                        SheetAction(Icons.Outlined.Palette, "Customize folder") { showActions = false; handlers.decorate(entry) }
                    }
                    SheetAction(Icons.AutoMirrored.Outlined.OpenInNew, "Open") { showActions = false; handlers.open(entry) }
                    if (!entry.isDirectory) {
                        SheetAction(Icons.AutoMirrored.Outlined.OpenInNew, "Open with…") { showActions = false; handlers.openWith(entry) }
                    }
                    if (entry.kind == EntryKind.ARCHIVE) {
                        SheetAction(Icons.Outlined.Archive, "Extract here") { showActions = false; handlers.extract(entry) }
                    }
                    if (!entry.isDirectory) {
                        SheetAction(Icons.Outlined.Security, "Checksum (SHA-256)") { showActions = false; handlers.checksum(entry) }
                        if (com.anatej.filemanager.core.FileCrypto.isEncrypted(entry.name)) {
                            SheetAction(Icons.Outlined.LockOpen, "Decrypt…") { showActions = false; handlers.decrypt(entry) }
                        } else {
                            SheetAction(Icons.Outlined.Lock, "Encrypt…") { showActions = false; handlers.encrypt(entry) }
                        }
                    }
                    SheetAction(Icons.Outlined.Archive, "Compress to ZIP") { showActions = false; handlers.compress(entry) }
                    SheetAction(Icons.Outlined.Info, "Properties") { showActions = false; handlers.properties(entry) }
                    SheetAction(Icons.Outlined.Description, "Copy path") { showActions = false; handlers.copyPath(entry) }
                    SheetAction(Icons.Outlined.Delete, "Delete", destructive = true) { showActions = false; handlers.delete(entry, false) }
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
    onAnalyze: () -> Unit,
    onSelectAll: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp)
            .padding(bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SectionLabel("Create and add")
        Spacer(Modifier.height(8.dp))
        SheetAction(Icons.Outlined.CreateNewFolder, "New folder", onClick = onNewFolder)
        SheetAction(Icons.AutoMirrored.Outlined.NoteAdd, "New file", onClick = onNewFile)
        if (hasClipboard) {
            IconButton(onClick = onPaste) { Icon(Icons.Outlined.ContentPaste, "Paste", tint = Gold) }
        }
        SheetAction(Icons.Outlined.BookmarkAdd, "Bookmark this folder", onClick = onBookmark)
        SheetAction(Icons.Outlined.SelectAll, "Select all", onClick = onSelectAll)
        SheetAction(Icons.Outlined.BarChart, "Analyze this folder", onClick = onAnalyze)
    }
}

@Composable
private fun SheetAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .heightIn(min = 48.dp)
            .padding(horizontal = 6.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(Gold.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (destructive) Rose else Gold, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.titleSmall)
        }
    }
}

private fun meta(entry: FileEntry): String =
    if (entry.isDirectory) "Folder · ${formatShortDate(entry.lastModified)}"
    else "${formatBytes(entry.size)} · ${formatShortDate(entry.lastModified)}"
