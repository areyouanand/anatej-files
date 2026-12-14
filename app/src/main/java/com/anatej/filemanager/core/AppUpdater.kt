package com.anatej.filemanager.core

import android.content.Context
import android.os.SystemClock
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.job
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URI
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

/** Result of a GitHub update check or download. */
sealed interface UpdateResult {
    data class UpToDate(val current: String) : UpdateResult
    data class Available(
        val latestVersion: String,
        val notes: String,
        val htmlUrl: String,
        val apkFile: File? = null,
    ) : UpdateResult
    data class Error(val message: String) : UpdateResult
}

data class UpdateAsset(
    val name: String,
    val downloadUrl: String,
    val size: Long,
)

data class UpdateRelease(
    val tagName: String,
    val version: String,
    val name: String,
    val notes: String,
    val htmlUrl: String,
    val assets: List<UpdateAsset>,
)

/**
 * Checks GitHub Releases for a newer Anatej Files build, downloads the universal
 * APK and verifies it against the release's SHA256SUMS.txt before exposing it.
 */
class AppUpdater(private val context: Context) {

    /** Populated by [checkForUpdate] when a newer release is found. */
    var lastRelease: UpdateRelease? = null
        private set

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .retryOnConnectionFailure(true)
        .build()

    /**
     * Queries the latest GitHub release and compares it with [currentVersion].
     * Returns [UpdateResult.UpToDate], [UpdateResult.Available] (without an
     * [UpdateResult.Available.apkFile]) or [UpdateResult.Error].
     */
    suspend fun checkForUpdate(currentVersion: String): UpdateResult {
        return try {
            val json = withValidatedResponse(
                initialUrl = RELEASES_API_URL,
                accept = "application/vnd.github+json",
                allowedHosts = API_HOSTS,
            ) { response ->
                readLimitedText(
                    response.body ?: throw IOException("GitHub returned an empty response"),
                    MAX_JSON_BYTES,
                )
            }
            val release = parseRelease(json)
            lastRelease = release
            val current = parseVersion(currentVersion)
                ?: return UpdateResult.Error("Could not determine the installed version")
            val latest = parseVersion(release.version)
                ?: return UpdateResult.Error("The latest release has an invalid version")
            if (compareVersions(latest, current) <= 0) {
                UpdateResult.UpToDate(currentVersion)
            } else {
                UpdateResult.Available(
                    latestVersion = release.version,
                    notes = release.notes,
                    htmlUrl = release.htmlUrl,
                    apkFile = null,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpdateResult.Error(friendlyMessage(e, "Could not check for updates"))
        }
    }

    /**
     * Downloads the universal APK and SHA256SUMS.txt for [release], verifies the
     * APK hash, and returns [UpdateResult.Available] with the verified file on
     * success. The partial file is removed on failure or cancellation.
     */
    suspend fun downloadAndVerify(
        release: UpdateRelease,
        onProgress: suspend (downloaded: Long, total: Long) -> Unit = { _, _ -> },
        onVerifying: suspend () -> Unit = {},
    ): UpdateResult {
        val apkAsset = release.assets.firstOrNull { it.name == APK_ASSET_NAME }
            ?: return UpdateResult.Error("This release does not include $APK_ASSET_NAME")
        val sumsAsset = release.assets.firstOrNull { it.name == CHECKSUMS_ASSET_NAME }
            ?: return UpdateResult.Error("This release does not include $CHECKSUMS_ASSET_NAME")

        val updatesDir = File(context.filesDir, "cache/updates")
        val target = File(updatesDir, APK_ASSET_NAME)
        val temp = File(updatesDir, "$APK_ASSET_NAME.part")

        return try {
            if (!updatesDir.exists() && !updatesDir.mkdirs()) {
                throw IOException("Could not prepare the updates folder")
            }
            if (target.exists()) target.delete()
            if (temp.exists()) temp.delete()
            if (apkAsset.size > 0L && updatesDir.usableSpace in 1 until apkAsset.size) {
                throw IOException("Not enough free space to download the update")
            }

            var totalBytes = apkAsset.size
            withValidatedResponse(
                initialUrl = apkAsset.downloadUrl,
                accept = "application/octet-stream",
                allowedHosts = DOWNLOAD_HOSTS,
            ) { response ->
                val body = response.body ?: throw IOException("The update download was empty")
                val contentLength = body.contentLength()
                if (totalBytes <= 0L && contentLength > 0L) totalBytes = contentLength
                var downloaded = 0L
                var lastReportedBytes = -1L
                var lastReportedAt = 0L
                temp.outputStream().buffered().use { output ->
                    body.byteStream().use { input ->
                        val buffer = ByteArray(64 * 1024)
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloaded += read
                            val now = SystemClock.elapsedRealtime()
                            if (lastReportedBytes < 0L ||
                                downloaded == totalBytes ||
                                downloaded - lastReportedBytes >= 256 * 1024 ||
                                now - lastReportedAt >= 100L
                            ) {
                                onProgress(downloaded, totalBytes)
                                lastReportedBytes = downloaded
                                lastReportedAt = now
                            }
                        }
                    }
                    output.flush()
                }
                if (downloaded <= 0L) throw IOException("The update download was empty")
                if (apkAsset.size > 0L && downloaded != apkAsset.size) {
                    throw IOException("The download size did not match the release")
                }
                if (totalBytes > 0L && downloaded != totalBytes) {
                    throw IOException("The update download was incomplete")
                }
            }

            currentCoroutineContext().ensureActive()
            onVerifying()

            val checksumsText = withValidatedResponse(
                initialUrl = sumsAsset.downloadUrl,
                accept = "text/plain",
                allowedHosts = DOWNLOAD_HOSTS,
            ) { response ->
                readLimitedText(
                    response.body ?: throw IOException("The checksum file was empty"),
                    MAX_CHECKSUM_BYTES,
                )
            }
            val expected = parseChecksumFor(checksumsText, APK_ASSET_NAME)
                ?: throw IOException("The checksum file does not list $APK_ASSET_NAME")
            val actual = sha256(temp)
            if (!actual.equals(expected, ignoreCase = true)) {
                throw IOException("Checksum verification failed for $APK_ASSET_NAME")
            }

            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                if (!temp.delete()) temp.deleteOnExit()
            }
            UpdateResult.Available(
                latestVersion = release.version,
                notes = release.notes,
                htmlUrl = release.htmlUrl,
                apkFile = target,
            )
        } catch (e: CancellationException) {
            temp.delete()
            throw e
        } catch (e: Exception) {
            temp.delete()
            target.delete()
            UpdateResult.Error(friendlyMessage(e, "Could not download the update"))
        }
    }

    private suspend fun <T> withValidatedResponse(
        initialUrl: String,
        accept: String,
        allowedHosts: Set<String>,
        block: suspend (Response) -> T,
    ): T {
        var current = initialUrl
        var redirects = 0
        while (true) {
            validateUrl(current, allowedHosts)
            val builder = Request.Builder()
                .url(current)
                .header("Accept", accept)
                .header("User-Agent", USER_AGENT)
            if (allowedHosts == API_HOSTS) {
                builder.header("X-GitHub-Api-Version", "2022-11-28")
            }
            val request = builder.build()
            var redirectLocation: String? = null
            var outcome: Any? = null
            var completed = false
            executeWithCancellation(request) { response ->
                if (response.isRedirect) {
                    redirectLocation = response.header("Location")
                        ?: throw IOException("The server sent a redirect without a location")
                } else {
                    if (!response.isSuccessful) throw IOException(httpErrorMessage(response.code))
                    outcome = block(response)
                    completed = true
                }
            }
            if (completed) {
                @Suppress("UNCHECKED_CAST")
                return outcome as T
            }
            val location = redirectLocation
                ?: throw IOException("The request was redirected without a target")
            val resolved = try {
                URI(current).resolve(location).toString()
            } catch (e: Exception) {
                throw IOException("The server sent an invalid redirect")
            }
            validateUrl(resolved, allowedHosts)
            redirects++
            if (redirects > MAX_REDIRECTS) throw IOException("Too many redirects")
            current = resolved
        }
    }

    private suspend fun <T> executeWithCancellation(
        request: Request,
        block: suspend (Response) -> T,
    ): T {
        val call = http.newCall(request)
        val context = currentCoroutineContext()
        val handle = context.job.invokeOnCompletion { cause ->
            if (cause != null) call.cancel()
        }
        try {
            context.ensureActive()
            call.execute().use { response ->
                return block(response)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            context.ensureActive()
            throw e
        } finally {
            handle.dispose()
        }
    }

    private fun validateUrl(url: String, allowedHosts: Set<String>) {
        val parsed = url.toHttpUrlOrNull() ?: throw IOException("Invalid update link")
        if (!parsed.isHttps) throw IOException("Update links must use https")
        if (parsed.port != 443) throw IOException("Update links must use the standard https port")
        if (parsed.host.lowercase() !in allowedHosts) {
            throw IOException("Update link points to an untrusted host")
        }
        if (parsed.username.isNotEmpty() || parsed.password.isNotEmpty()) {
            throw IOException("Update links must not contain credentials")
        }
    }

    private fun parseRelease(json: String): UpdateRelease {
        val root = try {
            JSONObject(json)
        } catch (e: Exception) {
            throw IOException("GitHub returned an invalid response")
        }
        val tag = root.optString("tag_name").trim()
        if (tag.isEmpty()) throw IOException("The latest release has no version tag")
        val version = tag.removePrefix("v").removePrefix("V")
        if (parseVersion(version) == null) {
            throw IOException("The latest release has an invalid version")
        }
        val name = root.optString("name").trim().ifBlank { tag }
        val notes = root.optString("body").trim().ifBlank { "No release notes were provided." }
        val htmlUrl = root.optString("html_url").trim()
            .takeIf { isValidReleasePage(it) }
            ?: RELEASE_PAGE_URL
        val assets = mutableListOf<UpdateAsset>()
        val array = root.optJSONArray("assets")
        if (array != null) {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val assetName = item.optString("name").trim()
                val url = item.optString("browser_download_url").trim()
                if (assetName.isEmpty() || url.isEmpty()) continue
                assets += UpdateAsset(
                    name = assetName,
                    downloadUrl = url,
                    size = item.optLong("size", 0L).coerceAtLeast(0L),
                )
            }
        }
        return UpdateRelease(
            tagName = tag,
            version = version,
            name = name,
            notes = notes,
            htmlUrl = htmlUrl,
            assets = assets,
        )
    }

    private fun isValidReleasePage(url: String): Boolean {
        val parsed = url.toHttpUrlOrNull() ?: return false
        return parsed.isHttps &&
            parsed.port == 443 &&
            parsed.host.equals("github.com", ignoreCase = true) &&
            parsed.username.isEmpty() &&
            parsed.password.isEmpty()
    }

    private fun readLimitedText(body: ResponseBody, maxBytes: Long): String {
        val out = ByteArrayOutputStream()
        body.byteStream().use { input ->
            val buffer = ByteArray(8192)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                total += read
                if (total > maxBytes) throw IOException("The server response is too large")
                out.write(buffer, 0, read)
            }
        }
        return out.toString(Charsets.UTF_8.name())
    }

    private suspend fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(128 * 1024)
        file.inputStream().buffered().use { input ->
            while (true) {
                currentCoroutineContext().ensureActive()
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun parseChecksumFor(text: String, fileName: String): String? {
        var result: String? = null
        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            val parts = line.split(' ', '\t').filter { it.isNotEmpty() }
            if (parts.size < 2) continue
            val hash = parts[0].lowercase()
            if (hash.length != 64 || !hash.all { it in '0'..'9' || it in 'a'..'f' }) continue
            var name = parts.subList(1, parts.size).joinToString(" ").trim()
            if (name.startsWith("*")) name = name.substring(1)
            name = name.substringAfterLast('/')
            if (name == fileName) {
                if (result != null && result != hash) {
                    throw IOException("The checksum file has conflicting entries for $fileName")
                }
                result = hash
            }
        }
        return result
    }

    private fun parseVersion(raw: String): IntArray? {
        val cleaned = raw.trim().removePrefix("v").removePrefix("V")
        val core = cleaned.substringBefore('-').substringBefore('+').trim()
        if (core.isEmpty()) return null
        val tokens = core.split('.')
        if (tokens.size > 3) return null
        val numbers = IntArray(3)
        for (index in tokens.indices) {
            val token = tokens[index]
            if (token.isEmpty() || token.any { !it.isDigit() }) return null
            numbers[index] = token.toIntOrNull() ?: return null
        }
        return numbers
    }

    private fun compareVersions(latest: IntArray, current: IntArray): Int {
        for (index in 0..2) {
            val difference = latest[index].compareTo(current[index])
            if (difference != 0) return difference
        }
        return 0
    }

    private fun httpErrorMessage(code: Int): String = when (code) {
        403, 429 -> "GitHub rate limit reached. Try again later."
        404 -> "No release was found on GitHub."
        else -> "GitHub returned HTTP $code."
    }

    private fun friendlyMessage(error: Exception, fallback: String): String = when (error) {
        is UnknownHostException -> "No internet connection. Check your network and try again."
        is SocketTimeoutException -> "The update server timed out. Try again."
        is SSLException -> "Could not establish a secure connection to GitHub."
        else -> error.message?.takeIf { it.isNotBlank() } ?: fallback
    }

    companion object {
        const val RELEASES_API_URL =
            "https://api.github.com/repos/areyouanand/anatej-files/releases/latest"
        const val RELEASE_PAGE_URL = "https://github.com/areyouanand/anatej-files/releases/latest"
        const val APK_ASSET_NAME = "app-universal-release.apk"
        const val CHECKSUMS_ASSET_NAME = "SHA256SUMS.txt"

        private const val USER_AGENT = "AnatejFiles-Android"
        private const val MAX_REDIRECTS = 5
        private const val MAX_JSON_BYTES = 2L * 1024L * 1024L
        private const val MAX_CHECKSUM_BYTES = 512L * 1024L
        private val API_HOSTS = setOf("api.github.com")
        private val DOWNLOAD_HOSTS = setOf("github.com", "objects.githubusercontent.com")
    }
}
