package com.anatej.filemanager

import com.anatej.filemanager.core.DuplicateDetector
import com.anatej.filemanager.core.EmptyFolderFinder
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.LargeFileFinder
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.OldFileFinder
import com.anatej.filemanager.core.kindFor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CleanupToolsTest {

    @get:Rule
    val temp = TemporaryFolder()

    private fun file(path: String, content: String = "x", modified: Long? = null): File {
        val file = File(temp.root, path)
        file.parentFile?.mkdirs()
        file.writeText(content)
        if (modified != null) file.setLastModified(modified)
        return file
    }

    private fun dir(path: String): File {
        val directory = File(temp.root, path)
        directory.mkdirs()
        return directory
    }

    @Test
    fun duplicateDetectionGroupsByContentAndIgnoresSameSizeDifferentContent() = runBlocking {
        val a = file("a.txt", "same-content")
        val b = file("nested/b.txt", "same-content")
        val c = file("c.txt", "diff-content")
        val d = file("d.txt", "diff-content")

        val groups = DuplicateDetector.find(temp.root)

        assertEquals(2, groups.size)
        val sameGroup = groups.single { group -> group.files.any { it.name == "a.txt" } }
        val diffGroup = groups.single { group -> group.files.any { it.name == "c.txt" } }
        assertEquals("same-content".length.toLong(), sameGroup.size)
        assertEquals(listOf(a.absolutePath, b.absolutePath), sameGroup.files.map { (it.location as Location.Local).path })
        assertTrue(sameGroup.files.all { it.kind == EntryKind.TEXT && !it.isDirectory })
        assertEquals(listOf(c.absolutePath, d.absolutePath), diffGroup.files.map { (it.location as Location.Local).path })
        assertTrue(groups.all { it.hash.length == 64 })
        assertTrue(groups.map { it.hash }.toSet().size == 2)
    }

    @Test
    fun sameSizeDifferentContentProducesNoDuplicates() = runBlocking {
        file("one.bin", "aaa")
        file("two.bin", "bbb")

        assertTrue(DuplicateDetector.find(temp.root).isEmpty())
    }

    @Test
    fun duplicateDetectionHonorsMinSizeHiddenAndMaxFiles() = runBlocking {
        file("e1.txt", "")
        file("e2.txt", "")
        file(".hidden.txt", "abc")
        file("visible.txt", "abc")
        file("dir1/x.txt", "abc")
        file("dir2/x.txt", "abc")

        assertTrue(DuplicateDetector.find(temp.root, minSizeBytes = 10).isEmpty())

        val visible = DuplicateDetector.find(temp.root, includeHidden = false)
        assertTrue(visible.single().files.none { it.isHidden })

        val withHidden = DuplicateDetector.find(temp.root, includeHidden = true)
        assertTrue(withHidden.any { group -> group.files.any { it.isHidden } })

        val bounded = DuplicateDetector.find(temp.root, includeHidden = true, maxFiles = 2)
        assertTrue(bounded.all { it.files.size <= 2 })
        assertTrue(DuplicateDetector.find(temp.root, maxFiles = 1).isEmpty())
    }

    @Test
    fun duplicateDetectionHandlesMissingAndEmptyRoot() = runBlocking {
        assertTrue(DuplicateDetector.find(File(temp.root, "missing")).isEmpty())
        val empty = dir("empty")
        assertTrue(DuplicateDetector.find(empty).isEmpty())
    }

    @Test
    fun emptyFolderFinderFindsNestedEmptyFoldersButNotRoot() = runBlocking {
        val root = temp.root
        val emptyA = dir("emptyA")
        val branch = dir("branch")
        val emptyB = dir("branch/emptyB")
        val occupied = dir("occupied")
        file("occupied/file.txt", "data")

        val result = EmptyFolderFinder.find(root)
        val paths = result.map { (it.location as Location.Local).path }.toSet()

        assertEquals(setOf(emptyA.absolutePath, emptyB.absolutePath), paths)
        assertTrue(result.all { it.isDirectory && it.kind == EntryKind.FOLDER })
        assertTrue(result.none { (it.location as Location.Local).path == root.absolutePath })
        assertTrue(branch.exists() && occupied.exists())
    }

    @Test
    fun emptyFolderFinderHandlesHiddenFoldersAndBoundedTraversal() = runBlocking {
        dir(".hiddenEmpty")
        dir("visible/empty")

        val visible = EmptyFolderFinder.find(temp.root)
        assertEquals(listOf("empty"), visible.map { it.name })

        val withHidden = EmptyFolderFinder.find(temp.root, includeHidden = true)
        assertEquals(setOf(".hiddenEmpty", "empty"), withHidden.map { it.name }.toSet())

        val limited = EmptyFolderFinder.find(temp.root, includeHidden = true, maxFolders = 2)
        assertTrue(limited.size <= 2)
        assertTrue(EmptyFolderFinder.find(File(temp.root, "nope")).isEmpty())
    }

    @Test
    fun largeFileFinderFiltersSortsAndLimits() = runBlocking {
        val small = file("small.bin", "a".repeat(10))
        val medium = file("medium.bin", "b".repeat(100))
        val big = file("nested/big.bin", "c".repeat(300))
        file(".hidden.bin", "h".repeat(500))

        val all = LargeFileFinder.largeFiles(temp.root, minBytes = 50, limit = 10)
        assertEquals(listOf(big.absolutePath, medium.absolutePath), all.map { (it.location as Location.Local).path })
        assertTrue(all.first().size == 300L)

        val topOne = LargeFileFinder.largeFiles(temp.root, minBytes = 0, limit = 1)
        assertEquals(1, topOne.size)
        assertEquals(300L, topOne.single().size)

        val withHidden = LargeFileFinder.largeFiles(temp.root, minBytes = 400, includeHidden = true)
        assertEquals(listOf(".hidden.bin"), withHidden.map { it.name })

        assertTrue(LargeFileFinder.largeFiles(temp.root, minBytes = 1000).isEmpty())
        assertTrue(LargeFileFinder.largeFiles(temp.root, minBytes = 0, limit = 0).isEmpty())
        assertTrue(small.exists())
    }

    @Test
    fun oldFileFinderFiltersByAgeAndExcludesDirectoriesAndSortsOldestFirst() {
        val now = 1_000_000_000L
        fun entry(name: String, modified: Long, directory: Boolean = false) = FileEntry(
            name = name,
            location = Location.Local("/tmp/$name"),
            isDirectory = directory,
            size = if (directory) 0 else 10,
            lastModified = modified,
            kind = kindFor(name, directory),
        )
        val entries = listOf(
            entry("fresh.txt", now - 1_000),
            entry("old.txt", now - 10_000),
            entry("older.txt", now - 50_000),
            entry("boundary.txt", now - 5_000),
            entry("dir", now - 99_000, directory = true),
        )

        val old = OldFileFinder.oldFiles(entries, olderThanMillis = 5_000, now = now)
        assertEquals(listOf("older.txt", "old.txt"), old.map { it.name })

        val includingDirs = OldFileFinder.oldFiles(entries, olderThanMillis = 5_000, now = now, includeDirectories = true)
        assertEquals(listOf("dir", "older.txt", "old.txt"), includingDirs.map { it.name })

        assertTrue(OldFileFinder.oldFiles(entries, olderThanMillis = 1_000_000, now = now).isEmpty())
    }
}
