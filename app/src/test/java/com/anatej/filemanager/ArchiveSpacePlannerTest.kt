package com.anatej.filemanager

import com.anatej.filemanager.core.ArchiveEntry
import com.anatej.filemanager.core.ArchiveManager
import com.anatej.filemanager.core.ArchiveSpacePlanner
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ArchiveSpacePlannerTest {

    private fun tempDir(): File = Files.createTempDirectory("anatej-space").toFile()

    private fun entry(name: String, size: Long, compressed: Long, dir: Boolean = false) =
        ArchiveEntry(name = name, size = size, compressedSize = compressed, isDirectory = dir)

    private fun writeZip(file: File, entries: Map<String, String>) {
        ZipOutputStream(file.outputStream()).use { zip ->
            entries.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray())
                zip.closeEntry()
            }
        }
    }

    @Test
    fun `normal extraction requires extracted bytes plus safety margin`() {
        val fits = ArchiveSpacePlanner.plan(
            archiveSize = 1_000L,
            extractedBytes = 5_000L,
            freeBytes = 5_500L,
            safetyMarginBytes = 500L,
        )
        assertTrue(fits.fitsNormal)
        assertEquals(0L, fits.neededMoreBytes)

        val short = ArchiveSpacePlanner.plan(
            archiveSize = 1_000L,
            extractedBytes = 5_000L,
            freeBytes = 5_200L,
            safetyMarginBytes = 500L,
        )
        assertFalse(short.fitsNormal)
        assertEquals(300L, short.neededMoreBytes)
    }

    @Test
    fun `high compression ratio is flagged`() {
        val plan = ArchiveSpacePlanner.plan(
            archiveSize = 100L,
            extractedBytes = 20_000L,
            freeBytes = 100_000L,
            safetyMarginBytes = 1_000L,
        )
        assertTrue(plan.highCompressionRatio)
    }

    @Test
    fun `space saving plan is gated by zip and batch availability`() {
        val entries = listOf(entry("a.bin", 60L, 20L), entry("b.bin", 60L, 20L))
        val disabled = ArchiveSpacePlanner.plan(
            archiveSize = 50L,
            extractedBytes = 120L,
            freeBytes = 60L,
            safetyMarginBytes = 10L,
            zipEntries = entries,
            allowSpaceSaving = false,
        )
        assertFalse(disabled.fitsNormal)
        assertFalse(disabled.canSpaceSaving)

        val enabled = ArchiveSpacePlanner.plan(
            archiveSize = 50L,
            extractedBytes = 120L,
            freeBytes = 100L,
            safetyMarginBytes = 10L,
            zipEntries = entries,
            allowSpaceSaving = true,
        )
        assertTrue(enabled.canSpaceSaving)
    }

    @Test
    fun `batch selection leaves room for rewritten remaining archive`() {
        val entries = listOf(
            entry("folder/", 0L, 0L, dir = true),
            entry("a.bin", 40L, 10L),
            entry("b.bin", 80L, 20L),
        )
        val batch = ArchiveSpacePlanner.selectZipBatch(
            entries = entries,
            archiveSize = 40L,
            freeBytes = 100L,
            safetyMarginBytes = 10L,
        )
        assertEquals(listOf("a.bin"), batch.map { it.name })
    }

    @Test
    fun `batch selection takes everything when the full extraction fits`() {
        val entries = listOf(entry("a.bin", 40L, 10L), entry("b.bin", 50L, 20L))
        val batch = ArchiveSpacePlanner.selectZipBatch(
            entries = entries,
            archiveSize = 40L,
            freeBytes = 500L,
            safetyMarginBytes = 10L,
        )
        assertEquals(listOf("a.bin", "b.bin"), batch.map { it.name })
    }

    @Test
    fun `selective zip extraction and rewrite keep remaining entries valid`() {
        val dir = tempDir()
        val archive = File(dir, "sample.zip")
        writeZip(archive, linkedMapOf("a.txt" to "alpha", "b.txt" to "beta", "c.txt" to "gamma"))

        val out = File(dir, "out")
        val extracted = ArchiveManager.extractZipEntries(archive, out, setOf("a.txt", "c.txt"))
        assertTrue(extracted.isSuccess)
        assertEquals(2, extracted.getOrThrow())
        assertEquals("alpha", File(out, "a.txt").readText())
        assertEquals("gamma", File(out, "c.txt").readText())
        assertFalse(File(out, "b.txt").exists())

        val rewritten = File(dir, "rewritten.zip")
        val remaining = ArchiveManager.rewriteZipWithout(archive, setOf("a.txt", "c.txt"), rewritten)
        assertTrue(remaining.isSuccess)
        assertEquals(1, remaining.getOrThrow())
        val listing = ArchiveManager.list(rewritten)
        assertEquals(listOf("b.txt"), listing.entries.filterNot { it.isDirectory }.map { it.name })

        val remainingOut = File(dir, "remaining")
        assertEquals(1, ArchiveManager.extract(rewritten, remainingOut).getOrThrow())
        assertEquals("beta", File(remainingOut, "b.txt").readText())
    }
}
