package com.anatej.filemanager

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.AtomicFile
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.graphics.asImageBitmap
import com.anatej.filemanager.core.EntryKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Import only pixels. Never retain a grant to the original document or run pack code. */
class IconLibrary(private val app: Context) {
    private val images = mutableStateMapOf<EntryKind, androidx.compose.ui.graphics.ImageBitmap>()
    operator fun get(kind: EntryKind) = images[kind]
    private fun file(kind: EntryKind) = AtomicFile(File(app.filesDir, "icons/${kind.name}.png"))

    suspend fun load() {
        val saved = withContext(Dispatchers.IO) {
            EntryKind.entries.mapNotNull { kind ->
                runCatching { file(kind).openRead().use { input ->
                    BitmapFactory.decodeStream(input)?.let { kind to it.asImageBitmap() }
                } }.getOrNull()
            }
        }
        for ((kind, image) in saved) images.putIfAbsent(kind, image)
    }

    suspend fun replace(kind: EntryKind, source: Uri): Boolean {
        val result = withContext(Dispatchers.IO) {
            runCatching {
                val resolver = app.contentResolver
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(source)?.use { BitmapFactory.decodeStream(it, null, options) }
                require(options.outWidth in 1..16384 && options.outHeight in 1..16384)
                options.inJustDecodeBounds = false
                options.inSampleSize = 1
                while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize > 256) options.inSampleSize *= 2
                val bitmap = requireNotNull(resolver.openInputStream(source)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                })
                val target = file(kind)
                val output = target.startWrite()
                try {
                    check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                    target.finishWrite(output)
                } catch (e: Exception) {
                    target.failWrite(output)
                    throw e
                }
                bitmap.asImageBitmap()
            }.getOrNull()
        } ?: return false
        images[kind] = result
        return true
    }

    fun reset(kind: EntryKind) {
        file(kind).delete()
        images.remove(kind)
    }
}
