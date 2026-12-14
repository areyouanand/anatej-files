package com.anatej.filemanager.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.security.MessageDigest
import java.nio.file.Files
import java.util.ArrayDeque

/**
 * Pure local-filesystem cleanup engines. These helpers do not depend on Android
 * [android.content.Context] so they can be unit tested on the JVM and invoked
 * from background dispatchers. All returned [FileEntry] values use
 * [Location.Local] and [kindFor]; symbolic links are never followed, and
 * coroutine cancellation is checked during traversal and hashing.
 */

/** A set of two or more files with the same byte size and SHA-256 content hash. */
data class DuplicateGroup(
    val size: Long,
    val hash: String,
    val files: List<FileEntry>,
)

/**
 * Finds duplicate files under [root] by grouping on file size first and then
 * confirming matches with a SHA-256 hash. Files smaller than [minSizeBytes]
 * are ignored, hidden files/folders are skipped unless [includeHidden] is set,
 * and at most [maxFiles] files are inspected. Unreadable files are skipped.
 */
object DuplicateDetector {

    suspend fun find(
        root: File,
        minSizeBytes: Long = 1,
        includeHidden: Boolean = false,
        maxFiles: Int = 20000,
    ): List<DuplicateGroup> {
        if (maxFiles <= 0 || !root.isDirectory || isSymbolicLink(root)) return emptyList()

        val candidates = mutableListOf<File>()
        val stack = ArrayDeque<File>()
        stack.add(root)

        while (stack.isNotEmpty() && candidates.size < maxFiles) {
            currentCoroutineContext().ensureActive()
            val directory = stack.removeLast()
            val children = runCatching { directory.listFiles() }.getOrNull() ?: continue
            for (child in children) {
                currentCoroutineContext().ensureActive()
                if (candidates.size >= maxFiles) break
                if (isSymbolicLink(child)) continue
                if (!includeHidden && child.name.startsWith(".")) continue
                if (child.isDirectory) {
                    stack.add(child)
                } else if (child.isFile) {
                    val size = runCatching { child.length() }.getOrDefault(-1L)
                    if (size >= 0L && size >= minSizeBytes) candidates += child
                }
            }
        }

        val sizeGroups = candidates.groupBy { it.length() }.filter { it.value.size > 1 }
        if (sizeGroups.isEmpty()) return emptyList()

        val results = mutableListOf<DuplicateGroup>()
        for ((size, sameSize) in sizeGroups) {
            currentCoroutineContext().ensureActive()
            val byHash = mutableMapOf<String, MutableList<File>>()
            for (file in sameSize) {
                currentCoroutineContext().ensureActive()
                val hash = sha256(file) ?: continue
                byHash.getOrPut(hash) { mutableListOf() }.add(file)
            }
            for ((hash, files) in byHash) {
                if (files.size < 2) continue
                val entries = files
                    .sortedBy { it.absolutePath }
                    .map { localEntry(it, isDirectory = false, size = size) }
                results += DuplicateGroup(size = size, hash = hash, files = entries)
            }
        }
        return results.sortedWith(
            compareByDescending<DuplicateGroup> { it.size }.thenBy { it.hash },
        )
    }

    private suspend fun sha256(file: File): String? {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        return try {
            file.inputStream().use { input ->
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = input.read(buffer)
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                }
            }
            val bytes = digest.digest()
            buildString(bytes.size * 2) {
                for (byte in bytes) {
                    val value = byte.toInt() and 0xFF
                    append(HEX[value ushr 4])
                    append(HEX[value and 0x0F])
                }
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }
    }

    private const val HEX = "0123456789abcdef"
}

/**
 * Finds empty directories under [root], recursively. The root itself is never
 * returned. A directory is considered empty only when it has no entries at
 * all; hidden directories are skipped unless [includeHidden] is set. At most
 * [maxFolders] directories are inspected and symbolic links are skipped.
 */
object EmptyFolderFinder {

    suspend fun find(
        root: File,
        includeHidden: Boolean = false,
        maxFolders: Int = 5000,
    ): List<FileEntry> {
        if (maxFolders <= 0 || !root.isDirectory || isSymbolicLink(root)) return emptyList()

        val results = mutableListOf<FileEntry>()
        val stack = ArrayDeque<File>()
        stack.add(root)
        var examined = 0

        while (stack.isNotEmpty() && examined < maxFolders) {
            currentCoroutineContext().ensureActive()
            val directory = stack.removeLast()
            examined++
            val children = runCatching { directory.listFiles() }.getOrNull() ?: continue
            if (children.isEmpty()) {
                if (examined > 1) results += localEntry(directory, isDirectory = true)
                continue
            }
            for (child in children) {
                currentCoroutineContext().ensureActive()
                if (!child.isDirectory || isSymbolicLink(child)) continue
                if (!includeHidden && child.name.startsWith(".")) continue
                if (examined < maxFolders) stack.add(child)
            }
        }
        return results.sortedBy { it.location.key }
    }
}

/**
 * Finds files of at least [minBytes] under [root], largest first, capped at
 * [limit] results. Traversal stops after [maxFiles] files are inspected.
 */
object LargeFileFinder {

    suspend fun largeFiles(
        root: File,
        minBytes: Long,
        limit: Int = 200,
        includeHidden: Boolean = false,
        maxFiles: Int = 20000,
    ): List<FileEntry> {
        if (limit <= 0 || maxFiles <= 0 || !root.isDirectory || isSymbolicLink(root)) {
            return emptyList()
        }

        val found = mutableListOf<FileEntry>()
        val stack = ArrayDeque<File>()
        stack.add(root)
        var scanned = 0

        while (stack.isNotEmpty() && scanned < maxFiles) {
            currentCoroutineContext().ensureActive()
            val directory = stack.removeLast()
            val children = runCatching { directory.listFiles() }.getOrNull() ?: continue
            for (child in children) {
                currentCoroutineContext().ensureActive()
                if (isSymbolicLink(child)) continue
                if (!includeHidden && child.name.startsWith(".")) continue
                if (child.isDirectory) {
                    stack.add(child)
                } else if (child.isFile) {
                    if (scanned >= maxFiles) break
                    scanned++
                    val size = runCatching { child.length() }.getOrDefault(-1L)
                    if (size >= minBytes) found += localEntry(child, isDirectory = false, size = size)
                }
            }
        }
        return found
            .sortedWith(compareByDescending<FileEntry> { it.size }.thenBy { it.location.key })
            .take(limit)
    }
}

/**
 * Pure filter for old files: keeps non-directory entries whose last-modified
 * timestamp is strictly older than [olderThanMillis] relative to [now], oldest
 * first. Pass a fixed [now] in tests. Unreadable placeholder entries and
 * directories are excluded unless [includeDirectories] is set.
 */
object OldFileFinder {

    fun oldFiles(
        entries: List<FileEntry>,
        olderThanMillis: Long,
        now: Long = System.currentTimeMillis(),
        includeDirectories: Boolean = false,
    ): List<FileEntry> {
        if (olderThanMillis < 0L) return emptyList()
        val cutoff = now - olderThanMillis
        return entries
            .filter { (includeDirectories || !it.isDirectory) && it.lastModified < cutoff }
            .sortedBy { it.lastModified }
    }
}

private fun isSymbolicLink(file: File): Boolean =
    runCatching { Files.isSymbolicLink(file.toPath()) }.getOrDefault(false)

private fun localEntry(
    file: File,
    isDirectory: Boolean = file.isDirectory,
    size: Long = if (isDirectory) 0L else file.length(),
): FileEntry = FileEntry(
    name = file.name,
    location = Location.Local(file.absolutePath),
    isDirectory = isDirectory,
    size = size,
    lastModified = runCatching { file.lastModified() }.getOrDefault(0L),
    isHidden = file.name.startsWith("."),
    isReadable = runCatching { file.canRead() }.getOrDefault(false),
    isWritable = runCatching { file.canWrite() }.getOrDefault(false),
    kind = kindFor(file.name, isDirectory),
)
