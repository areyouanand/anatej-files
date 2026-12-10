package com.anatej.filemanager.core

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.util.ArrayDeque
import java.util.Locale
import java.nio.file.Files

data class SearchMatch(
    val entry: FileEntry,
    val snippet: String? = null,
)

/**
 * Recursive filename search with an optional text-content pass for readable
 * text files under 2 MB. Results are capped, symlinks are not followed, and
 * cancellation is checked throughout the traversal.
 */
object SearchEngine {

    suspend fun search(
        root: File,
        query: String,
        searchContent: Boolean = false,
        filters: SearchFilters = SearchFilters(),
        maxResults: Int = 500,
        onProgress: (String) -> Unit = {},
    ): List<SearchMatch> {
        val needle = query.trim()
        if (needle.isEmpty()) return emptyList()
        val results = mutableListOf<SearchMatch>()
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
                if (runCatching { Files.isSymbolicLink(child.toPath()) }.getOrDefault(false)) continue
                visited++
                if (visited % 200 == 0) onProgress(child.absolutePath)
                val entry = FileEntry(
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
                val nameMatches = child.name.contains(needle, ignoreCase = true)
                var snippet: String? = null
                if (!nameMatches && searchContent && child.isFile &&
                    child.length() in 1..2_000_000 && isTextLike(child.name)
                ) {
                    snippet = runCatching { contentSnippet(child, needle) }.getOrNull()
                }
                if ((nameMatches || snippet != null) && filters.matches(entry)) {
                    results += SearchMatch(entry, snippet)
                }
                if (child.isDirectory && child.name != ".thumbnails") stack.add(child)
            }
        }
        onProgress("")
        return results.sortedWith(
            compareByDescending<SearchMatch> { it.entry.name.startsWith(query.trim(), ignoreCase = true) }
                .thenByDescending { it.entry.isDirectory }
                .thenBy { it.entry.name.lowercase(Locale.ROOT) },
        )
    }

    private fun contentSnippet(file: File, needle: String): String? {
        val text = file.bufferedReader().use { reader ->
            val buffer = CharArray(64 * 1024)
            val read = reader.read(buffer)
            if (read <= 0) return null
            String(buffer, 0, read)
        }
        val index = text.indexOf(needle, ignoreCase = true)
        if (index < 0) return null
        val start = (index - 45).coerceAtLeast(0)
        val end = (index + needle.length + 75).coerceAtMost(text.length)
        return (if (start > 0) "…" else "") + text.substring(start, end).replace('\n', ' ') +
            (if (end < text.length) "…" else "")
    }

    private fun isTextLike(name: String): Boolean =
        name.substringAfterLast('.', "").lowercase(Locale.ROOT) in TEXT_EXTENSIONS
}
