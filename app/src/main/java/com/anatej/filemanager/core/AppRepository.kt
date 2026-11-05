package com.anatej.filemanager.core

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.provider.Settings
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AppEntry(
    val label: String,
    val packageName: String,
    val versionName: String,
    val apkPath: String,
    val size: Long,
    val system: Boolean,
)

class AppRepository(private val context: Context) {

    private val iconCache = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    suspend fun installed(): List<AppEntry> = withContext(Dispatchers.IO) {
        val manager = context.packageManager
        val packages = runCatching {
            manager.getInstalledApplications(PackageManager.GET_META_DATA)
        }.getOrDefault(emptyList())
        packages.mapNotNull { info ->
            runCatching {
                val label = manager.getApplicationLabel(info).toString()
                val apk = info.publicSourceDir ?: info.sourceDir ?: return@mapNotNull null
                AppEntry(
                    label = label,
                    packageName = info.packageName,
                    versionName = runCatching {
                        manager.getPackageInfo(info.packageName, 0).versionName ?: ""
                    }.getOrDefault(""),
                    apkPath = apk,
                    size = File(apk).length(),
                    system = (info.flags and ApplicationInfo.FLAG_SYSTEM) != 0,
                )
            }.getOrNull()
        }.sortedBy { it.label.lowercase() }
    }

    suspend fun icon(app: AppEntry, sizePx: Int): Bitmap? = withContext(Dispatchers.IO) {
        val key = "${app.packageName}|$sizePx"
        iconCache.get(key)?.let { return@withContext it }
        val bitmap = runCatching {
            val drawable = context.packageManager.getApplicationIcon(app.packageName)
            drawable.toBitmap(sizePx, sizePx)
        }.getOrNull()
        if (bitmap != null) iconCache.put(key, bitmap)
        bitmap
    }

    suspend fun backup(app: AppEntry, destination: File): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                destination.mkdirs()
                val safeName = app.label.replace(Regex("[^A-Za-z0-9._ -]"), "_").ifBlank {
                    app.packageName
                }
                var target = File(destination, "$safeName-${app.versionName.ifBlank { "app" }}.apk")
                var index = 1
                while (target.exists()) {
                    target = File(destination, "$safeName (${index++}).apk")
                }
                File(app.apkPath).copyTo(target)
                target
            }
        }

    fun launchIntent(app: AppEntry): Intent? =
        context.packageManager.getLaunchIntentForPackage(app.packageName)

    fun uninstallIntent(app: AppEntry): Intent =
        Intent(Intent.ACTION_DELETE, Uri.parse("package:${app.packageName}"))

    fun infoIntent(app: AppEntry): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}"))

    fun installIntent(apk: File): Intent =
        Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(
                Uri.parse("file://${apk.absolutePath}"),
                "application/vnd.android.package-archive",
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}
