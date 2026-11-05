package com.anatej.filemanager.core

import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Minimal root bridge. It shells out to `su` for listing and file operations and
 * deliberately stays read-heavy: if a device has no working root grant, every
 * call fails cleanly and the UI hides root locations.
 */
object RootShell {

    data class Result(val code: Int, val output: String, val error: String) {
        val ok: Boolean get() = code == 0
    }

    @Volatile
    private var cachedAvailable: Boolean? = null

    fun isAvailable(refresh: Boolean = false): Boolean {
        val cached = cachedAvailable
        if (cached != null && !refresh) return cached
        val available = runCatching { run("id", timeoutSeconds = 6).output.contains("uid=0") }
            .getOrDefault(false)
        cachedAvailable = available
        return available
    }

    fun run(command: String, timeoutSeconds: Int = 30): Result {
        return runCatching {
            val process = ProcessBuilder("su", "-c", command)
                .redirectErrorStream(false)
                .start()
            val finished = process.waitFor(timeoutSeconds.toLong(), TimeUnit.SECONDS)
            if (!finished) {
                process.destroyForcibly()
                return Result(-1, "", "Timed out")
            }
            val output = process.inputStream.bufferedReader().use { it.readText() }
            val error = process.errorStream.bufferedReader().use { it.readText() }
            Result(process.exitValue(), output, error)
        }.getOrElse { Result(-1, "", it.message ?: "su failed") }
    }

    fun list(path: String): List<FileEntry> {
        val result = run("ls -la ${quote(path)}")
        if (!result.ok) return emptyList()
        return parseListing(path, result.output)
    }

    /** Pure parser, kept public for unit tests. */
    fun parseListing(directory: String, output: String): List<FileEntry> {
        val rows = mutableListOf<FileEntry>()
        output.lineSequence().forEach { raw ->
            val line = raw.trimEnd()
            if (line.isBlank() || line.startsWith("total ")) return@forEach
            val parsed = parseLine(directory, line) ?: return@forEach
            rows += parsed
        }
        return rows
    }

    private val dateTime = Regex("""(\d{4})-(\d{2})-(\d{2})\s+(\d{2}):(\d{2})""")
    private val oldDate = Regex("""([A-Z][a-z]{2})\s+(\d{1,2})\s+(\d{1,2}):(\d{2})""")
    private val oldDateYear = Regex("""([A-Z][a-z]{2})\s+(\d{1,2})\s+(\d{4})""")

    private fun parseLine(directory: String, line: String): FileEntry? {
        val tokens = line.split(Regex("\\s+"))
        if (tokens.size < 7) return null
        val permissions = tokens[0]
        if (permissions.length < 10 || !(permissions.startsWith("d") || permissions.startsWith("-") ||
                permissions.startsWith("l") || permissions.startsWith("c") ||
                permissions.startsWith("b") || permissions.startsWith("s") ||
                permissions.startsWith("p"))
        ) {
            return null
        }

        // Toybox may insert an SELinux context between group and size, and the
        // date may be ISO (Android 9+) or the classic "Jan  1 12:00" form.
        var sizeIndex = 4
        if (tokens.getOrNull(sizeIndex)?.contains(':') == true) sizeIndex++
        val size = tokens.getOrNull(sizeIndex)?.toLongOrNull() ?: 0L
        var rest = tokens.drop(sizeIndex + 1).joinToString(" ")
        var modified = 0L
        dateTime.find(rest)?.let { match ->
            runCatching {
                modified = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
                    .parse("${match.groupValues[1]}-${match.groupValues[2]}-${match.groupValues[3]} " +
                        "${match.groupValues[4]}:${match.groupValues[5]}")
                    ?.time ?: 0L
            }
            rest = rest.substring(match.range.last + 1).trim()
        }
        if (modified == 0L) {
            oldDateYear.find(rest)?.let { match ->
                runCatching {
                    modified = SimpleDateFormat("MMM d yyyy", Locale.US)
                        .parse("${match.groupValues[1]} ${match.groupValues[2]} ${match.groupValues[3]}")
                        ?.time ?: 0L
                }
                rest = rest.substring(match.range.last + 1).trim()
            }
        }
        if (modified == 0L) {
            oldDate.find(rest)?.let { match ->
                runCatching {
                    val calendar = java.util.Calendar.getInstance()
                    calendar.set(java.util.Calendar.HOUR_OF_DAY, match.groupValues[3].toInt())
                    calendar.set(java.util.Calendar.MINUTE, match.groupValues[4].toInt())
                    modified = calendar.timeInMillis
                }
                rest = rest.substring(match.range.last + 1).trim()
            }
        }
        var name = rest
        if (name.isBlank() || name == "." || name == "..") return null
        if (permissions.startsWith("l")) {
            name = name.substringBefore(" -> ")
        }
        val isDirectory = permissions.startsWith("d")
        val absolute = if (directory == "/") "/$name" else "${directory.trimEnd('/')}/$name"
        return FileEntry(
            name = name,
            location = Location.Root(absolute),
            isDirectory = isDirectory,
            size = if (isDirectory) 0L else size,
            lastModified = modified,
            isHidden = name.startsWith("."),
            isReadable = permissions.getOrNull(1) == 'r' || permissions.getOrNull(4) == 'r' ||
                permissions.getOrNull(7) == 'r',
            isWritable = permissions.getOrNull(2) == 'w' || permissions.getOrNull(5) == 'w' ||
                permissions.getOrNull(8) == 'w',
            kind = kindFor(name, isDirectory),
        )
    }

    fun copyToLocal(source: String, destination: File): Boolean {
        destination.parentFile?.mkdirs()
        return runCatching {
            val process = ProcessBuilder("su", "-c", "cat ${quote(source)}")
                .redirectOutput(destination)
                .start()
            process.waitFor(60, TimeUnit.SECONDS)
        }.getOrDefault(false)
    }

    fun copyFromLocal(source: File, destination: String): Boolean =
        run("cp -f ${quote(source.absolutePath)} ${quote(destination)}").ok

    fun copyDirectoryFromLocal(source: File, destination: String): Boolean =
        run("cp -rf ${quote(source.absolutePath)} ${quote(destination)}").ok

    fun delete(path: String): Boolean = run("rm -rf ${quote(path)}").ok

    fun mkdir(path: String): Boolean = run("mkdir -p ${quote(path)}").ok

    fun rename(from: String, to: String): Boolean = run("mv ${quote(from)} ${quote(to)}").ok

    private fun quote(value: String): String =
        "'" + value.replace("'", "'\\''") + "'"
}
