package com.anatej.filemanager

import org.json.JSONArray
import org.json.JSONObject

/** JSON persistence for operation history; retry closures are deliberately not stored. */
object OperationHistoryCodec {
    fun encode(records: List<OperationRecord>): String {
        val array = JSONArray()
        records.take(50).forEach { record ->
            array.put(
                JSONObject()
                    .put("id", record.id)
                    .put("title", record.title)
                    .put("status", record.status.name)
                    .put("detail", record.detail)
                    .put("bytesCopied", record.bytesCopied)
                    .put("bytesTotal", record.bytesTotal)
                    .put("failures", JSONArray(record.failures)),
            )
        }
        return array.toString()
    }

    fun decode(raw: String?): List<OperationRecord> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val storedStatus = runCatching {
                        OperationStatus.valueOf(item.optString("status"))
                    }.getOrDefault(OperationStatus.COMPLETED)
                    val status = if (storedStatus == OperationStatus.RUNNING) OperationStatus.CANCELLED else storedStatus
                    val failures = item.optJSONArray("failures")?.let { values ->
                        (0 until values.length()).mapNotNull { values.optString(it).takeIf(String::isNotBlank) }
                    }.orEmpty()
                    add(
                        OperationRecord(
                            id = item.optString("id").ifBlank { "restored-" + index },
                            title = item.optString("title").ifBlank { "Operation" },
                            status = status,
                            detail = if (storedStatus == OperationStatus.RUNNING) "Interrupted by app restart" else item.optString("detail"),
                            failures = failures,
                            bytesCopied = item.optLong("bytesCopied"),
                            bytesTotal = item.optLong("bytesTotal"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
