package com.anatej.filemanager.ui.screens

import android.os.Build
import android.os.Environment
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.FormatLineSpacing
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.outlined.VerticalSplit
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.anatej.filemanager.BuildConfig
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.ClayAccent
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.RowDensity
import com.anatej.filemanager.core.ShadowDepth
import com.anatej.filemanager.core.ThemeMode
import com.anatej.filemanager.ui.AnatejCard
import com.anatej.filemanager.ui.AnatejTextField
import com.anatej.filemanager.ui.ClayButton
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.GhostButton
import com.anatej.filemanager.ui.HostActions
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.PrimaryButton
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.ThinDivider
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary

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
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            SettingsHeader(onBack = { vm.navigateBack() })
        }

        item(key = "search") {
            AnatejTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Search settings",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
                imeAction = ImeAction.Search,
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                trailing = if (query.isNotEmpty()) {
                    {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear settings search", tint = TextMuted)
                        }
                    }
                } else {
                    null
                },
            )
        }

        if (searching && visible.isNotEmpty()) {
            item(key = "result-count") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${visible.size} of ${registry.size} settings",
                        color = TextMuted,
                        style = MaterialTheme.typography.labelSmall,
                    )
                    Spacer(Modifier.weight(1f))
                    GhostButton("Clear", onClick = { query = "" })
                }
            }
        }

        if (searching && visible.isEmpty()) {
            item(key = "no-results") {
                EmptyState(
                    icon = Icons.Outlined.Search,
                    title = "No matching settings",
                    message = "Nothing matches \"$query\". Try a different word.",
                    action = {
                        PrimaryButton("Show all settings", onClick = { query = "" })
                    },
                )
            }
        } else {
            if (!searching) {
                item(key = "theme-preview") {
                    ThemePreviewCard()
                }
            }
            SettingsGroup.entries.forEach { group ->
                val entries = visible.filter { it.group == group }
                if (entries.isNotEmpty()) {
                    item(key = "label-${group.name}") {
                        SectionLabel(
                            text = group.label,
                            modifier = Modifier.semantics { heading() },
                        )
                    }
                    item(key = "card-${group.name}") {
                        SettingsGroupCard(entries)
                    }
                }
            }
        }
    }

    if (showThemeMode) {
        ClayDialog(
            onDismissRequest = { showThemeMode = false },
            title = "Theme mode",
            message = "Dark mode uses a matching low-light clay palette.",
            confirmLabel = "Done",
            onConfirm = { showThemeMode = false },
            dismissLabel = "Cancel",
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
                            text = "Dark hours",
                            color = LocalClayPalette.current.accentDeep,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        ScheduleHourControls(vm)
                    }
                }
            },
        )
    }

    if (showAccent) {
        ClayDialog(
            onDismissRequest = { showAccent = false },
            title = "Accent palette",
            message = "Choose the clay accent colour.",
            confirmLabel = "Done",
            onConfirm = { showAccent = false },
            dismissLabel = "Cancel",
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
            message = "Adjust the depth of clay shadows.",
            confirmLabel = "Done",
            onConfirm = { showShadow = false },
            dismissLabel = "Cancel",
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
            dismissLabel = "Cancel",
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
        IconButton(
            onClick = onDecrease,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(Icons.Outlined.Remove, contentDescription = "Decrease $label hour", tint = palette.accentDeep)
        }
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
        IconButton(
            onClick = onIncrease,
            modifier = Modifier.size(48.dp),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Increase $label hour", tint = palette.accentDeep)
        }
    }
}

private fun formatHour(hour: Int): String = "${hour.toString().padStart(2, '0')}:00"

@Composable
private fun ThemePreviewCard() {
    val palette = LocalClayPalette.current
    AnatejCard(contentPadding = PaddingValues(14.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Live theme preview",
                color = palette.textMuted,
                style = MaterialTheme.typography.labelSmall,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(palette.surface)
                    .border(1.dp, palette.outline, MaterialTheme.shapes.medium)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(palette.surfaceSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Description,
                        contentDescription = null,
                        tint = palette.accentDeep,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Field notes.pdf",
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "1.2 MB · Edited today",
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Auto-sync",
                    color = palette.textPrimary,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(26.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.accent)
                        .padding(3.dp),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.onAccent),
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClayChip(label = "Selected", selected = true, onClick = {})
                ClayChip(label = "Default", selected = false, onClick = {})
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                ClayButton(
                    text = "New folder",
                    onClick = {},
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "Accent",
                    color = palette.accentDeep,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
            ClayProgressBar(progress = 0.62f)
        }
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back", tint = TextSecondary)
        }
        Column(Modifier.weight(1f)) {
            Text("Settings", color = TextPrimary, style = MaterialTheme.typography.headlineSmall)
            Text("Appearance, behaviour and access", color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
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
        Switch(
            checked = control.checked,
            onCheckedChange = null,
            enabled = control.enabled,
            modifier = Modifier.clearAndSetSemantics {},
            colors = SwitchDefaults.colors(
                checkedThumbColor = LocalClayPalette.current.onAccent,
                checkedTrackColor = Gold,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = SurfaceRaised,
                uncheckedBorderColor = OutlineSoft,
            ),
        )
    }
}

@Composable
private fun SettingActionRow(item: SettingItem, control: SettingControl.Action) {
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
        Box(
            modifier = Modifier
                .clip(MaterialTheme.shapes.small)
                .background(Gold.copy(alpha = 0.12f))
                .border(1.dp, Gold.copy(alpha = 0.30f), MaterialTheme.shapes.small)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(control.trailing, color = Gold, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun RowScope.SettingLabels(item: SettingItem, enabled: Boolean) {
    Column(Modifier.weight(1f)) {
        Text(
            text = item.title,
            color = if (enabled) TextPrimary else TextMuted,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle,
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SettingGlyph(icon: ImageVector, enabled: Boolean = true) {
    val shape = MaterialTheme.shapes.small
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(shape)
            .background(Surface.copy(alpha = 0.8f))
            .border(1.dp, OutlineSoft.copy(alpha = 0.55f), shape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) Gold else TextMuted,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ------------------------------------------------------------------ registry

private enum class SettingsGroup(val label: String) {
    APPEARANCE("Appearance"),
    BROWSING("Browsing"),
    STORAGE("Storage & access"),
    ADVANCED("Advanced"),
    ABOUT("About"),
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
            subtitle = "Choose light, dark, follow the system, or schedule dark hours",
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
            subtitle = "Choose the clay accent colour",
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
            subtitle = if (dynamicColorAvailable) {
                "Match wallpaper colours with Material You"
            } else {
                "Requires Android 12+"
            },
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
            subtitle = "Stronger borders and clearer separation",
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
            subtitle = "Adjust the softness of clay shadows",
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
            subtitle = if (vm.themeMode == ThemeMode.SCHEDULE) {
                "Dark mode follows these hours"
            } else {
                "Choose dark-mode hours · selecting a time enables Schedule mode"
            },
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
            title = "Export theme settings",
            subtitle = "Save your appearance settings to Downloads",
            keywords = "export backup save theme appearance json",
            control = SettingControl.Action(
                trailing = "EXPORT",
                onClick = vm::exportThemeSettings,
            ),
        ),
    )
    add(
        SettingItem(
            id = "import-theme",
            group = SettingsGroup.APPEARANCE,
            icon = Icons.Outlined.FileUpload,
            title = "Import theme settings",
            subtitle = "Restore appearance settings from Downloads",
            keywords = "import restore load theme appearance json",
            control = SettingControl.Action(
                trailing = "IMPORT",
                onClick = vm::importThemeSettings,
            ),
        ),
    )

    // Browsing -------------------------------------------------------------
    add(
        SettingItem(
            id = "show-hidden",
            group = SettingsGroup.BROWSING,
            icon = Icons.Outlined.VisibilityOff,
            title = "Show hidden files",
            subtitle = "Display dotfiles and dot-folders",
            keywords = "hidden dotfiles folders visibility",
            control = SettingControl.Toggle(
                checked = vm.showHidden,
                onChange = vm::updateShowHidden,
            ),
        ),
    )
    add(
        SettingItem(
            id = "thumbnails",
            group = SettingsGroup.BROWSING,
            icon = Icons.Outlined.Image,
            title = "Thumbnails",
            subtitle = "Load previews for images, videos and PDFs",
            keywords = "preview image video pdf thumbnails",
            control = SettingControl.Toggle(
                checked = vm.thumbnailsPref,
                onChange = vm::setThumbnails,
            ),
        ),
    )
    add(
        SettingItem(
            id = "grid-view",
            group = SettingsGroup.BROWSING,
            icon = Icons.Outlined.GridView,
            title = "Grid view",
            subtitle = "Two-column tiles instead of list rows",
            keywords = "grid tiles layout list view",
            control = SettingControl.Toggle(
                checked = vm.gridMode,
                onChange = vm::updateGridMode,
            ),
        ),
    )
    add(
        SettingItem(
            id = "row-density",
            group = SettingsGroup.BROWSING,
            icon = Icons.Outlined.FormatLineSpacing,
            title = "Row density",
            subtitle = "Choose comfortable spacing or a compact list",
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
    add(
        SettingItem(
            id = "confirm-delete",
            group = SettingsGroup.BROWSING,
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
            group = SettingsGroup.BROWSING,
            icon = Icons.Outlined.RestoreFromTrash,
            title = "Recycle bin",
            subtitle = "Keep deleted items restorable for 30 days",
            keywords = "recycle trash restore deleted retention",
            control = SettingControl.Toggle(
                checked = vm.recycleBinPref,
                onChange = vm::setRecycleBin,
            ),
        ),
    )

    // Storage & access -----------------------------------------------------
    add(
        SettingItem(
            id = "all-files-access",
            group = SettingsGroup.STORAGE,
            icon = Icons.Outlined.Security,
            title = "All files access",
            subtitle = if (vm.storageGranted) "Granted" else "Required to browse shared storage and SD cards",
            keywords = "permission storage sd card shared files access",
            control = SettingControl.Action(
                trailing = if (vm.storageGranted) "GRANTED" else "OPEN",
                onClick = { host.requestStorageAccess() },
            ),
        ),
    )
    add(
        SettingItem(
            id = "storage-analyzer",
            group = SettingsGroup.STORAGE,
            icon = Icons.Outlined.BarChart,
            title = "Storage analyzer",
            subtitle = "Inspect what is using space in a folder",
            keywords = "space usage folders disk analyzer",
            control = SettingControl.Action(
                trailing = "OPEN",
                onClick = {
                    vm.analyze(Location.Local(Environment.getExternalStorageDirectory().absolutePath))
                },
            ),
        ),
    )
    add(
        SettingItem(
            id = "recycle-bin-open",
            group = SettingsGroup.STORAGE,
            icon = Icons.Outlined.Delete,
            title = "Recycle bin",
            subtitle = "Restore or permanently erase deleted files",
            keywords = "recycle trash restore erase deleted bin",
            control = SettingControl.Action(
                trailing = "OPEN",
                onClick = vm::loadTrash,
            ),
        ),
    )

    // Advanced -------------------------------------------------------------
    add(
        SettingItem(
            id = "root-access",
            group = SettingsGroup.ADVANCED,
            icon = Icons.Outlined.Security,
            title = "Root access",
            subtitle = if (vm.rootAvailable) {
                "Browse protected system folders through su"
            } else {
                "No working su binary was detected on this device"
            },
            keywords = "root su system protected advanced",
            control = SettingControl.Toggle(
                checked = vm.rootEnabled && vm.rootAvailable,
                enabled = vm.rootAvailable,
                onChange = vm::updateRootEnabled,
            ),
        ),
    )
    if (vm.rootAvailable) {
        add(
            SettingItem(
                id = "open-root-explorer",
                group = SettingsGroup.ADVANCED,
                icon = Icons.Outlined.Terminal,
                title = "Open root explorer",
                subtitle = "Start at the filesystem root",
                keywords = "root explorer filesystem terminal advanced",
                control = SettingControl.Action(
                    trailing = "OPEN",
                    onClick = vm::openRoot,
                ),
            ),
        )
    }
    add(
        SettingItem(
            id = "sftp-host-keys",
            group = SettingsGroup.ADVANCED,
            icon = Icons.Outlined.VpnKey,
            title = "SFTP host keys",
            subtitle = "Forget pinned keys after a server's key changes",
            keywords = "security sftp ssh fingerprint host key reset",
            control = SettingControl.Action(
                trailing = "RESET",
                onClick = vm::forgetSftpHostKeys,
            ),
        ),
    )

    // About ----------------------------------------------------------------
    add(
        SettingItem(
            id = "about",
            group = SettingsGroup.ABOUT,
            icon = Icons.Outlined.Info,
            title = "About Anatej Files",
            subtitle = "Version ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · GPL-3.0",
            keywords = "about version licence license credits build",
            control = SettingControl.Action(
                trailing = "OPEN",
                onClick = vm::onAbout,
            ),
        ),
    )
}