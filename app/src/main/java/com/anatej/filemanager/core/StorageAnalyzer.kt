package com.anatej.filemanager.core

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File
import java.nio.file.Files
import java.util.ArrayDeque

data class FolderUsage(val name: String, val path: String, val bytes: Long)

data class AnalyzerReport(
    val rootPath: String,
    val totalBytes: Long,
    val fileCount: Int,
    val folderCount: Int,
    val byKind: Map<EntryKind, Long>,
    val topFiles: List<FileEntry>,
    val topFolders: List<FolderUsage>,
)

/**
 * Iterative storage scan. Symbolic links are skipped explicitly because
 * File.isDirectory follows them, and stops cleanly on coroutine cancellation.
 */
object StorageAnalyzer {

    suspend fun analyze(
        root: File,
        onProgress: (String) -> Unit = {},
    ): AnalyzerReport {
        var total = 0L
        var files = 0
        var folders = 0
        val byKind = mutableMapOf<EntryKind, Long>()
        val topFiles = mutableListOf<FileEntry>()
        val topFolders = mutableListOf<FolderUsage>()
        val stack = ArrayDeque<Pair<File, String>>()
        stack.add(root to "")
        var visited = 0

        while (stack.isNotEmpty()) {
            currentCoroutineContext().ensureActive()
            val (directory, prefix) = stack.removeLast()
            val children = directory.listFiles() ?: continue
            for (child in children) {
                currentCoroutineContext().ensureActive()
                visited++
                if (visited % 150 == 0) onProgress(child.absolutePath)
                if (Files.isSymbolicLink(child.toPath())) continue
                if (child.isDirectory) {
                    folders++
                    stack.add(child to if (prefix.isEmpty()) child.name else "$prefix/${child.name}")
                } else {
                    val length = child.length()
                    files++
                    total += length
                    val entry = FileEntry(
                        name = child.name,
                        location = Location.Local(child.absolutePath),
                        isDirectory = false,
                        size = length,
                        lastModified = child.lastModified(),
                        isHidden = child.name.startsWith("."),
                        kind = kindFor(child.name, false),
                    )
                    byKind[entry.kind] = (byKind[entry.kind] ?: 0L) + length
                    topFiles += entry
                    if (topFiles.size > 120) {
                        topFiles.sortByDescending { it.size }
                        while (topFiles.size > 100) topFiles.removeAt(topFiles.lastIndex)
                    }
                }
            }
        }

        // Immediate children of the root get their own total so the UI can show
        // where the space went without a second traversal.
        root.listFiles()?.forEach { child ->
            currentCoroutineContext().ensureActive()
            if (child.isDirectory && !Files.isSymbolicLink(child.toPath())) {
                topFolders += FolderUsage(child.name, child.absolutePath, directorySize(child))
            }
        }

        onProgress("")
        return AnalyzerReport(
            rootPath = root.absolutePath,
            totalBytes = total,
            fileCount = files,
            folderCount = folders,
            byKind = byKind.toList().sortedByDescending { it.second }.toMap(),
            topFiles = topFiles.sortedByDescending { it.size }.take(50),
            topFolders = topFolders.sortedByDescending { it.bytes },
        )
    }

    private fun directorySize(directory: File): Long {
        var total = 0L
        val stack = ArrayDeque<File>()
        stack.add(directory)
        var guard = 0
        while (stack.isNotEmpty() && guard < 200_000) {
            val current = stack.removeLast()
            val children = current.listFiles() ?: continue
            for (child in children) {
                guard++
                if (Files.isSymbolicLink(child.toPath())) continue
                if (child.isDirectory) stack.add(child) else total += child.length()
            }
        }
        return total
    }
}
