package com.anatej.filemanager.core

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class TrashItem(
    val id: String,
    val name: String,
    val originalParentKey: String,
    val isDirectory: Boolean,
    val size: Long,
    val deletedAt: Long,
    val path: File,
)

/**
 * A private recycle bin. Deleted items are copied into app storage and the
 * original is removed only after the copy succeeds, so a failed trash operation
 * never loses data. Entries older than 30 days are purged on startup.
 */
class TrashStore(
    private val context: Context,
    private val repo: FileRepository,
    private val ops: FileOps,
) {
    private val root = File(context.filesDir, "recycle")
    private val indexFile = File(root, "index.json")

    fun list(): List<TrashItem> {
        val raw = runCatching { indexFile.readText() }.getOrNull() ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val id = item.optString("id")
                    val name = item.optString("name")
                    val path = File(File(root, id), name)
                    if (!path.exists()) continue
                    add(
                        TrashItem(
                            id = id,
                            name = name,
                            originalParentKey = item.optString("parent"),
                            isDirectory = item.optBoolean("directory"),
                            size = item.optLong("size"),
                            deletedAt = item.optLong("deletedAt"),
                            path = path,
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun moveToTrash(
        entries: List<FileEntry>,
        onProgress: (OperationProgress) -> Unit = {},
    ): OperationResult {
        root.mkdirs()
        val trashed = mutableListOf<TrashItem>()
        var moved = 0
        val failures = mutableListOf<String>()
        val items = list().toMutableList()
        for ((index, entry) in entries.withIndex()) {
            currentCoroutineContext().ensureActive()
            onProgress(OperationProgress(index, entries.size, entry.name))
            val id = UUID.randomUUID().toString()
            val container = File(root, id)
            container.mkdirs()
            val result = runCatching {
                ops.copyOne(entry, Location.Local(container.absolutePath), entry.name)
            }
            if (result.getOrDefault(false)) {
                val item = TrashItem(
                    id = id,
                    name = entry.name,
                    originalParentKey = parentOf(entry.location)?.key ?: "",
                    isDirectory = entry.isDirectory,
                    size = entry.size,
                    deletedAt = System.currentTimeMillis(),
                    path = File(container, entry.name),
                )
                // Index the copy before touching the original: an interruption
                // between these steps can then leave a duplicate, never an
                // unrecoverable deletion.
                items += item
                writeIndex(items)
                if (repo.delete(entry)) {
                    moved++
                    trashed += item
                } else {
                    items -= item
                    writeIndex(items)
                    container.deleteRecursively()
                    failures += "${entry.name}: could not remove the original"
                }
            } else {
                container.deleteRecursively()
                failures += "${entry.name}: could not move to recycle bin"
            }
        }
        writeIndex(items)
        onProgress(OperationProgress(moved, entries.size, ""))
        return OperationResult(moved, failures, trashed = trashed)
    }

    suspend fun restore(item: TrashItem): Boolean {
        val source = repo.entryFor(item.path)
        if (!source.location.key.startsWith("local:")) return false
        val parent = Location.fromKey(item.originalParentKey)
        val destination = when {
            parent != null && repo.exists(parent) && repo.isDirectory(parent) -> parent
            else -> Location.Local(
                Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS,
                ).absolutePath,
            ).also { File(it.path).mkdirs() }
        }
        val name = ops.uniqueName(destination, item.name)
        val restored = runCatching { ops.copyOne(source, destination, name) }.getOrDefault(false)
        if (restored) {
            item.path.deleteRecursively()
            File(root, item.id).deleteRecursively()
            writeIndex(list().filterNot { it.id == item.id })
        }
        return restored
    }

    fun deleteForever(item: TrashItem) {
        item.path.deleteRecursively()
        File(root, item.id).deleteRecursively()
        writeIndex(list().filterNot { it.id == item.id })
    }

    fun empty() {
        list().forEach { item ->
            item.path.deleteRecursively()
            File(root, item.id).deleteRecursively()
        }
        writeIndex(emptyList())
    }

    fun purgeExpired(days: Long = 30) {
        val cutoff = System.currentTimeMillis() - days * 24L * 60L * 60L * 1000L
        val expired = list().filter { it.deletedAt in 1L until cutoff }
        expired.forEach { deleteForever(it) }
    }

    private fun parentOf(location: Location): Location? = when (location) {
        is Location.Local -> File(location.path).parentFile?.let {
            Location.Local(it.absolutePath)
        }

        is Location.Root -> if (location.path == "/") null
        else Location.Root(parentPath(location.path))

        is Location.Saf -> if (location.relativePath.isBlank()) null
        else Location.Saf(
            location.treeUri,
            location.name,
            parentPath(location.relativePath).let { if (it == "/") "" else it },
        )

        is Location.Remote -> remoteParentPath(location.path)?.let {
            Location.Remote(location.profileId, it)
        }
    }

    private fun writeIndex(items: List<TrashItem>) {
        bestEffort {
            root.mkdirs()
            val array = JSONArray()
            items.forEach { item ->
                array.put(
                    JSONObject()
                        .put("id", item.id)
                        .put("name", item.name)
                        .put("parent", item.originalParentKey)
                        .put("directory", item.isDirectory)
                        .put("size", item.size)
                        .put("deletedAt", item.deletedAt),
                )
            }
            val temp = File(root, "index.json.tmp")
            temp.writeText(array.toString())
            temp.renameTo(indexFile)
        }
    }
}
