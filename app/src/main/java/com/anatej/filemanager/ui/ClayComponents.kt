package com.anatej.filemanager.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ui.theme.LocalClayMotion
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.LocalClaySpec

/**
 * A layered clay card: a soft double shadow, a top-light seam and a rounded
 * pastel body. Touch targets stay at least 48dp when clickable.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    shape: Shape = MaterialTheme.shapes.large,
    containerColor: Color = LocalClayPalette.current.surfaceRaised,
    selected: Boolean = false,
    elevation: Dp? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.99f)

    var base = modifier
        .defaultMinSize(minHeight = 48.dp)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clayShadow(shape, elevation ?: spec.shadow)
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    if (selected) palette.accent.copy(alpha = 0.20f) else containerColor,
                    palette.surface,
                ),
            ),
            shape,
        )
        .border(
            if (selected) spec.border * 1.5f else spec.border,
            if (selected) palette.accent.copy(alpha = 0.85f) else palette.outline.copy(alpha = 0.70f),
            shape,
        )

    if (onClick != null || onLongClick != null) {
        base = base
            .combinedClickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = { onClick?.invoke() },
                onLongClick = onLongClick,
            )
            .semantics { role = Role.Button }
    }

    Column(modifier = base.padding(contentPadding), content = content)
}

/** Primary action button with a clay highlight-to-shadow ramp. */
@Composable
fun ClayButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    tonal: Boolean = false,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = MaterialTheme.shapes.medium
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.96f)
    val contentColor = if (tonal) palette.accentDeep else palette.onAccent
    val background = if (tonal) {
        Brush.verticalGradient(listOf(palette.surfaceRaised, palette.surfaceSoft))
    } else {
        // Keep the white label on the deeper half of the ramp; bright accent is
        // reserved for decorative highlights where it carries no small text.
        Brush.verticalGradient(listOf(palette.accent, palette.accentDeep))
    }

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(shape, 8.dp)
            .clip(shape)
            .background(background, shape)
            .border(
                width = spec.border,
                color = if (tonal) {
                    palette.outline.copy(alpha = 0.65f)
                } else {
                    palette.accentDeep.copy(alpha = 0.35f)
                },
                shape = shape,
            )
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 13.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = text,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A round-rectangle, 48dp clay icon button. */
@Composable
fun ClayIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = LocalClayPalette.current.accentDeep,
    containerColor: Color = LocalClayPalette.current.surfaceRaised,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = RoundedCornerShape(18.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.92f)

    Box(
        modifier = modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(shape, 5.dp)
            .clip(shape)
            .background(containerColor, shape)
            .border(spec.border, palette.outline.copy(alpha = 0.65f), shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Floating clay action button with the same accent ramp as [ClayButton]. */
@Composable
fun ClayFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.94f)
    Box(
        modifier = modifier
            .size(62.dp)
            .alpha(if (enabled) 1f else 0.45f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(shape, 4.dp)
            .clip(shape)
            .background(palette.surfaceRaised, shape)
            .border(spec.border, palette.outline.copy(alpha = 0.65f), shape)
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = palette.accentDeep, modifier = Modifier.size(26.dp))
    }
}

/**
 * Clay-styled text field with a recessed container and a soft focus seam.
 * Parameter names intentionally match [AnatejTextField] so migration is a
 * rename.
 */
@Composable
fun ClayTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val palette = LocalClayPalette.current
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it, color = palette.textMuted) } },
        leadingIcon = leadingIcon?.let {
            { Icon(it, contentDescription = null, tint = palette.textMuted) }
        },
        trailingIcon = trailing,
        supportingText = supportingText?.let { { Text(it) } },
        singleLine = singleLine,
        minLines = minLines,
        maxLines = if (singleLine) 1 else 8,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.medium,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = palette.accent,
            unfocusedBorderColor = palette.outline.copy(alpha = 0.85f),
            disabledBorderColor = palette.outline.copy(alpha = 0.45f),
            errorBorderColor = palette.danger,
            focusedLabelColor = palette.accentDeep,
            unfocusedLabelColor = palette.textMuted,
            errorLabelColor = palette.danger,
            cursorColor = palette.accent,
            focusedTextColor = palette.textPrimary,
            unfocusedTextColor = palette.textPrimary,
            focusedContainerColor = palette.surfaceRaised,
            unfocusedContainerColor = palette.surface,
            errorContainerColor = palette.surfaceRaised,
            focusedPlaceholderColor = palette.textMuted,
            unfocusedPlaceholderColor = palette.textMuted,
        ),
    )
}

/** Selectable clay chip, 48dp tall for a comfortable touch target. */
@Composable
fun ClayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = RoundedCornerShape(50)
    val contentColor = if (selected) palette.onAccent else palette.textPrimary
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (selected) palette.accent else palette.surfaceRaised, shape)
            .border(
                width = spec.border,
                color = if (selected) palette.accentDeep.copy(alpha = 0.55f) else palette.outline,
                shape = shape,
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                stateDescription = if (selected) "Selected" else "Not selected"
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
        }
        Text(
            text = label,
            color = contentColor,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * Soft clay progress bar. Pass null for an indeterminate sweeping band; motion
 * is replaced by a static band when reduced motion is requested.
 */
@Composable
fun ClayProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    color: Color = LocalClayPalette.current.accent,
    trackColor: Color = LocalClayPalette.current.surfaceSoft,
) {
    val palette = LocalClayPalette.current
    val clamped = progress?.coerceIn(0f, 1f)
    val rangeInfo = clamped?.let { ProgressBarRangeInfo(it, 0f..1f) }
        ?: ProgressBarRangeInfo.Indeterminate

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
            .semantics { progressBarRangeInfo = rangeInfo },
    ) {
        if (clamped != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .background(
                        Brush.horizontalGradient(
                            listOf(palette.accentBright, color),
                        ),
                    ),
            )
        } else {
            IndeterminateClayBar(color = color)
        }
    }
}

@Composable
private fun IndeterminateClayBar(color: Color) {
    val reduced = LocalClayReducedMotion.current
    val phase: Float
    if (reduced) {
        phase = 0.35f
    } else {
        val transition = rememberInfiniteTransition(label = "clayProgress")
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1300, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "clayProgressPhase",
        )
        phase = animated
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val bandWidth = size.width * 0.32f
        val left = (size.width - bandWidth) * phase
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color, Color.Transparent),
                startX = left,
                endX = left + bandWidth,
            ),
            topLeft = Offset(left, 0f),
            size = Size(bandWidth, size.height),
            cornerRadius = CornerRadius(size.height / 2f),
        )
    }
}

/**
 * Clay bottom sheet with a soft rounded top and a small grabber. Uses Material 3
 * defaults under the clay surface treatment.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClayBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalClayPalette.current
    // A light-tinted scrim washes the dark UI out and reduces contrast instead
    // of dimming the content behind the sheet. Always dim with black.
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
        containerColor = palette.surfaceRaised,
        contentColor = palette.textPrimary,
        scrimColor = Color.Black.copy(alpha = 0.50f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(44.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(palette.outline),
            )
        },
        content = content,
    )
}

/**
 * Clay dialog wrapper for short confirmations and inputs. Pass [content] for a
 * custom body after the optional [message].
 */
@Composable
fun ClayDialog(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    confirmLabel: String = "OK",
    onConfirm: (() -> Unit)? = null,
    dismissLabel: String? = null,
    onDismiss: (() -> Unit)? = null,
    destructive: Boolean = false,
    confirmEnabled: Boolean = true,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = palette.surfaceRaised,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textSecondary,
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = if (message != null || content != null) {
            {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (message != null) {
                        Text(message, style = MaterialTheme.typography.bodyMedium)
                    }
                    content?.invoke(this)
                }
            }
        } else {
            null
        },
        confirmButton = {
            TextButton(
                enabled = confirmEnabled,
                onClick = {
                    onConfirm?.invoke()
                    onDismissRequest()
                },
            ) {
                Text(
                    text = confirmLabel,
                    color = if (destructive) palette.danger else palette.accentDeep,
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        },
        dismissButton = dismissLabel?.let {
            {
                TextButton(
                    onClick = {
                        onDismiss?.invoke()
                        onDismissRequest()
                    },
                ) {
                    Text(
                        text = it,
                        color = palette.textMuted,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        },
    )
}

// ---------------------------------------------------------------- internals

@Composable
private fun rememberClayScale(pressed: Boolean, pressedScale: Float): Float {
    val reduced = LocalClayReducedMotion.current
    val motion = LocalClayMotion.current
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) pressedScale else 1f,
        animationSpec = if (reduced) snap() else motion.pressSpring,
        label = "clayComponentPress",
    )
    return scale
}

/** Two soft drop shadows plus a top-left light seam. */
@Composable
private fun Modifier.clayShadow(
    shape: Shape,
    elevation: Dp,
): Modifier {
    val dark = LocalClayPalette.current.background.luminance() < 0.5f
    val shadowColor = if (dark) Color.Black else Color(0xFF2B2333)
    val nearAlpha = if (dark) 0.38f else 0.11f
    val farAlpha = if (dark) 0.22f else 0.07f
    val seamColor = if (dark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.60f)
    return drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        val depth = elevation.toPx()

        translate(left = 0f, top = depth * 0.50f) {
            drawClayFill(outline, shadowColor.copy(alpha = nearAlpha))
        }
        translate(left = 0f, top = depth * 0.18f) {
            drawClayFill(outline, shadowColor.copy(alpha = farAlpha))
        }
        translate(left = -1.dp.toPx(), top = -1.dp.toPx()) {
            drawClayStroke(outline, seamColor, 1.dp.toPx())
        }
    }
}

private fun DrawScope.drawClayFill(outline: Outline, color: Color) {
    when (outline) {
        is Outline.Rectangle -> drawRect(
            color = color,
            topLeft = outline.rect.topLeft,
            size = outline.rect.size,
        )

        is Outline.Rounded -> drawRoundRect(
            color = color,
            topLeft = Offset(outline.roundRect.left, outline.roundRect.top),
            size = Size(outline.roundRect.width, outline.roundRect.height),
            cornerRadius = outline.roundRect.topLeftCornerRadius,
        )

        is Outline.Generic -> drawPath(outline.path, color)
    }
}

private fun DrawScope.drawClayStroke(outline: Outline, color: Color, width: Float) {
    val style = Stroke(width = width)
    when (outline) {
        is Outline.Rectangle -> drawRect(
            color = color,
            topLeft = outline.rect.topLeft,
            size = outline.rect.size,
            style = style,
        )

        is Outline.Rounded -> drawRoundRect(
            color = color,
            topLeft = Offset(outline.roundRect.left, outline.roundRect.top),
            size = Size(outline.roundRect.width, outline.roundRect.height),
            cornerRadius = outline.roundRect.topLeftCornerRadius,
            style = style,
        )

        is Outline.Generic -> drawPath(outline.path, color, style = style)
    }
}
