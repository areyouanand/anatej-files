package com.anatej.filemanager

import com.anatej.filemanager.core.OperationProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OperationProgressTest {
    @Test
    fun itemAndByteFractionsAreClamped() {
        val progress = OperationProgress(
            current = 5,
            total = 10,
            name = "large.bin",
            bytesCopied = 2_000L,
            bytesTotal = 4_000L,
            fileBytesCopied = 3_000L,
            fileBytesTotal = 2_000L,
        )
        assertEquals(0.5f, progress.fraction, 0.001f)
        assertEquals(0.5f, progress.byteFraction!!, 0.001f)
        assertEquals(1f, progress.fileByteFraction!!, 0.001f)
    }

    @Test
    fun unknownByteTotalsDoNotShowMisleadingProgress() {
        val progress = OperationProgress(current = 1, total = 2, name = "folder")
        assertNull(progress.byteFraction)
        assertNull(progress.fileByteFraction)
        assertEquals(0.5f, progress.fraction, 0.001f)
    }
}
