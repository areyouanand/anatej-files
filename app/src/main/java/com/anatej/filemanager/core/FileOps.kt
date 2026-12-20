package com.anatej.filemanager.core

import android.content.Context
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.FileOutputStream
import java.io.FilterInputStream
import java.io.InputStream
import java.util.Locale

data class OperationResult(
    val succeeded: Int,
    val failed: List<String>,
    val cancelled: Boolean = false,
    val skipped: Int = 0,
    val movedPaths: List<Pair<File, File>> = emptyList(),
    val trashed: List<TrashItem> = emptyList(),
) {
    val ok: Boolean get() = failed.isEmpty() && !cancelled
}

data class OperationProgress(
    val current: Int,
    val total: Int,
    val name: String,
    val bytesCopied: Long = 0L,
    val bytesTotal: Long = 0L,
    val fileBytesCopied: Long = 0L,
    val fileBytesTotal: Long = 0L,
) {
    val fraction: Float
        get() = if (total <= 0) 0f else (current.toFloat() / total).coerceIn(0f, 1f)

    val byteFraction: Float?
        get() = if (bytesTotal <= 0L) null else (bytesCopied.toFloat() / bytesTotal).coerceIn(0f, 1f)

    val fileByteFraction: Float?
        get() = if (fileBytesTotal <= 0L) null else (fileBytesCopied.toFloat() / fileBytesTotal).coerceIn(0f, 1f)
}

internal fun resolveMergeChildName(
    existingName: String?,
    existingIsDirectory: Boolean,
    child: FileEntry,
    uniqueName: (String) -> String,
): String = when {
    existingName == null -> child.name
    child.isDirectory && existingIsDirectory -> child.name
    else -> uniqueName(child.name)
}

/** Backend-agnostic copy/move engine with byte-level streaming progress. */
class FileOps(
    private val context: Context,
    private val repo: FileRepository,
) {

    suspend fun copy(
        entries: List<FileEntry>,
        destination: Location,
        onProgress: (OperationProgress) -> Unit = {},
        onConflict: suspend (FileEntry, Location) -> ConflictPolicy = { _, _ -> ConflictPolicy.KEEP_BOTH },
    ): OperationResult = transfer(entries, destination, move = false, onProgress, onConflict)

    suspend fun move(
        entries: List<FileEntry>,
        destination: Location,
        onProgress: (OperationProgress) -> Unit = {},
        onConflict: suspend (FileEntry, Location) -> ConflictPolicy = { _, _ -> ConflictPolicy.KEEP_BOTH },
    ): OperationResult = transfer(entries, destination, move = true, onProgress, onConflict)

    private suspend fun transfer(
        entries: List<FileEntry>,
        destination: Location,
        move: Boolean,
        onProgress: (OperationProgress) -> Unit,
        onConflict: suspend (FileEntry, Location) -> ConflictPolicy,
    ): OperationResult {
        val movedPaths = mutableListOf<Pair<File, File>>()
        var completed = 0
        var skipped = 0
        var bytesCopied = 0L
        val failures = mutableListOf<String>()
        val total = entries.size
        // Directory sizes are not known without a second recursive scan. The
        // current-file byte bar remains exact even when this overall total is 0.
        val bytesTotal = entries.filterNot { it.isDirectory }.sumOf { it.size.coerceAtLeast(0L) }

        for (entry in entries) {
            currentCoroutineContext().ensureActive()
            onProgress(OperationProgress(completed + skipped, total, entry.name, bytesCopied, bytesTotal))
            var skipEntry = false
            val result = runCatching {
                if (entry.isDirectory && entry.location is Location.Local && destination is Location.Local) {
                    val source = File(entry.location.path).canonicalFile.toPath()
                    require(!File(destination.path).canonicalFile.toPath().startsWith(source)) { "Cannot copy a folder into itself" }
                }
                val target = when (val location = destination) {
                    is Location.Local -> Location.Local(childPath(location.path, entry.name))
                    is Location.Root -> Location.Root(childPath(location.path, entry.name))
                    is Location.Saf -> location.copy(relativePath = childPath(location.relativePath, entry.name))
                    is Location.Remote -> location.copy(path = remoteChildPath(location.path, entry.name))
                }
                val exists = repo.exists(target)
                if (exists && target.key == entry.location.key) error("Source and destination are the same")
                val policy = if (exists) onConflict(entry, destination) else ConflictPolicy.KEEP_BOTH
                if (policy == ConflictPolicy.SKIP) {
                    skipEntry = true
                    skipped++
                    onProgress(OperationProgress(completed + skipped, total, entry.name, bytesCopied, bytesTotal))
                    return@runCatching
                }
                val existing = if (exists) repo.listUnfiltered(destination).firstOrNull {
                    it.name.equals(entry.name, ignoreCase = true) && it.location.key != entry.location.key
                } else null
                if (policy == ConflictPolicy.REPLACE && exists) {
                    if (existing == null || !repo.delete(existing)) error("Could not replace " + entry.name)
                }
                if (policy == ConflictPolicy.MERGE) {
                    if (!entry.isDirectory || existing?.isDirectory != true) {
                        error("Merge is only available for two folders")
                    }
                }
                val targetName = if (exists && policy == ConflictPolicy.KEEP_BOTH) {
                    uniqueName(destination, entry.name)
                } else entry.name
                val onBytes: (Long, Long, Long) -> Unit = { delta, fileDone, fileTotal ->
                    bytesCopied += delta
                    onProgress(
                        OperationProgress(
                            current = completed + skipped,
                            total = total,
                            name = entry.name,
                            bytesCopied = bytesCopied,
                            bytesTotal = bytesTotal,
                            fileBytesCopied = fileDone,
                            fileBytesTotal = fileTotal,
                        ),
                    )
                }
                if (move) {
                    check(moveOne(entry, destination, targetName, onBytes, allowRename = policy != ConflictPolicy.MERGE))
                    if (policy == ConflictPolicy.KEEP_BOTH && entry.location is Location.Local && destination is Location.Local) {
                        movedPaths += File(entry.location.path) to File(destination.path, targetName)
                    }
                } else check(copyOne(entry, destination, targetName, onBytes))
            }
            currentCoroutineContext().ensureActive()
            if (skipEntry) continue
            if (result.isSuccess) completed++ else failures += entry.name + ": " + (result.exceptionOrNull()?.message ?: "failed")
        }
        onProgress(OperationProgress(completed + skipped, total, "", bytesCopied, bytesTotal))
        return OperationResult(completed, failures, skipped = skipped, movedPaths = movedPaths)
    }

    suspend fun copyOne(
        source: FileEntry,
        destination: Location,
        targetName: String,
        onBytes: ((Long, Long, Long) -> Unit)? = null,
    ): Boolean {
        if (source.isDirectory) {
            val created = createDirectory(destination, targetName)
                ?: throw IllegalStateException("Could not create folder " + targetName)
            val children = repo.listUnfiltered(source.location)
            for (child in children) {
                currentCoroutineContext().ensureActive()
                val existing = repo.listUnfiltered(created.location).firstOrNull { it.name == child.name }
                val childName = resolveMergeChildName(existing?.name, existing?.isDirectory == true, child) {
                    uniqueName(created.location, it)
                }
                copyOne(child, created.location, childName, onBytes)
            }
            return true
        }

        val raw = repo.openInput(source) ?: throw IllegalStateException("Could not read " + source.name)
        val fileTotal = source.size.coerceAtLeast(0L)
        var fileDone = 0L
        val input = object : FilterInputStream(raw) {
            private fun report(count: Int) {
                if (count <= 0) return
                fileDone += count
                onBytes?.invoke(count.toLong(), fileDone, fileTotal)
            }

            override fun read(): Int = super.read().also { if (it >= 0) report(1) }
            override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                super.read(buffer, offset, length).also(::report)
        }

        try {
            if (destination is Location.Local) {
                val target = File(childPath(destination.path, targetName))
                target.parentFile?.mkdirs()
                FileOutputStream(target).use { output -> input.copyTo(output, BUFFER_SIZE) }
                if (source.lastModified > 0) target.setLastModified(source.lastModified)
                return true
            }

            if (destination is Location.Root) {
                val temp = File(context.cacheDir, "copy-" + System.nanoTime() + "-" + source.name)
                try {
                    temp.outputStream().use { output -> input.copyTo(output, BUFFER_SIZE) }
                    if (!RootShell.copyFromLocal(temp, childPath(destination.path, targetName))) {
                        throw IllegalStateException("Root copy failed")
                    }
                    return true
                } finally {
                    temp.delete()
                }
            }

            if (destination is Location.Saf) {
                val created = repo.createFile(destination, targetName, repo.mimeType(targetName))
                    ?: throw IllegalStateException("Could not create " + targetName)
                val output = repo.openOutput(created) ?: throw IllegalStateException("Could not write " + targetName)
                output.use { input.copyTo(it, BUFFER_SIZE) }
                return true
            }

            if (destination is Location.Remote) {
                val created = repo.createFile(destination, targetName, repo.mimeType(targetName))
                    ?: throw IllegalStateException("Could not create " + targetName)
                if (!repo.upload(created, input)) throw IllegalStateException("Could not upload " + targetName)
                return true
            }
        } finally {
            bestEffort { input.close() }
        }
        return false
    }

    private suspend fun moveOne(
        source: FileEntry,
        destination: Location,
        targetName: String,
        onBytes: ((Long, Long, Long) -> Unit)?,
        allowRename: Boolean,
    ): Boolean {
        if (!allowRename) {
            if (!copyOne(source, destination, targetName, onBytes)) return false
            if (!repo.delete(source)) throw IllegalStateException("Copied but could not remove the original " + source.name)
            return true
        }
        when {
            source.location is Location.Local && destination is Location.Local -> {
                val from = File(source.location.path)
                val to = File(childPath(destination.path, targetName))
                to.parentFile?.mkdirs()
                if (from.renameTo(to)) return true
            }
            source.location is Location.Root && destination is Location.Root -> {
                if (RootShell.rename(source.location.path, childPath(destination.path, targetName))) return true
            }
            source.location is Location.Saf && destination is Location.Saf && sameSafParent(source.location, destination) -> {
                if (repo.rename(source, targetName)) return true
            }
            source.location is Location.Remote && destination is Location.Remote && sameRemoteParent(source.location, destination) -> {
                if (repo.rename(source, targetName)) return true
            }
        }
        if (!copyOne(source, destination, targetName, onBytes)) return false
        if (!repo.delete(source)) throw IllegalStateException("Copied but could not remove the original " + source.name)
        return true
    }

    private fun sameSafParent(source: Location, destination: Location): Boolean {
        source as Location.Saf
        destination as Location.Saf
        return source.treeUri == destination.treeUri && parentPath(source.relativePath) == destination.relativePath.ifBlank { "" }
    }

    private fun sameRemoteParent(source: Location, destination: Location): Boolean {
        source as Location.Remote
        destination as Location.Remote
        return source.profileId == destination.profileId && remoteParentPath(source.path) == normalizeRemotePath(destination.path)
    }

    private fun createDirectory(destination: Location, name: String): FileEntry? {
        val existing = repo.listUnfiltered(destination).firstOrNull { it.name == name && it.isDirectory }
        if (existing != null) return existing
        return repo.createDirectory(destination, name)
    }

    fun uniqueName(destination: Location, desired: String): String {
        val names = repo.listUnfiltered(destination).map { it.name.lowercase(Locale.ROOT) }.toSet()
        if (desired.lowercase(Locale.ROOT) !in names) return desired
        val dot = desired.lastIndexOf('.')
        val stem = if (dot > 0) desired.substring(0, dot) else desired
        val extension = if (dot > 0) desired.substring(dot) else ""
        var index = 1
        while (true) {
            val candidate = stem + " (" + index + ")" + extension
            if (candidate.lowercase(Locale.ROOT) !in names) return candidate
            index++
        }
    }

    private companion object {
        const val BUFFER_SIZE = 128 * 1024
    }
}
