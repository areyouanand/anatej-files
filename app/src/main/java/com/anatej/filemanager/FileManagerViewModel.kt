package com.anatej.filemanager

import kotlin.concurrent.withLock
import com.anatej.filemanager.core.bestEffort
import androidx.core.net.toUri
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.anatej.filemanager.core.AnalyzerReport
import com.anatej.filemanager.core.AppEntry
import com.anatej.filemanager.core.AppRepository
import com.anatej.filemanager.core.ArchiveEntry
import com.anatej.filemanager.core.ArchiveListing
import com.anatej.filemanager.core.ArchiveManager
import com.anatej.filemanager.core.ArchiveSpacePlanner
import com.anatej.filemanager.core.ClayAccent
import com.anatej.filemanager.core.ConflictPolicy
import com.anatej.filemanager.core.DuplicateDetector
import com.anatej.filemanager.core.DuplicateGroup
import com.anatej.filemanager.core.EmptyFolderFinder
import com.anatej.filemanager.core.LargeFileFinder
import com.anatej.filemanager.core.OldFileFinder
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.FileCrypto
import com.anatej.filemanager.core.FileOps
import com.anatej.filemanager.core.FileOrganizer
import com.anatej.filemanager.core.OrganizationOptions
import com.anatej.filemanager.core.OrganizationPlan
import com.anatej.filemanager.core.FileRepository
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.MediaRepository
import com.anatej.filemanager.core.Prefs
import com.anatej.filemanager.core.RemoteProfile
import com.anatej.filemanager.core.RemoteType
import com.anatej.filemanager.core.RootShell
import com.anatej.filemanager.core.RowDensity
import com.anatej.filemanager.core.ThemeBackup
import com.anatej.filemanager.core.ThemeMode
import com.anatej.filemanager.core.ThemeSettingsSnapshot
import com.anatej.filemanager.core.SearchEngine
import com.anatej.filemanager.core.SearchFilters
import com.anatej.filemanager.core.SearchMatch
import com.anatej.filemanager.core.SearchScope
import com.anatej.filemanager.core.ShadowDepth
import com.anatej.filemanager.core.SortSpec
import com.anatej.filemanager.core.StorageAnalyzer
import com.anatej.filemanager.core.StorageVolumes
import com.anatej.filemanager.core.ThumbnailLoader
import com.anatej.filemanager.core.TrashItem
import com.anatej.filemanager.core.TrashStore
import com.anatej.filemanager.core.Volume
import com.anatej.filemanager.core.childPath
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.core.normalizeRemotePath
import com.anatej.filemanager.core.parentPath
import com.anatej.filemanager.core.remoteChildPath
import com.anatej.filemanager.core.remoteName
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.anatej.filemanager.ui.theme.resolveDarkTheme
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.time.LocalTime
import java.util.UUID

data class PaneState(
    val location: Location? = null,
    val history: List<Location> = emptyList(),
    val entries: List<FileEntry> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
    val selection: Set<String> = emptySet(),
) {
    val selectedEntries: List<FileEntry>
        get() = entries.filter { it.location.key in selection }
}

data class BrowserTab(
    val id: Long,
    val location: Location,
    val history: List<Location> = emptyList(),
)

data class ClipboardState(
    val entries: List<FileEntry>,
    val move: Boolean,
)

data class CollectionState(
    val title: String,
    val kind: EntryKind? = null,
    val recent: Boolean = false,
    val entries: List<FileEntry> = emptyList(),
    val loading: Boolean = false,
    val error: String? = null,
)

data class OperationState(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val detail: String = "Preparing…",
    val progress: Float? = null,
    val current: Int = 0,
    val total: Int = 0,
    val cancellable: Boolean = true,
    val bytesCopied: Long = 0L,
    val bytesTotal: Long = 0L,
    val fileBytesCopied: Long = 0L,
    val fileBytesTotal: Long = 0L,
    val bytesPerSecond: Long = 0L,
    val etaSeconds: Long? = null,
)

data class Inspected(
    val entry: FileEntry,
    val totalBytes: Long,
    val files: Int,
    val folders: Int,
)

data class ChecksumInfo(
    val entry: FileEntry,
    val hash: String,
)

enum class OperationStatus { RUNNING, COMPLETED, FAILED, CANCELLED }

enum class CleanupCategory(val label: String) {
    DUPLICATES("Duplicates"),
    EMPTY_FOLDERS("Empty folders"),
    LARGE_FILES("Large files"),
    OLD_FILES("Old files"),
}

data class OperationRecord(
    val id: String,
    val title: String,
    val status: OperationStatus,
    val detail: String,
    val failures: List<String> = emptyList(),
    val bytesCopied: Long = 0L,
    val bytesTotal: Long = 0L,
)

data class SnackbarAction(
    val label: String,
    val action: () -> Unit,
)

enum class BrowserBarAction { ADD, PASTE, FOLDER, FILE }

enum class ExtractionMode { NORMAL, SPACE_SAVING }

data class ExtractionPreflight(
    val entry: FileEntry,
    val secondaryPane: Boolean,
    val password: String?,
    val destination: Location.Local,
    val archiveFile: File?,
    val archiveEntries: List<ArchiveEntry>,
    val archiveSize: Long,
    val extractedBytes: Long?,
    val entryCount: Int,
    val isZip: Boolean,
    val isLocal: Boolean,
    val isEstimate: Boolean,
    val freeBytes: Long,
    val safetyMarginBytes: Long,
    val fitsNormal: Boolean,
    val canSpaceSaving: Boolean,
    val highCompressionRatio: Boolean,
    val neededMoreBytes: Long,
)

private data class CleanupScanResult(
    val duplicates: List<DuplicateGroup> = emptyList(),
    val emptyFolders: List<FileEntry> = emptyList(),
    val largeFiles: List<FileEntry> = emptyList(),
    val oldFiles: List<FileEntry> = emptyList(),
)

sealed interface Screen {
    data object Home : Screen
    data object Browser : Screen
    data object Settings : Screen
    data object Apps : Screen
    data object Analyzer : Screen
    data object Trash : Screen
    data object Remote : Screen
    data object About : Screen
    data object Search : Screen
    data object Collection : Screen
    data object Operations : Screen
    data object Organize : Screen
    data object Cleanup : Screen
    data class TextEditor(val entry: FileEntry) : Screen
    data class ImageViewer(val entries: List<FileEntry>, val index: Int) : Screen
    data class PdfViewer(val entry: FileEntry) : Screen
    data class MediaPlayer(val entry: FileEntry) : Screen
    data class ArchiveViewer(val entry: FileEntry) : Screen
}

class FileManagerViewModel(application: Application) : AndroidViewModel(application) {

    val workspace = Workspace(application)
    private val app = application
    private val repo = FileRepository(app)
    private val ops = FileOps(app, repo)
    private val organizer = FileOrganizer(repo, ops)
    private val trashStore = TrashStore(app, repo, ops)
    private val prefs = Prefs(app)
    private val media = MediaRepository(app)
    private val appRepo = AppRepository(app)

    val thumbnails = ThumbnailLoader(app)

    // --------------------------------------------------------------- browsing

    var screen by mutableStateOf<Screen>(Screen.Browser)
        private set
    var tabs by mutableStateOf<List<BrowserTab>>(emptyList())
        private set
    var activeTab by mutableIntStateOf(0)
        private set
    var primary by mutableStateOf(PaneState())
        private set
    var secondary by mutableStateOf(PaneState())
        private set
    val dualPane: Boolean = true
    var activePaneSecondary by mutableStateOf(prefs.activePaneSecondary)
        private set
    var showHidden by mutableStateOf(prefs.showHidden)
        private set
    var dragDropMove by mutableStateOf(prefs.dragDropMove)
        private set
    var gridMode by mutableStateOf(prefs.gridMode)
        private set
    var themeMode by mutableStateOf(
        runCatching { ThemeMode.valueOf(prefs.themeMode) }.getOrDefault(ThemeMode.SYSTEM),
    )
        private set
    var clayAccent by mutableStateOf(
        runCatching { ClayAccent.valueOf(prefs.clayAccent) }.getOrDefault(ClayAccent.LAVENDER),
    )
        private set
    var dynamicColor by mutableStateOf(prefs.dynamicColor)
        private set
    var amoledDark by mutableStateOf(prefs.amoledDark)
        private set
    var highContrast by mutableStateOf(prefs.highContrast)
        private set
    var shadowDepth by mutableStateOf(
        runCatching { ShadowDepth.valueOf(prefs.shadowDepth) }.getOrDefault(ShadowDepth.BALANCED),
    )
        private set
    var scheduleStartHour by mutableIntStateOf(prefs.scheduleStartHour)
        private set
    var scheduleEndHour by mutableIntStateOf(prefs.scheduleEndHour)
        private set
    var rowDensity by mutableStateOf(
        runCatching { RowDensity.valueOf(prefs.rowDensity) }.getOrDefault(RowDensity.COMFORTABLE),
    )
        private set
    var confirmDeletePref by mutableStateOf(prefs.confirmDelete)
        private set
    var recycleBinPref by mutableStateOf(prefs.useRecycleBin)
        private set
    var thumbnailsPref by mutableStateOf(prefs.showThumbnails)
        private set
    fun gridFor(location: Location?) = workspace.view(location)?.grid ?: gridMode
    fun sortFor(location: Location?) = workspace.view(location)?.sort ?: prefs.sortSpec()
    fun folderGrid(enabled: Boolean, secondaryPane: Boolean = activePaneSecondary) {
        val location = pane(secondaryPane).location ?: return
        workspace.rememberView(location, FolderView(enabled, sortFor(location)))
    }
    val clips = androidx.compose.runtime.mutableStateListOf<ClipboardState>()
    var clipboard by mutableStateOf<ClipboardState?>(null)
        private set
    var feedback by mutableIntStateOf(0)
        private set
    fun useClip(clip: ClipboardState) {
        if (clip in clips) clipboard = clip
    }
    fun discardClip(clip: ClipboardState) {
        clips.removeAll { it === clip }
        if (clipboard === clip) clipboard = null
    }
    var operation by mutableStateOf<OperationState?>(null)
        private set
    var operationHistory by mutableStateOf(OperationHistoryCodec.decode(prefs.operationHistoryJson))
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var messageAction by mutableStateOf<SnackbarAction?>(null)
        private set
    var homeRecents by mutableStateOf<List<FileEntry>>(emptyList())
        private set
    var organizeSource by mutableStateOf<Location.Local?>(null)
        private set
    var organizeOptions by mutableStateOf(OrganizationOptions())
        private set
    var organizePlan by mutableStateOf<OrganizationPlan?>(null)
        private set
    var organizeLoading by mutableStateOf(false)
        private set
    var organizePickerPath by mutableStateOf<Location.Local?>(null)
        private set
    var organizePickerFolders by mutableStateOf<List<FileEntry>>(emptyList())
        private set
    var organizePickerLoading by mutableStateOf(false)
        private set
    var extractionPreflight by mutableStateOf<ExtractionPreflight?>(null)
        private set
    var extractionPreflightLoading by mutableStateOf(false)
        private set
    var browserBarAction by mutableStateOf<BrowserBarAction?>(null)
        private set
    var cleanupSource by mutableStateOf<Location.Local?>(null)
        private set
    var cleanupCategory by mutableStateOf(CleanupCategory.DUPLICATES)
        private set
    var cleanupScanning by mutableStateOf(false)
        private set
    var cleanupError by mutableStateOf<String?>(null)
        private set
    var cleanupDuplicates by mutableStateOf<List<DuplicateGroup>>(emptyList())
        private set
    var cleanupEmptyFolders by mutableStateOf<List<FileEntry>>(emptyList())
        private set
    var cleanupLargeFiles by mutableStateOf<List<FileEntry>>(emptyList())
        private set
    var cleanupOldFiles by mutableStateOf<List<FileEntry>>(emptyList())
        private set
    var cleanupMinLargeBytes by mutableLongStateOf(100L * 1024L * 1024L)
        private set
    var cleanupAgeDays by mutableIntStateOf(90)
        private set
    var pendingIntent by mutableStateOf<Intent?>(null)
        private set
    var inspected by mutableStateOf<Inspected?>(null)
        private set
    var checksumInfo by mutableStateOf<ChecksumInfo?>(null)
        private set

    var volumes by mutableStateOf<List<Volume>>(emptyList())
        private set
    var bookmarks by mutableStateOf(prefs.bookmarks())
        private set
    var cloudFolders by mutableStateOf(prefs.cloudFolders())
        private set
    var remoteProfiles by mutableStateOf(prefs.remoteProfiles())
        private set
    var remoteErrors by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var recentKeys by mutableStateOf(prefs.recentLocations())
        private set
    var storageGranted by mutableStateOf(repo.isStoragePermissionGranted())
        private set
    var rootAvailable by mutableStateOf(false)
        private set
    var rootEnabled by mutableStateOf(prefs.rootEnabled)
        private set

    // ---------------------------------------------------------------- features

    var collection by mutableStateOf(CollectionState(""))
        private set
    var analyzer by mutableStateOf<AnalyzerReport?>(null)
        private set
    var analyzerRunning by mutableStateOf(false)
        private set
    var analyzerRoot by mutableStateOf<Location?>(null)
        private set
    var apps by mutableStateOf<List<AppEntry>>(emptyList())
        private set
    var appsLoading by mutableStateOf(false)
        private set
    var trashItems by mutableStateOf<List<TrashItem>>(emptyList())
        private set
    var searchQuery by mutableStateOf("")
        private set
    var searchContent by mutableStateOf(false)
        private set
    var searchResults by mutableStateOf<List<FileEntry>>(emptyList())
        private set
    var searchMatches by mutableStateOf<List<SearchMatch>>(emptyList())
        private set
    var searchRunning by mutableStateOf(false)
        private set
    var searchScope by mutableStateOf(SearchScope.THIS_FOLDER)
        private set
    var searchFilters by mutableStateOf(SearchFilters())
        private set
    var searchUseRegex by mutableStateOf(false)
        private set
    var searchArchives by mutableStateOf(false)
        private set
    var searchExclude by mutableStateOf("")
        private set
    var searchError by mutableStateOf<String?>(null)
        private set
    var searchProgress by mutableStateOf("")
        private set
    var recentSearches by mutableStateOf(prefs.recentSearches())
        private set

    private var primaryRequest = 0
    private var secondaryRequest = 0
    private var searchJob: Job? = null
    private var organizePlanJob: Job? = null
    private var cleanupJob: Job? = null
    private var activeOperationJob: Job? = null
    val pendingTransfers = androidx.compose.runtime.mutableStateListOf<QueuedTransfer>()
    val undoItems = androidx.compose.runtime.mutableStateListOf<UndoItem>()
    var transferActive by mutableStateOf(false)
        private set
    var paused by mutableStateOf(false)
        private set

    private val pauseLock = java.util.concurrent.locks.ReentrantLock()
    private val resumeSignal = pauseLock.newCondition()

    private fun updatePauseState(value: Boolean) = pauseLock.withLock {
        paused = value
        if (!value) resumeSignal.signalAll()
    }

    fun togglePause() { if (transferActive) updatePauseState(!paused) }

    private fun rememberUndo(item: UndoItem) {
        undoItems.add(0, item)
        if (undoItems.size > 60) undoItems.removeAt(undoItems.lastIndex)
    }

    fun undo(items: List<UndoItem>) {
        if (operation != null || items.isEmpty()) return
        startOperation(OperationState(title = "Undo")) {
            for (item in items.toList()) {
                if (item !in undoItems) continue
                val restored = withContext(Dispatchers.IO) {
                    item.change?.restore() ?: item.trash?.let { saved ->
                        trashStore.list().firstOrNull { it.id == saved.id }?.let { trashStore.restore(it) }
                    } ?: false
                }
                if (restored) undoItems.remove(item)
                else showMessage("Could not undo ${item.label}. Check the original and destination paths.")
            }
            refreshPane(false)
            refreshPane(true)
        }
    }

    private fun nextTransfer() {
        if (pendingTransfers.isNotEmpty()) pendingTransfers.removeAt(0).start()
        else app.stopService(Intent(app, TransferService::class.java))
    }
    private val operationRetries = mutableMapOf<String, suspend () -> Unit>()
    private val screenHistory = mutableListOf<Screen>()

    init {
        viewModelScope.launch { workspace.custom.load() }
        refreshVolumes()
        rootAvailable = RootShell.isAvailable()
        val start = restoreLocation(prefs.lastLocationKey) ?: defaultStartLocation()
        val secondStart = restoreLocation(prefs.lastLocationSecondKey) ?: start
        primary = PaneState(location = start)
        secondary = PaneState(location = secondStart)
        tabs = listOf(BrowserTab(id = 1, location = start))
        loadPane(primaryPane = true, start, addHistory = false)
        loadPane(primaryPane = false, secondStart, addHistory = false)
        viewModelScope.launch(Dispatchers.IO) { trashStore.purgeExpired() }
        loadHomeRecents()
    }

    private fun restoreLocation(key: String?): Location? {
        val parsed = key?.let { Location.fromKey(it) } ?: return null
        return when (parsed) {
            is Location.Local -> parsed.takeIf {
                repo.exists(it) && !it.path.startsWith(app.filesDir.absolutePath)
            }
            else -> parsed
        }
    }

    private fun updateActivePane(secondary: Boolean) {
        if (activePaneSecondary != secondary) {
            activePaneSecondary = secondary
            prefs.activePaneSecondary = secondary
        }
    }

    fun setActiveWindow(secondary: Boolean) = updateActivePane(secondary)

    private fun defaultStartLocation(): Location {
        val external = Environment.getExternalStorageDirectory()
        return if (repo.isStoragePermissionGranted() && external.canRead()) {
            Location.Local(external.absolutePath)
        } else {
            Location.Local(app.filesDir.absolutePath)
        }
    }

    // -------------------------------------------------------------- navigation

    fun refreshStorageState() {
        storageGranted = repo.isStoragePermissionGranted()
        refreshVolumes()
    }

    fun refreshVolumes() {
        volumes = StorageVolumes.discover(app)
    }

    fun onHome() {
        screenHistory.clear()
        screen = Screen.Home
        loadHomeRecents()
    }

    private var recentsJob: Job? = null
    private var collectionJob: Job? = null
    var partialMedia by mutableStateOf(false)
        private set

    fun refreshMediaAccess() {
        if (android.os.Build.VERSION.SDK_INT < 33) return
        fun granted(permission: String) = app.checkSelfPermission(permission) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
        partialMedia = android.os.Build.VERSION.SDK_INT >= 34 &&
            granted(android.Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) &&
            !(granted(android.Manifest.permission.READ_MEDIA_IMAGES) && granted(android.Manifest.permission.READ_MEDIA_VIDEO))
        loadHomeRecents(force = true)
        if (screen == Screen.Collection) loadCollection(collection)
    }

    fun loadHomeRecents(force: Boolean = false) {
        if (!force && homeRecents.isNotEmpty()) return
        recentsJob?.cancel()
        recentsJob = viewModelScope.launch {
            homeRecents = withContext(Dispatchers.IO) {
                runCatching { media.recent(8) }.getOrDefault(emptyList())
            }
        }
    }

    fun onBrowser() {
        if (tabs.isEmpty()) return
        screen = Screen.Browser
    }

    fun onSettings() = showScreen(Screen.Settings)

    fun onAbout() = showScreen(Screen.About)

    fun openSearch(scope: SearchScope = searchScope) {
        searchScope = scope
        showScreen(Screen.Search)
    }

    private fun showScreen(target: Screen) {
        if (screen == target) return
        screenHistory += screen
        if (screenHistory.size > 30) screenHistory.removeAt(0)
        screen = target
    }

    private fun popScreen(): Boolean {
        val previous = screenHistory.removeLastOrNull() ?: return false
        screen = previous
        return true
    }

    fun navigateBack(): Boolean = onBack()

    fun openLocation(location: Location, secondaryPane: Boolean = false, addHistory: Boolean = true) {
        updateActivePane(secondaryPane)
        if (!secondaryPane) {
            if (screen is Screen.Home || screen is Screen.Browser) screen = Screen.Browser
            else showScreen(Screen.Browser)
        }
        loadPane(primaryPane = !secondaryPane, location, addHistory)
    }

    fun goBackActive(): Boolean = goBack(secondaryPane = dualPane && activePaneSecondary)

    fun navigateUpActive() {
        navigateUp(secondaryPane = dualPane && activePaneSecondary)
    }

    fun navigateUp(secondaryPane: Boolean = false) {
        updateActivePane(secondaryPane)
        val pane = if (secondaryPane) secondary else primary
        val parent = pane.location?.let(repo::parent)
        if (parent != null) {
            openLocation(parent, secondaryPane, addHistory = false)
        } else if (!popScreen()) {
            screen = Screen.Home
        }
    }

    fun goBack(secondaryPane: Boolean = false): Boolean {
        updateActivePane(secondaryPane)
        val pane = if (secondaryPane) secondary else primary
        val previous = pane.history.lastOrNull() ?: return false
        val newHistory = pane.history.dropLast(1)
        if (!secondaryPane) screen = Screen.Browser
        paneRequest(secondaryPane)
        if (secondaryPane) {
            secondary = secondary.copy(history = newHistory)
        } else {
            primary = primary.copy(history = newHistory)
        }
        loadPane(primaryPane = !secondaryPane, previous, addHistory = false, preserveHistory = true)
        return true
    }

    /** Returns true when the app handled back itself. */
    fun onBack(): Boolean {
        if (screen !is Screen.Home && screen !is Screen.Browser) {
            if (!popScreen()) screen = Screen.Home
            return true
        }
        if (screen is Screen.Browser) {
            if (activePaneSecondary) {
                if (secondary.selection.isNotEmpty()) {
                    secondary = secondary.copy(selection = emptySet())
                    return true
                }
                if (secondary.history.isNotEmpty()) return goBack(secondaryPane = true)
            } else {
                if (primary.selection.isNotEmpty()) {
                    primary = primary.copy(selection = emptySet())
                    return true
                }
                if (primary.history.isNotEmpty()) return goBack()
            }
            if (screenHistory.isNotEmpty()) return popScreen()
            screen = Screen.Home
            return true
        }
        return false
    }

    fun loadPane(
        primaryPane: Boolean,
        location: Location,
        addHistory: Boolean = true,
        preserveHistory: Boolean = false,
    ) {
        val current = if (primaryPane) primary else secondary
        val history = when {
            preserveHistory -> current.history
            addHistory && current.location != null && current.location != location ->
                current.history + current.location

            addHistory -> current.history
            else -> emptyList()
        }
        val request = paneRequest(primaryPane)
        val next = current.copy(
            location = location,
            history = history,
            loading = true,
            error = null,
            selection = if (preserveHistory && current.location == location) current.selection else emptySet(),
            entries = if (current.location == location) current.entries else emptyList(),
        )
        if (primaryPane) primary = next else secondary = next
        if (primaryPane && activeTab in tabs.indices) {
            tabs = tabs.mapIndexed { index, tab ->
                if (index == activeTab) tab.copy(location = location, history = history) else tab
            }
        }
        if (primaryPane) prefs.lastLocationKey = location.key else prefs.lastLocationSecondKey = location.key
        if (!preserveHistory || current.location != location) {
            prefs.pushRecent(location.key)
            recentKeys = prefs.recentLocations()
        }
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching { repo.list(location, showHidden, sortFor(location)) }
            }
            withContext(Dispatchers.Main.immediate) {
                val stillCurrent = if (primaryPane) primaryRequest == request else secondaryRequest == request
                if (!stillCurrent) return@withContext
                val entries = result.getOrDefault(emptyList())
                val error = result.exceptionOrNull()?.message
                if (location is Location.Remote) {
                    remoteErrors = if (error == null) remoteErrors - location.profileId
                    else remoteErrors + (location.profileId to error)
                }
                val latest = if (primaryPane) primary else secondary
                val selection = if (latest.selection.isEmpty()) emptySet() else
                    entries.mapNotNull { it.location.key.takeIf(latest.selection::contains) }.toSet()
                val loaded = latest.copy(entries = entries, selection = selection, loading = false, error = error)
                if (primaryPane) primary = loaded else secondary = loaded
            }
        }
    }

    /** Reloads the pane after a mutation without changing history. */
    fun refreshPane(secondaryPane: Boolean = false) {
        val pane = if (secondaryPane) secondary else primary
        val location = pane.location ?: return
        loadPane(
            primaryPane = !secondaryPane,
            location = location,
            addHistory = false,
            preserveHistory = true,
        )
    }

    private fun paneRequest(primaryPane: Boolean): Int {
        return if (primaryPane) {
            primaryRequest++
            primaryRequest
        } else {
            secondaryRequest++
            secondaryRequest
        }
    }

    // ------------------------------------------------------------------ tabs

    fun addTab() {
        updateActivePane(false)
        val location = primary.location ?: defaultStartLocation()
        val tab = BrowserTab(id = System.currentTimeMillis(), location = location)
        tabs = tabs + tab
        activeTab = tabs.lastIndex
        loadPane(primaryPane = true, location = location, addHistory = false)
    }

    fun selectTab(index: Int) {
        if (index !in tabs.indices || index == activeTab) return
        updateActivePane(false)
        activeTab = index
        loadPane(primaryPane = true, tabs[index].location, addHistory = false, preserveHistory = true)
        primary = primary.copy(history = tabs[index].history)
    }

    fun closeTab(index: Int) {
        if (tabs.size <= 1) {
            tabs = listOf(BrowserTab(id = System.currentTimeMillis(), location = primary.location ?: defaultStartLocation()))
            activeTab = 0
            return
        }
        val next = tabs.filterIndexed { i, _ -> i != index }
        val newActive = when {
            activeTab > index -> activeTab - 1
            activeTab == index -> index.coerceAtMost(next.lastIndex)
            else -> activeTab
        }
        tabs = next
        activeTab = newActive
        loadPane(primaryPane = true, next[newActive].location, addHistory = false)
    }

    // ------------------------------------------------------------- selection

    fun toggleSelection(entry: FileEntry, secondaryPane: Boolean = false) {
        updateActivePane(secondaryPane)
        val pane = if (secondaryPane) secondary else primary
        val key = entry.location.key
        val selection = if (key in pane.selection) pane.selection - key else pane.selection + key
        if (secondaryPane) secondary = secondary.copy(selection = selection)
        else primary = primary.copy(selection = selection)
    }

    fun clearSelection(secondaryPane: Boolean = false) {
        if (secondaryPane) secondary = secondary.copy(selection = emptySet())
        else primary = primary.copy(selection = emptySet())
    }

    fun selectAll(secondaryPane: Boolean = false) {
        updateActivePane(secondaryPane)
        val pane = if (secondaryPane) secondary else primary
        val selection = pane.entries.map { it.location.key }.toSet()
        if (secondaryPane) secondary = secondary.copy(selection = selection)
        else primary = primary.copy(selection = selection)
    }

    // ---------------------------------------------------------------- opening

    fun openEntry(entry: FileEntry) {
        if (entry.isDirectory) {
            openLocation(entry.location)
            return
        }
        when {
            entry.kind == EntryKind.IMAGE -> {
                val images = siblingImages(entry)
                showScreen(Screen.ImageViewer(images, images.indexOfFirst { it.location.key == entry.location.key }.coerceAtLeast(0)))
            }

            entry.kind == EntryKind.VIDEO || entry.kind == EntryKind.AUDIO ->
                showScreen(Screen.MediaPlayer(entry))

            entry.kind == EntryKind.DOCUMENT && entry.extension == "pdf" ->
                showScreen(Screen.PdfViewer(entry))

            entry.kind == EntryKind.ARCHIVE -> showScreen(Screen.ArchiveViewer(entry))
            entry.kind == EntryKind.TEXT -> showScreen(Screen.TextEditor(entry))
            entry.kind == EntryKind.APK -> install(entry)
            else -> openWith(entry)
        }
    }

    private fun siblingImages(entry: FileEntry): List<FileEntry> {
        val source = when (screen) {
            is Screen.Collection -> collection.entries
            is Screen.Search -> searchResults
            else -> primary.entries
        }
        val siblings = source.filter { it.kind == EntryKind.IMAGE }
        return if (entry.location.key in siblings.map { it.location.key }) siblings else listOf(entry)
    }

    fun openWith(entry: FileEntry) {
        viewModelScope.launch {
            val uri = shareUri(entry) ?: run {
                message = "Could not prepare ${entry.name}"
                return@launch
            }
            val mime = repo.mimeType(entry.name)
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, mime)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            pendingIntent = Intent.createChooser(intent, "Open ${entry.name}")
        }
    }

    fun share(entries: List<FileEntry>) {
        if (entries.isEmpty()) return
        runOperation(OperationState(title = "Preparing", detail = "Collecting files…")) {
            val uris = withContext(Dispatchers.IO) {
                entries.mapNotNull { runCatching { shareUriBlocking(it) }.getOrNull() }
            }
            check(uris.isNotEmpty()) { "Could not share these files" }
            val mime = repo.mimeType(entries.first().name)
            val intent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND)
                    .setType(mime)
                    .putExtra(Intent.EXTRA_STREAM, uris.first())
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE)
                    .setType(if (entries.all { it.kind == entries.first().kind }) mime else "*/*")
                    .putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
            }.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            pendingIntent = Intent.createChooser(intent, "Share")
        }
    }

    fun install(entry: FileEntry) {
        viewModelScope.launch {
            val uri = shareUri(entry) ?: return@launch
            pendingIntent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(uri, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private suspend fun shareUri(entry: FileEntry): Uri? = withContext(Dispatchers.IO) {
        shareUriBlocking(entry)
    }

    private fun shareUriBlocking(entry: FileEntry): Uri? {
        entry.documentUri?.let { return it.toUri() }
        val local = entry.location as? Location.Local
        val file = if (local != null) {
            File(local.path)
        } else {
            val cache = File(app.cacheDir, "share-${System.nanoTime()}-${entry.name}")
            repo.openInput(entry)?.use { input ->
                cache.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            cache
        }
        return FileProvider.getUriForFile(
            app,
            "${app.packageName}.fileprovider",
            file,
        )
    }

    fun consumeIntent() {
        pendingIntent = null
    }

    fun showMessage(text: String, actionLabel: String? = null, action: (() -> Unit)? = null) {
        message = text
        messageAction = actionLabel?.let { SnackbarAction(it, action ?: {}) }
    }

    fun consumeMessage() {
        message = null
        messageAction = null
    }

    fun onOperations() = showScreen(Screen.Operations)

    fun cancelOperation() {
        activeOperationJob?.cancel()
        updatePauseState(false)
    }

    fun clearOperationHistory() {
        if (activeOperationJob?.isActive == true) return
        operationHistory = emptyList()
        operationRetries.clear()
        prefs.operationHistoryJson = null
    }

    fun canRetryOperation(id: String): Boolean = operationRetries.containsKey(id)

    fun retryOperation(id: String) {
        val retry = operationRetries[id] ?: return
        startOperation(
            OperationState(id = id, title = operationHistory.firstOrNull { it.id == id }?.title ?: "Retrying"),
            retry = retry,
        ) { retry() }
    }

    /**
     * Every long operation is tracked and cancellable. Clearing the active state
     * in finally guarantees the dialog cannot get stuck after cancellation.
     */
    private fun runOperation(
        state: OperationState,
        retry: (suspend () -> Unit)? = null,
        block: suspend () -> Unit,
    ) = startOperation(state, retry, block)

    private fun startOperation(
        state: OperationState,
        retry: (suspend () -> Unit)? = null,
        block: suspend () -> Unit,
    ) {
        if (operation != null) {
            showMessage("Another operation is already running")
            return
        }
        operation = state
        operationHistory = listOf(OperationRecord(state.id, state.title, OperationStatus.RUNNING, state.detail)) +
            operationHistory.filterNot { it.id == state.id }
        prefs.operationHistoryJson = OperationHistoryCodec.encode(operationHistory)
        if (retry != null) operationRetries[state.id] = retry
        activeOperationJob = viewModelScope.launch(start = kotlinx.coroutines.CoroutineStart.LAZY) {
            var failures = emptyList<String>()
            try {
                block()
                recordOperation(
                    state.id,
                    OperationStatus.COMPLETED,
                    operation?.detail ?: "Completed",
                    failures,
                    operation?.bytesCopied ?: 0L,
                    operation?.bytesTotal ?: 0L,
                )
            } catch (e: CancellationException) {
                recordOperation(state.id, OperationStatus.CANCELLED, "Cancelled", bytesCopied = operation?.bytesCopied ?: 0L, bytesTotal = operation?.bytesTotal ?: 0L)
                message = "Cancelled"
            } catch (e: Exception) {
                failures = listOf(e.message ?: "Operation failed")
                recordOperation(state.id, OperationStatus.FAILED, e.message ?: "Operation failed", failures, operation?.bytesCopied ?: 0L, operation?.bytesTotal ?: 0L)
                message = e.message ?: "Operation failed"
            } finally {
                operation = null
                activeOperationJob = null
                updatePauseState(false)
                transferActive = false
                if (viewModelScope.coroutineContext[Job]?.isActive == true) nextTransfer()
            }
        }
        activeOperationJob?.start()
    }

    private fun recordOperation(
        id: String,
        status: OperationStatus,
        detail: String,
        failures: List<String> = emptyList(),
        bytesCopied: Long = 0L,
        bytesTotal: Long = 0L,
    ) {
        operationHistory = operationHistory.map {
            if (it.id == id) it.copy(status = status, detail = detail, failures = failures, bytesCopied = bytesCopied, bytesTotal = bytesTotal) else it
        }
        prefs.operationHistoryJson = OperationHistoryCodec.encode(operationHistory)
    }

    // -------------------------------------------------------------- clipboard

    fun copySelection(secondaryPane: Boolean = false) {
        val pane = if (secondaryPane) secondary else primary
        if (pane.selection.isEmpty()) return
        setClipboard(pane.selectedEntries, move = false)
        clearSelection(secondaryPane)
    }

    fun cutSelection(secondaryPane: Boolean = false) {
        val pane = if (secondaryPane) secondary else primary
        if (pane.selection.isEmpty()) return
        setClipboard(pane.selectedEntries, move = true)
        clearSelection(secondaryPane)
    }

    fun setClipboard(entries: List<FileEntry>, move: Boolean) {
        if (entries.isEmpty()) return
        clips.removeAll { it.entries == entries && it.move == move }
        clipboard = null
        val next = ClipboardState(entries.toList(), move)
        clips.add(0, next)
        if (clips.size > 12) clips.removeAt(clips.lastIndex)
        clipboard = next
        if (screen !is Screen.Browser) {
            showMessage(entries.size.toString() + " item(s) ready to " + if (move) "move" else "copy")
        }
    }

    fun copyPath(entry: FileEntry) {
        val path = when (val location = entry.location) {
            is Location.Local -> location.path
            is Location.Root -> location.path
            is Location.Saf -> location.relativePath.ifBlank { location.name }
            is Location.Remote -> location.path
        }
        app.getSystemService(ClipboardManager::class.java)
            .setPrimaryClip(ClipData.newPlainText("File path", path))
        showMessage("Path copied")
    }

    fun conflictingNames(entries: List<FileEntry>, destination: Location): List<String> =
        entries.map { it.name }.filter { name ->
            when (val location = destination) {
                is Location.Local -> File(childPath(location.path, name)).exists()
                is Location.Root -> RootShell.run("test -e " + quote(location.path) + "/" + quote(name)).ok
                is Location.Saf -> repo.resolveSaf(location)?.findFile(name) != null
                is Location.Remote -> repo.listUnfiltered(destination).any { it.name == name }
            }
        }

    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"

    fun paste(
        secondaryPane: Boolean = false,
        conflictPolicy: ConflictPolicy = ConflictPolicy.KEEP_BOTH,
    ) {
        val clip = clipboard ?: return
        val destination = (if (secondaryPane) secondary else primary).location ?: return
        queueTransfer(clip, destination, secondaryPane, conflictPolicy)
    }

    private fun queueTransfer(clip: ClipboardState, destination: Location, secondaryPane: Boolean, policy: ConflictPolicy) {
        val id = UUID.randomUUID().toString()
        val title = (if (clip.move) "Move " else "Copy ") + clip.entries.size + " → " + locationTitle(destination)
        val retry: suspend () -> Unit = { executePaste(id, clip, destination, secondaryPane, policy) }
        val request = QueuedTransfer(id, title) {
            startOperation(OperationState(id = id, title = title), retry) { retry() }
        }
        if (operation != null) {
            pendingTransfers.add(request)
            showMessage("Transfer queued")
        } else request.start()
        if (clipboard === clip) clipboard = null
    }

    private suspend fun executePaste(
        id: String,
        clip: ClipboardState,
        destination: Location,
        secondaryPane: Boolean,
        conflictPolicy: ConflictPolicy,
    ) {
        transferActive = true
        bestEffort { app.startForegroundService(Intent(app, TransferService::class.java)) }
        var lastUpdateNanos = 0L
        var lastByteCount = 0L
        var smoothedBytesPerSecond = 0.0
        val result = withContext(Dispatchers.IO) {
            val context = currentCoroutineContext()
            val progress: (com.anatej.filemanager.core.OperationProgress) -> Unit = progress@{ value ->
                context.ensureActive()
                if (paused) {
                    pauseLock.withLock {
                        while (paused) {
                            context.ensureActive()
                            resumeSignal.await(250L, java.util.concurrent.TimeUnit.MILLISECONDS)
                        }
                    }
                    context.ensureActive()
                    lastUpdateNanos = 0L
                }
                val now = System.nanoTime()
                if (lastUpdateNanos > 0L && now - lastUpdateNanos < 100_000_000L && value.name.isNotEmpty()) {
                    return@progress
                }
                val elapsedSeconds = if (lastUpdateNanos == 0L) 0.0 else (now - lastUpdateNanos) / 1_000_000_000.0
                val byteDelta = (value.bytesCopied - lastByteCount).coerceAtLeast(0L)
                if (elapsedSeconds > 0.0 && byteDelta > 0L) {
                    val instant = byteDelta / elapsedSeconds
                    smoothedBytesPerSecond = if (smoothedBytesPerSecond == 0.0) instant
                    else smoothedBytesPerSecond * 0.65 + instant * 0.35
                }
                lastUpdateNanos = now
                lastByteCount = value.bytesCopied
                val speed = smoothedBytesPerSecond.toLong()
                val eta = if (speed > 0L && value.bytesTotal > value.bytesCopied) {
                    (value.bytesTotal - value.bytesCopied) / speed
                } else null
                operation = operation?.copy(
                    detail = value.name.ifBlank { "Finishing…" },
                    progress = value.byteFraction ?: value.fraction,
                    current = value.current,
                    total = value.total,
                    bytesCopied = value.bytesCopied,
                    bytesTotal = value.bytesTotal,
                    fileBytesCopied = value.fileBytesCopied,
                    fileBytesTotal = value.fileBytesTotal,
                    bytesPerSecond = speed,
                    etaSeconds = eta,
                )
            }
            if (clip.move) ops.move(clip.entries, destination, progress, { _, _ -> conflictPolicy })
            else ops.copy(clip.entries, destination, progress, { _, _ -> conflictPolicy })
        }
        val changes = withContext(Dispatchers.IO) {
            result.movedPaths.mapNotNull { (from, to) -> LocalChange.capture(from, to) }
        }
        changes.forEach { rememberUndo(UndoItem("Move · " + it.current.name, change = it)) }
        if (result.ok && result.skipped == 0) discardClip(clip)
        val affected = buildSet {
            add(destination.key)
            if (clip.move) clip.entries.mapNotNullTo(this) { repo.parent(it.location)?.key }
        }
        for (side in listOf(secondaryPane, !secondaryPane)) {
            if (pane(side).location?.key in affected) refreshPane(side)
        }
        if (result.failed.isNotEmpty()) error(result.failed.joinToString("\n").take(700))
        feedback++
        val summary = result.succeeded.toString() + " item(s) " + if (clip.move) "moved" else "copied"
        showMessage(if (result.skipped > 0) summary + ", " + result.skipped + " skipped" else summary)
    }

    fun clearClipboard() {
        clipboard?.let(::discardClip)
    }

    // ------------------------------------------------------------------ mutate

    fun createFolder(name: String, secondaryPane: Boolean = false) {
        val location = (if (secondaryPane) secondary else primary).location ?: return
        viewModelScope.launch {
            val created = withContext(Dispatchers.IO) { repo.createDirectory(location, name) }
            message = if (created != null) "Folder created" else "Could not create folder"
            refreshPane(secondaryPane)
        }
    }

    fun createFile(name: String, secondaryPane: Boolean = false) {
        val location = (if (secondaryPane) secondary else primary).location ?: return
        viewModelScope.launch {
            val created = withContext(Dispatchers.IO) { repo.createFile(location, name) }
            message = if (created != null) "File created" else "Could not create file"
            refreshPane(secondaryPane)
        }
    }

    suspend fun hasRenameConflict(entry: FileEntry, newName: String): Boolean = withContext(Dispatchers.IO) {
        val parent = repo.parent(entry.location) ?: return@withContext false
        repo.listUnfiltered(parent).any {
            it.name.equals(newName, ignoreCase = true) && it.location.key != entry.location.key
        }
    }

    fun rename(
        entry: FileEntry,
        newName: String,
        secondaryPane: Boolean = false,
        conflictPolicy: ConflictPolicy = ConflictPolicy.REPLACE,
    ) {
        viewModelScope.launch {
            var finalName = newName
            var replaced = false
            val result = withContext(Dispatchers.IO) {
                val parent = repo.parent(entry.location)
                val existing = parent?.let { location ->
                    repo.listUnfiltered(location).firstOrNull {
                        it.name.equals(newName, ignoreCase = true) && it.location.key != entry.location.key
                    }
                }
                when {
                    existing == null -> repo.rename(entry, newName)
                    conflictPolicy == ConflictPolicy.SKIP -> null
                    conflictPolicy == ConflictPolicy.KEEP_BOTH -> {
                        finalName = ops.uniqueName(parent, newName)
                        repo.rename(entry, finalName)
                    }
                    conflictPolicy == ConflictPolicy.REPLACE -> {
                        replaced = true
                        repo.delete(existing) && repo.rename(entry, newName)
                    }
                    else -> false
                }
            }
            if (result == true && !replaced && entry.location is Location.Local && finalName != entry.name) {
                val original = File(entry.location.path)
                val change = withContext(Dispatchers.IO) { LocalChange.capture(original, File(original.parentFile, finalName)) }
                change?.let { rememberUndo(UndoItem("Rename · $finalName", change = it)) }
            }
            message = when {
                result == null -> "Rename skipped"
                result -> "Renamed to " + finalName
                else -> "Could not rename"
            }
            refreshPane(secondaryPane)
        }
    }

    fun delete(entries: List<FileEntry>, permanently: Boolean = false, secondaryPane: Boolean = false) {
        if (entries.isEmpty()) return
        val toTrash = !permanently && prefs.useRecycleBin
        val id = UUID.randomUUID().toString()
        val retry: suspend () -> Unit = { executeDelete(id, entries, toTrash, secondaryPane) }
        startOperation(
            OperationState(id = id, title = if (toTrash) "Moving to recycle bin" else "Deleting", detail = "Starting…"),
            retry = retry,
        ) { retry() }
    }

    private suspend fun executeDelete(
        id: String,
        entries: List<FileEntry>,
        toTrash: Boolean,
        secondaryPane: Boolean,
    ) {
        val result: DeleteResult = withContext(Dispatchers.IO) {
            if (!toTrash) {
                var count = 0
                val failures = mutableListOf<String>()
                entries.forEach { entry -> if (repo.delete(entry)) count++ else failures += entry.name }
                DeleteResult(count, failures)
            } else {
                val trashResult = trashStore.moveToTrash(entries)
                DeleteResult(trashResult.succeeded, trashResult.failed, trashResult.trashed)
            }
        }
        refreshPane(secondaryPane)
        val deleted = result.trashed.map { UndoItem("Delete · " + it.name, trash = it) }
        deleted.forEach(::rememberUndo)
        if (result.failed.isNotEmpty()) error(result.failed.joinToString("\n").take(700))
        if (deleted.isNotEmpty()) {
            showMessage("${deleted.size} moved to recycle bin", "Undo") { undo(deleted) }
        } else {
            showMessage(result.succeeded.toString() + " item(s) deleted")
        }
    }

    private data class DeleteResult(val succeeded: Int, val failed: List<String>, val trashed: List<TrashItem> = emptyList())

    fun batchRename(entries: List<FileEntry>, pattern: String) {
        if (entries.isEmpty()) return
        runOperation(OperationState(title = "Renaming", detail = "Starting…")) {
            val changes = mutableListOf<LocalChange>()
            val result = withContext(Dispatchers.IO) {
                var count = 0
                val failures = mutableListOf<String>()
                entries.forEachIndexed { index, entry ->
                    val dot = entry.name.lastIndexOf('.')
                    val base = if (dot > 0) entry.name.substring(0, dot) else entry.name
                    val extension = if (dot > 0) entry.name.substring(dot + 1) else ""
                    var next = pattern
                        .replace("{name}", base)
                        .replace("{ext}", extension)
                        .replace("{n}", (index + 1).toString())
                    if (next.isBlank()) next = entry.name
                    if (dot > 0 && extension.isNotEmpty() && !next.endsWith(".$extension")) {
                        next = "$next.$extension"
                    }
                    val parent = repo.parent(entry.location)
                    val conflict = parent != null && repo.listUnfiltered(parent).any {
                        it.name.equals(next, ignoreCase = true) && it.location.key != entry.location.key
                    }
                    val safeName = if (conflict) ops.uniqueName(parent, next) else next
                    if (repo.rename(entry, safeName)) {
                        count++
                        if (entry.location is Location.Local && entry.name != safeName) {
                            val old = File(entry.location.path)
                            LocalChange.capture(old, File(old.parentFile, safeName))?.let(changes::add)
                        }
                    } else failures += entry.name
                }
                DeleteResult(count, failures)
            }
            changes.forEach { rememberUndo(UndoItem("Rename · " + it.current.name, change = it)) }
            refreshPane(false)
            refreshPane(true)
            message = if (result.failed.isEmpty()) "${result.succeeded} renamed" else
                "${result.succeeded} renamed, ${result.failed.size} failed"
        }
    }

    fun compress(entries: List<FileEntry>, secondaryPane: Boolean = false) {
        val destination = (if (secondaryPane) secondary else primary).location as? Location.Local ?: run {
            message = "Choose a local folder to create the archive"
            return
        }
        runOperation(OperationState(title = "Compressing", detail = "Reading files…")) {
            val result = withContext(Dispatchers.IO) {
                val tempFiles = mutableListOf<File>()
                runCatching {
                    val sources = entries.map { entry ->
                        val local = entry.location as? Location.Local
                        if (local != null) {
                            File(local.path)
                        } else {
                            val tempDir = File(app.cacheDir, "zip-${UUID.randomUUID()}")
                            tempDir.mkdirs()
                            val temp = File(tempDir, entry.name)
                            repo.openInput(entry)?.use { input ->
                                temp.outputStream().use { output -> input.copyTo(output) }
                            } ?: error("Could not read ${entry.name}")
                            tempFiles += tempDir
                            temp
                        }
                    }
                    val base = if (entries.size == 1) {
                        entries.first().name.substringBeforeLast('.')
                    } else {
                        "Archive"
                    }
                    val targetName = ops.uniqueName(destination, "$base.zip")
                    val target = File(childPath(destination.path, targetName))
                    val created = ArchiveManager.createZip(sources, target) { name ->
                        operation = operation?.copy(detail = name.ifBlank { "Compressing…" })
                    }.getOrThrow()
                    created
                }.also {
                    tempFiles.forEach { dir -> dir.deleteRecursively() }
                }
            }
            refreshPane(secondaryPane)
            message = result.fold(
                onSuccess = { "Archive created" },
                onFailure = { "Could not create archive: ${it.message}" },
            )
        }
    }

    private fun availableBytes(directory: File): Long = runCatching {
        val probe = if (directory.exists()) directory else (directory.parentFile ?: directory)
        StatFs(probe.absolutePath).availableBytes
    }.getOrDefault(0L)

    private fun sameStorageVolume(archive: File, destination: File): Boolean {
        val roots = (volumes.map { it.location.path } + Environment.getExternalStorageDirectory().absolutePath)
            .map { it.trimEnd('/') }
            .distinct()
        val archivePath = archive.absolutePath
        val destinationPath = destination.absolutePath
        return roots.any { root ->
            archivePath.startsWith(root + "/") && destinationPath.startsWith(root + "/")
        }
    }

    fun requestExtraction(entry: FileEntry, password: String? = null, secondaryPane: Boolean = false) {
        val destination = (if (secondaryPane) secondary else primary).location as? Location.Local ?: run {
            message = "Choose a local folder to extract into"
            return
        }
        extractionPreflightLoading = true
        viewModelScope.launch {
            val preflight = withContext(Dispatchers.IO) {
                val local = entry.location as? Location.Local
                val archiveFile = local?.let { File(it.path) }?.takeIf { it.isFile }
                val lowerName = entry.name.lowercase(java.util.Locale.ROOT)
                val isZip = lowerName.endsWith(".zip")
                val isStream = lowerName.endsWith(".gz") || lowerName.endsWith(".bz2") || lowerName.endsWith(".xz")
                val listing: ArchiveListing? = archiveFile?.let { file ->
                    runCatching { ArchiveManager.list(file, password) }.getOrNull()
                }
                val entries = listing?.entries.orEmpty()
                val note = listing?.note
                val extractedBytes: Long? = when {
                    listing == null -> null
                    isStream -> null
                    entries.isEmpty() && note != null -> null
                    else -> listing.totalSize
                }
                val isEstimate = isStream
                val archiveSize = archiveFile?.length() ?: entry.size.coerceAtLeast(0L)
                val destinationDir = File(destination.path)
                val freeBytes = availableBytes(destinationDir)
                val margin = ArchiveSpacePlanner.safetyMargin(extractedBytes)
                val allowSpaceSaving = isZip && archiveFile != null && password.isNullOrBlank() &&
                    sameStorageVolume(archiveFile, destinationDir) && entries.any { !it.isDirectory }
                val plan = ArchiveSpacePlanner.plan(
                    archiveSize = archiveSize,
                    extractedBytes = extractedBytes,
                    freeBytes = freeBytes,
                    safetyMarginBytes = margin,
                    zipEntries = if (isZip) entries else null,
                    allowSpaceSaving = allowSpaceSaving,
                )
                ExtractionPreflight(
                    entry = entry,
                    secondaryPane = secondaryPane,
                    password = password,
                    destination = destination,
                    archiveFile = archiveFile,
                    archiveEntries = entries,
                    archiveSize = archiveSize,
                    extractedBytes = extractedBytes,
                    entryCount = entries.size,
                    isZip = isZip,
                    isLocal = archiveFile != null,
                    isEstimate = isEstimate,
                    freeBytes = freeBytes,
                    safetyMarginBytes = margin,
                    fitsNormal = plan.fitsNormal,
                    canSpaceSaving = plan.canSpaceSaving,
                    highCompressionRatio = plan.highCompressionRatio,
                    neededMoreBytes = plan.neededMoreBytes,
                )
            }
            extractionPreflightLoading = false
            extractionPreflight = preflight
        }
    }

    fun dismissExtractionPreflight() {
        extractionPreflight = null
        extractionPreflightLoading = false
    }

    fun requestCreate(folder: Boolean) {
        browserBarAction = if (folder) BrowserBarAction.FOLDER else BrowserBarAction.FILE
    }

    fun triggerBrowserBarAction() {
        browserBarAction = if (clipboard != null) BrowserBarAction.PASTE else BrowserBarAction.ADD
    }

    fun consumeBrowserBarAction() {
        browserBarAction = null
    }

    fun confirmExtraction(mode: ExtractionMode, deleteArchiveAfter: Boolean) {
        val preflight = extractionPreflight ?: return
        extractionPreflight = null
        extractionPreflightLoading = false
        when (mode) {
            ExtractionMode.NORMAL -> extract(
                preflight.entry,
                preflight.password,
                preflight.secondaryPane,
                deleteArchiveAfter,
            )
            ExtractionMode.SPACE_SAVING -> extractSpaceSaving(preflight)
        }
    }

    fun extract(
        entry: FileEntry,
        password: String? = null,
        secondaryPane: Boolean = false,
        deleteArchiveAfter: Boolean = false,
    ) {
        val destination = (if (secondaryPane) secondary else primary).location as? Location.Local ?: run {
            message = "Choose a local folder to extract into"
            return
        }
        runOperation(OperationState(title = "Extracting", detail = entry.name)) {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val source = entry.location as? Location.Local
                    val archive = if (source != null) {
                        File(source.path)
                    } else {
                        val temp = File(app.cacheDir, "extract-${System.nanoTime()}-${entry.name}")
                        repo.openInput(entry)?.use { input ->
                            temp.outputStream().use { output -> input.copyTo(output) }
                        } ?: error("Could not read archive")
                        temp
                    }
                    try {
                        val folderName = ops.uniqueName(
                            destination,
                            ArchiveManager.suggestedExtractName(archive),
                        )
                        val target = File(childPath(destination.path, folderName))
                        val count = ArchiveManager.extract(archive, target, password) { name ->
                            operation = operation?.copy(detail = name.ifBlank { "Extracting…" })
                        }.getOrThrow()
                        val removed = if (deleteArchiveAfter) repo.delete(entry) else false
                        count to removed
                    } finally {
                        if (source == null) archive.delete()
                    }
                }
            }
            refreshPane(secondaryPane)
            message = result.fold(
                onSuccess = { (count, removed) ->
                    count.toString() + " file(s) extracted" + if (removed) " · archive removed" else ""
                },
                onFailure = { "Extraction failed: " + it.message },
            )
        }
    }

    private fun extractSpaceSaving(preflight: ExtractionPreflight) {
        if (preflight.archiveFile == null || !preflight.archiveFile.isFile) {
            message = "Space-saving mode requires a local ZIP archive"
            return
        }
        runOperation(
            OperationState(
                title = "Space-saving extraction",
                detail = preflight.entry.name,
                progress = 0f,
                current = 0,
                total = preflight.entryCount,
            ),
        ) {
            val result = try {
                Result.success(executeSpaceSaving(preflight))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
            refreshPane(preflight.secondaryPane)
            message = result.fold(
                onSuccess = { it },
                onFailure = { "Space-saving extraction failed: " + it.message },
            )
        }
    }

    private suspend fun executeSpaceSaving(preflight: ExtractionPreflight): String {
        val archive = preflight.archiveFile ?: error("Space-saving mode requires a local ZIP archive")
        val destination = preflight.destination
        val fileEntries = preflight.archiveEntries.filterNot { it.isDirectory }
        if (fileEntries.isEmpty()) error("This ZIP has no files to extract")
        val folderName = ops.uniqueName(destination, ArchiveManager.suggestedExtractName(archive))
        val target = File(childPath(destination.path, folderName))
        target.mkdirs()

        val directoryNames = preflight.archiveEntries.filter { it.isDirectory }.map { it.name }.toSet()
        if (directoryNames.isNotEmpty()) {
            withContext(Dispatchers.IO) {
                ArchiveManager.extractZipEntries(archive, target, directoryNames).getOrThrow()
            }
        }

        val totalFiles = fileEntries.size
        var remaining = fileEntries
        var doneFiles = 0
        var batchNumber = 0
        while (remaining.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            batchNumber++
            val freeBytes = withContext(Dispatchers.IO) { availableBytes(File(destination.path)) }
            val margin = ArchiveSpacePlanner.safetyMargin(preflight.extractedBytes)
            val currentArchiveSize = withContext(Dispatchers.IO) { archive.length() }
            val batch = ArchiveSpacePlanner.selectZipBatch(remaining, currentArchiveSize, freeBytes, margin)
            if (batch.isEmpty()) {
                error(
                    "Not enough free space to continue space-saving extraction. " +
                        remaining.size + " file(s) remain in the archive.",
                )
            }
            val names = batch.map { it.name }.toSet()
            operation = operation?.copy(
                detail = "Batch " + batchNumber + " · " + doneFiles + " of " + totalFiles + " files",
                progress = doneFiles.toFloat() / totalFiles.toFloat(),
                current = doneFiles,
                total = totalFiles,
            )
            withContext(Dispatchers.IO) {
                ArchiveManager.extractZipEntries(archive, target, names).getOrThrow()
            }
            remaining = remaining.filterNot { it.name in names }
            doneFiles = (totalFiles - remaining.size).coerceAtLeast(doneFiles)
            if (remaining.isEmpty()) {
                withContext(Dispatchers.IO) {
                    if (!archive.delete()) error("Extracted, but could not delete the archive")
                }
            } else {
                val temp = File(archive.parentFile, "." + archive.name + ".anatej-consume.tmp")
                withContext(Dispatchers.IO) {
                    try {
                        if (temp.exists()) temp.delete()
                        ArchiveManager.rewriteZipWithout(archive, names, temp).exceptionOrNull()?.let { throw it }
                        try {
                            Files.move(
                                temp.toPath(),
                                archive.toPath(),
                                StandardCopyOption.REPLACE_EXISTING,
                                StandardCopyOption.ATOMIC_MOVE,
                            )
                        } catch (_: Exception) {
                            Files.move(temp.toPath(), archive.toPath(), StandardCopyOption.REPLACE_EXISTING)
                        }
                    } finally {
                        if (temp.exists()) temp.delete()
                    }
                }
            }
            operation = operation?.copy(
                progress = doneFiles.toFloat() / totalFiles.toFloat(),
                current = doneFiles,
                total = totalFiles,
                detail = "Batch " + batchNumber + " · " + doneFiles + " of " + totalFiles + " files",
            )
        }
        return doneFiles.toString() + " file(s) extracted · ZIP consumed"
    }

    fun inspect(entry: FileEntry) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                if (entry.isDirectory) {
                    var bytes = 0L
                    var fileCount = 0
                    var folderCount = 0
                    val stack = ArrayDeque<File>()
                    (entry.location as? Location.Local)?.let { stack.add(File(it.path)) }
                    var guard = 0
                    while (stack.isNotEmpty() && guard < 300_000) {
                        val directory = stack.removeLast()
                        directory.listFiles()?.forEach { child ->
                            guard++
                            if (child.isDirectory) {
                                folderCount++
                                stack.add(child)
                            } else {
                                fileCount++
                                bytes += child.length()
                            }
                        }
                    }
                    Inspected(entry, bytes, fileCount, folderCount)
                } else {
                    Inspected(entry, entry.size, 1, 0)
                }
            }
            inspected = result
        }
    }

    fun saveText(entry: FileEntry, text: String) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) { repo.saveText(entry, text) }
            message = if (ok) "Saved ${entry.name}" else "Could not save ${entry.name}"
        }
    }

    suspend fun readText(entry: FileEntry): String? = withContext(Dispatchers.IO) {
        repo.readText(entry)
    }

    suspend fun mediaUri(entry: FileEntry): Uri? = withContext(Dispatchers.IO) {
        runCatching { shareUriBlocking(entry) }.getOrNull()
    }

    suspend fun loadImageBitmap(entry: FileEntry): ImageBitmap? = withContext(Dispatchers.IO) {
        thumbnails.loadFull(entry)?.asImageBitmap() ?: runCatching {
            val uri = mediaUri(entry) ?: return@runCatching null
            app.contentResolver.openInputStream(uri)?.use { input ->
                android.graphics.BitmapFactory.decodeStream(input)?.asImageBitmap()
            }
        }.getOrNull()
    }

    suspend fun archiveListing(
        entry: FileEntry,
        password: String? = null,
    ): com.anatej.filemanager.core.ArchiveListing? = withContext(Dispatchers.IO) {
        runCatching {
            val local = entry.location as? Location.Local
            val file = if (local != null) {
                File(local.path)
            } else {
                val temp = File(app.cacheDir, "archive-${System.nanoTime()}-${entry.name}")
                repo.openInput(entry)?.use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                } ?: error("Could not read archive")
                temp
            }
            try {
                ArchiveManager.list(file, password)
            } finally {
                if (local == null) file.delete()
            }
        }.getOrNull()
    }

    suspend fun appIcon(app: AppEntry, sizePx: Int): ImageBitmap? =
        withContext(Dispatchers.IO) {
            appRepo.icon(app, sizePx)?.asImageBitmap()
        }

    fun computeChecksum(entry: FileEntry) {
        runOperation(OperationState(title = "Checksum", detail = "Hashing ${entry.name}…")) {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val (file, temporary) = materialize(entry) ?: error("Could not read file")
                    try {
                        FileCrypto.sha256(file)
                    } finally {
                        if (temporary) file.delete()
                    }
                }
            }
            result.onSuccess { checksumInfo = ChecksumInfo(entry, it) }
                .onFailure { message = "Checksum failed: ${it.message}" }
        }
    }

    fun dismissChecksum() {
        checksumInfo = null
    }

    fun encryptEntry(entry: FileEntry, password: String) {
        if (password.length < 6) {
            message = "Use a password of at least 6 characters"
            return
        }
        val parent = repo.parent(entry.location)
        if (parent == null) {
            message = "Cannot write beside this entry"
            return
        }
        runOperation(OperationState(title = "Encrypting", detail = entry.name)) {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val (source, temporary) = materialize(entry) ?: error("Could not read file")
                    val encrypted = File(app.cacheDir, "enc-${System.nanoTime()}.anatej")
                    try {
                        FileCrypto.encrypt(source, encrypted, password.toCharArray()).getOrThrow()
                        val name = ops.uniqueName(parent, "${entry.name}.anatej")
                        if (!ops.copyOne(repo.entryFor(encrypted), parent, name)) {
                            error("Could not write the encrypted file")
                        }
                        name
                    } finally {
                        encrypted.delete()
                        if (temporary) source.delete()
                    }
                }
            }
            refreshPane()
            message = result.fold(
                onSuccess = { "Encrypted as $it" },
                onFailure = { "Encryption failed: ${it.message}" },
            )
        }
    }

    fun decryptEntry(entry: FileEntry, password: String) {
        val parent = repo.parent(entry.location)
        if (parent == null) {
            message = "Cannot write beside this entry"
            return
        }
        runOperation(OperationState(title = "Decrypting", detail = entry.name)) {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val (source, temporary) = materialize(entry) ?: error("Could not read file")
                    val plain = File(app.cacheDir, "dec-${System.nanoTime()}")
                    try {
                        FileCrypto.decrypt(source, plain, password.toCharArray()).getOrThrow()
                        val desired = if (FileCrypto.isEncrypted(entry.name)) {
                            entry.name.dropLast(FileCrypto.EXTENSION.length + 1)
                        } else {
                            "${entry.name}.decrypted"
                        }
                        val name = ops.uniqueName(parent, desired.ifBlank { "decrypted" })
                        if (!ops.copyOne(repo.entryFor(plain), parent, name)) {
                            error("Could not write the decrypted file")
                        }
                        name
                    } finally {
                        plain.delete()
                        if (temporary) source.delete()
                    }
                }
            }
            refreshPane()
            message = result.fold(
                onSuccess = { "Decrypted as $it" },
                onFailure = { "Decryption failed — check the password (${it.message})" },
            )
        }
    }

    private fun materialize(entry: FileEntry): Pair<File, Boolean>? {
        val local = entry.location as? Location.Local
        if (local != null) {
            val file = File(local.path)
            if (file.isFile) return file to false
        }
        val temporary = File(app.cacheDir, "material-${System.nanoTime()}-${entry.name}")
        val input = repo.openInput(entry) ?: return null
        return try {
            input.use { source ->
                temporary.outputStream().use { target -> source.copyTo(target) }
            }
            temporary to true
        } catch (error: Exception) {
            temporary.delete()
            null
        }
    }

    fun analyzeCurrentFolder() {
        primary.location?.let(::analyze)
            ?: showMessage("Open a local folder first")
    }

    fun dismissInspected() {
        inspected = null
    }

    // -------------------------------------------------------------- bookmarks

    fun addCurrentBookmark(secondaryPane: Boolean = false) {
        val location = (if (secondaryPane) secondary else primary).location ?: return
        val label = repo.quickName(location)
        prefs.addBookmark(label, location.key)
        bookmarks = prefs.bookmarks()
        message = "Bookmarked $label"
    }

    fun removeBookmark(key: String) {
        prefs.removeBookmark(key)
        bookmarks = prefs.bookmarks()
    }

    fun openBookmark(key: String) {
        Location.fromKey(key)?.let { openLocation(it) }
    }

    fun addCloudFolder(uri: String) {
        bestEffort {
            app.contentResolver.takePersistableUriPermission(
                uri.toUri(),
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        val document = runCatching { DocumentFile.fromTreeUri(app, uri.toUri()) }.getOrNull()
        val label = document?.name ?: "Cloud folder"
        prefs.addCloudFolder(label, uri)
        cloudFolders = prefs.cloudFolders()
        message = "Added $label"
    }

    fun loadRemoteProfiles() {
        remoteProfiles = prefs.remoteProfiles()
        showScreen(Screen.Remote)
    }

    fun saveRemoteProfile(profile: RemoteProfile) {
        prefs.saveRemoteProfile(profile)
        remoteProfiles = prefs.remoteProfiles()
        message = "Saved ${profile.label}"
    }

    fun removeRemoteProfile(id: String) {
        prefs.removeRemoteProfile(id)
        repo.disconnectRemote(id)
        remoteProfiles = prefs.remoteProfiles()
        remoteErrors = remoteErrors - id
        message = "Connection removed"
    }

    fun openRemoteProfile(profile: RemoteProfile) {
        remoteErrors = remoteErrors - profile.id
        openLocation(Location.Remote(profile.id, normalizeRemotePath(profile.basePath)))
    }

    fun retryRemote(profile: RemoteProfile) = openRemoteProfile(profile)

    fun disconnectRemote(id: String) {
        repo.disconnectRemote(id)
        message = "Disconnected"
    }

    fun forgetSftpHostKeys() {
        repo.forgetHostKeys()
        message = "SFTP host keys forgotten; they will be pinned again on next connect"
    }

    fun newRemoteId(): String = UUID.randomUUID().toString()

    fun removeCloudFolder(uri: String) {
        prefs.removeCloudFolder(uri)
        cloudFolders = prefs.cloudFolders()
    }

    fun openCloudFolder(uri: String) {
        val name = cloudFolders.firstOrNull { it.treeUri == uri }?.label ?: "Cloud"
        openLocation(Location.Saf(uri, name))
    }

    fun openRoot() {
        viewModelScope.launch {
            val available = withContext(Dispatchers.IO) { RootShell.isAvailable(refresh = true) }
            rootAvailable = available
            if (available) {
                openLocation(Location.Root("/"))
            } else {
                message = "Root access is not available on this device"
            }
        }
    }

    fun updateRootEnabled(enabled: Boolean) {
        prefs.rootEnabled = enabled
        rootEnabled = enabled
        if (enabled && !rootAvailable) {
            viewModelScope.launch {
                rootAvailable = withContext(Dispatchers.IO) { RootShell.isAvailable(refresh = true) }
                if (!rootAvailable) message = "No root grant found (su not available)"
            }
        }
    }

    // ---------------------------------------------------------------- options

    fun updateDragDropMove(value: Boolean) {
        dragDropMove = value
        prefs.dragDropMove = value
    }

    fun updateShowHidden(value: Boolean) {
        showHidden = value
        prefs.showHidden = value
        refreshPane()
        if (dualPane) refreshPane(secondaryPane = true)
    }

    fun updateGridMode(value: Boolean) {
        gridMode = value
        prefs.gridMode = value
    }

    fun updateThemeMode(value: ThemeMode) {
        themeMode = value
        prefs.themeMode = value.name
    }

    fun updateClayAccent(value: ClayAccent) {
        clayAccent = value
        prefs.clayAccent = value.name
    }

    fun updateDynamicColor(value: Boolean) {
        dynamicColor = value
        prefs.dynamicColor = value
    }

    fun updateAmoledDark(value: Boolean) {
        amoledDark = value
        prefs.amoledDark = value
    }

    fun updateHighContrast(value: Boolean) {
        highContrast = value
        prefs.highContrast = value
    }

    fun updateShadowDepth(value: ShadowDepth) {
        shadowDepth = value
        prefs.shadowDepth = value.name
    }

    fun updateSchedule(startHour: Int, endHour: Int) {
        scheduleStartHour = startHour.coerceIn(0, 23)
        scheduleEndHour = endHour.coerceIn(0, 23)
        prefs.scheduleStartHour = scheduleStartHour
        prefs.scheduleEndHour = scheduleEndHour
        if (themeMode != ThemeMode.SCHEDULE) updateThemeMode(ThemeMode.SCHEDULE)
    }

    fun isDarkThemeNow(): Boolean {
        val systemDark = (app.resources.configuration.uiMode and
            android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        val time = LocalTime.now()
        return resolveDarkTheme(
            mode = themeMode,
            systemDark = systemDark,
            scheduleStartHour = scheduleStartHour,
            scheduleEndHour = scheduleEndHour,
            minuteOfDay = time.hour * 60 + time.minute,
        )
    }

    fun toggleQuickTheme() {
        updateThemeMode(if (isDarkThemeNow()) ThemeMode.LIGHT else ThemeMode.DARK)
    }

    fun themeSnapshot(): ThemeSettingsSnapshot = ThemeSettingsSnapshot(
        themeMode = themeMode,
        accent = clayAccent,
        dynamicColor = dynamicColor,
        amoledDark = amoledDark,
        highContrast = highContrast,
        shadowDepth = shadowDepth,
        scheduleStartHour = scheduleStartHour,
        scheduleEndHour = scheduleEndHour,
    )

    fun exportThemeSettings() {
        runCatching {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            dir.mkdirs()
            val file = File(dir, "AnatejFiles-theme.json")
            file.writeText(ThemeBackup.encode(themeSnapshot()))
            file.absolutePath
        }.onSuccess { path -> showMessage("Theme settings exported to " + path) }
            .onFailure { showMessage("Could not export theme settings: " + (it.message ?: "unknown error")) }
    }

    fun importThemeSettings() {
        runCatching {
            val file = File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "AnatejFiles-theme.json",
            )
            require(file.exists()) { "No AnatejFiles-theme.json found in Downloads" }
            ThemeBackup.decode(file.readText()).getOrThrow()
        }.onSuccess { snapshot -> applyThemeSnapshot(snapshot); showMessage("Theme settings imported") }
            .onFailure { showMessage("Could not import theme settings: " + (it.message ?: "unknown error")) }
    }

    private fun applyThemeSnapshot(snapshot: ThemeSettingsSnapshot) {
        updateThemeMode(snapshot.themeMode)
        updateClayAccent(snapshot.accent)
        updateDynamicColor(snapshot.dynamicColor)
        updateAmoledDark(snapshot.amoledDark)
        updateHighContrast(snapshot.highContrast)
        updateShadowDepth(snapshot.shadowDepth)
        scheduleStartHour = snapshot.scheduleStartHour
        scheduleEndHour = snapshot.scheduleEndHour
        prefs.scheduleStartHour = scheduleStartHour
        prefs.scheduleEndHour = scheduleEndHour
    }

    fun updateRowDensity(value: RowDensity) {
        rowDensity = value
        prefs.rowDensity = value.name
    }

    fun setSort(spec: SortSpec) {
        val location = pane(activePaneSecondary).location ?: return
        workspace.rememberView(location, FolderView(gridFor(location), spec))
        refreshPane(activePaneSecondary)
        if (pane(!activePaneSecondary).location == location) refreshPane(!activePaneSecondary)
        feedback++
    }

    fun setConfirmDelete(value: Boolean) {
        prefs.confirmDelete = value
        confirmDeletePref = value
    }

    fun confirmDelete(): Boolean = confirmDeletePref

    fun setRecycleBin(value: Boolean) {
        prefs.useRecycleBin = value
        recycleBinPref = value
    }

    fun recycleBin(): Boolean = recycleBinPref

    fun setThumbnails(value: Boolean) {
        prefs.showThumbnails = value
        thumbnailsPref = value
    }

    fun thumbnails(): Boolean = thumbnailsPref

    // ---------------------------------------------------------------- organizer

    fun openOrganizer(source: Location? = primary.location) {
        val requested = source as? Location.Local
        val local = requested?.takeIf { !it.path.startsWith(app.filesDir.absolutePath) }
            ?: Location.Local(Environment.getExternalStorageDirectory().absolutePath)
        organizeSource = local
        showScreen(Screen.Organize)
        refreshOrganizePlan()
    }

    fun openOrganizePicker(start: Location.Local? = organizeSource) {
        loadOrganizePicker(start ?: Location.Local(Environment.getExternalStorageDirectory().absolutePath))
    }

    fun closeOrganizePicker() {
        organizePickerPath = null
        organizePickerFolders = emptyList()
        organizePickerLoading = false
    }

    fun navigateOrganizePicker(location: Location.Local) {
        loadOrganizePicker(location)
    }

    fun organizePickerUp() {
        val current = organizePickerPath ?: return
        val parent = repo.parent(current) as? Location.Local ?: return
        loadOrganizePicker(parent)
    }

    fun selectOrganizeFolder() {
        val selected = organizePickerPath ?: return
        organizeSource = selected
        closeOrganizePicker()
        refreshOrganizePlan()
    }

    private fun loadOrganizePicker(location: Location.Local) {
        organizePickerPath = location
        organizePickerLoading = true
        viewModelScope.launch {
            val folders = withContext(Dispatchers.IO) {
                runCatching { repo.list(location, includeHidden = false, sort = SortSpec()).filter { it.isDirectory } }
                    .getOrDefault(emptyList())
            }
            if (organizePickerPath == location) {
                organizePickerFolders = folders
                organizePickerLoading = false
            }
        }
    }

    fun updateOrganizeOptions(options: OrganizationOptions) {
        organizeOptions = options
        refreshOrganizePlan()
    }

    fun refreshOrganizePlan() {
        val source = organizeSource ?: return
        organizePlanJob?.cancel()
        organizeLoading = true
        organizePlan = null
        organizePlanJob = viewModelScope.launch {
            val plan = withContext(Dispatchers.IO) {
                runCatching { organizer.plan(source, organizeOptions) }.getOrNull()
            }
            organizePlan = plan
            organizeLoading = false
            if (plan == null) message = "Could not prepare the organization preview"
        }
    }

    fun executeOrganization() {
        val plan = organizePlan ?: return
        val options = organizeOptions
        val id = UUID.randomUUID().toString()
        val retry: suspend () -> Unit = { executeOrganizationInternal(id, plan, options) }
        startOperation(
            OperationState(id = id, title = "Organizing files", detail = "Preparing…"),
            retry = retry,
        ) { retry() }
    }

    private suspend fun executeOrganizationInternal(
        id: String,
        plan: OrganizationPlan,
        options: OrganizationOptions,
    ) {
        var lastUpdate = 0L
        val result = withContext(Dispatchers.IO) {
            organizer.execute(plan, options) { progress ->
                val now = System.nanoTime()
                if (now - lastUpdate >= 100_000_000L || progress.name.isBlank()) {
                    lastUpdate = now
                    operation = operation?.copy(
                        detail = progress.name.ifBlank { "Finishing…" },
                        progress = progress.byteFraction ?: progress.fraction,
                        current = progress.current,
                        total = progress.total,
                        bytesCopied = progress.bytesCopied,
                        bytesTotal = progress.bytesTotal,
                        fileBytesCopied = progress.fileBytesCopied,
                        fileBytesTotal = progress.fileBytesTotal,
                    )
                }
            }
        }
        refreshPane()
        if (result.failed.isNotEmpty()) error(result.failed.joinToString("\n").take(700))
        val summary = result.succeeded.toString() + " file(s) " + if (options.action == com.anatej.filemanager.core.OrganizationAction.MOVE) "moved" else "copied"
        showMessage(if (result.skipped > 0) summary + ", " + result.skipped + " skipped" else summary)
        refreshOrganizePlan()
    }

    // ------------------------------------------------------------------ cleanup

    fun openCleanup(source: Location? = null) {
        val local = source as? Location.Local
        cleanupSource = local ?: Location.Local(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath,
        )
        showScreen(Screen.Cleanup)
        scanCleanup()
    }

    fun updateCleanupCategory(value: CleanupCategory) {
        cleanupCategory = value
        scanCleanup()
    }

    fun updateCleanupMinLargeBytes(value: Long) {
        cleanupMinLargeBytes = value.coerceAtLeast(1L)
        if (cleanupCategory == CleanupCategory.LARGE_FILES) scanCleanup()
    }

    fun updateCleanupAgeDays(value: Int) {
        cleanupAgeDays = value.coerceIn(1, 3650)
        if (cleanupCategory == CleanupCategory.OLD_FILES) scanCleanup()
    }

    fun scanCleanup() {
        val source = cleanupSource ?: return
        cleanupJob?.cancel()
        cleanupScanning = true
        cleanupError = null
        cleanupDuplicates = emptyList()
        cleanupEmptyFolders = emptyList()
        cleanupLargeFiles = emptyList()
        cleanupOldFiles = emptyList()
        cleanupJob = viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val root = File(source.path)
                    when (cleanupCategory) {
                        CleanupCategory.DUPLICATES -> CleanupScanResult(
                            duplicates = DuplicateDetector.find(root, includeHidden = showHidden),
                        )
                        CleanupCategory.EMPTY_FOLDERS -> CleanupScanResult(
                            emptyFolders = EmptyFolderFinder.find(root, includeHidden = showHidden),
                        )
                        CleanupCategory.LARGE_FILES -> CleanupScanResult(
                            largeFiles = LargeFileFinder.largeFiles(root, cleanupMinLargeBytes, includeHidden = showHidden),
                        )
                        CleanupCategory.OLD_FILES -> {
                            val entries = LargeFileFinder.largeFiles(root, minBytes = 0L, limit = 5000, includeHidden = showHidden)
                            CleanupScanResult(
                                oldFiles = OldFileFinder.oldFiles(
                                    entries = entries,
                                    olderThanMillis = cleanupAgeDays.toLong() * 24L * 60L * 60L * 1000L,
                                ),
                            )
                        }
                    }
                }
            }
            cleanupScanning = false
            result.onSuccess { scan ->
                cleanupDuplicates = scan.duplicates
                cleanupEmptyFolders = scan.emptyFolders
                cleanupLargeFiles = scan.largeFiles
                cleanupOldFiles = scan.oldFiles
            }.onFailure { cleanupError = it.message ?: "Scan failed" }
        }
    }

    fun cleanupDelete(entries: List<FileEntry>, label: String = "Cleanup") {
        if (entries.isEmpty()) return
        val toTrash = prefs.useRecycleBin
        runOperation(OperationState(title = label, detail = "Starting…")) {
            val result = withContext(Dispatchers.IO) {
                if (toTrash) {
                    trashStore.moveToTrash(entries)
                } else {
                    var count = 0
                    val failures = mutableListOf<String>()
                    entries.forEach { entry -> if (repo.delete(entry)) count++ else failures += entry.name }
                    com.anatej.filemanager.core.OperationResult(count, failures)
                }
            }
            refreshPane()
            scanCleanup()
            if (result.failed.isNotEmpty()) error(result.failed.joinToString("\n").take(700))
            showMessage(result.succeeded.toString() + " item(s) " + if (toTrash) "moved to recycle bin" else "deleted")
        }
    }

    fun duplicateExtras(): List<FileEntry> = cleanupDuplicates.flatMap { it.files.drop(1) }

    fun dragDrop(entries: List<FileEntry>, destination: Location, sourceSecondary: Boolean, move: Boolean) {
        if (entries.isEmpty()) return
        val source = pane(sourceSecondary).location ?: return
        if (source.key == destination.key) return
        queueTransfer(ClipboardState(entries, move), destination, sourceSecondary, ConflictPolicy.KEEP_BOTH)
    }

    // --------------------------------------------------------------- collections

    fun openCategory(title: String, kind: EntryKind?, recent: Boolean = false) {
        showScreen(Screen.Collection)
        collection = CollectionState(title, kind, recent, loading = true)
        loadCollection(collection)
    }

    private fun loadCollection(request: CollectionState) {
        collectionJob?.cancel()
        collectionJob = viewModelScope.launch {
            val entries = withContext(Dispatchers.IO) {
                runCatching {
                    if (request.recent) media.recent(200) else request.kind?.let { media.ofKind(it) } ?: emptyList()
                }.getOrDefault(emptyList())
            }
            collection = request.copy(entries = entries, loading = false)
        }
    }

    fun openDownloads() {
        val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (downloads.exists()) {
            openLocation(Location.Local(downloads.absolutePath))
        } else {
            message = "Downloads folder not found"
        }
    }

    fun openAppFolder(subdirectory: String) {
        val root = Environment.getExternalStorageDirectory()
        val target = File(root, subdirectory)
        if (target.exists()) openLocation(Location.Local(target.absolutePath))
        else message = "$subdirectory not found"
    }

    // -------------------------------------------------------------------- apps

    fun loadApps() {
        showScreen(Screen.Apps)
        indexApps()
    }

    fun indexApps() {
        if (appsLoading) return
        if (apps.isNotEmpty()) return
        appsLoading = true
        viewModelScope.launch {
            apps = withContext(Dispatchers.IO) { appRepo.installed() }
            appsLoading = false
        }
    }

    fun launchApp(app: AppEntry) {
        val intent = appRepo.launchIntent(app) ?: run {
            message = "This app has no launcher activity"
            return
        }
        pendingIntent = intent
    }

    fun appInfo(app: AppEntry) {
        pendingIntent = appRepo.infoIntent(app)
    }

    fun uninstallApp(app: AppEntry) {
        pendingIntent = appRepo.uninstallIntent(app)
    }

    fun backupApp(app: AppEntry) {
        val destination = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            .let { File(it, "Anatej Backups") }
        runOperation(OperationState(title = "Backing up", detail = app.label)) {
            val result = withContext(Dispatchers.IO) { appRepo.backup(app, destination) }
            message = result.fold(
                onSuccess = { "Saved ${it.name}" },
                onFailure = { "Backup failed: ${it.message}" },
            )
        }
    }

    // ---------------------------------------------------------------- analyzer

    fun analyze(location: Location) {
        val local = location as? Location.Local ?: run {
            message = "Storage analysis runs on local folders"
            return
        }
        analyzerRoot = location
        analyzerRunning = true
        analyzer = null
        showScreen(Screen.Analyzer)
        viewModelScope.launch {
            val report = withContext(Dispatchers.IO) {
                runCatching { StorageAnalyzer.analyze(File(local.path)) }.getOrNull()
            }
            analyzer = report
            analyzerRunning = false
            if (report == null) message = "Could not analyse this folder"
        }
    }

    // ------------------------------------------------------------------- trash

    fun loadTrash() {
        showScreen(Screen.Trash)
        trashItems = trashStore.list().sortedByDescending { it.deletedAt }
    }

    fun restoreTrash(item: TrashItem) {
        runOperation(OperationState(title = "Restoring", detail = item.name)) {
            val ok = withContext(Dispatchers.IO) { trashStore.restore(item) }
            trashItems = trashStore.list().sortedByDescending { it.deletedAt }
            message = if (ok) "Restored ${item.name}" else "Could not restore ${item.name}"
        }
    }

    fun deleteTrash(item: TrashItem) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { trashStore.deleteForever(item) }
            trashItems = trashStore.list().sortedByDescending { it.deletedAt }
            message = "Deleted permanently"
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { trashStore.empty() }
            trashItems = emptyList()
            message = "Recycle bin emptied"
        }
    }

    // ------------------------------------------------------------------ search

    fun updateSearchContent(value: Boolean) {
        searchContent = value
        if (searchQuery.isNotBlank()) search(searchQuery, value)
    }

    fun updateSearchScope(value: SearchScope) {
        searchScope = value
        if (searchQuery.isNotBlank()) search(searchQuery)
    }

    fun updateSearchFilters(value: SearchFilters) {
        searchFilters = value
        if (searchQuery.isNotBlank()) search(searchQuery)
    }

    fun updateSearchUseRegex(value: Boolean) {
        searchUseRegex = value
        if (searchQuery.isNotBlank()) search(searchQuery)
    }

    fun updateSearchArchives(value: Boolean) {
        searchArchives = value
        if (value) searchContent = true
        if (searchQuery.isNotBlank()) search(searchQuery)
    }

    fun updateSearchExclude(value: String) {
        searchExclude = value
        if (searchQuery.isNotBlank()) search(searchQuery)
    }

    fun clearSearchFilters() = updateSearchFilters(SearchFilters())

    fun refreshRecentSearches() {
        recentSearches = prefs.recentSearches()
    }

    fun clearRecentSearches() {
        prefs.clearRecentSearches()
        recentSearches = emptyList()
    }

    fun search(query: String, content: Boolean = searchContent) {
        searchQuery = query
        searchContent = content
        searchJob?.cancel()
        searchError = null
        searchProgress = ""
        if (query.isBlank()) {
            searchMatches = emptyList()
            searchResults = emptyList()
            searchRunning = false
            return
        }
        val roots: List<File> = when (searchScope) {
            SearchScope.THIS_FOLDER -> listOfNotNull(
                (pane(activePaneSecondary).location as? Location.Local)?.let { File(it.path) },
            )
            SearchScope.INTERNAL_STORAGE -> listOf(Environment.getExternalStorageDirectory())
            SearchScope.ALL_VOLUMES -> volumes.map { File(it.location.path) }.distinctBy { it.absolutePath }
        }
        if (roots.isEmpty()) {
            searchMatches = emptyList()
            searchResults = emptyList()
            searchRunning = false
            searchError = "Choose a local folder or grant storage access to search"
            return
        }
        searchRunning = true
        showScreen(Screen.Search)
        searchJob = viewModelScope.launch {
            val matches = withContext(Dispatchers.IO) {
                runCatching {
                    val rawPatterns = searchExclude.split(',').map { it.trim() }.filter { it.isNotEmpty() }
                    val globs = rawPatterns.filter { it.contains('*') || it.contains('?') }.toSet()
                    val paths = rawPatterns.filterNot { it.contains('*') || it.contains('?') }.toSet()
                    roots.flatMap { root ->
                        SearchEngine.search(
                            root = root,
                            query = query,
                            searchContent = content || searchArchives,
                            filters = searchFilters,
                            useRegex = searchUseRegex,
                            excludePaths = paths,
                            excludeGlobs = globs,
                            searchArchives = searchArchives,
                        ) { path ->
                            searchProgress = path
                        }
                    }.distinctBy { it.entry.location.key }.take(500)
                }.getOrElse {
                    searchError = it.message ?: "Search failed"
                    emptyList()
                }
            }
            searchMatches = matches
            searchResults = matches.map { it.entry }
            searchRunning = false
            searchProgress = ""
            prefs.addRecentSearch(query.trim())
            recentSearches = prefs.recentSearches()
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        searchQuery = ""
        searchMatches = emptyList()
        searchResults = emptyList()
        searchRunning = false
        searchError = null
        searchProgress = ""
    }

    // ----------------------------------------------------------------- helpers

    fun pane(secondaryPane: Boolean): PaneState = if (secondaryPane) secondary else primary

    fun formatSize(bytes: Long): String = formatBytes(bytes)

    fun currentRoot(): Location? = pane(activePaneSecondary).location

    suspend fun previewChildren(location: Location) = withContext(Dispatchers.IO) {
        runCatching { repo.list(location, showHidden, sortFor(location)).take(8) }.getOrDefault(emptyList())
    }

    suspend fun previewText(entry: FileEntry) = withContext(Dispatchers.IO) {
        runCatching { repo.openInput(entry)?.bufferedReader()?.use { reader ->
            val chars = CharArray(4096)
            String(chars, 0, reader.read(chars).coerceAtLeast(0))
        } }.getOrNull()
    }

    fun pathTo(location: Location): List<Pair<String, String>> = when (location) {
        is Location.Local -> localBreadcrumbs(location)
        is Location.Root -> com.anatej.filemanager.core.breadcrumbs(location.path).map { (path, label) ->
            Location.Root(path).key to label
        }

        is Location.Saf -> breadcrumbsForSaf(location)
        is Location.Remote -> breadcrumbsForRemote(location)
    }

    private fun localBreadcrumbs(location: Location.Local): List<Pair<String, String>> {
        val volume = volumes.firstOrNull { location.path == it.location.path || location.path.startsWith(it.location.path + "/") }
        if (volume == null) {
            return com.anatej.filemanager.core.breadcrumbs(location.path).map { (path, label) ->
                Location.Local(path).key to label
            }
        }
        val result = mutableListOf<Pair<String, String>>()
        result += volume.location.key to volume.name
        val relative = location.path.removePrefix(volume.location.path).trim('/')
        if (relative.isNotEmpty()) {
            var running = volume.location.path
            for (part in relative.split('/')) {
                running = childPath(running, part)
                result += Location.Local(running).key to part
            }
        }
        return result
    }

    fun locationTitle(location: Location): String = when (location) {
        is Location.Local -> {
            volumes.firstOrNull { it.location.path == location.path }?.name
                ?: if (location.path == app.filesDir.absolutePath) "App storage"
                else File(location.path).name.ifBlank { "Storage" }
        }

        is Location.Root -> if (location.path == "/") "Root" else remoteName(location.path)
        is Location.Saf -> location.relativePath.substringAfterLast('/').ifBlank { location.name }
        is Location.Remote -> {
            val profile = prefs.remoteProfile(location.profileId)
            if (normalizeRemotePath(location.path) == "/") {
                profile?.label ?: "Remote"
            } else {
                remoteName(location.path).ifBlank { profile?.label ?: "Remote" }
            }
        }
    }

    fun locationSubtitle(location: Location): String = when (location) {
        is Location.Local -> location.path
        is Location.Root -> if (location.path == "/") "root · /" else "root · ${location.path}"
        is Location.Saf -> location.relativePath.ifBlank { "Document tree · ${location.name}" }
        is Location.Remote -> {
            val profile = prefs.remoteProfile(location.profileId)
            "${profile?.type?.label ?: "Remote"} · ${location.path}"
        }
    }

    private fun breadcrumbsForSaf(location: Location.Saf): List<Pair<String, String>> {
        val result = mutableListOf<Pair<String, String>>()
        result += Location.Saf(location.treeUri, location.name).key to location.name
        if (location.relativePath.isBlank()) return result
        var running = ""
        for (part in location.relativePath.trim('/').split('/')) {
            running = if (running.isEmpty()) part else "$running/$part"
            result += Location.Saf(location.treeUri, location.name, running).key to part
        }
        return result
    }

    private fun breadcrumbsForRemote(location: Location.Remote): List<Pair<String, String>> {
        val label = prefs.remoteProfile(location.profileId)?.label ?: "Remote"
        val result = mutableListOf<Pair<String, String>>()
        result += Location.Remote(location.profileId, "/").key to label
        val normalized = normalizeRemotePath(location.path)
        if (normalized == "/") return result
        var running = "/"
        for (part in normalized.trim('/').split('/')) {
            running = remoteChildPath(running, part)
            result += Location.Remote(location.profileId, running).key to part
        }
        return result
    }

    fun navigateBreadcrumb(token: String) {
        Location.fromKey(token)?.let { openLocation(it) }
    }

    fun parentLocation(location: Location): Location? = repo.parent(location)

    fun isLocationAccessible(location: Location): Boolean = repo.exists(location)

    fun rootEntry(name: String): FileEntry? = null

    override fun onCleared() {
        updatePauseState(false)
        app.stopService(Intent(app, TransferService::class.java))
        thumbnails.clear()
    }
}
