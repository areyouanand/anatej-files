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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.BuildConfig
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.UpdateUiState
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayPrimaryButton
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.ClayScreenHeader
import com.anatej.filemanager.ui.ClayTextButton
import com.anatej.filemanager.ui.ClayTonalButton
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun AboutScreen(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ClayScreenHeader(
                title = "About",
                subtitle = "Version, features and licences",
                navigationIcon = {
                    ClayIconButton(
                        icon = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        onClick = vm::navigateBack,
                        tint = palette.textSecondary,
                    )
                },
            )
        }

        item {
            AnatejCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(54.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(palette.accent.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Outlined.Folder,
                            contentDescription = null,
                            tint = palette.accentDeep,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Anatej Files", color = palette.textPrimary, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            color = palette.textMuted,
                            style = MaterialTheme.typography.bodySmall,
                        )
                        Text(
                            BuildConfig.APPLICATION_ID,
                            color = palette.textMuted,
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionLabel("Updates")
                Spacer(Modifier.height(8.dp))
                ClayCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Current version ${BuildConfig.VERSION_NAME}",
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(12.dp))
                    if (BuildConfig.DEBUG) {
                        Text(
                            "Updates are checked on release builds",
                            color = palette.textSecondary,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    } else {
                        UpdatesContent(vm)
                    }
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionLabel("Features")
                Spacer(Modifier.height(8.dp))
                AnatejCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    AboutBullet("Local, SD and USB browsing with tabs and two windows")
                    AboutBullet("Root explorer through su on rooted devices")
                    AboutBullet("SAF cloud folders plus FTP, FTPS, SFTP, SMB and WebDAV")
                    AboutBullet("ZIP, 7z, TAR, gzip, bzip2, xz and RAR archives")
                    AboutBullet("Image, PDF, audio, video and text viewers")
                    AboutBullet("Recycle bin, batch rename and storage analyzer")
                    AboutBullet("SHA-256 checksums and AES-256-GCM file encryption")
                    AboutBullet("Reduced-motion-aware clay interactions")
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionLabel("Privacy")
                Spacer(Modifier.height(8.dp))
                AnatejCard {
                    Text("Network access is opt-in", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "The app has no account, telemetry or cloud sync. The INTERNET permission is " +
                            "used only by remote servers you configure. Remote passwords are encrypted " +
                            "with a non-exportable Android Keystore key and are not uploaded.",
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "File encryption is AES-256-GCM with PBKDF2-HMAC-SHA256.",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
                SectionLabel("Open source")
                Spacer(Modifier.height(8.dp))
                AnatejCard {
                    Text("GNU General Public License v3.0", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "This program is free software: you can redistribute it and/or modify it " +
                            "under the terms of the GPL-3.0. It is distributed in the hope that it " +
                            "will be useful, but WITHOUT ANY WARRANTY. The full licence text ships " +
                            "with the source tree in LICENSE.",
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Anatej Files is an independent implementation and is not affiliated with " +
                            "Solid File Explorer or any other commercial file manager.",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
        }

        item {
            Column(Modifier.padding(horizontal = 16.dp)) {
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
        }

    }
}

@Composable
private fun UpdatesContent(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    when (val state = vm.updateState) {
        UpdateUiState.Idle -> {
            ClayPrimaryButton(
                text = "Check for updates",
                onClick = vm::checkForUpdates,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        UpdateUiState.Checking -> {
            Text(
                "Checking for updates…",
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(10.dp))
            ClayProgressBar(progress = null)
        }

        is UpdateUiState.UpToDate -> {
            Text(
                "You have the latest version, ${state.current}",
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(12.dp))
            ClayTonalButton(
                text = "Check again",
                onClick = vm::checkForUpdates,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is UpdateUiState.Available -> {
            Text(
                "Version ${state.version} is available",
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleSmall,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                state.notes,
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 6,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Updates install over the existing app.",
                color = palette.textMuted,
                style = MaterialTheme.typography.labelSmall,
            )
            Spacer(Modifier.height(12.dp))
            ClayPrimaryButton(
                text = "Download and install",
                onClick = vm::downloadAndInstall,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(4.dp))
            ClayTextButton(
                text = "Not now",
                onClick = vm::dismissUpdate,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is UpdateUiState.Downloading -> {
            val progress = state.progress
            Text(
                if (progress != null) {
                    "Downloading update… ${(progress * 100).toInt()}%"
                } else {
                    "Downloading update…"
                },
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(10.dp))
            ClayProgressBar(progress = progress)
            if (state.totalBytes > 0L) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "${formatBytes(state.downloadedBytes)} of ${formatBytes(state.totalBytes)}",
                    color = palette.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Spacer(Modifier.height(6.dp))
            ClayTextButton(
                text = "Cancel",
                onClick = vm::cancelUpdate,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is UpdateUiState.Verifying -> {
            Text(
                "Verifying update…",
                color = palette.textSecondary,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(10.dp))
            ClayProgressBar(progress = null)
        }

        is UpdateUiState.Error -> {
            Text(
                state.message,
                color = palette.danger,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(12.dp))
            ClayTonalButton(
                text = "Try again",
                onClick = vm::checkForUpdates,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun AboutBullet(text: String) {
    val palette = LocalClayPalette.current
    Text(
        text = text,
        color = palette.textSecondary,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
    )
}
