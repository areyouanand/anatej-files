package com.anatej.filemanager.core

import android.content.Context
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.FileOutputStream

data class OperationResult(
    val succeeded: Int,
    val failed: List<String>,
    val cancelled: Boolean = false,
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
    ): OperationResult = transfer(entries, destination, move = false, onProgress)

    suspend fun move(
        entries: List<FileEntry>,
        destination: Location,
        onProgress: (OperationProgress) -> Unit = {},
    ): OperationResult = transfer(entries, destination, move = true, onProgress)

    private suspend fun transfer(
        entries: List<FileEntry>,
        destination: Location,
        move: Boolean,
        onProgress: (OperationProgress) -> Unit,
    ): OperationResult {
        var completed = 0
        val failures = mutableListOf<String>()
        val total = entries.size
        for (entry in entries) {
            currentCoroutineContext().ensureActive()
            onProgress(OperationProgress(completed, total, entry.name))
            val result = runCatching {
                val targetName = uniqueName(destination, entry.name)
                if (move) moveOne(entry, destination, targetName)
                else copyOne(entry, destination, targetName)
            }
            if (result.isSuccess) {
                completed++
            } else {
                failures += "${entry.name}: ${result.exceptionOrNull()?.message ?: "failed"}"
            }
        }
        onProgress(OperationProgress(completed, total, ""))
        return OperationResult(completed, failures)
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
        val copied = copyOne(source, destination, targetName)
        if (copied) {
            repo.delete(source)
        }
        return copied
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
        val names = repo.listUnfiltered(destination).map { it.name }.toSet()
        if (desired !in names) return desired
        val dot = desired.lastIndexOf('.')
        val stem = if (dot > 0) desired.substring(0, dot) else desired
        val extension = if (dot > 0) desired.substring(dot) else ""
        var index = 1
        while (true) {
            val candidate = "$stem ($index)$extension"
            if (candidate !in names) return candidate
            index++
        }
    }

    private companion object {
        const val BUFFER_SIZE = 128 * 1024
    }
}
