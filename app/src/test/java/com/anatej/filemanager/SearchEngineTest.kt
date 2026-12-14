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
import java.util.zip.GZIPOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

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

    @Test
    fun globPatternsMatchWholeNamesCaseInsensitively() = runBlocking {
        val root = temp.newFolder("glob")
        File(root, "photo.JPG").writeText("photo")
        File(root, "report-12.pdf").writeText("a")
        File(root, "report-ab.pdf").writeText("b")
        File(root, "report-123.pdf").writeText("c")
        File(root, "notes.txt").writeText("notes")

        val jpgs = SearchEngine.search(root, "*.jpg").map { it.entry.name }
        assertEquals(listOf("photo.JPG"), jpgs)

        val reports = SearchEngine.search(root, "report-??.pdf").map { it.entry.name }
        assertEquals(setOf("report-12.pdf", "report-ab.pdf"), reports.toSet())

        // Queries without wildcards keep the old substring behavior.
        val substring = SearchEngine.search(root, "12").map { it.entry.name }
        assertEquals(setOf("report-12.pdf", "report-123.pdf"), substring.toSet())
    }

    @Test
    fun regexSearchMatchesNamesAndContent() = runBlocking {
        val root = temp.newFolder("regex")
        File(root, "report-12.pdf").writeText("x")
        File(root, "report-123.pdf").writeText("x")
        File(root, "notes.md").writeText("alpha Needle beta")

        val names = SearchEngine.search(root, """^report-\d{2}\.pdf$""", useRegex = true)
            .map { it.entry.name }
        assertEquals(listOf("report-12.pdf"), names)

        val content = SearchEngine.search(root, "needl[e]", searchContent = true, useRegex = true)
        val match = content.single()
        assertEquals("notes.md", match.entry.name)
        assertNotNull(match.snippet)
        assertTrue(match.snippet!!.contains("Needle"))

        assertTrue(SearchEngine.search(root, "[", useRegex = true).isEmpty())
    }

    @Test
    fun exclusionsSkipPathsNamesGlobsAndTraversal() = runBlocking {
        val root = temp.newFolder("exclude")
        File(root, "keep.txt").writeText("keep")
        File(root, "ignored").mkdirs()
        File(root, "ignored/hidden.txt").writeText("hidden")
        File(root, "visible").mkdirs()
        File(root, "visible/hidden.txt").writeText("hidden")
        File(root, "nested").mkdirs()
        File(root, "nested/keep2.txt").writeText("keep")
        File(root, "nested/secret.txt").writeText("secret")
        File(root, "nested/cache.tmp").writeText("cache")
        File(root, "notes.log").writeText("log")

        val hiddenMatches = SearchEngine.search(
            root,
            "hidden",
            excludePaths = setOf(File(root, "ignored").absolutePath),
        )
        assertEquals(1, hiddenMatches.size)
        assertEquals("hidden.txt", hiddenMatches.single().entry.name)
        val hiddenPath = (hiddenMatches.single().entry.location as com.anatej.filemanager.core.Location.Local)
            .path.replace('\\', '/')
        assertTrue(hiddenPath.contains("/visible/"))

        val byName = SearchEngine.search(
            root,
            "keep",
            excludePaths = setOf("keep.txt"),
        ).map { it.entry.name }
        assertEquals(listOf("keep2.txt"), byName)

        assertTrue(SearchEngine.search(
            root,
            "secret",
            excludePaths = setOf("nested/secret.txt"),
        ).isEmpty())

        assertTrue(SearchEngine.search(root, "notes", excludeGlobs = setOf("*.log")).isEmpty())
        assertTrue(SearchEngine.search(root, "cache", excludeGlobs = setOf("**/cache.tmp")).isEmpty())
    }

    @Test
    fun archiveSearchIsOptInAndFindsTextEntries() = runBlocking {
        val root = temp.newFolder("archives")

        ZipOutputStream(File(root, "bundle.zip").outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("docs/notes.txt"))
            zip.write("alpha Needle in zip omega".toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("image.bin"))
            zip.write("Needle in binary ignored".toByteArray())
            zip.closeEntry()
        }
        GZIPOutputStream(File(root, "plain.txt.gz").outputStream()).use { gz ->
            gz.write("gzip Needle content".toByteArray())
        }
        writeTar(
            File(root, "bundle.tar"),
            listOf("a/readme.md" to "tar Needle content".toByteArray()),
        )

        assertTrue(
            SearchEngine.search(root, "Needle", searchContent = true).isEmpty(),
        )

        val matches = SearchEngine.search(
            root,
            "Needle",
            searchContent = true,
            searchArchives = true,
        )
        assertEquals(3, matches.size)

        val zipMatch = matches.single { it.entry.name == "bundle.zip" }
        val zipSnippet = zipMatch.snippet!!
        assertTrue(zipSnippet.contains("Needle"))
        assertTrue(zipSnippet.contains("docs/notes.txt"))

        val gzipMatch = matches.single { it.entry.name == "plain.txt.gz" }
        assertTrue(gzipMatch.snippet!!.contains("gzip Needle content"))

        val tarMatch = matches.single { it.entry.name == "bundle.tar" }
        assertTrue(tarMatch.snippet!!.contains("Needle"))
        assertTrue(tarMatch.snippet!!.contains("a/readme.md"))
    }

    @Test
    fun existingCallShapeWithTrailingProgressLambdaStillWorks() = runBlocking {
        val root = temp.newFolder("compat")
        File(root, "report.txt").writeText("report")
        val progress = mutableListOf<String>()

        val results = SearchEngine.search(root, "report", false, SearchFilters(), 500) {
            progress += it
        }

        assertEquals(1, results.size)
        assertEquals("report.txt", results.single().entry.name)
        assertTrue(progress.isNotEmpty())
        assertEquals("", progress.last())
    }

    private fun writeTar(file: File, entries: List<Pair<String, ByteArray>>) {
        file.outputStream().use { out ->
            for ((name, data) in entries) {
                val header = ByteArray(512)
                val nameBytes = name.toByteArray(Charsets.UTF_8)
                System.arraycopy(nameBytes, 0, header, 0, minOf(nameBytes.size, 100))
                writeOctal(header, 100, 8, 420L)
                writeOctal(header, 108, 8, 0L)
                writeOctal(header, 116, 8, 0L)
                writeOctal(header, 124, 12, data.size.toLong())
                writeOctal(header, 136, 12, 0L)
                for (i in 148 until 156) header[i] = ' '.code.toByte()
                header[156] = '0'.code.toByte()
                "ustar".toByteArray().copyInto(header, 257)
                header[263] = '0'.code.toByte()
                header[264] = '0'.code.toByte()
                var checksum = 0
                for (b in header) checksum += b.toInt() and 0xFF
                writeOctal(header, 148, 7, checksum.toLong())
                header[155] = ' '.code.toByte()
                out.write(header)
                out.write(data)
                val pad = (512 - (data.size % 512)) % 512
                if (pad > 0) out.write(ByteArray(pad))
            }
            out.write(ByteArray(1024))
        }
    }

    private fun writeOctal(header: ByteArray, offset: Int, length: Int, value: Long) {
        val text = value.toString(8).padStart(length - 1, '0').takeLast(length - 1)
        for (i in 0 until length - 1) {
            header[offset + i] = text[i].code.toByte()
        }
        header[offset + length - 1] = 0
    }
}
