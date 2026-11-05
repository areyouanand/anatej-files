package com.anatej.filemanager.core

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.ThumbnailUtils
import android.os.Build
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.graphics.pdf.PdfRenderer
import android.util.LruCache
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Memory-bounded thumbnails for images, videos, PDFs and APK icons. */
class ThumbnailLoader(private val context: Context) {

    private val cache = object : LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    suspend fun load(entry: FileEntry, sizePx: Int): Bitmap? = withContext(Dispatchers.IO) {
        val key = "${entry.location.key}|${entry.lastModified}|$sizePx"
        cache.get(key)?.let { return@withContext it }
        val bitmap = runCatching {
            when {
                entry.kind == EntryKind.IMAGE -> loadImage(entry, sizePx)
                entry.kind == EntryKind.VIDEO -> loadVideo(entry, sizePx)
                entry.kind == EntryKind.APK -> loadApk(entry, sizePx)
                entry.kind == EntryKind.DOCUMENT && entry.extension == "pdf" -> loadPdf(entry, sizePx)
                else -> null
            }
        }.getOrNull()
        if (bitmap != null) cache.put(key, bitmap)
        bitmap
    }

    /** Full-screen image decode, sampled to a safe maximum side. */
    suspend fun loadFull(entry: FileEntry, maxSide: Int = 2560): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching { loadImage(entry, maxSide) }.getOrNull()
        }

    fun clear() = cache.evictAll()

    private fun loadImage(entry: FileEntry, sizePx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val localPath = (entry.location as? Location.Local)?.path
        if (localPath != null) {
            BitmapFactory.decodeFile(localPath, bounds)
        } else {
            entry.documentUri?.let { uri ->
                context.contentResolver.openInputStream(android.net.Uri.parse(uri))?.use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
            }
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        val sample = sampleSize(bounds.outWidth, bounds.outHeight, sizePx)
        val options = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = if (localPath != null) {
            BitmapFactory.decodeFile(localPath, options)
        } else {
            entry.documentUri?.let { uri ->
                context.contentResolver.openInputStream(android.net.Uri.parse(uri))?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
            }
        } ?: return null
        val scale = minOf(
            sizePx.toFloat() / decoded.width,
            sizePx.toFloat() / decoded.height,
            1f,
        )
        val targetWidth = (decoded.width * scale).toInt().coerceAtLeast(1)
        val targetHeight = (decoded.height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(decoded, targetWidth, targetHeight, true)
            .also { if (it !== decoded) decoded.recycle() }
    }

    private fun loadVideo(entry: FileEntry, sizePx: Int): Bitmap? {
        val path = (entry.location as? Location.Local)?.path ?: return null
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ThumbnailUtils.createVideoThumbnail(
                File(path),
                Size(sizePx, sizePx),
                CancellationSignal(),
            )
        } else {
            @Suppress("DEPRECATION")
            ThumbnailUtils.createVideoThumbnail(path, android.provider.MediaStore.Video.Thumbnails.MINI_KIND)
        }
    }

    private fun loadApk(entry: FileEntry, sizePx: Int): Bitmap? {
        val path = (entry.location as? Location.Local)?.path ?: return null
        val archive = context.packageManager.getPackageArchiveInfo(
            path,
            android.content.pm.PackageManager.GET_ACTIVITIES,
        ) ?: return null
        val info = archive.applicationInfo ?: return null
        info.sourceDir = path
        info.publicSourceDir = path
        val drawable = runCatching {
            context.packageManager.getApplicationIcon(info)
        }.getOrNull() ?: return null
        return drawable.toBitmap(sizePx, sizePx)
    }

    private fun loadPdf(entry: FileEntry, sizePx: Int): Bitmap? {
        val path = (entry.location as? Location.Local)?.path ?: return null
        return runCatching {
            ParcelFileDescriptor.open(File(path), ParcelFileDescriptor.MODE_READ_ONLY).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    if (renderer.pageCount == 0) return@use null
                    renderer.openPage(0).use { page ->
                        val width = sizePx
                        val height = (width * page.height.toFloat() / page.width).toInt()
                            .coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap
                    }
                }
            }
        }.getOrNull()
    }

    private fun sampleSize(width: Int, height: Int, target: Int): Int {
        var sample = 1
        var largest = maxOf(width, height)
        while (largest / sample > target * 2) sample *= 2
        return sample
    }
}

fun Drawable.toBitmap(width: Int, height: Int): Bitmap {
    if (this is BitmapDrawable && bitmap != null) {
        return Bitmap.createScaledBitmap(bitmap, width, height, true)
    }
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    setBounds(0, 0, width, height)
    draw(canvas)
    return bitmap
}
