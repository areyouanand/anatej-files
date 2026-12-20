package com.anatej.filemanager

import android.app.*
import android.content.Intent
import android.os.IBinder
import com.anatej.filemanager.core.TrashItem
import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.attribute.BasicFileAttributes

/** Keep the process eligible for foreground execution while the user switches apps. */
class TransferService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channel = "transfers"
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(channel, "File transfers", NotificationManager.IMPORTANCE_LOW)
        )
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        startForeground(41, Notification.Builder(this, channel)
            .setSmallIcon(R.drawable.ic_launcher_monochrome)
            .setContentTitle("Anatej Files")
            .setContentText("File transfers in progress")
            .setContentIntent(open).setOngoing(true).build())
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int, fgsType: Int) { stopSelf() }
}

data class QueuedTransfer(val id: String, val title: String, val start: () -> Unit)
data class UndoItem(val label: String, val change: LocalChange? = null, val trash: TrashItem? = null)

/** Never overwrite a replacement or restore a different file that now occupies the same path. */
class LocalChange private constructor(val original: File, val current: File, private val identity: Any,
                                      private val size: Long, private val modified: Long) {
    companion object {
        fun capture(original: File, current: File): LocalChange? = runCatching {
            val a = Files.readAttributes(current.toPath(), BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
            LocalChange(original, current, a.fileKey() ?: return null, a.size(), a.lastModifiedTime().toMillis())
        }.getOrNull()
    }

    fun restore(): Boolean = runCatching {
        val a = Files.readAttributes(current.toPath(), BasicFileAttributes::class.java, LinkOption.NOFOLLOW_LINKS)
        if (identity != a.fileKey() || size != a.size() || modified != a.lastModifiedTime().toMillis()) return false
        if (Files.exists(original.toPath(), LinkOption.NOFOLLOW_LINKS)) return false
        Files.move(current.toPath(), original.toPath())
        true
    }.getOrDefault(false)
}
