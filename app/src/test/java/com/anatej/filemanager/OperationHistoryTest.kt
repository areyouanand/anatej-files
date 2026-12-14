package com.anatej.filemanager

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OperationHistoryTest {
    @Test
    fun historyRoundTripsAndLimitsToFiftyRecords() {
        val records = (1..60).map { index ->
            OperationRecord(
                id = "op-$index",
                title = "Copy",
                status = OperationStatus.COMPLETED,
                detail = "file$index",
                bytesCopied = index.toLong() * 100,
                bytesTotal = index.toLong() * 200,
            )
        }
        val encoded = OperationHistoryCodec.encode(records)
        val decoded = OperationHistoryCodec.decode(encoded)
        assertEquals(50, decoded.size)
        assertEquals("op-1", decoded.first().id)
        assertEquals(100L, decoded.first().bytesCopied)
    }

    @Test
    fun interruptedRunningRecordsBecomeCancelledOnRestore() {
        val encoded = OperationHistoryCodec.encode(
            listOf(OperationRecord("active", "Copying", OperationStatus.RUNNING, "big.bin")),
        )
        val restored = OperationHistoryCodec.decode(encoded).single()
        assertEquals(OperationStatus.CANCELLED, restored.status)
        assertTrue(restored.detail.contains("Interrupted"))
    }

    @Test
    fun corruptHistoryIsIgnored() {
        assertTrue(OperationHistoryCodec.decode("not json").isEmpty())
        assertTrue(OperationHistoryCodec.decode(null).isEmpty())
    }
}
