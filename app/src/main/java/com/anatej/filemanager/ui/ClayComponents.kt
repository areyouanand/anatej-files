package com.anatej.filemanager.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Indication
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.lerp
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.anatej.filemanager.ui.theme.LocalClayMotion
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.LocalClayReducedMotion
import com.anatej.filemanager.ui.theme.LocalClaySpec

private const val DisabledAlpha = 0.45f

/**
 * The three-level clay button hierarchy used across the app:
 * - [Primary]: filled accent-to-deep-clay ramp for the single main action.
 * - [Tonal]: soft raised surface for secondary actions.
 * - [Text]: quiet inline action with no rest state elevation or fill.
 */
enum class ClayButtonStyle {
    Primary,
    Tonal,
    Text,
}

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
    contentPadding: PaddingValues = PaddingValues(16.dp),
    shape: Shape = RoundedCornerShape(LocalClaySpec.current.cornerLarge),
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
        .clayShadow(shape, if (pressed) spec.elevationPressed else elevation ?: spec.elevationCard)
        .clip(shape)
        .background(
            if (selected) palette.accent.copy(alpha = 0.20f) else containerColor,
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
    style: ClayButtonStyle? = null,
    destructive: Boolean = false,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val resolvedStyle = style ?: if (tonal) ClayButtonStyle.Tonal else ClayButtonStyle.Primary
    val shape = RoundedCornerShape(spec.cornerMedium)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.96f)
    val contentColor = when (resolvedStyle) {
        ClayButtonStyle.Primary -> palette.onAccent
        ClayButtonStyle.Tonal, ClayButtonStyle.Text -> if (destructive) palette.danger else palette.accentDeep
    }
    val gradientBrush: Brush? = if (resolvedStyle == ClayButtonStyle.Primary && !destructive) {
        // Keep the white label on the deeper half of the ramp; bright accent is
        // reserved for decorative highlights where it carries no small text.
        Brush.verticalGradient(listOf(palette.accent, palette.accentDeep))
    } else {
        null
    }
    val solidBackground: Color? = when (resolvedStyle) {
        ClayButtonStyle.Primary -> if (destructive) palette.danger else null
        ClayButtonStyle.Tonal -> palette.surfaceRaised
        ClayButtonStyle.Text -> null
    }
    val borderColor = when (resolvedStyle) {
        ClayButtonStyle.Primary -> (if (destructive) palette.danger else palette.accentDeep).copy(alpha = 0.35f)
        ClayButtonStyle.Tonal -> (if (destructive) palette.danger else palette.outline).copy(alpha = 0.65f)
        ClayButtonStyle.Text -> Color.Transparent
    }
    val horizontalPadding = if (resolvedStyle == ClayButtonStyle.Text) 14.dp else 20.dp

    var base = modifier
        .heightIn(min = 48.dp)
        .alpha(if (enabled) 1f else DisabledAlpha)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    if (gradientBrush != null || solidBackground != null) {
        base = base
            .clayShadow(shape, if (pressed) spec.elevationPressed else spec.elevationSoft)
            .clip(shape)
            .then(
                if (gradientBrush != null) {
                    Modifier.background(gradientBrush, shape)
                } else {
                    Modifier.background(solidBackground!!, shape)
                },
            )
            .border(spec.border, borderColor, shape)
    } else {
        base = base
            .clip(shape)
            .background(
                if (pressed) {
                    (if (destructive) palette.danger else palette.accent).copy(alpha = 0.10f)
                } else {
                    Color.Transparent
                },
                shape,
            )
    }

    Box(
        modifier = base
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = horizontalPadding, vertical = 13.dp),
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

/** Named helper for the filled primary clay action. */
@Composable
fun ClayPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    ClayButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        style = ClayButtonStyle.Primary,
    )
}

/** Named helper for the raised tonal secondary clay action. */
@Composable
fun ClayTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    destructive: Boolean = false,
) {
    ClayButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        tonal = true,
        style = ClayButtonStyle.Tonal,
        destructive = destructive,
    )
}

/** Named helper for the quiet text-level clay action. */
@Composable
fun ClayTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    destructive: Boolean = false,
) {
    ClayButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        icon = icon,
        style = ClayButtonStyle.Text,
        destructive = destructive,
    )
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
    val shape = RoundedCornerShape(spec.cornerSmall)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.92f)

    Box(
        modifier = modifier
            .size(48.dp)
            .alpha(if (enabled) 1f else DisabledAlpha)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(shape, if (pressed) spec.elevationPressed else spec.elevationSoft)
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
    val shape = RoundedCornerShape(spec.cornerMedium)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.94f)
    Box(
        modifier = modifier
            .size(62.dp)
            .alpha(if (enabled) 1f else DisabledAlpha)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(shape, if (pressed) spec.elevationPressed else spec.elevationRaised)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(palette.accent, palette.accentDeep)),
                shape,
            )
            .border(spec.border, palette.accentDeep.copy(alpha = 0.35f), shape)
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
            icon,
            contentDescription = contentDescription,
            tint = palette.onAccent,
            modifier = Modifier.size(26.dp),
        )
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
            disabledTextColor = palette.textMuted.copy(alpha = 0.75f),
            focusedContainerColor = palette.surfaceRaised,
            unfocusedContainerColor = palette.surface,
            disabledContainerColor = palette.surfaceSoft,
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
    val shape = RoundedCornerShape(spec.cornerMedium)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale = rememberClayScale(pressed, 0.95f)
    val contentColor = if (selected) palette.onAccent else palette.accentDeep
    val background = if (selected) palette.accent else palette.surfaceRaised
    val borderColor = if (selected) {
        palette.accentDeep.copy(alpha = 0.55f)
    } else {
        palette.outline.copy(alpha = 0.70f)
    }
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .alpha(if (enabled) 1f else DisabledAlpha)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clayShadow(shape, if (pressed) spec.elevationPressed else spec.elevationSoft)
            .clip(shape)
            .background(background, shape)
            .border(
                width = spec.border,
                color = borderColor,
                shape = shape,
            )
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
                interactionSource = interaction,
                indication = LocalIndication.current,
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

/** Palette-driven colours for [ClaySwitch]. */
@Composable
fun ClayswitchColors(): SwitchColors {
    val palette = LocalClayPalette.current
    return SwitchDefaults.colors(
        checkedThumbColor = palette.onAccent,
        checkedTrackColor = palette.accent,
        checkedBorderColor = palette.accentDeep.copy(alpha = 0.55f),
        uncheckedThumbColor = palette.surfaceRaised,
        uncheckedTrackColor = palette.surfaceSoft,
        uncheckedBorderColor = palette.outline.copy(alpha = 0.85f),
        disabledCheckedThumbColor = palette.onAccent.copy(alpha = DisabledAlpha),
        disabledCheckedTrackColor = palette.accent.copy(alpha = DisabledAlpha),
        disabledCheckedBorderColor = palette.accentDeep.copy(alpha = DisabledAlpha),
        disabledUncheckedThumbColor = palette.surfaceRaised.copy(alpha = DisabledAlpha),
        disabledUncheckedTrackColor = palette.surfaceSoft.copy(alpha = DisabledAlpha),
        disabledUncheckedBorderColor = palette.outline.copy(alpha = DisabledAlpha),
    )
}

/** Shared clay-styled switch using palette roles for track, border and thumb. */
@Composable
fun ClaySwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = ClayswitchColors(),
    )
}

/**
 * Shared clay dropdown surface: raised palette surface, medium clay radius,
 * soft outline seam and the raised elevation token.
 */
@Composable
fun ClayDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = MaterialTheme.shapes.medium
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.clayShadow(shape, spec.elevationRaised),
        containerColor = palette.surfaceRaised,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(spec.border, palette.outline.copy(alpha = 0.70f)),
        shape = shape,
        content = content,
    )
}

/** Shared clay dropdown row with palette text and icon colours. */
@Composable
fun ClayDropdownItem(
    text: String,
    onClick: () -> Unit,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textColor: Color? = null,
) {
    val palette = LocalClayPalette.current
    val labelColor = textColor ?: palette.textPrimary
    DropdownMenuItem(
        text = {
            Text(
                text = text,
                color = if (enabled) labelColor else palette.textMuted.copy(alpha = DisabledAlpha),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        colors = MenuDefaults.itemColors(
            textColor = labelColor,
            leadingIconColor = palette.textSecondary,
            trailingIconColor = palette.textSecondary,
            disabledTextColor = palette.textMuted.copy(alpha = DisabledAlpha),
            disabledLeadingIconColor = palette.textMuted.copy(alpha = DisabledAlpha),
            disabledTrailingIconColor = palette.textMuted.copy(alpha = DisabledAlpha),
        ),
    )
}

/** Shared clay screen header with optional navigation icon and trailing actions. */
@Composable
fun ClayScreenHeader(
    title: String,
    subtitle: String? = null,
    navigationIcon: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier,
    subtitleMaxLines: Int = 2,
) {
    val palette = LocalClayPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (navigationIcon != null) navigationIcon()
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textMuted,
                    maxLines = subtitleMaxLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actions != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                content = actions,
            )
        }
    }
}

/**
 * Shared clay ripple: accent-tinted with a soft alpha instead of the default
 * Material ripple. Opt in per component via `indication = clayIndication()`.
 */
@Composable
fun clayIndication(): Indication {
    val palette = LocalClayPalette.current
    return ripple(color = palette.accent.copy(alpha = 0.18f))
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
    val highlight = if (color == palette.accent) {
        palette.accentBright
    } else {
        lerp(color, Color.White, 0.35f)
    }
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
                            listOf(highlight, color),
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
 * Clay bottom sheet with the same surface, title style and elevation as
 * [ClayDialog]. Pass [title] to render the shared header; otherwise callers
 * can place [ClaySheetHeader] inside [content].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClayBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    // A light-tinted scrim washes the dark UI out and reduces contrast instead
    // of dimming the content behind the sheet. Always dim with black.
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = spec.cornerExtraLarge, topEnd = spec.cornerExtraLarge),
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
    ) {
        if (title != null) {
            ClayDialogTitle(
                text = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 12.dp),
            )
        }
        content.invoke(this)
    }
}

/** Shared dialog/bottom-sheet title typography. */
@Composable
fun ClayDialogTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = LocalClayPalette.current.textPrimary,
        style = MaterialTheme.typography.headlineSmall,
    )
}

/** Header for custom bottom-sheet content, matching the dialog title style. */
@Composable
fun ClaySheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            ClayDialogTitle(title)
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = palette.textMuted,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        if (trailing != null) trailing()
    }
}

/** Action row shared by dialogs and sheets: cancel leading, primary trailing. */
@Composable
fun ClayActionRow(
    modifier: Modifier = Modifier,
    dismissAction: (@Composable () -> Unit)? = null,
    confirmAction: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        dismissAction?.invoke()
        Spacer(Modifier.weight(1f))
        confirmAction?.invoke()
    }
}

/**
 * Shared clay dialog surface and layout. Use this for custom dialogs that need
 * the same surface, title style and action row as [ClayDialog].
 */
@Composable
fun ClayDialogSurface(
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    message: String? = null,
    actions: (@Composable () -> Unit)? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val palette = LocalClayPalette.current
    val spec = LocalClaySpec.current
    val shape = RoundedCornerShape(spec.cornerExtraLarge)
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clayShadow(shape, spec.elevationRaised)
                    .clip(shape)
                    .background(palette.surfaceRaised, shape)
                    .border(spec.border, palette.outline.copy(alpha = 0.70f), shape)
                    .padding(horizontal = 24.dp, vertical = 24.dp),
            ) {
                ClayDialogTitle(title)
                if (message != null || content != null) {
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (message != null) {
                            Text(
                                text = message,
                                color = palette.textSecondary,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                        content?.invoke(this)
                    }
                }
                if (actions != null) {
                    Spacer(Modifier.height(20.dp))
                    actions()
                }
            }
        }
    }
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
    ClayDialogSurface(
        onDismissRequest = onDismissRequest,
        title = title,
        modifier = modifier,
        message = message,
        content = content,
        actions = {
            ClayActionRow(
                dismissAction = dismissLabel?.let { label ->
                    {
                        ClayTextButton(
                            text = label,
                            onClick = {
                                onDismiss?.invoke()
                                onDismissRequest()
                            },
                        )
                    }
                },
                confirmAction = {
                    ClayButton(
                        text = confirmLabel,
                        onClick = {
                            onConfirm?.invoke()
                            onDismissRequest()
                        },
                        enabled = confirmEnabled,
                        style = ClayButtonStyle.Primary,
                        destructive = destructive,
                    )
                },
            )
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
    val palette = LocalClayPalette.current
    val dark = palette.background.luminance() < 0.5f
    val shadowColor = if (dark) Color.Black else palette.textPrimary
    val nearAlpha = if (dark) 0.38f else 0.11f
    val farAlpha = if (dark) 0.22f else 0.07f
    val seamColor = if (dark) {
        palette.textPrimary.copy(alpha = 0.09f)
    } else {
        palette.surfaceRaised.copy(alpha = 0.60f)
    }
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
