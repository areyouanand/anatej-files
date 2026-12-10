package com.anatej.filemanager.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.ui.theme.AnatejAmbientLayer
import com.anatej.filemanager.ui.theme.AnatejBorderWidth
import com.anatej.filemanager.ui.theme.CornerStyle
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.GoldBright
import com.anatej.filemanager.ui.theme.LocalAnatejPalette
import com.anatej.filemanager.ui.theme.LocalAnatejSpec
import com.anatej.filemanager.ui.theme.Mint
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnatejSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalAnatejPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    Brush.verticalGradient(
                        listOf(palette.ink, palette.night, palette.night),
                    ),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.ambient.copy(alpha = 0.55f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width * 0.5f, -size.height * 0.02f),
                        radius = size.width * 1.15f,
                    ),
                    radius = size.width * 1.15f,
                    center = Offset(size.width * 0.5f, -size.height * 0.02f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.secondary.copy(alpha = 0.05f),
                            Color.Transparent,
                        ),
                        center = Offset(size.width, size.height * 0.95f),
                        radius = size.width * 0.9f,
                    ),
                    radius = size.width * 0.9f,
                    center = Offset(size.width, size.height * 0.95f),
                )
            },
    ) {
        AnatejAmbientLayer(modifier = Modifier.fillMaxSize())
        content()
    }
}

@Composable
fun Wordmark(modifier: Modifier = Modifier, compact: Boolean = false) {
    val badgeShape = MaterialTheme.shapes.small
    val gold = Gold
    val goldBright = GoldBright
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(if (compact) 30.dp else 36.dp)
                .clip(badgeShape)
                .background(Gold.copy(alpha = 0.12f))
                .border(1.dp, Gold.copy(alpha = 0.38f), badgeShape),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(if (compact) 18.dp else 22.dp)) {
                val w = size.width
                val h = size.height
                // A folder silhouette with the Anatej prism cut into it.
                val folder = Path().apply {
                    moveTo(w * 0.06f, h * 0.22f)
                    lineTo(w * 0.38f, h * 0.22f)
                    lineTo(w * 0.46f, h * 0.34f)
                    lineTo(w * 0.94f, h * 0.34f)
                    lineTo(w * 0.94f, h * 0.82f)
                    lineTo(w * 0.06f, h * 0.82f)
                    close()
                }
                drawPath(folder, gold.copy(alpha = 0.92f))
                val left = Path().apply {
                    moveTo(w * 0.50f, h * 0.38f)
                    lineTo(w * 0.34f, h * 0.74f)
                    lineTo(w * 0.44f, h * 0.74f)
                    lineTo(w * 0.50f, h * 0.58f)
                    close()
                }
                drawPath(left, Color(0xFF121A23))
                val right = Path().apply {
                    moveTo(w * 0.50f, h * 0.38f)
                    lineTo(w * 0.66f, h * 0.74f)
                    lineTo(w * 0.56f, h * 0.74f)
                    lineTo(w * 0.50f, h * 0.58f)
                    close()
                }
                drawPath(right, Color(0xFF121A23))
                drawPath(
                    Path().apply {
                        moveTo(w * 0.44f, h * 0.61f)
                        lineTo(w * 0.56f, h * 0.61f)
                        lineTo(w * 0.53f, h * 0.68f)
                        lineTo(w * 0.47f, h * 0.68f)
                        close()
                    },
                    Color(0xFF121A23),
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column {
            Text(
                text = "ANATEJ",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                letterSpacing = 3.6.sp,
                maxLines = 1,
            )
            if (!compact) {
                Text(
                    text = "FILES",
                    style = MaterialTheme.typography.labelSmall,
                    color = Gold,
                    letterSpacing = 4.4.sp,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    val themeId = LocalAnatejSpec.current.id
    val body = text.uppercase(Locale.getDefault())
    when (themeId) {
        "MATRIX" -> Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
            Text("> ", style = MaterialTheme.typography.labelSmall, color = Gold)
            Text(body, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text("_", style = MaterialTheme.typography.labelSmall, color = Gold)
        }

        "CYBERPUNK" -> Text(
            text = "// $body",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = modifier,
        )

        "AMBER" -> Text(
            text = "[ $body ]",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = modifier,
        )

        else -> Text(
            text = body,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AnatejCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalAnatejPalette.current
    val spec = LocalAnatejSpec.current
    val shape = MaterialTheme.shapes.large
    val terminal = spec.cornerStyle == CornerStyle.TERMINAL
    val chamfered = spec.cornerStyle == CornerStyle.CUT
    val obsidian = spec.id == "OBSIDIAN"
    val borderBrush: Brush = when {
        obsidian -> Brush.linearGradient(
            listOf(
                palette.accentBright.copy(alpha = 0.65f),
                palette.outline,
                palette.accentDeep.copy(alpha = 0.45f),
            ),
        )

        chamfered -> Brush.linearGradient(listOf(palette.accent, palette.secondary))
        else -> SolidColor(OutlineSoft.copy(alpha = 0.75f))
    }
    var base = modifier
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(Surface.copy(alpha = 0.95f), Surface.copy(alpha = 0.72f)),
            ),
        )
        .drawWithContent {
            drawContent()
            if (terminal) {
                val step = 4.dp.toPx()
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = palette.accent.copy(alpha = 0.035f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                    y += step
                }
                val arm = 10.dp.toPx()
                val inset = 5.dp.toPx()
                val stroke = 2.dp.toPx()
                val tick = palette.accent.copy(alpha = 0.7f)
                val right = size.width - inset
                val bottom = size.height - inset
                drawLine(tick, Offset(inset, inset), Offset(inset + arm, inset), stroke, StrokeCap.Square)
                drawLine(tick, Offset(inset, inset), Offset(inset, inset + arm), stroke, StrokeCap.Square)
                drawLine(tick, Offset(right, inset), Offset(right - arm, inset), stroke, StrokeCap.Square)
                drawLine(tick, Offset(right, inset), Offset(right, inset + arm), stroke, StrokeCap.Square)
                drawLine(tick, Offset(inset, bottom), Offset(inset + arm, bottom), stroke, StrokeCap.Square)
                drawLine(tick, Offset(inset, bottom), Offset(inset, bottom - arm), stroke, StrokeCap.Square)
                drawLine(tick, Offset(right, bottom), Offset(right - arm, bottom), stroke, StrokeCap.Square)
                drawLine(tick, Offset(right, bottom), Offset(right, bottom - arm), stroke, StrokeCap.Square)
            }
            if (chamfered) {
                val arm = 14.dp.toPx()
                val inset = 8.dp.toPx()
                val stroke = 1.5.dp.toPx()
                val tick = palette.secondary.copy(alpha = 0.75f)
                drawLine(tick, Offset(size.width - inset - arm, inset), Offset(size.width - inset, inset), stroke, StrokeCap.Square)
                drawLine(tick, Offset(size.width - inset, inset), Offset(size.width - inset, inset + arm), stroke, StrokeCap.Square)
            }
        }
        .border(width = AnatejBorderWidth, brush = borderBrush, shape = shape)
    if (onClick != null || onLongClick != null) {
        base = base.combinedClickable(
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick,
        )
    }
    Column(modifier = base.padding(contentPadding), content = content)
}

@Composable
fun AnatejTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailing: (@Composable () -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    minLines: Int = 1,
    enabled: Boolean = true,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        enabled = enabled,
        label = label?.let { { Text(it) } },
        placeholder = placeholder?.let { { Text(it, color = TextMuted) } },
        leadingIcon = leadingIcon?.let {
            { Icon(it, contentDescription = null, tint = TextMuted) }
        },
        trailingIcon = trailing,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = if (singleLine) 1 else 8,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = MaterialTheme.shapes.medium,
        visualTransformation = visualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = keyboardActions,
        colors = anatejTextFieldColors(),
    )
}

@Composable
fun anatejTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Gold,
    unfocusedBorderColor = OutlineSoft,
    focusedLabelColor = Gold,
    unfocusedLabelColor = TextMuted,
    cursorColor = Gold,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    focusedContainerColor = Surface.copy(alpha = 0.35f),
    unfocusedContainerColor = Surface.copy(alpha = 0.35f),
    focusedPlaceholderColor = TextMuted,
    unfocusedPlaceholderColor = TextMuted,
)

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = Gold,
            contentColor = LocalAnatejPalette.current.onAccent,
            disabledContainerColor = Gold.copy(alpha = 0.28f),
        ),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    TextButton(onClick = onClick, enabled = enabled, modifier = modifier) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(17.dp), tint = Gold)
            Spacer(Modifier.width(6.dp))
        }
        Text(text, color = Gold, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun AnatejConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Confirm",
    destructive: Boolean = false,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.large,
        title = { Text(title, color = TextPrimary) },
        text = { Text(message, color = TextSecondary) },
        confirmButton = {
            TextButton(onClick = { onConfirm(); onDismiss() }) {
                Text(confirmLabel, color = if (destructive) Rose else Gold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        },
    )
}

@Composable
fun AnatejInputDialog(
    title: String,
    label: String,
    initial: String = "",
    placeholder: String? = null,
    confirmLabel: String = "Save",
    allowEmpty: Boolean = false,
    password: Boolean = false,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.large,
        title = { Text(title, color = TextPrimary) },
        text = {
            AnatejTextField(
                value = value,
                onValueChange = { value = it },
                label = label,
                placeholder = placeholder,
                singleLine = true,
                imeAction = ImeAction.Done,
                visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(value.trim()); onDismiss() },
                enabled = allowEmpty || value.isNotBlank(),
            ) { Text(confirmLabel, color = if (allowEmpty || value.isNotBlank()) Gold else TextMuted) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextMuted) }
        },
    )
}

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(icon, contentDescription = null, tint = Gold.copy(alpha = 0.7f), modifier = Modifier.size(52.dp))
        Spacer(Modifier.height(14.dp))
        Text(title, color = TextPrimary, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            message,
            color = TextMuted,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(18.dp))
            action()
        }
    }
}

@Composable
fun LoadingLine(label: String = "Loading…", modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = Gold,
            strokeWidth = 2.dp,
        )
        Text(label, color = TextMuted, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun ThinDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(OutlineSoft.copy(alpha = 0.55f)),
    )
}

@Composable
fun StorageBar(
    fraction: Float,
    modifier: Modifier = Modifier,
    height: Int = 7,
    track: Color = Surface.copy(alpha = 0.4f),
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height.dp)
            .clip(MaterialTheme.shapes.extraLarge)
            .background(track),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(height.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(
                    Brush.horizontalGradient(
                        listOf(GoldBright, Gold, LocalAnatejPalette.current.accentDeep),
                    ),
                ),
        )
    }
}

@Composable
fun ProgressDialog(
    title: String,
    progress: Float?,
    detail: String,
    current: Int = 0,
    total: Int = 0,
    onCancel: (() -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = { onCancel?.invoke() },
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.large,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (progress != null) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth(),
                        color = Gold,
                        trackColor = Surface,
                    )
                } else {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = Gold,
                        trackColor = Surface,
                    )
                }
                Text(detail, color = TextSecondary, style = MaterialTheme.typography.bodySmall)
                if (total > 0) {
                    Text("$current of $total", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            if (onCancel != null) {
                TextButton(onClick = onCancel) { Text("Cancel", color = Gold) }
            }
        },
    )
}

fun formatDate(millis: Long): String {
    if (millis <= 0) return "—"
    return SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    if (millis <= 0) return ""
    return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))
}
