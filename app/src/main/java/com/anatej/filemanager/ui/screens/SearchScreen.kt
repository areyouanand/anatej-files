package com.anatej.filemanager.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.TextStyle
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
import com.anatej.filemanager.ui.ClayBottomSheet
import com.anatej.filemanager.ui.ClayButton
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayChip
import com.anatej.filemanager.ui.ClayDropdownItem
import com.anatej.filemanager.ui.ClayDropdownMenu
import com.anatej.filemanager.ui.ClayIconButton
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.GhostButton
import com.anatej.filemanager.ui.LocalHostActions
import com.anatej.filemanager.ui.PrimaryButton
import com.anatej.filemanager.ui.SectionLabel
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(vm: FileManagerViewModel) {
    val palette = LocalClayPalette.current
    val reduced = LocalClayReducedMotion.current
    var query by rememberSaveable { mutableStateOf(vm.searchQuery) }
    var showFilters by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val host = LocalHostActions.current
    val root = when (vm.searchScope) {
        SearchScope.THIS_FOLDER -> (vm.primary.location as? Location.Local)?.path ?: "local storage"
        SearchScope.INTERNAL_STORAGE -> "Internal storage"
        SearchScope.ALL_VOLUMES -> "All storage volumes"
    }
    val filtersActive = vm.searchFilters.active ||
        vm.searchExclude.isNotBlank() ||
        vm.searchContent ||
        vm.searchUseRegex ||
        vm.searchArchives

    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(query) {
        if (query.isBlank()) {
            if (vm.searchQuery.isNotBlank()) vm.clearSearch()
            return@LaunchedEffect
        }
        delay(350)
        if (vm.searchQuery != query) vm.search(query, vm.searchContent)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClayIconButton(
                icon = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = "Back",
                onClick = { vm.clearSearch(); vm.navigateBack() },
                tint = palette.textSecondary,
            )
            Spacer(Modifier.width(8.dp))
            AnatejTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).focusRequester(focus),
                placeholder = "Search files and folders",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
                imeAction = ImeAction.Search,
                keyboardActions = KeyboardActions(onSearch = { vm.search(query, vm.searchContent) }),
                trailing = {
                    if (query.isNotEmpty()) {
                        ClayIconButton(
                            icon = Icons.Outlined.Close,
                            contentDescription = "Clear search",
                            onClick = { query = ""; vm.clearSearch() },
                            tint = palette.textMuted,
                            containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
                        )
                    }
                },
            )
            Spacer(Modifier.width(8.dp))
            Box {
                ClayIconButton(
                    icon = Icons.Outlined.FilterList,
                    contentDescription = if (filtersActive) "Search options and filters, active" else "Search options and filters",
                    onClick = { showFilters = true },
                    tint = if (filtersActive) palette.accentDeep else palette.textSecondary,
                )
                if (filtersActive) {
                    Box(
                        Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.accentDeep),
                    )
                }
            }
        }

        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchScope.entries.forEach { scope ->
                ClayChip(scope.label, scope == vm.searchScope, { vm.updateSearchScope(scope) })
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Searching $root",
                color = palette.textMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (query.isNotBlank()) {
                Text(
                    vm.searchMatches.size.toString() + " found",
                    color = palette.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            val searchState = when {
                vm.searchRunning -> "loading"
                vm.searchError != null -> "error"
                query.isBlank() -> "recent"
                vm.searchMatches.isEmpty() -> "empty"
                else -> "results:" + vm.searchQuery
            }
            AnimatedContent(
                targetState = searchState,
                transitionSpec = {
                    if (reduced) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        fadeIn(tween(220)) togetherWith fadeOut(tween(140))
                    }
                },
                label = "searchContent",
            ) { state ->
                when (state) {
                    "loading" -> Box(
                        Modifier.fillMaxSize().padding(16.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        ClayCard(Modifier.fillMaxWidth()) {
                            Text("Searching…", color = palette.textPrimary, style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.heightIn(min = 12.dp))
                            ClayProgressBar(progress = null)
                            val progress = vm.searchProgress
                            if (progress.isNotBlank()) {
                                Spacer(Modifier.heightIn(min = 8.dp))
                                Text(
                                    progress,
                                    color = palette.textMuted,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    "error" -> EmptyState(
                        Icons.Outlined.Search,
                        "Search unavailable",
                        vm.searchError ?: "",
                        action = if (vm.searchError?.contains("storage", true) == true) {
                            { PrimaryButton("Grant storage access", onClick = { host.requestStorageAccess() }) }
                        } else null,
                    )
                    "recent" -> RecentSearches(vm) { query = it; vm.search(it, vm.searchContent) }
                    "empty" -> EmptyState(
                        Icons.Outlined.Search,
                        "No matches",
                        if (filtersActive) "No files match the current options. Try changing the filters." else "Nothing matches \"$query\" in this scope.",
                    )
                    else -> SearchResults(vm, vm.searchMatches, query)
                }
            }
        }
    }

    if (showFilters) {
        var draftFilters by remember { mutableStateOf(vm.searchFilters) }
        var draftExclude by remember { mutableStateOf(vm.searchExclude) }
        var draftContent by remember { mutableStateOf(vm.searchContent) }
        var draftRegex by remember { mutableStateOf(vm.searchUseRegex) }
        var draftArchives by remember { mutableStateOf(vm.searchArchives) }
        val dayStart = remember { System.currentTimeMillis() / 86_400_000L * 86_400_000L }
        val draftActive = draftFilters.active ||
            draftExclude.isNotBlank() ||
            draftContent ||
            draftRegex ||
            draftArchives
        ClayBottomSheet(
            onDismissRequest = { showFilters = false },
            title = "Search options",
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SectionLabel("Content")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClayChip("Names only", !draftContent, { draftContent = false; draftArchives = false })
                    ClayChip("Names + file text", draftContent, { draftContent = true })
                    ClayChip("Regex", draftRegex, { draftRegex = !draftRegex })
                    ClayChip("Inside archives", draftArchives, {
                        val next = !draftArchives
                        draftArchives = next
                        if (next) draftContent = true
                    })
                }

                SectionLabel("File type")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SearchFilters.TYPE_OPTIONS.forEach { kind ->
                        ClayChip(kind.label(), kind in draftFilters.kinds, { draftFilters = draftFilters.withKind(kind) })
                    }
                }

                SectionLabel("Modified")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Any time" to null, "24 hours" to 1L, "7 days" to 7L, "30 days" to 30L).forEach { (label, days) ->
                        val cutoff = days?.let { dayStart - (it - 1L) * 86_400_000L }
                        ClayChip(label, draftFilters.modifiedAfter == cutoff, { draftFilters = draftFilters.copy(modifiedAfter = cutoff) })
                    }
                }

                SectionLabel("Minimum size")
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Any size" to 0L, "10 MB" to 10_000_000L, "100 MB" to 100_000_000L, "1 GB" to 1_000_000_000L).forEach { (label, size) ->
                        ClayChip(label, draftFilters.minSizeBytes == size, { draftFilters = draftFilters.copy(minSizeBytes = size) })
                    }
                }

                AnatejTextField(
                    value = draftExclude,
                    onValueChange = { draftExclude = it },
                    label = "Exclude",
                    placeholder = "*.tmp, node_modules",
                    singleLine = true,
                    imeAction = ImeAction.Done,
                )

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GhostButton(
                        text = "Reset",
                        onClick = {
                            draftFilters = SearchFilters()
                            draftExclude = ""
                            draftContent = false
                            draftRegex = false
                            draftArchives = false
                        },
                        enabled = draftActive,
                        modifier = Modifier.weight(1f),
                    )
                    ClayButton(
                        text = "Apply",
                        onClick = {
                            if (vm.searchArchives != draftArchives) vm.updateSearchArchives(draftArchives)
                            if (vm.searchContent != draftContent) vm.updateSearchContent(draftContent)
                            if (vm.searchUseRegex != draftRegex) vm.updateSearchUseRegex(draftRegex)
                            if (vm.searchExclude != draftExclude) vm.updateSearchExclude(draftExclude)
                            if (vm.searchFilters != draftFilters) vm.updateSearchFilters(draftFilters)
                            showFilters = false
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentSearches(vm: FileManagerViewModel, onSearch: (String) -> Unit) {
    val palette = LocalClayPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (vm.recentSearches.isEmpty()) {
            item {
                EmptyState(
                    Icons.Outlined.Search,
                    "Enter a search",
                    "Search by name, content, type, date, or size.",
                )
            }
        } else {
            item {
                SectionLabel("Recent searches", Modifier.padding(top = 8.dp))
            }
            items(vm.recentSearches) { recent ->
                ClayCard(
                    onClick = { onSearch(recent) },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        recent,
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            item {
                GhostButton(
                    text = "Clear recent searches",
                    onClick = vm::clearRecentSearches,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun SearchResults(vm: FileManagerViewModel, matches: List<SearchMatch>, query: String) {
    val palette = LocalClayPalette.current
    val groups = matches.groupBy { it.entry.kind }.toList().sortedBy { it.first.ordinal }
    val reducedMotion = LocalClayReducedMotion.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        groups.forEach { (kind, results) ->
            item(key = "header-" + kind.name) {
                Row(
                    Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SectionLabel(kind.label())
                    Spacer(Modifier.width(8.dp))
                    Text(results.size.toString(), color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
                }
            }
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
    val palette = LocalClayPalette.current
    val entry = match.entry
    var menu by remember { mutableStateOf(false) }
    ClayCard(
        onClick = { if (entry.isDirectory) vm.openLocation(entry.location) else vm.openEntry(entry) },
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        contentPadding = PaddingValues(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            FileGlyph(entry, 40.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                HighlightedText(entry.name, query, color = palette.textPrimary, style = MaterialTheme.typography.bodyLarge)
                Text(
                    entry.location.key.substringAfter(':').trimStart('/'),
                    color = palette.textMuted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                match.snippet?.let {
                    Text(
                        it,
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!entry.isDirectory) {
                Spacer(Modifier.width(8.dp))
                Text(formatBytes(entry.size), color = palette.textMuted, style = MaterialTheme.typography.labelSmall)
            }
            Box {
                ClayIconButton(
                    icon = Icons.Outlined.MoreVert,
                    contentDescription = "Actions for " + entry.name,
                    onClick = { menu = true },
                    tint = palette.textMuted,
                    containerColor = palette.surfaceSoft.copy(alpha = 0.55f),
                )
                ClayDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    ClayDropdownItem(
                        text = "Copy",
                        onClick = { menu = false; vm.setClipboard(listOf(entry), false) },
                        leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, tint = palette.accentDeep) },
                    )
                    ClayDropdownItem(
                        text = "Cut",
                        onClick = { menu = false; vm.setClipboard(listOf(entry), true) },
                        leadingIcon = { Icon(Icons.Outlined.ContentCut, null, tint = palette.accentDeep) },
                    )
                    if (!entry.isDirectory) {
                        ClayDropdownItem(
                            text = "Share",
                            onClick = { menu = false; vm.share(listOf(entry)) },
                            leadingIcon = { Icon(Icons.Outlined.Share, null, tint = palette.accentDeep) },
                        )
                    }
                    ClayDropdownItem(
                        text = "Copy path",
                        onClick = { menu = false; vm.copyPath(entry) },
                        leadingIcon = { Icon(Icons.Outlined.ContentCopy, null, tint = palette.accentDeep) },
                    )
                    ClayDropdownItem(
                        text = "Properties",
                        onClick = { menu = false; vm.inspect(entry) },
                        leadingIcon = { Icon(Icons.Outlined.Info, null, tint = palette.accentDeep) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HighlightedText(text: String, query: String, color: Color, style: TextStyle) {
    val palette = LocalClayPalette.current
    val index = text.indexOf(query, ignoreCase = true)
    if (index < 0 || query.isBlank()) {
        Text(text, color = color, style = style, maxLines = 1, overflow = TextOverflow.Ellipsis)
        return
    }
    Text(
        buildAnnotatedString {
            append(text.substring(0, index))
            withStyle(SpanStyle(color = palette.accentDeep, fontWeight = FontWeight.Bold)) {
                append(text.substring(index, index + query.length))
            }
            append(text.substring(index + query.length))
        },
        color = color,
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

private fun EntryKind.label(): String = name.lowercase().replaceFirstChar { it.uppercase() }