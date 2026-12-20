package com.anatej.filemanager.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.*
import com.anatej.filemanager.core.*
import com.anatej.filemanager.ui.theme.*

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.gestures.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.CancellationException
import kotlin.math.abs

@Composable
fun FolderTrail(vm: FileManagerViewModel, location: Location?, secondary: Boolean) {
    val trail = remember(location) { location?.let(vm::pathTo).orEmpty() }
    val scroll = rememberScrollState()
    LaunchedEffect(trail, scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
    Row(Modifier.horizontalScroll(scroll), verticalAlignment = Alignment.CenterVertically) {
        if (trail.size < 2) {
            Text(location?.let(vm::locationSubtitle).orEmpty(), color = Color(0xFFD1DAF2),
                style = MaterialTheme.typography.labelSmall, maxLines = 1)
        }
        trail.dropLast(1).forEachIndexed { index, (key, label) ->
            if (index > 0) Text(" / ", color = Color(0xFF9FAACA), style = MaterialTheme.typography.labelSmall)
            Text(label, Modifier.clickable {
                Location.fromKey(key)?.let { if (it != location) vm.openLocation(it, secondary) }
            }, maxLines = 1, color = Color(0xFFD1DAF2), style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun Modifier.folderEntrance(location: Location?, origin: TransformOrigin?): Modifier {
    if (LocalClayReducedMotion.current) return this
    val w = LocalWorkspace.current
    val pivot = remember(location) { origin ?: TransformOrigin(.5f, .1f) }
    val progress = remember(location) { Animatable(if (origin == null) 1f else 0f) }
    LaunchedEffect(progress) {
        progress.animateTo(1f, tween((245 / (w?.speed ?: 1f)).toInt(), easing = LinearOutSlowInEasing))
    }
    return graphicsLayer {
        transformOrigin = pivot
        scaleX = 1f - .16f * (1 - progress.value) * (w?.intensity ?: 1f)
        scaleY = scaleX
        alpha = .18f + .82f * progress.value
    }
}

/** Observe only two-finger zoom and taps outside item bounds. The pager owns ordinary swipes. */
fun Modifier.browseGestures(vm: FileManagerViewModel, secondary: Boolean, location: Location?,
                            grid: Boolean, blank: (Offset) -> Boolean) =
    pointerInput(location, grid, secondary) {
        var last = Offset.Zero
        var upTime = -1000L
        awaitEachGesture {
            val down = awaitFirstDown(false, PointerEventPass.Initial)
            var zoom = 1f
            var multi = false
            var tap = true
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                if (event.changes.size > 1) {
                    multi = true
                    zoom *= event.calculateZoom()
                }
                if (multi) event.changes.forEach { it.consume() }
                val finger = event.changes.first()
                if ((finger.position - down.position).getDistance() > viewConfiguration.touchSlop) tap = false
                if (!multi && tap && !finger.pressed && blank(finger.position) &&
                    finger.uptimeMillis - down.uptimeMillis < viewConfiguration.longPressTimeoutMillis) {
                    if (finger.uptimeMillis - upTime < viewConfiguration.doubleTapTimeoutMillis &&
                        (finger.position - last).getDistance() < 40.dp.toPx()) {
                        if (location?.let(vm::parentLocation) != null) vm.navigateUp(secondary)
                        upTime = -1000L
                    } else {
                        last = finger.position
                        upTime = finger.uptimeMillis
                    }
                }
            } while (event.changes.any { it.pressed })
            if (multi && (zoom > 1.18f || zoom < .84f)) vm.folderGrid(zoom > 1f, secondary)
        }
    }

/** Preview the actual back destination under the moving pane, without measuring the list again. */
@Composable
fun Modifier.folderBackPreview(vm: FileManagerViewModel, location: Location?, secondary: Boolean, enabled: Boolean): Modifier {
    val pane = vm.pane(secondary)
    val previous = pane.history.lastOrNull()
    val parent = location?.let(vm::parentLocation)
    val target = previous ?: parent ?: return this
    val canDrag by rememberUpdatedState(enabled)
    var distance by remember(location, secondary) { mutableFloatStateOf(0f) }
    val reduced = LocalClayReducedMotion.current
    fun commit() {
        distance = 0f
        if (previous != null) vm.goBack(secondary) else vm.navigateUp(secondary)
    }
    PredictiveBackHandler(enabled = enabled && previous != null && vm.screen == Screen.Browser) { events ->
        try {
            events.collect { distance = it.progress }
            commit()
        } catch (cancelled: CancellationException) {
            distance = 0f
            throw cancelled
        }
    }
    if (distance > 0f && !reduced) {
        val children by produceState(emptyList<FileEntry>(), target) { value = vm.previewChildren(target) }
        Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionLabel(vm.locationTitle(target))
            children.forEach { child ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FileGlyph(child, 32.dp)
                    Text(child.name, Modifier.padding(start = 10.dp), color = TextPrimary, maxLines = 1)
                }
            }
        }
    }
    return pointerInput(location, secondary, target) {
        awaitEachGesture {
            val down = awaitFirstDown(false, PointerEventPass.Initial)
            if (!canDrag || down.position.x > 36.dp.toPx()) return@awaitEachGesture
            var dragging = false
            do {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.first()
                val delta = change.position - down.position
                if (!dragging) {
                    if (event.changes.size > 1 || abs(delta.y) > viewConfiguration.touchSlop || delta.x < 0f ||
                        change.uptimeMillis - down.uptimeMillis >= viewConfiguration.longPressTimeoutMillis) break
                    dragging = delta.x > viewConfiguration.touchSlop
                }
                if (dragging) {
                    change.consume()
                    distance = (delta.x / size.width).coerceIn(0f, 1f)
                }
            } while (event.changes.any { it.pressed })
            if (dragging && distance > .32f) commit() else distance = 0f
        }
    }.graphicsLayer {
        translationX = if (reduced) 0f else size.width * distance
    }.background(LocalClayPalette.current.background)
}
