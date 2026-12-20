package com.anatej.filemanager.core

import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.storage.StorageManager
import java.io.File

data class Volume(
    val name: String,
    val location: Location.Local,
    val totalBytes: Long,
    val freeBytes: Long,
    val removable: Boolean,
) {
    val usedBytes: Long get() = (totalBytes - freeBytes).coerceAtLeast(0L)
    val usedFraction: Float
        get() = if (totalBytes <= 0L) 0f else (usedBytes.toFloat() / totalBytes).coerceIn(0f, 1f)
}

object StorageVolumes {
    // Display space available now, without counting evictable caches or reserving space.
    private fun availableBytes(directory: File): Long =
        runCatching { android.os.StatFs(directory.absolutePath).availableBytes }.getOrDefault(0L)


    /** Internal storage, SD cards and USB volumes that are currently mounted. */
    fun discover(context: Context): List<Volume> {
        val result = linkedMapOf<String, Volume>()
        val primary = Environment.getExternalStorageDirectory()
        add(result, "Internal storage", primary, removable = false)

        val manager = context.getSystemService(StorageManager::class.java)
        bestEffort {
            manager.storageVolumes.forEach { volume ->
                val directory = when {
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.R -> volume.directory
                    else -> volume.uuid?.let { File("/storage/$it") }
                        ?: Environment.getExternalStorageDirectory()
                } ?: return@forEach
                if (!directory.canRead()) return@forEach
                val label = volume.getDescription(context)
                    .ifBlank { directory.name }
                add(result, label, directory, volume.isRemovable)
            }
        }

        // Some OEMs expose additional mounts under /storage without a StorageVolume entry.
        bestEffort {
            File("/storage").listFiles()?.forEach { directory ->
                if (directory.isDirectory && directory.canRead() &&
                    directory.absolutePath != primary.absolutePath
                ) {
                    add(result, directory.name, directory, removable = true)
                }
            }
        }

        return result.values.sortedWith(
            compareByDescending<Volume> { it.location.path == primary.absolutePath }
                .thenBy { it.name.lowercase() },
        )
    }

    /** App-private storage, useful for moving files out of the sandbox. */
    fun appStorage(context: Context): Volume {
        val directory = context.filesDir
        return Volume(
            name = "App storage",
            location = Location.Local(directory.absolutePath),
            totalBytes = directory.totalSpace,
            freeBytes = availableBytes(directory),
            removable = false,
        )
    }

    private fun add(
        target: MutableMap<String, Volume>,
        name: String,
        directory: File,
        removable: Boolean,
    ) {
        if (target.containsKey(directory.absolutePath)) return
        target[directory.absolutePath] = Volume(
            name = name,
            location = Location.Local(directory.absolutePath),
            totalBytes = directory.totalSpace,
            freeBytes = availableBytes(directory),
            removable = removable,
        )
    }
}
