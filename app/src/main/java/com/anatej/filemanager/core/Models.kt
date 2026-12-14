package com.anatej.filemanager.core

import java.util.Locale

/** Broad file categories used for icons, filters and the storage analyzer. */
enum class EntryKind {
    FOLDER,
    IMAGE,
    VIDEO,
    AUDIO,
    DOCUMENT,
    ARCHIVE,
    APK,
    TEXT,
    OTHER,
}

/**
 * A filesystem location. Local paths and root paths are absolute; SAF locations
 * keep the tree URI plus the path relative to that tree so they survive a
 * process restart without holding a temporary document URI.
 */
sealed interface Location {
    val key: String
    val label: String

    data class Local(val path: String) : Location {
        override val key: String get() = "local:$path"
        override val label: String get() = path.substringAfterLast('/').ifBlank { "Storage" }
    }

    data class Root(val path: String) : Location {
        override val key: String get() = "root:$path"
        override val label: String get() = path.substringAfterLast('/').ifBlank { "Root" }
    }

    data class Saf(
        val treeUri: String,
        val name: String,
        val relativePath: String = "",
    ) : Location {
        override val key: String get() = "saf:$treeUri|$relativePath"
        override val label: String get() = relativePath.substringAfterLast('/').ifBlank { name }
    }

    data class Remote(
        val profileId: String,
        val path: String,
    ) : Location {
        override val key: String get() = "remote:$profileId|${normalizeRemotePath(path)}"
        override val label: String get() = remoteName(path).ifBlank { "Remote" }
    }

    companion object {
        fun fromKey(key: String): Location? = when {
            key.startsWith("local:") -> Local(key.removePrefix("local:"))
            key.startsWith("root:") -> Root(key.removePrefix("root:"))
            key.startsWith("remote:") -> {
                val body = key.removePrefix("remote:")
                val bar = body.indexOf('|')
                if (bar < 0) {
                    Remote(body, "/")
                } else {
                    Remote(body.substring(0, bar), body.substring(bar + 1).ifBlank { "/" })
                }
            }

            key.startsWith("saf:") -> {
                val body = key.removePrefix("saf:")
                val bar = body.indexOf('|')
                if (bar < 0) {
                    Saf(body, "Cloud")
                } else {
                    val tree = body.substring(0, bar)
                    Saf(tree, "Cloud", body.substring(bar + 1))
                }
            }

            else -> null
        }
    }
}

/** A single row in the browser, home list or search result. */
data class FileEntry(
    val name: String,
    val location: Location,
    val isDirectory: Boolean,
    val size: Long = 0L,
    val lastModified: Long = 0L,
    val isHidden: Boolean = false,
    val isReadable: Boolean = true,
    val isWritable: Boolean = true,
    val kind: EntryKind = EntryKind.OTHER,
    /** SAF document URI when this entry came from a document tree. */
    val documentUri: String? = null,
) {
    val extension: String
        get() = name.substringAfterLast('.', "").lowercase(Locale.ROOT)

    val displayExtension: String
        get() = if (isDirectory) "Folder" else extension.uppercase(Locale.ROOT).ifBlank { "File" }
}

/** Where a search is allowed to look. Remote/SAF search remains folder-local. */
enum class SearchScope(val label: String) {
    THIS_FOLDER("This folder"),
    INTERNAL_STORAGE("Internal storage"),
    ALL_VOLUMES("All volumes"),
}

/** Optional constraints applied to search results. */
data class SearchFilters(
    val kinds: Set<EntryKind> = emptySet(),
    val modifiedAfter: Long? = null,
    val minSizeBytes: Long = 0L,
) {
    val active: Boolean get() = kinds.isNotEmpty() || modifiedAfter != null || minSizeBytes > 0L

    fun matches(entry: FileEntry): Boolean =
        (kinds.isEmpty() || entry.kind in kinds) &&
            (modifiedAfter == null || entry.lastModified >= modifiedAfter) &&
            (entry.isDirectory || entry.size >= minSizeBytes)

    fun withKind(kind: EntryKind): SearchFilters =
        copy(kinds = if (kind in kinds) kinds - kind else kinds + kind)

    companion object {
        val TYPE_OPTIONS = listOf(
            EntryKind.FOLDER, EntryKind.IMAGE, EntryKind.VIDEO, EntryKind.AUDIO,
            EntryKind.DOCUMENT, EntryKind.ARCHIVE, EntryKind.APK, EntryKind.TEXT,
        )
    }
}

/** How a transfer resolves a name that already exists at the destination. */
enum class ConflictPolicy { KEEP_BOTH, REPLACE, SKIP, MERGE }

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
    SCHEDULE("Schedule"),
}

enum class ClayAccent(val label: String) {
    LAVENDER("Lavender"),
    MINT("Mint"),
    SKY("Sky"),
    ROSE("Rose"),
    AMBER("Amber"),
    OCEAN("Ocean"),
}

enum class ShadowDepth(val label: String) {
    FLAT("Flat"),
    SOFT("Soft"),
    BALANCED("Balanced"),
    DEEP("Deep"),
}

enum class RowDensity(val label: String) {
    COMFORTABLE("Comfortable"),
    COMPACT("Compact"),
}

enum class SortMode(val label: String) {
    NAME("Name"),
    SIZE("Size"),
    DATE("Date"),
    TYPE("Type"),
}

data class SortSpec(
    val mode: SortMode = SortMode.NAME,
    val ascending: Boolean = true,
    val foldersFirst: Boolean = true,
)

/** Stable ordering for every browser and search result. */
fun sortEntries(entries: List<FileEntry>, spec: SortSpec): List<FileEntry> {
    val comparator = when (spec.mode) {
        SortMode.NAME -> compareBy<FileEntry> { it.name.lowercase(Locale.ROOT) }
        SortMode.SIZE -> compareBy { it.size }
        SortMode.DATE -> compareBy { it.lastModified }
        SortMode.TYPE -> compareBy<FileEntry> { it.kind.ordinal }.thenBy {
            it.extension.lowercase(Locale.ROOT)
        }
    }
    val directed = if (spec.ascending) comparator else comparator.reversed()
    return entries.sortedWith(
        if (spec.foldersFirst) {
            compareByDescending<FileEntry> { it.isDirectory }.then(directed)
        } else {
            directed
        },
    )
}

fun formatBytes(bytes: Long, decimals: Int = 1): String {
    if (bytes < 0) return "—"
    if (bytes < 1024) return "$bytes B"
    val units = arrayOf("KB", "MB", "GB", "TB", "PB")
    var value = bytes.toDouble()
    var unit = -1
    while (value >= 1024 && unit < units.lastIndex) {
        value /= 1024.0
        unit++
    }
    val pattern = if (value >= 100 || decimals == 0) "%.0f %s" else "%.${decimals}f %s"
    return String.format(Locale.US, pattern, value, units[unit])
}

fun formatCount(count: Int): String =
    if (count == 1) "1 item" else "$count items"

fun List<FileEntry>.folders(): List<FileEntry> = filter { it.isDirectory }

fun List<FileEntry>.files(): List<FileEntry> = filterNot { it.isDirectory }

/** Parent of a local/root path, clamped at the filesystem root. */
fun parentPath(path: String): String {
    if (path.isEmpty() || path == "/") return "/"
    val trimmed = path.trimEnd('/')
    val index = trimmed.lastIndexOf('/')
    return when {
        index < 0 -> "/"
        index == 0 -> "/"
        else -> trimmed.substring(0, index)
    }
}

fun childPath(parent: String, name: String): String =
    if (parent == "/") "/$name" else "${parent.trimEnd('/')}/$name"

/**
 * A single entry name, never a path. Rejects separators, "." and ".." so a
 * crafted name cannot escape the destination folder on local, root or remote
 * backends.
 */
fun isValidEntryName(name: String): Boolean =
    name.isNotBlank() && name != "." && name != ".." &&
        name.none { it == '/' || it == '\\' || it.isISOControl() }

/** Breadcrumb segments from a path, with the root represented as "Storage". */
fun breadcrumbs(path: String): List<Pair<String, String>> {
    val result = mutableListOf<Pair<String, String>>()
    if (path.isEmpty()) return result
    val parts = path.trim('/').split('/').filter { it.isNotBlank() }
    var running = if (path.startsWith("/")) "/" else ""
    if (parts.isEmpty()) {
        result += "/" to "Root"
        return result
    }
    parts.forEach { part ->
        running = if (running.isEmpty()) part
        else if (running == "/") "/$part"
        else "$running/$part"
        result += running to part
    }
    return result
}

fun isImage(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in IMAGE_EXTENSIONS

fun isVideo(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in VIDEO_EXTENSIONS

fun isAudio(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in AUDIO_EXTENSIONS

fun isArchive(name: String): Boolean =
    name.substringAfterLast('.', "").lowercase(Locale.ROOT) in ARCHIVE_EXTENSIONS

fun kindFor(name: String, isDirectory: Boolean): EntryKind {
    if (isDirectory) return EntryKind.FOLDER
    val extension = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
    return when {
        extension == "apk" || extension == "apks" || extension == "xapk" -> EntryKind.APK
        extension in IMAGE_EXTENSIONS -> EntryKind.IMAGE
        extension in VIDEO_EXTENSIONS -> EntryKind.VIDEO
        extension in AUDIO_EXTENSIONS -> EntryKind.AUDIO
        extension in ARCHIVE_EXTENSIONS -> EntryKind.ARCHIVE
        extension in TEXT_EXTENSIONS -> EntryKind.TEXT
        extension in DOCUMENT_EXTENSIONS -> EntryKind.DOCUMENT
        else -> EntryKind.OTHER
    }
}

val IMAGE_EXTENSIONS = setOf(
    "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif", "svg", "tif", "tiff",
)

val VIDEO_EXTENSIONS = setOf("mp4", "mkv", "webm", "avi", "mov", "m4v", "3gp", "flv", "wmv")

val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "aac", "flac", "ogg", "opus", "wav", "amr", "wma")

val ARCHIVE_EXTENSIONS = setOf(
    "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "tbz2", "xz", "txz", "zst", "cab", "iso",
)

val TEXT_EXTENSIONS = setOf(
    "txt", "md", "markdown", "log", "csv", "tsv", "json", "xml", "yaml", "yml", "ini", "conf",
    "properties", "kt", "kts", "java", "c", "h", "cpp", "hpp", "cs", "py", "js", "ts", "jsx",
    "tsx", "html", "htm", "css", "scss", "sh", "bash", "zsh", "bat", "ps1", "sql", "toml", "gradle",
    "rs", "go", "rb", "php", "swift", "lua", "dart", "env", "gitignore", "srt", "vtt",
)

val DOCUMENT_EXTENSIONS = setOf(
    "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "odt", "ods", "odp", "epub", "rtf",
)
