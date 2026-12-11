package com.anatej.filemanager

import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.resolveMergeChildName
import org.junit.Assert.assertEquals
import org.junit.Test

class FileOpsMergeTest {
    private fun entry(name: String, directory: Boolean) = FileEntry(
        name = name,
        location = Location.Local("/storage/$name"),
        isDirectory = directory,
    )

    @Test
    fun mergeReusesDirectoriesButNeverOverwritesFiles() {
        assertEquals("Docs", resolveMergeChildName("Docs", true, entry("Docs", true)) { "$it (1)" })
        assertEquals("report.txt (1)", resolveMergeChildName("report.txt", false, entry("report.txt", false)) { "$it (1)" })
        assertEquals("new.txt", resolveMergeChildName(null, false, entry("new.txt", false)) { "$it (1)" })
    }

    @Test
    fun typeChangesDuringMergeGetASeparateName() {
        assertEquals("Assets (1)", resolveMergeChildName("Assets", false, entry("Assets", true)) { "$it (1)" })
        assertEquals("notes.txt (1)", resolveMergeChildName("notes.txt", true, entry("notes.txt", false)) { "$it (1)" })
    }
}
