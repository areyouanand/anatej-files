package com.anatej.filemanager.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ui.theme.LocalClayMotion
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.LocalClaySpec
import com.anatej.filemanager.ui.theme.clayPressScale
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class ClayBottomItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun ClayBottomBar(items: List<ClayBottomItem>, modifier: Modifier = Modifier) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val motion = LocalClayMotion.current
    val reduced = LocalClayReducedMotion.current
    val density = LocalDensity.current
    val bounds = remember { mutableStateMapOf<Int, Rect>() }
    val activeIndex = items.indexOfFirst { it.selected }
    val target = if (activeIndex >= 0) bounds[activeIndex] else null

    val indicatorLeft = remember { Animatable(0f) }
    val indicatorWidth = remember { Animatable(0f) }
    var hasPlaced by remember { mutableStateOf(false) }

    LaunchedEffect(activeIndex, target, reduced) {
        val rect = target ?: return@LaunchedEffect
        // The pill only slides horizontally; its width stays matched to the equal-weight item.
        indicatorWidth.snapTo(rect.width)
        if (!hasPlaced || reduced) {
            indicatorLeft.snapTo(rect.left)
            hasPlaced = true
        } else {
            launch { indicatorLeft.animateTo(rect.left, motion.settleSpring) }
        }
    }

    ClayCard(modifier = modifier, contentPadding = PaddingValues(5.dp)) {
        Box(Modifier.fillMaxWidth()) {
            if (target != null) {
                val pillShape = RoundedCornerShape(spec.cornerSmall)
                Box(Modifier.matchParentSize()) {
                    Box(
                        Modifier
                            .align(Alignment.CenterStart)
                            .offset { IntOffset(indicatorLeft.value.roundToInt(), 0) }
                            .width(with(density) { indicatorWidth.value.toDp() })
                            .fillMaxHeight()
                            .clip(pillShape)
                            .background(palette.accent.copy(alpha = 0.14f)),
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                items.forEachIndexed { index, item ->
                    ClayBottomItemView(
                        item = item,
                        palette = palette,
                        reduced = reduced,
                        modifier = Modifier
                            .weight(1f)
                            .onGloballyPositioned { coords -> bounds[index] = coords.boundsInParent() },
                    )
                }
            }
        }
    }
}

@Composable
private fun ClayBottomItemView(
    item: ClayBottomItem,
    palette: com.anatej.filemanager.ui.theme.ClayPalette,
    reduced: Boolean,
    modifier: Modifier,
) {
    val spec = LocalClaySpec.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(spec.cornerSmall)
    val tint by animateColorAsState(
        targetValue = if (item.selected) palette.accentDeep else palette.textMuted,
        animationSpec = if (reduced) snap() else tween(durationMillis = 180),
        label = "bottomBarItemTint",
    )
    Column(
        modifier
            .heightIn(min = 52.dp)
            .clayPressScale(pressed, 0.95f)
            .clip(shape)
            .selectable(
                selected = item.selected,
                enabled = true,
                role = Role.Tab,
                onClick = item.onClick,
                interactionSource = interaction,
                indication = clayIndication(),
            )
            .semantics { stateDescription = if (item.selected) "Selected" else "Not selected" }
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
            Icon(item.icon, item.label, tint = tint, modifier = Modifier.size(19.dp))
        }
        Text(
            item.label,
            color = tint,
            style = MaterialTheme.typography.labelSmall,
            maxLines = 1,
            textAlign = TextAlign.Center,
        )
    }
}
