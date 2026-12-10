package com.anatej.filemanager

import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.SearchFilters
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchFiltersTest {
    private fun entry(
        kind: EntryKind,
        size: Long = 0L,
        modified: Long = 0L,
        directory: Boolean = false,
    ) = FileEntry(
        name = "sample",
        location = Location.Local("/storage/sample"),
        isDirectory = directory,
        size = size,
        lastModified = modified,
        kind = kind,
    )

    @Test
    fun emptyFiltersMatchEverything() {
        assertTrue(SearchFilters().matches(entry(EntryKind.IMAGE)))
        assertTrue(SearchFilters().active.not())
    }

    @Test
    fun typeFilterTogglesAndMatchesOnlySelectedKinds() {
        val filters = SearchFilters().withKind(EntryKind.IMAGE)
        assertTrue(filters.active)
        assertTrue(filters.matches(entry(EntryKind.IMAGE)))
        assertFalse(filters.matches(entry(EntryKind.VIDEO)))
        assertFalse(filters.withKind(EntryKind.IMAGE).withKind(EntryKind.VIDEO).matches(entry(EntryKind.AUDIO)))
    }

    @Test
    fun dateAndSizeConstraintsAreCombined() {
        val filters = SearchFilters(modifiedAfter = 1_000L, minSizeBytes = 5_000L)
        assertTrue(filters.matches(entry(EntryKind.DOCUMENT, size = 6_000L, modified = 2_000L)))
        assertFalse(filters.matches(entry(EntryKind.DOCUMENT, size = 4_000L, modified = 2_000L)))
        assertFalse(filters.matches(entry(EntryKind.DOCUMENT, size = 6_000L, modified = 999L)))
        assertTrue(filters.matches(entry(EntryKind.FOLDER, modified = 2_000L, directory = true)))
    }
}
