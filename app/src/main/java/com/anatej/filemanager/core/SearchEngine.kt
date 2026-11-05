package com.anatej.filemanager.core

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.util.ArrayDeque

/**
 * Recursive filename search, with an optional text-content pass for readable
 * text files under 2 MB. Results are capped so a search on a full device cannot
 * exhaust memory.
 */
object SearchEngine {

    suspend fun search(
        root: File,
        query: String,
        searchContent: Boolean = false,
        maxResults: Int = 500,
        onProgress: (String) -> Unit = {},
    ): List<FileEntry> {
        val needle = query.trim()
        if (needle.isEmpty()) return emptyList()
        val results = mutableListOf<FileEntry>()
        val stack = ArrayDeque<File>()
        stack.add(root)
        var visited = 0

        while (stack.isNotEmpty() && results.size < maxResults) {
            currentCoroutineContext().ensureActive()
            val directory = stack.removeLast()
            val children = directory.listFiles() ?: continue
            for (child in children) {
                currentCoroutineContext().ensureActive()
                if (results.size >= maxResults) break
                visited++
                if (visited % 200 == 0) onProgress(child.absolutePath)
                val nameMatches = child.name.contains(needle, ignoreCase = true)
                var contentMatches = false
                if (!nameMatches && searchContent && child.isFile &&
                    child.length() in 1..2_000_000 && isTextLike(child.name)
                ) {
                    contentMatches = runCatching {
                        child.bufferedReader().use { reader ->
                            val buffer = CharArray(64 * 1024)
                            val read = reader.read(buffer)
                            read > 0 && String(buffer, 0, read).contains(needle, ignoreCase = true)
                        }
                    }.getOrDefault(false)
                }
                if (nameMatches || contentMatches) {
                    results += FileEntry(
                        name = child.name,
                        location = Location.Local(child.absolutePath),
                        isDirectory = child.isDirectory,
                        size = if (child.isDirectory) 0L else child.length(),
                        lastModified = child.lastModified(),
                        isHidden = child.name.startsWith("."),
                        isReadable = child.canRead(),
                        isWritable = child.canWrite(),
                        kind = kindFor(child.name, child.isDirectory),
                    )
                }
                if (child.isDirectory && !child.name.startsWith(".thumbnails")) {
                    stack.add(child)
                }
            }
        }
        onProgress("")
        return results.sortedWith(
            compareByDescending<FileEntry> { it.isDirectory }
                .thenBy { it.name.lowercase() },
        )
    }

    private fun isTextLike(name: String): Boolean =
        name.substringAfterLast('.', "").lowercase() in TEXT_EXTENSIONS
}
