package com.anatej.filemanager

import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.SortMode
import com.anatej.filemanager.core.SortSpec
import com.anatej.filemanager.core.breadcrumbs
import com.anatej.filemanager.core.childPath
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.core.formatCount
import com.anatej.filemanager.core.kindFor
import com.anatej.filemanager.core.parentPath
import com.anatej.filemanager.core.sortEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {

    private fun entry(
        name: String,
        directory: Boolean = false,
        size: Long = 0,
        modified: Long = 0,
    ) = FileEntry(
        name = name,
        location = Location.Local("/tmp/$name"),
        isDirectory = directory,
        size = size,
        lastModified = modified,
        kind = kindFor(name, directory),
    )

    @Test
    fun `byte formatting handles boundaries`() {
        assertEquals("0 B", formatBytes(0))
        assertEquals("1023 B", formatBytes(1023))
        assertEquals("1.0 KB", formatBytes(1024))
        assertEquals("1.5 KB", formatBytes(1536))
        assertEquals("2.0 MB", formatBytes(2L * 1024 * 1024))
        assertEquals("—", formatBytes(-1))
    }

    @Test
    fun `count formatting is singular for one`() {
        assertEquals("1 item", formatCount(1))
        assertEquals("2 items", formatCount(2))
        assertEquals("0 items", formatCount(0))
    }

    @Test
    fun `directories sort before files`() {
        val entries = listOf(
            entry("z.txt"),
            entry("Folder", directory = true),
            entry("a.txt"),
            entry("B Folder", directory = true),
        )
        val sorted = sortEntries(entries, SortSpec(mode = SortMode.NAME, ascending = true))
        assertEquals(listOf("B Folder", "Folder", "a.txt", "z.txt"), sorted.map { it.name })
    }

    @Test
    fun `foldersFirst can be disabled`() {
        val entries = listOf(entry("z.txt"), entry("A", directory = true))
        val sorted = sortEntries(entries, SortSpec(foldersFirst = false))
        assertEquals(listOf("A", "z.txt"), sorted.map { it.name })
    }

    @Test
    fun `sort by size and date is stable`() {
        val entries = listOf(
            entry("small", size = 5, modified = 3),
            entry("large", size = 500, modified = 1),
            entry("medium", size = 50, modified = 2),
        )
        assertEquals(
            listOf("large", "medium", "small"),
            sortEntries(entries, SortSpec(SortMode.SIZE, ascending = false)).map { it.name },
        )
        assertEquals(
            listOf("large", "medium", "small"),
            sortEntries(entries, SortSpec(SortMode.DATE, ascending = true)).map { it.name },
        )
    }

    @Test
    fun `path helpers clamp at the filesystem root`() {
        assertEquals("/", parentPath("/"))
        assertEquals("/", parentPath("/data"))
        assertEquals("/data", parentPath("/data/app"))
        assertEquals("/data", parentPath("/data/app/"))
        assertEquals("/a/b", childPath("/a", "b"))
        assertEquals("/b", childPath("/", "b"))
    }

    @Test
    fun `breadcrumbs keep tokens and labels`() {
        val crumbs = breadcrumbs("/storage/emulated/0/Download")
        assertEquals(4, crumbs.size)
        assertEquals("/storage" to "storage", crumbs.first())
        assertEquals("/storage/emulated/0/Download" to "Download", crumbs.last())
        assertEquals(listOf("/" to "Root"), breadcrumbs("/"))
    }

    @Test
    fun `file kinds are detected from extensions`() {
        assertEquals(EntryKind.FOLDER, kindFor("Pictures", true))
        assertEquals(EntryKind.IMAGE, kindFor("a.JPG", false))
        assertEquals(EntryKind.VIDEO, kindFor("a.mkv", false))
        assertEquals(EntryKind.AUDIO, kindFor("a.flac", false))
        assertEquals(EntryKind.DOCUMENT, kindFor("a.pdf", false))
        assertEquals(EntryKind.ARCHIVE, kindFor("a.tar.gz", false))
        assertEquals(EntryKind.APK, kindFor("a.apk", false))
        assertEquals(EntryKind.TEXT, kindFor("a.kt", false))
        assertEquals(EntryKind.OTHER, kindFor("a.bin", false))
    }

    @Test
    fun `location keys round trip`() {
        val local = Location.Local("/storage/emulated/0")
        assertEquals(local, Location.fromKey(local.key))

        val root = Location.Root("/data/local/tmp")
        assertEquals(root, Location.fromKey(root.key))

        val saf = Location.Saf("content://tree/1", "Drive", "folder/sub")
        val restored = Location.fromKey(saf.key) as Location.Saf
        assertEquals("content://tree/1", restored.treeUri)
        assertEquals("folder/sub", restored.relativePath)
    }

    @Test
    fun `unknown location keys return null`() {
        assertNull(Location.fromKey("https://example.com"))
        assertNull(Location.fromKey(""))
    }

    @Test
    fun `display extension is uppercase`() {
        assertEquals("JPG", entry("photo.jpg").displayExtension)
        assertEquals("Folder", entry("Pictures", directory = true).displayExtension)
        assertEquals("File", entry("noextension").displayExtension)
    }

    @Test
    fun `selection keys are location based`() {
        val a = entry("a.txt")
        val b = entry("a.txt")
        assertTrue(a.location.key == b.location.key)
        assertFalse(a.location.key == entry("b.txt").location.key)
    }
}
