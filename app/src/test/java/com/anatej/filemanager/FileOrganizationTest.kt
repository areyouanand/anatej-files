package com.anatej.filemanager

import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.OrganizationAction
import com.anatej.filemanager.core.OrganizationOptions
import com.anatej.filemanager.core.OrganizationScanResult
import com.anatej.filemanager.core.OrganizationScannedEntry
import com.anatej.filemanager.core.OrganizationStrategy
import com.anatej.filemanager.core.buildOrganizationPlan
import com.anatej.filemanager.core.buildOrganizationPlanFromScan
import com.anatej.filemanager.core.builtInOrganizationPresets
import com.anatej.filemanager.core.childPath
import com.anatej.filemanager.core.dateFolder
import com.anatej.filemanager.core.destinationNameFor
import com.anatej.filemanager.core.isOrganizationCandidate
import com.anatej.filemanager.core.kindFor
import com.anatej.filemanager.core.sanitizeExtension
import com.anatej.filemanager.core.sanitizeRelativePath
import com.anatej.filemanager.core.scanOrganizationEntries
import com.anatej.filemanager.core.sizeBand
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FileOrganizationTest {

    private val mb = 1024L * 1024L
    private val gb = 1024L * mb
    private val source = Location.Local("/storage/Download")

    private fun entry(
        name: String,
        directory: Boolean = false,
        size: Long = 0L,
        modified: Long = 0L,
        hidden: Boolean = false,
        kind: EntryKind = kindFor(name, directory),
        path: String = "/storage/Download/$name",
    ) = FileEntry(
        name = name,
        location = Location.Local(path),
        isDirectory = directory,
        size = size,
        lastModified = modified,
        isHidden = hidden,
        kind = kind,
    )

    private fun nameFor(entry: FileEntry, strategy: OrganizationStrategy) =
        destinationNameFor(entry, strategy)

    @Test
    fun `type strategy maps kinds to friendly folders`() {
        assertEquals("Images", nameFor(entry("photo.jpg"), OrganizationStrategy.TYPE))
        assertEquals("Videos", nameFor(entry("clip.mp4"), OrganizationStrategy.TYPE))
        assertEquals("Audio", nameFor(entry("song.flac"), OrganizationStrategy.TYPE))
        assertEquals("Documents", nameFor(entry("report.pdf"), OrganizationStrategy.TYPE))
        assertEquals("Archives", nameFor(entry("bundle.zip"), OrganizationStrategy.TYPE))
        assertEquals("Apps", nameFor(entry("app.apk"), OrganizationStrategy.TYPE))
        assertEquals("Text", nameFor(entry("notes.md"), OrganizationStrategy.TYPE))
        assertEquals("Other", nameFor(entry("blob.bin"), OrganizationStrategy.TYPE))
        assertEquals("Folders", nameFor(entry("Sub", directory = true), OrganizationStrategy.TYPE))
    }

    @Test
    fun `extension strategy lowercases and sanitizes names`() {
        assertEquals("jpg", nameFor(entry("photo.JPG"), OrganizationStrategy.EXTENSION))
        assertEquals("gz", nameFor(entry("archive.tar.gz"), OrganizationStrategy.EXTENSION))
        assertEquals("7z", nameFor(entry("bundle.7z"), OrganizationStrategy.EXTENSION))
        assertEquals("no-extension", nameFor(entry("README"), OrganizationStrategy.EXTENSION))
        assertEquals("no-extension", nameFor(entry("trailing."), OrganizationStrategy.EXTENSION))
        assertEquals("foobar", sanitizeExtension("foo bar"))
        assertEquals("jpg", sanitizeExtension(".JPG"))
        assertEquals("no-extension", sanitizeExtension(""))
        assertEquals("no-extension", sanitizeExtension("///"))
    }

    @Test
    fun `date strategy uses last modified month`() {
        val june = Instant.parse("2024-06-15T12:00:00Z").toEpochMilli()
        val july = Instant.parse("2024-07-02T12:00:00Z").toEpochMilli()
        assertEquals("2024-06", nameFor(entry("a.txt", modified = june), OrganizationStrategy.DATE))
        assertEquals("2024-07", nameFor(entry("b.txt", modified = july), OrganizationStrategy.DATE))
        assertEquals("Unknown date", nameFor(entry("c.txt"), OrganizationStrategy.DATE))
        assertEquals("Unknown date", dateFolder(-5L))
    }

    @Test
    fun `size strategy honors band boundaries`() {
        assertEquals("Under 10 MB", sizeBand(0L))
        assertEquals("Under 10 MB", sizeBand(10L * mb - 1))
        assertEquals("10 MB - 100 MB", sizeBand(10L * mb))
        assertEquals("10 MB - 100 MB", sizeBand(100L * mb - 1))
        assertEquals("100 MB - 1 GB", sizeBand(100L * mb))
        assertEquals("100 MB - 1 GB", sizeBand(gb - 1))
        assertEquals("Over 1 GB", sizeBand(gb))
        assertEquals("Over 1 GB", sizeBand(Long.MAX_VALUE))
    }

    @Test
    fun `hidden and directory filtering can run without Android`() {
        assertTrue(isOrganizationCandidate(entry("photo.jpg"), includeHidden = false))
        assertFalse(isOrganizationCandidate(entry(".photo.jpg", hidden = true), includeHidden = false))
        assertFalse(isOrganizationCandidate(entry(".photo.jpg"), includeHidden = false))
        assertTrue(isOrganizationCandidate(entry(".photo.jpg"), includeHidden = true))
        assertFalse(isOrganizationCandidate(entry("Folder", directory = true), includeHidden = true))
    }

    @Test
    fun `plan groups top-level files by type and reports totals`() {
        val entries = listOf(
            entry("a.jpg", size = 100L),
            entry("b.png", size = 200L),
            entry("c.mp3", size = 300L),
            entry("notes.txt", size = 400L),
            entry("blob.bin", size = 500L, kind = EntryKind.OTHER),
            entry(".secret", size = 1L, hidden = true),
            entry("Folder", directory = true),
        )

        val plan = buildOrganizationPlan(source, entries, OrganizationOptions())

        assertEquals(listOf("Audio", "Images", "Other", "Text"), plan.groups.map { it.destinationName })
        assertEquals(5, plan.totalFiles)
        assertEquals(1500L, plan.totalBytes)
        assertEquals(2, plan.skipped)
        assertNull(plan.destinationRoot)

        val images = plan.groups.first { it.destinationName == "Images" }
        assertEquals(listOf("a.jpg", "b.png"), images.entries.map { it.name })
        assertEquals(300L, images.totalBytes)
        assertEquals(Location.Local("/storage/Download/Images"), images.destination)

        val audio = plan.groups.first { it.destinationName == "Audio" }
        assertEquals(Location.Local("/storage/Download/Audio"), audio.destination)
    }

    @Test
    fun `plan keeps hidden files when requested`() {
        val entries = listOf(
            entry("a.jpg", size = 10L),
            entry(".secret", size = 20L, hidden = true),
            entry("Folder", directory = true),
        )

        val plan = buildOrganizationPlan(
            source,
            entries,
            OrganizationOptions(includeHidden = true),
        )

        assertEquals(1, plan.skipped)
        assertEquals(2, plan.totalFiles)
        assertEquals(30L, plan.totalBytes)
        assertTrue(plan.groups.any { group -> group.entries.any { it.name == ".secret" } })
    }

    @Test
    fun `plan merges same extension into one group`() {
        val entries = listOf(
            entry("a.jpg", size = 10L),
            entry("b.JPG", size = 20L),
            entry("c.tar.gz", size = 30L),
            entry("README", size = 40L),
        )

        val plan = buildOrganizationPlan(
            source,
            entries,
            OrganizationOptions(strategy = OrganizationStrategy.EXTENSION),
        )

        assertEquals(listOf("gz", "jpg", "no-extension"), plan.groups.map { it.destinationName })
        assertEquals(listOf("a.jpg", "b.JPG"), plan.groups.first { it.destinationName == "jpg" }.entries.map { it.name })
        assertEquals(100L, plan.totalBytes)
    }

    @Test
    fun `plan groups by size bands and date months`() {
        val june = Instant.parse("2024-06-15T12:00:00Z").toEpochMilli()
        val july = Instant.parse("2024-07-02T12:00:00Z").toEpochMilli()
        val entries = listOf(
            entry("small.bin", size = 5L * mb),
            entry("large.bin", size = 10L * mb),
            entry("june.txt", size = 1L, modified = june),
            entry("july.txt", size = 1L, modified = july),
        )

        val bySize = buildOrganizationPlan(
            source,
            entries,
            OrganizationOptions(strategy = OrganizationStrategy.SIZE),
        )
        assertEquals(listOf("10 MB - 100 MB", "Under 10 MB"), bySize.groups.map { it.destinationName })

        val byDate = buildOrganizationPlan(
            source,
            entries.takeLast(2),
            OrganizationOptions(strategy = OrganizationStrategy.DATE),
        )
        assertEquals(listOf("2024-06", "2024-07"), byDate.groups.map { it.destinationName })
    }

    @Test
    fun `empty plan has no groups and counts skipped entries`() {
        val plan = buildOrganizationPlan(
            source,
            listOf(entry(".hidden", hidden = true), entry("Folder", directory = true)),
            OrganizationOptions(),
        )

        assertTrue(plan.groups.isEmpty())
        assertEquals(0, plan.totalFiles)
        assertEquals(0L, plan.totalBytes)
        assertEquals(2, plan.skipped)
    }

    @Test
    fun `options default to non-recursive without structure preservation`() {
        val options = OrganizationOptions()
        assertEquals(OrganizationStrategy.TYPE, options.strategy)
        assertEquals(OrganizationAction.MOVE, options.action)
        assertFalse(options.recursive)
        assertFalse(options.preserveStructure)
    }

    @Test
    fun `recursive scan collects nested files into root strategy groups`() {
        val sub = entry("Sub", directory = true, path = "/storage/Download/Sub")
        val deep = entry("2024", directory = true, path = "/storage/Download/Sub/2024")
        val hiddenDir = entry(".cache", directory = true, hidden = true, path = "/storage/Download/.cache")
        val top = entry("a.jpg", size = 10L)
        val nested = entry("b.png", size = 20L, path = "/storage/Download/Sub/b.png")
        val deeper = entry("c.jpg", size = 30L, path = "/storage/Download/Sub/2024/c.jpg")
        val hiddenFile = entry(".secret", size = 1L, hidden = true, path = "/storage/Download/Sub/.secret")
        val tree = mapOf(
            "/storage/Download" to listOf(top, sub, hiddenDir),
            "/storage/Download/Sub" to listOf(nested, deep, hiddenFile),
            "/storage/Download/Sub/2024" to listOf(deeper),
        )
        val options = OrganizationOptions(recursive = true)

        val scan = scanOrganizationEntries(source, tree.getValue(source.path), options) { location ->
            tree[location.path].orEmpty()
        }

        assertEquals(2, scan.skipped)
        assertEquals(3, scan.files.size)

        val plan = buildOrganizationPlanFromScan(source, scan, options)

        val images = plan.groups.single()
        assertEquals("Images", images.destinationName)
        assertEquals(listOf("a.jpg", "b.png", "c.jpg"), images.entries.map { it.name })
        assertEquals(60L, plan.totalBytes)
        assertEquals(3, plan.totalFiles)
        assertEquals(2, plan.skipped)
        assertEquals(Location.Local("/storage/Download/Images"), images.destination)
        assertTrue(images.relativeParents.isEmpty())
    }

    @Test
    fun `non-recursive scan does not descend into subfolders`() {
        var listedDirectory = false
        val scan = scanOrganizationEntries(
            source,
            listOf(
                entry("Sub", directory = true, path = "/storage/Download/Sub"),
                entry("a.jpg", size = 10L),
            ),
            OrganizationOptions(recursive = false),
        ) {
            listedDirectory = true
            emptyList()
        }

        assertFalse(listedDirectory)
        assertEquals(1, scan.skipped)
        assertEquals(listOf("a.jpg"), scan.files.map { it.entry.name })
    }

    @Test
    fun `destination root redirects group folders away from source`() {
        val destinationRoot = Location.Local("/storage/Organized")
        val entries = listOf(
            entry("a.jpg", size = 10L),
            entry("b.mp3", size = 20L),
        )

        val plan = buildOrganizationPlan(
            source,
            entries,
            OrganizationOptions(),
            destinationRoot = destinationRoot,
        )

        assertEquals(destinationRoot, plan.destinationRoot)
        assertEquals(
            Location.Local("/storage/Organized/Images"),
            plan.groups.first { it.destinationName == "Images" }.destination,
        )
        assertEquals(
            Location.Local("/storage/Organized/Audio"),
            plan.groups.first { it.destinationName == "Audio" }.destination,
        )
    }

    @Test
    fun `preserve structure keeps relative parents under strategy group`() {
        val destinationRoot = Location.Local("/storage/Organized")
        val nested2024 = entry("a.jpg", size = 10L, path = "/storage/Download/2024/a.jpg")
        val nested2023 = entry("b.jpg", size = 20L, path = "/storage/Download/2023/b.jpg")
        val scan = OrganizationScanResult(
            files = listOf(
                OrganizationScannedEntry(nested2024, "2024"),
                OrganizationScannedEntry(nested2023, "2023"),
            ),
            skipped = 0,
        )
        val options = OrganizationOptions(recursive = true, preserveStructure = true)

        val plan = buildOrganizationPlanFromScan(source, scan, options, destinationRoot)

        val images = plan.groups.single()
        assertEquals(Location.Local("/storage/Organized/Images"), images.destination)
        assertEquals(listOf("a.jpg", "b.jpg"), images.entries.map { it.name })
        assertEquals("2024", images.relativeParentFor(nested2024))
        assertEquals("2023", images.relativeParentFor(nested2023))
        assertEquals(
            "/storage/Organized/Images/2024",
            childPath(images.destination.path, images.relativeParentFor(nested2024)),
        )
    }

    @Test
    fun `relative structure sanitizes traversal and unsafe separators`() {
        assertEquals("escape/2024", sanitizeRelativePath("../escape/2024"))
        assertEquals("a/b", sanitizeRelativePath("a/../../b"))
        assertEquals("windows/2024", sanitizeRelativePath("..\\..\\windows\\2024"))
        assertEquals("", sanitizeRelativePath("  ../  "))
        assertEquals("2024", sanitizeRelativePath("./2024//"))
        assertEquals("normal/name", sanitizeRelativePath(" normal / name "))

        val cases = listOf(
            Triple("one.jpg", "../escape/2024", "escape/2024"),
            Triple("two.jpg", "a/../../b", "a/b"),
            Triple("three.jpg", "..\\..\\windows\\2024", "windows/2024"),
            Triple("four.jpg", "  ../  ", ""),
            Triple("five.jpg", "./2024//", "2024"),
        )
        val scanned = cases.map { (name, rawParent, _) ->
            OrganizationScannedEntry(
                entry(name, size = 1L, path = "/storage/Download/$name"),
                rawParent,
            )
        }
        val options = OrganizationOptions(recursive = true, preserveStructure = true)
        val plan = buildOrganizationPlanFromScan(
            source,
            OrganizationScanResult(scanned, 0),
            options,
        )
        val images = plan.groups.single()
        assertEquals(Location.Local("/storage/Download/Images"), images.destination)

        cases.forEach { (name, rawParent, expected) ->
            val item = scanned.first { it.entry.name == name }
            val safeParent = images.relativeParentFor(item.entry)
            assertEquals(expected, safeParent)
            assertEquals(expected, sanitizeRelativePath(rawParent))
            val targetDirectory = if (safeParent.isEmpty()) {
                images.destination.path
            } else {
                childPath(images.destination.path, safeParent)
            }
            assertTrue(
                targetDirectory == images.destination.path ||
                    targetDirectory.startsWith(images.destination.path + "/"),
            )
            assertFalse(safeParent.split('/').any { it == ".." || it == "." })
        }
    }

    @Test
    fun `built-in presets expose expected names and strategies`() {
        val presets = builtInOrganizationPresets()

        assertEquals(
            listOf("Photos by month", "Downloads by type", "Documents by extension", "Large files by size"),
            presets.map { it.name },
        )
        assertEquals(
            listOf(
                OrganizationStrategy.DATE,
                OrganizationStrategy.TYPE,
                OrganizationStrategy.EXTENSION,
                OrganizationStrategy.SIZE,
            ),
            presets.map { it.options.strategy },
        )
        assertTrue(presets.all { preset ->
            preset.options.action == OrganizationAction.MOVE &&
                !preset.options.recursive &&
                !preset.options.preserveStructure
        })
    }
}
