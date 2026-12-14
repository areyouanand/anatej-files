package com.anatej.filemanager

import android.Manifest
import android.animation.ValueAnimator
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.view.WindowCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Text
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AppDrawer
import com.anatej.filemanager.ui.AnatejSurface
import com.anatej.filemanager.ui.HostActions
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.LocalThumbnailLoader
import com.anatej.filemanager.ui.ClayBottomSheet
import com.anatej.filemanager.ui.ClayBottomBar
import com.anatej.filemanager.ui.ClayBottomItem
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayFab
import com.anatej.filemanager.ui.ExtractionPreflightDialog
import com.anatej.filemanager.ui.TaskTrayPill
import com.anatej.filemanager.ui.TaskTraySheet
import com.anatej.filemanager.core.ThemeMode
import com.anatej.filemanager.ui.theme.AnatejClayTheme
import com.anatej.filemanager.ui.theme.resolveClayPalette
import com.anatej.filemanager.ui.theme.claySpecFor
import com.anatej.filemanager.ui.theme.resolveDarkTheme
import com.anatej.filemanager.ui.theme.ClayPalette
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import androidx.compose.ui.graphics.luminance
import com.anatej.filemanager.ui.screens.AnalyzerScreen
import com.anatej.filemanager.ui.screens.AboutScreen
import com.anatej.filemanager.ui.screens.AppsScreen
import com.anatej.filemanager.ui.screens.ArchiveViewerScreen
import com.anatej.filemanager.ui.screens.BrowserScreen
import com.anatej.filemanager.ui.screens.CleanupScreen
import com.anatej.filemanager.ui.screens.CollectionScreen
import com.anatej.filemanager.ui.screens.HomeScreen
import com.anatej.filemanager.ui.screens.ImageViewerScreen
import com.anatej.filemanager.ui.screens.MediaPlayerScreen
import com.anatej.filemanager.ui.screens.OperationsScreen
import com.anatej.filemanager.ui.screens.OrganizeScreen
import com.anatej.filemanager.ui.screens.MoreSheet
import com.anatej.filemanager.ui.screens.PdfViewerScreen
import com.anatej.filemanager.ui.screens.RemoteScreen
import com.anatej.filemanager.ui.screens.SearchScreen
import com.anatej.filemanager.ui.screens.SettingsScreen
import com.anatej.filemanager.ui.screens.TextEditorScreen
import com.anatej.filemanager.ui.screens.TrashScreen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val vm: FileManagerViewModel by viewModels()
    private var reducedMotion by mutableStateOf(!ValueAnimator.areAnimatorsEnabled())

    override fun onCreate(savedInstanceState: Bundle?) {
        val systemDark = (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { systemDark },
            navigationBarStyle = androidx.activity.SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { systemDark },
        )
        super.onCreate(savedInstanceState)

        setContent {
            val activity = this@MainActivity
            val allFilesLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) { vm.refreshStorageState() }
            val legacyPermissions = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions(),
            ) { vm.refreshStorageState() }
            val mediaPermissions = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions(),
            ) { }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= 33) {
                    val wanted = buildList {
                        if (activity.checkSelfPermission(Manifest.permission.READ_MEDIA_IMAGES) !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                        ) add(Manifest.permission.READ_MEDIA_IMAGES)
                        if (activity.checkSelfPermission(Manifest.permission.READ_MEDIA_VIDEO) !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                        ) add(Manifest.permission.READ_MEDIA_VIDEO)
                        if (activity.checkSelfPermission(Manifest.permission.READ_MEDIA_AUDIO) !=
                            android.content.pm.PackageManager.PERMISSION_GRANTED
                        ) add(Manifest.permission.READ_MEDIA_AUDIO)
                    }
                    if (wanted.isNotEmpty()) mediaPermissions.launch(wanted.toTypedArray())
                } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
                    if (activity.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) !=
                        android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) {
                        legacyPermissions.launch(
                            arrayOf(
                                Manifest.permission.READ_EXTERNAL_STORAGE,
                                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            ),
                        )
                    }
                }
            }

            val requestStorageAccess: () -> Unit = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    val manage = Intent(
                        Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                        Uri.parse("package:$packageName"),
                    )
                    runCatching { allFilesLauncher.launch(manage) }.onFailure {
                        runCatching { startActivity(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
                    }
                } else {
                    legacyPermissions.launch(
                        arrayOf(
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                        ),
                    )
                }
            }
            val host = HostActions(
                requestStorageAccess = requestStorageAccess,
                pickOpenFile = {},
            )

            val systemDark = isSystemInDarkTheme()
            var minuteOfDay by remember {
                mutableStateOf(java.time.LocalTime.now().let { it.hour * 60 + it.minute })
            }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(30_000)
                    minuteOfDay = java.time.LocalTime.now().let { it.hour * 60 + it.minute }
                }
            }
            val darkTheme = resolveDarkTheme(
                mode = vm.themeMode,
                systemDark = systemDark,
                scheduleStartHour = vm.scheduleStartHour,
                scheduleEndHour = vm.scheduleEndHour,
                minuteOfDay = minuteOfDay,
            )
            val dynamicSeed = remember(vm.dynamicColor, darkTheme) {
                if (vm.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    runCatching {
                        androidx.compose.ui.graphics.Color(activity.getColor(android.R.color.system_accent1_500))
                    }.getOrNull()
                } else null
            }
            val palette = remember(darkTheme, vm.clayAccent, vm.highContrast, vm.amoledDark, dynamicSeed) {
                resolveClayPalette(
                    dark = darkTheme,
                    accent = vm.clayAccent,
                    dynamicSeed = dynamicSeed,
                    highContrast = vm.highContrast,
                    amoled = vm.amoledDark,
                )
            }
            val claySpec = remember(vm.shadowDepth, vm.highContrast) {
                claySpecFor(vm.shadowDepth, vm.highContrast)
            }
            AnatejClayTheme(
                palette = palette,
                spec = claySpec,
                reducedMotion = reducedMotion,
            ) {
                CompositionLocalProvider(
                    LocalHostActions provides host,
                    LocalThumbnailLoader provides vm.thumbnails,
                ) {
                    FileManagerRoot(vm, activity)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        reducedMotion = !ValueAnimator.areAnimatorsEnabled()
        vm.refreshStorageState()
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun FileManagerRoot(vm: FileManagerViewModel, activity: ComponentActivity) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var showMore by remember { mutableStateOf(false) }
    var showTask by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val palette = LocalClayPalette.current
    val hostState = remember { SnackbarHostState() }
    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }

    BackHandler {
        if (!vm.onBack()) activity.finish()
    }

    val clayDark = LocalClayPalette.current.background.luminance() < 0.5f
    LaunchedEffect(vm.screen, clayDark) {
        val darkViewer = vm.screen is Screen.ImageViewer || vm.screen is Screen.MediaPlayer
        val lightBars = !darkViewer && !clayDark
        WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
            isAppearanceLightStatusBars = lightBars
            isAppearanceLightNavigationBars = lightBars
        }
    }

    LaunchedEffect(vm.operation?.id) {
        if (vm.operation == null) showTask = false
    }

    LaunchedEffect(vm.pendingIntent) {
        vm.pendingIntent?.let { intent ->
            runCatching {
                activity.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }.onFailure { vm.showMessage("No app can handle this file") }
            vm.consumeIntent()
        }
    }

    LaunchedEffect(vm.message) {
        val message = vm.message
        if (message != null) {
            val action = vm.messageAction
            val result = hostState.showSnackbar(message = message, actionLabel = action?.label)
            if (result == SnackbarResult.ActionPerformed) action?.action?.invoke()
            if (vm.message == message) vm.consumeMessage()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = vm.screen is Screen.Home,
        drawerContent = {
            AppDrawer(
                vm = vm,
                onClose = { scope.launch { drawerState.close() } },
                onOpenSettings = vm::onSettings,
                onOpenAbout = vm::onAbout,
                onToggleTheme = vm::toggleQuickTheme,
            )
        },
    ) {
        AnatejSurface {
            Box(Modifier.fillMaxSize()) {
                val reduced = LocalClayReducedMotion.current
                AnimatedContent(
                    targetState = vm.screen,
                    transitionSpec = {
                        if (reduced) {
                            androidx.compose.animation.EnterTransition.None togetherWith androidx.compose.animation.ExitTransition.None
                        } else {
                            fadeIn(androidx.compose.animation.core.spring(dampingRatio = 0.8f, stiffness = 500f)) togetherWith
                                fadeOut(tween(90))
                        }
                    },
                    label = "screen",
                ) { screen ->
                when (screen) {
                    Screen.Home -> HomeScreen(vm, openDrawer)
                    Screen.Browser -> BrowserScreen(vm, openDrawer)
                    Screen.Settings -> SettingsScreen(vm)
                    Screen.Apps -> AppsScreen(vm)
                    Screen.Analyzer -> AnalyzerScreen(vm)
                    Screen.Trash -> TrashScreen(vm)
                    Screen.Remote -> RemoteScreen(vm)
                    Screen.About -> AboutScreen(vm)
                    Screen.Search -> SearchScreen(vm)
                    Screen.Collection -> CollectionScreen(vm)
                    Screen.Operations -> OperationsScreen(vm)
                    Screen.Organize -> OrganizeScreen(vm)
                    Screen.Cleanup -> CleanupScreen(vm)
                    is Screen.TextEditor -> TextEditorScreen(vm, screen.entry)
                    is Screen.ImageViewer -> ImageViewerScreen(
                        vm = vm,
                        entry = screen.entries.getOrElse(screen.index) { screen.entries.first() },
                        entries = screen.entries,
                        initialIndex = screen.index,
                    )
                    is Screen.PdfViewer -> PdfViewerScreen(vm, screen.entry)
                    is Screen.MediaPlayer -> MediaPlayerScreen(vm, screen.entry)
                    is Screen.ArchiveViewer -> ArchiveViewerScreen(vm, screen.entry)
                }
                }

                val snackbarShape = MaterialTheme.shapes.medium
                SnackbarHost(
                    hostState = hostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 78.dp),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        shape = snackbarShape,
                        modifier = Modifier.border(1.dp, palette.outline, snackbarShape),
                        containerColor = palette.surfaceRaised,
                        contentColor = palette.textPrimary,
                        actionColor = palette.accent,
                        actionContentColor = palette.accentDeep,
                        dismissActionContentColor = palette.textMuted,
                    )
                }
                if (vm.screen is Screen.Home || vm.screen is Screen.Browser || vm.screen is Screen.Search) {
                    val activeBrowserPane = if (vm.activePaneSecondary) vm.secondary else vm.primary
                    val showBarFab = vm.screen is Screen.Browser &&
                        activeBrowserPane.selection.isEmpty()
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .widthIn(max = 520.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ClayBottomBar(
                            modifier = Modifier.weight(1f),
                            items = listOf(
                                ClayBottomItem("Home", Icons.Outlined.Home, vm.screen is Screen.Home, vm::onHome),
                                ClayBottomItem("Files", Icons.Outlined.FolderOpen, vm.screen is Screen.Browser, vm::onBrowser),
                                ClayBottomItem("Search", Icons.Outlined.Search, vm.screen is Screen.Search) { vm.openSearch() },
                                ClayBottomItem("More", Icons.Outlined.MoreHoriz, showMore) { showMore = true },
                            ),
                        )
                        // Fixed trailing slot so the bar width never changes when the FAB
                        // appears/disappears or when switching between Home/Files/Search.
                        Box(
                            modifier = Modifier.size(62.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = showBarFab,
                                enter = if (reduced) EnterTransition.None else
                                    fadeIn(tween(180)) + scaleIn(initialScale = 0.8f, animationSpec = tween(200)),
                                exit = if (reduced) ExitTransition.None else
                                    fadeOut(tween(140)) + scaleOut(targetScale = 0.8f, animationSpec = tween(150)),
                            ) {
                                ClayFab(
                                    icon = if (vm.clipboard != null) Icons.Outlined.ContentPaste else Icons.Outlined.Add,
                                    contentDescription = if (vm.clipboard != null) "Paste" else "Add",
                                    onClick = vm::triggerBrowserBarAction,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMore) {
        ClayBottomSheet(onDismissRequest = { showMore = false }) {
            MoreSheet(vm) { showMore = false }
        }
    }

    vm.operation?.let { operation ->
        if (showTask) {
            TaskTraySheet(
                operation = operation,
                onCancel = vm::cancelOperation,
                onDismiss = { showTask = false },
            )
        } else {
            Box(Modifier.fillMaxSize()) {
                val bottomPadding = if (vm.screen is Screen.Home || vm.screen is Screen.Browser || vm.screen is Screen.Search) 78.dp else 24.dp
                TaskTrayPill(
                    operation = operation,
                    onClick = { showTask = true },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp).padding(bottom = bottomPadding),
                )
            }
        }
    }

    ExtractionPreflightDialog(vm)

    vm.inspected?.let { inspected ->
        ClayDialog(
            onDismissRequest = vm::dismissInspected,
            title = "Properties",
            confirmLabel = "Close",
            onConfirm = vm::dismissInspected,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PropertyRow("Name", inspected.entry.name)
                PropertyRow("Path", inspected.entry.location.key.substringAfter(':').trimStart('/'))
                PropertyRow("Type", inspected.entry.displayExtension)
                PropertyRow("Size", formatBytes(inspected.totalBytes))
                if (inspected.entry.isDirectory) {
                    PropertyRow("Contents", "${inspected.files} files · ${inspected.folders} folders")
                }
                PropertyRow("Modified", com.anatej.filemanager.ui.formatDate(inspected.entry.lastModified))
                PropertyRow("Hidden", if (inspected.entry.isHidden) "Yes" else "No")
                PropertyRow("Readable", if (inspected.entry.isReadable) "Yes" else "No")
                PropertyRow("Writable", if (inspected.entry.isWritable) "Yes" else "No")
            }
        }
    }
}

@Composable
private fun PropertyRow(label: String, value: String) {
    val palette = LocalClayPalette.current
    Row(Modifier.fillMaxWidth()) {
        Text(label, color = palette.textMuted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(82.dp))
        Text(value, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
    }
}
