package com.anatej.filemanager

import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.SearchEngine
import com.anatej.filemanager.core.SearchFilters
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SearchEngineTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun filenameSearchFindsNestedFilesAndDirectories() = runBlocking {
        val root = temp.newFolder("root")
        File(root, "nested").mkdirs()
        File(root, "nested/report.txt").writeText("report")
        File(root, "other.bin").writeText("other")

        val results = SearchEngine.search(root, "report")

        assertEquals(1, results.size)
        assertEquals("report.txt", results.single().entry.name)
        assertNull(results.single().snippet)
    }

    @Test
    fun contentSearchReturnsHighlightableSnippet() = runBlocking {
        val root = temp.newFolder("content")
        File(root, "notes.md").writeText("A long prefix before the Needle and some suffix")

        val results = SearchEngine.search(root, "needle", searchContent = true)

        val match = results.single()
        assertEquals("notes.md", match.entry.name)
        assertNotNull(match.snippet)
        assertTrue(match.snippet!!.contains("Needle"))
    }

    @Test
    fun filtersAndResultCapAreApplied() = runBlocking {
        val root = temp.newFolder("filters")
        File(root, "one.jpg").writeText("one")
        File(root, "two.jpg").writeText("two")
        File(root, "three.txt").writeText("three")

        val images = SearchEngine.search(root, "", filters = SearchFilters(kinds = setOf(EntryKind.IMAGE)))
        assertTrue(images.isEmpty()) // blank queries never scan the device

        val matches = SearchEngine.search(root, "o", filters = SearchFilters(kinds = setOf(EntryKind.IMAGE)))
        assertEquals(2, matches.size)
        assertTrue(matches.all { it.entry.kind == EntryKind.IMAGE })

        val capped = SearchEngine.search(root, "o", maxResults = 1)
        assertEquals(1, capped.size)
    }
}
