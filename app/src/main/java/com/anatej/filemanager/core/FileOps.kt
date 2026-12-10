package com.anatej.filemanager.core

import android.content.Context
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

data class OperationResult(
    val succeeded: Int,
    val failed: List<String>,
    val cancelled: Boolean = false,
    val skipped: Int = 0,
) {
    val ok: Boolean get() = failed.isEmpty() && !cancelled
}

data class OperationProgress(
    val current: Int,
    val total: Int,
    val name: String,
) {
    val fraction: Float
        get() = if (total <= 0) 0f else (current.toFloat() / total).coerceIn(0f, 1f)
}

/**
 * Backend-agnostic copy/move engine. It streams bytes through whichever input
 * and output the source/destination families provide, so moving between local
 * storage, SAF clouds and root paths all follow one path.
 */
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
        var completed = 0
        var skipped = 0
        val failures = mutableListOf<String>()
        val total = entries.size
        for (entry in entries) {
            currentCoroutineContext().ensureActive()
            onProgress(OperationProgress(completed + skipped, total, entry.name))
            var skipEntry = false
            val result = runCatching {
                val target = when (val location = destination) {
                    is Location.Local -> Location.Local(childPath(location.path, entry.name))
                    is Location.Root -> Location.Root(childPath(location.path, entry.name))
                    is Location.Saf -> location.copy(relativePath = childPath(location.relativePath, entry.name))
                    is Location.Remote -> location.copy(path = remoteChildPath(location.path, entry.name))
                }
                val exists = repo.exists(target)
                if (exists && target.key == entry.location.key) {
                    error("Source and destination are the same")
                }
                val policy = if (exists) onConflict(entry, destination) else ConflictPolicy.KEEP_BOTH
                if (policy == ConflictPolicy.SKIP) {
                    skipEntry = true
                    skipped++
                    onProgress(OperationProgress(completed + skipped, total, entry.name))
                    return@runCatching
                }
                if (policy == ConflictPolicy.REPLACE && exists) {
                    val existing = repo.listUnfiltered(destination).firstOrNull {
                        it.name == entry.name && it.location.key != entry.location.key
                    }
                    if (existing == null || !repo.delete(existing)) {
                        error("Could not replace " + entry.name)
                    }
                }
                val targetName = if (exists && policy == ConflictPolicy.KEEP_BOTH) {
                    uniqueName(destination, entry.name)
                } else entry.name
                if (move) moveOne(entry, destination, targetName)
                else copyOne(entry, destination, targetName)
            }
            if (skipEntry) continue
            if (result.isSuccess) {
                completed++
            } else {
                failures += "${entry.name}: ${result.exceptionOrNull()?.message ?: "failed"}"
            }
        }
        onProgress(OperationProgress(completed + skipped, total, ""))
        return OperationResult(completed, failures, skipped = skipped)
    }

    suspend fun copyOne(source: FileEntry, destination: Location, targetName: String): Boolean {
        if (source.isDirectory) {
            val created = createDirectory(destination, targetName)
                ?: throw IllegalStateException("Could not create folder $targetName")
            val children = repo.listUnfiltered(source.location)
            for (child in children) {
                currentCoroutineContext().ensureActive()
                copyOne(child, created.location, child.name)
            }
            return true
        }

        val input = repo.openInput(source)
            ?: throw IllegalStateException("Could not read ${source.name}")

        try {
            if (destination is Location.Local) {
                val target = File(childPath(destination.path, targetName))
                target.parentFile?.mkdirs()
                FileOutputStream(target).use { output ->
                    input.copyTo(output, BUFFER_SIZE)
                }
                if (source.lastModified > 0) target.setLastModified(source.lastModified)
                return true
            }

            if (destination is Location.Root) {
                val temp = File(context.cacheDir, "copy-${System.nanoTime()}-${source.name}")
                try {
                    temp.outputStream().use { output -> input.copyTo(output, BUFFER_SIZE) }
                    val ok = RootShell.copyFromLocal(temp, childPath(destination.path, targetName))
                    if (!ok) throw IllegalStateException("Root copy failed")
                    return true
                } finally {
                    temp.delete()
                }
            }

            if (destination is Location.Saf) {
                val created = repo.createFile(destination, targetName, repo.mimeType(targetName))
                    ?: throw IllegalStateException("Could not create $targetName")
                val output = repo.openOutput(created)
                    ?: throw IllegalStateException("Could not write $targetName")
                output.use { input.copyTo(it, BUFFER_SIZE) }
                return true
            }

            if (destination is Location.Remote) {
                val created = repo.createFile(destination, targetName, repo.mimeType(targetName))
                    ?: throw IllegalStateException("Could not create $targetName")
                if (!repo.upload(created, input)) {
                    throw IllegalStateException("Could not upload $targetName")
                }
                return true
            }
        } finally {
            runCatching { input.close() }
        }
        return false
    }

    private suspend fun moveOne(source: FileEntry, destination: Location, targetName: String): Boolean {
        // A same-family rename is instant and preserves metadata.
        when {
            source.location is Location.Local && destination is Location.Local -> {
                val from = File((source.location as Location.Local).path)
                val to = File(childPath(destination.path, targetName))
                to.parentFile?.mkdirs()
                if (from.renameTo(to)) return true
            }

            source.location is Location.Root && destination is Location.Root -> {
                val from = (source.location as Location.Root).path
                val to = childPath(destination.path, targetName)
                if (RootShell.rename(from, to)) return true
            }

            source.location is Location.Saf && destination is Location.Saf &&
                sameSafParent(source.location, destination) -> {
                if (repo.rename(source, targetName)) return true
            }

            source.location is Location.Remote && destination is Location.Remote &&
                sameRemoteParent(source.location, destination) -> {
                if (repo.rename(source, targetName)) return true
            }
        }
        if (!copyOne(source, destination, targetName)) return false
        // Never report a successful move when the copy succeeded but the source
        // is still there; the caller must see the failure and both copies remain.
        if (!repo.delete(source)) {
            throw IllegalStateException("Copied but could not remove the original ${source.name}")
        }
        return true
    }

    private fun sameSafParent(source: Location, destination: Location): Boolean {
        source as Location.Saf
        destination as Location.Saf
        return source.treeUri == destination.treeUri &&
            parentPath(source.relativePath) == destination.relativePath.ifBlank { "" }
    }

    private fun sameRemoteParent(source: Location, destination: Location): Boolean {
        source as Location.Remote
        destination as Location.Remote
        return source.profileId == destination.profileId &&
            remoteParentPath(source.path) == normalizeRemotePath(destination.path)
    }

    private fun createDirectory(destination: Location, name: String): FileEntry? {
        val existing = repo.listUnfiltered(destination)
            .firstOrNull { it.name.equals(name, ignoreCase = false) && it.isDirectory }
        if (existing != null) return existing
        return repo.createDirectory(destination, name)
    }

    fun uniqueName(destination: Location, desired: String): String {
        // Compare case-insensitively: SD cards formatted FAT/exFAT cannot hold two
        // names that differ only by case, and a naive check would overwrite one.
        val names = repo.listUnfiltered(destination).map { it.name.lowercase(Locale.ROOT) }.toSet()
        if (desired.lowercase(Locale.ROOT) !in names) return desired
        val dot = desired.lastIndexOf('.')
        val stem = if (dot > 0) desired.substring(0, dot) else desired
        val extension = if (dot > 0) desired.substring(dot) else ""
        var index = 1
        while (true) {
            val candidate = "$stem ($index)$extension"
            if (candidate.lowercase(Locale.ROOT) !in names) return candidate
            index++
        }
    }

    private companion object {
        const val BUFFER_SIZE = 128 * 1024
    }
}
