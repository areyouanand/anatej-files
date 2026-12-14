package com.anatej.filemanager.core

import com.github.junrar.Archive
import org.apache.commons.compress.archivers.sevenz.SevenZFile
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.bzip2.BZip2CompressorInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

data class ArchiveEntry(
    val name: String,
    val size: Long,
    val compressedSize: Long,
    val isDirectory: Boolean,
)

data class ArchiveListing(
    val entries: List<ArchiveEntry>,
    val encrypted: Boolean = false,
    val note: String? = null,
) {
    val totalSize: Long get() = entries.sumOf { it.size }
}

/**
 * Archive support: ZIP read/write; 7z, RAR, TAR, gzip, bzip2, and xz reading.
 * RAR and 7z extraction support passwords.
 * Extraction validates every output path to prevent zip-slip.
 */
object ArchiveManager {

    fun isArchive(file: File): Boolean = isArchive(file.name)

    fun isArchive(name: String): Boolean {
        val lower = name.lowercase(Locale.ROOT)
        return ARCHIVE_EXTENSIONS.any { lower.endsWith(".$it") }
    }

    fun list(file: File, password: String? = null): ArchiveListing {
        val name = file.name.lowercase(Locale.ROOT)
        return when {
            name.endsWith(".zip") || name.endsWith(".apk") || name.endsWith(".xapk") ->
                listZip(file)
            name.endsWith(".7z") -> listSevenZ(file, password)
            name.endsWith(".rar") -> listRar(file, password)
            name.endsWith(".tar.gz") || name.endsWith(".tgz") -> listTarGz(file, gzip = true)
            name.endsWith(".tar.bz2") || name.endsWith(".tbz2") -> listTarGz(file, gzip = false)
            name.endsWith(".tar.xz") || name.endsWith(".txz") -> listTarXz(file)
            name.endsWith(".tar") -> listTar(file)
            name.endsWith(".gz") -> singleStreamEntry(file, ".gz")
            name.endsWith(".bz2") -> singleStreamEntry(file, ".bz2")
            name.endsWith(".xz") -> singleStreamEntry(file, ".xz")
            else -> ArchiveListing(emptyList(), note = "Unsupported archive format")
        }
    }

    private fun listZip(file: File): ArchiveListing {
        return runCatching {
            ZipFile(file).use { zip ->
                val entries = zip.entries().asSequence().map { entry ->
                    ArchiveEntry(
                        name = entry.name,
                        size = entry.size.coerceAtLeast(0),
                        compressedSize = entry.compressedSize.coerceAtLeast(0),
                        isDirectory = entry.isDirectory,
                    )
                }.toList()
                ArchiveListing(entries)
            }
        }.getOrElse {
            ArchiveListing(emptyList(), note = it.message ?: "Could not read ZIP")
        }
    }

    private fun listSevenZ(file: File, password: String?): ArchiveListing = runCatching {
        val builder = SevenZFile.builder().setFile(file)
        password?.takeIf { it.isNotBlank() }?.let { builder.setPassword(it.toCharArray()) }
        builder.get().use { sevenZ ->
            val entries = sevenZ.entries.map { entry ->
                ArchiveEntry(
                    name = entry.name,
                    size = entry.size.coerceAtLeast(0),
                    compressedSize = 0L,
                    isDirectory = entry.isDirectory,
                )
            }
            ArchiveListing(entries, encrypted = !password.isNullOrBlank())
        }
    }.getOrElse {
        ArchiveListing(emptyList(), note = it.message ?: "Could not read 7z (a password may be required)")
    }

    private fun listRar(file: File, password: String?): ArchiveListing = runCatching {
        val archive = if (password.isNullOrBlank()) Archive(file) else Archive(file, password)
        archive.use { rar ->
            val entries = rar.fileHeaders.map { header ->
                ArchiveEntry(
                    name = header.fileName,
                    size = header.fullUnpackSize.coerceAtLeast(0),
                    compressedSize = header.packSize.coerceAtLeast(0),
                    isDirectory = header.isDirectory,
                )
            }
            ArchiveListing(
                entries,
                encrypted = rar.fileHeaders.any { it.isEncrypted },
            )
        }
    }.getOrElse {
        ArchiveListing(emptyList(), note = it.message ?: "Could not read RAR (a password may be required)")
    }

    private fun listTarGz(file: File, gzip: Boolean): ArchiveListing = runCatching {
        FileInputStream(file).use { raw ->
            val buffered = BufferedInputStream(raw)
            val decompressed = if (gzip) GzipCompressorInputStream(buffered)
            else BZip2CompressorInputStream(buffered)
            TarArchiveInputStream(decompressed).use { tar ->
                ArchiveListing(readTar(tar))
            }
        }
    }.getOrElse { ArchiveListing(emptyList(), note = it.message ?: "Could not read archive") }

    private fun listTarXz(file: File): ArchiveListing = runCatching {
        FileInputStream(file).use { raw ->
            TarArchiveInputStream(XZCompressorInputStream(BufferedInputStream(raw))).use { tar ->
                ArchiveListing(readTar(tar))
            }
        }
    }.getOrElse { ArchiveListing(emptyList(), note = it.message ?: "Could not read archive") }

    private fun listTar(file: File): ArchiveListing = runCatching {
        FileInputStream(file).use { raw ->
            TarArchiveInputStream(BufferedInputStream(raw)).use { tar ->
                ArchiveListing(readTar(tar))
            }
        }
    }.getOrElse { ArchiveListing(emptyList(), note = it.message ?: "Could not read TAR") }

    private fun readTar(tar: TarArchiveInputStream): List<ArchiveEntry> {
        val entries = mutableListOf<ArchiveEntry>()
        while (true) {
            val entry = tar.nextEntry ?: break
            entries += ArchiveEntry(
                name = entry.name,
                size = entry.size.coerceAtLeast(0),
                compressedSize = 0L,
                isDirectory = entry.isDirectory,
            )
        }
        return entries
    }

    private fun singleStreamEntry(file: File, suffix: String): ArchiveListing {
        val name = file.name.removeSuffix(suffix)
        return ArchiveListing(
            listOf(ArchiveEntry(name, file.length(), file.length(), isDirectory = false)),
            note = "Single-stream archive",
        )
    }

    // --------------------------------------------------------------- extraction

    fun extract(
        file: File,
        destination: File,
        password: String? = null,
        onProgress: (String) -> Unit = {},
    ): Result<Int> {
        destination.mkdirs()
        val name = file.name.lowercase(Locale.ROOT)
        return runCatching {
            when {
                name.endsWith(".zip") || name.endsWith(".apk") || name.endsWith(".xapk") ->
                    extractZip(file, destination, onProgress)
                name.endsWith(".7z") -> extractSevenZ(file, destination, password, onProgress)
                name.endsWith(".rar") -> extractRar(file, destination, password, onProgress)
                name.endsWith(".tar.gz") || name.endsWith(".tgz") ->
                    extractTarGz(file, destination, gzip = true, onProgress)
                name.endsWith(".tar.bz2") || name.endsWith(".tbz2") ->
                    extractTarGz(file, destination, gzip = false, onProgress)
                name.endsWith(".tar.xz") || name.endsWith(".txz") ->
                    extractTarXz(file, destination, onProgress)
                name.endsWith(".tar") -> extractTar(file, destination, onProgress)
                name.endsWith(".gz") -> extractSingle(file, destination, ".gz")
                name.endsWith(".bz2") -> extractSingle(file, destination, ".bz2")
                name.endsWith(".xz") -> extractSingle(file, destination, ".xz")
                else -> error("Unsupported archive format")
            }
        }
    }

    private fun extractZip(file: File, destination: File, onProgress: (String) -> Unit): Int {
        var count = 0
        ZipFile(file).use { zip ->
            zip.entries().asSequence().forEach { entry ->
                onProgress(entry.name)
                val target = safeTarget(destination, entry.name) ?: return@forEach
                if (entry.isDirectory) {
                    target.mkdirs()
                } else {
                    target.parentFile?.mkdirs()
                    zip.getInputStream(entry).use { input ->
                        FileOutputStream(target).use { output -> input.copyTo(output) }
                    }
                    count++
                }
            }
        }
        return count
    }

    private fun extractSevenZ(
        file: File,
        destination: File,
        password: String?,
        onProgress: (String) -> Unit,
    ): Int {
        var count = 0
        val builder = SevenZFile.builder().setFile(file)
        password?.takeIf { it.isNotBlank() }?.let { builder.setPassword(it.toCharArray()) }
        builder.get().use { sevenZ ->
            sevenZ.entries.forEach { entry ->
                onProgress(entry.name)
                val target = safeTarget(destination, entry.name) ?: return@forEach
                if (entry.isDirectory) {
                    target.mkdirs()
                } else {
                    target.parentFile?.mkdirs()
                    sevenZ.getInputStream(entry).use { input ->
                        FileOutputStream(target).use { output -> input.copyTo(output) }
                    }
                    count++
                }
            }
        }
        return count
    }

    private fun extractRar(
        file: File,
        destination: File,
        password: String?,
        onProgress: (String) -> Unit,
    ): Int {
        var count = 0
        val archive = if (password.isNullOrBlank()) Archive(file) else Archive(file, password)
        archive.use { rar ->
            rar.fileHeaders.forEach { header ->
                onProgress(header.fileName)
                val target = safeTarget(destination, header.fileName) ?: return@forEach
                if (header.isDirectory) {
                    target.mkdirs()
                } else {
                    target.parentFile?.mkdirs()
                    FileOutputStream(target).use { output -> rar.extractFile(header, output) }
                    count++
                }
            }
        }
        return count
    }

    private fun extractTarGz(
        file: File,
        destination: File,
        gzip: Boolean,
        onProgress: (String) -> Unit,
    ): Int {
        FileInputStream(file).use { raw ->
            val decompressed = if (gzip) GzipCompressorInputStream(BufferedInputStream(raw))
            else BZip2CompressorInputStream(BufferedInputStream(raw))
            TarArchiveInputStream(decompressed).use { tar ->
                return copyTar(tar, destination, onProgress)
            }
        }
    }

    private fun extractTarXz(file: File, destination: File, onProgress: (String) -> Unit): Int {
        FileInputStream(file).use { raw ->
            TarArchiveInputStream(XZCompressorInputStream(BufferedInputStream(raw))).use { tar ->
                return copyTar(tar, destination, onProgress)
            }
        }
    }

    private fun extractTar(file: File, destination: File, onProgress: (String) -> Unit): Int {
        FileInputStream(file).use { raw ->
            TarArchiveInputStream(BufferedInputStream(raw)).use { tar ->
                return copyTar(tar, destination, onProgress)
            }
        }
    }

    private fun copyTar(
        tar: TarArchiveInputStream,
        destination: File,
        onProgress: (String) -> Unit,
    ): Int {
        var count = 0
        while (true) {
            val entry = tar.nextEntry ?: break
            onProgress(entry.name)
            val target = safeTarget(destination, entry.name) ?: continue
            if (entry.isDirectory) {
                target.mkdirs()
            } else {
                target.parentFile?.mkdirs()
                FileOutputStream(target).use { output -> tar.copyTo(output) }
                count++
            }
        }
        return count
    }

    private fun extractSingle(file: File, destination: File, suffix: String): Int {
        val name = file.name.removeSuffix(suffix)
        val target = File(destination, name)
        FileInputStream(file).use { raw ->
            val input = when (suffix) {
                ".gz" -> GzipCompressorInputStream(BufferedInputStream(raw))
                ".bz2" -> BZip2CompressorInputStream(BufferedInputStream(raw))
                else -> XZCompressorInputStream(BufferedInputStream(raw))
            }
            input.use { decompressed ->
                FileOutputStream(target).use { output -> decompressed.copyTo(output) }
            }
        }
        return 1
    }

    // ---------------------------------------------------------------- creation

    fun createZip(
        sources: List<File>,
        destination: File,
        onProgress: (String) -> Unit = {},
    ): Result<Int> = runCatching {
        var count = 0
        ZipOutputStream(FileOutputStream(destination)).use { zip ->
            fun add(file: File, entryName: String) {
                onProgress(entryName)
                if (file.isDirectory) {
                    val children = file.listFiles() ?: emptyArray()
                    if (children.isEmpty()) {
                        zip.putNextEntry(ZipEntry("$entryName/"))
                        zip.closeEntry()
                        return
                    }
                    children.forEach { child -> add(child, "$entryName/${child.name}") }
                } else {
                    zip.putNextEntry(ZipEntry(entryName))
                    file.inputStream().use { input -> input.copyTo(zip) }
                    zip.closeEntry()
                    count++
                }
            }
            sources.forEach { source -> add(source, source.name) }
        }
        count
    }

    // ------------------------------------------------------ selective ZIP work

    /**
     * Extracts only the named ZIP entries. Used by space-saving batch mode;
     * every path still passes through [safeTarget].
     */
    fun extractZipEntries(
        file: File,
        destination: File,
        entryNames: Set<String>,
        onProgress: (String) -> Unit = {},
    ): Result<Int> = runCatching {
        destination.mkdirs()
        var count = 0
        ZipFile(file).use { zip ->
            zip.entries().asSequence().forEach { entry ->
                if (entry.name !in entryNames) return@forEach
                onProgress(entry.name)
                val target = safeTarget(destination, entry.name) ?: return@forEach
                if (entry.isDirectory) {
                    target.mkdirs()
                } else {
                    target.parentFile?.mkdirs()
                    zip.getInputStream(entry).use { input ->
                        FileOutputStream(target).use { output -> input.copyTo(output, 128 * 1024) }
                    }
                    if (entry.time > 0L) target.setLastModified(entry.time)
                    count++
                }
            }
        }
        count
    }

    /**
     * Rewrites a ZIP without the removed entries into [target]. The caller keeps
     * the original archive intact until this succeeds and replaces it.
     */
    fun rewriteZipWithout(
        file: File,
        removeNames: Set<String>,
        target: File,
        onProgress: (String) -> Unit = {},
    ): Result<Int> = runCatching {
        target.parentFile?.mkdirs()
        var remaining = 0
        ZipFile(file).use { zip ->
            ZipOutputStream(FileOutputStream(target)).use { out ->
                zip.entries().asSequence().forEach { entry ->
                    if (entry.name in removeNames) return@forEach
                    onProgress(entry.name)
                    val copy = ZipEntry(entry.name)
                    if (entry.time > 0L) copy.time = entry.time
                    if (entry.isDirectory) {
                        out.putNextEntry(copy)
                        out.closeEntry()
                    } else {
                        out.putNextEntry(copy)
                        zip.getInputStream(entry).use { input -> input.copyTo(out, 128 * 1024) }
                        out.closeEntry()
                        remaining++
                    }
                }
            }
        }
        remaining
    }

    fun suggestedExtractName(archive: File): String {
        val name = archive.name
        val lower = name.lowercase(Locale.ROOT)
        val suffixes = listOf(
            ".tar.gz", ".tar.bz2", ".tar.xz", ".tgz", ".tbz2", ".txz", ".zip", ".7z", ".rar",
            ".tar", ".gz", ".bz2", ".xz",
        )
        val suffix = suffixes.firstOrNull { lower.endsWith(it) } ?: ""
        return name.dropLast(suffix.length).ifBlank { "extracted" }
    }

    private fun safeTarget(destination: File, entryName: String): File? {
        val cleaned = entryName.replace('\\', '/').trimStart('/')
        if (cleaned.isBlank()) return null
        val target = File(destination, cleaned).canonicalFile
        val base = destination.canonicalFile
        return if (target.path == base.path || target.path.startsWith(base.path + File.separator)) {
            target
        } else {
            null
        }
    }
}
