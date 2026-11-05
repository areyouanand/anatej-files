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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.FileManagerViewModel
import com.anatej.filemanager.core.FileEntry
import com.anatej.filemanager.core.Location
import com.anatej.filemanager.core.formatBytes
import com.anatej.filemanager.ui.AnatejTextField
import com.anatej.filemanager.ui.EmptyState
import com.anatej.filemanager.ui.FileGlyph
import com.anatej.filemanager.ui.LoadingLine
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(vm: FileManagerViewModel) {
    var query by remember { mutableStateOf(vm.searchQuery) }
    var content by remember { mutableStateOf(vm.searchContent) }
    val focus = remember { FocusRequester() }
    val root = (vm.primary.location as? Location.Local)?.path ?: "local storage"

    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(query, content) {
        if (query.isBlank()) return@LaunchedEffect
        delay(350)
        if (query != vm.searchQuery || content != vm.searchContent) {
            vm.search(query, content)
        }
    }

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
            IconButton(onClick = { vm.clearSearch(); vm.onBrowser() }) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back", tint = TextSecondary)
            }
            AnatejTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).focusRequester(focus),
                placeholder = "Search files and folders",
                leadingIcon = Icons.Outlined.Search,
                singleLine = true,
                imeAction = ImeAction.Search,
                keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                    onSearch = { vm.search(query, content) },
                ),
                trailing = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = ""; vm.clearSearch() }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear", tint = TextMuted)
                        }
                    }
                },
            )
        }

        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SearchToggle(
                label = "Names",
                selected = !content,
                onClick = { content = false; vm.updateSearchContent(false); vm.search(query, false) },
            )
            Spacer(Modifier.width(8.dp))
            SearchToggle(
                label = "Names + text",
                selected = content,
                onClick = { content = true; vm.updateSearchContent(true); vm.search(query, true) },
            )
            Spacer(Modifier.weight(1f))
            Text(
                "${vm.searchResults.size} found",
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
            )
        }
        Text(
            "Searching under $root",
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        when {
            vm.searchRunning -> LoadingLine("Searching…")
            query.isBlank() -> EmptyState(
                icon = Icons.Outlined.Search,
                title = "Search this folder",
                message = "Match file names, or add a text-content pass for readable documents.",
            )
            vm.searchResults.isEmpty() -> EmptyState(
                icon = Icons.Outlined.Search,
                title = "No matches",
                message = "Nothing under this folder matches \"$query\".",
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(vm.searchResults, key = { it.location.key }) { entry ->
                    SearchResultRow(entry) {
                        if (entry.isDirectory) vm.openLocation(entry.location)
                        else vm.openEntry(entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchToggle(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraLarge)
            .background(if (selected) Gold.copy(alpha = 0.14f) else Surface.copy(alpha = 0.5f))
            .border(1.dp, if (selected) Gold else OutlineSoft, MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
    ) {
        Text(label, color = if (selected) Gold else TextMuted, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun SearchResultRow(entry: FileEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FileGlyph(entry, 38.dp)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                entry.name,
                color = TextPrimary,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                entry.location.key.substringAfter(':').trimStart('/'),
                color = TextMuted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            if (entry.isDirectory) "FOLDER" else formatBytes(entry.size),
            color = TextMuted,
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
