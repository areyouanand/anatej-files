package com.anatej.filemanager.ui.screens

import androidx.compose.foundation.background
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.arrive
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import com.anatej.filemanager.ui.AtlasIconButton as IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.EntryKind
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.SearchFilters
import com.anatej.filemanager.core.SearchMatch
import com.anatej.filemanager.core.SearchScope
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejTextField
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.PrimaryButton
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.GoldDeep
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(vm: FileManagerViewModel) {
    var query by rememberSaveable { mutableStateOf(vm.searchQuery) }
    var content by rememberSaveable { mutableStateOf(vm.searchContent) }
    var showFilters by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val host = LocalHostActions.current
    val root = when (vm.searchScope) {
        SearchScope.THIS_FOLDER -> (vm.currentRoot() as? Location.Local)?.path ?: "local storage"
        SearchScope.INTERNAL_STORAGE -> "Internal storage"
        SearchScope.ALL_VOLUMES -> "All storage volumes"
    }

    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(query, content) {
        if (query.isBlank()) { vm.clearSearch(); return@LaunchedEffect }
        delay(350)
        vm.search(query, content)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { vm.clearSearch(); vm.navigateBack() }) {
                Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back", tint = TextSecondary)
            }
            AnatejTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).focusRequester(focus),
                placeholder = "Files, apps, tags, tools",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
                imeAction = ImeAction.Search,
                keyboardActions = KeyboardActions(onSearch = { vm.search(query, content) }),
                trailing = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = ""; vm.clearSearch() }) {
                            Icon(Icons.Outlined.Close, "Clear search", tint = TextMuted)
                        }
                    }
                },
            )
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
                .clip(MaterialTheme.shapes.medium).background(SurfaceRaised).padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchScope.entries.forEach { scope ->
                val selected = scope == vm.searchScope
                val label = when (scope) {
                    SearchScope.THIS_FOLDER -> "Folder"
                    SearchScope.INTERNAL_STORAGE -> "Internal"
                    SearchScope.ALL_VOLUMES -> "All volumes"
                }
                Box(Modifier.weight(1f).clip(MaterialTheme.shapes.small)
                    .background(if (selected) Gold else Color.Transparent)
                    .clickable { vm.updateSearchScope(scope) }.heightIn(min = 48.dp),
                    contentAlignment = Alignment.Center) {
                    Text(label, style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else TextSecondary)
                }
            }
            IconButton(onClick = { showFilters = true }) {
                Icon(Icons.Outlined.FilterList, "Filters",
                    tint = if (vm.searchFilters.active || vm.searchExclude.isNotBlank()) Gold else TextSecondary)
            }
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchToggle("Names", !content) { content = false; vm.updateSearchContent(false) }
            SearchToggle("Names + text", content) { content = true; vm.updateSearchContent(true) }
            SearchToggle("Regex", vm.searchUseRegex) { vm.updateSearchUseRegex(!vm.searchUseRegex) }
            SearchToggle("Archives", vm.searchArchives) {
                val next = !vm.searchArchives
                if (next) content = true
                vm.updateSearchArchives(next)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Searching $root", color = TextMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            if (query.isNotBlank()) Text(vm.searchResults.size.toString() + " files", color = TextMuted, style = MaterialTheme.typography.labelSmall)
        }

        com.anatej.filemanager.ui.Spotlight(vm, query)
        when {
            vm.searchRunning -> LoadingLine(vm.searchProgress.ifBlank { "Searching…" })
            vm.searchError != null -> EmptyState(
                Icons.Outlined.Search,
                "Search unavailable",
                vm.searchError!!,
                action = if (vm.searchError!!.contains("storage", true)) {
                    { PrimaryButton("Grant storage access", onClick = { host.requestStorageAccess() }) }
                } else null,
            )
            query.isBlank() -> RecentSearches(vm) { query = it; vm.search(it, content) }
            vm.searchMatches.isEmpty() -> EmptyState(
                Icons.Outlined.Search,
                "No matching files",
                if (vm.searchFilters.active) "No files match the current filters. Try removing a filter." else "No files match \"$query\" in this scope.",
            )
            else -> SearchResults(vm, vm.searchMatches, query)
        }
    }

    if (showFilters) {
        var draft by remember { mutableStateOf(vm.searchFilters) }
        var draftExclude by remember { mutableStateOf(vm.searchExclude) }
        val dayStart = remember { System.currentTimeMillis() / 86_400_000L * 86_400_000L }
        AlertDialog(
            onDismissRequest = { showFilters = false },
            containerColor = SurfaceRaised,
            title = { Text("Filter results", color = TextPrimary) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("File type", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SearchFilters.TYPE_OPTIONS.forEach { kind ->
                            FilterChip(selected = kind in draft.kinds, onClick = { draft = draft.withKind(kind) }, label = { Text(kind.label()) })
                        }
                    }
                    Text("Modified", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Any time" to null, "24 hours" to 1L, "7 days" to 7L, "30 days" to 30L).forEach { (label, days) ->
                            val cutoff = days?.let { dayStart - (it - 1L) * 86_400_000L }
                            FilterChip(selected = draft.modifiedAfter == cutoff, onClick = { draft = draft.copy(modifiedAfter = cutoff) }, label = { Text(label) })
                        }
                    }
                    AnatejTextField(
                        value = draftExclude,
                        onValueChange = { draftExclude = it },
                        label = "Exclude patterns",
                        placeholder = "*.tmp, node_modules",
                        singleLine = true,
                    )
                    Text("Minimum size", color = TextSecondary, style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Any size" to 0L, "10 MB" to 10_000_000L, "100 MB" to 100_000_000L, "1 GB" to 1_000_000_000L).forEach { (label, size) ->
                            FilterChip(selected = draft.minSizeBytes == size, onClick = { draft = draft.copy(minSizeBytes = size) }, label = { Text(label) })
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { vm.updateSearchExclude(draftExclude); vm.updateSearchFilters(draft); showFilters = false }) { Text("Apply", color = Gold) } },
            dismissButton = { TextButton(onClick = { draft = SearchFilters(); draftExclude = ""; vm.updateSearchExclude(""); vm.updateSearchFilters(draft); showFilters = false }) { Text("Clear", color = TextMuted) } },
        )
    }
}

@Composable
private fun RecentSearches(vm: FileManagerViewModel, onSearch: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 120.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (vm.recentKeys.isNotEmpty()) {
            item { SectionLabel("Recent folders") }
            items(vm.recentKeys.mapNotNull(Location::fromKey).take(5)) { place ->
                Row(Modifier.fillMaxWidth().clickable { vm.openLocation(place) }.heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Folder, null, tint = Gold)
                    Text(vm.locationTitle(place), Modifier.padding(start = 12.dp), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        if (vm.recentSearches.isNotEmpty()) {
            item { SectionLabel("Recent searches") }
            items(vm.recentSearches) { recent ->
                Row(Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable { onSearch(recent) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Search, null, tint = TextMuted, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(recent, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
                }
            }
            item { TextButton(onClick = vm::clearRecentSearches) { Text("Clear recent searches", color = TextMuted) } }
        }
    }
}

@Composable
private fun SearchResults(vm: FileManagerViewModel, matches: List<SearchMatch>, query: String) {
    val groups = matches.groupBy { it.entry.kind }.toList().sortedBy { it.first.ordinal }
    val reducedMotion = LocalClayReducedMotion.current
    LazyColumn(
        modifier = Modifier.fillMaxSize().arrive(),
        contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        groups.forEach { (kind, results) ->
            item(key = "header-" + kind.name) { SectionLabel(kind.label(), modifier = Modifier.padding(start = 8.dp, top = 10.dp, bottom = 4.dp)) }
            items(results, key = { it.entry.location.key }) { match ->
                Box(if (reducedMotion) Modifier else Modifier.animateItem()) {
                    SearchResultRow(vm, match, query)
                }
            }
        }
    }
}

@Composable
private fun SearchResultRow(vm: FileManagerViewModel, match: SearchMatch, query: String) {
    val entry = match.entry
    var menu by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable {
            if (entry.isDirectory) vm.openLocation(entry.location) else vm.openEntry(entry)
        }.padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FileGlyph(entry, 40.dp)
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            HighlightedText(entry.name, query, color = TextPrimary, style = MaterialTheme.typography.bodyLarge)
            Text(entry.location.key.substringAfter(':').trimStart('/'), color = TextMuted, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            match.snippet?.let { Text(it, color = TextSecondary, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }
        if (!entry.isDirectory) Text(formatBytes(entry.size), color = TextMuted, style = MaterialTheme.typography.labelSmall)
        Box {
            IconButton(onClick = { menu = true }, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Outlined.MoreVert, "Actions for " + entry.name, tint = TextMuted)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = SurfaceRaised) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    IconButton(onClick = { menu = false; vm.setClipboard(listOf(entry), false) }) {
                        Icon(Icons.Outlined.ContentCopy, "Copy", tint = Gold)
                    }
                    IconButton(onClick = { menu = false; vm.setClipboard(listOf(entry), true) }) {
                        Icon(Icons.Outlined.ContentCut, "Cut", tint = Gold)
                    }
                    if (!entry.isDirectory) IconButton(onClick = { menu = false; vm.share(listOf(entry)) }) {
                        Icon(Icons.Outlined.Share, "Share", tint = Gold)
                    }
                }
                DropdownMenuItem(text = { Text("Copy path", color = TextPrimary) }, leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, tint = Gold) }, onClick = { menu = false; vm.copyPath(entry) })
                DropdownMenuItem(text = { Text("Properties", color = TextPrimary) }, leadingIcon = { Icon(Icons.Outlined.Info, null, tint = Gold) }, onClick = { menu = false; vm.inspect(entry) })
            }
        }
    }
}

@Composable
private fun HighlightedText(text: String, query: String, color: Color, style: androidx.compose.ui.text.TextStyle) {
    val index = text.indexOf(query, ignoreCase = true)
    if (index < 0 || query.isBlank()) {
        Text(text, color = color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
        return
    }
    Text(
        buildAnnotatedString {
            append(text.substring(0, index))
            withStyle(SpanStyle(color = GoldDeep, fontWeight = FontWeight.Bold)) { append(text.substring(index, index + query.length)) }
            append(text.substring(index + query.length))
        },
        color = color,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun SearchToggle(label: String, selected: Boolean, onClick: () -> Unit) {
    ClayChip(label = label, selected = selected, onClick = onClick)
}

private fun EntryKind.label(): String = name.lowercase().replaceFirstChar { it.uppercase() }
