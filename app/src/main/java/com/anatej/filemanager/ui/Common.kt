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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.anatej.filemanager.ui.theme.Gold
import com.anatej.filemanager.ui.theme.GoldBright
import com.anatej.filemanager.ui.theme.LocalClayPalette
import com.anatej.filemanager.ui.theme.Mint
import com.anatej.filemanager.ui.theme.OutlineSoft
import com.anatej.filemanager.ui.theme.Rose
import com.anatej.filemanager.ui.theme.Surface
import com.anatej.filemanager.ui.theme.SurfaceRaised
import com.anatej.filemanager.ui.theme.SurfaceSoft
import com.anatej.filemanager.ui.theme.TextMuted
import com.anatej.filemanager.ui.theme.TextPrimary
import com.anatej.filemanager.ui.theme.TextSecondary
import com.anatej.filemanager.ui.ClayButton
import com.anatej.filemanager.ui.ClayCard
import com.anatej.filemanager.ui.ClayDialog
import com.anatej.filemanager.ui.ClayProgressBar
import com.anatej.filemanager.ui.ClayTextField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnatejSurface(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalClayPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    Brush.verticalGradient(
                        listOf(palette.background, palette.surface, palette.surface),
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
                        colors = listOf(palette.secondary.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * 0.05f, size.height * 0.22f),
                        radius = size.width * 0.75f,
                    ),
                    radius = size.width * 0.75f,
                    center = Offset(size.width * 0.05f, size.height * 0.22f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.tertiary.copy(alpha = 0.14f), Color.Transparent),
                        center = Offset(size.width * 1.05f, size.height * 0.88f),
                        radius = size.width * 0.85f,
                    ),
                    radius = size.width * 0.85f,
                    center = Offset(size.width * 1.05f, size.height * 0.88f),
                )
            },
    ) {
        content()
    }
}

@Composable
fun Wordmark(modifier: Modifier = Modifier, compact: Boolean = false) {
    val badgeShape = MaterialTheme.shapes.small
    val gold = Gold
    val goldBright = GoldBright
    val cutout = LocalClayPalette.current.onAccent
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
                drawPath(left, cutout)
                val right = Path().apply {
                    moveTo(w * 0.50f, h * 0.38f)
                    lineTo(w * 0.66f, h * 0.74f)
                    lineTo(w * 0.56f, h * 0.74f)
                    lineTo(w * 0.50f, h * 0.58f)
                    close()
                }
                drawPath(right, cutout)
                drawPath(
                    Path().apply {
                        moveTo(w * 0.44f, h * 0.61f)
                        lineTo(w * 0.56f, h * 0.61f)
                        lineTo(w * 0.53f, h * 0.68f)
                        lineTo(w * 0.47f, h * 0.68f)
                        close()
                    },
                    cutout,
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
    Text(
        text = text.uppercase(Locale.getDefault()),
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted,
        modifier = modifier,
    )
}

@Composable
fun AnatejCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    ClayCard(
        modifier = modifier,
        onClick = onClick,
        onLongClick = onLongClick,
        contentPadding = contentPadding,
        content = content,
    )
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
    ClayTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        leadingIcon = leadingIcon,
        trailing = trailing,
        keyboardType = keyboardType,
        imeAction = imeAction,
        singleLine = singleLine,
        minLines = minLines,
        enabled = enabled,
        visualTransformation = visualTransformation,
        keyboardActions = keyboardActions,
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
    ClayButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, icon = icon)
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    ClayButton(text = text, onClick = onClick, modifier = modifier, enabled = enabled, icon = icon, tonal = true)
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
    ClayDialog(
        onDismissRequest = onDismiss,
        title = title,
        message = message,
        confirmLabel = confirmLabel,
        onConfirm = onConfirm,
        dismissLabel = "Cancel",
        destructive = destructive,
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
    ClayDialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmLabel = confirmLabel,
        onConfirm = { onConfirm(value.trim()) },
        dismissLabel = "Cancel",
        confirmEnabled = allowEmpty || value.isNotBlank(),
        content = {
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
    height: Int = 10,
    track: Color = SurfaceSoft,
) {
    ClayProgressBar(
        progress = fraction.coerceIn(0f, 1f),
        modifier = modifier,
        height = height.dp,
        trackColor = track,
    )
}

@Composable
fun ProgressDialog(
    title: String,
    progress: Float?,
    detail: String,
    current: Int = 0,
    total: Int = 0,
    bytesCopied: Long = 0L,
    bytesTotal: Long = 0L,
    fileBytesCopied: Long = 0L,
    fileBytesTotal: Long = 0L,
    bytesPerSecond: Long = 0L,
    etaSeconds: Long? = null,
    onCancel: (() -> Unit)? = null,
) {
    AlertDialog(
        onDismissRequest = { onCancel?.invoke() },
        containerColor = SurfaceRaised,
        shape = MaterialTheme.shapes.large,
        title = { Text(title, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (bytesTotal > 0L) {
                    Text(
                        "Overall · " + com.anatej.filemanager.core.formatBytes(bytesCopied) + " of " +
                            com.anatej.filemanager.core.formatBytes(bytesTotal) + " (" + ((bytesCopied * 100L) / bytesTotal) + "%)",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    LinearProgressIndicator(
                        progress = { (bytesCopied.toFloat() / bytesTotal).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = Gold,
                        trackColor = Surface,
                    )
                } else if (progress != null) {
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
                Text(detail, color = TextPrimary, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (fileBytesTotal > 0L) {
                    Text(
                        "Current file · " + com.anatej.filemanager.core.formatBytes(fileBytesCopied) + " of " +
                            com.anatej.filemanager.core.formatBytes(fileBytesTotal) + " (" + ((fileBytesCopied * 100L) / fileBytesTotal) + "%)",
                        color = TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                    )
                    LinearProgressIndicator(
                        progress = { (fileBytesCopied.toFloat() / fileBytesTotal).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = Mint,
                        trackColor = Surface,
                    )
                }
                if (bytesPerSecond > 0L || etaSeconds != null) {
                    val rate = if (bytesPerSecond > 0L) com.anatej.filemanager.core.formatBytes(bytesPerSecond) + "/s" else "Calculating…"
                    val remaining = etaSeconds?.let(::formatEta) ?: "Calculating…"
                    Text("$rate · $remaining remaining", color = TextMuted, style = MaterialTheme.typography.labelSmall)
                }
                if (total > 0) {
                    Text("$current of $total items", color = TextMuted, style = MaterialTheme.typography.labelSmall)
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

private fun formatEta(seconds: Long): String {
    if (seconds < 60L) return seconds.toString() + "s"
    val minutes = seconds / 60L
    val remaining = seconds % 60L
    return if (minutes < 60L) minutes.toString() + "m " + remaining.toString() + "s"
    else (minutes / 60L).toString() + "h " + (minutes % 60L).toString() + "m"
}

fun formatDate(millis: Long): String {
    if (millis <= 0) return "—"
    return SimpleDateFormat("d MMM yyyy, HH:mm", Locale.getDefault()).format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    if (millis <= 0) return ""
    return SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(millis))
}
