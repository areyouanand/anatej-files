package com.anatej.filemanager.core

import android.provider.MediaStore
import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Fast category and recents lists from MediaStore. Files are still opened by
 * path, so the system index is only used for discovery.
 */
class MediaRepository(private val context: Context) {

    suspend fun recent(limit: Int = 200): List<FileEntry> = withContext(Dispatchers.IO) {
        query(
            selection = null,
            args = null,
            sort = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC",
            limit = limit,
        )
    }

    suspend fun ofKind(kind: EntryKind, limit: Int = 500): List<FileEntry> =
        withContext(Dispatchers.IO) {
            val sort = "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            when (kind) {
                EntryKind.IMAGE -> query(
                    "media_type=?",
                    arrayOf(MediaStore.Files.FileColumns.MEDIA_TYPE_IMAGE.toString()),
                    sort,
                    limit,
                )

                EntryKind.VIDEO -> query(
                    "media_type=?",
                    arrayOf(MediaStore.Files.FileColumns.MEDIA_TYPE_VIDEO.toString()),
                    sort,
                    limit,
                )

                EntryKind.AUDIO -> query(
                    "media_type=?",
                    arrayOf(MediaStore.Files.FileColumns.MEDIA_TYPE_AUDIO.toString()),
                    sort,
                    limit,
                )

                EntryKind.DOCUMENT, EntryKind.TEXT -> {
                    val placeholders = DOCUMENT_MIMES.joinToString(",") { "?" }
                    query("mime_type IN ($placeholders)", DOCUMENT_MIMES.toTypedArray(), sort, limit)
                }

                EntryKind.ARCHIVE, EntryKind.APK -> {
                    val extensions = kindExtensions(kind)
                    val clauses = extensions.joinToString(" OR ") { "lower(_data) LIKE ?" }
                    query(clauses, extensions.map { "%$it" }.toTypedArray(), sort, limit)
                }

                else -> emptyList()
            }
        }

    private fun kindExtensions(kind: EntryKind): List<String> = when (kind) {
        EntryKind.ARCHIVE -> ARCHIVE_EXTENSIONS.map { ".$it" }
        EntryKind.APK -> listOf(".apk", ".xapk", ".apks")
        else -> emptyList()
    }

    private fun query(
        selection: String?,
        args: Array<String>?,
        sort: String,
        limit: Int,
    ): List<FileEntry> {
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATA,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.MEDIA_TYPE,
        )
        val collection: Uri = MediaStore.Files.getContentUri("external")
        val results = mutableListOf<FileEntry>()
        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                args,
                sort,
            )?.use { cursor ->
                val nameIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val dataIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATA)
                val sizeIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
                val dateIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_MODIFIED)
                val mediaIndex = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MEDIA_TYPE)
                var count = 0
                while (cursor.moveToNext() && count < limit) {
                    val path = cursor.getString(dataIndex) ?: continue
                    if (path.isBlank()) continue
                    val file = File(path)
                    if (!file.exists()) continue
                    val name = cursor.getString(nameIndex) ?: file.name
                    val isDirectory = false
                    results += FileEntry(
                        name = name,
                        location = Location.Local(path),
                        isDirectory = isDirectory,
                        size = cursor.getLong(sizeIndex),
                        lastModified = cursor.getLong(dateIndex) * 1000L,
                        isHidden = name.startsWith("."),
                        isReadable = file.canRead(),
                        isWritable = file.canWrite(),
                        kind = kindFor(name, isDirectory),
                    )
                    count++
                }
            }
        }
        return results
    }

    private companion object {
        val DOCUMENT_MIMES = listOf(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "text/plain",
            "text/markdown",
            "application/epub+zip",
        )
    }
}
