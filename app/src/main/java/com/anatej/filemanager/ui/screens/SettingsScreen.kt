package com.anatej.filemanager.ui.screens

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FormatLineSpacing
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.ClayAccent
import com.anatej.filemanager.core.RowDensity
import com.anatej.filemanager.core.ShadowDepth
import com.anatej.filemanager.core.ThemeMode
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayScreenHeader
import com.anatej.filemanager.ui.ClaySwitch
import com.anatej.filemanager.ui.ClayTextField
import com.anatej.filemanager.ui.ClayTonalButton
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.HostActions
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.ThinDivider
import com.anatej.filemanager.ui.theme.LocalClayPalette

/**
 * One registry drives both the normal settings page and search results, so the
 * two cannot drift apart. Rows are rendered inside a single [LazyColumn]; search
 * simply filters the registry and groups the survivors by section.
 */
@Composable
fun SettingsScreen(vm: FileManagerViewModel) {
    val host = LocalHostActions.current
    val focusManager = LocalFocusManager.current
    var query by rememberSaveable { mutableStateOf("") }
    var showThemeMode by remember { mutableStateOf(false) }
    var showAccent by remember { mutableStateOf(false) }
    var showShadow by remember { mutableStateOf(false) }
    var showSchedule by remember { mutableStateOf(false) }
    val registry = settingsRegistry(
        vm = vm,
        host = host,
        onThemeMode = { showThemeMode = true },
        onAccent = { showAccent = true },
        onShadow = { showShadow = true },
        onSchedule = { showSchedule = true },
    )
    val visible = if (query.isBlank()) registry else registry.filter { it.matches(query) }
    val searching = query.isNotBlank()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            SettingsHeader(onBack = { vm.navigateBack() })
        }

        item(key = "search") {
            ClayTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.padding(horizontal = 16.dp),
                placeholder = "Search settings",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
                imeAction = ImeAction.Search,
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                trailing = if (query.isNotEmpty()) {
                    {
                        ClayIconButton(
                            icon = Icons.Outlined.Close,
                            contentDescription = "Clear settings search",
                            onClick = { query = "" },
                            tint = LocalClayPalette.current.textMuted,
                        )
                    }
                } else {
                    null
                },
            )
        }

        if (searching && visible.isNotEmpty()) {
            item(key = "result-count") {
                Text(
                    text = "${visible.size} of ${registry.size} settings",
                    color = LocalClayPalette.current.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
        }

        if (searching && visible.isEmpty()) {
            item(key = "no-results") {
                EmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No matching settings",
                    message = "Nothing matches \"$query\". Try a different word.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        } else {
            SettingsGroup.entries.forEach { group ->
                val entries = visible.filter { it.group == group }
                if (entries.isNotEmpty()) {
                    item(key = "label-${group.name}") {
                        SectionLabel(
                            text = group.label,
                            modifier = Modifier
                                .padding(horizontal = 20.dp, vertical = 4.dp)
                                .semantics { heading() },
                        )
                    }
                    item(key = "card-${group.name}") {
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            SettingsGroupCard(entries)
                        }
                    }
                }
            }
        }
    }

    if (showThemeMode) {
        ClayDialog(
            onDismissRequest = { showThemeMode = false },
            title = "Theme mode",
            confirmLabel = "Done",
            onConfirm = { showThemeMode = false },
            onDismiss = { showThemeMode = false },
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.chunked(2).forEach { rowModes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowModes.forEach { mode ->
                                ClayChip(
                                    label = mode.label,
                                    selected = vm.themeMode == mode,
                                    onClick = { vm.updateThemeMode(mode) },
                                )
                            }
                        }
                    }
                    if (vm.themeMode == ThemeMode.SCHEDULE) {
                        Text(
                            text = "Dark hours are configured under Night schedule.",
                            color = LocalClayPalette.current.accentDeep,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            },
        )
    }

    if (showAccent) {
        ClayDialog(
            onDismissRequest = { showAccent = false },
            title = "Accent palette",
            confirmLabel = "Done",
            onConfirm = { showAccent = false },
            onDismiss = { showAccent = false },
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClayAccent.entries.chunked(2).forEach { rowAccents ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowAccents.forEach { accent ->
                                ClayChip(
                                    label = accent.label,
                                    selected = vm.clayAccent == accent,
                                    onClick = { vm.updateClayAccent(accent) },
                                )
                            }
                        }
                    }
                }
            },
        )
    }

    if (showShadow) {
        ClayDialog(
            onDismissRequest = { showShadow = false },
            title = "Shadow depth",
            confirmLabel = "Done",
            onConfirm = { showShadow = false },
            onDismiss = { showShadow = false },
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ShadowDepth.entries.chunked(2).forEach { rowDepths ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowDepths.forEach { depth ->
                                ClayChip(
                                    label = depth.label,
                                    selected = vm.shadowDepth == depth,
                                    onClick = { vm.updateShadowDepth(depth) },
                                )
                            }
                        }
                    }
                }
            },
        )
    }

    if (showSchedule) {
        ClayDialog(
            onDismissRequest = { showSchedule = false },
            title = "Night schedule",
            message = "Dark mode runs from ${formatHour(vm.scheduleStartHour)} to ${formatHour(vm.scheduleEndHour)}.",
            confirmLabel = "Done",
            onConfirm = { showSchedule = false },
            onDismiss = { showSchedule = false },
            content = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (vm.themeMode != ThemeMode.SCHEDULE) {
                        Text(
                            text = "Choosing a time enables Schedule mode.",
                            color = LocalClayPalette.current.accentDeep,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    ScheduleHourControls(vm)
                }
            },
        )
    }
}

@Composable
private fun ScheduleHourControls(vm: FileManagerViewModel) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        ScheduleHourRow(
            label = "Start",
            hour = vm.scheduleStartHour,
            onDecrease = { vm.updateSchedule((vm.scheduleStartHour + 23) % 24, vm.scheduleEndHour) },
            onIncrease = { vm.updateSchedule((vm.scheduleStartHour + 1) % 24, vm.scheduleEndHour) },
        )
        ScheduleHourRow(
            label = "End",
            hour = vm.scheduleEndHour,
            onDecrease = { vm.updateSchedule(vm.scheduleStartHour, (vm.scheduleEndHour + 23) % 24) },
            onIncrease = { vm.updateSchedule(vm.scheduleStartHour, (vm.scheduleEndHour + 1) % 24) },
        )
    }
}

@Composable
private fun ScheduleHourRow(
    label: String,
    hour: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    val palette = LocalClayPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = palette.textPrimary,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        ClayIconButton(
            icon = Icons.Outlined.Remove,
            contentDescription = "Decrease $label hour",
            onClick = onDecrease,
            tint = palette.accentDeep,
        )
        Box(
            modifier = Modifier.width(64.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = formatHour(hour),
                color = palette.textPrimary,
                style = MaterialTheme.typography.titleMedium,
            )
        }
        ClayIconButton(
            icon = Icons.Outlined.Add,
            contentDescription = "Increase $label hour",
            onClick = onIncrease,
            tint = palette.accentDeep,
        )
    }
}

private fun formatHour(hour: Int): String = "${hour.toString().padStart(2, '0')}:00"

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    ClayScreenHeader(
        title = "Settings",
        subtitle = "Appearance, behaviour and access",
        navigationIcon = {
            ClayIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                onClick = onBack,
                tint = LocalClayPalette.current.textSecondary,
            )
        },
    )
}

@Composable
private fun SettingsGroupCard(items: List<SettingItem>) {
    AnatejCard(contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
        items.forEachIndexed { index, item ->
            SettingRow(item)
            if (index < items.lastIndex) {
                ThinDivider(Modifier.padding(horizontal = 12.dp))
            }
        }
    }
}

@Composable
private fun SettingRow(item: SettingItem) {
    when (val control = item.control) {
        is SettingControl.Toggle -> SettingToggleRow(item, control)
        is SettingControl.Action -> SettingActionRow(item, control)
    }
}

@Composable
private fun SettingToggleRow(item: SettingItem, control: SettingControl.Toggle) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .toggleable(
                value = control.checked,
                enabled = control.enabled,
                role = Role.Switch,
                onValueChange = control.onChange,
            )
            .heightIn(min = 56.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingGlyph(item.icon, enabled = control.enabled)
        Spacer(Modifier.width(12.dp))
        SettingLabels(item, enabled = control.enabled)
        Spacer(Modifier.width(10.dp))
        ClaySwitch(
            checked = control.checked,
            onCheckedChange = null,
            enabled = control.enabled,
            modifier = Modifier.clearAndSetSemantics {},
        )
    }
}

@Composable
private fun SettingActionRow(item: SettingItem, control: SettingControl.Action) {
    val palette = LocalClayPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(enabled = control.enabled, role = Role.Button, onClick = control.onClick)
            .heightIn(min = 56.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SettingGlyph(item.icon, enabled = control.enabled)
        Spacer(Modifier.width(12.dp))
        SettingLabels(item, enabled = control.enabled)
        Spacer(Modifier.width(10.dp))
        ClayTonalButton(
            text = control.trailing,
            onClick = control.onClick,
            enabled = control.enabled,
        )
    }
}

@Composable
private fun RowScope.SettingLabels(item: SettingItem, enabled: Boolean) {
    val palette = LocalClayPalette.current
    Column(Modifier.weight(1f)) {
        Text(
            text = item.title,
            color = if (enabled) palette.textPrimary else palette.textMuted,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle,
            color = palette.textMuted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SettingGlyph(icon: ImageVector, enabled: Boolean = true) {
    val palette = LocalClayPalette.current
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (enabled) palette.accentDeep else palette.textMuted,
        modifier = Modifier.size(22.dp),
    )
}

// ------------------------------------------------------------------ registry

private enum class SettingsGroup(val label: String) {
    APPEARANCE("Appearance"),
    BROWSING("Browsing"),
    SAFETY("Safety"),
    STORAGE("Storage access"),
}

private sealed interface SettingControl {
    data class Toggle(
        val checked: Boolean,
        val enabled: Boolean = true,
        val onChange: (Boolean) -> Unit,
    ) : SettingControl

    data class Action(
        val trailing: String,
        val onClick: () -> Unit,
        val enabled: Boolean = true,
    ) : SettingControl
}

private data class SettingItem(
    val id: String,
    val group: SettingsGroup,
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val keywords: String,
    val control: SettingControl,
) {
    fun matches(query: String): Boolean {
        val terms = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return true
        val haystack = "$title $subtitle $keywords ${group.label}".lowercase()
        return terms.all { it in haystack }
    }
}

@Composable
private fun settingsRegistry(
    vm: FileManagerViewModel,
    host: HostActions,
    onThemeMode: () -> Unit,
    onAccent: () -> Unit,
    onShadow: () -> Unit,
    onSchedule: () -> Unit,
): List<SettingItem> = buildList {
    val dynamicColorAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    add(
        SettingItem(
            id = "theme-mode",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.DarkMode,
            title = "Theme mode",
            subtitle = "Light, dark, system or scheduled",
            keywords = "theme mode light dark system schedule appearance night day",
            control = SettingControl.Action(
                trailing = vm.themeMode.label,
                onClick = onThemeMode,
            ),
        ),
    )
    add(
        SettingItem(
            id = "accent-palette",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.Palette,
            title = "Accent palette",
            subtitle = "Colour used across the app",
            keywords = "accent palette colour color clay theme lavender mint sky rose amber ocean",
            control = SettingControl.Action(
                trailing = vm.clayAccent.label,
                onClick = onAccent,
            ),
        ),
    )
    add(
        SettingItem(
            id = "dynamic-color",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.ColorLens,
            title = "Dynamic color",
            subtitle = if (dynamicColorAvailable) "Match wallpaper colours" else "Requires Android 12+",
            keywords = "dynamic color material you monet wallpaper android 12",
            control = SettingControl.Toggle(
                checked = vm.dynamicColor && dynamicColorAvailable,
                enabled = dynamicColorAvailable,
                onChange = vm::updateDynamicColor,
            ),
        ),
    )
    add(
        SettingItem(
            id = "amoled-dark",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.DarkMode,
            title = "AMOLED dark",
            subtitle = "Pure black in dark mode",
            keywords = "amoled oled pure black dark mode pixels",
            control = SettingControl.Toggle(
                checked = vm.amoledDark,
                onChange = vm::updateAmoledDark,
            ),
        ),
    )
    add(
        SettingItem(
            id = "high-contrast",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.Contrast,
            title = "High contrast",
            subtitle = "Stronger borders and contrast",
            keywords = "high contrast accessibility borders visibility",
            control = SettingControl.Toggle(
                checked = vm.highContrast,
                onChange = vm::updateHighContrast,
            ),
        ),
    )
    add(
        SettingItem(
            id = "shadow-depth",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.Layers,
            title = "Shadow depth",
            subtitle = "Strength of surface shadows",
            keywords = "shadow depth elevation flat soft balanced deep clay",
            control = SettingControl.Action(
                trailing = vm.shadowDepth.label,
                onClick = onShadow,
            ),
        ),
    )
    add(
        SettingItem(
            id = "night-schedule",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.Schedule,
            title = "Night schedule",
            subtitle = "Dark-mode hours",
            keywords = "night schedule dark hours time start end automatic timer",
            control = SettingControl.Action(
                trailing = "${formatHour(vm.scheduleStartHour)} - ${formatHour(vm.scheduleEndHour)}",
                onClick = onSchedule,
            ),
        ),
    )
    add(
        SettingItem(
            id = "export-theme",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.FileDownload,
            title = "Export theme",
            subtitle = "Saves to Downloads",
            keywords = "export backup save theme appearance json",
            control = SettingControl.Action(
                trailing = "Export",
                onClick = vm::exportThemeSettings,
            ),
        ),
    )
    add(
        SettingItem(
            id = "import-theme",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.FileUpload,
            title = "Import theme",
            subtitle = "Restores from Downloads",
            keywords = "import restore load theme appearance json",
            control = SettingControl.Action(
                trailing = "Import",
                onClick = vm::importThemeSettings,
            ),
        ),
    )

    // Browsing -------------------------------------------------------------
    add(
        SettingItem(
            id = "thumbnails",
            group = SettingsGroup.BROWSING,
            icon = Icons.Outlined.Image,
            title = "Thumbnails",
            subtitle = "Preview images, videos and PDFs",
            keywords = "preview image video pdf thumbnails",
            control = SettingControl.Toggle(
                checked = vm.thumbnailsPref,
                onChange = vm::setThumbnails,
            ),
        ),
    )
    add(
        SettingItem(
            id = "row-density",
            group = SettingsGroup.BROWSING,
            icon = Icons.Outlined.FormatLineSpacing,
            title = "Row density",
            subtitle = "Comfortable or compact rows",
            keywords = "compact comfortable spacing density rows list",
            control = SettingControl.Action(
                trailing = vm.rowDensity.label,
                onClick = {
                    vm.updateRowDensity(
                        if (vm.rowDensity == RowDensity.COMFORTABLE) RowDensity.COMPACT else RowDensity.COMFORTABLE,
                    )
                },
            ),
        ),
    )

    // Safety ---------------------------------------------------------------
    add(
        SettingItem(
            id = "confirm-delete",
            group = SettingsGroup.SAFETY,
            icon = Icons.Outlined.DeleteOutline,
            title = "Confirm delete",
            subtitle = "Ask before removing items",
            keywords = "confirm delete confirmation removal",
            control = SettingControl.Toggle(
                checked = vm.confirmDeletePref,
                onChange = vm::setConfirmDelete,
            ),
        ),
    )
    add(
        SettingItem(
            id = "recycle-bin-toggle",
            group = SettingsGroup.SAFETY,
            icon = Icons.Outlined.RestoreFromTrash,
            title = "Recycle bin",
            subtitle = "Keep deleted items for 30 days",
            keywords = "recycle trash restore deleted retention",
            control = SettingControl.Toggle(
                checked = vm.recycleBinPref,
                onChange = vm::setRecycleBin,
            ),
        ),
    )
    add(
        SettingItem(
            id = "root-access",
            group = SettingsGroup.SAFETY,
            icon = Icons.Outlined.Security,
            title = "Root access",
            subtitle = if (vm.rootAvailable) "Browse system folders with su" else "No working su binary detected",
            keywords = "root su system protected advanced",
            control = SettingControl.Toggle(
                checked = vm.rootEnabled && vm.rootAvailable,
                enabled = vm.rootAvailable,
                onChange = vm::updateRootEnabled,
            ),
        ),
    )
    add(
        SettingItem(
            id = "sftp-host-keys",
            group = SettingsGroup.SAFETY,
            icon = Icons.Outlined.VpnKey,
            title = "SFTP host keys",
            subtitle = "Forget pinned host keys",
            keywords = "security sftp ssh fingerprint host key reset",
            control = SettingControl.Action(
                trailing = "Reset",
                onClick = vm::forgetSftpHostKeys,
            ),
        ),
    )

    // Storage access -------------------------------------------------------
    add(
        SettingItem(
            id = "all-files-access",
            group = SettingsGroup.STORAGE,
            icon = Icons.Outlined.Security,
            title = "All files access",
            subtitle = if (vm.storageGranted) "Shared storage access granted" else "Needed for shared storage and SD cards",
            keywords = "permission storage sd card shared files access",
            control = SettingControl.Action(
                trailing = if (vm.storageGranted) "Granted" else "Open",
                onClick = { host.requestStorageAccess() },
            ),
        ),
    )

}
