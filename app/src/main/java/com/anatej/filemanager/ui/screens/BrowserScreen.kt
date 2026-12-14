@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.BrowserBarAction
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
import com.anatej.filemanager.ui.ClayActionRow
import com.anatej.filemanager.ui.ClayBottomSheet
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayDialogSurface
import com.anatej.filemanager.ui.ClayDropdownItem
import com.anatej.filemanager.ui.ClayDropdownMenu
import com.anatej.filemanager.ui.ClayFab
import com.anatej.filemanager.ui.ClayPrimaryButton
import com.anatej.filemanager.ui.ClayScreenHeader
import com.anatej.filemanager.ui.ClayTextButton
import com.anatej.filemanager.ui.ClayTonalButton
import com.anatej.filemanager.ui.clayIndication
import com.anatej.filemanager.ui.ClayProgressBar
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlin.math.roundToInt
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.formatShortDate
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.Ink
import com.anatej.filemanager.ui.theme.LocalClayMotion
import com.anatej.filemanager.ui.theme.LocalClayPalette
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
        }
    }

    val handlers = remember(vm) {
        FileHandlers(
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
    val topBarTitle = "Files"
    val topBarSubtitle = activePane.location?.let(vm::locationTitle) ?: "No folder"

    val selectionSecondary = activeSecondary
    val selectionPane = activePane
    val reducedMotion = LocalClayReducedMotion.current
    val selectionActive = selectionPane.selection.isNotEmpty()
    val lastSelectionCount = remember { mutableStateOf(1) }
    if (selectionActive) lastSelectionCount.value = selectionPane.selection.size

    val configuration = LocalConfiguration.current
    val columns = when {
        configuration.screenWidthDp >= 1000 -> 5
        configuration.screenWidthDp >= 840 -> 4
        configuration.screenWidthDp >= 600 -> 3
        else -> 2
    }
    val pagerState = rememberPagerState(
        initialPage = if (vm.activePaneSecondary) 1 else 0,
        pageCount = { 2 },
    )
    LaunchedEffect(pagerState.currentPage) {
        vm.setActiveWindow(pagerState.currentPage == 1)
    }
    LaunchedEffect(activeSecondary) {
        val target = if (activeSecondary) 1 else 0
        if (pagerState.currentPage != target) pagerState.animateScrollToPage(target)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Box(Modifier.fillMaxWidth().height(64.dp)) {
            Crossfade(
                targetState = selectionActive,
                animationSpec = if (reducedMotion) snap() else tween(180),
                label = "browserTopBarCrossfade",
            ) { selecting ->
                if (selecting) {
                    SelectionBar(
                        count = if (selectionActive) selectionPane.selection.size else lastSelectionCount.value,
                        onClose = { vm.clearSelection(selectionSecondary) },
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
                        title = topBarTitle,
                        subtitle = topBarSubtitle,
                        activePage = if (activeSecondary) 1 else 0,
                        onMenu = onOpenDrawer,
                        onMore = { showOverflow = true },
                    ) {
                        BrowserOverflowMenu(
                            expanded = showOverflow,
                            onDismiss = { showOverflow = false },
                            onNewTab = { vm.addTab(); showOverflow = false },
                            onRefresh = { vm.refreshPane(); showOverflow = false },
                            onSort = { showOverflow = false; showSort = true },
                            onFilter = { showOverflow = false; filterMenu = true },
                            onSelectAll = {
                                vm.selectAll(secondaryPane = vm.dualPane && vm.activePaneSecondary)
                                showOverflow = false
                            },
                            onBookmark = { vm.addCurrentBookmark(vm.activePaneSecondary); showOverflow = false },
                            onHidden = { vm.updateShowHidden(!vm.showHidden); showOverflow = false },
                            onGrid = { vm.updateGridMode(!vm.gridMode); showOverflow = false },
                            hidden = vm.showHidden,
                            grid = vm.gridMode,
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
                            sort = vm.sortSpec,
                            onSort = vm::setSort,
                        )
                    }
                }
            }
        }

        Box(Modifier.fillMaxWidth().height(52.dp)) {
            Crossfade(
                targetState = vm.tabs.size > 1,
                animationSpec = if (reducedMotion) snap() else tween(180),
                label = "tabStripCrossfade",
            ) { showTabs ->
                if (showTabs) {
                    TabStrip(
                        tabs = vm.tabs,
                        active = vm.activeTab,
                        onSelect = vm::selectTab,
                        onClose = vm::closeTab,
                        labelFor = vm::locationTitle,
                    )
                }
            }
        }
        val clipboard = vm.clipboard
        val lastClipboard = remember { mutableStateOf(clipboard) }
        if (clipboard != null) lastClipboard.value = clipboard
        Box(Modifier.fillMaxWidth().height(64.dp)) {
            Crossfade(
                targetState = clipboard != null,
                animationSpec = if (reducedMotion) snap() else tween(180),
                label = "clipboardBarCrossfade",
            ) { showClipboard ->
                if (showClipboard) {
                    lastClipboard.value?.let { clip ->
                        ClipboardBar(
                            count = clip.entries.size,
                            move = clip.move,
                            onClear = vm::clearClipboard,
                        )
                    }
                }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1,
            ) { page ->
                val pageSecondary = page == 1
                PaneView(
                    vm = vm,
                    secondary = pageSecondary,
                    handlers = if (pageSecondary) secondaryHandlers else handlers,
                    showHeader = true,
                    filterKind = filterKind,
                    gridColumns = columns,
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
                onNewFolder = { showSheet = false; newFolderSecondary = sheetSecondary; showNewFolder = true },
                onNewFile = { showSheet = false; newFileSecondary = sheetSecondary; showNewFile = true },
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
        val entries = target.entries
        val forever = target.forever
        val message = if (forever) {
            "Permanently delete ${itemCount(entries.size)}? This cannot be undone."
        } else if (vm.recycleBin()) {
            "Move ${itemCount(entries.size)} to the recycle bin?"
        } else {
            "Delete ${itemCount(entries.size)}? The recycle bin is off."
        }
        AnatejConfirmDialog(
            title = if (forever) "Delete permanently" else "Delete",
            message = message,
            confirmLabel = if (forever) "Delete permanently" else "Delete",
            destructive = true,
            onConfirm = {
                vm.delete(entries, forever, secondaryPane = target.secondaryPane)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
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
        val dismissConflict = { renameConflict = null; renameTarget = null }
        ClayDialogSurface(
            onDismissRequest = dismissConflict,
            title = "Name already exists",
            message = "An item named \"" + conflict.newName + "\" already exists. Choose how to rename " + conflict.target.entry.name + ".",
            actions = {
                ClayActionRow(
                    dismissAction = {
                        ClayTextButton(text = "Skip", onClick = dismissConflict)
                    },
                    confirmAction = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ClayTextButton(
                                text = "Replace",
                                destructive = true,
                                onClick = {
                                    vm.rename(conflict.target.entry, conflict.newName, conflict.target.secondaryPane, ConflictPolicy.REPLACE)
                                    dismissConflict()
                                },
                            )
                            ClayPrimaryButton(
                                text = "Keep both",
                                onClick = {
                                    vm.rename(conflict.target.entry, conflict.newName, conflict.target.secondaryPane, ConflictPolicy.KEEP_BOTH)
                                    dismissConflict()
                                },
                            )
                        }
                    },
                )
            },
        )
    }
    conflictRequest?.let { request ->
        val dismissConflictRequest = { conflictRequest = null }
        ClayDialogSurface(
            onDismissRequest = dismissConflictRequest,
            title = "Resolve name conflicts",
            actions = {
                ClayActionRow(
                    dismissAction = {
                        ClayTextButton(
                            text = "Skip",
                            onClick = {
                                vm.paste(request.secondaryPane, ConflictPolicy.SKIP)
                                dismissConflictRequest()
                            },
                        )
                    },
                    confirmAction = {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            if (request.canMerge) {
                                ClayTextButton(
                                    text = "Merge",
                                    onClick = {
                                        vm.paste(request.secondaryPane, ConflictPolicy.MERGE)
                                        dismissConflictRequest()
                                    },
                                )
                            }
                            ClayTextButton(
                                text = "Replace",
                                destructive = true,
                                onClick = {
                                    vm.paste(request.secondaryPane, ConflictPolicy.REPLACE)
                                    dismissConflictRequest()
                                },
                            )
                            ClayPrimaryButton(
                                text = "Keep both",
                                onClick = {
                                    vm.paste(request.secondaryPane, ConflictPolicy.KEEP_BOTH)
                                    dismissConflictRequest()
                                },
                            )
                        }
                    },
                )
            },
        ) {
            val conflictCount = request.names.size
            Text(
                itemCount(conflictCount) + if (conflictCount == 1) " already exists in this folder." else " already exist in this folder.",
                color = TextSecondary,
                style = MaterialTheme.typography.bodyMedium,
            )
            if (request.canMerge) {
                Text(
                    "Merge combines folders and keeps conflicting files as separate copies.",
                    color = TextMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                request.names.take(4).forEach {
                    Text(it, color = TextPrimary, style = MaterialTheme.typography.bodySmall)
                }
                if (request.names.size > 4) {
                    Text(
                        "and " + (request.names.size - 4) + " more…",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
    vm.checksumInfo?.let { info ->
        ClayDialog(
            onDismissRequest = vm::dismissChecksum,
            title = "SHA-256",
            confirmLabel = "Close",
            content = {
                Text(info.entry.name, color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
                androidx.compose.foundation.text.selection.SelectionContainer {
                    Text(
                        info.hash,
                        color = Gold,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                    )
                }
            },
        )
    }
}

@Composable
private fun BrowserTopBar(
    title: String,
    subtitle: String,
    activePage: Int,
    onMenu: () -> Unit,
    onMore: () -> Unit,
    menuContent: @Composable () -> Unit,
) {
    ClayScreenHeader(
        modifier = Modifier.height(64.dp),
        title = title,
        subtitle = subtitle.takeIf { it.isNotBlank() },
        subtitleMaxLines = 1,
        navigationIcon = {
            ClayIconButton(
                icon = Icons.Outlined.Menu,
                contentDescription = "Open menu",
                onClick = onMenu,
            )
        },
        actions = {
            WindowIndicator(activePage = activePage)
            Box {
                ClayIconButton(
                    icon = Icons.Outlined.MoreVert,
                    contentDescription = "More options",
                    onClick = onMore,
                )
                menuContent()
            }
        },
    )
}

@Composable
private fun WindowIndicator(activePage: Int) {
    val palette = LocalClayPalette.current
    val motion = LocalClayMotion.current
    val reduced = LocalClayReducedMotion.current
    val shape = RoundedCornerShape(50)
    val widthSpec = if (reduced) {
        snap<Dp>()
    } else {
        androidx.compose.animation.core.spring(
            dampingRatio = motion.settleSpring.dampingRatio,
            stiffness = motion.settleSpring.stiffness,
        )
    }
    val firstWidth by animateDpAsState(
        targetValue = if (activePage == 0) 20.dp else 8.dp,
        animationSpec = widthSpec,
        label = "windowIndicatorFirstWidth",
    )
    val secondWidth by animateDpAsState(
        targetValue = if (activePage == 1) 20.dp else 8.dp,
        animationSpec = widthSpec,
        label = "windowIndicatorSecondWidth",
    )
    Row(
        modifier = Modifier
            .clip(shape)
            .background(palette.surfaceSoft)
            .border(1.dp, palette.outline.copy(alpha = 0.8f), shape)
            .padding(horizontal = 5.dp, vertical = 6.dp)
            .semantics { contentDescription = "Window " + (activePage + 1) + " of 2" },
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WindowIndicatorDot(active = activePage == 0, width = firstWidth, shape = shape, reduced = reduced)
        WindowIndicatorDot(active = activePage == 1, width = secondWidth, shape = shape, reduced = reduced)
    }
}

@Composable
private fun WindowIndicatorDot(
    active: Boolean,
    width: Dp,
    shape: androidx.compose.ui.graphics.Shape,
    reduced: Boolean,
) {
    val palette = LocalClayPalette.current
    val color by animateColorAsState(
        targetValue = if (active) palette.accent else palette.outline,
        animationSpec = if (reduced) snap() else tween(200),
        label = "windowIndicatorDotColor",
    )
    Box(
        Modifier
            .size(width = width, height = 8.dp)
            .clip(shape)
            .background(color),
    )
}

@Composable
private fun ClayBanner(
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalClayPalette.current
    ClayCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        containerColor = palette.surfaceRaised,
        selected = emphasized,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
private fun SelectionBar(
    count: Int,
    onClose: () -> Unit,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onDelete: () -> Unit,
    onMore: () -> Unit,
    menuContent: @Composable () -> Unit,
) {
    ClayBanner(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        emphasized = true,
    ) {
        ClayIconButton(
            icon = Icons.Outlined.Close,
            contentDescription = "Clear selection",
            onClick = onClose,
            tint = TextPrimary,
        )
        Text(
            "$count selected",
            color = TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        ClayIconButton(
            icon = Icons.Outlined.ContentCopy,
            contentDescription = "Copy selection",
            onClick = onCopy,
            tint = TextSecondary,
        )
        ClayIconButton(
            icon = Icons.Outlined.ContentCut,
            contentDescription = "Cut selection",
            onClick = onCut,
            tint = TextSecondary,
        )
        ClayIconButton(
            icon = Icons.Outlined.Delete,
            contentDescription = "Delete selection",
            onClick = onDelete,
            tint = Rose,
        )
        Box {
            ClayIconButton(
                icon = Icons.Outlined.MoreVert,
                contentDescription = "More selection actions",
                onClick = onMore,
                tint = TextSecondary,
            )
            menuContent()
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
    ClayDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        ClayDropdownItem(
            text = "Compress to ZIP",
            leadingIcon = { Icon(Icons.Outlined.Archive, null, tint = Gold) },
            onClick = onCompress,
        )
        ClayDropdownItem(
            text = "Batch rename",
            leadingIcon = { Icon(Icons.Outlined.DriveFileRenameOutline, null, tint = Gold) },
            onClick = onBatchRename,
        )
        ClayDropdownItem(
            text = "Share",
            leadingIcon = { Icon(Icons.Outlined.Share, null, tint = Gold) },
            onClick = onShare,
        )
        ClayDropdownItem(
            text = "Properties",
            leadingIcon = { Icon(Icons.Outlined.Info, null, tint = Gold) },
            onClick = onInspect,
        )
    }
}

@Composable
private fun BrowserOverflowMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onNewTab: () -> Unit,
    onRefresh: () -> Unit,
    onSort: () -> Unit,
    onFilter: () -> Unit,
    onSelectAll: () -> Unit,
    onBookmark: () -> Unit,
    onHidden: () -> Unit,
    onGrid: () -> Unit,
    hidden: Boolean,
    grid: Boolean,
) {
    ClayDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        MenuItem(Icons.Outlined.Add, "New tab", onNewTab)
        MenuItem(Icons.Outlined.Refresh, "Refresh", onRefresh)
        MenuItem(Icons.AutoMirrored.Outlined.Sort, "Sort files…", onSort)
        MenuItem(Icons.Outlined.FilterList, "Filter by type", onFilter)
        MenuItem(Icons.Outlined.SelectAll, "Select all", onClick = onSelectAll)
        MenuItem(Icons.Outlined.BookmarkAdd, "Bookmark this folder", onClick = onBookmark)
        ThinMenuDivider()
        MenuItem(
            if (hidden) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff,
            "Show hidden files",
            onHidden,
            trailing = if (hidden) Icons.Outlined.Check else null,
        )
        MenuItem(
            Icons.Outlined.GridView,
            "Grid view",
            onGrid,
            trailing = if (grid) Icons.Outlined.Check else null,
        )
    }
}

@Composable
private fun FilterMenu(
    expanded: Boolean,
    selectedKind: EntryKind?,
    onDismiss: () -> Unit,
    onSelect: (EntryKind?) -> Unit,
) {
    ClayDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        SectionLabel(
            "Filter by type",
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
        ClayDropdownItem(
            text = "All types",
            trailingIcon = { if (selectedKind == null) Icon(Icons.Outlined.Check, null, tint = Gold) },
            onClick = { onSelect(null) },
        )
        EntryKind.entries.filter { it != EntryKind.OTHER }.forEach { kind ->
            ClayDropdownItem(
                text = kind.name.lowercase().replaceFirstChar { it.uppercase() },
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
) {
    ClayDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
    ) {
        SectionLabel(
            "Sort by",
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
        SortMode.entries.forEach { mode ->
            ClayDropdownItem(
                text = mode.label,
                onClick = { onSort(sort.copy(mode = mode)); onDismiss() },
                trailingIcon = {
                    if (sort.mode == mode) Icon(Icons.Outlined.Check, null, tint = Gold)
                },
            )
        }
        ThinMenuDivider()
        ClayDropdownItem(
            text = "Ascending",
            onClick = { onSort(sort.copy(ascending = !sort.ascending)) },
            trailingIcon = { if (sort.ascending) Icon(Icons.Outlined.Check, null, tint = Gold) },
        )
        ClayDropdownItem(
            text = "Folders first",
            onClick = { onSort(sort.copy(foldersFirst = !sort.foldersFirst)) },
            trailingIcon = { if (sort.foldersFirst) Icon(Icons.Outlined.Check, null, tint = Gold) },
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
    ClayDropdownItem(
        text = label,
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
    labelFor: (Location) -> String,
) {
    val palette = LocalClayPalette.current
    val reduced = LocalClayReducedMotion.current
    val indication = clayIndication()
    val interaction = remember { MutableInteractionSource() }
    val shape = MaterialTheme.shapes.medium
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        itemsIndexed(tabs, key = { _, tab -> tab.id }) { index, tab ->
            val selected = index == active
            Box {
                Row(
                    modifier = Modifier
                        .width(184.dp)
                        .padding(end = 8.dp)
                        .clip(shape)
                        .background(if (selected) palette.surfaceRaised else palette.surface.copy(alpha = 0.7f))
                        .border(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) palette.accent.copy(alpha = 0.75f) else palette.outline.copy(alpha = 0.6f),
                            shape,
                        )
                        .combinedClickable(
                            interactionSource = interaction,
                            indication = indication,
                            onClick = { onSelect(index) },
                            onLongClick = { onClose(index) },
                        )
                        .heightIn(min = 48.dp)
                        .padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        labelFor(tab.location),
                        color = if (selected) palette.accentDeep else TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        modifier = Modifier.weight(1f),
                        overflow = TextOverflow.Ellipsis,
                    )
                    ClayIconButton(
                        icon = Icons.Outlined.Close,
                        contentDescription = "Close tab",
                        onClick = { onClose(index) },
                        tint = TextMuted,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipboardBar(
    count: Int,
    move: Boolean,
    onClear: () -> Unit,
) {
    val palette = LocalClayPalette.current
    ClayBanner(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(palette.accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (move) Icons.Outlined.ContentCut else Icons.Outlined.ContentCopy,
                contentDescription = null,
                tint = palette.accentDeep,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "${itemCount(count)} ready to ${if (move) "move" else "copy"}",
            color = TextSecondary,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        ClayIconButton(
            icon = Icons.Outlined.Close,
            contentDescription = "Clear clipboard",
            onClick = onClear,
            tint = TextMuted,
        )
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
                if (!change.pressed) return@withTimeoutOrNull false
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
                onDragStatus("Drag onto a folder, then release to choose Move or Copy")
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
                val opposite = if (secondary) change.position.x < 0f else change.position.x > size.width.toFloat()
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
                    onDragStatus("Release over " + vm.locationTitle(target) + " to choose Move or Copy")
                } else {
                    lastTarget = null
                    onDragStatus("Drag onto a folder, then release to choose Move or Copy")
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
    val progress = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(450, easing = LinearEasing))
        } else {
            progress.snapTo(0f)
        }
    }
    val palette = LocalClayPalette.current
    return drawWithContent {
        drawContent()
        val p = progress.value
        if (p > 0f) {
            val maxRadius = maxOf(size.width, size.height) * 0.72f
            drawCircle(
                color = palette.accent.copy(alpha = 0.30f * (1f - p)),
                radius = maxRadius * p,
                style = Stroke(width = 3.dp.toPx()),
            )
        }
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
    onDragActive: (Boolean) -> Unit = {},
    cancelDragRequested: () -> Boolean = { false },
    modifier: Modifier = Modifier,
) {
    val pane = vm.pane(secondary)
    val haptics = LocalHapticFeedback.current
    val reducedMotion = LocalClayReducedMotion.current
    val indication = clayIndication()
    val crumbInteraction = remember { MutableInteractionSource() }
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val crumbs = pane.location?.let(vm::pathTo).orEmpty()
    val crumbScroll = remember(pane.location) { ScrollState(0) }
    LaunchedEffect(pane.location) {
        withFrameNanos { }
        withFrameNanos { }
        crumbScroll.scrollTo(crumbScroll.maxValue)
    }
    val hapticLongPress = { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
    var showPlaces by remember { mutableStateOf(false) }
    var holdTargetKey by remember { mutableStateOf<String?>(null) }
    var dragStatus by remember { mutableStateOf<String?>(null) }
    var dragGhostEntries by remember { mutableStateOf<List<FileEntry>>(emptyList()) }
    var dragGhostPosition by remember { mutableStateOf<Offset?>(null) }
    var listOrigin by remember { mutableStateOf(Offset.Zero) }
    var pendingDrop by remember { mutableStateOf<Pair<List<FileEntry>, Location>?>(null) }
    LaunchedEffect(dragStatus) {
        dragStatus?.let { vm.showMessage(it) }
    }
    val dragActionLabel = if (vm.dragDropMove) "Move" else "Copy"
    val visibleEntries = pane.entries.filter { filterKind == null || it.kind == filterKind }
    val useGrid = vm.gridMode
    Column(modifier) {
        if (showHeader) {
            ClayCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                shape = MaterialTheme.shapes.medium,
                containerColor = LocalClayPalette.current.surfaceRaised,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        ClayIconButton(
                            icon = Icons.Outlined.Storage,
                            contentDescription = "Change storage for this window",
                            onClick = { showPlaces = true },
                            tint = TextSecondary,
                        )
                        ClayDropdownMenu(
                            expanded = showPlaces,
                            onDismissRequest = { showPlaces = false },
                        ) {
                            Text("Storage", color = TextMuted, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                            vm.volumes.forEach { volume ->
                                ClayDropdownItem(
                                    text = volume.name,
                                    leadingIcon = { Icon(Icons.Outlined.Storage, null, tint = Gold) },
                                    trailingIcon = {
                                        Text(
                                            formatBytes(volume.freeBytes) + " free",
                                            color = TextMuted,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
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
                                    ClayDropdownItem(
                                        text = bookmark.label,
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
                                    ClayDropdownItem(
                                        text = cloud.label,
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
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(crumbScroll)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (crumbs.isEmpty()) {
                            Text(
                                pane.location?.let(vm::locationTitle) ?: "—",
                                color = Gold,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp),
                            )
                        } else {
                            crumbs.forEachIndexed { index, (token, label) ->
                                if (index > 0) {
                                    Text(
                                        "/",
                                        color = TextMuted,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 1.dp),
                                    )
                                }
                                Text(
                                    label,
                                    color = if (index == crumbs.lastIndex) Gold else TextSecondary,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .clip(MaterialTheme.shapes.small)
                                        .combinedClickable(
                                            interactionSource = crumbInteraction,
                                            indication = indication,
                                            onClick = {
                                                if (index != crumbs.lastIndex) {
                                                    Location.fromKey(token)?.let { vm.openLocation(it, secondaryPane = secondary) }
                                                }
                                            },
                                            onLongClick = {},
                                        )
                                        .heightIn(min = 48.dp)
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                    ClayIconButton(
                        icon = Icons.Outlined.ArrowUpward,
                        contentDescription = "Up",
                        onClick = { vm.navigateUp(secondaryPane = secondary) },
                        tint = TextSecondary,
                    )
                }
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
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
                    message = pane.error ?: if (filterKind != null) "Choose another type or clear the filter." else "Use Add to create a folder or file.",
                )
            }

            useGrid -> {
                val columns = gridColumns.coerceAtLeast(1)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    state = gridState,
                    modifier = Modifier.fillMaxSize()
                        .onGloballyPositioned { listOrigin = it.positionInParent() }
                        .gridDragSelect(vm, secondary, visibleEntries, gridState, hapticLongPress, dragActionLabel, { holdTargetKey = it }, { dragStatus = it }, onDragActive, cancelDragRequested, { entries, pos -> dragGhostEntries = entries; dragGhostPosition = pos }) { entries, target -> pendingDrop = entries to target },
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 132.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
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
                                        vm.openLocation(entry.location, secondaryPane = secondary)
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
                    modifier = Modifier.fillMaxSize()
                        .onGloballyPositioned { listOrigin = it.positionInParent() }
                        .listDragSelect(vm, secondary, visibleEntries, listState, hapticLongPress, dragActionLabel, { holdTargetKey = it }, { dragStatus = it }, onDragActive, cancelDragRequested, { entries, pos -> dragGhostEntries = entries; dragGhostPosition = pos }) { entries, target -> pendingDrop = entries to target },
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 132.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
                                        vm.openLocation(entry.location, secondaryPane = secondary)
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
            if (pane.loading && pane.entries.isNotEmpty()) {
                ClayProgressBar(
                    progress = null,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .zIndex(1f),
                    height = 4.dp,
                    color = Gold,
                    trackColor = Color.Transparent,
                )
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
                                itemCount(dragGhostEntries.size),
                                color = TextMuted,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                    }
                }
            }
        }
        pendingDrop?.let { (entries, target) ->
            val dismissDrop = { pendingDrop = null }
            ClayDialogSurface(
                onDismissRequest = dismissDrop,
                title = "Move or copy?",
                message = "Send " + itemCount(entries.size) + " to " + vm.locationTitle(target) + "?",
                actions = {
                    ClayActionRow(
                        dismissAction = {
                            ClayTextButton(text = "Cancel", onClick = dismissDrop)
                        },
                        confirmAction = {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                ClayTonalButton(
                                    text = "Copy",
                                    onClick = {
                                        vm.dragDrop(entries, target, secondary, move = false)
                                        vm.clearSelection(secondary)
                                        dismissDrop()
                                    },
                                )
                                ClayPrimaryButton(
                                    text = "Move",
                                    onClick = {
                                        vm.dragDrop(entries, target, secondary, move = true)
                                        vm.clearSelection(secondary)
                                        dismissDrop()
                                    },
                                )
                            }
                        },
                    )
                },
            )
        }
    }
}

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
    ClayCard(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (density == RowDensity.COMPACT) 56.dp else 64.dp)
            .holdRipple(holdActive)
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
        onClick = onOpen,
        onLongClick = onToggle,
        selected = selected,
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(
            horizontal = 12.dp,
            vertical = if (density == RowDensity.COMPACT) 6.dp else 8.dp,
        ),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FileGlyph(entry, 42.dp)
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
                Text(meta(entry), color = TextMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
            SelectionSlot(selectionMode = selectionMode, selected = selected) {
                RowMenu(entry, handlers)
            }
        }
    }
}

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
            .holdRipple(holdActive)
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
        onClick = onOpen,
        onLongClick = onToggle,
        selected = selected,
        shape = MaterialTheme.shapes.large,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            FileGlyph(entry, 44.dp)
            Spacer(Modifier.weight(1f))
            SelectionSlot(selectionMode = selectionMode, selected = selected) {
                RowMenu(entry, handlers)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            entry.name,
            color = if (selected) Gold else TextPrimary,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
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
private fun SelectionSlot(
    selectionMode: Boolean,
    selected: Boolean,
    rowMenu: @Composable () -> Unit,
) {
    val reduced = LocalClayReducedMotion.current
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        AnimatedVisibility(
            visible = selectionMode,
            enter = if (reduced) EnterTransition.None else
                fadeIn(tween(150)) + scaleIn(initialScale = 0.6f, animationSpec = tween(180)),
            exit = if (reduced) ExitTransition.None else
                fadeOut(tween(120)) + scaleOut(targetScale = 0.6f, animationSpec = tween(140)),
        ) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                AnimatedVisibility(
                    visible = !selected,
                    enter = if (reduced) EnterTransition.None else
                        fadeIn(tween(150)) + scaleIn(initialScale = 0.8f, animationSpec = tween(180)),
                    exit = if (reduced) ExitTransition.None else
                        fadeOut(tween(100)) + scaleOut(targetScale = 0.8f, animationSpec = tween(120)),
                ) {
                    Icon(
                        Icons.Outlined.CheckBoxOutlineBlank,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(22.dp),
                    )
                }
                AnimatedVisibility(
                    visible = selected,
                    enter = if (reduced) EnterTransition.None else
                        fadeIn(tween(150)) + scaleIn(initialScale = 0.5f, animationSpec = tween(180)),
                    exit = if (reduced) ExitTransition.None else
                        fadeOut(tween(100)) + scaleOut(targetScale = 0.5f, animationSpec = tween(120)),
                ) {
                    Icon(
                        Icons.Outlined.CheckBox,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        if (!selectionMode) rowMenu()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RowMenu(entry: FileEntry, handlers: FileHandlers) {
    var showActions by remember { mutableStateOf(false) }
    Box {
        ClayIconButton(
            icon = Icons.Outlined.MoreVert,
            contentDescription = "Actions for " + entry.name,
            onClick = { showActions = true },
            tint = TextMuted,
        )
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
                    SheetAction(Icons.AutoMirrored.Outlined.OpenInNew, "Open") { showActions = false; handlers.open(entry) }
                    if (!entry.isDirectory) {
                        SheetAction(Icons.AutoMirrored.Outlined.OpenInNew, "Open with…") { showActions = false; handlers.openWith(entry) }
                        SheetAction(Icons.Outlined.Share, "Share") { showActions = false; handlers.share(entry) }
                    }
                    SheetAction(Icons.Outlined.DriveFileRenameOutline, "Rename") { showActions = false; handlers.rename(entry) }
                    SheetAction(Icons.Outlined.ContentCopy, "Copy") { showActions = false; handlers.copy(entry) }
                    SheetAction(Icons.Outlined.ContentCut, "Cut") { showActions = false; handlers.cut(entry) }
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
    onNewFolder: () -> Unit,
    onNewFile: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SectionLabel("Add")
        Spacer(Modifier.height(4.dp))
        SheetAction(Icons.Outlined.CreateNewFolder, "New folder", onClick = onNewFolder)
        SheetAction(Icons.AutoMirrored.Outlined.NoteAdd, "New file", onClick = onNewFile)
    }
}

@Composable
private fun SheetAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    val indication = clayIndication()
    val interaction = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .combinedClickable(interactionSource = interaction, indication = indication, onClick = onClick, onLongClick = {})
            .heightIn(min = 52.dp)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (destructive) Rose else TextSecondary,
            modifier = Modifier.size(22.dp),
        )
        Spacer(Modifier.width(14.dp))
        Text(
            title,
            color = if (destructive) Rose else TextPrimary,
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}

private fun itemCount(count: Int): String = "$count " + if (count == 1) "item" else "items"

private fun meta(entry: FileEntry): String =
    if (entry.isDirectory) "Folder · ${formatShortDate(entry.lastModified)}"
    else "${formatBytes(entry.size)} · ${formatShortDate(entry.lastModified)}"
