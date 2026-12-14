package com.anatej.filemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.BuildConfig
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClaySpec
import com.anatej.filemanager.ui.theme.clayPressScale

@Suppress("UNUSED_PARAMETER")
@Composable
fun AppDrawer(
    vm: FileManagerViewModel,
    onClose: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAbout: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    ModalDrawerSheet(
        drawerContainerColor = palette.surfaceRaised,
        drawerContentColor = palette.textPrimary,
        drawerShape = RoundedCornerShape(topEnd = spec.cornerExtraLarge, bottomEnd = spec.cornerExtraLarge),
        modifier = Modifier.fillMaxHeight(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Wordmark()
            Spacer(Modifier.height(8.dp))

            if (vm.volumes.isNotEmpty()) {
                SectionLabel("Storage")
                vm.volumes.forEach { volume ->
                    DrawerItem(
                        Icons.Outlined.Storage,
                        volume.name,
                        subtitle = "${formatBytes(volume.freeBytes)} free of ${formatBytes(volume.totalBytes)}",
                        onClick = {
                            vm.openLocation(volume.location)
                            onClose()
                        },
                    )
                }
            }

            if (vm.bookmarks.isNotEmpty() || vm.cloudFolders.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                SectionLabel("Places")
                vm.bookmarks.forEach { bookmark ->
                    DrawerItem(
                        Icons.Outlined.BookmarkBorder,
                        bookmark.label,
                        onClick = {
                            vm.openBookmark(bookmark.key)
                            onClose()
                        },
                    )
                }
                vm.cloudFolders.forEach { cloud ->
                    DrawerItem(
                        Icons.Outlined.Cloud,
                        cloud.label,
                        onClick = {
                            vm.openCloudFolder(cloud.treeUri)
                            onClose()
                        },
                    )
                }
            }

            if (vm.rootAvailable) {
                Spacer(Modifier.height(12.dp))
                SectionLabel("Advanced")
                DrawerItem(
                    Icons.Outlined.Terminal,
                    "Root explorer",
                    subtitle = if (vm.rootEnabled) "Enabled" else "Enable in Settings",
                    onClick = {
                        if (vm.rootEnabled) vm.openRoot() else onOpenSettings()
                        onClose()
                    },
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                "Anatej Files ${BuildConfig.VERSION_NAME} · GPL-3.0",
                color = palette.textMuted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

@Composable
private fun DrawerItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = RoundedCornerShape(spec.cornerSmall)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clayPressScale(pressed, 0.98f)
            .clip(shape)
            .clickable(
                interactionSource = interaction,
                indication = clayIndication(),
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = palette.textPrimary,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
