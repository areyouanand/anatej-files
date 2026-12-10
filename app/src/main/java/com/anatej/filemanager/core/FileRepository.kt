package com.anatej.filemanager.core

import android.content.Context
import android.net.Uri
import android.os.Environment
import android.webkit.MimeTypeMap
import androidx.documentfile.provider.DocumentFile
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.nio.file.Files

/**
 * Reads and writes the three location families the app supports:
 * local storage, the SAF document tree (cloud providers and SD cards exposed by
 * other apps) and optional root paths. Long-running callers run these on
 * Dispatchers.IO.
 */
class FileRepository(private val context: Context) {

    private val remote = RemoteRepository(context)

    fun list(
        location: Location,
        includeHidden: Boolean = false,
        sort: SortSpec = SortSpec(),
    ): List<FileEntry> {
        val entries = when (location) {
            is Location.Local -> listLocal(location.path)
            is Location.Root -> RootShell.list(location.path)
            is Location.Saf -> listSaf(location)
            is Location.Remote -> remote.list(location.profileId, location.path)
        }
        return sortEntries(
            entries.filter { includeHidden || !it.isHidden },
            sort,
        )
    }

    fun listUnfiltered(location: Location): List<FileEntry> = when (location) {
        is Location.Local -> listLocal(location.path)
        is Location.Root -> RootShell.list(location.path)
        is Location.Saf -> listSaf(location)
        is Location.Remote -> remote.list(location.profileId, location.path)
    }

    private fun listLocal(path: String): List<FileEntry> {
        val directory = File(path)
        if (!directory.isDirectory || !directory.canRead()) return emptyList()
        return directory.listFiles()?.map { file -> entryFor(file) } ?: emptyList()
    }

    private fun listSaf(location: Location.Saf): List<FileEntry> {
        val directory = resolveSaf(location) ?: return emptyList()
        if (!directory.isDirectory) return emptyList()
        return directory.listFiles().map { document ->
            val name = document.name ?: "(unnamed)"
            val relative = childPath(location.relativePath, name)
            val isDirectory = document.isDirectory
            FileEntry(
                name = name,
                location = Location.Saf(location.treeUri, location.name, relative),
                isDirectory = isDirectory,
                size = if (isDirectory) 0L else document.length(),
                lastModified = document.lastModified(),
                isHidden = name.startsWith("."),
                isReadable = document.canRead(),
                isWritable = document.canWrite(),
                kind = kindFor(name, isDirectory),
                documentUri = document.uri.toString(),
            )
        }
    }

    fun entryFor(file: File): FileEntry {
        val isDirectory = file.isDirectory
        return FileEntry(
            name = file.name,
            location = Location.Local(file.absolutePath),
            isDirectory = isDirectory,
            size = if (isDirectory) 0L else file.length(),
            lastModified = file.lastModified(),
            isHidden = file.name.startsWith("."),
            isReadable = file.canRead(),
            isWritable = file.canWrite(),
            kind = kindFor(file.name, isDirectory),
        )
    }

    fun locationForFile(file: File): Location = Location.Local(file.absolutePath)

    fun exists(location: Location): Boolean = when (location) {
        is Location.Local -> File(location.path).exists()
        is Location.Root -> RootShell.run("test -e ${quote(location.path)}").ok
        is Location.Saf -> resolveSaf(location)?.exists() == true
        is Location.Remote -> remote.exists(location)
    }

    fun isDirectory(location: Location): Boolean = when (location) {
        is Location.Local -> File(location.path).isDirectory
        is Location.Root -> RootShell.run("test -d ${quote(location.path)}").ok
        is Location.Saf -> resolveSaf(location)?.isDirectory == true
        is Location.Remote -> remote.isDirectory(location)
    }

    fun parent(location: Location): Location? = when (location) {
        is Location.Local -> {
            val file = File(location.path)
            file.parentFile?.let { Location.Local(it.absolutePath) }
        }

        is Location.Root -> {
            if (location.path == "/") null else Location.Root(parentPath(location.path))
        }

        is Location.Saf -> {
            if (location.relativePath.isBlank()) null
            else Location.Saf(
                location.treeUri,
                location.name,
                parentPath(location.relativePath).let { if (it == "/") "" else it },
            )
        }

        is Location.Remote -> remoteParentPath(location.path)?.let {
            Location.Remote(location.profileId, it)
        }
    }

    fun childLocation(entry: FileEntry): Location = entry.location

    fun quickName(location: Location): String = when (location) {
        is Location.Local -> File(location.path).name.ifBlank { "Storage" }
        is Location.Root -> location.path.substringAfterLast('/').ifBlank { "Root" }
        is Location.Saf -> location.label
        is Location.Remote -> remoteName(location.path)
    }

    // ------------------------------------------------------------- input/output

    fun openInput(entry: FileEntry): InputStream? = when (val location = entry.location) {
        is Location.Local -> runCatching { FileInputStream(File(location.path)) }.getOrNull()
        is Location.Saf -> entry.documentUri?.let {
            runCatching { context.contentResolver.openInputStream(Uri.parse(it)) }.getOrNull()
        }

        is Location.Root -> {
            val temp = File(context.cacheDir, "root-${System.nanoTime()}-${entry.name}")
            if (RootShell.copyToLocal(location.path, temp)) {
                temp.deleteOnExit()
                runCatching { FileInputStream(temp) }.getOrNull()
            } else {
                temp.delete()
                null
            }
        }

        is Location.Remote -> remote.openInput(entry)
    }

    fun openOutput(location: Location.Local): OutputStream? =
        runCatching { FileOutputStream(File(location.path)) }.getOrNull()

    fun openOutput(entry: FileEntry): OutputStream? = when (val location = entry.location) {
        is Location.Local -> runCatching { FileOutputStream(File(location.path)) }.getOrNull()
        is Location.Saf -> entry.documentUri?.let {
            runCatching { context.contentResolver.openOutputStream(Uri.parse(it)) }.getOrNull()
        }

        is Location.Root -> null
        is Location.Remote -> null
    }

    fun readText(entry: FileEntry, maxBytes: Int = 2_000_000): String? {
        val bytes = runCatching {
            openInput(entry)?.use { input ->
                val buffer = ByteArray(maxBytes)
                var total = 0
                while (total < maxBytes) {
                    val read = input.read(buffer, total, maxBytes - total)
                    if (read <= 0) break
                    total += read
                }
                buffer.copyOf(total)
            }
        }.getOrNull() ?: return null
        val text = runCatching { bytes.toString(Charsets.UTF_8) }.getOrNull() ?: return null
        return text.replace("\u0000", "")
    }

    fun saveText(entry: FileEntry, text: String): Boolean = when (val location = entry.location) {
        is Location.Local -> runCatching {
            val file = File(location.path)
            file.parentFile?.mkdirs()
            file.writeText(text)
            true
        }.getOrDefault(false)

        is Location.Saf -> runCatching {
            val output = openOutput(entry) ?: return@runCatching false
            output.use { it.write(text.toByteArray()) }
            true
        }.getOrDefault(false)

        is Location.Root -> runCatching {
            val temp = File(context.cacheDir, "save-${System.nanoTime()}-${entry.name}")
            temp.writeText(text)
            try {
                RootShell.copyFromLocal(temp, location.path)
            } finally {
                temp.delete()
            }
        }.getOrDefault(false)

        is Location.Remote -> remote.writeText(entry, text)
    }

    // ---------------------------------------------------------------- mutations

    fun createFile(
        parent: Location,
        name: String,
        mime: String = "application/octet-stream",
    ): FileEntry? {
        if (!isValidEntryName(name)) return null
        return when (parent) {
        is Location.Local -> {
            val file = File(childPath(parent.path, name))
            runCatching { file.createNewFile() }.getOrDefault(false)
            if (file.exists()) entryFor(file) else null
        }

        is Location.Root -> {
            val path = childPath(parent.path, name)
            if (RootShell.run("touch ${quote(path)}").ok) {
                FileEntry(
                    name = name,
                    location = Location.Root(path),
                    isDirectory = false,
                    kind = kindFor(name, false),
                )
            } else {
                null
            }
        }

        is Location.Saf -> {
            val directory = resolveSaf(parent) ?: return null
            val created = runCatching { directory.createFile(mime, name) }.getOrNull() ?: return null
            val relative = childPath(parent.relativePath, created.name ?: name)
            FileEntry(
                name = created.name ?: name,
                location = Location.Saf(parent.treeUri, parent.name, relative),
                isDirectory = false,
                size = 0L,
                lastModified = System.currentTimeMillis(),
                kind = kindFor(name, false),
                documentUri = created.uri.toString(),
            )
        }

        is Location.Remote -> remote.createFile(parent, name)
        }
    }

    fun createDirectory(parent: Location, name: String): FileEntry? {
        if (!isValidEntryName(name)) return null
        return when (parent) {
        is Location.Local -> {
            val file = File(childPath(parent.path, name))
            if (file.mkdirs() || file.isDirectory) entryFor(file) else null
        }

        is Location.Root -> {
            val path = childPath(parent.path, name)
            if (RootShell.mkdir(path)) {
                FileEntry(
                    name = name,
                    location = Location.Root(path),
                    isDirectory = true,
                    kind = EntryKind.FOLDER,
                )
            } else {
                null
            }
        }

        is Location.Saf -> {
            val directory = resolveSaf(parent) ?: return null
            val created = runCatching { directory.createDirectory(name) }.getOrNull() ?: return null
            val relative = childPath(parent.relativePath, created.name ?: name)
            FileEntry(
                name = created.name ?: name,
                location = Location.Saf(parent.treeUri, parent.name, relative),
                isDirectory = true,
                lastModified = System.currentTimeMillis(),
                kind = EntryKind.FOLDER,
                documentUri = created.uri.toString(),
            )
        }

        is Location.Remote -> remote.createDirectory(parent, name)
        }
    }

    fun delete(entry: FileEntry): Boolean = when (val location = entry.location) {
        is Location.Local -> deleteLocal(File(location.path))
        is Location.Root -> RootShell.delete(location.path)
        is Location.Saf -> entry.documentUri?.let {
            runCatching { DocumentFile.fromSingleUri(context, Uri.parse(it))?.delete() }
                .getOrDefault(false)
        } ?: false

        is Location.Remote -> remote.delete(entry)
    }

    private fun deleteLocal(file: File): Boolean {
        // File.isDirectory follows symlinks; only recurse into real directories
        // so deleting a link never removes its target (possibly outside storage).
        var childrenOk = true
        if (file.isDirectory && !Files.isSymbolicLink(file.toPath())) {
            file.listFiles()?.forEach { child ->
                if (!deleteLocal(child)) childrenOk = false
            }
        }
        return childrenOk && runCatching { file.delete() }.getOrDefault(false)
    }

    fun rename(entry: FileEntry, newName: String): Boolean {
        if (!isValidEntryName(newName)) return false
        return when (val location = entry.location) {
            is Location.Local -> {
                val source = File(location.path)
                val destination = File(source.parentFile, newName)
                source.renameTo(destination)
            }

            is Location.Root -> RootShell.rename(
                location.path,
                childPath(parentPath(location.path), newName),
            )

            is Location.Saf -> entry.documentUri?.let {
                runCatching {
                    DocumentFile.fromSingleUri(context, Uri.parse(it))?.renameTo(newName)
                }.getOrDefault(false)
            } ?: false

            is Location.Remote -> remote.rename(entry, newName)
        }
    }

    fun upload(entry: FileEntry, input: InputStream): Boolean = remote.upload(entry, input)

    fun disconnectRemote(profileId: String) = remote.disconnect(profileId)

    fun forgetHostKeys() = remote.forgetHostKeys()

    fun renameToPath(entry: FileEntry, destination: Location): Boolean = when {
        entry.location is Location.Local && destination is Location.Local -> {
            val target = File(destination.path)
            target.parentFile?.mkdirs()
            File((entry.location as Location.Local).path).renameTo(target)
        }

        else -> false
    }

    fun writeText(location: Location.Local, text: String): Boolean =
        runCatching {
            val file = File(location.path)
            file.parentFile?.mkdirs()
            file.writeText(text)
            true
        }.getOrDefault(false)

    // -------------------------------------------------------------------- SAF

    fun resolveSaf(location: Location.Saf): DocumentFile? {
        val tree = runCatching {
            DocumentFile.fromTreeUri(context, Uri.parse(location.treeUri))
        }.getOrNull() ?: return null
        if (location.relativePath.isBlank()) return tree
        var current = tree
        for (segment in location.relativePath.trim('/').split('/')) {
            if (segment.isBlank()) continue
            current = current.findFile(segment) ?: return null
        }
        return current
    }

    fun safDocument(entry: FileEntry): DocumentFile? =
        entry.documentUri?.let { runCatching {
            DocumentFile.fromSingleUri(context, Uri.parse(it))
        }.getOrNull() }

    // ------------------------------------------------------------------ helpers

    fun mimeType(name: String): String {
        val extension = name.substringAfterLast('.', "").lowercase()
        return MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
            ?: when (kindFor(name, false)) {
                EntryKind.TEXT -> "text/plain"
                EntryKind.ARCHIVE -> "application/octet-stream"
                EntryKind.APK -> "application/vnd.android.package-archive"
                else -> "application/octet-stream"
            }
    }

    fun isStoragePermissionGranted(): Boolean {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            return Environment.isExternalStorageManager()
        }
        return context.checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) ==
            android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    private fun quote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
}
