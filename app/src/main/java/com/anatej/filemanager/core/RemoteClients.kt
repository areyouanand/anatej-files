package com.anatej.filemanager.core

import jcifs.CIFSContext
import jcifs.context.BaseContext
import jcifs.config.PropertyConfiguration
import jcifs.smb.NtlmPasswordAuthenticator
import jcifs.smb.SmbFile
import net.schmizz.sshj.SSHClient
import net.schmizz.sshj.sftp.FileMode
import net.schmizz.sshj.sftp.OpenMode
import net.schmizz.sshj.sftp.RemoteResourceInfo
import net.schmizz.sshj.sftp.SFTPClient
import net.schmizz.sshj.transport.verification.HostKeyVerifier
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSink
import okio.source
import org.apache.commons.net.ftp.FTP
import org.apache.commons.net.ftp.FTPClient
import org.apache.commons.net.ftp.FTPSClient
import org.w3c.dom.Element
import java.io.Closeable
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileInputStream
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.security.PublicKey
import java.net.URI
import java.util.Base64
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Properties
import java.util.concurrent.TimeUnit
import javax.xml.parsers.DocumentBuilderFactory

interface RemoteClient : Closeable {
    fun connect()
    fun list(path: String): List<RemoteStat>
    fun stat(path: String): RemoteStat?
    fun download(path: String, output: OutputStream)
    fun upload(path: String, input: InputStream)
    fun mkdir(path: String)
    fun delete(path: String, isDirectory: Boolean)
    fun rename(from: String, to: String)
}

private fun requireProfile(profile: RemoteProfile): RemoteProfile {
    require(profile.host.isNotBlank()) { "Host is empty" }
    return profile
}

// ---------------------------------------------------------------------- FTP

internal fun verifiedFtpsClient(implicit: Boolean): FTPSClient {
    return FTPSClient("TLS", implicit).apply {
        setEndpointCheckingEnabled(true)
    }
}

class FtpRemoteClient(private val profile: RemoteProfile) : RemoteClient {

    private var client: FTPClient? = null
    private var loggedIn = false

    override fun connect() {
        val existing = client
        if (existing?.isConnected == true && loggedIn) return
        val ftp: FTPClient = if (profile.type == RemoteType.FTPS) {
            verifiedFtpsClient(implicit = profile.port == 990)
        } else {
            FTPClient()
        }
        ftp.connectTimeout = 20_000
        ftp.dataTimeout = java.time.Duration.ofSeconds(60)
        ftp.defaultTimeout = 20_000
        ftp.connect(profile.host, profile.port)
        if (!ftp.login(profile.username, profile.password)) {
            throw IllegalStateException("FTP login failed: ${ftp.replyString}")
        }
        if (ftp is FTPSClient) {
            ftp.execPBSZ(0)
            ftp.execPROT("P")
        }
        ftp.enterLocalPassiveMode()
        ftp.setFileType(FTP.BINARY_FILE_TYPE)
        ftp.setControlEncoding("UTF-8")
        client = ftp
        loggedIn = true
    }

    private fun ftp(): FTPClient = client ?: throw IllegalStateException("FTP is not connected")

    override fun list(path: String): List<RemoteStat> {
        connect()
        val normalized = normalizeRemotePath(path)
        val files = ftp().listFiles(normalized) ?: throw IllegalStateException("FTP list failed")
        return files.mapNotNull { file ->
            if (file.name == "." || file.name == "..") return@mapNotNull null
            RemoteStat(
                name = file.name,
                path = remoteChildPath(normalized, file.name),
                isDirectory = file.isDirectory,
                size = file.size.coerceAtLeast(0),
                modified = file.timestamp?.timeInMillis ?: 0L,
            )
        }
    }

    override fun stat(path: String): RemoteStat? {
        val normalized = normalizeRemotePath(path)
        if (normalized == "/") return RemoteStat("/", "/", true)
        return list(remoteParentPath(normalized) ?: "/")
            .firstOrNull { it.name == remoteName(normalized) }
    }

    override fun download(path: String, output: OutputStream) {
        connect()
        val stream = ftp().retrieveFileStream(normalizeRemotePath(path))
            ?: throw IllegalStateException("FTP download failed: ${ftp().replyString}")
        stream.use { input -> input.copyTo(output) }
        if (!ftp().completePendingCommand()) {
            throw IllegalStateException("FTP download did not complete")
        }
    }

    override fun upload(path: String, input: InputStream) {
        connect()
        if (!ftp().storeFile(normalizeRemotePath(path), input)) {
            throw IllegalStateException("FTP upload failed: ${ftp().replyString}")
        }
    }

    override fun mkdir(path: String) {
        connect()
        ftp().makeDirectory(normalizeRemotePath(path))
    }

    override fun delete(path: String, isDirectory: Boolean) {
        connect()
        val normalized = normalizeRemotePath(path)
        val ok = if (isDirectory) ftp().removeDirectory(normalized) else ftp().deleteFile(normalized)
        if (!ok) throw IllegalStateException("FTP delete failed: ${ftp().replyString}")
    }

    override fun rename(from: String, to: String) {
        connect()
        if (!ftp().rename(normalizeRemotePath(from), normalizeRemotePath(to))) {
            throw IllegalStateException("FTP rename failed: ${ftp().replyString}")
        }
    }

    override fun close() {
        bestEffort {
            client?.logout()
            client?.disconnect()
        }
        client = null
        loggedIn = false
    }
}

// --------------------------------------------------------------------- SFTP

/**
 * Trust-on-first-use with pinning: the first host key is remembered, and every
 * later connection must present the identical key. A changed key is rejected
 * instead of silently accepting a possible man-in-the-middle.
 */
class PinningHostKeyVerifier(
    private val hostKey: String,
    private val store: HostKeyStore,
) : HostKeyVerifier {
    override fun findExistingAlgorithms(hostname: String, port: Int): List<String> = emptyList()

    override fun verify(hostname: String, port: Int, key: PublicKey): Boolean {
        val fingerprint = fingerprint(key)
        val pinned = store.pinnedFingerprint(hostKey)
        if (pinned == null) {
            store.rememberFingerprint(hostKey, fingerprint)
            return true
        }
        return pinned.equals(fingerprint, ignoreCase = true)
    }

    companion object {
        fun fingerprint(key: PublicKey): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(key.encoded)
            return "SHA256:" + Base64.getEncoder().encodeToString(digest)
        }
    }
}

class SftpRemoteClient(
    private val profile: RemoteProfile,
    private val hostKeys: HostKeyStore,
) : RemoteClient {

    private var ssh: SSHClient? = null
    private var sftp: SFTPClient? = null

    override fun connect() {
        val existing = ssh
        if (existing?.isConnected == true && sftp != null) return
        val session = SSHClient()
        session.addHostKeyVerifier(
            PinningHostKeyVerifier("${profile.host}:${profile.port}", hostKeys),
        )
        session.connect(profile.host, profile.port)
        session.authPassword(profile.username, profile.password)
        ssh = session
        sftp = session.newSFTPClient()
    }

    private fun sftp(): SFTPClient = sftp ?: throw IllegalStateException("SFTP is not connected")

    override fun list(path: String): List<RemoteStat> {
        connect()
        val normalized = normalizeRemotePath(path)
        return sftp().ls(normalized).mapNotNull { info: RemoteResourceInfo ->
            if (info.name == "." || info.name == "..") return@mapNotNull null
            RemoteStat(
                name = info.name,
                path = remoteChildPath(normalized, info.name),
                isDirectory = info.attributes.type == FileMode.Type.DIRECTORY,
                size = info.attributes.size.coerceAtLeast(0),
                modified = info.attributes.mtime * 1000L,
            )
        }
    }

    override fun stat(path: String): RemoteStat? {
        connect()
        val normalized = normalizeRemotePath(path)
        if (normalized == "/") return RemoteStat("/", "/", true)
        return runCatching {
            val attributes = sftp().stat(normalized)
            RemoteStat(
                name = remoteName(normalized),
                path = normalized,
                isDirectory = attributes.type == FileMode.Type.DIRECTORY,
                size = attributes.size.coerceAtLeast(0),
                modified = attributes.mtime * 1000L,
            )
        }.getOrNull()
    }

    override fun download(path: String, output: OutputStream) {
        connect()
        sftp().open(normalizeRemotePath(path)).use { file ->
            val buffer = ByteArray(128 * 1024)
            var offset = 0L
            while (true) {
                val read = file.read(offset, buffer, 0, buffer.size)
                if (read <= 0) break
                output.write(buffer, 0, read)
                offset += read
            }
        }
    }

    override fun upload(path: String, input: InputStream) {
        connect()
        val modes = java.util.EnumSet.of(
            OpenMode.WRITE,
            OpenMode.CREAT,
            OpenMode.TRUNC,
        )
        sftp().open(normalizeRemotePath(path), modes).use { file ->
            val buffer = ByteArray(128 * 1024)
            var offset = 0L
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                file.write(offset, buffer, 0, read)
                offset += read
            }
        }
    }

    override fun mkdir(path: String) {
        connect()
        sftp().mkdir(normalizeRemotePath(path))
    }

    override fun delete(path: String, isDirectory: Boolean) {
        connect()
        sftp().rm(normalizeRemotePath(path))
    }

    override fun rename(from: String, to: String) {
        connect()
        sftp().rename(normalizeRemotePath(from), normalizeRemotePath(to))
    }

    override fun close() {
        bestEffort { sftp?.close() }
        bestEffort { ssh?.disconnect() }
        sftp = null
        ssh = null
    }
}

// ---------------------------------------------------------------------- SMB

class SmbRemoteClient(private val profile: RemoteProfile) : RemoteClient {

    private var context: CIFSContext? = null

    override fun connect() {
        if (context != null) return
        val properties = Properties().apply {
            setProperty("jcifs.smb.client.responseTimeout", "20000")
            setProperty("jcifs.smb.client.soTimeout", "35000")
            setProperty("jcifs.smb.client.connTimeout", "20000")
        }
        val base = BaseContext(PropertyConfiguration(properties))
        context = base.withCredentials(
            NtlmPasswordAuthenticator(profile.domain, profile.username, profile.password),
        )
    }

    private fun ctx(): CIFSContext = context ?: throw IllegalStateException("SMB is not connected")

    private fun url(path: String): String {
        val normalized = normalizeRemotePath(path)
        val suffix = normalized.trimStart('/')
        return if (suffix.isEmpty()) "smb://${profile.host}/" else "smb://${profile.host}/$suffix"
    }

    private fun file(path: String): SmbFile = SmbFile(url(path), ctx())

    override fun list(path: String): List<RemoteStat> {
        connect()
        val normalized = normalizeRemotePath(path)
        val directory = file(normalized)
        val files = directory.listFiles()
        return files.map { smb ->
            val name = smb.name.trimEnd('/').substringAfterLast('/')
            RemoteStat(
                name = name,
                path = remoteChildPath(normalized, name),
                isDirectory = smb.isDirectory,
                size = if (smb.isDirectory) 0 else smb.length(),
                modified = smb.lastModified(),
            )
        }.filter { it.name.isNotBlank() && it.name != "." && it.name != ".." }
    }

    override fun stat(path: String): RemoteStat? {
        connect()
        val normalized = normalizeRemotePath(path)
        if (normalized == "/") return RemoteStat("/", "/", true)
        return runCatching {
            val smb = file(normalized)
            if (!smb.exists()) return@runCatching null
            RemoteStat(
                name = remoteName(normalized),
                path = normalized,
                isDirectory = smb.isDirectory,
                size = if (smb.isDirectory) 0 else smb.length(),
                modified = smb.lastModified(),
            )
        }.getOrNull()
    }

    override fun download(path: String, output: OutputStream) {
        connect()
        file(path).openInputStream().use { input -> input.copyTo(output) }
    }

    override fun upload(path: String, input: InputStream) {
        connect()
        val smb = file(path)
        smb.openOutputStream().use { output -> input.copyTo(output) }
    }

    override fun mkdir(path: String) {
        connect()
        file(path).mkdir()
    }

    override fun delete(path: String, isDirectory: Boolean) {
        connect()
        file(path).delete()
    }

    override fun rename(from: String, to: String) {
        connect()
        file(from).renameTo(file(to))
    }

    override fun close() {
        bestEffort { context?.close() }
        context = null
    }
}

// ------------------------------------------------------------------- WebDAV

class WebDavRemoteClient(private val profile: RemoteProfile) : RemoteClient {

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .authenticator { _, response ->
            if (response.request.header("Authorization") != null) return@authenticator null
            response.request.newBuilder()
                .header("Authorization", Credentials.basic(profile.username, profile.password))
                .build()
        }
        .build()

    private val baseUrl: String by lazy {
        var host = profile.host.trim().trimEnd('/')
        if (!host.startsWith("http://") && !host.startsWith("https://")) {
            host = "https://$host"
        }
        val uri = runCatching { URI(host) }.getOrNull()
        if (uri != null && uri.port < 0 && profile.port > 0) {
            host = "${uri.scheme}://${uri.host}:${profile.port}" + (uri.rawPath ?: "")
        }
        host.trimEnd('/')
    }

    override fun connect() {
        requireProfile(profile)
        // Cleartext is disabled at the manifest level; fail with a clear message
        // instead of an opaque network exception if an old profile uses http://.
        require(!baseUrl.startsWith("http://")) {
            "WebDAV requires HTTPS; update the server URL to https://"
        }
    }

    private fun urlFor(path: String): String {
        val normalized = normalizeRemotePath(path)
        if (normalized == "/") return "$baseUrl/"
        val encoded = normalized.trim('/').split('/').joinToString("/") { segment ->
            URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
        }
        return "$baseUrl/$encoded"
    }

    private fun authorization(request: Request.Builder): Request.Builder =
        request.header("Authorization", Credentials.basic(profile.username, profile.password))

    override fun list(path: String): List<RemoteStat> {
        val normalized = normalizeRemotePath(path)
        val entries = propfind(normalized, depth = 1)
        return entries.filter { it.path != normalized }.mapNotNull { entry ->
            val name = entry.displayName.ifBlank { remoteName(entry.path) }
            if (name.isBlank()) return@mapNotNull null
            RemoteStat(
                name = name,
                path = entry.path,
                isDirectory = entry.isDirectory,
                size = entry.size,
                modified = entry.modified,
            )
        }
    }

    override fun stat(path: String): RemoteStat? {
        val normalized = normalizeRemotePath(path)
        if (normalized == "/") return RemoteStat("/", "/", true)
        return propfind(normalized, depth = 0).firstOrNull()
            ?.let {
                RemoteStat(
                    name = remoteName(normalized),
                    path = normalized,
                    isDirectory = it.isDirectory,
                    size = it.size,
                    modified = it.modified,
                )
            }
    }

    override fun download(path: String, output: OutputStream) {
        val request = authorization(Request.Builder().url(urlFor(path)).get()).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("WebDAV GET ${response.code}")
            response.body.byteStream().use { input -> input.copyTo(output) }
        }
    }

    override fun upload(path: String, input: InputStream) {
        val body = object : RequestBody() {
            override fun contentType() = "application/octet-stream".toMediaType()
            override fun writeTo(sink: BufferedSink) {
                sink.writeAll(input.source())
            }
        }
        val request = authorization(
            Request.Builder().url(urlFor(path)).put(body),
        ).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("WebDAV PUT ${response.code}")
        }
    }

    override fun mkdir(path: String) {
        val request = authorization(
            Request.Builder().url(urlFor(path)).method("MKCOL", ByteArray(0).toRequestBody()),
        ).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful && response.code != 405) {
                error("WebDAV MKCOL ${response.code}")
            }
        }
    }

    override fun delete(path: String, isDirectory: Boolean) {
        val request = authorization(Request.Builder().url(urlFor(path)).delete()).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("WebDAV DELETE ${response.code}")
        }
    }

    override fun rename(from: String, to: String) {
        val request = authorization(
            Request.Builder()
                .url(urlFor(from))
                .method("MOVE", ByteArray(0).toRequestBody())
                .header("Destination", urlFor(to))
                .header("Overwrite", "T"),
        ).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("WebDAV MOVE ${response.code}")
        }
    }

    override fun close() {
        http.dispatcher.executorService.shutdown()
        http.connectionPool.evictAll()
    }

    private data class DavEntry(
        val path: String,
        val displayName: String,
        val isDirectory: Boolean,
        val size: Long,
        val modified: Long,
    )

    private fun propfind(path: String, depth: Int): List<DavEntry> {
        val target = if (depth > 0) {
            val base = urlFor(path)
            if (base.endsWith("/")) base else "$base/"
        } else {
            urlFor(path)
        }
        val request = authorization(
            Request.Builder()
                .url(target)
                .method("PROPFIND", PROPFIND_BODY.toRequestBody("application/xml".toMediaType()))
                .header("Depth", depth.toString()),
        ).build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("WebDAV PROPFIND ${response.code} ${response.message}")
            }
            val body = response.body.charStream()
            return parseMultiStatus(body.readText())
        }
    }

    private fun parseMultiStatus(xml: String): List<DavEntry> {
        // A WebDAV server is untrusted input: reject DTDs and external entities so a
        // hostile PROPFIND response cannot trigger XXE or local-file/network reads.
        val factory = DocumentBuilderFactory.newInstance().apply {
            isNamespaceAware = true
            bestEffort { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }
            bestEffort { setFeature("http://xml.org/sax/features/external-general-entities", false) }
            bestEffort { setFeature("http://xml.org/sax/features/external-parameter-entities", false) }
            bestEffort { setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false) }
            isXIncludeAware = false
            isExpandEntityReferences = false
        }
        val document = factory.newDocumentBuilder().parse(xml.byteInputStream())
        val responses = document.getElementsByTagNameNS("DAV:", "response")
        val basePath = runCatching { URI(baseUrl).path }.getOrNull()?.trimEnd('/') ?: ""
        val result = mutableListOf<DavEntry>()
        for (index in 0 until responses.length) {
            val response = responses.item(index) as? Element ?: continue
            val href = textOf(response, "DAV:", "href") ?: continue
            val hrefPath = runCatching { URI(href).path }.getOrNull() ?: continue
            var relative = hrefPath
            if (basePath.isNotEmpty() && relative.startsWith(basePath)) {
                relative = relative.removePrefix(basePath)
            }
            val path = normalizeRemotePath(relative.ifBlank { "/" })
            val displayName = textOf(response, "DAV:", "displayname")
                ?: remoteName(path)
            val isDirectory = response.getElementsByTagNameNS("DAV:", "collection").length > 0
            val size = textOf(response, "DAV:", "getcontentlength")?.toLongOrNull() ?: 0L
            val modified = textOf(response, "DAV:", "getlastmodified")?.let(::parseHttpDate) ?: 0L
            result += DavEntry(path, displayName, isDirectory, size, modified)
        }
        return result
    }

    private fun textOf(parent: Element, namespace: String, tag: String): String? {
        val nodes = parent.getElementsByTagNameNS(namespace, tag)
        if (nodes.length == 0) return null
        return nodes.item(0)?.textContent?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun parseHttpDate(value: String): Long = runCatching {
        SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz", Locale.US).parse(value)?.time ?: 0L
    }.getOrDefault(0L)

    private companion object {
        const val PROPFIND_BODY =
            """<?xml version="1.0" encoding="utf-8"?>
               <d:propfind xmlns:d="DAV:">
                 <d:prop>
                   <d:displayname/>
                   <d:getcontentlength/>
                   <d:getlastmodified/>
                   <d:resourcetype/>
                 </d:prop>
               </d:propfind>"""
    }
}

// ------------------------------------------------------------------ manager

class RemoteManager(private val hostKeys: HostKeyStore) {

    private data class Slot(val client: RemoteClient, val lock: Any = Any())

    private val slots = mutableMapOf<String, Slot>()

    fun <T> withClient(profile: RemoteProfile, block: (RemoteClient) -> T): T {
        val slot = synchronized(slots) {
            slots.getOrPut(profile.id) {
                Slot(
                    when (profile.type) {
                        RemoteType.FTP, RemoteType.FTPS -> FtpRemoteClient(requireProfile(profile))
                        RemoteType.SFTP -> SftpRemoteClient(requireProfile(profile), hostKeys)
                        RemoteType.SMB -> SmbRemoteClient(requireProfile(profile))
                        RemoteType.WEBDAV -> WebDavRemoteClient(requireProfile(profile))
                    },
                )
            }
        }
        synchronized(slot.lock) {
            return try {
                slot.client.connect()
                block(slot.client)
            } catch (error: Exception) {
                bestEffort { slot.client.close() }
                synchronized(slots) { slots.remove(profile.id) }
                throw error
            }
        }
    }

    fun disconnect(profileId: String) {
        val slot = synchronized(slots) { slots.remove(profileId) } ?: return
        bestEffort { slot.client.close() }
    }

    fun disconnectAll() {
        val copy = synchronized(slots) {
            val values = slots.values.toList()
            slots.clear()
            values
        }
        copy.forEach { bestEffort { it.client.close() } }
    }
}

class RemoteRepository(context: android.content.Context) {

    private val prefs = Prefs(context)
    private val manager = RemoteManager(prefs)
    private val cacheDir = File(context.cacheDir, "remote").apply { mkdirs() }

    fun forgetHostKeys() {
        manager.disconnectAll()
        prefs.forgetFingerprints()
    }

    fun profiles(): List<RemoteProfile> = prefs.remoteProfiles()

    fun profile(id: String): RemoteProfile? = prefs.remoteProfile(id)

    private fun require(id: String): RemoteProfile =
        profile(id) ?: throw IllegalStateException("Connection no longer exists")

    fun list(profileId: String, path: String): List<FileEntry> {
        val profile = require(profileId)
        return manager.withClient(profile) { client ->
            client.list(normalizeRemotePath(path)).map { stat ->
                FileEntry(
                    name = stat.name,
                    location = Location.Remote(profileId, stat.path),
                    isDirectory = stat.isDirectory,
                    size = stat.size,
                    lastModified = stat.modified,
                    isHidden = stat.name.startsWith("."),
                    isReadable = true,
                    isWritable = true,
                    kind = kindFor(stat.name, stat.isDirectory),
                )
            }
        }
    }

    fun stat(location: Location.Remote): RemoteStat? {
        val profile = require(location.profileId)
        return manager.withClient(profile) { it.stat(location.path) }
    }

    fun exists(location: Location.Remote): Boolean = stat(location) != null

    fun isDirectory(location: Location.Remote): Boolean = stat(location)?.isDirectory == true

    fun openInput(entry: FileEntry): InputStream? {
        val location = entry.location as? Location.Remote ?: return null
        val profile = require(location.profileId)
        val temp = File(cacheDir, "in-${System.nanoTime()}-${entry.name}")
        return runCatching {
            manager.withClient(profile) { client ->
                temp.outputStream().use { output -> client.download(location.path, output) }
            }
            DeletingInputStream(temp)
        }.getOrElse {
            temp.delete()
            null
        }
    }

    fun upload(entry: FileEntry, input: InputStream): Boolean {
        val location = entry.location as? Location.Remote ?: return false
        val profile = require(location.profileId)
        return runCatching {
            manager.withClient(profile) { client -> client.upload(location.path, input) }
            true
        }.getOrDefault(false)
    }

    fun writeText(entry: FileEntry, text: String): Boolean =
        upload(entry, text.byteInputStream())

    fun createFile(parent: Location.Remote, name: String): FileEntry? {
        val profile = require(parent.profileId)
        val path = remoteChildPath(parent.path, name)
        return runCatching {
            manager.withClient(profile) { client ->
                client.upload(path, ByteArrayInputStream(ByteArray(0)))
            }
            FileEntry(
                name = name,
                location = Location.Remote(parent.profileId, path),
                isDirectory = false,
                kind = kindFor(name, false),
            )
        }.getOrNull()
    }

    fun createDirectory(parent: Location.Remote, name: String): FileEntry? {
        val profile = require(parent.profileId)
        val path = remoteChildPath(parent.path, name)
        return runCatching {
            manager.withClient(profile) { client -> client.mkdir(path) }
            FileEntry(
                name = name,
                location = Location.Remote(parent.profileId, path),
                isDirectory = true,
                kind = EntryKind.FOLDER,
            )
        }.getOrNull()
    }

    fun delete(entry: FileEntry): Boolean {
        val location = entry.location as? Location.Remote ?: return false
        val profile = require(location.profileId)
        return runCatching {
            manager.withClient(profile) { client ->
                deleteRecursive(client, location.path, entry.isDirectory)
            }
            true
        }.getOrDefault(false)
    }

    private fun deleteRecursive(client: RemoteClient, path: String, isDirectory: Boolean) {
        if (isDirectory) {
            client.list(path).forEach { child ->
                deleteRecursive(client, child.path, child.isDirectory)
            }
        }
        client.delete(path, isDirectory)
    }

    fun rename(entry: FileEntry, newName: String): Boolean {
        val location = entry.location as? Location.Remote ?: return false
        val profile = require(location.profileId)
        val parent = remoteParentPath(location.path) ?: "/"
        return runCatching {
            manager.withClient(profile) { client ->
                client.rename(location.path, remoteChildPath(parent, newName))
            }
            true
        }.getOrDefault(false)
    }

    fun disconnect(profileId: String) = manager.disconnect(profileId)

    fun disconnectAll() = manager.disconnectAll()

    private class DeletingInputStream(private val file: File) : FileInputStream(file) {
        override fun close() {
            bestEffort { super.close() }
            file.delete()
        }
    }
}
