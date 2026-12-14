package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.automirrored.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.FolderOpen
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.ConflictPolicy
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.OrganizationAction
import com.anatej.filemanager.core.OrganizationGroup
import com.anatej.filemanager.core.OrganizationOptions
import com.anatej.filemanager.core.builtInOrganizationPresets
import com.anatej.filemanager.core.OrganizationStrategy
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.ClayButton
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.ClayScreenHeader
import com.anatej.filemanager.ui.ClaySwitch
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.GhostButton
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.theme.LocalClayPalette

@Composable
fun OrganizeScreen(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    val source = vm.organizeSource
    val options = vm.organizeOptions
    val plan = vm.organizePlan
    var confirmMove by remember { mutableStateOf(false) }
    var showFolderPicker by remember { mutableStateOf(false) }
    var expandedGroup by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        ClayScreenHeader(
            title = "Organize",
            navigationIcon = {
                ClayIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", vm::navigateBack, tint = palette.textSecondary)
            },
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                ClayCard {
                    Column(Modifier.fillMaxWidth()) {
                        Text("Source folder", color = palette.textMuted, style = MaterialTheme.typography.labelMedium)
                        Text(source?.path ?: "Choose a folder", color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.height(12.dp))
                    GhostButton(
                        text = "Change source",
                        onClick = {
                            vm.openOrganizePicker(source)
                            showFolderPicker = true
                        },
                        icon = Icons.Outlined.FolderOpen,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            item {
                SectionLabel("Organize by")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrganizationStrategy.entries.forEach { strategy ->
                        ClayChip(strategy.label, options.strategy == strategy, { vm.updateOrganizeOptions(options.copy(strategy = strategy)) })
                    }
                }
                Text(
                    when (options.strategy) {
                        OrganizationStrategy.TYPE -> "Creates folders such as Images, Videos, Documents, and Audio."
                        OrganizationStrategy.EXTENSION -> "Creates one folder per extension, such as JPG, PDF, or MP3."
                        OrganizationStrategy.DATE -> "Creates year-month folders from each file's modified date."
                        OrganizationStrategy.SIZE -> "Groups files into Small, Medium, Large, and Huge size bands."
                    },
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }

            item {
                SectionLabel("Presets")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    builtInOrganizationPresets().forEach { preset ->
                        ClayChip(preset.name, false, {
                            vm.updateOrganizeOptions(
                                preset.options.copy(
                                    action = options.action,
                                    includeHidden = options.includeHidden,
                                    conflictPolicy = options.conflictPolicy,
                                ),
                            )
                        })
                    }
                }
            }

            item {
                SectionLabel("Action")
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrganizationAction.entries.forEach { action ->
                        ClayChip(
                            action.label,
                            options.action == action,
                            { vm.updateOrganizeOptions(options.copy(action = action)) },
                        )
                    }
                }
            }

            item {
                ClayCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(
                            value = options.recursive,
                            role = Role.Switch,
                            onValueChange = { vm.updateOrganizeOptions(options.copy(recursive = it, preserveStructure = if (it) options.preserveStructure else false)) },
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Include subfolders", color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text("Scan files inside subfolders", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        ClaySwitch(checked = options.recursive, onCheckedChange = null)
                    }
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(
                            value = options.preserveStructure,
                            enabled = options.recursive,
                            role = Role.Switch,
                            onValueChange = { vm.updateOrganizeOptions(options.copy(preserveStructure = it)) },
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Preserve folder structure", color = if (options.recursive) palette.textPrimary else palette.textMuted, style = MaterialTheme.typography.bodyLarge)
                            Text("Keep subfolders inside each destination", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        ClaySwitch(checked = options.preserveStructure && options.recursive, onCheckedChange = null, enabled = options.recursive)
                    }
                }
            }

            item {
                ClayCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(
                            value = options.includeHidden,
                            role = Role.Switch,
                            onValueChange = { vm.updateOrganizeOptions(options.copy(includeHidden = it)) },
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Include hidden files", color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        ClaySwitch(checked = options.includeHidden, onCheckedChange = null)
                    }
                }
            }

            item {
                SectionLabel("When a name already exists")
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ConflictPolicy.entries.filter { it != ConflictPolicy.MERGE }.forEach { policy ->
                        ClayChip(policy.label(), options.conflictPolicy == policy, { vm.updateOrganizeOptions(options.copy(conflictPolicy = policy)) })
                    }
                }
            }

            item {
                SectionLabel("Preview")
            }

            when {
                vm.organizeLoading -> item {
                    ClayCard {
                        Text("Preparing preview…", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(12.dp))
                        ClayProgressBar(progress = null)
                    }
                }
                plan == null || plan.groups.isEmpty() -> item {
                    EmptyState(
                        Icons.Outlined.FolderOpen,
                        "Nothing to organize",
                        "No eligible top-level files were found in this folder.",
                    )
                }
                else -> {
                    item {
                        ClayCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CheckCircle, null, tint = palette.secondary, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(countLabel(plan.totalFiles, "file") + " ready", color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
                                    Text(formatBytes(plan.totalBytes) + " · " + countLabel(plan.groups.size, "destination folder"), color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    items(plan.groups, key = { it.destinationName }) { group ->
                        OrganizationGroupCard(
                            group = group,
                            expanded = expandedGroup == group.destinationName,
                            onToggle = { expandedGroup = if (expandedGroup == group.destinationName) null else group.destinationName },
                        )
                    }
                    if (plan.skipped > 0) {
                        item { Text(countLabel(plan.skipped, "item") + " skipped (folders or hidden files)", color = palette.textMuted, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }

        ClayButton(
            text = if (options.action == OrganizationAction.MOVE) "Move " + countLabel(plan?.totalFiles ?: 0, "file") else "Copy " + countLabel(plan?.totalFiles ?: 0, "file"),
            onClick = { if (options.action == OrganizationAction.MOVE) confirmMove = true else vm.executeOrganization() },
            enabled = plan != null && plan.groups.isNotEmpty() && !vm.organizeLoading,
            icon = if (options.action == OrganizationAction.MOVE) Icons.AutoMirrored.Outlined.DriveFileMove else Icons.Outlined.ContentCopy,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }

    if (showFolderPicker) {
        ClayDialog(
            onDismissRequest = { vm.closeOrganizePicker(); showFolderPicker = false },
            title = "Choose source folder",
            message = vm.organizePickerPath?.path ?: "Loading…",
            confirmLabel = "Use this folder",
            onConfirm = { vm.selectOrganizeFolder(); showFolderPicker = false },
            dismissLabel = "Cancel",
            onDismiss = { vm.closeOrganizePicker() },
            content = {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GhostButton("Up", onClick = vm::organizePickerUp)
                    Spacer(Modifier.weight(1f))
                    Text(
                        if (vm.organizePickerFolders.isEmpty() && !vm.organizePickerLoading) "No subfolders" else countLabel(vm.organizePickerFolders.size, "folder"),
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                if (vm.organizePickerLoading) {
                    ClayProgressBar(progress = null)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(vm.organizePickerFolders, key = { it.location.key }) { folder ->
                            Row(
                                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable {
                                    vm.navigateOrganizePicker(folder.location as Location.Local)
                                }.padding(horizontal = 8.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.FolderOpen, null, tint = palette.accentDeep, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(folder.name, color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            },
        )
    }

    if (confirmMove) {
        ClayDialog(
            onDismissRequest = { confirmMove = false },
            title = "Move files into folders?",
            message = "Moves the previewed files into the folders shown. Existing names follow your conflict policy.",
            confirmLabel = "Move files",
            onConfirm = { vm.executeOrganization() },
            dismissLabel = "Cancel",
        )
    }
}

@Composable
private fun OrganizationGroupCard(group: OrganizationGroup, expanded: Boolean, onToggle: () -> Unit) {
    val palette = LocalClayPalette.current
    ClayCard(
        onClick = onToggle,
        modifier = Modifier.semantics { stateDescription = if (expanded) "Expanded" else "Collapsed" },
        contentPadding = PaddingValues(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.FolderOpen, null, tint = palette.accentDeep, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(group.destinationName, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(countLabel(group.entries.size, "file") + " · " + formatBytes(group.totalBytes), color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
            }
            Text(if (expanded) "Hide" else "Preview", color = palette.accentDeep, style = MaterialTheme.typography.labelMedium)
        }
        if (expanded) {
            Spacer(Modifier.height(8.dp))
            group.entries.take(5).forEach { entry -> Text("• " + entry.name, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            if (group.entries.size > 5) Text("and " + (group.entries.size - 5) + " more…", color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun countLabel(count: Int, singular: String, plural: String = singular + "s"): String =
    "$count ${if (count == 1) singular else plural}"

private fun ConflictPolicy.label(): String = when (this) {
    ConflictPolicy.KEEP_BOTH -> "Keep both"
    ConflictPolicy.REPLACE -> "Replace"
    ConflictPolicy.SKIP -> "Skip"
    ConflictPolicy.MERGE -> "Merge"
}
