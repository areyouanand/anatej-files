package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Lan
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.RemoteProfile
import com.anatej.filemanager.core.RemoteType
import com.anatej.filemanager.ui.AnatejTextField
import com.anatej.filemanager.ui.ClayBottomSheet
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayDropdownItem
import com.anatej.filemanager.ui.ClayDropdownMenu
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayScreenHeader
import com.anatej.filemanager.ui.ClayTextButton
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.PrimaryButton
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import java.util.UUID

@Composable
fun RemoteScreen(vm: FileManagerViewModel) {
    var showForm by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<RemoteProfile?>(null) }

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        ClayScreenHeader(
            title = "Remote storage",
            subtitle = "FTP, FTPS, SFTP, SMB and WebDAV",
            navigationIcon = {
                ClayIconButton(
                    icon = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Back",
                    onClick = { vm.navigateBack() },
                    tint = TextMuted,
                )
            },
            actions = {
                ClayIconButton(
                    icon = Icons.Outlined.Add,
                    contentDescription = "Add connection",
                    onClick = { editingProfile = null; showForm = true },
                    tint = Gold,
                )
            },
        )

        if (vm.remoteProfiles.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Cloud,
                title = "No remote connections",
                message = "Add an FTP/SFTP/SMB or WebDAV server to browse it beside local files.",
                action = {
                    PrimaryButton("Add connection", { editingProfile = null; showForm = true }, icon = Icons.Outlined.Add)
                },
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(vm.remoteProfiles, key = { it.id }) { profile ->
                    RemoteRow(
                        profile = profile,
                        onOpen = { vm.openRemoteProfile(profile) },
                        error = vm.remoteErrors[profile.id],
                        onRetry = { vm.retryRemote(profile) },
                        onEdit = { editingProfile = profile; showForm = true },
                        onDelete = {
                            vm.removeRemoteProfile(profile.id)
                        },
                        onDisconnect = { vm.disconnectRemote(profile.id) },
                    )
                }
                item {
                    Text(
                        "Passwords are encrypted with a non-exportable Android Keystore key. " +
                            "SFTP host keys are pinned on first use. Use a dedicated account where possible.",
                        color = TextMuted,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }

    if (showForm) {
        ClayBottomSheet(
            onDismissRequest = { showForm = false },
            title = if (editingProfile == null) "New connection" else "Edit connection",
        ) {
            RemoteForm(
                initial = editingProfile,
                onSave = { profile ->
                    vm.saveRemoteProfile(profile)
                    showForm = false
                },
                onCancel = { showForm = false },
            )
        }
    }
}

@Composable
private fun RemoteRow(
    profile: RemoteProfile,
    onOpen: () -> Unit,
    error: String?,
    onRetry: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDisconnect: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    ClayCard(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Gold.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (profile.type == RemoteType.SMB) Icons.Outlined.Lan else Icons.Outlined.Cloud,
                    contentDescription = null,
                    tint = Gold,
                    modifier = Modifier.size(21.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    profile.label,
                    color = TextPrimary,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "${profile.type.label} · ${profile.username}@${profile.host}:${profile.port}",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    profile.basePath,
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                error?.let {
                    Text(it, color = LocalClayPalette.current.danger, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    ClayTextButton(text = "Retry", onClick = onRetry)
                }
            }
            Box {
                ClayIconButton(
                    icon = Icons.Outlined.MoreVert,
                    contentDescription = "Actions",
                    onClick = { menu = true },
                    tint = TextMuted,
                )
                ClayDropdownMenu(
                    expanded = menu,
                    onDismissRequest = { menu = false },
                ) {
                    ClayDropdownItem(
                        text = "Edit",
                        leadingIcon = { Icon(Icons.Outlined.Edit, null, tint = Gold) },
                        onClick = { menu = false; onEdit() },
                    )
                    ClayDropdownItem(
                        text = "Retry connection",
                        leadingIcon = { Icon(Icons.Outlined.Refresh, null, tint = Gold) },
                        onClick = { menu = false; onRetry() },
                    )
                    ClayDropdownItem(
                        text = "Open",
                        leadingIcon = { Icon(Icons.Outlined.Terminal, null, tint = Gold) },
                        onClick = { menu = false; onOpen() },
                    )
                    ClayDropdownItem(
                        text = "Disconnect",
                        leadingIcon = { Icon(Icons.Outlined.Cloud, null, tint = Gold) },
                        onClick = { menu = false; onDisconnect() },
                    )
                    ClayDropdownItem(
                        text = "Remove",
                        leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = LocalClayPalette.current.danger) },
                        textColor = LocalClayPalette.current.danger,
                        onClick = { menu = false; onDelete() },
                    )
                }
            }
        }
    }
}

@Composable
private fun RemoteForm(initial: RemoteProfile?, onSave: (RemoteProfile) -> Unit, onCancel: () -> Unit) {
    var type by remember { mutableStateOf(initial?.type ?: RemoteType.FTP) }
    var label by remember { mutableStateOf(initial?.label ?: "") }
    var host by remember { mutableStateOf(initial?.host ?: "") }
    var port by remember { mutableStateOf((initial?.port ?: type.defaultPort).toString()) }
    var username by remember { mutableStateOf(initial?.username ?: "") }
    var password by remember { mutableStateOf(initial?.password ?: "") }
    var domain by remember { mutableStateOf(initial?.domain ?: "") }
    var basePath by remember { mutableStateOf(initial?.basePath ?: "/") }
    var typeMenu by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(SurfaceRaised.copy(alpha = 0.6f))
                    .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
                    .padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(type.label, color = TextPrimary, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                ClayTextButton(text = "Change", onClick = { typeMenu = true })
            }
            ClayDropdownMenu(
                expanded = typeMenu,
                onDismissRequest = { typeMenu = false },
            ) {
                RemoteType.entries.forEach { option ->
                    ClayDropdownItem(
                        text = option.label,
                        onClick = {
                            type = option
                            port = option.defaultPort.toString()
                            typeMenu = false
                        },
                    )
                }
            }
        }
        AnatejTextField(label = "Display name", value = label, onValueChange = { label = it }, placeholder = "Home server")
        AnatejTextField(
            label = if (type == RemoteType.WEBDAV) "URL or host" else "Host",
            value = host,
            onValueChange = { host = it },
            placeholder = when (type) {
                RemoteType.WEBDAV -> "https://server.example.com"
                RemoteType.SMB -> "192.168.1.10"
                else -> "server.example.com"
            },
        )
        AnatejTextField(
            label = "Port",
            value = port,
            onValueChange = { port = it.filter(Char::isDigit) },
            keyboardType = KeyboardType.Number,
        )
        AnatejTextField(label = "Username", value = username, onValueChange = { username = it })
        AnatejTextField(
            label = "Password",
            value = password,
            onValueChange = { password = it },
            visualTransformation = PasswordVisualTransformation(),
        )
        if (type == RemoteType.SMB) {
            AnatejTextField(label = "Domain (optional)", value = domain, onValueChange = { domain = it })
        }
        AnatejTextField(
            label = "Start path",
            value = basePath,
            onValueChange = { basePath = it },
            placeholder = "/",
        )
        Spacer(Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PrimaryButton(
                text = "Save connection",
                enabled = host.isNotBlank(),
                onClick = {
                    val parsedPort = port.toIntOrNull() ?: type.defaultPort
                    onSave(
                        RemoteProfile(
                            id = initial?.id ?: UUID.randomUUID().toString(),
                            type = type,
                            label = label.ifBlank { host },
                            host = host.trim(),
                            port = parsedPort,
                            username = username,
                            password = password,
                            domain = domain,
                            basePath = basePath.ifBlank { "/" },
                        ),
                    )
                },
            )
            ClayTextButton(text = "Cancel", onClick = onCancel)
        }
    }
}
