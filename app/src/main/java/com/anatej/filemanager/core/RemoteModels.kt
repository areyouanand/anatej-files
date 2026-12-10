package com.anatej.filemanager.core

import java.util.Locale

enum class RemoteType(val label: String, val defaultPort: Int) {
    FTP("FTP", 21),
    FTPS("FTPS (explicit TLS)", 21),
    SFTP("SFTP", 22),
    SMB("SMB", 445),
    WEBDAV("WebDAV", 443),
    ;

    companion object {
        fun fromName(value: String?): RemoteType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: FTP
    }
}

data class RemoteProfile(
    val id: String,
    val type: RemoteType,
    val label: String,
    val host: String,
    val port: Int,
    val username: String,
    val password: String,
    val domain: String = "",
    val basePath: String = "/",
)

data class RemoteStat(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val size: Long = 0,
    val modified: Long = 0,
)

/** Persisted SHA-256 fingerprints of SSH host keys, keyed by "host:port". */
interface HostKeyStore {
    fun pinnedFingerprint(key: String): String?
    fun rememberFingerprint(key: String, fingerprint: String)
    fun forgetFingerprints()
}

fun normalizeRemotePath(path: String): String {
    val segments = path.trim().split('/').filter { it.isNotBlank() }
    return if (segments.isEmpty()) "/" else "/" + segments.joinToString("/")
}

fun remoteChildPath(parent: String, name: String): String {
    val base = normalizeRemotePath(parent)
    return if (base == "/") "/$name" else "$base/$name"
}

fun remoteParentPath(path: String): String? {
    val normalized = normalizeRemotePath(path)
    if (normalized == "/") return null
    val index = normalized.lastIndexOf('/')
    return when {
        index <= 0 -> "/"
        else -> normalized.substring(0, index)
    }
}

fun remoteName(path: String): String {
    val normalized = normalizeRemotePath(path)
    return if (normalized == "/") "" else normalized.substringAfterLast('/')
}

fun remoteTypeLabel(type: RemoteType): String = type.label.lowercase(Locale.ROOT)
