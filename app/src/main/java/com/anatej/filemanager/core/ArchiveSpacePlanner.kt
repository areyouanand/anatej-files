package com.anatej.filemanager.core

import kotlin.math.min

data class ExtractionSpacePlan(
    val archiveSize: Long,
    val extractedBytes: Long?,
    val freeBytes: Long,
    val safetyMarginBytes: Long,
    val fitsNormal: Boolean,
    val canSpaceSaving: Boolean,
    val highCompressionRatio: Boolean,
    val neededMoreBytes: Long,
)

object ArchiveSpacePlanner {
    private const val MiB = 1024L * 1024L
    const val HIGH_COMPRESSION_RATIO = 100f

    fun safetyMargin(extractedBytes: Long?): Long {
        if (extractedBytes == null || extractedBytes <= 0L) return 64L * MiB
        return maxOf(16L * MiB, min(256L * MiB, extractedBytes / 50L))
    }

    fun plan(
        archiveSize: Long,
        extractedBytes: Long?,
        freeBytes: Long,
        safetyMarginBytes: Long = safetyMargin(extractedBytes),
        zipEntries: List<ArchiveEntry>? = null,
        allowSpaceSaving: Boolean = false,
    ): ExtractionSpacePlan {
        val safeFree = freeBytes.coerceAtLeast(0L)
        val needed = extractedBytes?.let { (it + safetyMarginBytes).coerceAtLeast(0L) }
        val fitsNormal = extractedBytes == null || safeFree >= needed!!
        val ratio = if (archiveSize > 0L && extractedBytes != null) {
            extractedBytes.toFloat() / archiveSize.toFloat()
        } else null
        val canSpaceSaving = allowSpaceSaving && extractedBytes != null && zipEntries != null &&
            selectZipBatch(zipEntries, archiveSize, safeFree, safetyMarginBytes).isNotEmpty()
        return ExtractionSpacePlan(
            archiveSize = archiveSize.coerceAtLeast(0L),
            extractedBytes = extractedBytes,
            freeBytes = safeFree,
            safetyMarginBytes = safetyMarginBytes,
            fitsNormal = fitsNormal,
            canSpaceSaving = canSpaceSaving,
            highCompressionRatio = ratio != null && ratio >= HIGH_COMPRESSION_RATIO,
            neededMoreBytes = if (needed != null && needed > safeFree) needed - safeFree else 0L,
        )
    }

    /**
     * Selects a batch of ZIP entries that can be extracted while still leaving
     * room to write the rewritten archive containing the remaining entries.
     * When the whole remainder fits, no rewrite temp is needed and the archive
     * can be removed after extraction.
     */
    fun selectZipBatch(
        entries: List<ArchiveEntry>,
        archiveSize: Long,
        freeBytes: Long,
        safetyMarginBytes: Long,
    ): List<ArchiveEntry> {
        if (entries.isEmpty()) return emptyList()
        val available = freeBytes - safetyMarginBytes
        if (available <= 0L) return emptyList()

        val files = entries.filterNot { it.isDirectory }
        if (files.isEmpty()) return emptyList()
        val totalUncompressed = files.sumOf { it.size.coerceAtLeast(0L) }
        if (totalUncompressed <= available) return files

        val selected = mutableListOf<ArchiveEntry>()
        var selectedBytes = 0L
        var selectedCompressed = 0L
        for (entry in files) {
            val size = entry.size.coerceAtLeast(0L)
            val compressed = entry.compressedSize.coerceAtLeast(0L)
            val nextBytes = selectedBytes + size
            val nextCompressed = selectedCompressed + compressed
            val remainingArchiveCopy = (archiveSize - nextCompressed).coerceAtLeast(0L)
            if (nextBytes + remainingArchiveCopy <= available) {
                selected += entry
                selectedBytes = nextBytes
                selectedCompressed = nextCompressed
            }
        }
        return selected
    }
}
