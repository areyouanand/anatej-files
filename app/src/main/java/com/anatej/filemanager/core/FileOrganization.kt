package com.anatej.filemanager.core

import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlinx.coroutines.CancellationException

/** How top-level files in a folder are grouped into destination subfolders. */
enum class OrganizationStrategy(val label: String) {
    TYPE("File type"),
    EXTENSION("Extension"),
    DATE("Date"),
    SIZE("Size"),
}

enum class OrganizationAction(val label: String) {
    MOVE("Move"),
    COPY("Copy"),
}

data class OrganizationOptions(
    val strategy: OrganizationStrategy = OrganizationStrategy.TYPE,
    val action: OrganizationAction = OrganizationAction.MOVE,
    val includeHidden: Boolean = false,
    val conflictPolicy: ConflictPolicy = ConflictPolicy.KEEP_BOTH,
    /** Include files inside subfolders and scan those subfolders recursively. */
    val recursive: Boolean = false,
    /** Keep each file's relative parent folders underneath its strategy group. */
    val preserveStructure: Boolean = false,
)

/** A named, reusable bundle of organizer options. Persistence is not included yet. */
data class OrganizationPreset(
    val name: String,
    val options: OrganizationOptions,
)

data class OrganizationGroup(
    val destinationName: String,
    val destination: Location.Local,
    val entries: List<FileEntry>,
    val totalBytes: Long,
    /**
     * Sanitized relative parent folder per entry location key when structure is
     * preserved. Entries without an entry here belong directly in [destination].
     */
    val relativeParents: Map<String, String> = emptyMap(),
) {
    fun relativeParentFor(entry: FileEntry): String =
        relativeParents[entry.location.key].orEmpty()
}

data class OrganizationPlan(
    val source: Location.Local,
    val groups: List<OrganizationGroup>,
    val totalFiles: Int,
    val totalBytes: Long,
    /** Entries left out of the plan: excluded hidden files/directories and, when not recursive, folders. */
    val skipped: Int,
    /** Custom root for group folders when requested during planning. */
    val destinationRoot: Location.Local? = null,
)

private const val MB = 1024L * 1024L
private const val GB = 1024L * MB
private const val UNKNOWN_DATE_FOLDER = "Unknown date"
private const val NO_EXTENSION_FOLDER = "no-extension"

/** True when an entry should be considered by the organizer. */
internal fun isOrganizationCandidate(entry: FileEntry, includeHidden: Boolean): Boolean =
    !entry.isDirectory &&
        (includeHidden || (!entry.isHidden && !entry.name.startsWith(".")))

/**
 * Directory name for one strategy. Extension groups are sanitized so a crafted
 * or unusual extension can never create a path segment or escape the source.
 */
internal fun destinationNameFor(entry: FileEntry, strategy: OrganizationStrategy): String =
    when (strategy) {
        OrganizationStrategy.TYPE -> typeFolder(entry.kind)
        OrganizationStrategy.EXTENSION -> sanitizeExtension(entry.extension)
        OrganizationStrategy.DATE -> dateFolder(entry.lastModified)
        OrganizationStrategy.SIZE -> sizeBand(entry.size)
    }

internal fun typeFolder(kind: EntryKind): String = when (kind) {
    EntryKind.FOLDER -> "Folders"
    EntryKind.IMAGE -> "Images"
    EntryKind.VIDEO -> "Videos"
    EntryKind.AUDIO -> "Audio"
    EntryKind.DOCUMENT -> "Documents"
    EntryKind.ARCHIVE -> "Archives"
    EntryKind.APK -> "Apps"
    EntryKind.TEXT -> "Text"
    EntryKind.OTHER -> "Other"
}

/** Lowercase alphanumeric extension, or the explicit fallback folder. */
internal fun sanitizeExtension(extension: String): String {
    val cleaned = extension
        .substringAfterLast('.')
        .lowercase(Locale.ROOT)
        .filter { it.isLetterOrDigit() }
        .take(16)
    return cleaned.ifBlank { NO_EXTENSION_FOLDER }
}

/** Four-digit year and zero-padded month in the device's time zone. */
internal fun dateFolder(lastModified: Long): String {
    if (lastModified <= 0L) return UNKNOWN_DATE_FOLDER
    val date = Instant.ofEpochMilli(lastModified).atZone(ZoneId.systemDefault())
    return String.format(Locale.ROOT, "%04d-%02d", date.year, date.monthValue)
}

/** Human-readable size bucket; boundaries are inclusive on the lower edge. */
internal fun sizeBand(size: Long): String {
    val bytes = size.coerceAtLeast(0L)
    return when {
        bytes < 10L * MB -> "Under 10 MB"
        bytes < 100L * MB -> "10 MB - 100 MB"
        bytes < GB -> "100 MB - 1 GB"
        else -> "Over 1 GB"
    }
}

/** One candidate file paired with its relative parent directory under the scan root. */
internal data class OrganizationScannedEntry(
    val entry: FileEntry,
    val relativeParent: String = "",
)

internal data class OrganizationScanResult(
    val files: List<OrganizationScannedEntry>,
    val skipped: Int,
)

/**
 * Sanitizes a relative directory path into safe, non-empty path segments.
 * Parent traversal, separators inside segments, control characters and empty
 * segments are removed so the result always stays below the group folder.
 */
internal fun sanitizeRelativePath(path: String): String {
    if (path.isBlank()) return ""
    return path.split('/', '\\')
        .mapNotNull { raw ->
            val cleaned = raw.trim().filterNot { it.isISOControl() || it == '/' || it == '\\' }
            if (cleaned.isEmpty() || cleaned == "." || cleaned == "..") null else cleaned
        }
        .joinToString("/")
}

/**
 * Pure scan step shared by [FileOrganizer.plan] and unit tests. When recursive
 * is false only the supplied entries are considered; when true directories are
 * walked via [listDirectory].
 */
internal fun scanOrganizationEntries(
    source: Location.Local,
    entries: List<FileEntry>,
    options: OrganizationOptions,
    listDirectory: (Location.Local) -> List<FileEntry>,
): OrganizationScanResult {
    if (!options.recursive) {
        var skipped = 0
        val files = mutableListOf<OrganizationScannedEntry>()
        entries.forEach { entry ->
            if (isOrganizationCandidate(entry, options.includeHidden)) {
                files += OrganizationScannedEntry(entry)
            } else {
                skipped++
            }
        }
        return OrganizationScanResult(files, skipped)
    }

    var skipped = 0
    val files = mutableListOf<OrganizationScannedEntry>()
    val visited = mutableSetOf(source.path.trimEnd('/').ifEmpty { "/" })

    fun visit(directory: Location.Local, relativeParent: String) {
        val children = if (directory.key == source.key) entries else listDirectory(directory)
        for (entry in children) {
            if (entry.isDirectory) {
                val hidden = entry.isHidden || entry.name.startsWith(".")
                if (hidden && !options.includeHidden) {
                    skipped++
                    continue
                }
                if (!isValidEntryName(entry.name)) {
                    skipped++
                    continue
                }
                val childLocation = entry.location
                if (childLocation !is Location.Local) {
                    skipped++
                    continue
                }
                val normalized = childLocation.path.trimEnd('/').ifEmpty { "/" }
                if (!visited.add(normalized)) {
                    skipped++
                    continue
                }
                val childRelative = if (relativeParent.isEmpty()) entry.name else relativeParent + "/" + entry.name
                visit(childLocation, childRelative)
            } else if (isOrganizationCandidate(entry, options.includeHidden)) {
                files += OrganizationScannedEntry(entry, relativeParent)
            } else {
                skipped++
            }
        }
    }

    visit(source, "")
    return OrganizationScanResult(files, skipped)
}

/**
 * Pure grouping step behind [FileOrganizer.plan]. Kept free of Android
 * dependencies so the planning rules are unit-testable on the JVM.
 */
internal fun buildOrganizationPlan(
    source: Location.Local,
    entries: List<FileEntry>,
    options: OrganizationOptions,
    destinationRoot: Location.Local? = null,
): OrganizationPlan {
    val scan = scanOrganizationEntries(source, entries, options) { emptyList() }
    return buildOrganizationPlanFromScan(source, scan, options, destinationRoot)
}

internal fun buildOrganizationPlanFromScan(
    source: Location.Local,
    scan: OrganizationScanResult,
    options: OrganizationOptions,
    destinationRoot: Location.Local? = null,
): OrganizationPlan {
    val destinationBase = destinationRoot ?: source
    val buckets = LinkedHashMap<String, MutableList<OrganizationScannedEntry>>()
    scan.files.sortedWith(
        compareBy<OrganizationScannedEntry> { it.entry.name.lowercase(Locale.ROOT) }
            .thenBy { it.entry.name }
            .thenBy { it.relativeParent.lowercase(Locale.ROOT) }
            .thenBy { it.relativeParent },
    ).forEach { scanned ->
        val bucket = destinationNameFor(scanned.entry, options.strategy)
        buckets.getOrPut(bucket) { mutableListOf() } += scanned
    }

    val groups = buckets.entries
        .sortedBy { it.key.lowercase(Locale.ROOT) }
        .map { (name, groupEntries) ->
            val relativeParents = if (options.preserveStructure) {
                linkedMapOf<String, String>().apply {
                    groupEntries.forEach { scanned ->
                        val safeParent = sanitizeRelativePath(scanned.relativeParent)
                        if (safeParent.isNotEmpty()) put(scanned.entry.location.key, safeParent)
                    }
                }
            } else {
                emptyMap()
            }
            OrganizationGroup(
                destinationName = name,
                destination = Location.Local(childPath(destinationBase.path, name)),
                entries = groupEntries.map { it.entry },
                totalBytes = groupEntries.sumOf { it.entry.size.coerceAtLeast(0L) },
                relativeParents = relativeParents,
            )
        }

    return OrganizationPlan(
        source = source,
        groups = groups,
        totalFiles = groups.sumOf { it.entries.size },
        totalBytes = groups.sumOf { it.totalBytes },
        skipped = scan.skipped,
        destinationRoot = destinationRoot,
    )
}

fun photosByMonthPreset(): OrganizationPreset = OrganizationPreset(
    name = "Photos by month",
    options = OrganizationOptions(
        strategy = OrganizationStrategy.DATE,
        includeHidden = false,
    ),
)

fun downloadsByTypePreset(): OrganizationPreset = OrganizationPreset(
    name = "Downloads by type",
    options = OrganizationOptions(strategy = OrganizationStrategy.TYPE),
)

fun documentsByExtensionPreset(): OrganizationPreset = OrganizationPreset(
    name = "Documents by extension",
    options = OrganizationOptions(strategy = OrganizationStrategy.EXTENSION),
)

fun largeFilesBySizePreset(): OrganizationPreset = OrganizationPreset(
    name = "Large files by size",
    options = OrganizationOptions(strategy = OrganizationStrategy.SIZE),
)

fun builtInOrganizationPresets(): List<OrganizationPreset> = listOf(
    photosByMonthPreset(),
    downloadsByTypePreset(),
    documentsByExtensionPreset(),
    largeFilesBySizePreset(),
)

/**
 * Plans and applies folder organization for the top-level files of one local
 * folder. Planning is a read-only snapshot; execution delegates each group to
 * [FileOps] so transfers stream with byte-level progress and conflict handling.
 */
class FileOrganizer(
    private val repo: FileRepository,
    private val ops: FileOps,
) {

    suspend fun plan(
        source: Location.Local,
        options: OrganizationOptions = OrganizationOptions(),
        destinationRoot: Location.Local? = null,
    ): OrganizationPlan {
        val entries = repo.listUnfiltered(source)
        val scan = scanOrganizationEntries(source, entries, options) { directory ->
            repo.listUnfiltered(directory)
        }
        return buildOrganizationPlanFromScan(source, scan, options, destinationRoot)
    }

    internal fun destinationName(entry: FileEntry, strategy: OrganizationStrategy): String =
        destinationNameFor(entry, strategy)

    suspend fun execute(
        plan: OrganizationPlan,
        options: OrganizationOptions = OrganizationOptions(),
        destinationRoot: Location.Local? = null,
        onProgress: (OperationProgress) -> Unit = {},
    ): OperationResult {
        var succeeded = 0
        var skipped = 0
        var cancelled = false
        val failures = mutableListOf<String>()
        var filesBefore = 0
        var bytesBefore = 0L
        val effectiveRoot = destinationRoot ?: plan.destinationRoot ?: plan.source

        onProgress(OperationProgress(0, plan.totalFiles, "", 0L, plan.totalBytes))

        val conflictHandler: suspend (FileEntry, Location) -> ConflictPolicy = { entry, destination ->
            when (options.conflictPolicy) {
                // MERGE is a folder concept; for file-by-file organization it
                // means "keep both", never overwrite.
                ConflictPolicy.MERGE -> ConflictPolicy.KEEP_BOTH
                ConflictPolicy.REPLACE -> {
                    val existing = repo.listUnfiltered(destination).firstOrNull {
                        it.name.equals(entry.name, ignoreCase = true) &&
                            it.location.key != entry.location.key
                    }
                    // Replacing a folder with a file would delete its contents.
                    if (existing?.isDirectory == true) ConflictPolicy.KEEP_BOTH else ConflictPolicy.REPLACE
                }
                else -> options.conflictPolicy
            }
        }

        groupLoop@ for (group in plan.groups) {
            if (group.entries.isEmpty()) continue
            val groupFilesBefore = filesBefore
            val groupBytesBefore = bytesBefore
            filesBefore += group.entries.size
            bytesBefore += group.totalBytes

            if (repo.createDirectory(effectiveRoot, group.destinationName) == null) {
                failures += group.destinationName + ": could not create destination folder"
                continue
            }
            val groupDestination = Location.Local(childPath(effectiveRoot.path, group.destinationName))

            val batches = if (group.relativeParents.isEmpty()) {
                listOf("" to group.entries)
            } else {
                group.entries.groupBy { entry ->
                    sanitizeRelativePath(group.relativeParents[entry.location.key].orEmpty())
                }.toList()
            }

            var processedInGroup = 0
            var processedBytesInGroup = 0L
            for ((relativeParent, batchEntries) in batches) {
                if (batchEntries.isEmpty()) continue
                val batchLabel = if (relativeParent.isEmpty()) {
                    group.destinationName
                } else {
                    group.destinationName + "/" + relativeParent
                }
                val batchFilesOffset = groupFilesBefore + processedInGroup
                val batchBytesOffset = groupBytesBefore + processedBytesInGroup
                processedInGroup += batchEntries.size
                processedBytesInGroup += batchEntries.sumOf { it.size.coerceAtLeast(0L) }

                val batchDestination = if (relativeParent.isEmpty()) {
                    groupDestination
                } else {
                    ensureRelativeDirectory(groupDestination, relativeParent)
                }
                if (batchDestination == null) {
                    failures += batchLabel + ": could not create destination folder"
                    continue
                }

                val groupProgress: (OperationProgress) -> Unit = { progress ->
                    onProgress(
                        OperationProgress(
                            current = batchFilesOffset + progress.current,
                            total = plan.totalFiles,
                            name = progress.name,
                            bytesCopied = batchBytesOffset + progress.bytesCopied,
                            bytesTotal = plan.totalBytes,
                            fileBytesCopied = progress.fileBytesCopied,
                            fileBytesTotal = progress.fileBytesTotal,
                        ),
                    )
                }

                val result = try {
                    when (options.action) {
                        OrganizationAction.MOVE -> ops.move(
                            entries = batchEntries,
                            destination = batchDestination,
                            onProgress = groupProgress,
                            onConflict = conflictHandler,
                        )

                        OrganizationAction.COPY -> ops.copy(
                            entries = batchEntries,
                            destination = batchDestination,
                            onProgress = groupProgress,
                            onConflict = conflictHandler,
                        )
                    }
                } catch (cancelledException: CancellationException) {
                    throw cancelledException
                } catch (error: Exception) {
                    failures += batchLabel + ": " +
                        (error.message ?: error::class.simpleName ?: "failed")
                    continue
                }

                succeeded += result.succeeded
                skipped += result.skipped
                cancelled = cancelled || result.cancelled
                failures += result.failed
                if (result.cancelled) break@groupLoop
            }
        }

        return OperationResult(
            succeeded = succeeded,
            failed = failures,
            cancelled = cancelled,
            skipped = skipped,
        )
    }

    private fun ensureRelativeDirectory(
        start: Location.Local,
        relativePath: String,
    ): Location.Local? {
        var current = start
        val segments = relativePath.split('/').filter { it.isNotEmpty() }
        for (segment in segments) {
            if (!isValidEntryName(segment)) return null
            if (repo.createDirectory(current, segment) == null) return null
            current = Location.Local(childPath(current.path, segment))
        }
        return current
    }
}
