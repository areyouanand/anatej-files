package com.anatej.filemanager.core

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Non-secret app configuration. Bookmarks and remote profiles are the only
 * user data kept here; file contents never are.
 */
class Prefs(context: Context) : HostKeyStore {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("anatej.files.settings", Context.MODE_PRIVATE)

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name) ?: ThemeMode.SYSTEM.name
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var clayAccent: String
        get() = prefs.getString(KEY_CLAY_ACCENT, ClayAccent.LAVENDER.name) ?: ClayAccent.LAVENDER.name
        set(value) = prefs.edit().putString(KEY_CLAY_ACCENT, value).apply()

    var dynamicColor: Boolean
        get() = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        set(value) = prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, value).apply()

    var amoledDark: Boolean
        get() = prefs.getBoolean(KEY_AMOLED, false)
        set(value) = prefs.edit().putBoolean(KEY_AMOLED, value).apply()

    var highContrast: Boolean
        get() = prefs.getBoolean(KEY_HIGH_CONTRAST, false)
        set(value) = prefs.edit().putBoolean(KEY_HIGH_CONTRAST, value).apply()

    var shadowDepth: String
        get() = prefs.getString(KEY_SHADOW_DEPTH, ShadowDepth.BALANCED.name) ?: ShadowDepth.BALANCED.name
        set(value) = prefs.edit().putString(KEY_SHADOW_DEPTH, value).apply()

    var scheduleStartHour: Int
        get() = prefs.getInt(KEY_SCHEDULE_START, 22)
        set(value) = prefs.edit().putInt(KEY_SCHEDULE_START, value.coerceIn(0, 23)).apply()

    var scheduleEndHour: Int
        get() = prefs.getInt(KEY_SCHEDULE_END, 7)
        set(value) = prefs.edit().putInt(KEY_SCHEDULE_END, value.coerceIn(0, 23)).apply()

    var operationHistoryJson: String?
        get() = prefs.getString(KEY_OPERATION_HISTORY, null)
        set(value) = prefs.edit().putString(KEY_OPERATION_HISTORY, value).apply()

    var dragDropMove: Boolean
        get() = prefs.getBoolean(KEY_DRAG_DROP_MOVE, true)
        set(value) = prefs.edit().putBoolean(KEY_DRAG_DROP_MOVE, value).apply()

    var showHidden: Boolean
        get() = prefs.getBoolean(KEY_HIDDEN, false)
        set(value) = prefs.edit().putBoolean(KEY_HIDDEN, value).apply()

    var showThumbnails: Boolean
        get() = prefs.getBoolean(KEY_THUMBNAILS, true)
        set(value) = prefs.edit().putBoolean(KEY_THUMBNAILS, value).apply()

    var rowDensity: String
        get() = prefs.getString(KEY_DENSITY, RowDensity.COMFORTABLE.name) ?: RowDensity.COMFORTABLE.name
        set(value) = prefs.edit().putString(KEY_DENSITY, value).apply()

    var gridMode: Boolean
        get() = prefs.getBoolean(KEY_GRID, false)
        set(value) = prefs.edit().putBoolean(KEY_GRID, value).apply()

    var dualPane: Boolean
        get() = prefs.getBoolean(KEY_DUAL, false)
        set(value) = prefs.edit().putBoolean(KEY_DUAL, value).apply()

    var confirmDelete: Boolean
        get() = prefs.getBoolean(KEY_CONFIRM_DELETE, true)
        set(value) = prefs.edit().putBoolean(KEY_CONFIRM_DELETE, value).apply()

    var useRecycleBin: Boolean
        get() = prefs.getBoolean(KEY_TRASH, true)
        set(value) = prefs.edit().putBoolean(KEY_TRASH, value).apply()

    var rootEnabled: Boolean
        get() = prefs.getBoolean(KEY_ROOT, false)
        set(value) = prefs.edit().putBoolean(KEY_ROOT, value).apply()

    var sortMode: String
        get() = prefs.getString(KEY_SORT, SortMode.NAME.name) ?: SortMode.NAME.name
        set(value) = prefs.edit().putString(KEY_SORT, value).apply()

    var sortAscending: Boolean
        get() = prefs.getBoolean(KEY_SORT_ASC, true)
        set(value) = prefs.edit().putBoolean(KEY_SORT_ASC, value).apply()

    var foldersFirst: Boolean
        get() = prefs.getBoolean(KEY_FOLDERS_FIRST, true)
        set(value) = prefs.edit().putBoolean(KEY_FOLDERS_FIRST, value).apply()

    var lastLocationKey: String?
        get() = prefs.getString(KEY_LAST_LOCATION, null)
        set(value) = prefs.edit().putString(KEY_LAST_LOCATION, value).apply()

    var lastLocationSecondKey: String?
        get() = prefs.getString(KEY_LAST_LOCATION_SECOND, null)
        set(value) = prefs.edit().putString(KEY_LAST_LOCATION_SECOND, value).apply()

    var activePaneSecondary: Boolean
        get() = prefs.getBoolean(KEY_ACTIVE_SECONDARY, false)
        set(value) = prefs.edit().putBoolean(KEY_ACTIVE_SECONDARY, value).apply()

    fun sortSpec(): SortSpec = SortSpec(
        mode = runCatching { SortMode.valueOf(sortMode) }.getOrDefault(SortMode.NAME),
        ascending = sortAscending,
        foldersFirst = foldersFirst,
    )

    fun saveSort(spec: SortSpec) {
        prefs.edit()
            .putString(KEY_SORT, spec.mode.name)
            .putBoolean(KEY_SORT_ASC, spec.ascending)
            .putBoolean(KEY_FOLDERS_FIRST, spec.foldersFirst)
            .apply()
    }

    // ------------------------------------------------------------- bookmarks

    data class Bookmark(val label: String, val key: String)

    fun bookmarks(): List<Bookmark> {
        val raw = prefs.getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val objectValue = array.optJSONObject(i) ?: continue
                    val label = objectValue.optString("label")
                    val key = objectValue.optString("key")
                    if (key.isNotBlank()) add(Bookmark(label.ifBlank { key }, key))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun addBookmark(label: String, key: String) {
        val existing = bookmarks().filterNot { it.key == key }
        writeBookmarks(existing + Bookmark(label, key))
    }

    fun removeBookmark(key: String) {
        writeBookmarks(bookmarks().filterNot { it.key == key })
    }

    private fun writeBookmarks(items: List<Bookmark>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().put("label", item.label).put("key", item.key))
        }
        prefs.edit().putString(KEY_BOOKMARKS, array.toString()).apply()
    }

    // -------------------------------------------------------- recent searches

    fun recentSearches(): List<String> {
        val raw = prefs.getString(KEY_RECENT_SEARCHES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            (0 until array.length()).map { array.getString(it) }
        }.getOrDefault(emptyList())
    }

    fun addRecentSearch(query: String) {
        if (query.isBlank()) return
        val next = (listOf(query.trim()) + recentSearches().filterNot { it.equals(query, true) }).take(8)
        prefs.edit().putString(KEY_RECENT_SEARCHES, JSONArray(next).toString()).apply()
    }

    fun clearRecentSearches() {
        prefs.edit().remove(KEY_RECENT_SEARCHES).apply()
    }

    // ---------------------------------------------------------- SAF locations

    data class CloudFolder(val label: String, val treeUri: String)

    fun cloudFolders(): List<CloudFolder> {
        val raw = prefs.getString(KEY_CLOUD, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val objectValue = array.optJSONObject(i) ?: continue
                    val label = objectValue.optString("label")
                    val uri = objectValue.optString("uri")
                    if (uri.isNotBlank()) add(CloudFolder(label.ifBlank { "Cloud" }, uri))
                }
            }
        }.getOrDefault(emptyList())
    }

    fun addCloudFolder(label: String, treeUri: String) {
        val existing = cloudFolders().filterNot { it.treeUri == treeUri }
        writeCloud(existing + CloudFolder(label, treeUri))
    }

    fun removeCloudFolder(treeUri: String) {
        writeCloud(cloudFolders().filterNot { it.treeUri == treeUri })
    }

    private fun writeCloud(items: List<CloudFolder>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject().put("label", item.label).put("uri", item.treeUri))
        }
        prefs.edit().putString(KEY_CLOUD, array.toString()).apply()
    }

    // --------------------------------------------------------- remote profiles

    fun remoteProfiles(): List<RemoteProfile> {
        val raw = prefs.getString(KEY_REMOTE, null) ?: return emptyList()
        var needsMigration = false
        val profiles = runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val item = array.optJSONObject(i) ?: continue
                    val id = item.optString("id")
                    if (id.isBlank()) continue
                    val stored = item.optString("password")
                    val password = when {
                        stored.isEmpty() -> ""
                        stored.startsWith(PASSWORD_PREFIX) ->
                            CredentialCipher.decrypt(stored.removePrefix(PASSWORD_PREFIX)) ?: ""
                        else -> {
                            // Old unencrypted value: keep it in memory and rewrite it below.
                            needsMigration = true
                            stored
                        }
                    }
                    add(
                        RemoteProfile(
                            id = id,
                            type = RemoteType.fromName(item.optString("type")),
                            label = item.optString("label").ifBlank { item.optString("host") },
                            host = item.optString("host"),
                            port = item.optInt("port", RemoteType.fromName(item.optString("type")).defaultPort),
                            username = item.optString("username"),
                            password = password,
                            domain = item.optString("domain"),
                            basePath = normalizeRemotePath(item.optString("basePath", "/")),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
        if (needsMigration) writeRemoteProfiles(profiles)
        return profiles
    }

    fun remoteProfile(id: String): RemoteProfile? = remoteProfiles().firstOrNull { it.id == id }

    fun saveRemoteProfile(profile: RemoteProfile) {
        val next = remoteProfiles().filterNot { it.id == profile.id } + profile
        writeRemoteProfiles(next)
    }

    fun removeRemoteProfile(id: String) {
        writeRemoteProfiles(remoteProfiles().filterNot { it.id == id })
    }

    private fun writeRemoteProfiles(items: List<RemoteProfile>) {
        val array = JSONArray()
        items.forEach { profile ->
            array.put(
                JSONObject()
                    .put("id", profile.id)
                    .put("type", profile.type.name)
                    .put("label", profile.label)
                    .put("host", profile.host)
                    .put("port", profile.port)
                    .put("username", profile.username)
                    .put(
                        "password",
                        CredentialCipher.encrypt(profile.password)
                            ?.let { PASSWORD_PREFIX + it } ?: "",
                    )
                    .put("domain", profile.domain)
                    .put("basePath", profile.basePath),
            )
        }
        prefs.edit().putString(KEY_REMOTE, array.toString()).apply()
    }

    // -------------------------------------------------------------- recents

    fun recentLocations(): List<String> {
        val raw = prefs.getString(KEY_RECENT, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList { for (i in 0 until array.length()) add(array.optString(i)) }
        }.getOrDefault(emptyList())
    }

    fun pushRecent(key: String) {
        val next = (listOf(key) + recentLocations().filterNot { it == key }).take(12)
        val array = JSONArray()
        next.forEach(array::put)
        prefs.edit().putString(KEY_RECENT, array.toString()).apply()
    }

    // ------------------------------------------------------- SFTP host keys

    private fun hostKeys(): MutableMap<String, String> {
        val raw = prefs.getString(KEY_HOST_KEYS, null) ?: return mutableMapOf()
        return runCatching {
            val result = mutableMapOf<String, String>()
            val objectValue = JSONObject(raw)
            objectValue.keys().forEach { key ->
                result[key] = objectValue.optString(key)
            }
            result
        }.getOrDefault(mutableMapOf())
    }

    private fun writeHostKeys(keys: Map<String, String>) {
        val objectValue = JSONObject()
        keys.forEach { (key, fingerprint) -> objectValue.put(key, fingerprint) }
        prefs.edit().putString(KEY_HOST_KEYS, objectValue.toString()).apply()
    }

    override fun pinnedFingerprint(key: String): String? = hostKeys()[key]

    override fun rememberFingerprint(key: String, fingerprint: String) {
        val next = hostKeys().apply { put(key, fingerprint) }
        writeHostKeys(next)
    }

    override fun forgetFingerprints() {
        prefs.edit().remove(KEY_HOST_KEYS).apply()
    }

    private companion object {
        const val PASSWORD_PREFIX = "enc:"
        const val KEY_HOST_KEYS = "remote.hostKeys"
        const val KEY_OPERATION_HISTORY = "operations.history"
        const val KEY_THEME_MODE = "appearance.themeMode"
        const val KEY_CLAY_ACCENT = "appearance.clayAccent"
        const val KEY_DYNAMIC_COLOR = "appearance.dynamicColor"
        const val KEY_AMOLED = "appearance.amoledDark"
        const val KEY_HIGH_CONTRAST = "appearance.highContrast"
        const val KEY_SHADOW_DEPTH = "appearance.shadowDepth"
        const val KEY_SCHEDULE_START = "appearance.scheduleStartHour"
        const val KEY_SCHEDULE_END = "appearance.scheduleEndHour"
        const val KEY_DRAG_DROP_MOVE = "browser.dragDropMove"
        const val KEY_HIDDEN = "browser.hidden"
        const val KEY_THUMBNAILS = "browser.thumbnails"
        const val KEY_GRID = "browser.grid"
        const val KEY_DENSITY = "browser.rowDensity"
        const val KEY_DUAL = "browser.dualPane"
        const val KEY_CONFIRM_DELETE = "browser.confirmDelete"
        const val KEY_TRASH = "browser.recycleBin"
        const val KEY_ROOT = "browser.root"
        const val KEY_SORT = "browser.sort"
        const val KEY_SORT_ASC = "browser.sortAscending"
        const val KEY_FOLDERS_FIRST = "browser.foldersFirst"
        const val KEY_LAST_LOCATION = "browser.lastLocation"
        const val KEY_LAST_LOCATION_SECOND = "browser.lastLocation.second"
        const val KEY_ACTIVE_SECONDARY = "browser.activeWindow.second"
        const val KEY_RECENT_SEARCHES = "search.recent"
        const val KEY_BOOKMARKS = "bookmarks.items"
        const val KEY_CLOUD = "cloud.folders"
        const val KEY_REMOTE = "remote.profiles"
        const val KEY_RECENT = "browser.recent"
    }
}
