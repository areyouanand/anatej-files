package com.anatej.filemanager.core

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.util.ArrayDeque
import java.util.Locale
import java.nio.file.Files
import java.nio.file.Path
import java.util.zip.GZIPInputStream
import java.util.zip.ZipFile

data class SearchMatch(
    val entry: FileEntry,
    val snippet: String? = null,
)

/**
 * Recursive filename search with an optional text-content pass for readable
 * text files under 2 MB. Results are capped, symlinks are not followed, and
 * cancellation is checked throughout the traversal.
 *
 * Advanced modes (all optional and off by default):
 * - [useRegex]: treat the query as a case-insensitive regular expression
 *   (matched anywhere in a name or text snippet) instead of a literal substring.
 *   An invalid pattern yields no matches.
 * - Queries containing `*` or `?` (when [useRegex] is false) are treated as
 *   case-insensitive globs matched against the whole entry name. Glob queries
 *   do not run the text-content pass.
 * - [excludePaths]: absolute paths, paths relative to [root], or bare entry
 *   names to skip. Excluded directories are pruned from traversal.
 * - [excludeGlobs]: case-insensitive globs matched against entry names and
 *   root-relative paths; matching directories are pruned.
 * - [searchArchives]: when [searchContent] is also true, small text entries in
 *   ZIP, TAR, TAR.GZ/TGZ and GZIP archives are searched with strict caps:
 *   archives up to 32 MB, entries up to 512 KB, at most 256 entries and 4 MB of
 *   decompressed/read data per archive. Archive entries are not recursed into.
 *   A matching archive is reported once, with its first matching entry's name
 *   and text snippet. Regular file snippet behavior is unchanged.
 */
object SearchEngine {
    private const val MAX_TEXT_FILE_BYTES = 2_000_000L
    private const val MAX_ARCHIVE_FILE_BYTES = 32L * 1024 * 1024
    private const val MAX_ARCHIVE_ENTRY_BYTES = 512 * 1024
    private const val MAX_ARCHIVE_TOTAL_BYTES = 4L * 1024 * 1024
    private const val MAX_ARCHIVE_ENTRIES = 256

    suspend fun search(
        root: File,
        query: String,
        searchContent: Boolean = false,
        filters: SearchFilters = SearchFilters(),
        maxResults: Int = 500,
        useRegex: Boolean = false,
        excludePaths: Set<String> = emptySet(),
        excludeGlobs: Set<String> = emptySet(),
        searchArchives: Boolean = false,
        onProgress: (String) -> Unit = {},
    ): List<SearchMatch> {
        val needle = query.trim()
        if (needle.isEmpty()) return emptyList()
        val matcher = QueryMatcher.create(needle, useRegex) ?: return emptyList()
        val excluded = ExclusionMatcher(root, excludePaths, excludeGlobs)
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
                if (excluded.matches(child)) continue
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
                val nameMatches = matcher.matchesName(child.name)
                var snippet: String? = null
                if (!nameMatches && searchContent && child.isFile && matcher.supportsContent) {
                    snippet = when {
                        searchArchives && isArchiveName(child.name) &&
                            child.length() in 1..MAX_ARCHIVE_FILE_BYTES ->
                            archiveSnippetSafely(child, matcher)

                        child.length() in 1..MAX_TEXT_FILE_BYTES && isTextLike(child.name) ->
                            safeContentSnippet(child, matcher)

                        else -> null
                    }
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

    private fun safeContentSnippet(file: File, matcher: QueryMatcher): String? =
        runCatching { contentSnippet(file, matcher) }.getOrNull()

    private suspend fun archiveSnippetSafely(file: File, matcher: QueryMatcher): String? =
        try {
            archiveContentSnippet(file, matcher)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }

    private fun contentSnippet(file: File, matcher: QueryMatcher): String? {
        val text = file.bufferedReader().use { reader ->
            val buffer = CharArray(64 * 1024)
            val read = reader.read(buffer)
            if (read <= 0) return null
            String(buffer, 0, read)
        }
        val span = matcher.findInText(text) ?: return null
        return snippetAround(text, span.first, span.last + 1)
    }

    private fun snippetAround(text: String, matchStart: Int, matchEnd: Int): String {
        val start = (matchStart - 45).coerceAtLeast(0)
        val end = (matchEnd + 75).coerceAtMost(text.length)
        return (if (start > 0) "…" else "") + text.substring(start, end).replace('\n', ' ') +
            (if (end < text.length) "…" else "")
    }

    private fun isTextLike(name: String): Boolean =
        name.substringAfterLast('.', "").lowercase(Locale.ROOT) in TEXT_EXTENSIONS

    private fun isArchiveName(name: String): Boolean {
        val lower = name.lowercase(Locale.ROOT)
        return lower.endsWith(".zip") || lower.endsWith(".tar") ||
            lower.endsWith(".tar.gz") || lower.endsWith(".tgz") || lower.endsWith(".gz")
    }

    private fun formatArchiveSnippet(entryName: String, textSnippet: String): String =
        "$entryName: $textSnippet"

    private suspend fun archiveContentSnippet(file: File, matcher: QueryMatcher): String? {
        val lower = file.name.lowercase(Locale.ROOT)
        return when {
            lower.endsWith(".zip") -> zipContentSnippet(file, matcher)
            lower.endsWith(".tar.gz") || lower.endsWith(".tgz") ->
                GZIPInputStream(file.inputStream().buffered()).use { tarContentSnippet(it, matcher) }
            lower.endsWith(".tar") ->
                file.inputStream().buffered().use { tarContentSnippet(it, matcher) }
            lower.endsWith(".gz") -> gzipContentSnippet(file, matcher)
            else -> null
        }
    }

    private suspend fun zipContentSnippet(file: File, matcher: QueryMatcher): String? {
        ZipFile(file).use { zip ->
            val entries = zip.entries()
            var inspected = 0
            var totalBytes = 0L
            while (entries.hasMoreElements() && inspected < MAX_ARCHIVE_ENTRIES &&
                totalBytes < MAX_ARCHIVE_TOTAL_BYTES
            ) {
                currentCoroutineContext().ensureActive()
                val entry = entries.nextElement()
                inspected++
                if (entry.isDirectory || entry.size > MAX_ARCHIVE_ENTRY_BYTES) continue
                if (!isTextLike(entry.name)) continue
                val allowed = minOf(
                    MAX_ARCHIVE_ENTRY_BYTES.toLong(),
                    MAX_ARCHIVE_TOTAL_BYTES - totalBytes,
                ).toInt()
                val input = try {
                    zip.getInputStream(entry)
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    continue
                }
                val bytes = try {
                    input.use { readBounded(it, allowed) }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    continue
                }
                totalBytes += bytes.size
                if (bytes.isEmpty()) continue
                val text = String(bytes, Charsets.UTF_8)
                val span = matcher.findInText(text) ?: continue
                return formatArchiveSnippet(
                    entry.name,
                    snippetAround(text, span.first, span.last + 1),
                )
            }
        }
        return null
    }

    private suspend fun gzipContentSnippet(file: File, matcher: QueryMatcher): String? {
        val innerName = file.name.removeSuffix(file.name.takeLast(3))
        if (!isTextLike(innerName)) return null
        val bytes = GZIPInputStream(file.inputStream().buffered()).use {
            readBounded(it, MAX_ARCHIVE_ENTRY_BYTES)
        }
        if (bytes.isEmpty()) return null
        val text = String(bytes, Charsets.UTF_8)
        val span = matcher.findInText(text) ?: return null
        return formatArchiveSnippet(
            innerName,
            snippetAround(text, span.first, span.last + 1),
        )
    }

    private suspend fun tarContentSnippet(rawInput: InputStream, matcher: QueryMatcher): String? {
        val input = BoundedInputStream(rawInput, MAX_ARCHIVE_TOTAL_BYTES)
        val header = ByteArray(512)
        var inspected = 0
        while (inspected < MAX_ARCHIVE_ENTRIES) {
            currentCoroutineContext().ensureActive()
            if (!readFully(input, header)) break
            if (header.all { it == 0.toByte() }) break
            inspected++
            val name = tarEntryName(header)
            val size = parseTarSize(header) ?: return null
            val type = header[156].toInt().toChar()
            val paddedSize = ((size + 511) / 512) * 512
            val regular = type == '0' || type == '7' || type == '\u0000'
            if (regular && size in 1..MAX_ARCHIVE_ENTRY_BYTES && isTextLike(name)) {
                val bytes = readBounded(input, size.toInt())
                val text = String(bytes, Charsets.UTF_8)
                val span = matcher.findInText(text)
                if (span != null) {
                    return formatArchiveSnippet(
                        name,
                        snippetAround(text, span.first, span.last + 1),
                    )
                }
                val remaining = paddedSize - bytes.size
                if (remaining > 0) skipFully(input, remaining)
            } else if (paddedSize > 0) {
                skipFully(input, paddedSize)
            }
        }
        return null
    }

    private fun tarEntryName(header: ByteArray): String {
        val name = String(header, 0, 100, Charsets.UTF_8)
            .substringBefore('\u0000').trim()
        val prefix = String(header, 345, 155, Charsets.UTF_8)
            .substringBefore('\u0000').trim()
        return if (prefix.isEmpty()) name else "$prefix/$name"
    }

    private fun parseTarSize(header: ByteArray): Long? {
        val first = header[124].toInt() and 0xFF
        if (first and 0x80 != 0) {
            var value = (first and 0x7F).toLong()
            for (i in 125 until 136) {
                if (value > (Long.MAX_VALUE ushr 8)) return null
                value = (value shl 8) or (header[i].toLong() and 0xFF)
            }
            return if (value in 0..(Long.MAX_VALUE / 2)) value else null
        }
        val raw = String(header, 124, 12, Charsets.US_ASCII).trim('\u0000', ' ')
        if (raw.isEmpty()) return 0L
        val value = raw.toLongOrNull(8) ?: return null
        return if (value in 0..(Long.MAX_VALUE / 2)) value else null
    }

    private suspend fun readBounded(input: InputStream, maxBytes: Int): ByteArray {
        if (maxBytes <= 0) return ByteArray(0)
        val out = java.io.ByteArrayOutputStream(minOf(maxBytes, 32 * 1024))
        val buffer = ByteArray(16 * 1024)
        var remaining = maxBytes
        while (remaining > 0) {
            currentCoroutineContext().ensureActive()
            val read = input.read(buffer, 0, minOf(buffer.size, remaining))
            if (read < 0) break
            if (read == 0) continue
            out.write(buffer, 0, read)
            remaining -= read
        }
        return out.toByteArray()
    }

    private suspend fun readFully(input: InputStream, buffer: ByteArray): Boolean {
        var offset = 0
        while (offset < buffer.size) {
            currentCoroutineContext().ensureActive()
            val read = input.read(buffer, offset, buffer.size - offset)
            if (read < 0) return false
            if (read == 0) continue
            offset += read
        }
        return true
    }

    private suspend fun skipFully(input: InputStream, count: Long) {
        var remaining = count
        val scratch = ByteArray(8 * 1024)
        while (remaining > 0) {
            currentCoroutineContext().ensureActive()
            val read = input.read(scratch, 0, minOf(remaining, scratch.size.toLong()).toInt())
            if (read < 0) return
            if (read == 0) continue
            remaining -= read
        }
    }

    private class BoundedInputStream(
        private val input: InputStream,
        private val maxBytes: Long,
    ) : InputStream() {
        private var consumed = 0L

        private fun advance(count: Int) {
            consumed += count
            if (consumed > maxBytes) throw IOException("Archive content limit exceeded")
        }

        override fun read(): Int {
            val value = input.read()
            if (value >= 0) advance(1)
            return value
        }

        override fun read(b: ByteArray, off: Int, len: Int): Int {
            if (len == 0) return 0
            val read = input.read(b, off, len)
            if (read > 0) advance(read)
            return read
        }

        override fun close() = input.close()
    }

    private class ExclusionMatcher(
        root: File,
        excludePaths: Set<String>,
        excludeGlobs: Set<String>,
    ) {
        private val rootPath: Path = root.absoluteFile.toPath().normalize()
        private val absolutePaths = mutableSetOf<String>()
        private val relativePaths = mutableSetOf<String>()
        private val names = mutableSetOf<String>()
        private val globs = mutableListOf<Regex>()

        init {
            for (raw in excludePaths) {
                val trimmed = raw.trim()
                if (trimmed.isEmpty()) continue
                val file = File(trimmed)
                if (file.isAbsolute) {
                    absolutePaths += normalizedPath(file.toPath())
                } else {
                    val normalized = trimmed.replace('\\', '/').trim('/')
                    if (normalized.isEmpty()) continue
                    if ('/' in normalized) {
                        relativePaths += normalized
                        absolutePaths += normalizedPath(rootPath.resolve(normalized))
                    } else {
                        names += normalized
                    }
                }
            }
            for (raw in excludeGlobs) {
                val pattern = raw.trim().replace('\\', '/').trimStart('/')
                if (pattern.isEmpty()) continue
                globs += globToRegex(pattern, pathMode = true)
            }
        }

        fun matches(file: File): Boolean {
            val abs = normalizedPath(file.absoluteFile.toPath().normalize())
            if (absolutePaths.any { isSameOrUnder(abs, it) }) return true
            val relative = relativePath(file)
            if (relative != null && relativePaths.any { isSameOrUnder(relative, it) }) return true
            if (names.any { file.name.equals(it, ignoreCase = true) }) return true
            if (globs.any { it.matches(file.name) || (relative != null && it.matches(relative)) }) {
                return true
            }
            return false
        }

        private fun normalizedPath(path: Path): String =
            path.toAbsolutePath().normalize().toString().replace('\\', '/')

        private fun relativePath(file: File): String? = runCatching {
            val path = file.absoluteFile.toPath().normalize()
            if (path.startsWith(rootPath)) {
                rootPath.relativize(path).toString().replace('\\', '/')
            } else {
                null
            }
        }.getOrNull()

        private fun isSameOrUnder(path: String, prefix: String): Boolean =
            path == prefix ||
                (if (prefix.endsWith("/")) path.startsWith(prefix) else path.startsWith("$prefix/"))
    }
}

private sealed class QueryMatcher {
    abstract val supportsContent: Boolean
    abstract fun matchesName(name: String): Boolean
    abstract fun findInText(text: String): IntRange?

    class Literal(private val needle: String) : QueryMatcher() {
        override val supportsContent: Boolean = true

        override fun matchesName(name: String): Boolean =
            name.contains(needle, ignoreCase = true)

        override fun findInText(text: String): IntRange? {
            val index = text.indexOf(needle, ignoreCase = true)
            if (index < 0) return null
            return index until (index + needle.length)
        }
    }

    class PatternMatcher(private val regex: Regex) : QueryMatcher() {
        override val supportsContent: Boolean = true

        override fun matchesName(name: String): Boolean = regex.containsMatchIn(name)

        override fun findInText(text: String): IntRange? = regex.find(text)?.range
    }

    class Glob(private val regex: Regex) : QueryMatcher() {
        override val supportsContent: Boolean = false

        override fun matchesName(name: String): Boolean = regex.matches(name)

        override fun findInText(text: String): IntRange? = null
    }

    companion object {
        fun create(needle: String, useRegex: Boolean): QueryMatcher? {
            if (useRegex) {
                val regex = try {
                    Regex(needle, RegexOption.IGNORE_CASE)
                } catch (_: Exception) {
                    return null
                }
                return PatternMatcher(regex)
            }
            if (needle.any { it == '*' || it == '?' }) {
                return Glob(globToRegex(needle, pathMode = false))
            }
            return Literal(needle)
        }
    }
}

private fun globToRegex(pattern: String, pathMode: Boolean): Regex {
    val sb = StringBuilder("^")
    var i = 0
    while (i < pattern.length) {
        val c = pattern[i]
        when (c) {
            '*' -> {
                if (i + 1 < pattern.length && pattern[i + 1] == '*') {
                    var j = i
                    while (j < pattern.length && pattern[j] == '*') j++
                    if (j == pattern.length && sb.endsWith("/")) {
                        sb.setLength(sb.length - 1)
                        sb.append("(?:/.*)?")
                    } else if (j < pattern.length && pattern[j] == '/') {
                        sb.append("(?:.*/)?")
                        j++
                    } else {
                        sb.append(".*")
                    }
                    i = j
                } else {
                    sb.append(if (pathMode) "[^/]*" else ".*")
                    i++
                }
            }

            '?' -> {
                sb.append(if (pathMode) "[^/]" else ".")
                i++
            }

            '[', ']' -> {
                val close = if (c == '[') pattern.indexOf(']', i + 1) else -1
                if (c == '[' && close > i + 1) {
                    val body = pattern.substring(i + 1, close)
                    val negate = body.startsWith("!")
                    val chars = (if (negate) body.substring(1) else body)
                        .replace("\\", "\\\\")
                        .replace("]", "\\]")
                        .replace("^", "\\^")
                    sb.append('[')
                    if (negate) sb.append('^')
                    sb.append(chars)
                    sb.append(']')
                    i = close + 1
                } else {
                    sb.append("\\")
                    sb.append(c)
                    i++
                }
            }

            else -> {
                if (c in "\\.^\$|+(){}") sb.append('\\')
                sb.append(c)
                i++
            }
        }
    }
    sb.append('$')
    val options = if (pathMode) {
        setOf(RegexOption.IGNORE_CASE)
    } else {
        setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
    }
    return Regex(sb.toString(), options)
}
