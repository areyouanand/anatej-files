package com.anatej.filemanager

import com.anatej.filemanager.core.RootShell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RootShellTest {

    @Test
    fun `toybox listing parses files folders and links`() {
        val listing = """
            total 24
            drwxr-xr-x 2 root root 4096 2024-01-02 03:04 Pictures
            -rw-r--r-- 1 root root 1234 2024-01-02 03:05 note.txt
            lrwxrwxrwx 1 root root 4 2024-01-02 03:06 link -> /data
            -rw-r--r-- 1 root root u:object_r:system_file:s0 99 2024-01-02 03:07 context.bin
            -rw-r--r-- 1 root root 10 2024-01-02 03:08 .secret
            -rw-r--r-- 1 root root 5 Jan  2 03:09 old.txt
        """.trimIndent()

        val entries = RootShell.parseListing("/data", listing)
        assertEquals(6, entries.size)
        assertTrue(entries.first { it.name == "Pictures" }.isDirectory)
        assertEquals(1234L, entries.first { it.name == "note.txt" }.size)
        assertEquals("link", entries.first { it.name == "link" }.name)
        assertFalse(entries.first { it.name == "link" }.isDirectory)
        assertEquals(99L, entries.first { it.name == "context.bin" }.size)
        assertTrue(entries.first { it.name == ".secret" }.isHidden)
        assertTrue(entries.any { it.name == "old.txt" })
        assertTrue(entries.all { it.location.key.startsWith("root:/data/") })
    }

    @Test
    fun `root directory children have a single slash`() {
        val entries = RootShell.parseListing(
            "/",
            "-rw-r--r-- 1 root root 1 2024-01-02 03:05 init.rc",
        )
        assertEquals(1, entries.size)
        assertEquals("/init.rc", (entries.first().location as com.anatej.filemanager.core.Location.Root).path)
    }

    @Test
    fun `permission bits are reflected in read and write flags`() {
        val entries = RootShell.parseListing(
            "/data",
            listOf(
                "-rw-r--r-- 1 root root 1 2024-01-02 03:05 readable.txt",
                "---------- 1 root root 1 2024-01-02 03:05 locked.txt",
            ).joinToString("\n"),
        )
        assertTrue(entries.first { it.name == "readable.txt" }.isReadable)
        assertFalse(entries.first { it.name == "locked.txt" }.isReadable)
        assertFalse(entries.first { it.name == "locked.txt" }.isWritable)
    }

    @Test
    fun `garbage lines are ignored`() {
        val entries = RootShell.parseListing(
            "/data",
            "total 0\nnot a listing at all\n\n-rw-r--r-- 1 root root 1 2024-01-02 03:05 ok.txt",
        )
        assertEquals(1, entries.size)
        assertEquals("ok.txt", entries.first().name)
    }
}
