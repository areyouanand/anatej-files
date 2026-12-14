package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.BuildConfig
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.Wordmark
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

@Composable
fun AboutScreen(vm: FileManagerViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = vm::navigateBack) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = TextSecondary)
                }
                Column(Modifier.weight(1f)) {
                    Text("About", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
                    Text("Version, features and licence", color = TextMuted, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        item {
            AnatejCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(54.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(Gold.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Outlined.Folder, contentDescription = null, tint = Gold, modifier = Modifier.size(30.dp))
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Anatej Files", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            color = TextMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            BuildConfig.APPLICATION_ID,
                            color = TextMuted,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    "A local-first file manager with tabs, two swipeable windows, archives, a recycle bin, " +
                        "storage analysis, app backups and a soft, accessible claymorphism " +
                        "design language.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        item {
            SectionLabel("What is inside")
            Spacer(Modifier.height(8.dp))
            AnatejCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                AboutBullet("Local, SD and USB browsing with tabs and two swipeable windows")
                AboutBullet("Root explorer through su on rooted devices")
                AboutBullet("SAF cloud folders plus FTP, FTPS, SFTP, SMB and WebDAV")
                AboutBullet("ZIP, 7z, TAR, gzip, bzip2, xz and RAR archives")
                AboutBullet("Image, PDF, audio, video and text viewers")
                AboutBullet("Recycle bin, batch rename and storage analyzer")
                AboutBullet("SHA-256 checksums and AES-256-GCM file encryption")
                AboutBullet("Unified claymorphism design with smooth, reduced-motion-aware transitions")
                AboutBullet("No account, no analytics, no ads")
            }
        }

        item {
            SectionLabel("Privacy")
            Spacer(Modifier.height(8.dp))
            AnatejCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Security, contentDescription = null, tint = Gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Network access is opt-in", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "The app has no account, telemetry or cloud sync. The INTERNET permission is " +
                        "used only by remote servers you configure. Remote passwords are encrypted " +
                        "with a non-exportable Android Keystore key and are not uploaded.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "File encryption is AES-256-GCM with PBKDF2-HMAC-SHA256.",
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        item {
            SectionLabel("Open source")
            Spacer(Modifier.height(8.dp))
            AnatejCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Code, contentDescription = null, tint = Gold, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("GNU General Public License v3.0", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "This program is free software: you can redistribute it and/or modify it " +
                        "under the terms of the GPL-3.0. It is distributed in the hope that it " +
                        "will be useful, but WITHOUT ANY WARRANTY. The full licence text ships " +
                        "with the source tree in LICENSE.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Anatej Files is an independent implementation and is not affiliated with " +
                        "Solid File Explorer or any other commercial file manager.",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }

        item {
            SectionLabel("Built with")
            Spacer(Modifier.height(8.dp))
            AnatejCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                AboutBullet("Kotlin, Jetpack Compose and Material 3")
                AboutBullet("Apache Commons Compress, junrar and Commons Net")
                AboutBullet("sshj and BouncyCastle for SFTP")
                AboutBullet("jcifs-ng for SMB and OkHttp for WebDAV")
                AboutBullet("AndroidX DocumentFile, MediaStore and PdfRenderer")
            }
        }

        item {
            Column(
                Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Wordmark(compact = true)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Anatej Files ${BuildConfig.VERSION_NAME} · GPL-3.0",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }
    }
}

@Composable
private fun AboutBullet(text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(Gold.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Outlined.Check, contentDescription = null, tint = Gold, modifier = Modifier.size(13.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(text, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
    }
}
