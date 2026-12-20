package com.anatej.filemanager.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.*
import com.anatej.filemanager.core.*
import com.anatej.filemanager.ui.theme.*

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlin.math.*

@Composable
fun Modifier.dockFinish(): Modifier {
    val finish = LocalWorkspace.current?.finish
    if (finish == Finish.OLED) return background(Color.Black).border(1.dp, OutlineSoft, MaterialTheme.shapes.large)
    if (finish == Finish.Matte || finish == null) return background(Ink)
    return background(Brush.linearGradient(listOf(Color(0xD7344165), Color(0xE5121830), Color(0xD7253254))))
        .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(.4f), Color.White.copy(.1f))), MaterialTheme.shapes.large)
}

@Composable
fun QuickActions(vm: FileManagerViewModel, close: () -> Unit, clipboard: () -> Unit, undo: () -> Unit) {
    BackHandler(onBack = close)
    val actions = listOf(
        Triple(Icons.Outlined.CreateNewFolder, "New folder", { vm.requestCreate(true) }),
        Triple(Icons.AutoMirrored.Outlined.NoteAdd, "New file", { vm.requestCreate(false) }),
        Triple(Icons.Outlined.ContentPaste, "Clipboard", clipboard),
        Triple(Icons.Outlined.History, "Undo history", undo),
        Triple(Icons.Outlined.Search, "Search", { vm.openSearch() }),
    )
    Box(Modifier.fillMaxSize().background(Color.Black.copy(.48f)).clickable { close() }
        .navigationBarsPadding().padding(bottom = 8.dp), contentAlignment = Alignment.BottomCenter) {
        Box(Modifier.widthIn(max = 520.dp).fillMaxWidth().height(248.dp).padding(horizontal = 10.dp),
            contentAlignment = Alignment.BottomEnd) {
            actions.forEachIndexed { i, (icon, name, action) ->
                val angle = i * PI / 8
                val dx = (162 * cos(angle)).dp
                val dy = (162 * sin(angle)).dp
                AtlasIconButton({ close(); action() }, Modifier.offset(-dx - 6.dp, -dy - 6.dp)
                    .arrive(i * 28).size(52.dp).clip(CircleShape).background(Ink)
                    .border(1.dp, Signal.copy(.5f), CircleShape)) {
                    Icon(icon, name, tint = Signal)
                }
            }
            AtlasIconButton(close, Modifier.size(62.dp).background(Signal, MaterialTheme.shapes.large)) {
                Icon(Icons.Outlined.Close, "Dismiss", tint = Ink)
            }
        }
    }
}

@Composable
fun Feedback(vm: FileManagerViewModel) {
    val haptics = LocalHapticFeedback.current
    var last by remember { mutableIntStateOf(vm.feedback) }
    LaunchedEffect(vm.feedback) {
        if (last != vm.feedback) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        last = vm.feedback
    }
}
