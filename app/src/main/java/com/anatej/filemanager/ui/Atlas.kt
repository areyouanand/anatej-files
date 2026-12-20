package com.anatej.filemanager.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ui.theme.*

val Ink = Color(0xFF161D39)
val Signal = Color(0xFFCCFC76)

@Composable
fun Modifier.arrive(delay: Int = 0, key: Any? = Unit): Modifier {
    if (LocalClayReducedMotion.current) return this
    val w = com.anatej.filemanager.LocalWorkspace.current
    val speed = w?.speed ?: 1f
    val intensity = w?.intensity ?: 1f
    val progress = remember(key) { Animatable(0f) }
    LaunchedEffect(progress) { progress.animateTo(1f, tween((320 / speed).toInt(), (delay / speed).toInt(), LinearOutSlowInEasing)) }
    return graphicsLayer {
        alpha = progress.value
        translationY = (1 - progress.value) * 14.dp.toPx() * intensity
    }
}

@Composable
fun FolderMark(color: Color, modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val r = CornerRadius(w * .09f)
        drawRoundRect(color, Offset(0f, h*.12f), Size(w*.48f,h*.4f), r)
        drawRoundRect(color, Offset(0f,h*.23f), Size(w,h*.63f), r)
        drawRoundRect(Color.White, Offset(w*.08f,h*.31f), Size(w*.84f,h*.4f), r)
        drawRoundRect(lerp(color,Color.White,.23f), Offset(0f,h*.39f), Size(w,h*.5f), r)
        drawLine(color, Offset(w*.64f,h*.54f), Offset(w*.86f,h*.54f), w*.055f, StrokeCap.Round)
    }
}

@Composable
fun AtlasIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val down by source.collectIsPressedAsState()
    Box(modifier.size(48.dp).clayPressScale(down, .84f)
        .clip(MaterialTheme.shapes.medium)
        .background(if (down) Gold.copy(.14f) else Color.Transparent)
        .clickable(source, null, enabled, role = Role.Button, onClick = onClick)
        .graphicsLayer { alpha = if (enabled) 1f else .4f },
        contentAlignment = Alignment.Center) { content() }
}

/** The enclosing row owns toggle semantics and the full touch target. */
@Composable
fun ToggleTrack(checked: Boolean, enabled: Boolean = true) {
    val progress by animateFloatAsState(if (checked) 1f else 0f,
        if (LocalClayReducedMotion.current) snap() else spring(.72f, 520f), label = "switch")
    val palette = LocalClayPalette.current
    Canvas(Modifier.size(46.dp, 26.dp).graphicsLayer { alpha = if (enabled) 1f else .45f }) {
        drawRoundRect(lerp(palette.surfaceSoft, palette.accent, progress), cornerRadius = CornerRadius(9.dp.toPx()))
        val x = (3 + 20 * progress).dp.toPx()
        drawRoundRect(lerp(palette.textMuted, palette.onAccent, progress), Offset(x, 3.dp.toPx()),
            Size(20.dp.toPx(), 20.dp.toPx()), CornerRadius(6.dp.toPx()))
    }
}
