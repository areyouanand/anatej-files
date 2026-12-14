package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            ClayIconButton(Icons.AutoMirrored.Outlined.ArrowBack, "Back", vm::navigateBack, tint = palette.textSecondary)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Organize files", color = palette.textPrimary, style = MaterialTheme.typography.headlineSmall)
                Text("Preview first, then move or copy with confidence", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp, 4.dp, 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                ClayCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp).clip(MaterialTheme.shapes.large).background(palette.accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.FolderOpen, null, tint = palette.accentDeep, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Source folder", color = palette.textMuted, style = MaterialTheme.typography.labelMedium)
                            Text(source?.path ?: "Choose a folder", color = palette.textPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GhostButton("Choose folder", onClick = {
                            vm.openOrganizePicker(source)
                            showFolderPicker = true
                        })
                        GhostButton("Back to Files", onClick = vm::onBrowser)
                    }
                }
            }

            item {
                SectionLabel("Organize by")
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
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
                    modifier = Modifier.padding(top = 6.dp),
                )
            }

            item {
                SectionLabel("Presets")
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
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
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OrganizationAction.entries.forEach { action ->
                        ClayChip(
                            action.label,
                            options.action == action,
                            { vm.updateOrganizeOptions(options.copy(action = action)) },
                            leadingIcon = if (action == OrganizationAction.MOVE) Icons.AutoMirrored.Outlined.DriveFileMove else Icons.Outlined.ContentCopy,
                        )
                    }
                }
            }

            item {
                ClayCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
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
                            Text("Recursively scan files inside subfolders", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = options.recursive, onCheckedChange = null)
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
                            Text("Keep relative subfolders inside each destination group", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = options.preserveStructure && options.recursive, onCheckedChange = null, enabled = options.recursive)
                    }
                }
            }

            item {
                ClayCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(
                            value = options.includeHidden,
                            role = Role.Switch,
                            onValueChange = { vm.updateOrganizeOptions(options.copy(includeHidden = it)) },
                        ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Outlined.Visibility, null, tint = palette.accentDeep, modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Include hidden files", color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge)
                            Text("Also organize hidden dotfiles", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        Switch(checked = options.includeHidden, onCheckedChange = null)
                    }
                }
            }

            item {
                SectionLabel("When a name already exists")
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    ConflictPolicy.entries.filter { it != ConflictPolicy.MERGE }.forEach { policy ->
                        ClayChip(policy.label(), options.conflictPolicy == policy, { vm.updateOrganizeOptions(options.copy(conflictPolicy = policy)) })
                    }
                }
            }

            when {
                vm.organizeLoading -> item {
                    ClayCard {
                        Text("Preparing preview…", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(10.dp))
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
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(plan.totalFiles.toString() + " files ready", color = palette.textPrimary, style = MaterialTheme.typography.titleMedium)
                                    Text(formatBytes(plan.totalBytes) + " · " + plan.groups.size + " destination folders", color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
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
                        item { Text(plan.skipped.toString() + " item(s) skipped (folders or hidden files)", color = palette.textMuted, style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }

        ClayButton(
            text = if (options.action == OrganizationAction.MOVE) "Move " + (plan?.totalFiles ?: 0) + " files" else "Copy " + (plan?.totalFiles ?: 0) + " files",
            onClick = { if (options.action == OrganizationAction.MOVE) confirmMove = true else vm.executeOrganization() },
            enabled = plan != null && plan.groups.isNotEmpty() && !vm.organizeLoading,
            icon = if (options.action == OrganizationAction.MOVE) Icons.AutoMirrored.Outlined.DriveFileMove else Icons.Outlined.ContentCopy,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }

    if (showFolderPicker) {
        ClayDialog(
            onDismissRequest = { vm.closeOrganizePicker(); showFolderPicker = false },
            title = "Choose source folder",
            message = vm.organizePickerPath?.path ?: "Loading…",
            confirmLabel = "Organize this folder",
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
                        if (vm.organizePickerFolders.isEmpty() && !vm.organizePickerLoading) "No subfolders" else vm.organizePickerFolders.size.toString() + " folders",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                if (vm.organizePickerLoading) {
                    ClayProgressBar(progress = null)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        items(vm.organizePickerFolders, key = { it.location.key }) { folder ->
                            Row(
                                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable {
                                    vm.navigateOrganizePicker(folder.location as Location.Local)
                                }.padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Outlined.FolderOpen, null, tint = palette.accentDeep, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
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
            message = "The previewed files will be moved out of the source folder into the shown subfolders. Existing names follow your selected conflict policy.",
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
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.FolderOpen, null, tint = palette.accentDeep, modifier = Modifier.size(23.dp))
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(group.destinationName, color = palette.textPrimary, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(group.entries.size.toString() + " files · " + formatBytes(group.totalBytes), color = palette.textMuted, style = MaterialTheme.typography.bodySmall)
            }
            Text(if (expanded) "Hide" else "Preview", color = palette.accentDeep, style = MaterialTheme.typography.labelMedium)
        }
        if (expanded) {
            Spacer(Modifier.height(9.dp))
            group.entries.take(5).forEach { entry -> Text("• " + entry.name, color = palette.textSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis) }
            if (group.entries.size > 5) Text("and " + (group.entries.size - 5) + " more…", color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun ConflictPolicy.label(): String = when (this) {
    ConflictPolicy.KEEP_BOTH -> "Keep both"
    ConflictPolicy.REPLACE -> "Replace"
    ConflictPolicy.SKIP -> "Skip"
    ConflictPolicy.MERGE -> "Merge"
}
