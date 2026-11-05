package com.anatej.filemanager.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A full theme card with a miniature palette, type sample and shape language. */
@Composable
fun ThemePickerCard(
    spec: AnatejThemeSpec,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = when (spec.cornerStyle) {
        CornerStyle.CUT -> CutCornerShape(spec.shape.medium)
        else -> RoundedCornerShape(spec.shape.medium)
    }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(spec.palette.surface, spec.palette.night),
                ),
                shape,
            )
            .border(
                if (selected) 2.dp else spec.shape.border,
                if (selected) spec.palette.accent else spec.palette.outline,
                shape,
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = spec.name,
                color = spec.palette.textPrimary,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = "Selected",
                    tint = spec.palette.accent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = spec.tagline,
            color = spec.palette.textSecondary,
            style = MaterialTheme.typography.bodySmall,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            listOf(
                spec.palette.accentBright,
                spec.palette.accent,
                spec.palette.secondary,
                spec.palette.tertiary,
                spec.palette.surfaceRaised,
            ).forEach { swatch ->
                Box(
                    modifier = Modifier
                        .padding(end = 5.dp)
                        .size(18.dp)
                        .background(swatch, CircleShape)
                        .border(1.dp, spec.palette.outline, CircleShape),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "Aa",
                color = spec.palette.accent,
                fontFamily = spec.type.displayFamily,
                fontWeight = spec.type.displayWeight,
                fontSize = 20.sp,
            )
        }
        Text(
            text = "${spec.ambientEffect.label} · ${spec.homeLayout.label}",
            color = spec.palette.textMuted,
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.8.sp,
        )
    }
}

@Composable
fun AccentPickerRow(
    accent: AccentGradient,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = MaterialTheme.shapes.medium
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface.copy(alpha = 0.55f), shape)
            .border(
                if (selected) 1.5.dp else 1.dp,
                if (selected) accent.accent else OutlineSoft,
                shape,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row {
            accent.colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(18.dp)
                        .background(color, CircleShape),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = accent.name,
            color = TextPrimary,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(
                Icons.Outlined.Check,
                contentDescription = null,
                tint = accent.accent,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun MotionPills(
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            MOTION_ANIMATED to "Animated",
            MOTION_STATIC to "Static",
            MOTION_OFF to "Off",
        ).forEach { (id, label) ->
            val selected = value == id
            Box(
                modifier = Modifier
                    .background(
                        if (selected) Gold.copy(alpha = 0.16f) else Color.Transparent,
                        MaterialTheme.shapes.extraLarge,
                    )
                    .border(
                        1.dp,
                        if (selected) Gold else OutlineSoft,
                        MaterialTheme.shapes.extraLarge,
                    )
                    .clickable { onChange(id) }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
            ) {
                Text(
                    text = label,
                    color = if (selected) Gold else TextMuted,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}
