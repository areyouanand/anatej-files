package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.PrimaryButton
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(vm: FileManagerViewModel) {
    var showForm by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<RemoteProfile?>(null) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { vm.navigateBack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = TextMuted)
            }
            Column(Modifier.weight(1f)) {
                Text("Remote storage", color = TextPrimary, style = MaterialTheme.typography.titleLarge)
                Text(
                    "FTP, FTPS, SFTP, SMB and WebDAV",
                    color = TextMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            IconButton(onClick = { editingProfile = null; showForm = true }) {
                Icon(Icons.Outlined.Add, contentDescription = "Add connection", tint = Gold)
            }
        }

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
        ModalBottomSheet(
            onDismissRequest = { showForm = false },
            sheetState = sheetState,
            containerColor = Surface,
            contentColor = TextPrimary,
            shape = MaterialTheme.shapes.extraLarge,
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
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Surface.copy(alpha = 0.55f))
            .border(1.dp, OutlineSoft.copy(alpha = 0.5f), MaterialTheme.shapes.medium)
            .clickable(onClick = onOpen)
            .padding(horizontal = 12.dp, vertical = 10.dp),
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
                Text(it, color = com.anatej.filemanager.ui.theme.Rose, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                TextButton(onClick = onRetry) { Text("Retry", color = Gold) }
            }
        }
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "Actions", tint = TextMuted, modifier = Modifier.size(17.dp))
            }
            DropdownMenu(
                expanded = menu,
                onDismissRequest = { menu = false },
                containerColor = SurfaceRaised,
                shape = MaterialTheme.shapes.medium,
            ) {
                DropdownMenuItem(
                    text = { Text("Edit", color = TextPrimary) },
                    leadingIcon = { Icon(Icons.Outlined.Edit, null, tint = Gold) },
                    onClick = { menu = false; onEdit() },
                )
                DropdownMenuItem(
                    text = { Text("Retry connection", color = TextPrimary) },
                    leadingIcon = { Icon(Icons.Outlined.Refresh, null, tint = Gold) },
                    onClick = { menu = false; onRetry() },
                )
                DropdownMenuItem(
                    text = { Text("Open", color = TextPrimary) },
                    leadingIcon = { Icon(Icons.Outlined.Terminal, null, tint = Gold) },
                    onClick = { menu = false; onOpen() },
                )
                DropdownMenuItem(
                    text = { Text("Disconnect", color = TextPrimary) },
                    leadingIcon = { Icon(Icons.Outlined.Cloud, null, tint = Gold) },
                    onClick = { menu = false; onDisconnect() },
                )
                DropdownMenuItem(
                    text = { Text("Remove", color = com.anatej.filemanager.ui.theme.Rose) },
                    leadingIcon = { Icon(Icons.Outlined.Delete, null, tint = com.anatej.filemanager.ui.theme.Rose) },
                    onClick = { menu = false; onDelete() },
                )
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
            .padding(bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        SectionLabel(if (initial == null) "New connection" else "Edit connection")
        Spacer(Modifier.height(4.dp))
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(SurfaceRaised.copy(alpha = 0.6f))
                    .border(1.dp, OutlineSoft, MaterialTheme.shapes.medium)
                    .clickable { typeMenu = true }
                    .padding(horizontal = 14.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(type.label, color = TextPrimary, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Text("CHANGE", color = Gold, style = MaterialTheme.typography.labelSmall)
            }
            DropdownMenu(
                expanded = typeMenu,
                onDismissRequest = { typeMenu = false },
                containerColor = SurfaceRaised,
            ) {
                RemoteType.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label, color = TextPrimary) },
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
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
            Text(
                "Cancel",
                color = Gold,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            )
        }
    }
}
