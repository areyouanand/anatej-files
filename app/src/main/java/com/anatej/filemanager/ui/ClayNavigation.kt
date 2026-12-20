package com.anatej.filemanager.ui

import androidx.compose.foundation.background
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ui.theme.clayPressScale

data class ClayBottomItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun ClayBottomBar(
    items: List<ClayBottomItem>,
    modifier: Modifier = Modifier,
    backdrop: androidx.compose.ui.graphics.layer.GraphicsLayer? = null,
) {
    if (items.isEmpty()) return
    val reduced = LocalClayReducedMotion.current
    val index = items.indexOfFirst { it.selected }
    val position by animateFloatAsState(index.toFloat(), if (reduced) snap() else spring(.78f, 480f), label = "dock")
    BoxWithConstraints(modifier.clip(MaterialTheme.shapes.large).frosted(backdrop).dockFinish().padding(5.dp)) {
        val slot = maxWidth / items.size
        if (index >= 0) Box(Modifier.matchParentSize()) {
            Box(Modifier.offset { androidx.compose.ui.unit.IntOffset((slot * position).roundToPx(), 0) }.width(slot).fillMaxHeight()
                .background(Signal, MaterialTheme.shapes.medium))
        }
        Row(Modifier.fillMaxWidth()) {
            items.forEachIndexed { i, item ->
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val lift by animateFloatAsState(if (item.selected) 1f else 0f,
                    if (reduced) snap() else spring(.5f, 450f), label = "dock icon")
                val tint = if (index >= 0 && kotlin.math.abs(position - i) < .5f) Ink else Color.White
                Box(
                    Modifier.weight(1f).height(52.dp).clayPressScale(pressed, .88f)
                        .selectable(item.selected, interaction, null, role = Role.Tab, onClick = item.onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(item.icon, item.label, tint = tint, modifier = Modifier.size(24.dp).graphicsLayer {
                        scaleX = 1f + lift * .09f
                        scaleY = scaleX
                    })
                }
            }
        }
    }
}
