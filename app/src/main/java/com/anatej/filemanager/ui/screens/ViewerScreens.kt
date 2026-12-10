package com.anatej.filemanager.ui.screens

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.widget.MediaController
import android.widget.VideoView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.automirrored.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.ArchiveListing
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejConfirmDialog
import com.anatej.filemanager.ui.AnatejTextField
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.PrimaryButton
import com.anatej.filemanager.ui.GhostButton
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

@Composable
private fun ViewerTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    actions: @Composable () -> Unit = {},
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = TextSecondary)
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = TextMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        actions()
    }
}

// ------------------------------------------------------------------ text editor

@Composable
fun TextEditorScreen(vm: FileManagerViewModel, entry: FileEntry) {
    var text by remember(entry.location.key) { mutableStateOf<String?>(null) }
    var dirty by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }

    LaunchedEffect(entry.location.key) {
        val loaded = vm.readText(entry)
        text = loaded
        failed = loaded == null
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ViewerTopBar(
            title = entry.name,
            subtitle = entry.location.key.substringAfter(':').trimStart('/'),
            onBack = { if (dirty) confirmDiscard = true else vm.onBrowser() },
        ) {
            IconButton(
                onClick = { text?.let { vm.saveText(entry, it); dirty = false } },
                enabled = dirty && text != null,
            ) {
                Icon(Icons.Outlined.Save, contentDescription = "Save", tint = if (dirty) Gold else TextMuted)
            }
            IconButton(onClick = { vm.share(listOf(entry)) }) {
                Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextMuted)
            }
        }
        when {
            failed -> EmptyState(
                icon = Icons.Outlined.Description,
                title = "Cannot read this file",
                message = "It may be binary, too large, or protected.",
            )
            text == null -> LoadingLine("Opening file…")
            else -> {
                androidx.compose.material3.OutlinedTextField(
                    value = text!!,
                    onValueChange = { text = it; dirty = true },
                    modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 10.dp),
                    textStyle = androidx.compose.ui.text.TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        color = TextPrimary,
                    ),
                    singleLine = false,
                    maxLines = Int.MAX_VALUE,
                    shape = MaterialTheme.shapes.small,
                    colors = com.anatej.filemanager.ui.anatejTextFieldColors(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${text!!.count { it == '\n' } + 1} lines · ${text!!.length} chars",
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (dirty) "UNSAVED" else "SAVED",
                        color = if (dirty) Gold else TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }
    }
    if (confirmDiscard) {
        AnatejConfirmDialog(
            title = "Discard changes?",
            message = "Your edits to ${entry.name} have not been saved.",
            confirmLabel = "Discard",
            destructive = true,
            onConfirm = { dirty = false; vm.onBrowser() },
            onDismiss = { confirmDiscard = false },
        )
    }
}

// ---------------------------------------------------------------- image viewer

@Composable
fun ImageViewerScreen(vm: FileManagerViewModel, entry: FileEntry, entries: List<FileEntry>, initialIndex: Int) {
    val pager = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, (entries.size - 1).coerceAtLeast(0)),
    ) { entries.size.coerceAtLeast(1) }
    val current = entries.getOrNull(pager.currentPage) ?: entry
    Box(Modifier.fillMaxSize().background(Color.Black)) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            ZoomableImage(vm, entries.getOrElse(page) { entry })
        }
        Column(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .background(Color.Black.copy(alpha = 0.55f)),
        ) {
            ViewerTopBar(
                title = current.name,
                subtitle = "${pager.currentPage + 1} / ${entries.size.coerceAtLeast(1)}",
                onBack = { vm.onBrowser() },
            ) {
                IconButton(onClick = { vm.share(listOf(current)) }) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextSecondary)
                }
                IconButton(onClick = { vm.openWith(current) }) {
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open with", tint = TextSecondary)
                }
            }
        }
        if (entries.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                entries.forEachIndexed { index, _ ->
                    Box(
                        Modifier
                            .size(if (index == pager.currentPage) 8.dp else 5.dp)
                            .clip(CircleShape)
                            .background(if (index == pager.currentPage) Gold else TextMuted),
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomableImage(vm: FileManagerViewModel, entry: FileEntry) {
    val bitmap by produceState<ImageBitmap?>(null, entry.location.key) {
        value = vm.loadImageBitmap(entry)
    }
    var scale by remember(entry.location.key) { mutableStateOf(1f) }
    var offset by remember(entry.location.key) { mutableStateOf(Offset.Zero) }
    val transformState = rememberTransformableState { zoomChange, panChange, _ ->
        scale = (scale * zoomChange).coerceIn(1f, 6f)
        offset = if (scale > 1f) offset + panChange else Offset.Zero
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val image = bitmap
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = entry.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y,
                    )
                    .transformable(transformState)
                    .let { it }
                    .then(
                        Modifier.pointerInputTap(
                            onDoubleTap = {
                                if (scale > 1.05f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.4f
                                }
                            },
                        ),
                    ),
            )
        } else {
            LoadingLine("Loading image…")
        }
    }
}

private fun Modifier.pointerInputTap(onDoubleTap: () -> Unit): Modifier =
    this.then(
        Modifier.pointerInput(Unit) {
            detectTapGestures(onDoubleTap = { onDoubleTap() })
        },
    )

// ------------------------------------------------------------------ PDF viewer

private data class PdfResult(
    val pages: List<ImageBitmap> = emptyList(),
    val error: String? = null,
)

@Composable
fun PdfViewerScreen(vm: FileManagerViewModel, entry: FileEntry) {
    val context = LocalContext.current
    val result by produceState<PdfResult?>(null, entry.location.key) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val uri = vm.mediaUri(entry) ?: error("Cannot open file")
                val descriptor = if (uri.scheme == "file") {
                    ParcelFileDescriptor.open(File(uri.path!!), ParcelFileDescriptor.MODE_READ_ONLY)
                } else {
                    context.contentResolver.openFileDescriptor(uri, "r")
                        ?: error("Cannot open file")
                }
                descriptor.use { pdfDescriptor ->
                    PdfRenderer(pdfDescriptor).use { renderer ->
                        val pages = mutableListOf<ImageBitmap>()
                        val count = renderer.pageCount.coerceAtMost(80)
                        for (index in 0 until count) {
                            renderer.openPage(index).use { page ->
                                val width = 1100
                                val height = (width * page.height.toFloat() / page.width).toInt().coerceAtLeast(1)
                                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                                bitmap.eraseColor(android.graphics.Color.WHITE)
                                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                pages += bitmap.asImageBitmap()
                            }
                        }
                        PdfResult(pages)
                    }
                }
            }.getOrElse { PdfResult(error = it.message ?: "Could not render PDF") }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ViewerTopBar(
            title = entry.name,
            subtitle = "PDF document",
            onBack = { vm.onBrowser() },
        ) {
            IconButton(onClick = { vm.share(listOf(entry)) }) {
                Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextMuted)
            }
            IconButton(onClick = { vm.openWith(entry) }) {
                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open with", tint = TextMuted)
            }
        }
        when {
            result == null -> LoadingLine("Rendering PDF…")
            result!!.error != null -> EmptyState(
                icon = Icons.Outlined.Description,
                title = "Could not open PDF",
                message = result!!.error ?: "The file may be password-protected.",
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                itemsIndexed(result!!.pages) { index, page ->
                    Column {
                        Image(
                            bitmap = page,
                            contentDescription = "Page ${index + 1}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(Color.White),
                        )
                        Text(
                            "Page ${index + 1}",
                            color = TextMuted,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- media player

@Composable
fun MediaPlayerScreen(vm: FileManagerViewModel, entry: FileEntry) {
    val context = LocalContext.current
    val uri by produceState<Uri?>(null, entry.location.key) {
        value = vm.mediaUri(entry)
    }
    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ViewerTopBar(
            title = entry.name,
            subtitle = if (entry.kind == com.anatej.filemanager.core.EntryKind.VIDEO) "Video" else "Audio",
            onBack = { vm.onBrowser() },
        ) {
            IconButton(onClick = { vm.share(listOf(entry)) }) {
                Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextMuted)
            }
        }
        val mediaUri = uri
        if (mediaUri == null) {
            LoadingLine("Preparing media…")
        } else if (entry.kind == com.anatej.filemanager.core.EntryKind.VIDEO) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val controller = MediaController(ctx)
                        controller.setAnchorView(this)
                        setMediaController(controller)
                        setVideoURI(mediaUri)
                        setOnPreparedListener { player ->
                            player.isLooping = false
                            start()
                        }
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            AudioPlayer(mediaUri, entry)
        }
    }
}

@Composable
private fun AudioPlayer(uri: Uri, entry: FileEntry) {
    val context = LocalContext.current
    var prepared by remember(uri) { mutableStateOf(false) }
    var playing by remember(uri) { mutableStateOf(false) }
    var duration by remember(uri) { mutableIntStateOf(0) }
    var position by remember(uri) { mutableIntStateOf(0) }
    var error by remember(uri) { mutableStateOf<String?>(null) }
    val player = remember(uri) {
        runCatching {
            MediaPlayer().apply {
                setDataSource(context, uri)
                setOnPreparedListener {
                    duration = it.duration
                    prepared = true
                    it.start()
                    playing = true
                }
                setOnCompletionListener { playing = false }
                setOnErrorListener { _, _, _ ->
                    error = "Playback failed"
                    true
                }
                prepareAsync()
            }
        }.getOrNull()
    }
    DisposableEffect(player) {
        onDispose { runCatching { player?.release() } }
    }
    LaunchedEffect(player) {
        while (player != null) {
            if (prepared) runCatching { position = player.currentPosition }
            delay(400)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(150.dp)
                .clip(CircleShape)
                .background(Gold.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.MusicNote, contentDescription = null, tint = Gold, modifier = Modifier.size(64.dp))
        }
        Spacer(Modifier.height(22.dp))
        Text(entry.name, color = TextPrimary, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(formatBytes(entry.size), color = TextMuted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(20.dp))
        if (error != null) {
            Text(error!!, color = com.anatej.filemanager.ui.theme.Rose, style = MaterialTheme.typography.bodySmall)
        }
        Slider(
            value = position.toFloat().coerceIn(0f, duration.toFloat().coerceAtLeast(1f)),
            onValueChange = { value ->
                runCatching { player?.seekTo(value.toInt()) }
                position = value.toInt()
            },
            valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
            colors = SliderDefaults.colors(
                thumbColor = Gold,
                activeTrackColor = Gold,
                inactiveTrackColor = Surface,
            ),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(clock(position), color = TextMuted, style = MaterialTheme.typography.labelSmall)
            Text(clock(duration), color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(12.dp))
        IconButton(
            onClick = {
                val media = player ?: return@IconButton
                if (playing) {
                    media.pause()
                    playing = false
                } else {
                    media.start()
                    playing = true
                }
            },
            modifier = Modifier.size(64.dp),
        ) {
            Icon(
                if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                contentDescription = if (playing) "Pause" else "Play",
                tint = Gold,
                modifier = Modifier.size(42.dp),
            )
        }
    }
}

private fun clock(millis: Int): String {
    val totalSeconds = (millis / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}

// -------------------------------------------------------------- archive viewer

@Composable
fun ArchiveViewerScreen(vm: FileManagerViewModel, entry: FileEntry) {
    var listing by remember(entry.location.key) { mutableStateOf<ArchiveListing?>(null) }
    var password by remember(entry.location.key) { mutableStateOf("") }
    var retry by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(entry.location.key, retry) {
        loading = true
        listing = vm.archiveListing(entry, password.ifBlank { null })
        loading = false
    }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ViewerTopBar(
            title = entry.name,
            subtitle = listing?.let { "${it.entries.size} entries · ${formatBytes(it.totalSize)}" } ?: "Archive",
            onBack = { vm.onBrowser() },
        ) {
            IconButton(onClick = { vm.extract(entry, password.ifBlank { null }) }) {
                Icon(Icons.Outlined.Archive, contentDescription = "Extract", tint = Gold)
            }
            IconButton(onClick = { vm.share(listOf(entry)) }) {
                Icon(Icons.Outlined.Share, contentDescription = "Share", tint = TextMuted)
            }
        }

        when {
            loading -> LoadingLine("Reading archive…")
            listing == null -> EmptyState(
                icon = Icons.Outlined.Archive,
                title = "Cannot open archive",
                message = "This format may need a password or is not supported.",
            )
            else -> {
                val archive = listing!!
                if (archive.note != null || archive.encrypted) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                        if (archive.note != null) {
                            Text(archive.note!!, color = Gold, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(5.dp))
                        AnatejTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = "Archive password (if required)",
                            singleLine = true,
                            imeAction = ImeAction.Done,
                        )
                        Row {
                            GhostButton("Retry", { retry++ })
                            GhostButton("Extract", { vm.extract(entry, password.ifBlank { null }) })
                        }
                    }
                }
                if (archive.entries.isEmpty()) {
                    EmptyState(
                        icon = Icons.Outlined.Archive,
                        title = "Empty archive",
                        message = "There is nothing to extract.",
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        itemsIndexed(archive.entries) { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.small)
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    if (item.isDirectory) Icons.Outlined.Folder else Icons.AutoMirrored.Outlined.InsertDriveFile,
                                    contentDescription = null,
                                    tint = if (item.isDirectory) Gold else TextMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(9.dp))
                                Text(
                                    item.name,
                                    color = TextPrimary,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    if (item.isDirectory) "" else formatBytes(item.size),
                                    color = TextMuted,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
