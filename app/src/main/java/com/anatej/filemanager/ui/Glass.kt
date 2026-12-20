package com.anatej.filemanager.ui

import android.os.Build
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.Finish
import com.anatej.filemanager.LocalWorkspace

/** The dock reuses the screen render node. Its own icons never enter the blur pass. */
@Composable
fun rememberBackdrop(): GraphicsLayer? {
    if (Build.VERSION.SDK_INT < 31 || LocalWorkspace.current?.finish != Finish.Glass) return null
    return rememberGraphicsLayer()
}

fun Modifier.captureScreen(layer: GraphicsLayer?): Modifier {
    if (layer == null) return this
    return drawWithContent {
        layer.record { this@drawWithContent.drawContent() }
        drawLayer(layer)
    }
}

@Composable
fun Modifier.frosted(layer: GraphicsLayer?): Modifier {
    if (layer == null) return this
    val frost = rememberGraphicsLayer()
    var origin by remember { mutableStateOf(Offset.Zero) }
    return onGloballyPositioned { origin = it.positionInRoot() }.drawBehind {
        frost.record { translate(-origin.x, -origin.y) { drawLayer(layer) } }
        val radius = 12.dp.toPx()
        frost.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
        drawLayer(frost)
    }
}
