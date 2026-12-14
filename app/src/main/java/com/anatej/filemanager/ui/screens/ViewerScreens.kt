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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.ArchiveEntry
import com.anatej.filemanager.core.ArchiveListing
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejConfirmDialog
import com.anatej.filemanager.ui.AnatejTextField
import com.anatej.filemanager.ui.ClayButton
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClaySpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File

// Media viewers keep their canvas dark so photos, video and audio chrome are
// shown without a tinted backdrop. These canvas, panel and control values are
// intentionally fixed media-dark surfaces and do not follow light/dark, AMOLED
// or high-contrast surface tokens. Text, icons and hairlines painted on top are
// derived from the active clay palette by [viewerMediaColors] so high-contrast
// and AMOLED text colours still apply where possible.
private val ViewerDarkCanvas = Color(0xFF0D0C10)
private val ViewerDarkPanel = Color(0xFF18161E)
private val ViewerDarkControl = Color(0xFF262330)
private val ViewerDarkErrorLight = Color(0xFFFFB4AB)

private data class ViewerMediaColors(
    val onDark: Color,
    val onDarkMuted: Color,
    val onDarkFaint: Color,
    val onDarkError: Color,
)

@Composable
private fun viewerMediaColors(): ViewerMediaColors {
    val palette = LocalClayPalette.current
    val darkTheme = palette.background.luminance() < 0.5f
    return if (darkTheme) {
        ViewerMediaColors(
            onDark = palette.textPrimary,
            onDarkMuted = palette.textSecondary,
            onDarkFaint = palette.textMuted,
            onDarkError = palette.danger,
        )
    } else {
        // Light palettes have dark body-text tokens, so use the palette's raised
        // surface (pure white under high contrast) as the light-on-dark ink.
        ViewerMediaColors(
            onDark = palette.surfaceRaised,
            onDarkMuted = palette.surfaceRaised.copy(alpha = 0.82f),
            onDarkFaint = palette.surfaceRaised.copy(alpha = 0.58f),
            onDarkError = ViewerDarkErrorLight,
        )
    }
}

// ------------------------------------------------------------------ scaffold

/**
 * Shared chrome for every viewer: a floating, heavily rounded clay header that
 * holds the back target, a wrapping title block and up to two 48dp actions.
 *
 * [dark] switches the header to the media tone (light text and icons on a dark
 * panel). [overlayHeader] lets the content run edge to edge underneath the
 * header, which is what the full-bleed image and video canvases need.
 */
@Composable
private fun ViewerScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    dark: Boolean = false,
    overlayHeader: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable BoxScope.() -> Unit,
) {
    Box(Modifier.fillMaxSize().background(if (dark) ViewerDarkCanvas else Color.Transparent)) {
        if (overlayHeader) {
            content()
            ViewerHeader(
                title = title,
                subtitle = subtitle,
                onBack = onBack,
                dark = true,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp)
                    .padding(top = 8.dp),
                actions = actions,
            )
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                ViewerHeader(
                    title = title,
                    subtitle = subtitle,
                    onBack = onBack,
                    dark = dark,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 4.dp, bottom = 12.dp),
                    actions = actions,
                )
                Box(Modifier.fillMaxWidth().weight(1f)) { content() }
            }
        }
    }
}

@Composable
private fun ViewerHeader(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    dark: Boolean,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val palette = LocalClayPalette.current
    val media = viewerMediaColors()
    val spec = LocalClaySpec.current
    val shape = MaterialTheme.shapes.large
    val body: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (dark) {
                ViewerDarkIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", onBack)
            } else {
                ClayIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    onClick = onBack,
                    tint = palette.textSecondary,
                    containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (dark) media.onDark else palette.textPrimary,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        color = if (dark) media.onDarkMuted else palette.textMuted,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        }
    }
    if (dark) {
        Box(
            modifier
                .fillMaxWidth()
                .shadow(spec.elevationRaised, shape)
                .clip(shape)
                .background(ViewerDarkPanel.copy(alpha = 0.94f), shape)
                .border(1.dp, media.onDark.copy(alpha = 0.12f), shape),
        ) {
            body()
        }
    } else {
        ClayCard(
            modifier = modifier.fillMaxWidth(),
            contentPadding = PaddingValues(4.dp),
            shape = shape,
        ) {
            body()
        }
    }
}

@Composable
private fun ViewerDarkIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val media = viewerMediaColors()
    ClayIconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = onClick,
        tint = media.onDark,
        containerColor = ViewerDarkControl,
    )
}

@Composable
private fun ViewerDarkLoading(label: String) {
    val media = viewerMediaColors()
    Row(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = media.onDarkMuted,
            strokeWidth = 2.dp,
        )
        Text(label, color = media.onDarkMuted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun ViewerLoadingCard(label: String) {
    val palette = LocalClayPalette.current
    Box(
        Modifier.fillMaxSize().padding(16.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        ClayCard(Modifier.fillMaxWidth()) {
            Text(label, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(12.dp))
            ClayProgressBar(progress = null)
        }
    }
}

// ------------------------------------------------------------------ text editor

@Composable
fun TextEditorScreen(vm: FileManagerViewModel, entry: FileEntry) {
    var text by remember(entry.location.key) { mutableStateOf<String?>(null) }
    var dirty by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    var confirmDiscard by remember { mutableStateOf(false) }
    val palette = LocalClayPalette.current

    LaunchedEffect(entry.location.key) {
        val loaded = vm.readText(entry)
        text = loaded
        failed = loaded == null
    }

    ViewerScaffold(
        title = entry.name,
        subtitle = entry.location.key.substringAfter(':').trimStart('/'),
        onBack = { if (dirty) confirmDiscard = true else vm.navigateBack() },
        actions = {
            ClayIconButton(
                icon = Icons.Outlined.Save,
                contentDescription = "Save",
                onClick = {
                    text?.let {
                        vm.saveText(entry, it)
                        dirty = false
                    }
                },
                enabled = dirty && text != null,
                tint = if (dirty) palette.accentDeep else palette.textMuted,
                containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
            )
            ClayIconButton(
                icon = Icons.Outlined.Share,
                contentDescription = "Share",
                onClick = { vm.share(listOf(entry)) },
                tint = palette.textSecondary,
                containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
            )
        },
    ) {
        val body = text
        when {
            failed -> Box(
                Modifier.fillMaxSize().padding(16.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                ClayCard(Modifier.fillMaxWidth()) {
                    EmptyState(
                        icon = Icons.Outlined.Description,
                        title = "Cannot read this file",
                        message = "It may be binary, too large, or protected.",
                    )
                }
            }
            body == null -> ViewerLoadingCard("Opening file…")
            else -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 12.dp),
            ) {
                ClayCard(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(4.dp),
                ) {
                    OutlinedTextField(
                        value = body,
                        onValueChange = {
                            text = it
                            dirty = true
                        },
                        modifier = Modifier.fillMaxSize(),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Monospace,
                        ),
                        singleLine = false,
                        maxLines = Int.MAX_VALUE,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = palette.outline.copy(alpha = 0.85f),
                            cursorColor = palette.accent,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary,
                            focusedContainerColor = palette.surfaceRaised,
                            unfocusedContainerColor = palette.surface,
                        ),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(palette.surfaceRaised.copy(alpha = 0.9f))
                        .border(1.dp, palette.outline.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${body.count { it == '\n' } + 1} lines · ${body.length} chars",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.weight(1f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (dirty) "Unsaved changes" else "Saved",
                        color = if (dirty) palette.accentDeep else palette.textMuted,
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
            onConfirm = {
                dirty = false
                vm.navigateBack()
            },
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
    val palette = LocalClayPalette.current
    val media = viewerMediaColors()

    ViewerScaffold(
        title = current.name,
        subtitle = "${pager.currentPage + 1} / ${entries.size.coerceAtLeast(1)}",
        onBack = { vm.navigateBack() },
        dark = true,
        overlayHeader = true,
        actions = {
            ViewerDarkIconButton(Icons.Outlined.Share, "Share") { vm.share(listOf(current)) }
            ViewerDarkIconButton(Icons.AutoMirrored.Outlined.OpenInNew, "Open with") { vm.openWith(current) }
        },
    ) {
        HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
            ZoomableImage(vm, entries.getOrElse(page) { entry })
        }
        if (entries.size > 1) {
            val pillShape = RoundedCornerShape(50)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 24.dp)
                    .clip(pillShape)
                    .background(ViewerDarkPanel.copy(alpha = 0.86f))
                    .border(1.dp, media.onDark.copy(alpha = 0.10f), pillShape)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (entries.size <= 12) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        entries.forEachIndexed { index, _ ->
                            val active = index == pager.currentPage
                            Box(
                                Modifier
                                    .width(if (active) 16.dp else 8.dp)
                                    .height(8.dp)
                                    .clip(pillShape)
                                    .background(
                                        if (active) palette.accentBright else media.onDarkFaint.copy(alpha = 0.55f),
                                    ),
                            )
                        }
                    }
                } else {
                    Text(
                        text = "${pager.currentPage + 1} / ${entries.size}",
                        color = media.onDark,
                        style = MaterialTheme.typography.labelMedium,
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
            ViewerDarkLoading("Loading image…")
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
    val palette = LocalClayPalette.current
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

    ViewerScaffold(
        title = entry.name,
        subtitle = result?.pages?.takeIf { it.isNotEmpty() }?.let { countLabel(it.size, "page") } ?: "",
        onBack = { vm.navigateBack() },
        actions = {
            ClayIconButton(
                icon = Icons.Outlined.Share,
                contentDescription = "Share",
                onClick = { vm.share(listOf(entry)) },
                tint = palette.textSecondary,
                containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
            )
            ClayIconButton(
                icon = Icons.AutoMirrored.Outlined.OpenInNew,
                contentDescription = "Open with",
                onClick = { vm.openWith(entry) },
                tint = palette.textSecondary,
                containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
            )
        },
    ) {
        val pdf = result
        when {
            pdf == null -> ViewerLoadingCard("Rendering PDF…")
            pdf.error != null -> Box(
                Modifier.fillMaxSize().padding(16.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                ClayCard(Modifier.fillMaxWidth()) {
                    EmptyState(
                        icon = Icons.Outlined.Description,
                        title = "Could not open PDF",
                        message = pdf.error ?: "The file may be password-protected.",
                    )
                }
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                itemsIndexed(pdf.pages) { index, page ->
                    ClayCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(8.dp),
                    ) {
                        Image(
                            bitmap = page,
                            contentDescription = "Page ${index + 1}",
                            contentScale = ContentScale.FillWidth,
                            // Fixed white backdrop for rendered PDF pages.
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(Color.White),
                        )
                        Text(
                            text = "Page ${index + 1}",
                            color = palette.textMuted,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(start = 8.dp, top = 8.dp),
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
    val uri by produceState<Uri?>(null, entry.location.key) {
        value = vm.mediaUri(entry)
    }
    val video = entry.kind == EntryKind.VIDEO

    ViewerScaffold(
        title = entry.name,
        subtitle = "",
        onBack = { vm.navigateBack() },
        dark = true,
        actions = {
            ViewerDarkIconButton(Icons.Outlined.Share, "Share") { vm.share(listOf(entry)) }
        },
    ) {
        val mediaUri = uri
        if (mediaUri == null) {
            ViewerDarkLoading("Preparing media…")
        } else if (video) {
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
                // Fixed black letterbox behind video frames.
                modifier = Modifier.fillMaxSize().background(Color.Black),
            )
        } else {
            AudioPlayer(mediaUri, entry)
        }
    }
}

@Composable
private fun AudioPlayer(uri: Uri, entry: FileEntry) {
    val context = LocalContext.current
    val palette = LocalClayPalette.current
    val media = viewerMediaColors()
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
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val artShape = MaterialTheme.shapes.extraLarge
        Box(
            Modifier
                .size(168.dp)
                .clip(artShape)
                .background(ViewerDarkPanel)
                .border(1.dp, media.onDark.copy(alpha = 0.10f), artShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.MusicNote,
                contentDescription = null,
                tint = palette.accentBright,
                modifier = Modifier.size(72.dp),
            )
        }
        Text(formatBytes(entry.size), color = media.onDarkMuted, style = MaterialTheme.typography.bodySmall)

        val cardShape = MaterialTheme.shapes.large
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(ViewerDarkPanel)
                .border(1.dp, media.onDark.copy(alpha = 0.10f), cardShape)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Slider(
                value = position.toFloat().coerceIn(0f, duration.toFloat().coerceAtLeast(1f)),
                onValueChange = { value ->
                    runCatching { player?.seekTo(value.toInt()) }
                    position = value.toInt()
                },
                valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                colors = SliderDefaults.colors(
                    thumbColor = palette.accentBright,
                    activeTrackColor = palette.accentBright,
                    inactiveTrackColor = media.onDark.copy(alpha = 0.18f),
                    activeTickColor = Color.Transparent,
                    inactiveTickColor = Color.Transparent,
                ),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(clock(position), color = media.onDarkMuted, style = MaterialTheme.typography.labelMedium)
                Text(clock(duration), color = media.onDarkMuted, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(palette.accent, palette.accentDeep)))
                    .border(1.dp, palette.accentDeep.copy(alpha = 0.45f), CircleShape)
                    .clickable(role = Role.Button) {
                        val media = player ?: return@clickable
                        if (playing) {
                            media.pause()
                            playing = false
                        } else {
                            media.start()
                            playing = true
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (playing) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                    contentDescription = if (playing) "Pause" else "Play",
                    tint = palette.onAccent,
                    modifier = Modifier.size(40.dp),
                )
            }
        }
        if (error != null) {
            Text(
                text = error.orEmpty(),
                color = media.onDarkError,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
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
    val palette = LocalClayPalette.current

    LaunchedEffect(entry.location.key, retry) {
        loading = true
        listing = vm.archiveListing(entry, password.ifBlank { null })
        loading = false
    }

    ViewerScaffold(
        title = entry.name,
        subtitle = listing?.let { countLabel(it.entries.size, "entry", "entries") + " · " + formatBytes(it.totalSize) } ?: "",
        onBack = { vm.navigateBack() },
        actions = {
            ClayIconButton(
                icon = Icons.Outlined.Share,
                contentDescription = "Share",
                onClick = { vm.share(listOf(entry)) },
                tint = palette.textSecondary,
                containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
            )
        },
    ) {
        when {
            loading -> ViewerLoadingCard("Reading archive…")
            listing == null -> Box(
                Modifier.fillMaxSize().padding(16.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                ClayCard(Modifier.fillMaxWidth()) {
                    EmptyState(
                        icon = Icons.Outlined.Archive,
                        title = "Cannot open archive",
                        message = "This format may need a password or is not supported.",
                    )
                }
            }
            else -> {
                val archive = listing!!
                Column(Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (archive.note != null || archive.encrypted) {
                            item {
                                ClayCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentPadding = PaddingValues(16.dp),
                                ) {
                                    val note = archive.note
                                    if (note != null) {
                                        Text(note, color = palette.accentDeep, style = MaterialTheme.typography.bodyMedium)
                                        Spacer(Modifier.height(12.dp))
                                    }
                                    AnatejTextField(
                                        value = password,
                                        onValueChange = { password = it },
                                        label = "Archive password",
                                        singleLine = true,
                                        imeAction = ImeAction.Done,
                                        keyboardActions = KeyboardActions(onDone = { retry++ }),
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    ClayButton(
                                        text = "Retry",
                                        onClick = { retry++ },
                                        modifier = Modifier.fillMaxWidth(),
                                        tonal = true,
                                    )
                                }
                            }
                        }
                        if (archive.entries.isEmpty()) {
                            item {
                                ClayCard(Modifier.fillMaxWidth()) {
                                    EmptyState(
                                        icon = Icons.Outlined.Archive,
                                        title = "Empty archive",
                                        message = "There is nothing to extract.",
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(archive.entries) { _, item ->
                                ArchiveEntryRow(item)
                            }
                        }
                    }
                    ClayButton(
                        text = "Extract archive",
                        onClick = { vm.requestExtraction(entry, password.ifBlank { null }) },
                        icon = Icons.Outlined.Archive,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchiveEntryRow(item: ArchiveEntry) {
    val palette = LocalClayPalette.current
    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(palette.surfaceRaised.copy(alpha = 0.72f))
            .border(1.dp, palette.outline.copy(alpha = 0.50f), shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (item.isDirectory && !item.name.endsWith("/")) item.name + "/" else item.name,
            color = if (item.isDirectory) palette.accentDeep else palette.textPrimary,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (!item.isDirectory) {
            Spacer(Modifier.width(12.dp))
            Text(
                text = formatBytes(item.size),
                color = palette.textMuted,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

private fun countLabel(count: Int, singular: String, plural: String = singular + "s"): String =
    "$count ${if (count == 1) singular else plural}"
