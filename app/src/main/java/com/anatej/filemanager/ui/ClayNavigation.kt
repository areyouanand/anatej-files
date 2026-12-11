package com.anatej.filemanager.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.clayPressScale

data class ClayBottomItem(
    val label: String,
    val icon: ImageVector,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
fun ClayBottomBar(items: List<ClayBottomItem>, modifier: Modifier = Modifier) {
    val palette = LocalClayPalette.current
    ClayCard(modifier = modifier, contentPadding = PaddingValues(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEach { item -> ClayBottomItemView(item, palette, Modifier.weight(1f)) }
        }
    }
}

@Composable
private fun ClayBottomItemView(item: ClayBottomItem, palette: com.anatej.filemanager.ui.theme.ClayPalette, modifier: Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = RoundedCornerShape(22.dp)
    val tint = if (item.selected) palette.accentDeep else palette.textMuted
    Column(
        modifier
            .heightIn(min = 58.dp)
            .clayPressScale(pressed, 0.95f)
            .clip(shape)
            .background(if (item.selected) palette.accent.copy(alpha = 0.14f) else palette.surfaceRaised)
            .selectable(
                selected = item.selected,
                enabled = true,
                role = Role.Tab,
                onClick = item.onClick,
                interactionSource = interaction,
                indication = androidx.compose.material3.ripple(),
            )
            .semantics { stateDescription = if (item.selected) "Selected" else "Not selected" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(27.dp), contentAlignment = Alignment.Center) {
            Icon(item.icon, item.label, tint = tint, modifier = Modifier.size(22.dp))
        }
        Text(item.label, color = tint, style = MaterialTheme.typography.labelSmall, maxLines = 1)
    }
}
