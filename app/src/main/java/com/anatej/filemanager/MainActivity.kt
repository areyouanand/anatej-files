package com.anatej.filemanager

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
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
import com.anatej.filemanager.ui.ProgressDialog
import com.anatej.filemanager.ui.theme.AnatejTheme
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import com.anatej.filemanager.ui.screens.AnalyzerScreen
import com.anatej.filemanager.ui.screens.AboutScreen
import com.anatej.filemanager.ui.screens.AppsScreen
import com.anatej.filemanager.ui.screens.ArchiveViewerScreen
import com.anatej.filemanager.ui.screens.BrowserScreen
import com.anatej.filemanager.ui.screens.CollectionScreen
import com.anatej.filemanager.ui.screens.HomeScreen
import com.anatej.filemanager.ui.screens.ImageViewerScreen
import com.anatej.filemanager.ui.screens.MediaPlayerScreen
import com.anatej.filemanager.ui.screens.OperationsScreen
import com.anatej.filemanager.ui.screens.PdfViewerScreen
import com.anatej.filemanager.ui.screens.RemoteScreen
import com.anatej.filemanager.ui.screens.SearchScreen
import com.anatej.filemanager.ui.screens.SettingsScreen
import com.anatej.filemanager.ui.screens.TextEditorScreen
import com.anatej.filemanager.ui.screens.TrashScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val vm: FileManagerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        setContent {
            val activity = this@MainActivity
            val allFilesLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult(),
            ) { vm.refreshStorageState() }
            val cloudLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocumentTree(),
            ) { uri -> uri?.let { vm.addCloudFolder(it.toString()) } }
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
                pickCloudFolder = { cloudLauncher.launch(null) },
                pickOpenFile = {},
            )

            val reducedMotion = remember {
                Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
            }
            AnatejTheme(
                themeId = vm.themeId,
                accentId = vm.accentId,
                ambientMotion = if (reducedMotion) "OFF" else vm.ambientMotion,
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
        vm.refreshStorageState()
    }
}

@Composable
private fun FileManagerRoot(vm: FileManagerViewModel, activity: ComponentActivity) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val hostState = remember { SnackbarHostState() }
    val openDrawer: () -> Unit = { scope.launch { drawerState.open() } }

    BackHandler {
        if (!vm.onBack()) activity.finish()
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
        gesturesEnabled = vm.screen is Screen.Home || vm.screen is Screen.Browser,
        drawerContent = {
            AppDrawer(
                vm = vm,
                onClose = { scope.launch { drawerState.close() } },
                onOpenHome = vm::onHome,
                onOpenBrowser = vm::onBrowser,
                onOpenSettings = vm::onSettings,
                onOpenApps = vm::loadApps,
                onOpenAnalyzer = {
                    vm.analyze(
                        Location.Local(Environment.getExternalStorageDirectory().absolutePath),
                    )
                },
                onOpenTrash = vm::loadTrash,
                onOpenRemote = vm::loadRemoteProfiles,
                onOpenOperations = vm::onOperations,
            )
        },
    ) {
        AnatejSurface {
            Box(Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = vm.screen,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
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

                SnackbarHost(
                    hostState = hostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 84.dp),
                ) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = com.anatej.filemanager.ui.theme.SurfaceRaised,
                        contentColor = TextPrimary,
                        actionColor = Gold,
                    )
                }
            }
        }
    }

    vm.operation?.let { operation ->
        ProgressDialog(
            title = operation.title,
            progress = operation.progress,
            detail = operation.detail,
            current = operation.current,
            total = operation.total,
            onCancel = if (operation.cancellable) vm::cancelOperation else null,
        )
    }

    vm.inspected?.let { inspected ->
        AlertDialog(
            onDismissRequest = vm::dismissInspected,
            containerColor = com.anatej.filemanager.ui.theme.SurfaceRaised,
            shape = MaterialTheme.shapes.large,
            title = { Text("Properties", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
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
            },
            confirmButton = {
                TextButton(onClick = vm::dismissInspected) { Text("Close", color = Gold) }
            },
        )
    }
}

@Composable
private fun PropertyRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(82.dp))
        Text(value, color = TextSecondary, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
    }
}
