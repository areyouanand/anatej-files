package com.anatej.filemanager

import com.anatej.filemanager.core.ArchiveManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ArchiveManagerTest {

    private fun tempDir(): File = Files.createTempDirectory("anatej-archive").toFile()

    @Test
    fun `zip create list and extract round trip`() {
        val directory = tempDir()
        val source = File(directory, "source").apply { mkdirs() }
        File(source, "a.txt").writeText("alpha")
        val nested = File(source, "sub").apply { mkdirs() }
        File(nested, "b.txt").writeText("beta")

        val archive = File(directory, "test.zip")
        val created = ArchiveManager.createZip(listOf(source), archive)
        assertTrue(created.isSuccess)
        assertEquals(2, created.getOrThrow())

        val listing = ArchiveManager.list(archive)
        assertEquals(2, listing.entries.count { !it.isDirectory })
        assertTrue(listing.entries.any { it.name.endsWith("a.txt") })
        assertTrue(listing.entries.any { it.name.endsWith("b.txt") })

        val destination = File(directory, "out")
        val extracted = ArchiveManager.extract(archive, destination)
        assertTrue(extracted.isSuccess)
        assertTrue(File(destination, "source/a.txt").readText() == "alpha")
        assertTrue(File(destination, "source/sub/b.txt").readText() == "beta")
    }

    @Test
    fun `zip slip entries are ignored`() {
        val directory = tempDir()
        val archive = File(directory, "evil.zip")
        ZipOutputStream(archive.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("../escape.txt"))
            zip.write("bad".toByteArray())
            zip.closeEntry()
        }
        val destination = File(directory, "safe/out")
        val result = ArchiveManager.extract(archive, destination)
        assertTrue(result.isSuccess)
        assertEquals(0, result.getOrThrow())
        assertFalse(File(directory, "safe/escape.txt").exists())
        assertFalse(File(directory, "escape.txt").exists())
    }

    @Test
    fun `gzip single stream is listed and extracted`() {
        val directory = tempDir()
        val archive = File(directory, "notes.txt.gz")
        GZIPOutputStream(archive.outputStream()).use { gzip ->
            gzip.write("compressed text".toByteArray())
        }
        val listing = ArchiveManager.list(archive)
        assertEquals(1, listing.entries.size)
        assertEquals("notes.txt", listing.entries.first().name)

        val destination = File(directory, "out")
        assertTrue(ArchiveManager.extract(archive, destination).isSuccess)
        assertEquals("compressed text", File(destination, "notes.txt").readText())
    }

    @Test
    fun `suggested name strips compound suffixes`() {
        assertEquals("backup", ArchiveManager.suggestedExtractName(File("backup.tar.gz")))
        assertEquals("photos", ArchiveManager.suggestedExtractName(File("photos.zip")))
        assertEquals("data", ArchiveManager.suggestedExtractName(File("data.7z")))
    }

    @Test
    fun `archive detection covers common formats`() {
        assertTrue(ArchiveManager.isArchive("a.zip"))
        assertTrue(ArchiveManager.isArchive("a.TAR.GZ"))
        assertTrue(ArchiveManager.isArchive("a.7z"))
        assertTrue(ArchiveManager.isArchive("a.rar"))
        assertFalse(ArchiveManager.isArchive("a.txt"))
    }
}
