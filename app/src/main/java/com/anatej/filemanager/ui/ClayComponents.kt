package com.anatej.filemanager.ui

import androidx.compose.foundation.text.input.TextFieldState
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
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.SheetValue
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
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.anatej.filemanager.ui.theme.LocalClayMotion
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.LocalClaySpec

/**
 * A card with a solid fill, a fine border and a rounded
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
        .background(if (selected) androidx.compose.ui.graphics.lerp(containerColor, palette.accent, .13f) else containerColor)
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

/** Primary action button with a solid accent or tonal fill. */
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
    val background = if (tonal) palette.surfaceSoft else palette.accent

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
    val shape = MaterialTheme.shapes.medium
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
@OptIn(ExperimentalFoundationApi::class)
fun ClayFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onHold: (() -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = RoundedCornerShape(16.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.94f)
    Box(
        modifier = modifier
            .size(62.dp).arrive(70, contentDescription)
            .alpha(if (enabled) 1f else 0.45f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(shape, 4.dp)
            .clip(shape)
            .background(palette.accent, shape)
            .border(spec.border, palette.outline.copy(alpha = 0.65f), shape)
            .combinedClickable(
                onLongClick = onHold,
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = palette.onAccent, modifier = Modifier.size(26.dp))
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
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        colors = clayFieldColors(),
    )
}

@Composable
internal fun ClayPasswordField(
    state: TextFieldState,
    label: String,
    placeholder: String? = null,
    imeAction: ImeAction = ImeAction.Next,
) {
    androidx.compose.material3.OutlinedSecureTextField(
        state = state,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = placeholder?.let { { Text(it) } },
        textObfuscationMode = androidx.compose.foundation.text.input.TextObfuscationMode.Hidden,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction),
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.medium,
        colors = clayFieldColors(),
    )
}

@Composable
private fun clayFieldColors(): androidx.compose.material3.TextFieldColors {
    val palette = LocalClayPalette.current
    return OutlinedTextFieldDefaults.colors(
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
    val shape = MaterialTheme.shapes.medium
    val active by animateFloatAsState(
        if (selected) 1f else 0f,
        if (LocalClayReducedMotion.current) androidx.compose.animation.core.snap() else tween(180),
        label = "filter",
    )
    val contentColor = if (selected) palette.onAccent else palette.textPrimary
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .graphicsLayer { translationY = -active * 1.dp.toPx() }
            .background(androidx.compose.ui.graphics.lerp(palette.surfaceRaised, palette.accent, active), shape)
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
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
            val displayed by animateFloatAsState(clamped,
                if (LocalClayReducedMotion.current) androidx.compose.animation.core.snap() else tween(180),
                label = "transfer progress")
            Box(
                modifier = Modifier
                    .fillMaxWidth(displayed)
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
    val sheetState = rememberBottomSheetState(SheetValue.Hidden, setOf(SheetValue.Hidden, SheetValue.Expanded))
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 21.dp, topEnd = 21.dp),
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

@Composable
private fun Modifier.clayShadow(shape: Shape, elevation: Dp): Modifier {
    val depth = minOf(elevation, LocalClaySpec.current.shadow)
    if (depth <= 0.dp) return this
    val edge = LocalClayPalette.current.outline
    return drawBehind {
        val outline = shape.createOutline(size, layoutDirection, this)
        translate(top = depth.toPx() * .2f) {
            drawOutline(outline, edge.copy(.58f))
        }
    }
}
